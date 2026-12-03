# Assignment 3 — Git Fundamentals and Collaboration

## Assignment Overview

**Assignment Name:** Git Fundamentals and Collaboration  
**Tools Used:** VS Code, Git, GitHub, Java  
**Repository:** hcl_traning

---

## Objectives

1. Create a Git repository for a student record application and add a README file.
2. Create a feature branch, implement a small feature, commit the changes, and merge the branch.
3. Create a deliberate merge conflict using two branches and document how you resolved it.
4. Prepare a .gitignore suitable for a Java/Maven project.
5. Connect to a remote repository and demonstrate push and pull operations

### Assignment Questions

**1. Create a Git repository for a student record application and add a README file.**

- Create a Student Record Application using Java.
- Organize the project with a proper folder structure.
- Create a README file describing the application.
- Track project files using Git.

**2. Create a feature branch, implement a small feature, commit the changes, and merge the branch.**

- Create a separate feature branch.
- Implement a student pass-status checking feature.
- Commit the changes.
- Merge the feature branch into the main branch.

**3. Create a deliberate merge conflict using two branches and document how you resolved it.**

- Create two branches.
- Modify the same line in README.md differently in both branches.
- Merge the branches to generate a conflict.
- Resolve the conflict manually using VS Code.
- Commit the resolved changes.
- Document the resolution process.

**4. Prepare a .gitignore suitable for a Java/Maven project.**

- Ignore compiled Java files.
- Ignore Maven build output.
- Ignore IDE configuration files.
- Ignore unnecessary operating system files and logs.

**5. Connect to a remote repository and demonstrate push and pull operations.**

- Connect the local repository to GitHub.
- Push local commits to the remote repository.
- Make a change directly on GitHub.
- Pull remote changes into the local repository.

---

## 1. Project Structure

The assignment was implemented inside the existing `hcl_traning` Git repository to maintain all training assignments in one repository.

```text
hcl_traning/
│
├── Assignment-1/
│
├── Assignment-2/
│
└── Assignment-3/
    ├── README.md
    ├── MERGE-CONFLICT-RESOLUTION.md
    │
    └── StudentRecordApp/
        ├── src/
        │   └── Student.java
        ├── README.md
        └── .gitignore
```

**Note:** Assignment 3 uses the existing parent Git repository. A separate `git init` was not required.

---

## 2. Student Record Application

A simple Java application was developed to store and display student information.

### Features

- Store student ID.
- Store student name.
- Store department.
- Store student marks.
- Display student details.
- Check whether a student has passed or failed.

### Java Implementation

File: `StudentRecordApp/src/Student.java`

```java
public class Student {

    private int id;
    private String name;
    private String department;
    private double marks;

    public Student(int id, String name,
                   String department, double marks) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public boolean isPassed() {
        return marks >= 50;
    }

    public void displayStudent() {
        System.out.println("Student ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Department: " + department);
        System.out.println("Marks: " + marks);
        System.out.println("Result: " +
            (isPassed() ? "Passed" : "Failed"));
    }

    public static void main(String[] args) {
        Student student = new Student(
            101, "Krithiga", "IT", 90.5
        );

        student.displayStudent();
    }
}
```

### Sample Output

```text
Student ID: 101
Name: Krithiga
Department: IT
Marks: 90.5
Result: Passed
```

### Compile and Execute

```bash
javac Assignment-3/StudentRecordApp/src/Student.java

java -cp Assignment-3/StudentRecordApp/src Student
```

---

## 3. Git Repository and Initial Commit

The existing `hcl_traning` repository was reused.

### Commands Used

Check repository status:

```bash
git status
```

Check current branch:

```bash
git branch
```

Check remote repository:

```bash
git remote -v
```

Stage only Assignment 3 files:

```bash
git add Assignment-3/
```

Commit the initial project:

```bash
git commit -m "Add Assignment 3 student record application"
```

View commit history:

```bash
git log --oneline
```

---

## 4. Feature Branch and Merge Workflow

A feature branch was created to implement the student pass-status checking functionality.

### Create Feature Branch

```bash
git switch -c feature/student-pass-check
```

### Implement Feature

Added the following method:

```java
public boolean isPassed() {
    return marks >= 50;
}
```

Updated the display method to show the student's result.

### Stage and Commit

```bash
git add Assignment-3/

git commit -m "Add student pass status feature"
```

### Switch to Main Branch

```bash
git switch main
```

### Merge Feature Branch

```bash
git merge feature/student-pass-check
```

### Verify Merge

```bash
git log --oneline --graph --all
```

**Result:** The feature branch was successfully merged into the main branch using a fast-forward merge.

---

## 5. Merge Conflict Creation and Resolution

A deliberate merge conflict was created by modifying the same line in README.md from two different branches.

### Step 1: Create Feature Branch

```bash
git switch main

git switch -c feature/update-project-status
```

### Step 2: Modify README in Feature Branch

