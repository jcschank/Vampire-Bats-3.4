package vb;

import sweep.SimStateSweep;
import observer.Observer;
import sim.engine.SimState;
import sim.util.Bag;
import sweep.CustomData;
import sweep.ParameterSweeper;

public class Experimenter extends Observer {
	BatProbe probe = null;
	CustomData custom = null;


	public Experimenter(String fileName, String folderName, SimStateSweep state, ParameterSweeper sweeper,
			String precision, String[] headers) {
		super(fileName, folderName, state, sweeper, precision, headers);
		if(state.paramSweeps) {
			//custom = new CustomData(state, handler.getFolderName(),handler.getFileName(),"Extinctions", handler.getPrecision());
			//custom.printDate("Start");
		}
	}

	public BatProbe getProbe() {
		return probe;
	}

	public void setProbe(BatProbe probe) {
		this.probe = probe;
	}

	public double getBatsN(){
		double bats = 0;
		if(agents != null && agents.numObjs > 0){
			for(int i= 0;i<agents.numObjs;i++){
				Group g = (Group)agents.objs[i];
				bats += g.getSize();
			}
		}
		return bats;
	}

	public boolean nextInterval(double cc, double cd, double dc, double dd) {
		BatWorld bw = (BatWorld)state;
		probe.recordStrategies(cc, cd, dc, dd);
		data.add(agents.numObjs);//number of groups in population, G
		if(bw.model == Models.OnlyDefectors) {//we only want the time step numbers
			data.add(cc);//number of bats CC, CC
			data.add(cd);//number of bats CD, CD
			data.add(dc);//number of bats DC, DC
			data.add(dd);//number of bats DD, DD
		}
		else {//averaging over time steps
			data.add(probe.getMean(probe.cc, probe.observations));//number of bats CC, CC
			data.add(probe.getMean(probe.cd, probe.observations));//number of bats CD, CD
			data.add(probe.getMean(probe.dc, probe.observations));//number of bats DC, DC
			data.add(probe.getMean(probe.dd, probe.observations));//number of bats DD, DD
		}
		data.add(donations(bw));//Mean number of donations MD
		data.add(probe.getMean(probe.cco, probe.ccoN));//Offspring cc, CCO
		data.add(probe.getSD(probe.cco, probe.ccoS2, probe.ccoN));//Offspring cc sd, CCOSD
		data.add(probe.getMean(probe.cdo, probe.cdoN));//Offspring cd, CDO
		data.add(probe.getSD(probe.cdo, probe.cdoS2, probe.cdoN));//Offspring cd sd, CDOSD
		data.add(probe.getMean(probe.dco, probe.dcoN));//Offspring dc, DCO
		data.add(probe.getSD(probe.dco, probe.dcoS2, probe.dcoN));//Offspring dc sd, DCOSD
		data.add(probe.getMean(probe.ddo, probe.ddoN));//Offspring dc, DCO
		data.add(probe.getSD(probe.ddo, probe.ddoS2, probe.ddoN));//Offspring dd sd, DDOSD
		data.add(probe.getMean(probe.ccibi, probe.ccibiN));//Ibi cc, CCibi
		data.add(probe.getSD(probe.ccibi, probe.ccibiS2, probe.ccibiN));//IBi cc sd, CCibiSD
		data.add(probe.getMean(probe.cdibi, probe.cdibiN));//Ibi cd, CDibi
		data.add(probe.getSD(probe.cdibi, probe.cdibiS2, probe.cdibiN));//IBi cd sd, CDibiSD
		data.add(probe.getMean(probe.dcibi, probe.dcibiN));//Ibi dc, DCibi
		data.add(probe.getSD(probe.dcibi, probe.dcibiS2, probe.dcibiN));//IBi dc sd, DCibiSD
		data.add(probe.getMean(probe.ddibi, probe.ddibiN));//Ibi dd, DDibi
		data.add(probe.getSD(probe.ddibi, probe.ddibiS2, probe.ddibiN));//IBi dd sd, DDibiSD
		//frequency of starvation by strategy 7-4-25
		data.add(probe.ccAdultStarvedN + probe.ccJuvenileStarvedN);//Starved cc, CCSN
		data.add(probe.ccAdultTotalDiedN + probe.ccJuvenileTotalDiedN);// CCTN
		data.add(probe.cdAdultStarvedN + probe.cdJuvenileStarvedN);//Starved cc, CDSN
		data.add(probe.cdAdultTotalDiedN + probe.cdJuvenileTotalDiedN);//CDTN
		data.add(probe.dcAdultStarvedN + probe.dcJuvenileStarvedN);//Starved dc, DCSN
		data.add(probe.dcAdultTotalDiedN + probe.dcJuvenileTotalDiedN);//DCTN
		data.add(probe.ddAdultStarvedN + probe.ddJuvenileStarvedN);//Starved dd, DDS
		data.add(probe.ddAdultTotalDiedN + probe.ddJuvenileTotalDiedN);//DDTN
		data.add(probe.getMigrate());//Migrate, M
		data.add(probe.getGroupAge());//Group lifespan, GL
		data.add(probe.getGroupAgeSD());//Group lifespan SD, GLSD
		probe.calcNetwork(bw);
		data.add(probe.getFriendsMean());//friends
		data.add(probe.getFriendsSD());//friendsSD
		data.add(probe.getNetworkMean());//net
		data.add(probe.getnetworkSD());//netSD

		//New data collection added 7-4-25: Adults and Juveniles starved
		data.add(probe.ccAdultStarvedN);//Starved cc, CCSA
		data.add(probe.ccJuvenileStarvedN);//Starved cc, CCSJ
		data.add(probe.cdAdultStarvedN);//Starved cd, CDSA
		data.add(probe.cdJuvenileStarvedN);//Starved cd, CDSJ
		data.add(probe.dcAdultStarvedN);//Starved dc, DCSA
		data.add(probe.dcJuvenileStarvedN);//Starved dc, DCSJ
		data.add(probe.ddAdultStarvedN);//Starved dd, DDSA
		data.add(probe.ddJuvenileStarvedN);//Starved dd, DDSJ

		data.add(cc);//number of bats CC, CC
		data.add(cd);//number of bats CD, CD
		data.add(dc);//number of bats DC, DC
		data.add(dd);//number of bats DD, DD

		probe.entropyETC(bw);
		data.add(probe.getPe());//population entropy
		data.add(probe.getWge_Pe_Ratio());//get the wge/pe ratio. wge = Wge_Pe_Ratio * pe
		for(int i=0;i<probe.wFreqMax.length;i++) {//weighted max frequencies
			if(probe.eCountArr[i] > 0)
				data.add(probe.wFreqMax[i]/probe.eCountArr[i]);
			else
				data.add(0);
		}
		for(int i=0;i<probe.strategyMaxByGroupCount.length;i++) {//number of groups with with a given max strategy
			if(probe.eCount > 0)
				data.add(probe.strategyMaxByGroupCount[i]/probe.eCount);
			else
				data.add(0);
		}
		//G,CC, CD, DC, DD, MD, CCO,CCOSD, CDO,CDOSD, DCO,DCOSD,DDO,DDOSD,CCibi, CCibiSD, CDibi, CDibiSD. DCibi, DCibiSD, DDibi, DDibiSD,
		//CCSN,CCTN, CDSN,CDTN,DCSN,DCTN,DDSN,DDTN,
		//M, GL, GLSD,friends, friendsSd,net,netSD,CCSA, CCSJ, CDSA,CDSJ ,DCSA, DCSJ, DDSA,DDSJ,CCt,CDt,DCt,DDt,pe, wge
		//Fcc, Fcd,Fdc, Fdd, Ftie, Ncc, Ncd, Ndc, Ndd, Ntie
		return false;
	}

