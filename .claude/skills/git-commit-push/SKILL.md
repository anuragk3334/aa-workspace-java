---
name: git-commit-push
description: Commit staged/unstaged changes and push to the GitHub remote (origin). Use whenever the user asks to commit, push, save to GitHub, or sync changes. Always ask first whether to commit on a new feature/* branch or directly on main.
---

# Git Commit & Push

Standard workflow for committing changes in this repository and pushing them to
`origin` (https://github.com/anuragk3334/aa-workspace-java.git).

## Step 0 — ALWAYS ask about the branch first

Before staging or committing, ask the user this question (use the
`AskUserQuestion` tool):

> **Where should this commit go?**
> - **Feature branch** — create a new `feature/<name>` branch and commit there (safer; enables a PR/review).
> - **main** — commit directly on the `main` branch.

Do not proceed until the user answers. If they pick a feature branch, ask for or
propose a short kebab-case name and create it with:

```bash
git switch -c feature/<name>
```

If they pick `main`, make sure you are on `main` first (`git switch main`).

## Step 1 — Review what will be committed

```bash
git status
git diff --stat
```

- Confirm no secrets, `.env` files, `node_modules/`, or `target/` are staged.
  These are covered by `.gitignore`; if any appear, stop and flag it.
- If nothing has changed, tell the user there is nothing to commit and stop.

## Step 2 — Stage changes

```bash
git add -A
```

Prefer staging only the relevant files if the user asked for a scoped commit.

## Step 3 — Commit

Write a clear, conventional commit message (imperative mood, ~50-char subject,
optional body explaining *why*). End the message with the Co-Authored-By trailer:

```bash
git commit -m "$(cat <<'EOF'
<type>: <short summary>

<optional body explaining what and why>

Co-Authored-By: Claude Opus 4.8 <noreply@anthropic.com>
EOF
)"
```

Common `<type>` values: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`.

## Step 4 — Push

**On `main`:**

```bash
git push origin main
```

**On a new feature branch** (sets upstream on first push):

```bash
git push -u origin feature/<name>
```

## Step 5 — Report the result

- Confirm the branch, commit hash, and that the push succeeded.
- If it was a feature branch, offer to open a Pull Request against `main`
  (e.g. `gh pr create --base main --fill`).

## Troubleshooting

- **Rejected (non-fast-forward):** the remote has commits you don't. Run
  `git pull --rebase origin <branch>`, resolve any conflicts, then push again.
- **Auth prompt / 403:** the user must authenticate with a GitHub **personal
  access token** (not their account password) over HTTPS, or use `gh auth login`.
- **Detached HEAD / wrong branch:** run `git switch main` (or the intended
  branch) before committing.

## Guardrails

- Never force-push (`--push --force`) unless the user explicitly asks and
  understands the consequences.
- Never skip hooks (`--no-verify`) unless explicitly requested.
- Never commit secrets or credentials; if you spot any, stop and warn the user.