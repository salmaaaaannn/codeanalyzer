package com.codeguard.cleaner;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates unified line-by-line diff representations comparing original and refactored code.
 */
public class CodeDiffViewer {

    public static class DiffLine {
        public enum Type { UNCHANGED, ADDED, REMOVED }

        private final Type type;
        private final String content;

        public DiffLine(Type type, String content) {
            this.type = type;
            this.content = content;
        }

        public Type getType() { return type; }
        public String getContent() { return content; }

        @Override
        public String toString() {
            char prefix = switch (type) {
                case ADDED -> '+';
                case REMOVED -> '-';
                case UNCHANGED -> ' ';
            };
            return prefix + " " + content;
        }
    }

    public List<DiffLine> generateDiff(String original, String proposed) {
        List<DiffLine> diff = new ArrayList<>();
        String[] origLines = original != null ? original.split("\r?\n") : new String[0];
        String[] propLines = proposed != null ? proposed.split("\r?\n") : new String[0];

        int max = Math.max(origLines.length, propLines.length);
        for (int i = 0; i < max; i++) {
            if (i < origLines.length && i < propLines.length) {
                if (origLines[i].equals(propLines[i])) {
                    diff.add(new DiffLine(DiffLine.Type.UNCHANGED, origLines[i]));
                } else {
                    diff.add(new DiffLine(DiffLine.Type.REMOVED, origLines[i]));
                    diff.add(new DiffLine(DiffLine.Type.ADDED, propLines[i]));
                }
            } else if (i < origLines.length) {
                diff.add(new DiffLine(DiffLine.Type.REMOVED, origLines[i]));
            } else {
                diff.add(new DiffLine(DiffLine.Type.ADDED, propLines[i]));
            }
        }

        return diff;
    }

    public String formatDiffAsString(String original, String proposed) {
        return computeUnifiedDiff(original, proposed, "file");
    }

    public String computeUnifiedDiff(String original, String proposed, String filePath) {
        List<DiffLine> diff = generateDiff(original, proposed);
        StringBuilder sb = new StringBuilder();
        sb.append("--- a/").append(filePath != null ? filePath : "Original").append("\n");
        sb.append("+++ b/").append(filePath != null ? filePath : "Proposed").append("\n");
        for (DiffLine line : diff) {
            sb.append(line.toString()).append("\n");
        }
        return sb.toString();
    }
}
