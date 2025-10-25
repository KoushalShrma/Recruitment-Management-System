# RMS

A Spring Boot-based Recruitment Management System (RMS).

## Build

Using the Maven Wrapper included in the repo:

- Windows (CMD/PowerShell):
  - mvnw.cmd clean package -DskipTests
- Git Bash/Unix shells:
  - ./mvnw clean package -DskipTests

## Run

After building, run the Spring Boot app jar:

- Windows:
  - java -jar target/RMS-0.0.1-SNAPSHOT.jar

Or run via Maven directly:

- Windows:
  - mvnw.cmd spring-boot:run
- Git Bash/Unix:
  - ./mvnw spring-boot:run

## Publish to GitHub (PowerShell)

PowerShell doesn’t support Bash-style `&&`/`||`. Use the helper script or run the commands line-by-line.

Option 1 — Helper script (recommended)

1) Allow this session to run the script, then publish:

``powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
Unblock-File .\scripts\publish-to-github.ps1
.\scripts\publish-to-github.ps1 -RepoName MyRMS -Visibility public
``

- Add `-UseSSH` to use an SSH remote instead of HTTPS.
- If GitHub CLI (gh) is installed, the script will create the repo and push automatically. Otherwise it will prompt you to add a remote and then push.

Option 2 — Manual commands (no `&&`/`||`)

Initialize and commit (if not already a repo):

``powershell
git init
git add -A
git commit -m "chore: initial commit"
git branch -M main
``

Create and push using GitHub CLI:

``powershell
gh auth login
gh repo create MyRMS --source . --remote origin --push --public
```

Or create an empty repo on https://github.com/new and then:

``powershell
git remote add origin https://github.com/<YOUR_USERNAME>/MyRMS.git
git push -u origin main
```

## Local Git and GitHub

1) Initialize local git and commit

- In the project root (K:\RMS\RMS):
  - git init
  - git add .
  - git commit -m "chore: initial commit"
  - git branch -M main

2) Create a GitHub repo and push (choose one method)

A) Using GitHub CLI (recommended)

- Authenticate once: gh auth login
- Create repo in your GitHub account and push:
  - gh repo create <YOUR_REPO_NAME> --source . --public --remote origin --push

B) Using GitHub website

- Create a new empty repo at https://github.com/new (without README/.gitignore/license)
- Then set remote and push:
  - git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPO_NAME>.git
  - git push -u origin main

If you prefer SSH:

- git remote add origin git@github.com:<YOUR_USERNAME>/<YOUR_REPO_NAME>.git
- git push -u origin main

## Notes

- .gitignore is set up for Maven/IDE artifacts (target/, .idea, etc.).
- If git asks for identity, set it once:
  - git config --global user.name "Your Name"
  - git config --global user.email "you@example.com"
