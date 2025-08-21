import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HMModel 
{
	private List<String> hiddenStates;
	private List<String> evidenceStates;
    private Map<String, Double> startProbabilities;
    private Map<String, List<Map<String, Double>>> transitionProbabilities;
    private Map<String, List<Map<String, Double>>> evidenceProbabilities;
    
    public HMModel(List<String> hiddenStates, List<String> evidenceStates) {
        this.hiddenStates = hiddenStates;
        this.evidenceStates = evidenceStates;
        this.startProbabilities = new HashMap<>();
        this.transitionProbabilities = new HashMap<>();
        this.evidenceProbabilities = new HashMap<>();
    }
    
    public void addStartProbability(String state, double probability) {
        startProbabilities.put(state, probability);
    }

    public void addTransitionProbability(String fromState, String toState, double probability) {
    	transitionProbabilities
        .computeIfAbsent(fromState, k -> new ArrayList<>())
        .add(Collections.singletonMap(toState, probability));
    }

    public void addEvidenceProbability(String evidence, String hiddenState, double probability) {
    	 evidenceProbabilities
         .computeIfAbsent(evidence, k -> new ArrayList<>())
         .add(Collections.singletonMap(hiddenState, probability));
    }

    public Double getStartProbability(String state) {
        return startProbabilities.getOrDefault(state, 0.0);
    }

    public Double getTransitionProbability(String fromState, String toState) 
    {
    	return transitionProbabilities
                .getOrDefault(fromState, new ArrayList<>())
                .stream()
                .filter(map -> map.containsKey(toState))
                .map(map -> map.get(toState))
                .findFirst()
                .orElse(0.0);
    }

    public Double getEvidenceProbability(String evidence, String state) 
    {
    	return evidenceProbabilities
                .getOrDefault(evidence, new ArrayList<>())
                .stream()
                .filter(map -> map.containsKey(state))
                .map(map -> map.get(state))
                .findFirst()
                .orElse(0.0);
    }
    
    public Map<String, Double> getStartProbabilities() 
    {
		return startProbabilities;
	}

	public void setStartProbabilities(Map<String, Double> startProbabilities) 
	{
		this.startProbabilities = startProbabilities;
	}

	public Map<String, List<Map<String, Double>>> getTransitionProbabilities() 
	{
		return transitionProbabilities;
	}

	public Map<String, List<Map<String, Double>>> getEvidenceProbabilities() 
	{
		return evidenceProbabilities;
	}

	public List<String> getHiddenStates() 
	{
		return hiddenStates;
	}

	public List<String> getEvidenceStates() 
	{
		return evidenceStates;
	}
    
}
