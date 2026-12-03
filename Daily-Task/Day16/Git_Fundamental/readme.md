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