package com.codeguard.architecture;

import com.codeguard.architecture.ArchitectureReport.ModuleInfo;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Discovers Maven parent/child modules and Gradle multi-project setups.
 */
public class ModuleDetector {

    public List<ModuleInfo> detectModules(String repoRootPath) {
        List<ModuleInfo> modules = new ArrayList<>();
        if (repoRootPath == null || repoRootPath.isBlank()) {
            return modules;
        }

        Path root = Paths.get(repoRootPath);
        if (!Files.isDirectory(root)) {
            return modules;
        }

        // 1. Check Maven multi-module
        Path pomFile = root.resolve("pom.xml");
        if (Files.exists(pomFile)) {
            ModuleInfo rootModule = new ModuleInfo(root.getFileName().toString(), root.toString(), "MAVEN");
            List<String> subModules = parseMavenModules(pomFile);
            rootModule.setChildModules(subModules);
            modules.add(rootModule);

            for (String sub : subModules) {
                Path subDir = root.resolve(sub);
                ModuleInfo child = new ModuleInfo(sub, subDir.toString(), "MAVEN");
                Path subPom = subDir.resolve("pom.xml");
                if (Files.exists(subPom)) {
                    child.setChildModules(parseMavenModules(subPom));
                }
                modules.add(child);
            }
        }

        // 2. Check Gradle multi-project
        Path gradleSettings = root.resolve("settings.gradle");
        Path gradleKtsSettings = root.resolve("settings.gradle.kts");
        Path activeSettings = Files.exists(gradleSettings) ? gradleSettings :
                (Files.exists(gradleKtsSettings) ? gradleKtsSettings : null);

        if (activeSettings != null) {
            ModuleInfo gradleRoot = new ModuleInfo(root.getFileName().toString(), root.toString(), "GRADLE");
            List<String> subProjects = parseGradleSubprojects(activeSettings);
            gradleRoot.setChildModules(subProjects);
            if (modules.isEmpty()) {
                modules.add(gradleRoot);
            }
            for (String sub : subProjects) {
                Path subDir = root.resolve(sub);
                modules.add(new ModuleInfo(sub, subDir.toString(), "GRADLE"));
            }
        }

        if (modules.isEmpty()) {
            // Standalone or unknown project root
            modules.add(new ModuleInfo(root.getFileName().toString(), root.toString(), "STANDALONE"));
        }

        return modules;
    }

    private List<String> parseMavenModules(Path pomPath) {
        List<String> list = new ArrayList<>();
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
            dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(pomPath.toFile());

            NodeList moduleNodes = doc.getElementsByTagName("module");
            for (int i = 0; i < moduleNodes.getLength(); i++) {
                String mod = moduleNodes.item(i).getTextContent();
                if (mod != null && !mod.isBlank()) {
                    list.add(mod.trim());
                }
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private List<String> parseGradleSubprojects(Path settingsFile) {
        List<String> list = new ArrayList<>();
        try {
            String content = Files.readString(settingsFile);
            Pattern pattern = Pattern.compile("include\\s+['\"](?::)?([a-zA-Z0-9_-]+)['\"]");
            Matcher matcher = pattern.matcher(content);
            while (matcher.find()) {
                list.add(matcher.group(1));
            }
        } catch (IOException ignored) {
        }
        return list;
    }
}
