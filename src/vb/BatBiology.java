package vb;
/*
 * This class contains constants and static methods used for calculating primarily the physiology of
 * vampire bats.
 */
import ec.util.MersenneTwisterFast;
import sim.util.Bag;
import sim.util.distribution.Distributions;


public class BatBiology {

	public static final double DONATIONTIME = 8.0; //hours after feeding when a donation is given
	public static final int TWOYEARS = 730;
	public static final int PREGNANCY_DURATION = 150; //Five months: 5 * 30
	public static final int TEN_MONTHS = 300; //10 MONTHS: 10 * 30
	public static final int AGE_OF_FIRST_IBI = TEN_MONTHS + PREGNANCY_DURATION;
	public static final double RESOURCES = 1; //reproduction is 7 months; ignoring parental care for now; deducted from daily

	//Constants used for fast calculations below 

	public final static double WeightAtTwelveHours = weightAtTimeT(48.0);
	public final static double minSurvivalWeight = weightAtTimeT(60.0);
	public final static double weightAt8HoursAfterFeeding = weightAtTimeT(8.0);
	public final static double DAY = 24.0;
	public final static double EndDonation = weightAtTimeT(30.0);//recipient has received enough blood at this point


	/**
	 * Calculates the weight of a bat base on the time since feeding.
	 * @param time
	 * @return
	 */
	public static double weightAtTimeT(final double time) {
		return  FED_AT_T0 *Math.pow(time,-.126);
	}

	/**
	 * Given a bat's weight, this calculates the time since the last feeding or blood meal donation.
	 * @param weight
	 * @return
	 */
	public final static double FED_AT_T0 = 130.25;
	public final static double FED7 = Math.pow(130.25, 7);
	public final static double CONSTANT = 59.0/63.0;
	
	public static double timeGivenWeight(final double weight) {
		final double w = Math.pow(weight,7.0);
		final double num =weight/FED_AT_T0;
		return  FED7/(w * Math.pow(num,CONSTANT));
	}

	/**
	 * weight is lost as a function of time. This method is used for the time of blood meal requests, so it
	 * is some time after feed.  DAY (i.e. 24 hours) is from feeding to feeding.  There is also a deduction in weight
	 * from feeding to begging, or donationTime.  At feeding time to donation is deducted from the weight, then from
	 * donation to the next feeding takes DAY-donationTime. 
	 */

	public static double deduct24hours(double weight) {
		final double currentHours = timeGivenWeight(weight);//convert weight to time left
		double hours = currentHours + DAY;//calculate time needed
		return weightAtTimeT(hours);//convert back to weight
	}

	public static double deduct16hours(double weight) {
		final double currentHours = timeGivenWeight(weight);//convert weight to time left
		double hours = currentHours + 16.0;//calculate time needed
		return weightAtTimeT(hours);//convert back to weight
	}


	public static int lifeSpan(double meanAge, double sdAge,  MersenneTwisterFast random) {
		double tempMeanAge = meanAge/10000.0; //adjust for faster and more accurate calculation
		double tempsdAge = sdAge/10000.0;//adjust for faster and more accurate calculation
		double varAge = tempsdAge*tempsdAge;//Get variance
		double x = nextErlang(varAge,tempMeanAge,random) *10000.0;
		return (int)x;
	}

	/**
	 * Modified from MASON Distributions: handles the case of zero variance by returning the mean.
	 * Returns an erlang distributed random number with the given variance and mean.
	 */
	public static double nextErlang(double variance, double mean, MersenneTwisterFast randomGenerator) {
		if(variance <= 0.0) {
			return mean;
		}
		int k = (int)( (mean * mean ) / variance + 0.5 );
		k = (k > 0) ? k : 1;
		double a = k / mean;

		double prod = 1.0;
		for (int i = 0; i < k; i++) prod *= randomGenerator.nextDouble();
		return -Math.log(prod)/a;
	}
	
	public static int getGaussInt (MersenneTwisterFast random, double mean, double sd, double min, double max) {
		int n = (int)Math.round(mean + random.nextGaussian()*sd);
		while (n < min || n> max) {
			n = (int)Math.round(mean + random.nextGaussian()*sd);
		}
		
		return n;
	}


	public static Bag getPartnersGauss(Bag group, Bag partners, MersenneTwisterFast random, double mean, double sd, double min, double max) {
		int n = (int)Math.round(mean + random.nextGaussian()*sd);
		while (n < min || n> max) {
			n = (int)Math.round(mean + random.nextGaussian()*sd);
		}
		if(group.numObjs <= n) {
			partners.addAll(group);
			return partners;
		}
		group.shuffle(random);
		for(int i = 0; i<n;i++) {
			partners.add(group.objs[i]);
		}
		return partners;
	}
	
	public static int getErlangInt (MersenneTwisterFast random, double mean, double var) {
		int n =(int) Math.round(Distributions.nextErlang(var, mean, random));
		
		return n;
	}
	
	
	
	public static Bag getPartnersErlang(Bag group, Bag partners, MersenneTwisterFast random,  double mean, double var) {
		int n =(int) Distributions.nextErlang(var, mean, random);
		
		if(group.numObjs <= n) {
			partners.addAll(group);
			return partners;
		}
		group.shuffle(random);
		for(int i = 0; i<n;i++) {
			partners.add(group.objs[i]);
		}
		return partners;
	}
	
	public static int getUniformInt (MersenneTwisterFast random, double min, double max) {
		final int mi = (int)min, ma = (int)max+1;
		int dif = ma-mi;
		int n = random.nextInt(dif)+(int)min;
		return n;
	}
	
	public static Bag getPartnersUniform(Bag group, Bag partners, MersenneTwisterFast random,  double min, double max) {
		int n =getUniformInt(random,min,max);
		
		if(group.numObjs <= n) {
			partners.addAll(group);
			return partners;
		}
		group.shuffle(random);
		for(int i = 0; i<n;i++) {
			partners.add(group.objs[i]);
		}
		return partners;
	}
	
	public static Bag getPartnersUniform(Bag group, Bag partners, MersenneTwisterFast random,  int n) {
		
		if(group.numObjs <= n) {
			partners.addAll(group);
			return partners;
		}
		group.shuffle(random);
		for(int i = 0; i<n;i++) {
			partners.add(group.objs[i]);
		}
		return partners;
	}

}
