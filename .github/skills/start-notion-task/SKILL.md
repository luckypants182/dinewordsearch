---
name: start-notion-task
description: Look up a Dine Word Search task in Notion, summarize it, and create and push its named Git branch from develop. Use when the user asks to start or pull down a task by name or task ID.
---

# Start a Notion task

Use the Dine Word Search Kanban Board data source:
`collection://b576c81a-e6c2-8379-8fca-87073469ca79`.

1. Search the board for the task name or ID supplied by the user. Fetch the
   matching task page and read its properties and content. If there are multiple
   plausible matches, ask the user which one to use; if none match, say so and
   stop. Do not select a task from another board.
2. Summarize the task's goal, relevant work, acceptance criteria, status, and
   any dependencies or uncertainties. Include a link to the Notion task. Do
   not change the task or start implementing it unless the user asks.
3. Use the exact value of the task's `Branch Name` property. It is a formula,
   and Notion tools may return a `formulaResult://` reference rather than the
   calculated value. If the actual value is unavailable or empty, ask the user
   to copy the branch name from Notion. Never use the formula reference as a
   branch name or guess the result from the task title.
4. Inspect the worktree and current branch before switching. If there are
   uncommitted changes, ask how to proceed without discarding or stashing them.
   Validate the requested branch name with `git check-ref-format --branch`.
5. Fetch `develop` from `origin` and confirm `origin/develop` exists. Check
   whether the exact branch name already exists locally or on the remote. If
   it does, ask the user how to proceed; do not overwrite or reset it. If the
   fetch or remote check fails, report the error and stop.
6. Create and switch to the new local branch at the freshly fetched
   `origin/develop` commit. Verify the current branch and its starting commit.
7. Push the new branch to `origin` and set its upstream with
   `git push --set-upstream origin <branch>`. If the push fails, report the
   error and stop; do not delete or reset the local branch. Confirm the
   upstream is set and report the branch name alongside the task summary.
