# Day 16 – Git Fundamentals 

## 1. Objective

- Understand Git and version control.
- Initialize and clone repositories.
- Stage, commit, push and pull changes.
- Create and configure `.gitignore`.
- Set up SSH authentication with GitHub.
- Practise undoing Git changes.

## 2. Git Commands – Quick Reference

### A. Initial Configuration

| Command | Meaning |
|---|---|
| `git --version` | Check Git version |
| `git config --global user.name "Your Name"` | Set Git username |
| `git config --global user.email "you@example.com"` | Set Git email |
| `git config --global init.defaultBranch main` | Set default branch name |
| `git config --global --list` | View global configuration |

### B. Repository Management

| Command | Meaning |
|---|---|
| `git init` | Initialize a new repository |
| `git clone URL` | Copy an existing repository |
| `git status` | Check modified, staged and untracked files |
| `git remote -v` | View remote repository URLs |
| `git remote add origin URL` | Connect GitHub repository |

### C. Staging and Committing

| Command | Meaning |
|---|---|
| `git add filename` | Stage a specific file |
| `git add .` | Stage changes in current directory |
| `git add -A` | Stage all repository changes |
| `git commit -m "message"` | Save staged changes |
| `git log` | View commit history |
| `git log --oneline --graph` | View compact commit history |

### D. Checking Changes

| Command | Meaning |
|---|---|
| `git diff` | View unstaged changes |
| `git diff --staged` | View staged changes |
| `git status` | Check current repository state |

### E. Remote Operations

| Command | Meaning |
|---|---|
| `git push -u origin main` | Push commits and set upstream |
| `git push` | Push new commits |
| `git pull` | Fetch and integrate remote changes |
| `git fetch` | Download remote changes without merging |
| `git clone URL` | Download an existing repository |

## 3. Undoing Git Changes

| Command | Meaning |
|---|---|
| `git restore --staged file` | Unstage a file |
| `git restore file` | Discard unstaged changes |
| `git commit --amend -m "message"` | Change the last commit |
| `git revert COMMIT_ID` | Reverse a commit safely |
| `git reset --soft HEAD~1` | Undo last commit, keep changes staged |
| `git reset --mixed HEAD~1` | Undo last commit, keep changes unstaged |
| `git reset --hard HEAD~1` | Undo last commit and discard tracked changes |
| `git stash` | Temporarily save changes |
| `git stash pop` | Restore stashed changes |

**Note:** Avoid `git reset --hard` on shared branches. It can discard work.

## 4. .gitignore Configuration

Create a `.gitignore` file in the project root.

```gitignore
# Java / Maven
target/
*.class
*.log

# IDE
.idea/
*.iml/
.vscode/

# Secrets and environment
.env
application-local.properties

# Node
node_modules/
dist/
```

**Useful commands:**

| Command | Meaning |
|---|---|
| `git status --ignored` | Display ignored files |
| `git check-ignore -v filename` | Check why a file is ignored |
| `git rm --cached filename` | Remove a tracked file from Git without deleting the local file |

**Important:** Files already committed remain in Git history even after adding them to `.gitignore`.

## 5. SSH Authentication with GitHub

### Step 1: Generate SSH Key

```bash
ssh-keygen -t ed25519 -C "you@example.com"
```

Generates a public and private SSH key pair. Press Enter to accept the default location.

### Step 2: Start SSH Agent (Git Bash)

```bash
eval "$(ssh-agent -s)"
```

Starts the SSH authentication agent.

### Step 3: Add Private Key to Agent

```bash
ssh-add ~/.ssh/id_ed25519
```

Loads your private key into the SSH agent.

### Step 4: Display Public Key

```bash
cat ~/.ssh/id_ed25519.pub
```

Copies the public key content. Never share your private key.

### Step 5: Add Key to GitHub

GitHub → Settings → SSH and GPG keys → New SSH key → Paste public key → Add SSH key.

### Step 6: Test SSH Connection

```bash
ssh -T git@github.com
```

Expected result:

```text
Hi username! You've successfully authenticated,
but GitHub does not provide shell access.
```

### Step 7: Clone Using SSH

```bash
git clone git@github.com:username/repository.git
```

### Step 8: Push Changes

```bash
git add .
git commit -m "Add practice changes"
git push
```

## 6. Hands-on Practice

### Practice 1 – Create a Repository

1. Create a folder named `Git-Practice`.
2. Initialize a Git repository.
3. Create three files:
   - `Student.java`
   - `Main.java`
   - `README.md`
4. Commit each file separately.
5. View the commit history using `git log --oneline --graph`.

