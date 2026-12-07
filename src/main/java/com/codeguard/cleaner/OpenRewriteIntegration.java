package com.codeguard.cleaner;

import java.util.List;

/**
 * Catalogue and integration facade for declarative automated refactoring recipes.
 */
public class OpenRewriteIntegration {

    public static class RefactoringRecipe {
        private final String id;
        private final String name;
        private final String description;
        private final String category;

        public RefactoringRecipe(String id, String name, String description, String category) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }

        @Override
        public String toString() {
            return name + " (" + id + ")";
        }
    }

    public List<RefactoringRecipe> getAvailableRecipes() {
        return List.of(
                new RefactoringRecipe("org.openrewrite.java.cleanup.UseTryWithResources",
                        "Migrate to Try-with-Resources",
                        "Replaces manual try-finally stream/connection closes with automatic try-with-resources.",
                        "Resource Management"),
                new RefactoringRecipe("org.openrewrite.java.cleanup.RemoveUnusedImports",
                        "Remove Unused Imports",
                        "Eliminates unreferenced single-type import statements across compilation units.",
                        "Code Style"),
                new RefactoringRecipe("org.openrewrite.java.cleanup.SimplifyConstantIfBranchExecution",
                        "Simplify Constant Conditionals",
                        "Simplifies if conditions evaluating literal boolean or constant expressions.",
                        "Control Flow"),
                new RefactoringRecipe("org.openrewrite.java.migrate.UpgradeToJava17",
                        "Adopt Modern Java 17 Idioms",
                        "Converts old idioms to switch expressions, pattern matching instanceof, and text blocks.",
                        "Modernization")
        );
    }
}
