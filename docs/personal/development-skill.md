---
name: xnotes-development
description: Continue development, device validation, documentation and GitHub APK distribution of ziyu's personal Xnotes Android fork on the Mac and connected tablet. Use for this Xnotes project, not unrelated Android apps or device flashing.
---

# Xnotes personal development

Work in `/Users/ziyu/Documents/deepseek-harness/default-workspace/projects/xnotes-android`; reuse this checkout unless the user requests a move. Read its `AGENTS.md` and relevant docs for current paths, release channel and commands. Treat the repository as the source of current facts, not old chat claims.

## Product intent

Preserve the upstream visual language. Personal customizations use three persistent pen widths and three colors, a lasso retaining its freeform outline, text action menus, and two-level subjects/folders. The user prioritizes paged notes; do not expand canvas scope without a reason. Prefer device-independent Android behavior. Pen feel needs real stylus validation; curve interpolation and ordinary application profiling do not require root.

## Complete one interaction at a time

Inspect the input, state change, rendering, undo, persistence and callers touched by the request. Reuse existing implementations before adding alternatives. Distinguish a successful build, an observed UI result, and user-confirmed stylus behavior. Do not claim all-device compatibility from one tablet.

Run the relevant tests and a debug build. For an interaction, exercise the actual control and its result, not only its screenshot. Check save/reopen when persistence is involved, and undo/redo for edits. Reserve real stylus checks for the user when automation cannot reproduce pressure, hover or gestures.

## Protect data and update continuity

Use an explicitly selected authorized device. Prefer push plus `pm install -r -t` for the current ColorOS setup. Preserve app ID and signing key across updates; never solve a signature conflict by uninstalling or clearing data without explicit user authorization. Notes and settings backups are separate; the settings export does not contain notebooks. Never commit signing keys, tokens or local device backups.

Keep personalized layouts when changing defaults. A saved undo marker identifies history position, not ownership of a stroke. Check gesture recognition boundaries and do not call a bounded history rewind “only removes the two dots” without tests proving it.

## Repository and publishing

Keep MIT notices, upstream credit and bundled dependency licenses. Preserve upstream genealogy; current snapshot master was created without a common ancestor, so ordinary upstream merges require a deliberate maintenance plan. Do not rewrite remote history routinely.

For authorized releases, use the documented release script with the persistent local key, increasing versionCode and matching tag/asset naming. Verify package identity, version, signature and download integrity. An APK cannot include a private-repository token. Keep repository visibility as the user chose; changing visibility needs explicit authorization.

Keep changes independently reviewable and report tested behavior and remaining limitations. Update durable project docs when operational facts change, so later work need not reconstruct chats. This skill does not itself authorize publication, messages, account changes, data deletion or device flashing.
