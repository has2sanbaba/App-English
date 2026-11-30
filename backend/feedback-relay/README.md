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

- Health check endpoint: `GET /health` -> returns `{"ok": true, "service": "zabanino-private-feedback-relay", "version": "3.0.0", "configured": true}`.
- Full Persian step-by-step setup guide: [`docs/private-feedback-setup-fa.md`](../../docs/private-feedback-setup-fa.md).