**Expected:** Three separate commits.

### Practice 2 – Create .gitignore

1. Create a `.gitignore` file for a Maven project.
2. Add `target/`, `*.class`, `.env`, `.idea/` and `.vscode/`.
3. Create a sample `target/` directory.
4. Verify that it is ignored using:

```bash
git status --ignored
```

**Expected:** `target/` should appear as an ignored directory, not as an untracked file.

### Practice 3 – GitHub and SSH

1. Generate an SSH key.
2. Add the public key to GitHub.
3. Test SSH authentication.
4. Create a GitHub repository.
5. Clone the repository using SSH.
6. Create or modify a file.
7. Stage, commit and push the changes.

**Expected:** Successfully push changes to GitHub using SSH.

### Practice 4 – Accidentally Commit .env

1. Create a sample `.env` file using dummy credentials.
2. Accidentally stage and commit it.
3. Add `.env` to `.gitignore`.
4. Remove it from Git tracking.

```bash
git rm --cached .env
git add .gitignore
git commit -m "Stop tracking environment file"
```

**Answer these questions:**

- Why doesn't `.gitignore` remove an already committed file?
- What does `git rm --cached` do?
- What happens to the local `.env` file?
- What should you do if real passwords or API keys were committed?

**Expected:** The file is no longer tracked in the latest commit, but previous history may still contain it. Immediately rotate any exposed credentials and clean repository history if necessary.

## 7. Good Git Practices

- Make small and meaningful commits.
- Use clear commit messages: `Add login validation`.
- Pull remote changes before pushing when collaborating.
- Never commit generated files or secrets.
- Check `git status` before committing.
- Avoid destructive commands unless you understand their impact.

## 8. Completion Checklist

- [ ] Initialized a Git repository.
- [ ] Created three separate commits.
- [ ] Viewed Git commit history.
- [ ] Created and tested `.gitignore`.
- [ ] Created a GitHub repository.
- [ ] Configured SSH authentication.
- [ ] Cloned a repository using SSH.
- [ ] Successfully pushed a change.
- [ ] Practised undo operations.
- [ ] Completed accidental `.env` commit exercise.

## 9. Learning Outcome

Successfully practised Git fundamentals, repository management, staging, committing, GitHub integration, SSH authentication, `.gitignore`, and recovery from common Git mistakes.


# Day 20 – Branching and Merging

## Objective
- Create, switch and delete branches.
- Merge branches and understand fast-forward vs merge commits.
- Rebase a feature branch.
- Resolve merge conflicts.
- Understand the feature branch + Pull Request workflow.

---

## 1. Branch Commands

| Command | Meaning |
|---|---|
| `git branch` | List local branches |
| `git branch -a` | List local and remote branches |
| `git branch feature/login` | Create a branch |
| `git switch feature/login` | Switch to a branch |
| `git switch -c feature/login` | Create and switch to a branch |
| `git switch main` | Switch to main |
| `git branch -d feature/login` | Delete a merged branch |
| `git branch -D feature/login` | Force-delete a branch |
| `git push origin feature/login` | Push branch to GitHub |
| `git fetch origin` | Fetch latest remote updates |

Older alternative: `git checkout -b feature/login` creates and switches to a branch.

---

## 2. Merge

Merge combines changes from one branch into the **currently checked-out branch**.

```bash
git switch main
git merge feature/login
```

### Types of Merge

- **Fast-forward merge:** Main has no new commits since the feature branch was created. Git simply moves the branch pointer forward.
- **Merge commit:** Both branches have new commits. Git creates a merge commit to join their histories.

After merging:

```bash
git branch -d feature/login
```

---

## 3. Merge vs Rebase

| Merge | Rebase |
|---|---|
| Combines branch histories | Replays commits on top of another branch |
| May create a merge commit | Creates a linear history |
| Preserves existing commit history | Rewrites commit IDs |
| Safe for shared branches | Use mainly for private feature branches |

**Rule:** Merge is safe for shared branches. Never rebase commits that have already been pushed and are being used by others.

### Rebase a Feature Branch

```bash
git switch feature/login
git fetch origin
git rebase origin/main
```

If conflicts occur, resolve them and run:

```bash
git add <file>
git rebase --continue
```

To cancel the rebase:

```bash
git rebase --abort
```

---

## 4. Resolving Merge Conflicts

A conflict occurs when two branches modify the same lines and Git cannot decide which change to keep.

Example conflict:

```java
<<<<<<< HEAD
int maxItems = 3;
=======
int maxItems = 5;
>>>>>>> feature/limits
```

### Steps to Resolve

