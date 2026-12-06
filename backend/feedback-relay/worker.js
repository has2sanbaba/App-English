/**
 * Zabanino (زبانینو) — Private In-App Feedback Relay (Cloudflare Worker)
 *
 * Receives anonymous bug reports & suggestions from the Zabanino Android app
 * and creates an Issue inside a PRIVATE developer-only GitHub repository.
 * Public GitHub users NEVER see any submitted reports.
 *
 * Required Wrangler variable ([vars]):
 *   PRIVATE_GITHUB_REPO   e.g. "has2sanbaba/zabanino-private-feedback" (MUST BE PRIVATE!)
 *
 * Required encrypted Worker secrets (.dev.vars.example / Cloudflare Dashboard):
 *   GITHUB_TOKEN          Fine-grained GitHub PAT with "Issues: Read and write" on PRIVATE_GITHUB_REPO only
 *   APP_INTAKE_KEY        Random shared intake key matching BuildConfig.FEEDBACK_APP_KEY
 */

const REPO_PATTERN = /^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/;
const MAX_BODY_BYTES = 16 * 1024; // 16 KB max payload safety limit

const JSON_HEADERS = {
  "Content-Type": "application/json; charset=utf-8",
  "Cache-Control": "no-store",
  "X-Content-Type-Options": "nosniff",
};

function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: JSON_HEADERS });
}

function relayIsConfigured(env) {
  return Boolean(
    env.PRIVATE_GITHUB_REPO &&
      REPO_PATTERN.test(env.PRIVATE_GITHUB_REPO.trim()) &&
      env.GITHUB_TOKEN &&
      env.APP_INTAKE_KEY
  );
}

