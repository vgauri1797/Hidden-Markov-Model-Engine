import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HMM {

	public static void main(String[] args) {
		String filename = args[0];
        String[] sequence = args[1].split(",");
        
        //Parse HMM data
        HMModel node = parseFile(filename);
        
        //Print HMM data with the probabilities categorized
        printData(node);          
        System.out.println();
        
        //Compute filtering of the sequence using forward algorithm
        List<Map<String, Double>> result = forwardAlgorithm(node, sequence);
        
        //Print result at each step based on the sequence
        System.out.println("-----RESULT FOR EACH OBSERVATION IN SEQUENCE-----");
        for (int i = 0; i < result.size(); i++) {
            System.out.println("\tSequence " + sequence[i] + " : " + result.get(i));
        }

	}
	
	//Parse HMM text file
	public static HMModel parseFile(String filename)
	{
        List<String> hiddenStates = new ArrayList<>();
        List<String> evidenceStates = new ArrayList<>();
        HMModel node = null;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) 
        {
            String line;
            while ((line = reader.readLine()) != null) 
            {
                List<String> values = new ArrayList(Arrays.asList(line.split(",")));
                switch (values.get(0)) 
                {
                    case "HIDDEN-STATES":
                    	values.remove(0);
                        hiddenStates = values;
                        break;
                    case "EVIDENCE-STATES":
                    	values.remove(0);
                        evidenceStates = values;
                        node = new HMModel(hiddenStates, evidenceStates);
                        break;
                    case "TRANSITION-PROBABILITY":
                        if (values.get(1).equals("START")) 
                        {
                            node.addStartProbability(values.get(2), Double.parseDouble(values.get(3)));
                        } 
                        else 
                        {
                            node.addTransitionProbability(values.get(1), values.get(2), Double.parseDouble(values.get(3)));
                        }
                        break;
                    case "EVIDENCE-PROBABILITY":
                        node.addEvidenceProbability(values.get(1), values.get(2), Double.parseDouble(values.get(3)));
                        break;
                }
            }
        } 
        catch (Exception e) 
        {
			e.printStackTrace();
		}
        return node;
    }
	
	//Print HMM Data
	public static void printData(HMModel node)
	{
		System.out.println("-----PRINT DATA-----");
		List<String> hiddenStates = node.getHiddenStates();
		List<String> evidenceStates = node.getEvidenceStates();
		Map<String, List<Map<String, Double>>> transition = node.getTransitionProbabilities();
		Map<String, Double> start = node.getStartProbabilities();
		Map<String, List<Map<String, Double>>> evidence = node.getEvidenceProbabilities();
		
		System.out.print("HIDDEN STATES : {");
		for(int i=0;i<hiddenStates.size();i++)
		{
			System.out.print(hiddenStates.get(i) + ",");
		}
		System.out.println("}");
		
		System.out.print("EVIDENCE STATES : {");
		for(int i=0;i<evidenceStates.size();i++)
		{
			System.out.print(evidenceStates.get(i) + ",");
		}
		System.out.println("}");
		
		for(String i : start.keySet())
		{
			System.out.print("P(" + i + ") : " + start.get(i) + "\t");
		}
		
		System.out.println();		
		
		System.out.println("TRANSITION PROBABILITIES");
		for(String i : hiddenStates)
		{
			for(String j : hiddenStates)
			{
				System.out.print("P(" + j + " | " + i + ") : " + node.getTransitionProbability(j, i) + "\t");
			}
			System.out.println();
		}
		
		System.out.println("EVIDENCE PROBABILITIES");
		for(String i : hiddenStates)
		{
			for(String j : evidenceStates)
			{
				System.out.print("P(" + j + " | " + i + ") : " + node.getEvidenceProbability(j, i) + "\t");
			}
			System.out.println();
		}
	}

	//Filtering computation using Forward Algorithm
	public static List<Map<String, Double>> forwardAlgorithm(HMModel node, String[] sequence) 
	{
	    List<Map<String, Double>> alphaList = new ArrayList<>();
	    Map<String, Double> prevAlpha = new HashMap<>();
	    
	    //Time 0 alpha calculation
	    System.out.println("---Current Observation in Sequence : " + sequence[0] + "---");
	    for (String state : node.getHiddenStates()) 
	    {
	    	System.out.println("\tCurrent State : " + state);
	        double initialProb = node.getStartProbability(state) *  node.getEvidenceProbability(sequence[0], state);
	        prevAlpha.put(state, initialProb);
	        System.out.println("\tsum = alpha * P(" + state + ") = P(START|" + state + ") * P(" + sequence[0] + "|" + state + ")" + initialProb);
	    }	    
	    normalize(prevAlpha);	    
	    System.out.println("---NORMALIZED VALUES OF HIDDEN STATES FOR THE SEQUENCE " + sequence[0] + " : " + prevAlpha + "\n");
	    
	    alphaList.add(new HashMap<>(prevAlpha));
	    
	    //Time 1 to N(End of Sequence) Calculation
	    for (int i = 1; i < sequence.length; i++) 
	    {
	    	System.out.println("---Current Observation in Sequence : " + sequence[i]);
	        Map<String, Double> currentAlpha = new HashMap<>();
	        for (String currState : node.getHiddenStates()) 
	        {
	            double sum = 0.0;
	            System.out.println("\tCurrent State : " + currState);
	            for (String prevState : node.getHiddenStates()) 
	            {
	            	//Sum += prevAlpha * P(CurState|PrevState)
	                sum += prevAlpha.get(prevState) * node.getTransitionProbability(prevState, currState);
	                System.out.println("\tsum(" + prevState + ") = alpha * P(" + currState + "|" + prevState + ") = " + prevAlpha.get(prevState) + " * " + node.getTransitionProbability(prevState, currState));
	            }
	            
	            //Total = Sum * P(Observation|CurState)
	            currentAlpha.put(currState, sum * node.getEvidenceProbability(sequence[i], currState));
	            System.out.println("\tTOTAL = " + "Sum * P(" + sequence[i] + "|" + currState + ") = " + sum * node.getEvidenceProbability(sequence[i], currState) + "\n");
	        }
	        
	        normalize(currentAlpha);
	        
	        //Current Alpha = normalized(alpha(curState))
	        System.out.println("---NORMALIZED VALUES OF HIDDEN STATES FOR THE SEQUENCE " + sequence[i] + " : " + currentAlpha + "\n");
	        alphaList.add(new HashMap<>(currentAlpha));
	        prevAlpha = currentAlpha;
	    }

	    return alphaList;
	}

	//Normalizing the values - Alpha
    private static void normalize(Map<String, Double> probability) 
    {
        double total = probability.values().stream().mapToDouble(Double::doubleValue).sum();
        for (Map.Entry<String, Double> data : probability.entrySet()) 
        {
        	data.setValue(data.getValue() / total);
        }
    }

}
