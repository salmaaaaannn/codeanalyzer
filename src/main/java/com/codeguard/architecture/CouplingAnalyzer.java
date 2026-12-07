package com.codeguard.architecture;

import com.codeguard.architecture.ArchitectureReport.PackageCoupling;

import java.util.*;

/**
 * Computes Martin's package coupling metrics:
 * Afferent Coupling (Ca), Efferent Coupling (Ce), and Instability Index (I = Ce / (Ca + Ce)).
 */
public class CouplingAnalyzer {

    public List<PackageCoupling> calculateMetrics(Map<String, Set<String>> packageGraph) {
        List<PackageCoupling> list = new ArrayList<>();
        if (packageGraph == null || packageGraph.isEmpty()) {
            return list;
        }

        // Calculate Efferent Coupling (Ce) = number of outgoing dependencies
        Map<String, Integer> ceMap = new HashMap<>();
        // Calculate Afferent Coupling (Ca) = number of incoming dependencies
        Map<String, Integer> caMap = new HashMap<>();

        for (String pkg : packageGraph.keySet()) {
            ceMap.put(pkg, packageGraph.get(pkg).size());
            caMap.putIfAbsent(pkg, 0);
        }

        for (Map.Entry<String, Set<String>> entry : packageGraph.entrySet()) {
            for (String targetPkg : entry.getValue()) {
                caMap.put(targetPkg, caMap.getOrDefault(targetPkg, 0) + 1);
            }
        }

        for (String pkg : packageGraph.keySet()) {
            int ca = caMap.getOrDefault(pkg, 0);
            int ce = ceMap.getOrDefault(pkg, 0);
            list.add(new PackageCoupling(pkg, ca, ce));
        }

        // Sort by package name for clarity
        list.sort(Comparator.comparing(PackageCoupling::getPackageName));
        return list;
    }
}
