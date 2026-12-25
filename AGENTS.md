# AGENTS.md

This file provides guidance to [Claude Code](https://claude.com/product/claude-code) when working with code in this repository.
It is not intended for human eyes.

### Maintenance

You (robot or human) have standing permission to update this file without asking.
Add important patterns, gotchas, or context that would help future sessions.
Keep it concise and actionable.

## Project overview

This is a Scala browser plugin that does ...

- It is written with [Omnibrowser](https://github.com/SgtSwagrid/omnibrowser): one object extending `BrowserExtension` defines the plugin, and the `sbt-omnibrowser` plugin (added by the synced `project/plugins-browser-plugin.sbt`) compiles it to JavaScript with Scala.js and lays it out for Chromium (Chrome, Edge and the rest), Firefox and Safari.
- Omnibrowser, its sbt plugin included, is not taken from Maven Central but built from source, by reference (`Sources.project("SgtSwagrid/omnibrowser", omnibrowserCommit, "omnibrowser-core")` given to `dependsOn` in `build.sbt`), at the commit `omnibrowserCommit` gives there: sbt clones it at that commit and builds it with this build (`project/Sources.scala`, synced from Scala Config). The synced `project/plugins-browser-plugin.sbt` names the commit its sbt plugin is built at, so keep `omnibrowserCommit` the same as that one. `sbt -Dsources.SgtSwagrid/omnibrowser=../omnibrowser` builds the libraries from a checkout instead. Another library of mine is added the same way, with a commit of its own; if Omnibrowser depends on it too (as on Megalingual), both must name the same commit of it, or sbt refuses to load the two together (`Overlapping output directories`). Third-party dependencies stay on Maven Central.
- Its parts are methods: `background()`, `contentScripts()`, `popup()` and `options()`.
  Content scripts load a bundle of their own, holding only what `contentScripts()` and the extension object's own vals reach.
  So keep what only the background or a page needs inside its method, or in an object of its own, not in a val on the extension object.
- `sbt omnibrowserBuild` builds it unpacked, for development, under `target/**/omnibrowser/development/<browser>/` (`chromium`, `firefox` and `safari`), which a browser can load as it is.
  `sbt omnibrowserPackage` zips it for release, under `target/**/omnibrowser/release/`, as `<name>-<version>-<browser>.zip`.
- Files in `src/main/extension`, such as icons, are copied into the plugin as they are.
  So what the plugin never loads is kept outside it: the icons were drawn from `src/main/icons/icon.svg`.
- Versions come from git tags (`v1.2.3` is `1.2.3`), by sbt-dynver. Publishing a GitHub release packages it and attaches the zips (`publish.yml`), then submits the Chromium zip to the Chrome Web Store and Edge Add-ons, and the Firefox zip to Firefox Add-ons, each only once the variable naming the plugin there is set (`CHROME_EXTENSION_ID`, `EDGE_PRODUCT_ID`, `FIREFOX_ADDON_SLUG`; see `.github/CONTRIBUTING.md`). The Safari zip is only attached.

### Gotchas

- A `/*` in a comment, as in a match pattern like `https://*/*`, opens a nested comment in Scala.
- On Windows, if `sbt` cannot start its server, run it with `sbt --server`.
- The plugin is built and tested with a Node.js that sbt downloads from nodejs.org when first needed (`project/ManagedNode.scala`, given to Omnibrowser by `project/ManagedNodeEnv.scala`), never the `node` on the `PATH`, so none need be installed, but that first run needs the network.
- Tests run in Node, which has no DOM, and `FakeBrowser`'s pages are stand-ins without one.
  So code in a content script or page that touches the DOM cannot run in a test: keep DOM access in thin objects, and the logic that can be tested apart from it.

## Instructions

### Compilation and Diagnostics

- When the user asks for help with a compilation or type error, start by running `sbt compile` to see the error for yourself.
  If there are many errors, making it unclear which one the user is referring to, ask them to clarify, and then focus only on that issue.

#### Testing

- After making code changes, always run `sbt compile` to verify that issues are fixed and no new ones are introduced.
- Repeatedly retry upon failure until the build succeeds. If you are unsure how to fix an issue, ask for help or refer to existing code for examples.
- Before trying to fix an error, make sure you first understand it fully.
- You should never report that a feature is complete without testing it first.

### Code Style

- You must read the [Code Style Guidelines](docs/STYLE_GUIDE.md).

### Pull Requests

When asked to publish the code changes, your task is to open one or more pull requests (PRs) to merge the changes into `main` on GitHub:

- Use `git` to check what has changed as compared to the `main` branch on `origin`.
- If the changes are thematically linked, they can be published as a single PR.
- Otherwise, you'll need to divide the changes into multiple PRs using your own judgement.
- Each PR should have a singular focus, shouldn't break anything, and should be able to be merged independently.
- Ensure that all code is staged, committed and pushed. Ensure no new files are left uncommitted, and no debug code is left in the codebase.
- When creating a PR, ensure that the title and description are clear, informative, and comprehensive.
- All feature/bugfix/etc branch names should be formatted as "feature_<short description>" or "fix_<short description>" or similar.
- All PR titles should be formatted as "[<scope>] <Short summary>", e.g. "[renderer] Fixed colour inversion bug."
- Use the `gh` CLI to do the above.
