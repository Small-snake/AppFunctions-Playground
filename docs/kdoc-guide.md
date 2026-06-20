# KDoc Guide

Agent-facing KDoc should describe intent, parameters, return values, and limits.

Good AppFunction KDoc answers:

- When should an assistant use this function?
- What does each parameter mean?
- What local data will be read or written?
- What does the return value contain?
- What does the function deliberately not do?

Avoid vague descriptions such as "does search." Prefer descriptions like:

> Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next.

## Pattern Used In This Project

Each public AppFunction includes:

- A first sentence with a clear verb.
- A "Use this when..." paragraph.
- A local-data boundary.
- Parameter docs.
- Return docs.

The goal is not beautiful prose. The goal is metadata that helps an assistant choose the correct local capability without guessing.