function timingSafeEquals(a, b) {
  const enc = new TextEncoder();
  const ab = enc.encode(a);
  const bb = enc.encode(b);
  if (ab.byteLength !== bb.byteLength) return false;
  if (typeof crypto !== "undefined" && crypto.subtle && typeof crypto.subtle.timingSafeEqual === "function") {
    return crypto.subtle.timingSafeEqual(ab, bb);
  }
  let diff = 0;
  for (let i = 0; i < ab.byteLength; i++) {
    diff |= ab[i] ^ bb[i];
  }
  return diff === 0;
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    // Lightweight health check (never exposes any secret or repo internals)
    if (request.method === "GET" && (url.pathname === "/" || url.pathname === "/health")) {
      const configured = relayIsConfigured(env);
      return jsonResponse({
        ok: true,
        service: "zabanino-private-feedback-relay",
        version: "3.0.0",
        configured,
      });
    }

    // Authenticated release preflight: checks the app key without creating a feedback issue.
    if (request.method === "POST" && url.pathname === "/health") {
      if (!relayIsConfigured(env)) {
        return jsonResponse({ ok: false, error: "Relay not configured" }, 503);
      }
      const key = (request.headers.get("X-Zabanino-App-Key") || "").trim();
      if (!key || !timingSafeEquals(key, env.APP_INTAKE_KEY)) {
        return jsonResponse({ ok: false, error: "Unauthorized" }, 401);
      }
      return jsonResponse({ ok: true, service: "zabanino-private-feedback-relay", configured: true });
    }

    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
          "Access-Control-Allow-Headers": "Content-Type, X-Zabanino-App-Key",
          "Access-Control-Max-Age": "86400",
        },
      });
    }

    if (request.method !== "POST") {
      return jsonResponse({ ok: false, error: "Method not allowed" }, 405);
    }

    const repo = (env.PRIVATE_GITHUB_REPO || "").trim();
    if (!REPO_PATTERN.test(repo) || !env.GITHUB_TOKEN || !env.APP_INTAKE_KEY) {
      return jsonResponse({ ok: false, error: "Relay not configured" }, 503);
    }

    const key = (request.headers.get("X-Zabanino-App-Key") || "").trim();
    if (!key || !timingSafeEquals(key, env.APP_INTAKE_KEY)) {
      return jsonResponse({ ok: false, error: "Unauthorized" }, 401);
    }

    const contentLength = Number(request.headers.get("Content-Length") || "0");
    if (Number.isFinite(contentLength) && contentLength > MAX_BODY_BYTES) {
      return jsonResponse({ ok: false, error: "Payload too large" }, 413);
    }

    let rawBody;
    try {
      rawBody = await request.text();
    } catch {
      return jsonResponse({ ok: false, error: "Unable to read request body" }, 400);
    }

    if (new TextEncoder().encode(rawBody).byteLength > MAX_BODY_BYTES) {
      return jsonResponse({ ok: false, error: "Payload too large" }, 413);
    }

    let payload;
    try {
      payload = JSON.parse(rawBody);
    } catch {
      return jsonResponse({ ok: false, error: "Invalid JSON" }, 400);
    }

    if (!payload || typeof payload !== "object") {
      return jsonResponse({ ok: false, error: "Invalid payload" }, 400);
    }

    const title = String(payload.title || "").replace(/[\r\n]+/g, " ").trim().slice(0, 120);
    const description = String(payload.description || "").trim().slice(0, 3000);
    const category = String(payload.category || "BUG_REPORT")
      .replace(/[^A-Za-z0-9_-]/g, "")
      .slice(0, 40) || "BUG_REPORT";
    const screen = String(payload.screenContext || "Unspecified").replace(/[\r\n]+/g, " ").trim().slice(0, 80);
    const appVersion = String(payload.versionName || payload.appVersion || "3.0.0").replace(/[\r\n]+/g, " ").trim().slice(0, 40);
    const deviceSummary = String(payload.deviceSummary || "Android").replace(/[\r\n]+/g, " ").trim().slice(0, 100);

    if (title.length < 3 || description.length < 5) {
      return jsonResponse({ ok: false, error: "Title or description too short" }, 400);
    }

    const issueBody = [
      "### Private In-App Feedback (Zabanino)",
      `- **Category**: \`${category}\``,
      `- **Screen / Section**: ${screen || "Unspecified"}`,
      `- **App Version**: ${appVersion}`,
      `- **Device**: ${deviceSummary}`,
      "",
      "---",
      "",
      description,
    ].join("\n");

    let ghResp;
    try {
      ghResp = await fetch(`https://api.github.com/repos/${repo}/issues`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${env.GITHUB_TOKEN}`,
          Accept: "application/vnd.github+json",
          "User-Agent": "Zabanino-Private-Feedback-Relay/3.0",
          "X-GitHub-Api-Version": "2022-11-28",
          "Content-Type": "application/json",
        },
        // Do not assign labels here: GitHub rejects issue creation when either label
        // has not already been created in the private inbox repository. Category is
        // preserved in the title and body so a fresh relay works out of the box.
        body: JSON.stringify({
          title: `[${category}] ${title}`,
          body: issueBody,
        }),
      });
    } catch (error) {
      // Keep report contents and secrets out of logs; the error name is enough to
      // distinguish network/runtime failures from GitHub's HTTP rejection.
      console.error(JSON.stringify({
        event: "github_issue_create_unreachable",
        errorName: error instanceof Error ? error.name : "UnknownError",
      }));
      return jsonResponse({ ok: false, error: "Upstream unreachable" }, 502);
    }

    if (!ghResp.ok) {
      // The status and GitHub request ID pinpoint permission/repository/API issues
      // in Cloudflare Logs without exposing the user's report or any credentials.
      console.error(JSON.stringify({
        event: "github_issue_create_rejected",
        upstreamStatus: ghResp.status,
        githubRequestId: ghResp.headers.get("x-github-request-id") || null,
      }));
      return jsonResponse({ ok: false, error: "Upstream error" }, 502);
    }

    const created = await ghResp.json();
    const reference = `ZBN-${created.number || Date.now()}`;

    return jsonResponse({ ok: true, reference }, 201);
  },
};
