# Hidden-Markov-Model-Engine
Developed a general HMM engine that loads a hidden Markov model from a file, constructs internal representations of hidden and evidence states, and prints transition and observation tables. Implements filtering calculations for a given sequence, updating state distributions and alpha values stepwise, and outputs intermediate results for each observation. Designed for clarity, usability, and tested with manual verification of calculations.

====RUN THE CODE:
	java -jar HMM.jar HMM.txt R,F,B

HMM.txt - Provide the file name.
R,F,B - Comma-separated list of value letters.

====FUNCTIONALITY EXPLANATION:
- HMModel Class
	hiddenStates: List of possible hidden states.
	evidenceStates: List of possible evidence states (observations).
	transitionProbabilities: Map of transition probabilities between hidden states.
	startProbabilities: Map of start probabilities for each hidden state.
	evidenceProbabilities: Map of probabilities for the evidence (observations) given the hidden states.

- parseFile : Parses the HMM data from a CSV file and constructs an HMModel object containing the parsed data.

- printData : Prints out the entire HMM data (states and probabilities) in a human-readable format.
	
- normalize : Normalizes the given probabilities so that they sum to 1.

- forwardAlgorithm : Implements the Forward algorithm to compute the filtering of the given sequence of observations based on the HMM model.
Parameters:
	node: An object that contains all the HMM data (hidden states, evidence states, transition probabilities, evidence probabilities).
	sequence: An array of observation states, representing the sequence of observations we want to process.
Returns: 
	A list of maps (alphaList), where each map contains the forward probabilities for each hidden state at each time step.
Explanation:
	- prevAlpha: A map to store the forward probabilities for the hidden states at the previous time step. Initially, this will be used to store the forward probabilities at time 0.
	Time 0
	- The first observation in the sequence (sequence[0]) is processed.
	- Initial probability for each hidden state is computed: 
		1. The start probability P(state) represents the probability of the system starting in that state.
		2. The evidence probability P(observation | state) represents the probability of observing sequence[0] given the state.
	- The product of the start probability and the evidence probability gives the forward probability for each hidden state at time 0 (alpha_0(state)).
	- This calculation is done for every hidden state.
	- After computing the forward probabilities, they are normalized so that the probabilities sum to 1.
	Time 1 to N
	- Current State (currState): For each possible hidden state at time t, we calculate the forward probability (alpha_t(currState)).
	- Previous State (prevState):	The forward probability at time t depends on the probabilities of the previous time step (t-1). This is where recursion comes in.
	- For each previous hidden state (prevState), we use the transition probability P(currState | prevState), which represents the likelihood of transitioning from prevState to currState.
	- Sum of Transitions:	For each possible current hidden state (currState), we compute the sum of the product of:
	- The forward probability of the previous state at time t-1 (prevAlpha.get(prevState)).
	- The transition probability P(currState | prevState).
	- Probability: Once we have the sum, we multiply it by the evidence probability P(observation | currState) for the current observation (sequence[i]). This gives the unnormalized forward probability for the current hidden state at time t.
	- Normalization: After computing the forward probabilities for all hidden states at time t, we normalize them so that the probabilities sum to 1.
	- Update prevAlpha: The current forward probabilities (currentAlpha) become the previous forward probabilities for the next iteration.
	

=====OUTPUT of the file HMM.txt and sequence of R,F,B:

-----PRINT DATA-----
HIDDEN STATES : {O,A,N,}
EVIDENCE STATES : {R,F,B,}
P(A) : 0.4	P(N) : 0.3	P(O) : 0.3	
TRANSITION PROBABILITIES
P(O | O) : 0.5	P(A | O) : 0.4	P(N | O) : 0.1	
P(O | A) : 0.3	P(A | A) : 0.5	P(N | A) : 0.2	
P(O | N) : 0.0	P(A | N) : 0.4	P(N | N) : 0.6	
EVIDENCE PROBABILITIES
P(R | O) : 0.8	P(F | O) : 0.1	P(B | O) : 0.1	
P(R | A) : 0.2	P(F | A) : 0.4	P(B | A) : 0.4	
P(R | N) : 0.0	P(F | N) : 0.5	P(B | N) : 0.5	

---Current Observation in Sequence : R---
	Current State : O
	sum = alpha * P(O) = P(START|O) * P(R|O)0.24
	Current State : A
	sum = alpha * P(A) = P(START|A) * P(R|A)0.08000000000000002
	Current State : N
	sum = alpha * P(N) = P(START|N) * P(R|N)0.0
---NORMALIZED VALUES OF HIDDEN STATES FOR THE SEQUENCE R : {A=0.25000000000000006, N=0.0, O=0.75}

---Current Observation in Sequence : F
	Current State : O
	sum(O) = alpha * P(O|O) = 0.75 * 0.5
	sum(A) = alpha * P(O|A) = 0.25000000000000006 * 0.4
	sum(N) = alpha * P(O|N) = 0.0 * 0.1
	TOTAL = Sum * P(F|O) = 0.04750000000000001

	Current State : A
	sum(O) = alpha * P(A|O) = 0.75 * 0.3
	sum(A) = alpha * P(A|A) = 0.25000000000000006 * 0.5
	sum(N) = alpha * P(A|N) = 0.0 * 0.2
	TOTAL = Sum * P(F|A) = 0.13999999999999999

	Current State : N
	sum(O) = alpha * P(N|O) = 0.75 * 0.0
	sum(A) = alpha * P(N|A) = 0.25000000000000006 * 0.4
	sum(N) = alpha * P(N|N) = 0.0 * 0.6
	TOTAL = Sum * P(F|N) = 0.05000000000000002

---NORMALIZED VALUES OF HIDDEN STATES FOR THE SEQUENCE F : {A=0.5894736842105263, N=0.21052631578947373, O=0.2}

---Current Observation in Sequence : B
	Current State : O
	sum(O) = alpha * P(O|O) = 0.2 * 0.5
	sum(A) = alpha * P(O|A) = 0.5894736842105263 * 0.4
	sum(N) = alpha * P(O|N) = 0.21052631578947373 * 0.1
	TOTAL = Sum * P(B|O) = 0.03568421052631579

	Current State : A
	sum(O) = alpha * P(A|O) = 0.2 * 0.3
	sum(A) = alpha * P(A|A) = 0.5894736842105263 * 0.5
	sum(N) = alpha * P(A|N) = 0.21052631578947373 * 0.2
	TOTAL = Sum * P(B|A) = 0.15873684210526318

	Current State : N
	sum(O) = alpha * P(N|O) = 0.2 * 0.0
	sum(A) = alpha * P(N|A) = 0.5894736842105263 * 0.4
	sum(N) = alpha * P(N|N) = 0.21052631578947373 * 0.6
	TOTAL = Sum * P(B|N) = 0.18105263157894738

---NORMALIZED VALUES OF HIDDEN STATES FOR THE SEQUENCE B : {A=0.42276422764227645, N=0.48219792542753015, O=0.09503784693019343}

-----RESULT FOR EACH OBSERVATION IN SEQUENCE-----
	Sequence R : {A=0.25000000000000006, N=0.0, O=0.75}
	Sequence F : {A=0.5894736842105263, N=0.21052631578947373, O=0.2}
	Sequence B : {A=0.42276422764227645, N=0.48219792542753015, O=0.09503784693019343}