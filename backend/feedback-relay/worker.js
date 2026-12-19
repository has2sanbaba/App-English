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
 *   GITHUB_TOKEN          Fine-grained PAT scoped only to PRIVATE_GITHUB_REPO: Issues read/write + Contents read/write
 *   APP_INTAKE_KEY        Random shared intake key matching BuildConfig.FEEDBACK_APP_KEY
 */

const REPO_PATTERN = /^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/;
const MAX_BODY_BYTES = 5 * 1024 * 1024; // bounded JSON envelope for up to three small attachments
const MAX_ATTACHMENTS = 3;
const MAX_ATTACHMENT_BYTES = 1024 * 1024;
const ALLOWED_ATTACHMENT_TYPES = new Map([
  ["png", "image/png"], ["jpg", "image/jpeg"], ["jpeg", "image/jpeg"], ["gif", "image/gif"],
  ["pdf", "application/pdf"], ["txt", "text/plain"], ["log", "text/plain"],
  ["json", "application/json"], ["csv", "text/csv"],
]);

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

function invalidAttachment() {
  const error = new Error("Invalid attachment");
  error.name = "AttachmentValidationError";
  return error;
}

function safeAttachmentName(value) {
  const base = String(value || "attachment").split(/[\\/]/).pop() || "attachment";
  const cleaned = base.normalize("NFKC").replace(/[^A-Za-z0-9._-]/g, "_").replace(/^\.+/, "").slice(-100);
  return cleaned || "attachment";
}

function attachmentBytesAreValid(bytes, mimeType) {
  const startsWith = (...prefix) => prefix.every((value, index) => bytes[index] === value);
  if (mimeType === "image/png") {
    return bytes.byteLength >= 24 && startsWith(0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a) &&
      new TextDecoder().decode(bytes.slice(12, 16)) === "IHDR";
  }
  if (mimeType === "image/jpeg") return bytes.byteLength >= 4 && startsWith(0xff, 0xd8, 0xff);
  if (mimeType === "image/gif") return bytes.byteLength >= 13 && /^GIF8[79]a$/.test(new TextDecoder().decode(bytes.slice(0, 6)));
  if (mimeType === "application/pdf") return bytes.byteLength >= 8 && new TextDecoder().decode(bytes.slice(0, 5)) === "%PDF-";
  return true; // Text/JSON/CSV are size-limited and treated as data, never executed by the Worker.
}

async function isPrivateInboxRepository(repo, env) {
  try {
    const response = await fetch(`https://api.github.com/repos/${repo}`, {
      method: "GET",
      headers: githubHeaders(env),
    });
    if (!response.ok) return false;
    const repository = await response.json();
    return repository?.private === true;
  } catch {
    return false;
  }
}

function githubHeaders(env) {
  return {
    Authorization: `Bearer ${env.GITHUB_TOKEN}`,
    Accept: "application/vnd.github+json",
    "User-Agent": "Zabanino-Private-Feedback-Relay/3.1",
    "X-GitHub-Api-Version": "2022-11-28",
    "Content-Type": "application/json",
  };
}

async function uploadPrivateAttachments(repo, env, attachments) {
  if (attachments === undefined || attachments === null) return [];
  if (!Array.isArray(attachments)) throw invalidAttachment();
  if (attachments.length === 0) return [];
  if (attachments.length > MAX_ATTACHMENTS) throw invalidAttachment();
  const uploaded = [];
  try {
    for (const item of attachments) {
      if (!item || typeof item !== "object") throw invalidAttachment();
      const name = safeAttachmentName(item.name);
      const extension = name.includes(".") ? name.split(".").pop().toLowerCase() : "";
      const expectedMime = ALLOWED_ATTACHMENT_TYPES.get(extension);
      const mimeType = String(item.mimeType || "").toLowerCase();
      const base64 = String(item.base64 || "");
      if (!expectedMime || mimeType !== expectedMime || !base64 || base64.length % 4 !== 0 || !/^[A-Za-z0-9+/]+={0,2}$/.test(base64)) {
        throw invalidAttachment();
      }
      const estimatedBytes = Math.floor(base64.length * 3 / 4) - (base64.endsWith("==") ? 2 : base64.endsWith("=") ? 1 : 0);
      if (estimatedBytes <= 0 || estimatedBytes > MAX_ATTACHMENT_BYTES) throw invalidAttachment();
      const binary = atob(base64);
      const bytes = Uint8Array.from(binary, (character) => character.charCodeAt(0));
      if (bytes.byteLength > MAX_ATTACHMENT_BYTES || !attachmentBytesAreValid(bytes, mimeType)) {
        throw invalidAttachment();
      }

      const directory = `feedback-attachments/${Date.now()}-${crypto.randomUUID()}`;
      const path = `${directory}/${name}`;
      const encodedPath = path.split("/").map(encodeURIComponent).join("/");
      const response = await fetch(`https://api.github.com/repos/${repo}/contents/${encodedPath}`, {
        method: "PUT",
        headers: githubHeaders(env),
        body: JSON.stringify({
          message: `Add private feedback attachment ${name}`,
          content: base64,
        }),
      });
      const result = await response.json().catch(() => ({}));
      const htmlUrl = typeof result.content?.html_url === "string" ? result.content.html_url : "";
      const parsedHtmlUrl = htmlUrl ? new URL(htmlUrl) : null;
      if (!response.ok || !result.content?.sha || !parsedHtmlUrl ||
          parsedHtmlUrl.protocol !== "https:" || parsedHtmlUrl.host !== "github.com" ||
          !parsedHtmlUrl.pathname.toLowerCase().startsWith(`/${repo.toLowerCase()}/blob/`)) {
        throw new Error(`Attachment upload rejected (${response.status})`);
      }
      const uploadedItem = { path, sha: result.content.sha, name, mimeType, url: htmlUrl };
      uploaded.push(uploadedItem);
    }
    return uploaded;
  } catch (error) {
    await deletePrivateAttachments(repo, env, uploaded);
    throw error;
  }
}

