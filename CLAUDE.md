# slop (BGSSlop)

slop is a **tester plugin** for the Battlegrounds (BGS) Paper 1.21.8 server: players pick a superpower (`/power`) that gives permanent potion effects and hotbar ability items with cooldowns. It is the pilot repo for the build-logic pipeline. **Low priority: keep changes small and don't over-invest.**

Unlike the other BGS plugins it does **not** use BGSCore or core-api; it uses the plain Bukkit scheduler and listeners.

Build and test (Java 21; the convention plugin comes from GitHub Packages):
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export GITHUB_ACTOR=<github-user> GITHUB_TOKEN=$(gh auth token)
./gradlew build    # compile, tests, Checkstyle, plugin.yml validation, jar (BGSSlop-*.jar)
```

Knowledge files:
- `.claude/knowledge/architecture.md`: classes, data, threading, lifecycle
- `.claude/knowledge/decisions.md`: settled owner decisions for slop
- `.claude/knowledge/gotchas.md`: known pitfalls with file:line
- `.claude/knowledge/conventions.md`: org-wide conventions (same in every repo; the core-api parts don't apply to slop)
