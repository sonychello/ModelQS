
package org.example.simulation.optimization;

import org.example.simulation.optimization.OptimizationData.FoundConfiguration;
import org.example.simulation.optimization.OptimizationData.GraphSample;

import java.util.List;

public class OptimizationResult {

    private final List<FoundConfiguration> successfulConfigurations;
    private final List<GraphSample> graphSamples;
    private final int iteration;
    private final boolean iterationLimitReached;

    public OptimizationResult(
            List<FoundConfiguration> successfulConfigurations,
            List<GraphSample> graphSamples,
            int iteration,
            boolean iterationLimitReached
    ) {

        this.successfulConfigurations =
                successfulConfigurations;

        this.graphSamples = graphSamples;
        this.iteration = iteration;
        this.iterationLimitReached = iterationLimitReached;
    }

    public List<FoundConfiguration> successfulConfigurations() {
        return successfulConfigurations;
    }

    public List<GraphSample> graphSamples() {
        return graphSamples;
    }

    public int iteration() {
        return iteration;
    }

    public boolean iterationLimitReached() {
        return iterationLimitReached;
    }

    public int successfulCount() {
        return successfulConfigurations.size();
    }
}
