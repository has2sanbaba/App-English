import test from "node:test";
import assert from "node:assert/strict";
import worker from "../worker.js";

const env = {
  PRIVATE_GITHUB_REPO: "owner/private-feedback",
  GITHUB_TOKEN: "test-token",
  APP_INTAKE_KEY: "test-intake-key",
};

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
    version: "3.0.0",
    configured: true,
  });
});

test("authenticated release preflight confirms the app key without creating an issue", async (t) => {
  const fetchMock = t.mock.method(globalThis, "fetch", async () => {
    throw new Error("Health preflight must not contact GitHub");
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
  assert.equal(fetchMock.mock.callCount(), 0);
});

test("release preflight rejects an app key that does not match the relay", async () => {
  const response = await worker.fetch(new Request("https://relay.example/health", {
    method: "POST",
    headers: { "X-Zabanino-App-Key": "wrong-key" },
  }), env);

  assert.equal(response.status, 401);
  assert.deepEqual(await response.json(), { ok: false, error: "Unauthorized" });
});

test("creates private inbox issue without depending on pre-created labels", async (t) => {
  let sentIssue;
  t.mock.method(globalThis, "fetch", async (url, options) => {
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
  t.mock.method(globalThis, "fetch", async () => Response.json(
    { message: "Resource not accessible by integration" },
    { status: 403, headers: { "x-github-request-id": "safe-request-id" } },
  ));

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
