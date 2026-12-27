# diffpatch

Applies and makes papercut's text patches. It's a port of [DiffPatch](https://github.com/TheCBProject/DiffPatch), and gives the same results for Paper's patches. In a few cases that those don't hit, it's different on purpose:

**Placing hunks**
- A hunk that moved goes to the closest match. DiffPatch can pick a farther one below it.
- If the closest match is inside lines an earlier hunk changed, it goes to the next closest. DiffPatch rejects the hunk.
- A hunk that only adds lines, past the end of the file, is rejected. DiffPatch puts it before the last line.

**Fuzzy hunks**
- The search doesn't stop at a gap between applied hunks that is too small for the hunk.
- A hunk that is exactly 5 lines longer than the file can still match. DiffPatch never tries it.
- After a hunk with nothing left to change, the search for later hunks is split at that one's end, and in DiffPatch at its start. A later hunk can get another score, or fit in only one of them.

**Reading and writing**
- A file created by a patch keeps its final newline.
- `\ No newline at end of file` after a removed line doesn't apply to the new file.
- A context line that lost its trailing space is still read as an empty line.
- A carriage return in the middle of a line doesn't end it.
- Adding lines to an empty file makes a patch. DiffPatch makes none, so the change would be lost.
