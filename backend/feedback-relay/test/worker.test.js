import test from "node:test";
import assert from "node:assert/strict";
import worker from "../worker.js";

const env = {
  PRIVATE_GITHUB_REPO: "owner/private-feedback",
  GITHUB_TOKEN: "test-token",
  APP_INTAKE_KEY: "test-intake-key",
};
const VALID_PNG_BASE64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAAC0lEQVR4nGNgAAIAAAUAAXpeqz8AAAAASUVORK5CYII=";

function makeRequest(body, key = env.APP_INTAKE_KEY) {
  return new Request("https://relay.example/", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-Zabanino-App-Key": key,
    },
    body: JSON.stringify(body),
  });
}

test("health check reports configured status without exposing secrets", async () => {
  const response = await worker.fetch(new Request("https://relay.example/health"), env);
  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), {
    ok: true,
    service: "zabanino-private-feedback-relay",
    version: "3.1.0",
    configured: true,
  });
});

test("authenticated release preflight verifies that the inbox repository is private", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async (url) => {
    assert.equal(url, "https://api.github.com/repos/owner/private-feedback");
    return Response.json({ private: true }, { status: 200 });
  });
  const response = await worker.fetch(new Request("https://relay.example/health", {
    method: "POST",
    headers: { "X-Zabanino-App-Key": env.APP_INTAKE_KEY },
  }), env);

  assert.equal(response.status, 200);
  assert.deepEqual(await response.json(), {
    ok: true,
    service: "zabanino-private-feedback-relay",
    configured: true,
  });
  assert.equal(fetchMock.mock.callCount(), 1);
});

test("release preflight rejects an app key that does not match the relay", async () => {
  const response = await worker.fetch(new Request("https://relay.example/health", {
    method: "POST",
    headers: { "X-Zabanino-App-Key": "wrong-key" },
  }), env);

  assert.equal(response.status, 401);
  assert.deepEqual(await response.json(), { ok: false, error: "Unauthorized" });
});

test("refuses a public inbox repository before creating any report", async (t) => {
  let calls = 0;
  t.mock.method(globalThis, "fetch", async () => {
    calls += 1;
    return Response.json({ private: false }, { status: 200 });
  });

  const response = await worker.fetch(makeRequest({ title: "Private report", description: "Must not be sent to a public repository." }), env);
  assert.equal(response.status, 503);
  assert.deepEqual(await response.json(), { ok: false, error: "Private inbox unavailable" });
  assert.equal(calls, 1);
});

test("creates private inbox issue without depending on pre-created labels", async (t) => {
  let sentIssue;
  t.mock.method(globalThis, "fetch", async (url, options) => {
    if (String(url) === "https://api.github.com/repos/owner/private-feedback") {
      return Response.json({ private: true }, { status: 200 });
    }
    assert.equal(url, "https://api.github.com/repos/owner/private-feedback/issues");
    sentIssue = JSON.parse(options.body);
    return Response.json({ number: 42 }, { status: 201 });
  });

  const response = await worker.fetch(makeRequest({
    title: "Audio playback issue",
    description: "Slow playback is indistinguishable.",
    category: "BUG_REPORT",
    screenContext: "Listening Studio",
    versionName: "3.0.0",
    deviceSummary: "Android test device",
  }), env);

  assert.equal(response.status, 201);
  assert.deepEqual(await response.json(), { ok: true, reference: "ZBN-42" });
  assert.equal(sentIssue.title, "[BUG_REPORT] Audio playback issue");
  assert.ok(sentIssue.body.includes("**App Version**: 3.0.0"));
  assert.equal("labels" in sentIssue, false);
});

test("uploads allowed attachment to private repo and links it in the private issue", async (t) => {
  const calls = [];
  t.mock.method(globalThis, "fetch", async (url, options) => {
    calls.push({ url: String(url), options });
    if (String(url) === "https://api.github.com/repos/owner/private-feedback") {
      return Response.json({ private: true }, { status: 200 });
    }
    if (String(url).includes("/contents/")) {
      return Response.json({
        content: {
          sha: "private-file-sha",
          html_url: "https://github.com/owner/private-feedback/blob/main/feedback-attachments/opaque/screen.png",
        },
      }, { status: 201 });
    }
    return Response.json({ number: 43 }, { status: 201 });
  });

  const png = VALID_PNG_BASE64;
  const response = await worker.fetch(makeRequest({
    title: "Screenshot report",
    description: "Please inspect this screen.",
    attachments: [{ name: "screen shot.png", mimeType: "image/png", base64: png }],
  }), env);

  assert.equal(response.status, 201);
  assert.deepEqual(await response.json(), { ok: true, reference: "ZBN-43" });
  assert.equal(calls.length, 3);
  assert.equal(calls[0].options.method, "GET");
  assert.equal(calls[1].options.method, "PUT");
  assert.ok(calls[1].url.startsWith("https://api.github.com/repos/owner/private-feedback/contents/feedback-attachments/"));
  assert.equal(calls[1].options.headers.Authorization, "Bearer test-token");
  const issue = JSON.parse(calls[2].options.body);
  assert.ok(issue.body.includes("### Private attachments"));
  assert.ok(issue.body.includes("![screen_shot.png](https://github.com/owner/private-feedback/blob/main/feedback-attachments/opaque/screen.png)"));
});

