# Push the merged project to GitHub

Run these commands from the repository folder after reviewing the changed files:

```powershell
git status
git add README.md student-management/README.md student-management/pom.xml student-management/src student-management/requests docs .env.example student-management/.env.example
git diff --cached
git commit -m "Add API testing and basic security"
git push origin main
```

If your branch has a different name, check it with `git branch --show-current` and use that name instead of `main`.

Before pushing, make sure you have not staged a real `.env` file, database password, IDE cache or `target/` folder. Do not use `git push --force` for this update.
