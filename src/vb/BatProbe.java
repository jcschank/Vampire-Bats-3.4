package vb;

import java.util.Arrays;

import observer.Probe;
import sim.util.Bag;
import sweep.SimStateSweep;

public class BatProbe extends Probe {
	//7-6-25
	public double cc = 0;
	public double cd = 0;
	public double dc = 0;
	public double dd = 0;
	public double observations = 0;
	public double friendsN  = 0;
	public double friendsSum = 0;
	public double friendsSum2 = 0;
	public double networkN  = 0;
	public double networkSum = 0;
	public double networkSum2 = 0;
	//Entropy 7-7-25
	public double pe = 0; //population entropy
	public double wge = 0; //group entropy
	public double eCount = 0;//
	public double[] eCountArr = {0.0, 0.0, 0.0, 0.0,0.0};
	public double corr_maxFxwge = 0.0;
	public final int TIE = 4;
	public double[] wFreqMax = {0.0, 0.0, 0.0, 0.0,0.0};//Max strategy in a group
	public double[] strategyMaxByGroupN = {0.0, 0.0, 0.0, 0.0, 0.0};//{CC, CD, DC, DD, TIE} for the wF
	public double[] strategyMaxByGroupCount = {0.0, 0.0, 0.0, 0.0, 0.0};//{CC, CD, DC, DD, TIE}

	public double ccAgeStarved = 0;
	public double ccAgeStarvedS2 = 0;
	public double ccAdultStarvedN = 0;
	public double ccJuvenileStarvedN = 0;
	public double ccAdultTotalDiedN = 0;
	public double ccJuvenileTotalDiedN = 0;
	public double cdAgeStarved = 0;
	public double cdAgeStarvedS2 = 0;
	public double cdAdultStarvedN = 0;
	public double cdJuvenileStarvedN = 0;
	public double cdAdultTotalDiedN = 0;
	public double cdJuvenileTotalDiedN = 0;
	public double dcAgeStarved = 0;
	public double dcAgeStarvedS2 = 0;
	public double dcAdultStarvedN = 0;
	public double dcJuvenileStarvedN = 0;
	public double dcAdultTotalDiedN = 0;
	public double dcJuvenileTotalDiedN = 0;
	public double ddAgeStarved = 0;
	public double ddAgeStarvedS2 = 0;
	public double ddAdultStarvedN = 0;
	public double ddJuvenileStarvedN = 0;
	public double ddAdultTotalDiedN = 0;
	public double ddJuvenileTotalDiedN = 0;

	public double meanDonationsN = 0;

	public double ccibi = 0;
	public double ccibiS2 = 0;
	public double ccibiN = 0;
	public double cdibi = 0;
	public double cdibiS2 = 0;
	public double cdibiN = 0;
	public double dcibi = 0;
	public double dcibiS2 = 0;
	public double dcibiN = 0;
	public double ddibi = 0;
	public double ddibiS2 = 0;
	public double ddibiN = 0;
	public double cco = 0;
	public double ccoS2 = 0;
	public double ccoN = 0;
	public double cdo = 0;
	public double cdoS2 = 0;
	public double cdoN = 0;
	public double dco = 0;
	public double dcoS2 = 0;
	public double dcoN = 0;
	public double ddo = 0;
	public double ddoS2 = 0;
	public double ddoN = 0;


	public double migrate = 0;
	public double migrateN = 0;
	public double groupAge = 0;
	public double groupAgeS2 = 0;
	public double groupAgeN = 0;

	//for charts
	public double batsBorn = 0;
	public double cheatMoms = 0;
	public double coopsMoms = 0;
	public double batsDiedYoung = 0;
	public double donations = 0;
	public double begs = 0;
	public double cheatLifeTimeFitness = 0;
	public double cheatLifeTimeN = 0;
	public double coopLifeTimeFitness = 0;
	public double coopLifeTimeN = 0;
	public double coopAge = 0;
	public double coopN = 0;
	public double cheatAge = 0;
	public double cheatN = 0;
	public double[] donationArray;
	public double friends = 0.0;
	public double friendsSD = 0;