```text
Project Status: Feature branch update
```

Commit:

```bash
git add Assignment-3/

git commit -m "Update project status in feature branch"
```

### Step 3: Modify README in Main Branch

Switch to main:

```bash
git switch main
```

Add a different version of the same project status line:

```text
Project Status: Main branch update
```

Commit:

```bash
git add Assignment-3/

git commit -m "Update project status in main branch"
```

### Step 4: Generate Merge Conflict

```bash
git merge feature/update-project-status
```

Git identified conflicting changes because both branches modified the same line.

### Conflict Markers

```text
<<<<<<< HEAD
Project Status: Main branch update
=======
Project Status: Feature branch update
>>>>>>> feature/update-project-status
```

### Step 5: Resolve Conflict

The conflict was manually resolved in VS Code.

Final content:

```text
Project Status: Both branch updates reviewed and merged successfully.
```

The conflict markers were removed.

### Step 6: Complete Merge

```bash
git add Assignment-3/

git commit -m "Resolve README merge conflict"
```

Verify:

```bash
git status

git log --oneline --graph --all
```

**Result:** The merge conflict was successfully resolved and committed.

The detailed resolution process is documented in `MERGE-CONFLICT-RESOLUTION.md`.

---

## 6. Java/Maven .gitignore Configuration

A `.gitignore` file was created to prevent unnecessary generated and configuration files from being tracked.

### .gitignore Content

```gitignore
# Java compiled files
*.class

# Maven build output
target/

# IDE files
.idea/
*.iml

# VS Code workspace settings
.vscode/

# Logs
*.log

# OS generated files
.DS_Store
Thumbs.db
```

### Purpose

| Pattern | Purpose |
|---|---|
| `*.class` | Ignore compiled Java files |
| `target/` | Ignore Maven build output |
| `.idea/` | Ignore IntelliJ configuration |
| `*.iml` | Ignore IntelliJ module files |
| `.vscode/` | Ignore local VS Code settings |
| `*.log` | Ignore log files |
| `.DS_Store` | Ignore macOS metadata |
| `Thumbs.db` | Ignore Windows thumbnail files |

---

## 7. Remote Repository Operations

The existing GitHub repository was reused to demonstrate remote operations.

### Check Remote Connection

```bash
git remote -v
```

### Add Remote (Only If Not Already Configured)

```bash
git remote add origin https://github.com/YOUR_USERNAME/hcl_traning.git
```

Replace the URL with the actual repository URL.

### Push Local Changes

```bash
git push -u origin main
```

This uploads local commits to the remote GitHub repository and establishes upstream tracking.

### Pull Remote Changes

A README modification was made directly on GitHub to demonstrate pulling remote changes.

Then the following command was executed:

```bash
git pull origin main
```

This downloaded and integrated the remote changes into the local repository.

### Other Useful Remote Commands

```bash
git fetch origin

git branch -a

git remote -v
```

---

## 8. Important Git Commands Practiced

| Command | Description |
|---|---|
| `git status` | Check working tree status |
| `git branch` | List local branches |
| `git branch -a` | List local and remote branches |
| `git switch -c branch-name` | Create and switch to a branch |
| `git switch main` | Switch to main |
| `git add Assignment-3/` | Stage Assignment 3 changes |
| `git commit -m "message"` | Commit changes |
| `git merge branch-name` | Merge another branch |
| `git log --oneline` | Display compact commit history |
| `git log --oneline --graph --all` | Display graphical commit history |
| `git remote -v` | Display remote URLs |
| `git remote add origin URL` | Add remote repository |
| `git push -u origin main` | Push local main branch |
| `git pull origin main` | Pull remote main branch |
| `git fetch origin` | Fetch remote changes |
| `git status` | Verify working tree status |

---

## 9. Submission Requirements

The following items are included as assignment deliverables:

1. Student Record Application source code.
2. README documentation.
3. Java/Maven `.gitignore` configuration.
4. Feature branch implementation and merge.
5. Deliberate merge conflict creation and resolution.
6. Merge conflict documentation.
7. GitHub remote repository connection.
8. Push and pull demonstration.
9. Git commit history.
10. Screenshots or terminal output showing Git workflows.

### Screenshots to Include

- Repository folder structure.
- Feature branch creation.
- Feature implementation and commit.
- Feature branch merge.
- Merge conflict in VS Code.
- Resolved merge conflict.
- Successful push and pull operations.
- Git commit history using `git log --oneline --graph --all`.

---

## 10. Conclusion

This assignment provided practical experience with Git version control and collaboration workflows. A Java Student Record Application was created and managed using the existing Git repository. Feature branching, commits, merging, deliberate merge conflict creation, and conflict resolution were performed successfully. A Java/Maven `.gitignore` configuration was prepared, and remote repository operations such as push and pull were practised using GitHub.

Through this assignment, the fundamentals of repository management, branch-based development, conflict resolution, and remote collaboration were understood and implemented.