async function deletePrivateAttachments(repo, env, attachments) {
  for (const item of attachments) {
    try {
      const encodedPath = item.path.split("/").map(encodeURIComponent).join("/");
      await fetch(`https://api.github.com/repos/${repo}/contents/${encodedPath}`, {
        method: "DELETE",
        headers: githubHeaders(env),
        body: JSON.stringify({ message: `Remove orphaned feedback attachment ${item.name}`, sha: item.sha }),
      });
    } catch {
      // Do not log path, report data, or credentials. The target repo is private and the path is random.
      console.error(JSON.stringify({ event: "feedback_attachment_cleanup_failed" }));
    }
  }
}

async function readRequestTextLimited(request) {
  const reader = request.body?.getReader();
  if (!reader) return "";
  const chunks = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      total += value.byteLength;
      if (total > MAX_BODY_BYTES) {
        await reader.cancel();
        const error = new Error("Payload too large");
        error.name = "PayloadTooLargeError";
        throw error;
      }
      chunks.push(value);
    }
  } finally {
    reader.releaseLock();
  }
  const body = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    body.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return new TextDecoder("utf-8", { fatal: true }).decode(body);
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
        version: "3.1.0",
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
      if (!(await isPrivateInboxRepository(env.PRIVATE_GITHUB_REPO.trim(), env))) {
        return jsonResponse({ ok: false, error: "Private inbox unavailable" }, 503);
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
      rawBody = await readRequestTextLimited(request);
    } catch (error) {
      if (error instanceof Error && error.name === "PayloadTooLargeError") {
        return jsonResponse({ ok: false, error: "Payload too large" }, 413);
      }
      return jsonResponse({ ok: false, error: "Unable to read request body" }, 400);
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
    const appVersion = String(payload.versionName || payload.appVersion || "1.0.0").replace(/[\r\n]+/g, " ").trim().slice(0, 40);
    const deviceSummary = String(payload.deviceSummary || "Android").replace(/[\r\n]+/g, " ").trim().slice(0, 100);

    if (title.length < 3 || description.length < 5) {
      return jsonResponse({ ok: false, error: "Title or description too short" }, 400);
    }
    if (!(await isPrivateInboxRepository(repo, env))) {
      return jsonResponse({ ok: false, error: "Private inbox unavailable" }, 503);
    }

    let uploadedAttachments = [];
    try {
      uploadedAttachments = await uploadPrivateAttachments(repo, env, payload.attachments || []);
    } catch (error) {
      if (error instanceof Error && error.name === "AttachmentValidationError") {
        return jsonResponse({ ok: false, error: "Invalid attachment" }, 400);
      }
      console.error(JSON.stringify({
        event: "github_attachment_upload_rejected",
        errorName: error instanceof Error ? error.name : "UnknownError",
      }));
      return jsonResponse({ ok: false, error: "Attachment upload failed" }, 502);
    }

    const attachmentLines = uploadedAttachments.map((item) => {
      const name = item.name; // Worker-sanitized to a Markdown-safe ASCII filename.
      return item.mimeType.startsWith("image/")
        ? `- ![${name}](${item.url})`
        : `- [${name}](${item.url})`;
    });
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
      ...(attachmentLines.length > 0 ? ["", "### Private attachments", ...attachmentLines] : []),
    ].join("\n");

    let ghResp;
    try {
      ghResp = await fetch(`https://api.github.com/repos/${repo}/issues`, {
        method: "POST",
        headers: githubHeaders(env),
        // Do not assign labels here: GitHub rejects issue creation when either label
        // has not already been created in the private inbox repository.
        body: JSON.stringify({
          title: `[${category}] ${title}`,
          body: issueBody,
        }),
      });
    } catch (error) {
      await deletePrivateAttachments(repo, env, uploadedAttachments);
      console.error(JSON.stringify({
        event: "github_issue_create_unreachable",
        errorName: error instanceof Error ? error.name : "UnknownError",
      }));
      return jsonResponse({ ok: false, error: "Upstream unreachable" }, 502);
    }

    if (!ghResp.ok) {
      await deletePrivateAttachments(repo, env, uploadedAttachments);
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
