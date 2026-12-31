# Releasing Smack

The Maven Release Plugin tags a release in Git and publishes the Maven
artifacts to GitHub Packages. It does not create a GitHub Release page.

## Prerequisites

- Use Maven and a JDK capable of compiling Java 21.
- Commit the POM's SCM and release-plugin configuration. Start from the intended
  branch with a clean working tree and an up-to-date upstream branch.
- Configure a Git identity and SSH access to GitHub. The account must be able
  to push commits and tags to the repository; branch protection rules may
  restrict this.
- Configure GitHub Packages publishing credentials in your personal
  `~/.m2/settings.xml`. The server ID must match `github` in the POM:

  ```xml
  <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0">
      <servers>
          <server>
              <id>github</id>
              <username>${env.GITHUB_USERNAME}</username>
              <password>${env.GITHUB_TOKEN}</password>
          </server>
      </servers>
  </settings>
  ```

  Set these environment variables before starting Maven. For a local
  release, use a GitHub personal access token (classic) with `write:packages`
  and permission to publish to the repository. Keep credentials out of the
  repository. GitHub Actions can instead use an appropriately permitted
  `GITHUB_TOKEN`.

## Release

1. Check the working tree and run the build:

   ```shell
   git status
   mvn verify
   ```

2. Prepare the release:

   ```shell
   mvn release:prepare
   ```

   Review the prompted release version, tag, and next development version.
   For example, `21.412-SNAPSHOT` can be released as `21.412`, with the
   default tag `smack-21.412`. The plugin checks for uncommitted changes and
   snapshot dependencies, runs the preparation build, commits and tags the
   release, and commits the next snapshot version. By default it also pushes
   the commits and tag.

3. From the same working directory, publish the prepared tag:

   ```shell
   mvn release:perform
   ```

   The plugin uses `release.properties` from preparation, checks out the tag
   into `target/checkout`, and runs `deploy`. This publishes the main and
   source JARs and the POM to the GitHub Packages repository configured in
   the POM.

4. Confirm the commits and tag on GitHub and check the published package
   version and artifacts. Create a GitHub Release separately if needed.

## If a release fails

Inspect the Maven output, Git history, remote tags, and published artifacts
before retrying: preparation may already have pushed commits or a tag, and
publishing may have partially completed. A repeated `mvn release:prepare`
normally resumes using the saved release state. Do not blindly rerun it or
remove release metadata. See the Maven documentation for
[preparation and recovery](https://maven.apache.org/maven-release/maven-release-plugin/usage/prepare-release.html)
and [performing a release](https://maven.apache.org/maven-release/maven-release-plugin/usage/perform-release.html).
