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

1. **Clone the repository:** [swen225-project](https://gitlab.ecs.vuw.ac.nz/course-work/swen225/2025/project1/team16/swen225-project)

2. **Open the project in an editor of your choice**

## Best Practices

### Introduction

We follow structured workflows and Java-specific conventions to keep the
project maintainable.

### Project Organization

- Follow the folder structure consistently.

#### Organization

```
```

### Issue Template

- Please use type **Issue** for parent issues - Issue > Task
- Use type **Task** for child issues - tasks will not show in the Issue Boards.

When creating a new issue, always:
- **Add the date**
- **Add a weighting** (use the table below)
- **Add the parent issue** if this is a subset/child
- **Add appropriate tags/labels** (e.g., `Convention::`, `Module::`)
- **Add a milestone**

