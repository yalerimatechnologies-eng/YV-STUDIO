# Development guide

Code is written in Termux. Builds run on GitHub Actions.

1. Edit files in `~/yalerima-vyra`.
2. Commit and push changes:
   `git add -A && git commit -m "message" && git push`
3. Monitor the workflow:
   `gh run watch`
4. Download the APK artifact:
   `gh run download -n yv-studio-debug-apk`

Never commit keystores, `.env` files or API keys (see `.gitignore`).
