# Shared commit message validation for Husky hooks.
# Usage: . "$(dirname "$0")/validate-commit-message.sh"
# validate_commit_message "feat(GH-1): summary"

validate_commit_message() {
  commit_msg=$1

  RED='\033[0;31m'
  GREEN='\033[0;32m'
  NC='\033[0m'

  if [ -f .git/MERGE_HEAD ] || echo "$commit_msg" | grep -qE '^Merge '; then
    printf "${GREEN}✓ Merge commit message accepted.${NC}\n"
    return 0
  fi

  # Same shape as it-at-m/eappointment, with GH and CMS scopes.
  # feat(GH-1): summary
  # fix(CMS-2): summary
  # feat(GH-1 CMS-2): fix(GH-3): summary
  valid_types="feat|fix|clean|chore|docs|test"
  valid_projects="GH|CMS"
  ref="($valid_projects)(-[0-9]+)?"
  scope="$ref( $ref)*"
  prefix="($valid_types)\\($scope\\): "
  pattern="^($prefix)+.+"

  if echo "$commit_msg" | grep -qE "$pattern"; then
    printf "${GREEN}✓ Commit message format is valid.${NC}\n"
    return 0
  fi

  printf "${RED}✗ Invalid commit message format!${NC}\n"
  echo ""
  echo "Commit messages must follow the conventional commits format:"
  echo "  type(PROJECT-123): commit message"
  echo "  type(PROJECT): commit message"
  echo "  type(PROJECT-1 PROJECT-2): commit message"
  echo "  type(PROJECT-1 PROJECT-2): type(PROJECT-3): commit message"
  echo ""
  echo "Valid types: feat, fix, clean, chore, docs, test"
  echo "Valid projects: GH, CMS (must be uppercase)"
  echo "Ticket number is optional (e.g., GH-1 or just GH)"
  echo "Multiple tickets/projects may be space-separated in one scope"
  echo "Multiple type(scope): prefixes may be chained before the summary"
  echo ""
  echo "Examples:"
  echo "  feat(GH-1): land architecture docs"
  echo "  fix(GH-8): hide draft pages from the public site"
  echo "  docs(CMS): document commit message convention"
  echo "  chore(GH): update GitHub Actions"
  echo "  feat(GH-36 GH-37): add dashboard and settings"
  echo "  feat(CMS-1): fix(GH-2): shared setup change"
  echo ""
  echo "See docs/contributing/commit-messages.md"
  echo ""
  echo "Your commit message:"
  echo "  $commit_msg"
  return 1
}
