# Zabanino Private Feedback Relay (Cloudflare Worker)

[![Deploy to Cloudflare](https://deploy.workers.cloudflare.com/button)](https://deploy.workers.cloudflare.com/?url=https://github.com/has2sanbaba/App-English/tree/main/backend/feedback-relay)

A self-contained Cloudflare Worker that receives anonymous bug reports & suggestions from the **Zabanino (زبانینو)** Android app (`app.zabanino.kids`) and creates issues plus optional private attachment files inside a developer-only **private** repository.

Attachments are committed to `feedback-attachments/` in that private inbox and linked from the issue. The Worker accepts at most 3 files, each at most 1 MiB (3 MiB total): PNG/JPG/JPEG/GIF, PDF, TXT/LOG, JSON, or CSV. Files are checked against their extension, MIME type, and basic binary signatures for image/PDF formats. They persist in Git history until a maintainer removes them; links require private-repository access. If issue creation fails after a file commit, the Worker attempts to remove the file from the branch tip, but Git history can still retain that blob in the private repository.

## One-Click Deploy (Recommended)

Click the **Deploy to Cloudflare** button above. Cloudflare automatically clones this folder, creates the Worker, and prompts you to enter the 3 required values right inside the deployment form:

| Field | Type | Description |
| --- | --- | --- |
| `PRIVATE_GITHUB_REPO` | Environment Variable | Your **PRIVATE** GitHub repository (`owner/repo`, e.g. `has2sanbaba/zabanino-private-feedback`). |
| `GITHUB_TOKEN` | Encrypted Secret | Fine-grained GitHub token scoped **only** to `PRIVATE_GITHUB_REPO` with `Issues: Read and write` and `Contents: Read and write`. The Worker checks that the target repo is private before accepting reports. |
| `APP_INTAKE_KEY` | Encrypted Secret | Strong random 32+ character key (also copy into GitHub Actions Secret `ZABANINO_FEEDBACK_APP_KEY`). |

After deployment finishes, copy your Worker URL (`https://zabanino-private-feedback-relay.<subdomain>.workers.dev`) into GitHub Actions Secret `ZABANINO_FEEDBACK_ENDPOINT_URL`!

- Public health check endpoint: `GET /health` -> returns `{"ok": true, "service": "zabanino-private-feedback-relay", "version": "3.1.0", "configured": true}`.
- Authenticated release preflight: `POST /health` with `X-Zabanino-App-Key` -> validates the app key and confirms the configured inbox exists and is private; it creates no issue. It does **not** test the token's `Contents: write` permission; the live smoke test now uploads a tiny synthetic image to exercise that path. The GitHub Actions endpoint secret may contain the Worker base URL or that URL followed by `/health`; the Android client normalizes either form before posting feedback.
- Live end-to-end check: manually run **Private Feedback Relay — Live Smoke Test** in GitHub Actions. It invokes the app's actual `PrivateFeedbackClient` with `ZABANINO_FEEDBACK_ENDPOINT_URL` and `ZABANINO_FEEDBACK_APP_KEY`, then verifies a `ZBN-…` reference. Each successful run creates one clearly labeled synthetic issue and one tiny generated PNG in the private inbox; the Worker keeps its GitHub token only in Cloudflare secrets. The workflow does not print the app key or report payload.
- Full Persian step-by-step setup guide: [`docs/private-feedback-setup-fa.md`](../../docs/private-feedback-setup-fa.md).
