package vb;

import ec.util.MersenneTwisterFast;
import sim.util.distribution.Distributions;

public class Test {
	static MersenneTwisterFast random = new MersenneTwisterFast( System.currentTimeMillis());
	
	public static void main(String[] args) {
		//System.out.println(BatBiology.weightAt8HoursAfterFeeding*0.05);
		for(int i=0;i<100;i++)
			System.out.println(BatBiology.lifeSpan(3285, 1095, random)/365);
		/*double[] age = new double[26];
		
		for(int i=0;i<26;i++) {
			age[i]=0.0;
		}
		
		for(int i=0;i<100000;i++) {
			int a = BatBiology.lifeSpan(2920, 1095, random)/365;
			for(int j=0;j<26;j++) {
				if(a >= 25) {
					age[25]++;
					break;
				}
				if(a == j) {
					age[j]++;
					break;
				}
				
			}
		}//end for
		
		for(int i=0;i<age.length;i++) {
			System.out.println(i + "\t"+age[i]);
		}*/
	}
		/*double n = 0.0;
		for (int i = 0;i<10000;i++)
			n+=BatBiology.getUniformInt( random,  2,7);
		
		System.out.println(n/10000);*/
		
		/*double[] distribution = new double[25];
		for(int i=0; i<distribution.length;i++) distribution[i]=0.0;
		double mean = 3.9;
		double sd = mean * 1.0;
		double var = sd*sd;
		double x =0;
		double x2 = 0;
		double z = 0;
		double n = 100000;
		for(int i=0; i<n;i++) {
			//z = Distributions.nextErlang(var, mean, random);
			z = BatBiology.nextErlang(var, mean, random);
			x+=z;
			x2+= z*z;
			double y=z;
			for(int j = 0; j< distribution.length;j++) {
				//if(y <= (double)(j+1)/25.0) {
				if(y <= (double)(j+1)) {
					distribution[j]++;
					break;
				}
				else if(j+1==25)
					distribution[j]++;
			}
		}
		double y = (x2 - (x*x)/n)/(n-1);
		for(int i=0; i<distribution.length;i++) {
			System.out.println(distribution[i]/n);
		}
		System.out.println("mean = "+(double)(x/n));
		System.out.println("variance = "+(double)Math.sqrt(y));
		System.out.println(BatBiology.EndDonation-BatBiology.WeightAtTwelveHours);*/


	/*public static void main(String[] args) {
		double[] distribution = new double[25];
		for(int i=0; i<distribution.length;i++) distribution[i]=0.0;
		//double mean =3285.0/10000.0;
		double mean = 0.3;
		//double variance = (1095.0*1095.0)/(10000.0*10000.0);
		double variance = 0.05*0.05;
		double x =0;
		double x2 = 0;
		double z = 0;
		double n = 100000;
		for(int i=0; i<n;i++) {
			z = Distributions.nextErlang(variance, mean, random);
			//z = z*10000.0;
			x+=z;
			x2+= z*z;
			//double y = z/365.0;//convert to years
			double y=z;
			for(int j = 0; j< distribution.length;j++) {
				if(y <= (double)(j+1)/25.0) {
					distribution[j]++;
					break;
				}
				else if(j+1==25 && y >= j+1)
					distribution[j]++;
			}
			//System.out.println((int)(z));
			//System.out.println((z));
		}
		double y = (x2 - (x*x)/n)/(n-1);
		for(int i=0; i<distribution.length;i++) {
			System.out.println(distribution[i]/n);
		}
		//System.out.println("mean = "+(int)(x/n));
		//System.out.println("variance = "+(int)Math.sqrt(y));
		System.out.println("mean = "+(double)(x/n));
		System.out.println("variance = "+(double)Math.sqrt(y));
	}*/


	/*public static void main(String[] args) {
		double weight = BatBiology.FED_AT_T0;
		double time = 1;
		System.out.println(weight);
		for(int i= 1; i<=60;i++) {
			//weight = BatBiology.dailyWeightDeduction(weight, (double)i);
			weight = BatBiology.weightAtTimeT((double)i);
			time = BatBiology.timeGivenWeight(weight);
			System.out.println((61-i)+1+"  "+weight+ "  "+(60-time)+"  "+time);
		}
		System.out.println(BatBiology.WeightAtTwelveHours);
		System.out.println(BatBiology.minSurvivalWeight);
		System.out.println(BatBiology.deduct24hours(130.25));//convert back to weight);
		System.out.println(BatBiology.weightAt8HoursAfterFeeding);
		double w = BatBiology.weightAt8HoursAfterFeeding;
		w = BatBiology.weightAt8HoursAfterFeeding - 0.05*BatBiology.weightAt8HoursAfterFeeding;
		double t = BatBiology.timeGivenWeight(w);
		System.out.println(w+"  "+t);
		System.out.println(BatBiology.deduct16hours(w));
		System.out.println(BatBiology.deduct24hours( BatBiology.FED_AT_T0));
		double w2 = BatBiology.WeightAtTwelveHours;
		w2 += 0.05*BatBiology.weightAt8HoursAfterFeeding;
		System.out.println(w2);
		System.out.println(BatBiology.deduct16hours(BatBiology.weightAt8HoursAfterFeeding-0.05*BatBiology.weightAt8HoursAfterFeeding));
	}*/

}