	public void observe(Bat b) {
		if(isBurnIn()) {
			switch (b.cooperate) {
			case CoopCoop:
				if (b.age < b.lifeSpan) {
					ccAgeStarved += b.age;
					ccAgeStarvedS2 += b.age * b.age;
					if(b.age < BatBiology.TWOYEARS) {
						ccJuvenileStarvedN++;
						ccJuvenileTotalDiedN++;
					}
					else {
						ccAdultStarvedN++;
						ccAdultTotalDiedN++;
					}
				} else {
					if(b.age < BatBiology.TWOYEARS)
						ccJuvenileTotalDiedN++;
					else
						ccAdultTotalDiedN++;
				}
				cco += b.totalOffspring;
				ccoS2 += b.totalOffspring * b.totalOffspring;
				ccoN++;
				if (b.ibiN > 0) {
					double ibi = b.ibiTotal / b.ibiN;
					ccibi += ibi;
					ccibiS2 += ibi * ibi;
					ccibiN++;
				}
				break;
			case CoopDef:
				if (b.age < b.lifeSpan) {
					cdAgeStarved += b.age;
					cdAgeStarvedS2 += b.age * b.age;
					if(b.age < BatBiology.TWOYEARS) {
						cdJuvenileStarvedN++;
						cdJuvenileTotalDiedN++;
					}
					else {
						cdAdultStarvedN++;
						cdAdultTotalDiedN++;
					}
				} else {
					if(b.age < BatBiology.TWOYEARS)
						cdJuvenileTotalDiedN++;
					else
						cdAdultTotalDiedN++;
				}
				cdo += b.totalOffspring;
				cdoS2 += b.totalOffspring * b.totalOffspring;
				cdoN++;
				if (b.ibiN > 0) {
					double ibi = b.ibiTotal / b.ibiN;
					cdibi += ibi;
					cdibiS2 += ibi * ibi;
					cdibiN++;
				}
				break;
			case DefCoop:
				if (b.age < b.lifeSpan) {
					dcAgeStarved += b.age;
					dcAgeStarvedS2 += b.age * b.age;
					if(b.age < BatBiology.TWOYEARS) {
						dcJuvenileStarvedN++;
						dcJuvenileTotalDiedN++;
					}
					else {
						dcAdultStarvedN++;
						dcAdultTotalDiedN++;
					}
				} else {
					if(b.age < BatBiology.TWOYEARS)
						dcJuvenileTotalDiedN++;
					else
						dcAdultTotalDiedN++;
				}
				dco += b.totalOffspring;
				dcoS2 += b.totalOffspring * b.totalOffspring;
				dcoN++;
				if (b.ibiN > 0) {
					double ibi = b.ibiTotal / b.ibiN;
					dcibi += ibi;
					dcibiS2 += ibi * ibi;
					dcibiN++;
				}
				break;
			case DefDef:
				if (b.age < b.lifeSpan) {
					ddAgeStarved += b.age;
					ddAgeStarvedS2 += b.age * b.age;
					if(b.age < BatBiology.TWOYEARS) {
						ddJuvenileStarvedN++;
						ddJuvenileTotalDiedN++;
					}
					else {
						ddAdultStarvedN++;
						ddAdultTotalDiedN++;
					}
				} else {
					if(b.age < BatBiology.TWOYEARS)
						ddJuvenileTotalDiedN++;
					else
						ddAdultTotalDiedN++;
				}
				ddo += b.totalOffspring;
				ddoS2 += b.totalOffspring * b.totalOffspring;
				ddoN++;
				if (b.ibiN > 0) {
					double ibi = b.ibiTotal / b.ibiN;
					ddibi += ibi;
					ddibiS2 += ibi * ibi;
					ddibiN++;
				}
				break;
			}
		}
	}

	/*public void calcFriends(BatWorld state) {
		if(isBurnIn()) {
			Bag groups = state.sparseSpace.getAllObjects();
			for(int i=0; i<groups.numObjs;i++) {
				Group g = (Group)groups.objs[i];
				Bag members = g.members;
				for(int j=0;j<members.numObjs;j++) {
					Bat b = (Bat)members.objs[j];
					friendsN++;
					if(b.friends !=null) {
						double f = (double)b.friends.numObjs;
						friendsSum+= f;
						friendsSum2+=f*f;

					}
				}
			}
			if(friendsN>0) {
				friends = friendsSum/friendsN;
				friendsSD = this.sampleSD(friendsSum, friendsSum2, friendsN);
			}
			else {
				friends = 0;
				friendsSD = 0;
			}
		}
	}*/

