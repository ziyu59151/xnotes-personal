# Personal Xnotes maintenance

This is ziyu's personal fork of shardulvs/xnotes-android. Preserve the upstream MIT license,
notices and visual assets. Read `docs/personal/DEVELOPMENT.md` for build/device/release commands,
`docs/personal/DATA.md` for persistence, and `docs/personal/UPDATES.md` for the update protocol.
The reusable development skill is recorded in `docs/personal/development-skill.md`.

- Current Mac checkout is reused; no project relocation or toolchain reinstall is necessary.
- Work through the full interaction: input, state, display, undo and persistence. Use the existing
  test suite; confirm real stylus behavior separately from finger/UI automation.
- Never uninstall, clear app data, replace the signing key or change repository visibility as a
  routine fix. Preserve the package `com.xnotes.debug` for this established channel.
- Do not embed GitHub credentials, commit local properties/keys/device backups, or add analytics.
- Snapshot master has no ancestor in upstream. Do not follow the old handover's direct merge
  instruction or rewrite remote history without a specific migration plan.
- Publishing needs user authorization in the current task. The skill and these notes provide
  operational guidance, not standing permission to publish future releases.
