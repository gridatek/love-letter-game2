# CI/CD Guide

This document describes the continuous integration and deployment setup for the Love Letter Game project.

## Overview

We use GitHub Actions for all CI/CD workflows. The setup includes:

- ✅ Automated builds and tests
- ✅ Multi-platform artifact generation
- ✅ Automated releases
- ✅ Web deployment to GitHub Pages
- ✅ Code quality checks
- ✅ Security scanning
- ✅ Dependency management

## Workflows

### 1. Main CI Pipeline (`ci.yml`)

**Triggers:**
- Push to `main` or `develop` branches
- Pull requests to `main` or `develop`
- Manual dispatch

**Jobs:**

#### Build Job
- Sets up JDK 17 and Android SDK
- Runs all tests
- Builds for all platforms:
  - Android (APK)
  - Desktop (JAR)
  - Web (Wasm)
- Uploads artifacts for 30 days

#### Lint Job
- Runs Kotlin linter (ktlint)
- Runs static code analysis (detekt)

#### Docker Compose Test
- Validates `docker-compose.yml`
- Starts Supabase services
- Verifies PostgreSQL and API gateway
- Tests database connectivity

#### Dependency Check
- Checks for dependency updates
- Generates dependency tree
- Creates reports

**Artifacts:**
- `android-debug-apk` - Debug Android APK
- `desktop-jar` - Desktop JAR file
- `web-wasm` - Web application bundle
- `test-results` - Test reports

### 2. Release Pipeline (`release.yml`)

**Triggers:**
- Git tags matching `v*.*.*` (e.g., v1.0.0)
- Manual dispatch with version input

**Jobs:**

#### Create Release
- Creates GitHub release
- Generates release notes

#### Build Android
- Builds release APK
- (Optional) Signs APK with keystore
- Uploads to GitHub release

#### Build Desktop
- Builds for Linux, Windows, and macOS
- Creates platform-specific packages
  - Linux: .deb and .tar.gz
  - Windows: .msi and .zip
  - macOS: .dmg and .zip
- Uploads all packages to release

#### Build Web
- Builds optimized Wasm bundle
- Creates zip archive
- Uploads to release

#### Deploy Web
- Deploys to GitHub Pages
- Updates live demo site

**Release Artifacts:**
- `love-letter-VERSION.apk` - Android application
- `love-letter-VERSION-windows.zip` - Windows desktop app
- `love-letter-VERSION-macos.zip` - macOS desktop app
- `love-letter-VERSION-linux.tar.gz` - Linux desktop app
- `love-letter-VERSION-web.zip` - Web application

### 3. PR Checks (`pr-checks.yml`)

**Triggers:**
- Pull request opened, synchronized, or reopened

**Jobs:**

#### PR Info
- Displays PR metadata

#### Check PR Title
- Validates PR title follows conventional commits format
- Required prefixes:
  - `feat:` - New feature
  - `fix:` - Bug fix
  - `docs:` - Documentation
  - `style:` - Code style/formatting
  - `refactor:` - Code refactoring
  - `perf:` - Performance improvement
  - `test:` - Test updates
  - `build:` - Build system changes
  - `ci:` - CI configuration
  - `chore:` - Other changes

#### Code Review
- Runs full build and tests
- Posts build status as PR comment

#### Size Check
- Builds APK
- Reports APK size in PR comment
- Helps track binary size growth

#### Security Scan
- Runs Trivy vulnerability scanner
- Uploads results to GitHub Security
- Fails on high-severity issues

### 4. Web Deployment (`deploy-web.yml`)

**Triggers:**
- Push to `main` branch (when web files change)
- Manual dispatch

**Jobs:**
- Builds optimized Wasm bundle
- Deploys to GitHub Pages
- Creates deployment summary

**Deployment URL:**
`https://YOUR_USERNAME.github.io/LoveLetterGame/`

### 5. CodeQL Analysis (`codeql.yml`)

**Triggers:**
- Push to `main` or `develop`
- Pull requests to `main`
- Weekly schedule (Mondays)
- Manual dispatch

**Analysis:**
- Scans Java/Kotlin code
- Runs security and quality queries
- Reports vulnerabilities

## Dependabot

Automatic dependency updates configured in `.github/dependabot.yml`:

- **GitHub Actions**: Weekly updates
- **Gradle dependencies**: Weekly updates (ignoring major versions)
- **Docker images**: Weekly updates

Dependabot creates PRs automatically when updates are available.

## Setting Up CI/CD

### Required Secrets

For the basic setup, no secrets are required. GitHub provides a default `GITHUB_TOKEN`.