	/**
	 * Calculates mean offer for time series chart.
	 * @param state
	 */
	public void freqCoop(int index,BatWorld state) {
		double offer = 0;
		Bag agents = state.sparseSpace.getAllObjects();
		int n = 0;
		for(int i=0; i< agents.numObjs; i++) {
			Group g = (Group)agents.objs[i];
			for(int j=0;j<g.members.numObjs;j++) {
				Bat a = (Bat)g.members.objs[j];
				offer += (a.share>0)?1.0:0.0;
				n++;
			}
		}
		offer = offer/(double)n;
		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(index,time, offer, true, 1000);//update the chart with up to a 1000 milisecond delay
	}

	public void numBats(int index,BatWorld state) {
		double n = getBatsN();

		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(index,time, n, true, 1000);//update the chart with up to a 1000 milisecond delay
	}

	public void donations(int index,BatWorld state) {
		double n = probe.donations/probe.begs;
		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(index,time, n, true, 1000);//update the chart with up to a 1000 milisecond delay
		probe.donations = 0.0;
		probe.begs = 0.0;
	}

	public double donations(BatWorld state) {
		if(probe.begs == 0) {
			return 0.0;
		}
		double n = probe.donations/probe.begs;
		if(!probe.isBurnIn()) {
			probe.donations = 0.0;
			probe.begs = 0.0;
		}
		return n;
	}