1. Open the conflicted file.
2. Decide the correct final code.
3. Remove conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`).
4. Save the file.
5. Stage the resolved file.

For a merge:

```bash
git add <file>
git commit
```

For a rebase:

```bash
git add <file>
git rebase --continue
```

Finally, run the build and tests.

**Tip:** Use your IDE's merge tool for three-way comparison.

---

## 5. Typical Team Workflow

```bash
# Create a feature branch
git switch -c feature/JIRA-123-add-login

# Make changes and commit
git add .
git commit -m "Add login feature"

# Push feature branch
git push origin feature/JIRA-123-add-login
```

Then:
1. Open a Pull Request (PR) on GitHub.
2. Teammates review the code.
3. CI runs tests.
4. Fix review comments and push new commits.
5. Merge or squash-merge into main.
6. Delete the feature branch.
7. Update local main:

```bash
git switch main
git pull origin main
```

---

## 6. Hands-on Practice

### Task 1 – Create and Resolve a Merge Conflict

1. Create a new Git repository.
2. Create a file named `config.txt`:

```text
maxItems=3
```

3. Commit the file on `main`.
4. Create a branch named `feature/limits`.
5. Change `maxItems=3` to `maxItems=5` in the feature branch and commit.
6. Switch to `main`.
7. Change `maxItems=3` to `maxItems=10` and commit.
8. Merge the feature branch:

```bash
git merge feature/limits
```

9. Resolve the conflict by choosing the correct final value.
10. Stage and commit the resolved file.

**Verify:**

```bash
git status
git log --oneline --graph --all
```

### Task 2 – Rebase and Compare History

1. Create a branch named `feature/profile`.
2. Make changes and commit them.
3. Switch to `main`, make another change and commit.
4. View history before rebase:

```bash
git log --oneline --graph --all
```

5. Rebase the feature branch:

```bash
git switch feature/profile
git rebase main
```

6. View history again:

```bash
git log --oneline --graph --all
```

**Observe:** Compare the commit history before and after rebase.

### Task 3 – Understand Shared Branch Rebase

Write a short explanation covering:
- What happens when a branch is rebased?
- Why do commit IDs change?
- Why can rebasing a shared branch cause problems for teammates?

---

## 7. Good Practices

- Create separate branches for features and bug fixes.
- Keep feature branches short-lived.
- Pull or fetch updates frequently.
- Make small, meaningful commits.
- Resolve conflicts carefully.
- Run tests after merging or rebasing.
- Avoid rebasing shared branches.

---

## 8 Undoing a Merge

Sometimes a merge introduces unwanted changes. The undo command depends on the merge's current state.

### Case 1 – Merge Completed, but Not Pushed

If the merge created a merge commit and you want to undo it:

```bash
git log --oneline --graph
git reset --hard ORIG_HEAD
```

- `ORIG_HEAD` usually points to the position of the branch before the merge.
- `git reset --hard` moves the branch back and discards changes after that point.
- **Warning:** Uncommitted changes can be lost.

Alternative: identify the commit before the merge and reset to it:

```bash
git reset --hard <commit-id>
```

### Case 2 – Merge Already Pushed to GitHub

Use `git revert` to undo the merge without rewriting shared history.

```bash
git revert -m 1 <merge-commit-id>
git push origin main
```

- `-m 1` tells Git to keep the first parent, usually the branch you merged into (`main`).
- Git creates a new commit that reverses the changes introduced by the merge.
- This is safer for shared branches because existing history remains intact.

### Case 3 – Merge in Progress, Not Yet Completed

If Git reports conflicts during a merge and you want to cancel it:

```bash
git merge --abort
```

This cancels the merge and returns the working tree to its pre-merge state, provided Git can restore it.

### Important: Merge vs Revert vs Reset

| Command | Purpose |
|---|---|
| `git merge --abort` | Cancel a merge that is still in progress |
| `git revert -m 1 <merge-id>` | Undo a completed merge by creating a new commit |
| `git reset --hard ORIG_HEAD` | Move back to the state before the merge |
| `git reset --soft <commit-id>` | Move branch pointer back but keep changes staged |
| `git reset --mixed <commit-id>` | Move branch pointer back but keep changes unstaged |

**Remember:**
- Merge in progress → `git merge --abort`
- Completed merge, not pushed → `git reset` (carefully)
- Completed merge, already pushed/shared → `git revert -m 1`
- `git rebase --abort` is only for cancelling an ongoing rebase, not a merge.

**Expected Output:** A Git repository demonstrating branching, merging, rebasing, conflict resolution, and Git history comparison...


