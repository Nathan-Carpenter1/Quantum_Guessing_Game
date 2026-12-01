package qmGuesserPack;

import java.util.ArrayList;

public class DiscreteGuesserV2 {
	//tables and measurements
	public ArrayList<ArrayList<Double>> table = new ArrayList<>();
	public ArrayList<ArrayList<Integer>> data = new ArrayList<>();
	
	public DiscreteGuesserV2() {
		
	}
	public DiscreteGuesserV2(ArrayList<ArrayList<Double>> inTable) {

	    table = new ArrayList<>(inTable);

	    data = new ArrayList<>();

	    // Initialize measurement histories for x, y, and z
	    for (int i = 0; i < 3; i++) {
	        data.add(new ArrayList<Integer>());
	    }
	}
	public DiscreteGuesserV2(DiscreteGuesserV2 d) {

	    table = new ArrayList<>();
	    for (ArrayList<Double> state : d.table) {
	        table.add(new ArrayList<>(state));
	    }

	    data = new ArrayList<>();
	    for (ArrayList<Integer> measurements : d.data) {
	        data.add(new ArrayList<>(measurements));
	    }
	}
	
	
	//adds a bloch vector candidate
	public void add(ArrayList<Double> bloch) {
		table.add(bloch);
	}
	//adds measurement to data
	public void measure(int dir, int res) {
		data.get(dir).add(res);
	}
	
	//calculates the log of the probability of getting a result from some bloch vector
	public double logProbPsi(ArrayList<Double> bloch, int result, int dir) {
		double res = (1+result*bloch.get(dir))/2;
		return Math.log(res);
	}
	
	public double pMGivePsiLOG(ArrayList<Double> bloch) { // computes log of the prob of getting all measurements from psi (bernuilli trials)
		double p =0;
		for(int i=0; i<data.size(); i++)for(int j =0; j<data.get(i).size(); j++) {
			p+=logProbPsi(bloch, data.get(i).get(j), i);
		}
		return p;
	}
	
	public double pMLog() { //Calculates the total log of prob of getting all the observed measurements 

	    double max = Double.NEGATIVE_INFINITY;

	    // Find maximum log likelihood
	    for (int i = 0; i < table.size(); i++) {

	        double p = pMGivePsiLOG(table.get(i));

	        if (p > max) {
	            max = p;
	        }
	    }

	    // Handle impossible measurement data
	    if (max == Double.NEGATIVE_INFINITY) {
	        return Double.NEGATIVE_INFINITY;
	    }

	    // Calculate shifted exponential sum
	    double sum = 0;

	    for (int i = 0; i < table.size(); i++) {

	        double p = pMGivePsiLOG(table.get(i));

	        sum += Math.exp(p - max);
	    }

	    return max + Math.log(sum) - Math.log(table.size());
	}
	
	public double pPsiGiveMLOG(ArrayList<Double> bloch) { //computes the log prob of a given bloch vector being the one that generated the observed results
	    return pMGivePsiLOG(bloch) - pMLog() - Math.log(table.size());
	}
	
	public double entropy() { //computes the entropy of the system

	    double entropy = 0;

	    for (ArrayList<Double> bloch : table) {

	        double logP = pPsiGiveMLOG(bloch);

	        if (logP != Double.NEGATIVE_INFINITY) {
	            double p = Math.exp(logP);
	            entropy -= p * logP;
	        }
	    }

	    return entropy;
	}
	
	public double pNextGiveM(int dir, int result) { //Approximates the probability of getting the next measurement for weighting

	    double total = 0;

	    for (ArrayList<Double> bloch : table) {

	        double pNext = (1 + result * bloch.get(dir)) / 2.0;

	        double pPsi = Math.exp(pPsiGiveMLOG(bloch));

	        total += pNext * pPsi;
	    }

	    return total;
	}
	
	public double entropyChange(int dir) { //computes the expected change of entropy in a direction 

	    DiscreteGuesserV2 d1 = new DiscreteGuesserV2(this);
	    DiscreteGuesserV2 d2 = new DiscreteGuesserV2(this);

	    d1.measure(dir, 1);
	    d2.measure(dir, -1);

	    double weight1 = pNextGiveM(dir, 1);
	    double weight2 = pNextGiveM(dir, -1);

	    double expectedEntropy =
	            weight1 * d1.entropy()
	          + weight2 * d2.entropy();

	    return entropy() - expectedEntropy;
	}
	
	public String getNext() { //chooses the direction with the greatest expected decrease in entropy

	    double xEn = entropyChange(0);
	    double yEn = entropyChange(1);
	    double zEn = entropyChange(2);

	    if (xEn > yEn && xEn > zEn) return "x";

	    if (yEn > zEn) return "y";

	    return "z";
	}
	
	public String currentPreditiction() { //prints the current prediction with the probability of it being correct
	    double bestLogP = Double.NEGATIVE_INFINITY;
	    ArrayList<Double> bestState = null;

	    for (ArrayList<Double> bloch : table) {

	        double logP = pPsiGiveMLOG(bloch);

	        if (logP > bestLogP) {
	            bestLogP = logP;
	            bestState = bloch;
	        }
	    }

	    if (bestState == null) {
	        return "No valid candidate states.";
	    }

	    double probability = Math.exp(bestLogP);

	    return "Current guess: (" +
	            bestState.get(0) + "," +
	            bestState.get(1) + "," +
	            bestState.get(2) +
	            ") | Probability: " + probability;
	}
	
	public int guessIndex() { //returns index of current guess

	    double bestLogP = Double.NEGATIVE_INFINITY;
	    int bestIndex = -1;

	    for (int i = 0; i < table.size(); i++) {

	        double logP = pPsiGiveMLOG(table.get(i));

	        if (logP > bestLogP) {
	            bestLogP = logP;
	            bestIndex = i;
	        }
	    }

	    return bestIndex;
	}
	
	public void removeIndex(int i) { //removes a candidate from table
		ArrayList<ArrayList<Double>> table2 = new ArrayList<>();
		for(int j=0; j<table.size(); j++) {
			if(j!=i) table2.add(table.get(j));
		}
		table=table2;
	}
	
	
	
}
