Param(
  [string]$RepoName,
  [ValidateSet('public','private','internal')]
  [string]$Visibility = 'private',
  [switch]$UseSSH
)

$ErrorActionPreference = 'Stop'

function Ensure-GitInstalled {
  $v = & git --version 2>$null
  if (-not $v) { throw 'Git is not installed or not on PATH. Install Git and re-run this script.' }
}

function Ensure-RepoInitialized {
  $isRepo = & git rev-parse --is-inside-work-tree 2>$null
  if (-not $isRepo) {
    Write-Host 'Initializing Git repository...'
    git init | Out-Null
    git branch -M main | Out-Null
  } else {
    # Ensure default branch is main
    try { git branch -M main | Out-Null } catch { }
  }
}

function Commit-ChangesIfAny {
  git add -A | Out-Null

  $hasHead = & git rev-parse HEAD 2>$null
  if (-not $hasHead) {
    Write-Host 'Creating initial commit...'
    git commit -m 'chore: initial commit' | Out-Null
    return
  }

  # Check for staged changes
  & git diff --cached --quiet
  $stagedExit = $LASTEXITCODE
  if ($stagedExit -eq 1) {
    Write-Host 'Committing staged changes...'
    git commit -m 'chore: update' | Out-Null
  } else {
    Write-Host 'No staged changes to commit.'
  }
}

function Ensure-Origin-And-Push {
  $originUrl = & git remote get-url origin 2>$null
  if (-not $originUrl) {
    $gh = & gh --version 2>$null
    if ($gh) {
      if (-not $RepoName -or $RepoName.Trim() -eq '') {
        $RepoName = Split-Path -Leaf (Get-Location)
        Write-Host "No -RepoName provided. Using current folder name: $RepoName"
      }
      $visibilityFlag = "--$Visibility"
      Write-Host "Creating GitHub repo '$RepoName' ($Visibility) and pushing..."
      # gh will set remote and push
      gh repo create $RepoName --source . --remote origin --push $visibilityFlag | Out-Null
    } else {
      Write-Host 'GitHub CLI not found. Falling back to manual remote setup.'
      if (-not $RepoName -or $RepoName.Trim() -eq '') {
        $RepoName = Read-Host 'Enter new GitHub repo name (without org/user)'
      }
      $owner = Read-Host 'Enter your GitHub username or org'
      if ($UseSSH) {
        $remote = "git@github.com:$owner/$RepoName.git"
      } else {
        $remote = "https://github.com/$owner/$RepoName.git"
      }
      Write-Host "Adding remote origin -> $remote"
      git remote add origin $remote | Out-Null
    }
  } else {
    Write-Host "Remote 'origin' already set -> $originUrl"
  }

  Write-Host 'Pushing main to origin...'
  git push -u origin main
}

try {
  Ensure-GitInstalled
  Ensure-RepoInitialized
  Commit-ChangesIfAny
  Ensure-Origin-And-Push
  Write-Host 'Done.' -ForegroundColor Green
} catch {
  Write-Error $_
  exit 1
}