	public void ratioLifeSpanCooperatorsToCheats(int index,BatWorld state) {
		double n = (probe.coopAge/probe.coopN)/(probe.cheatAge/probe.cheatN);
		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(index,time, n, true, 1000);//update the chart with up to a 1000 milisecond delay
		//probe.batsDiedYoung = 0.0;		
	}


	/**
	 * @param index
	 * @param state
	 */
	public void strategyFreq(int index,BatWorld state) {
		Bag groups = state.sparseSpace.getAllObjects();
		double[] data = new double[groups.numObjs];

		for(int i=0;i<groups.numObjs;i++){
			Group group = (Group)(groups.objs[i]);
			for(int j=0;j<group.members.numObjs;j++) {
				Bat bat = (Bat)group.members.objs[j];
				switch(bat.cooperate) {
				case CoopCoop:
					data[i]=Strategies.CoopCoop.id();
					break;
				case CoopDef:
					data[i]=Strategies.CoopDef.id();
					break;
				case DefCoop:
					data[i]=Strategies.DefCoop.id();
					break;
				case DefDef:
					data[i]=Strategies.DefDef.id();
					break;
				}
			}
		}


		this.upDateHistogramChart(index,(int)state.schedule.getSteps(), data, 1000);//give it the data with a 1000 milisecond delay
		//Arrays.fill(probe.donationArray, 0.0);
	}

	public void step(SimState state){
		super.step(state);
		BatWorld bw = (BatWorld)state;
		if(state.schedule.getTime() % bw.dataSamplingInterval == 0) {
			if(bw.charts) {
				//freqCoop(0,bw);
				numBats(1,bw);
				strategyFreq(0,bw);
			}
			if(bw.paramSweeps) {
				double cc =0.0;
				double cd = 0.0;
				double dc = 0.0;
				double dd = 0.0;
				for(int i=0;i<agents.numObjs;i++){
					Group g = (Group)agents.objs[i];
					for(int j=0; j< g.members.numObjs;j++){
						Bat b = (Bat)g.members.objs[j];
						switch(b.cooperate) {
						case CoopCoop:
							cc++;
							break;
						case CoopDef:
							cd++;
							break;
						case DefCoop:
							dc++;
							break;
						case DefDef:
							dd++;
							break;
						}
					}
				}

				/*if(bw.model == Models.Mother_Daughters_Sisters_Friends) {
					probe.calcFriends(bw);
				}*/
				nextInterval(cc,cd,dc,dd);
				probe.reSet();
			}
		}
	}

	public void ratioBornCoopeartorsToCheats(int index,BatWorld state) {
		if(probe.cheatLifeTimeN == 0 || probe.coopLifeTimeN== 0)
			return;
		double ch = (probe.cheatLifeTimeN >0)?probe.cheatLifeTimeFitness/probe.cheatLifeTimeN:0.0;
		double c = (probe.coopLifeTimeN>0)?probe.coopLifeTimeFitness/probe.coopLifeTimeN:0;;
		double n = (ch>0)?c/ch:0.0;
		//n = probe.getReproductiveAttemptsCoop();
	
		double time = (double)state.schedule.getTime();//get the current time
		this.upDateTimeChart(index,time, n, true, 1000);//update the chart with up to a 1000 milisecond delay
		//probe.cheatLifeTimeFitness=0.0;
		//probe.cheatLifeTimeN=0.0;
		//probe.coopLifeTimeFitness = 0;
		//probe.coopLifeTimeN=0;
	
	}
}
