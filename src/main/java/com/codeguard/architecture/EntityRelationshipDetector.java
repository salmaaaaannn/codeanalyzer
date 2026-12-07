package com.codeguard.architecture;

import com.codeguard.architecture.ArchitectureReport.EntityRelation;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Detects JPA / Hibernate entity relationships (@ManyToOne, @OneToMany, @ManyToMany, @OneToOne).
 */
public class EntityRelationshipDetector {

    public List<EntityRelation> detectRelationships(String repoRootPath) {
        List<EntityRelation> relations = new ArrayList<>();
        if (repoRootPath == null) return relations;

        Path root = Paths.get(repoRootPath);
        if (!Files.exists(root)) return relations;

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(file -> {
                      try {
                          CompilationUnit cu = StaticJavaParser.parse(file);
                          cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
                              if (isJpaEntity(clazz)) {
                                  String sourceEntity = clazz.getNameAsString();
                                  for (FieldDeclaration field : clazz.getFields()) {
                                      for (AnnotationExpr ann : field.getAnnotations()) {
                                          String annName = ann.getNameAsString();
                                          if (isRelationAnnotation(annName)) {
                                              String targetEntity = extractTargetType(field.getCommonType().asString());
                                              String fieldName = field.getVariables().isEmpty() ? "" : field.getVariable(0).getNameAsString();
                                              relations.add(new EntityRelation(sourceEntity, targetEntity, annName, fieldName));
                                          }
                                      }
                                  }
                              }
                          });
                      } catch (Exception ignored) {
                      }
                  });
        } catch (IOException ignored) {
        }

        return relations;
    }

    private boolean isJpaEntity(ClassOrInterfaceDeclaration clazz) {
        return clazz.getAnnotations().stream().anyMatch(a ->
                "Entity".equals(a.getNameAsString()) || "Table".equals(a.getNameAsString()));
    }

    private boolean isRelationAnnotation(String name) {
        return "ManyToOne".equals(name) ||
               "OneToMany".equals(name) ||
               "ManyToMany".equals(name) ||
               "OneToOne".equals(name);
    }

    private String extractTargetType(String typeStr) {
        if (typeStr == null) return "Object";
        // Handle generic collections like List<OrderItem>, Set<Role>
        int openBracket = typeStr.indexOf('<');
        int closeBracket = typeStr.lastIndexOf('>');
        if (openBracket >= 0 && closeBracket > openBracket) {
            return typeStr.substring(openBracket + 1, closeBracket).trim();
        }
        return typeStr.trim();
    }
}