### Optional Secrets

For enhanced functionality, add these secrets in **Settings → Secrets and variables → Actions**:

1. **Android Signing** (for release APK):
   ```
   ANDROID_KEYSTORE_BASE64    # Base64 encoded keystore file
   KEYSTORE_PASSWORD          # Keystore password
   KEY_ALIAS                  # Key alias
   KEY_PASSWORD               # Key password
   ```

2. **Deployment**:
   ```
   DEPLOY_TOKEN               # Personal access token for deployments
   ```

### Enabling GitHub Pages

1. Go to **Settings → Pages**
2. Source: **Deploy from a branch**
3. Branch: **gh-pages** / **root**
4. Save

After first deployment, your game will be available at:
`https://YOUR_USERNAME.github.io/LoveLetterGame/`

## Creating a Release

### Automated Release

```bash
# Create and push a tag
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0

# GitHub Actions will automatically:
# 1. Build all platform targets
# 2. Create GitHub release
# 3. Upload artifacts
# 4. Deploy web version
```

### Manual Release

1. Go to **Actions** tab
2. Select **Release** workflow
3. Click **Run workflow**
4. Enter version (e.g., v1.0.0)
5. Click **Run workflow**

## Monitoring CI/CD

### Viewing Workflow Runs

1. Go to **Actions** tab
2. Select a workflow from the left sidebar
3. View run history and details

### Understanding Status Badges

Add to your README:

```markdown
[![CI](https://github.com/YOUR_USERNAME/LoveLetterGame/actions/workflows/ci.yml/badge.svg)](https://github.com/YOUR_USERNAME/LoveLetterGame/actions/workflows/ci.yml)
```

### Downloading Artifacts

1. Go to **Actions** tab
2. Click on a workflow run
3. Scroll to **Artifacts** section
4. Download desired artifacts

## Troubleshooting

### Build Failures

**Android SDK Issues:**
```yaml
# Workflow already includes Android SDK setup
# If issues persist, check:
- uses: android-actions/setup-android@v3
  with:
    api-level: 34
```

**Gradle Build Timeouts:**
- Increase timeout in workflow
- Check for dependency resolution issues
- Review build logs

**Test Failures:**
- Check test output in artifacts
- Run tests locally to reproduce
- Review recent code changes

### Deployment Issues

**GitHub Pages not updating:**
1. Check workflow run succeeded
2. Verify branch configuration in Settings
3. Clear browser cache
4. Wait a few minutes for CDN propagation

**Docker Compose failures:**
1. Check service logs in workflow
2. Verify docker-compose.yml syntax
3. Test locally with `docker-compose up`

### Release Issues

**Tag already exists:**
```bash
# Delete tag locally and remotely
git tag -d v1.0.0
git push origin :refs/tags/v1.0.0

# Create new tag
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

**Release artifacts missing:**
- Check build logs for failures
- Verify artifact upload steps succeeded
- Check file paths in workflow

## Best Practices

### Commit Messages

Use conventional commit format:
```
feat: add player chat feature
fix: resolve game state sync issue
docs: update API documentation
test: add unit tests for GameEngine
```

### Pull Requests

1. Keep PRs focused and small
2. Write descriptive PR titles
3. Fill out the PR template
4. Wait for CI checks to pass
5. Address review comments

### Versioning

Follow Semantic Versioning (SemVer):
- **Major** (v2.0.0): Breaking changes
- **Minor** (v1.1.0): New features, backward compatible
- **Patch** (v1.0.1): Bug fixes

### Testing

- Write tests for new features
- Ensure tests pass locally before pushing
- Check test coverage reports
- Fix flaky tests promptly

## Advanced Configuration

### Custom Gradle Tasks

Add custom tasks to workflows:

```yaml
- name: Run custom task
  run: ./gradlew myCustomTask --no-daemon
```

### Matrix Builds

Test on multiple platforms:

```yaml
strategy:
  matrix:
    os: [ubuntu-latest, windows-latest, macos-latest]
    jdk: [17, 21]
```

### Caching

Workflows already include caching for:
- Gradle dependencies
- Gradle wrapper
- Kotlin Native compiler

### Notifications

Set up notifications for workflow failures:
- Email notifications (GitHub settings)
- Slack integration
- Custom webhooks

## Resources

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Gradle Documentation](https://docs.gradle.org/)
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)

## Support

For CI/CD issues:
1. Check workflow logs
2. Review this guide
3. Search existing issues
4. Open a new issue with:
   - Workflow name
   - Run ID
   - Error messages
   - Steps to reproduce
