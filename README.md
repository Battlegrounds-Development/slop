# slop - Superpowers Plugin

[![CI](https://github.com/Battlegrounds-Development/slop/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Battlegrounds-Development/slop/actions/workflows/ci.yml)
[![Latest release](https://img.shields.io/github/v/release/Battlegrounds-Development/slop?sort=semver&display_name=tag)](https://github.com/Battlegrounds-Development/slop/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Battlegrounds-Development/slop/total)](https://github.com/Battlegrounds-Development/slop/releases)
![Paper](https://img.shields.io/badge/Paper-1.21.8-blue)
![Java](https://img.shields.io/badge/Java-21-orange)

A Paper plugin for Minecraft 1.21.8 where players can select a passive superpower. It is also the org's pilot repo for the shared build-logic pipeline.

## Download

**[⬇ Download the latest release](https://github.com/Battlegrounds-Development/slop/releases/latest)**: grab `BGSSlop-<version>.jar` from the release's Assets and drop it into `plugins/`.

- Every pull request's CI run also attaches a test jar; the link is in the PR's "BGS CI" comment.
- Release jars carry build provenance. Verify with `gh attestation verify BGSSlop-<version>.jar -R Battlegrounds-Development/slop`.

## Features

- `/power` to open a visual power selector UI
- `/power gui` to reopen the selector UI
- `/power list` to see available powers
- `/power choose <power>` to pick a power
- `/power info` to see your selected power
- `/power ability` to activate your selected power
- `/power clear` to remove your power
- Sneak + right-click with an empty hand to proc abilities quickly
- Automatic re-apply on join and respawn
- Powers are persisted in `config.yml`

## Included powers

- `speedster` - speed and haste
- `titan` - strength and resistance
- `skybound` - jump boost and slow falling

### Active abilities

- `speedster` -> **Dash** (8s cooldown)
- `titan` -> **Shockwave** (14s cooldown)
- `skybound` -> **Sky Launch** (10s cooldown)

## Building from source

```bash
export GITHUB_TOKEN=$(gh auth token)   # GitHub Packages needs a token with read:packages, even for public packages
./gradlew build                        # jar in build/libs/
```

Uses the shared [BGS Gradle conventions](https://github.com/Battlegrounds-Development/build-logic/blob/main/docs/gradle-conventions.md).

## Releasing

Versions come only from git tags (SemVer). On `main`:

```bash
git tag v1.1.0 && git push origin v1.1.0        # or v1.1.0-rc.1
```

CI builds, tests, attaches the jar to a GitHub Release, and attests its provenance.
