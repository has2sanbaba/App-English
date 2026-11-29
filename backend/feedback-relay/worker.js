/**
 * Zabanino (زبانینو) — Private GitHub Issue Feedback Relay (Cloudflare Worker)
 *
 * Security Architecture:
 * - Zero GitHub tokens are EVER embedded in the Android APK.
 * - The APK sends an HTTPS POST to this Worker with an optional shared intake header
 *   (X-Zabanino-App-Key).
 * - This Worker holds a Fine-Grained GitHub Personal Access Token (Issues: Read & Write ONLY)
 *   as an encrypted Cloudflare Secret (env.GITHUB_TOKEN) and creates a PRIVATE issue inside
 *   your PRIVATE triage repository (e.g. has2sanbaba/zabanino-private-feedback).
 * - Public users NEVER see any submitted bug reports or suggestions!
 */

const CATEGORY_LABELS = {
  BUG_REPORT: ["bug", "triage"],
  FEATURE_SUGGESTION: ["enhancement", "suggestion"],
  CONTENT_CORRECTION: ["content", "curriculum"],
  UI_IMPROVEMENT: ["ui-ux", "polish"],
};

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204 });
    }
    if (request.method !== "POST") {
      return jsonResponse({ ok: false, error: "Method not allowed" }, 405);
    }

    // Optional lightweight intake key check to block random bots
    if (env.APP_INTAKE_KEY) {
      const provided = request.headers.get("X-Zabanino-App-Key") || "";
      if (provided !== env.APP_INTAKE_KEY) {
        return jsonResponse({ ok: false, error: "Unauthorized" }, 401);
      }
    }

    let payload;
    try {
      payload = await request.json();
    } catch {
      return jsonResponse({ ok: false, error: "Invalid JSON" }, 400);
    }

    const title = String(payload.title || "").trim().slice(0, 120);
    const description = String(payload.description || "").trim().slice(0, 4000);
    const category = String(payload.category || "BUG_REPORT").trim();
    const versionName = String(payload.versionName || "unknown").slice(0, 32);
    const versionCode = Number(payload.versionCode || 0);
    const screenContext = String(payload.screenContext || "General").slice(0, 120);
    const deviceSummary = String(payload.deviceSummary || "Unknown Android").slice(0, 160);

    if (title.length < 3 || description.length < 5) {
      return jsonResponse({ ok: false, error: "Title and description are required" }, 400);
    }

    const targetRepo = env.PRIVATE_GITHUB_REPO; // e.g. "has2sanbaba/zabanino-private-feedback"
    if (!targetRepo || !env.GITHUB_TOKEN) {
      return jsonResponse({ ok: false, error: "Relay secrets not configured" }, 500);
    }

    const labels = CATEGORY_LABELS[category] || ["feedback"];
    const issueBody = [
      "### گزارش خصوصی ارسالی از داخل برنامه زبانینو (Zabanino)",
      "",
      `- **دسته‌بندی (Category):** \`${category}\``,
      `- **نسخه برنامه (Version):** \`v${versionName} (${versionCode})\``,
      `- **بخش مربوطه (Section):** ${screenContext}`,
      `- **مشخصات فنی ناشناس دستگاه:** ${deviceSummary}`,
      "",
      "---",
      "",
      "### شرح کاربر / والدین:",
      description,
    ].join("\n");

    const ghResponse = await fetch(`https://api.github.com/repos/${targetRepo}/issues`, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${env.GITHUB_TOKEN}`,
        Accept: "application/vnd.github+json",
        "User-Agent": "Zabanino-Private-Feedback-Relay/1.0",
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        title: `[${category}] ${title}`,
        body: issueBody,
        labels,
      }),
    });

    if (!ghResponse.ok) {
      return jsonResponse({ ok: false, error: `GitHub API error (${ghResponse.status})` }, 502);
    }

    const created = await ghResponse.json();
    return jsonResponse(
      {
        ok: true,
        reference: `ZBN-${created.number}`,
      },
      201
    );
  },
};

function jsonResponse(obj, status = 200) {
  return new Response(JSON.stringify(obj), {
    status,
    headers: { "Content-Type": "application/json; charset=utf-8" },
  });
}
