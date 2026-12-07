# Zabanino Private Feedback Relay (Cloudflare Worker)

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

A 100% self-contained Cloudflare Worker that receives anonymous bug reports & suggestions from the **Zabanino (زبانینو)** Android app (`app.zabanino.kids`) and creates private GitHub Issues inside a developer-only **private** repository.

## One-Click Deploy (Recommended)

Click the **Deploy to Cloudflare** button above. Cloudflare automatically clones this folder, creates the Worker, and prompts you to enter the 3 required values right inside the deployment form:

| Field | Type | Description |
| --- | --- | --- |
| `PRIVATE_GITHUB_REPO` | Environment Variable | Your **PRIVATE** GitHub repository (`owner/repo`, e.g. `has2sanbaba/zabanino-private-feedback`). |
| `GITHUB_TOKEN` | Encrypted Secret | Fine-grained GitHub Personal Access Token with **only** `Issues: Read and write` on `PRIVATE_GITHUB_REPO`. |
| `APP_INTAKE_KEY` | Encrypted Secret | Strong random 32+ character key (also copy into GitHub Actions Secret `ZABANINO_FEEDBACK_APP_KEY`). |

After deployment finishes, copy your Worker URL (`https://zabanino-private-feedback-relay.<subdomain>.workers.dev`) into GitHub Actions Secret `ZABANINO_FEEDBACK_ENDPOINT_URL`!

- Public health check endpoint: `GET /health` -> returns `{"ok": true, "service": "zabanino-private-feedback-relay", "version": "3.0.0", "configured": true}`.
- Authenticated release preflight: `POST /health` with `X-Zabanino-App-Key` -> validates the configured app key without creating a feedback issue. Deploy the current `worker.js` before running the signed release workflow; an older deployed Worker may treat the empty POST body as an invalid feedback submission (HTTP 400). The GitHub Actions endpoint secret may contain the Worker base URL or that URL followed by `/health`; the Android client normalizes either form back to the report submission URL before posting feedback.
- Live end-to-end check: manually run **Private Feedback Relay — Live Smoke Test** in GitHub Actions. It invokes the app's actual `PrivateFeedbackClient` with `ZABANINO_FEEDBACK_ENDPOINT_URL` and `ZABANINO_FEEDBACK_APP_KEY`, then verifies a `ZBN-…` reference. Each successful run creates one clearly labeled synthetic issue in the private inbox; the Worker keeps its GitHub token only in Cloudflare secrets. The workflow does not print the app key or report payload.
- Full Persian step-by-step setup guide: [`docs/private-feedback-setup-fa.md`](../../docs/private-feedback-setup-fa.md).
