#!/usr/bin/env sh
set -eu

REPOSITORY="${1:-CyberRauber/HaverstJava}"
if ! printf '%s' "$REPOSITORY" | grep -Eq '^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$'; then
  echo "Uso: ./tools/publish-to-github.sh [USUARIO/REPOSITORIO]" >&2
  exit 2
fi

command -v gh >/dev/null 2>&1 || { echo "GitHub CLI (gh) não encontrado. No Termux: pkg install gh" >&2; exit 2; }
command -v git >/dev/null 2>&1 || { echo "Git não encontrado. No Termux: pkg install git" >&2; exit 2; }

gh auth status >/dev/null
gh auth setup-git

SOURCE_DIR="$(pwd)"
REMOTE="https://github.com/${REPOSITORY}.git"
LOGIN="$(gh api user --jq .login)"
USER_ID="$(gh api user --jq .id)"
git config --global user.name "$LOGIN"
git config --global user.email "${USER_ID}+${LOGIN}@users.noreply.github.com"

# Preserve the remote's first commit (the repository may already contain a README).
if [ ! -d "$SOURCE_DIR/.git" ]; then
  TEMP_DIR="$(mktemp -d)"
  trap 'rm -rf "$TEMP_DIR"' EXIT HUP INT TERM
  git clone "$REMOTE" "$TEMP_DIR/repo"
  mv "$TEMP_DIR/repo/.git" "$SOURCE_DIR/.git"
  rm -rf "$TEMP_DIR"
  trap - EXIT HUP INT TERM
fi

if git -C "$SOURCE_DIR" remote get-url origin >/dev/null 2>&1; then
  git -C "$SOURCE_DIR" remote set-url origin "$REMOTE"
else
  git -C "$SOURCE_DIR" remote add origin "$REMOTE"
fi

git -C "$SOURCE_DIR" fetch origin main
git -C "$SOURCE_DIR" branch -M main
git -C "$SOURCE_DIR" add -A
if ! git -C "$SOURCE_DIR" diff --cached --quiet; then
  git -C "$SOURCE_DIR" commit -m "Publish Nexo Rural 0.3.1"
fi

git -C "$SOURCE_DIR" pull --rebase --autostash origin main
git -C "$SOURCE_DIR" push -u origin main

echo "Código enviado para https://github.com/${REPOSITORY}"
echo "O GitHub Actions iniciará o build do APK automaticamente."
