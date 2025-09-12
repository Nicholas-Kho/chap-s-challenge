# SWEN225 Project Team 16 Project Contributing Guidelines

## Contributing Code

We use Conventional Commits for all commits.

### Format:

- **Fix**: A commit of the type `fix` patches a bug in the codebase.
- **Feat**: A commit of the type `feat` introduces a new feature to the
  codebase.
- **BREAKING CHANGE**: A commit that has a footer `BREAKING CHANGE:`, or
  appends a `!` after the type/scope, introduces a breaking API change.
    - A BREAKING CHANGE can be part of commits of any type.
- **Commit Types**: Types other than `fix:` and `feat:` are allowed:
    - `build:`, `chore:`, `ci:`, `docs:`, `style:`,
      `refactor:`, `perf:`, `test:`, and others.
- **Scope**: A scope may be provided to a commit’s type, to provide
  additional contextual information and is contained within parentheses.
    - e.g., `feat(parser): add ability to parse arrays`.

## Setting Up the Project

To get started contributing:

1. **Install Python**: [python](https://www.python.org/downloads/)

2. **Clone the repository:** [swen225-project](https://gitlab.ecs.vuw.ac.nz/course-work/swen225/2025/project1/team16/swen225-project)

3. **Install dependencies**: `pip install -r requirements.txt`

4. **Open the project in an editor of your choice.**

5. **Set up the build step:** Edit "Run" button configuration to specify
       which Gradle task to execute, e.g., `build`, `run`, `test`.

## Best Practices

### Introduction

We follow structured workflows and Java-specific conventions to keep the
project maintainable.

### Issue Template

- Please use type **Issue** for parent issues - Issue > Task
- Use type **Task** for child issues - tasks will not show in the Issue
  Boards.

When creating a new issue, always:
- **Add the date**
- **Add a weighting** (use the table below)
- **Add the parent issue** if this is a subset/child
- **Add appropriate tags/labels** (e.g., `Convention::`, `Module::`)
- **Add a milestone**

## Conventional Commit Tags

 - `convention::feat` (Feature)
A new feature for the user.
Example: `feat: add login system`

- `convention::fix` (Bug Fix)
A bug fix, something that corrects existing behavior.
Example: fix: `resolve crash when saving profile`

- `convention::chore`
Routine tasks or maintenance that don’t affect user-facing features.
Example: chore: `update dependencies`

- `convention::ci` (Continuous Integration)
Changes to the CI/CD pipeline (e.g., GitHub Actions, Jenkins, Travis).
Example: ci: `add Node 20 to test matrix`

- `convention::docs` (Documentation)
Changes to documentation only.
Example: docs: `improve README setup instructions`

- `convention::refactor`
Code changes that neither fix a bug nor add a feature, but improve structure/readability/maintainability.
Example: refactor: `simplify login validation logic`

- `convention::test`
Adding or modifying tests, without changing production code.
Example: test: `add unit tests for user service`

## Working on an Issue

### Create Branch
- Open branch from the issue that you wish to work with

### Switch to the Remote Branch
```shell
git fetch origin  # Update Remote Branches
git switch -c branch-name  # Create local branch from the remote + move to it
```

### Check your local branches
```shell
git branch -a
```

### Adding code to the local branch repository
```shell
git add .
git commit -am "Message"
```

### Pushing to the remote branch
```
git push
```

### Merging with Main
Create a merge request and use GitLab's feature
