# 17.25 — Conversation privacy
- Local knowledge answers are excluded from subsequent remote conversation history.
- Clear learning candidates on new requests, cancellation, or provider disable.
- Conversation clearing no longer deletes legacy private notes.
- Copy most recent spoken/displayed response rather than transient status when available.
- Correct newline rendering in history and learning preview.
- Unicode-safe truncation for history and speech.
- 20 JVM test groups passed; Android build and device tests not performed.
- Previously sent cloud history is not retroactively removed. Copy can refer to the previous answer while a new request is pending. No neural model added.