	public double getFriendsMean() {
		if(friendsN>0) {
			return friendsSum/friendsN;
		}
		else {
			return 0;
		}
	}

	public double getFriendsSD() {
		if(friendsN>0) {
			return this.sampleSD(friendsSum, friendsSum2, friendsN);
		}
		else {
			return 0;
		}
	}

	public void calcNetwork(BatWorld state) { //does networks and friends
		if(isBurnIn()) {
			Bag groups = state.sparseSpace.getAllObjects();
			for(int i=0; i<groups.numObjs;i++) {
				Group g = (Group)groups.objs[i];
				Bag members = g.members;
				for(int j=0;j<members.numObjs;j++) {
					Bat b = (Bat)members.objs[j];
					friendsN++;
					networkN++;
					double x=0;
					if(b.friends !=null) {
						x = (double)b.friends.numObjs;
						friendsSum+= x;
						friendsSum2+=x*x;
					}
					if(b.mom != null) {
						x++; //add mom
					}
						
					if(b.sisters !=null) {
						x += (double)b.sisters.numObjs;
					}

					if(b.daughters !=null) {
						x+= (double)b.daughters.numObjs;
					}
					networkSum+= x;
					networkSum2+=x*x;
				}
			}
			if(networkN>0) {
				friends = networkSum/networkN;
				friendsSD = this.sampleSD(networkSum, networkSum2, networkN);
			}
			else {
				friends = 0;
				friendsSD = 0;
			}
		}
	}

	public double getNetworkMean() {
		if(networkN>0) {
			return networkSum/networkN;
		}
		else {
			return 0;
		}
	}

	public double getnetworkSD() {
		if(networkN>0) {

			return this.sampleSD(networkSum, networkSum2, networkN);
		}
		else {

			return friendsSD = 0;
		}
	}


	public double getMean(double mean, double n) {
		if(n >0)
			return mean/n;
		else
			return 0.0;
	}

	public double getSD(double mean,double s2, double n) {
		return sampleSD(mean, s2, n);
	}


	public double getGroupAge() {
		if(groupAgeN >0)
			return groupAge/groupAgeN;
		else
			return 0.0;
	}

	public double getGroupAgeSD() {
		return sampleSD(groupAge, groupAgeS2, groupAgeN);
	}

	public void setGroupAge(double groupAge) {
		if(isBurnIn()) {
			this.groupAge += groupAge;
			this.groupAgeS2 += groupAge*groupAge;
			this.groupAgeN ++;
		}
	}

	public double getMigrate() {
		if(migrateN >0)
			return migrate/migrateN;
		else
			return 0.0;
	}

	public void setMigrate(double migrate, double n) {
		if(isBurnIn()) {
			this.migrate += migrate;
			this.migrateN += n;
		}
	}


	public double[] getDonationArray() {
		return donationArray;
	}

	public void setDonationArray(double datum) {
		bin(donationArray,1.0,0.1,datum );
	}

	public void reSet(){

	}


	public boolean isBurnIn() {
		if(state.schedule.getTime()> burnIn)
			return true;
		else
			return false;
	}

	public double[] bin (double[] array, double stop, double increment, double datum) {
		long x = Math.round(stop/increment)+1;
		double compare = increment;
		for(int i = 0;i<x;i++) {
			if(datum<compare) {
				array[i]++;
				break;
			}
			compare+=increment;
		}
		return array;
	}

	public void recordStrategies(double cc, double cd, double dc, double dd) {
		if(isBurnIn()) {
			this.cc += cc;
			this.cd += cd;
			this.dc += dc;
			this.dd += dd;
			this.observations++;
		}
	}

	double log2(double x) {
		return Math.log10(x)/Math.log10(2.0);
	}

	public double shannonEntropy4Events(double cc, double cd, double dc, double dd) {
		double h = 0.0;
		if(cc > 0) {
			h = cc * log2(cc);
		}
		if(cd > 0) {
			h += cd * log2(cd);
		}
		if(dc > 0) {
			h += dc * log2(dc);
		}
		if(dd > 0) {
			h += dd * log2(dd);
		}
		return -h;
	}