test("rejects attachment type mismatch before calling GitHub", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async (url) => {
    if (String(url) === "https://api.github.com/repos/owner/private-feedback") {
      return Response.json({ private: true }, { status: 200 });
    }
    throw new Error("GitHub must not receive an invalid attachment");
  });
  const response = await worker.fetch(makeRequest({
    title: "Invalid attachment",
    description: "The file is not a PNG.",
    attachments: [{ name: "screen.png", mimeType: "image/png", base64: Buffer.from("not png").toString("base64") }],
  }), env);

  assert.equal(response.status, 400);
  assert.deepEqual(await response.json(), { ok: false, error: "Invalid attachment" });
  assert.equal(fetchMock.mock.callCount(), 1);
});

test("enforces the attachment count before uploading any file", async (t) => {
  let githubCalls = 0;
  t.mock.method(globalThis, "fetch", async () => {
    githubCalls += 1;
    return Response.json({ private: true }, { status: 200 });
  });
  const png = VALID_PNG_BASE64;
  const attachments = Array.from({ length: 4 }, (_, index) => ({ name: `screen-${index}.png`, mimeType: "image/png", base64: png }));
  const response = await worker.fetch(makeRequest({ title: "Too many files", description: "Only three files are permitted.", attachments }), env);
  assert.equal(response.status, 400);
  assert.equal(githubCalls, 1); // private-repo check only; no file or issue upload
});

test("rejects a request above the bounded payload size without contacting GitHub", async () => {
  const response = await worker.fetch(makeRequest({
    title: "Oversized payload",
    description: "x".repeat(5 * 1024 * 1024),
  }), env);
  assert.equal(response.status, 413);
  assert.deepEqual(await response.json(), { ok: false, error: "Payload too large" });
});

test("removes an uploaded private file if issue creation fails", async (t) => {
  const calls = [];
  t.mock.method(globalThis, "fetch", async (url, options) => {
    calls.push({ url: String(url), options });
    if (String(url) === "https://api.github.com/repos/owner/private-feedback") {
      return Response.json({ private: true }, { status: 200 });
    }
    if (options.method === "PUT") {
      return Response.json({ content: { sha: "orphan-sha", html_url: "https://github.com/owner/private-feedback/blob/main/feedback-attachments/opaque/screen.png" } }, { status: 201 });
    }
    if (options.method === "DELETE") return Response.json({ commit: { sha: "cleanup" } }, { status: 200 });
    return Response.json({ message: "permission denied" }, { status: 403 });
  });

  const png = VALID_PNG_BASE64;
  const response = await worker.fetch(makeRequest({
    title: "Failure cleanup",
    description: "Issue creation is intentionally rejected.",
    attachments: [{ name: "screen.png", mimeType: "image/png", base64: png }],
  }), env);

  assert.equal(response.status, 502);
  assert.ok(calls.some((call) => call.options.method === "DELETE"));
});

test("rejects a mismatched intake key without contacting GitHub", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async () => {
    throw new Error("GitHub must not be called for unauthorized requests");
  });
  const response = await worker.fetch(makeRequest({ title: "A bug", description: "Details" }, "wrong-key"), env);
  assert.equal(response.status, 401);
  assert.deepEqual(await response.json(), { ok: false, error: "Unauthorized" });
  assert.equal(fetchMock.mock.callCount(), 0);
});

test("logs safe upstream status details when GitHub rejects issue creation", async (t) => {
  const logs = [];
  t.mock.method(console, "error", (line) => logs.push(line));
  t.mock.method(globalThis, "fetch", async (url) => {
    if (String(url) === "https://api.github.com/repos/owner/private-feedback") {
      return Response.json({ private: true }, { status: 200 });
    }
    return Response.json(
      { message: "Resource not accessible by integration" },
      { status: 403, headers: { "x-github-request-id": "safe-request-id" } },
    );
  });

  const response = await worker.fetch(makeRequest({
    title: "A safe test title",
    description: "A safe test report body",
  }), env);

  assert.equal(response.status, 502);
  assert.deepEqual(await response.json(), { ok: false, error: "Upstream error" });
  assert.equal(logs.length, 1);
  assert.deepEqual(JSON.parse(logs[0]), {
    event: "github_issue_create_rejected",
    upstreamStatus: 403,
    githubRequestId: "safe-request-id",
  });
  assert.equal(logs[0].includes("test-token"), false);
  assert.equal(logs[0].includes("A safe test report body"), false);
});

test("rejects incomplete reports before opening a GitHub issue", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async () => Response.json({ number: 1 }, { status: 201 }));
  const response = await worker.fetch(makeRequest({ title: "x", description: "tiny" }), env);
  assert.equal(response.status, 400);
  assert.equal(fetchMock.mock.callCount(), 0);
});
