package com.codeguard.architecture;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite report representing cross-module, package dependency, coupling,
 * REST endpoint, and JPA entity relationship analysis findings.
 */
public class ArchitectureReport {

    public static class ModuleInfo {
        private String name;
        private String path;
        private String buildType; // MAVEN, GRADLE
        private List<String> childModules = new ArrayList<>();

        public ModuleInfo(String name, String path, String buildType) {
            this.name = name;
            this.path = path;
            this.buildType = buildType;
        }

        public String getName() { return name; }
        public String getPath() { return path; }
        public String getBuildType() { return buildType; }
        public List<String> getChildModules() { return childModules; }
        public void setChildModules(List<String> childModules) { this.childModules = childModules; }
    }

    public static class PackageCoupling {
        private String packageName;
        private int afferentCoupling; // Ca: Incoming
        private int efferentCoupling; // Ce: Outgoing
        private double instability; // I = Ce / (Ca + Ce)

        public PackageCoupling(String packageName, int afferentCoupling, int efferentCoupling) {
            this.packageName = packageName;
            this.afferentCoupling = afferentCoupling;
            this.efferentCoupling = efferentCoupling;
            int total = afferentCoupling + efferentCoupling;
            this.instability = total > 0 ? (double) efferentCoupling / total : 0.0;
        }

        public String getPackageName() { return packageName; }
        public int getAfferentCoupling() { return afferentCoupling; }
        public int getEfferentCoupling() { return efferentCoupling; }
        public double getInstability() { return instability; }
    }

    public static class PackageCycle {
        private List<String> cyclePath = new ArrayList<>();

        public PackageCycle(List<String> cyclePath) {
            this.cyclePath = cyclePath != null ? cyclePath : new ArrayList<>();
        }

        public List<String> getCyclePath() { return cyclePath; }
        public String getCycleDescription() {
            return String.join(" -> ", cyclePath);
        }
    }

    public static class RestEndpoint {
        private String httpMethod; // GET, POST, PUT, DELETE, PATCH, ANY
        private String urlPattern;
        private String controllerClass;
        private String handlerMethod;

        public RestEndpoint(String httpMethod, String urlPattern, String controllerClass, String handlerMethod) {
            this.httpMethod = httpMethod;
            this.urlPattern = urlPattern;
            this.controllerClass = controllerClass;
            this.handlerMethod = handlerMethod;
        }

        public String getHttpMethod() { return httpMethod; }
        public String getUrlPattern() { return urlPattern; }
        public String getControllerClass() { return controllerClass; }
        public String getHandlerMethod() { return handlerMethod; }
    }

    public static class EntityRelation {
        private String sourceEntity;
        private String targetEntity;
        private String relationType; // ManyToOne, OneToMany, ManyToMany, OneToOne
        private String fieldName;

        public EntityRelation(String sourceEntity, String targetEntity, String relationType, String fieldName) {
            this.sourceEntity = sourceEntity;
            this.targetEntity = targetEntity;
            this.relationType = relationType;
            this.fieldName = fieldName;
        }

        public String getSourceEntity() { return sourceEntity; }
        public String getTargetEntity() { return targetEntity; }
        public String getRelationType() { return relationType; }
        public String getFieldName() { return fieldName; }
    }

    private List<ModuleInfo> modules = new ArrayList<>();
    private List<PackageCoupling> couplingMetrics = new ArrayList<>();
    private List<PackageCycle> packageCycles = new ArrayList<>();
    private List<RestEndpoint> restEndpoints = new ArrayList<>();
    private List<EntityRelation> entityRelations = new ArrayList<>();

    public List<ModuleInfo> getModules() { return modules; }
    public void setModules(List<ModuleInfo> modules) { this.modules = modules; }

    public List<PackageCoupling> getCouplingMetrics() { return couplingMetrics; }
    public void setCouplingMetrics(List<PackageCoupling> couplingMetrics) { this.couplingMetrics = couplingMetrics; }

    public List<PackageCycle> getPackageCycles() { return packageCycles; }
    public void setPackageCycles(List<PackageCycle> packageCycles) { this.packageCycles = packageCycles; }

    public List<RestEndpoint> getRestEndpoints() { return restEndpoints; }
    public void setRestEndpoints(List<RestEndpoint> restEndpoints) { this.restEndpoints = restEndpoints; }

    public List<EntityRelation> getEntityRelations() { return entityRelations; }
    public void setEntityRelations(List<EntityRelation> entityRelations) { this.entityRelations = entityRelations; }
}