	public double shannonEntropy2Events(double cc, double dd) {
		double h = 0.0;
		if(cc > 0) {
			h = cc * log2(cc);
		}

		if(dd > 0) {
			h += dd * log2(dd);
		}
		return -h;
	}

	public double[] group4Entropy(Group g) {
		double cc = 0, cd=0, dc =0, dd=0;
		double n = g.members.numObjs;

		for(int j=0;j<g.members.numObjs;j++) {
			Bat b = (Bat)g.members.objs[j];
			switch (b.cooperate) {
			case CoopCoop: cc++;
			break;
			case CoopDef: cd++;
			break;
			case DefCoop: dc++;
			break;
			case DefDef: dd++;
			break;
			}

		}//end group
		double[] data= {0,n,cc,cd,dc,dd};
		if(n>0) {
			cc = cc/n;
			cd = cd/n;
			dc = dc/n;
			dd = dd/n;
			data[0] =shannonEntropy4Events(cc,cd,dc,dd);
			return data;
		}
		else {
			return data;
		}
	}

	public double[] group2Entropy(Group g) {
		double cc = 0, dd=0;
		double n = g.members.numObjs;

		for(int j=0;j<g.members.numObjs;j++) {
			Bat b = (Bat)g.members.objs[j];
			switch (b.cooperate) {
			case CoopCoop: cc++;
			break;
			case DefDef: dd++;
			break;
			}

		}//end group
		double[] data= {0,n,cc,0,0,dd};
		if(n>0) {
			cc = cc/n;
			dd = dd/n;
			data[0] =shannonEntropy2Events(cc,dd);
			return data;
		}
		else {
			return data;
		}
	}

