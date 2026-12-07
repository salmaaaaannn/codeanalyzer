package com.codeguard.architecture;

import com.codeguard.architecture.ArchitectureReport.RestEndpoint;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MemberValuePair;
import com.github.javaparser.ast.expr.SingleMemberAnnotationExpr;
import com.github.javaparser.ast.expr.NormalAnnotationExpr;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Discovers REST endpoints in Spring Web and JAX-RS applications.
 */
public class EndpointDetector {

    public List<RestEndpoint> detectEndpoints(String repoRootPath) {
        List<RestEndpoint> endpoints = new ArrayList<>();
        if (repoRootPath == null) return endpoints;

        Path root = Paths.get(repoRootPath);
        if (!Files.exists(root)) return endpoints;

        try (Stream<Path> stream = Files.walk(root)) {
            stream.filter(Files::isRegularFile)
                  .filter(p -> p.toString().endsWith(".java"))
                  .forEach(file -> {
                      try {
                          CompilationUnit cu = StaticJavaParser.parse(file);
                          cu.findAll(ClassOrInterfaceDeclaration.class).forEach(clazz -> {
                              String basePath = extractClassBasePath(clazz);
                              for (MethodDeclaration method : clazz.getMethods()) {
                                  for (AnnotationExpr ann : method.getAnnotations()) {
                                      RestEndpoint endpoint = mapAnnotationToEndpoint(ann, basePath, clazz.getNameAsString(), method.getNameAsString());
                                      if (endpoint != null) {
                                          endpoints.add(endpoint);
                                      }
                                  }
                              }
                          });
                      } catch (Exception ignored) {
                      }
                  });
        } catch (IOException ignored) {
        }

        return endpoints;
    }

    private String extractClassBasePath(ClassOrInterfaceDeclaration clazz) {
        for (AnnotationExpr ann : clazz.getAnnotations()) {
            String name = ann.getNameAsString();
            if ("RequestMapping".equals(name) || "Path".equals(name)) {
                return extractAnnotationValue(ann);
            }
        }
        return "";
    }

    private RestEndpoint mapAnnotationToEndpoint(AnnotationExpr ann, String basePath, String className, String methodName) {
        String name = ann.getNameAsString();
        String httpMethod = null;
        String subPath = "";

        switch (name) {
            case "GetMapping", "GET" -> {
                httpMethod = "GET";
                subPath = extractAnnotationValue(ann);
            }
            case "PostMapping", "POST" -> {
                httpMethod = "POST";
                subPath = extractAnnotationValue(ann);
            }
            case "PutMapping", "PUT" -> {
                httpMethod = "PUT";
                subPath = extractAnnotationValue(ann);
            }
            case "DeleteMapping", "DELETE" -> {
                httpMethod = "DELETE";
                subPath = extractAnnotationValue(ann);
            }
            case "PatchMapping", "PATCH" -> {
                httpMethod = "PATCH";
                subPath = extractAnnotationValue(ann);
            }
            case "RequestMapping", "Path" -> {
                httpMethod = "ANY";
                subPath = extractAnnotationValue(ann);
            }
        }

        if (httpMethod != null) {
            String fullPath = combinePaths(basePath, subPath);
            return new RestEndpoint(httpMethod, fullPath, className, methodName);
        }
        return null;
    }

    private String extractAnnotationValue(AnnotationExpr ann) {
        if (ann instanceof SingleMemberAnnotationExpr single) {
            return cleanQuotes(single.getMemberValue().toString());
        } else if (ann instanceof NormalAnnotationExpr normal) {
            for (MemberValuePair pair : normal.getPairs()) {
                String k = pair.getNameAsString();
                if ("value".equals(k) || "path".equals(k)) {
                    return cleanQuotes(pair.getValue().toString());
                }
            }
        }
        return "";
    }

    private String cleanQuotes(String text) {
        if (text == null) return "";
        return text.replace("\"", "").trim();
    }

    private String combinePaths(String base, String sub) {
        if (base == null) base = "";
        if (sub == null) sub = "";
        base = base.trim();
        sub = sub.trim();

        if (base.isEmpty() && sub.isEmpty()) return "/";
        if (base.isEmpty()) return sub.startsWith("/") ? sub : "/" + sub;
        if (sub.isEmpty()) return base.startsWith("/") ? base : "/" + base;

        if (!base.startsWith("/")) base = "/" + base;
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        if (!sub.startsWith("/")) sub = "/" + sub;

        return base + sub;
    }
}