	public void entropyETC(BatWorld state) {
		if(isBurnIn()) {
			double[] wFreqMax = {0.0, 0.0, 0.0, 0.0,0.0};//Max strategy in a group
			double[] strategyMaxByGroupN = {0.0, 0.0, 0.0, 0.0, 0.0};//{CC, CD, DC, DD, TIE} for the wF
			double[] strategyMaxByGroupCount = {0.0, 0.0, 0.0, 0.0, 0.0};//{CC, CD, DC, DD, TIE}

			double cc = 0, cd=0, dc =0, dd=0, n = 0, wge = 0; 
			double[] data;
			Bag groups = state.sparseSpace.allObjects;
			for(int i = 0; i< groups.numObjs;i++) {
				Group g = (Group)groups.objs[i];
				switch(state.model) {
				case NoNetworks: 
					data = group2Entropy(g);
					wge+= data[0]*data[1];//weight group entropy
					n+= data[1];
					cc+= data[2];//cc
					dd+= data[5];//cd
					if(data[2] >= data[5]) {
						if(data[2] == data[5]) {
							wFreqMax[TIE]+=data[2] *data[1];//weight by n
							strategyMaxByGroupCount[TIE]++;
							strategyMaxByGroupN[TIE]+=data[1];
						}
						else {
							wFreqMax[Strategies.CoopCoop.id()]+=data[2] *data[1];//weight by n
							strategyMaxByGroupCount[Strategies.CoopCoop.id()]++; //counting groups
							strategyMaxByGroupN[Strategies.CoopCoop.id()]+=data[1];//counting numbers in group
						}
					}
					else {
						wFreqMax[Strategies.DefDef.id()]+=data[5] *data[1];//weight by n
						strategyMaxByGroupCount[Strategies.DefDef.id()]++; //counting groups
						strategyMaxByGroupN[Strategies.DefDef.id()]+=data[1];//counting numbers in group
					}
					break;
				case Mother_Daughters:; case Mother_Daughters_Sisters:; case Mother_Daughters_Sisters_Friends:
					data = group4Entropy(g);
					wge+= data[0]*data[1];//weight group entropy
					n+= data[1];
					cc+= data[2];//cc
					cd+= data[3];//cd
					dc+= data[4];//cd
					dd+= data[5];//dd
					double[] dataArr = {data[2],data[3],data[4],data[5]};
					int[] indicies = {0,1,2,3};
					branchlessSortDescending.branchlessSortDescending(dataArr, indicies);
					int top = indicies[0];//at least the greatest value, may be tied
					switch(top) {
					case 0: //cc
						if(dataArr[0] > dataArr[1]) {
							wFreqMax[Strategies.CoopCoop.id()]+=dataArr[0];// *data[1];//weight by n
							strategyMaxByGroupCount[Strategies.CoopCoop.id()]++; //counting groups
							strategyMaxByGroupN[Strategies.CoopCoop.id()]+=data[1];//counting numbers in group
						}else //tie
						{
							wFreqMax[TIE]+=dataArr[0];//*data[1];//weight by n
							strategyMaxByGroupCount[TIE]++;
							strategyMaxByGroupN[TIE]+=data[1];
						}
						break;
					case 1: //cd
						if(dataArr[0] > dataArr[1]) {
							wFreqMax[Strategies.CoopDef.id()]+=dataArr[0];// *data[1];//weight by n
							strategyMaxByGroupCount[Strategies.CoopDef.id()]++; //counting groups
							strategyMaxByGroupN[Strategies.CoopDef.id()]+=data[1];//counting numbers in group
						}else //tie
						{
							wFreqMax[TIE]+=dataArr[0];//*data[1];//weight by n
							strategyMaxByGroupCount[TIE]++;
							strategyMaxByGroupN[TIE]+=data[1];
						}
						break;
					case 2: //dc
						if(dataArr[0] > dataArr[1]) {
							wFreqMax[Strategies.DefCoop.id()]+=dataArr[0];// *data[1];//weight by n
							strategyMaxByGroupCount[Strategies.DefCoop.id()]++; //counting groups
							strategyMaxByGroupN[Strategies.DefCoop.id()]+=data[1];//counting numbers in group
						}else //tie
						{
							wFreqMax[TIE]+=dataArr[0];//*data[1];//weight by n
							strategyMaxByGroupCount[TIE]++;
							strategyMaxByGroupN[TIE]+=data[1];
						}
						break;
					case 3: //dd
						if(dataArr[0] > dataArr[1]) {
							wFreqMax[Strategies.DefDef.id()]+=dataArr[0];// *data[1];//weight by n
							strategyMaxByGroupCount[Strategies.DefDef.id()]++; //counting groups
							strategyMaxByGroupN[Strategies.DefDef.id()]+=data[1];//counting numbers in group
						}else //tie
						{
							wFreqMax[TIE]+=dataArr[0];//*data[1];//weight by n
							strategyMaxByGroupCount[TIE]++;
							strategyMaxByGroupN[TIE]+=data[1];
						}
						break;
					}//end switch

				}//end switch

			} //end for

			double pe = 0; //population entropy
			cc = cc/n;
			cd = cd/n;
			dc = dc/n;
			dd = dd/n;
			switch(state.model) {
			case NoNetworks: 
				pe = shannonEntropy2Events(cc,dd);
				break;
			case Mother_Daughters:; case Mother_Daughters_Sisters:; case Mother_Daughters_Sisters_Friends:
				pe = shannonEntropy4Events(cc,cd,dc,dd);
				break;
			}
			wge = wge/n; //weighted group entropy


			this.wge += wge; //add weighted group entropy
			this.pe += pe; //population entropy
			this.eCount++; //count simulation 


			for(int i= 0; i<wFreqMax.length;i++) {
				this.strategyMaxByGroupCount[i] += strategyMaxByGroupCount[i];
				if(strategyMaxByGroupN[i] > 0) {
					this.wFreqMax[i]+=wFreqMax[i]/strategyMaxByGroupN[i];//strategyMaxByGroupN[i];//compute frequency
					if(strategyMaxByGroupCount[i]> 0) {
						eCountArr[i]++; //counts whether a group of a given strategy type occurred
					}
				}
			}
		} //burnin
	}

	public double getWge() {
		if(eCount > 0) {
			return this.wge/this.eCount;
		}
		else {
			return 0.0;
		}
	}

	public double getPe() {
		if(eCount > 0) {
			return this.pe/this.eCount;
		}
		else {
			return 0.0;
		}
	}

	public double getWge_Pe_Ratio() {
		if(eCount > 0 && this.pe > 0) {
			return (this.wge/this.eCount)/(this.pe/this.eCount);
		}
		else {
			return 0.0;
		}
	}



	public BatProbe(SimStateSweep state, int burnIn, double min, double max, double interval) {
		super(state, burnIn, min, max, interval);
		BatWorld bw = (BatWorld)state;
		donationArray = new double[11];
		Arrays.fill(donationArray, 0.0);
	}

}
