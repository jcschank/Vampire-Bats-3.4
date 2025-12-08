package vb;

import sim.util.Bag;
import spaces.Spaces;
import sweep.SimStateSweep;

public class BatWorld extends SimStateSweep {

	/*
	 * Bat feeding and begging parameters
	 */
	public double foragingSuccess = 0.93; //default value
	public double foragingSuccessUnder2 = 0.67;
	public double maxBloodMealShare = 0.05; //the maximum sharing can evolve to
	public double maxBloodMealShareRelative = 0.05;//the maximum sharing with relatives (mothers-daughters)
	public double sharedPerBout = 0.050526316; //this is the quantity shared as a fraction of the maximum amount shared
	public double maxDonors = 8.0; //from Carter and Wilkinson 2013 data
	public double minDonors = 2.0;
	public double costDays = 0.0; //This is the cost in terms of delayed reproduction
	public boolean fullStrategySet = true;
	public Strategies[] strategySet;
	
	/*
	 * Reproduction parameters
	 */

	public double reproductiveCycle = 300; //gestation to weaning 10 months: inter-birth Interval
	public double mutationRate = 0.01; //rate of switching between sharing and cheats

	/*
	 * Social population and group parameters
	 */
	public int groups = 1000;
	public int maxGroups = 1000;
	public int groupSize = 10;
	public int offspringGroupSize = 10;
	public int groupFisionSize = 20;
	public int groupTermination = 3;
	public int maxBats = 10000;
	public double migrateProbability = 0.001369863; //one randomly selected from a group, 1/730 (two years)
	public String group_dynamics ="FISSION_MIGRATION";
	public Groups gDynamics = Groups.FISSION_MIGRATION;//FISSION_FUSION,FISSION_MIGRATION, FISSION_EXTINCTION
	public int models = 0;//Random (0), Mother_Daughter(1), Mother_Daughters_Sisters(2), Mother_Daughters_Sisters_Friends(3), OnlyDefectors (4)
	public Models model = Models.NoNetworks;
	public int friends = 0; //the number of unconditional friends
	

	/*
	 * Lifespan parameters
	 */
	public int meanlifeSpan = 2920;  //8 years in days
	public int lifeSpanSD = 1095; //3 years in days
	
	/*
	 * Miscellaneous parameters
	 */
	public BatProbe probe;
	public boolean graphics = true;
	public boolean charts = true;
	
	/* Bat parameters end */

	public int getModels() {
		return models;
	}

	public void setModels(int models) {
		this.models = models;
		model = Models.values()[models];
	}
	
	public boolean isFullStrategySet() {
		return fullStrategySet;
	}

	public void setFullStrategySet(boolean fullStrategySet) {
		this.fullStrategySet = fullStrategySet;
	}

	public Object domModels() {
		return Models.values();
	}
	
	public String getGroup_dynamics() {
		return group_dynamics;
	}
	public void setGroup_dynamics(String group_dynamics) {
		this.group_dynamics = group_dynamics;
		switch(group_dynamics) {
		case "FISSION_FUSION":
			gDynamics = Groups.FISSION_FUSION;
			break;
		case "FISSION_MIGRATION":
			gDynamics = Groups.FISSION_MIGRATION;
			break;
		case "FISSION_EXTINCTION":
			gDynamics = Groups.FISSION_EXTINCTION;
			break;
		}
	}

	public double getForagingSuccess() {
		return foragingSuccess;
	}

	public void setForagingSuccess(double foragingSuccess) {
		this.foragingSuccess = foragingSuccess;
	}

	public double getForagingSuccessUnder2() {
		return foragingSuccessUnder2;
	}

	public void setForagingSuccessUnder2(double foragingSuccessUnder2) {
		this.foragingSuccessUnder2 = foragingSuccessUnder2;
	}

	public double getMaxBloodMealShare() {
		return maxBloodMealShare;
	}

	public void setMaxBloodMealShare(double maxBloodMealShare) {
		this.maxBloodMealShare = maxBloodMealShare;
	}

	public double getSharedPerBout() {
		return sharedPerBout;
	}

	public double getMaxBloodMealShareRelative() {
		return maxBloodMealShareRelative;
	}

	public void setMaxBloodMealShareRelative(double maxBloodMealShareRelative) {
		this.maxBloodMealShareRelative = maxBloodMealShareRelative;
	}

	public void setSharedPerBout(double sharedPerBout) {
		this.sharedPerBout = sharedPerBout;
	}

	public double getMaxDonors() {
		return maxDonors;
	}

	public void setMaxDonors(double maxDonors) {
		this.maxDonors = maxDonors;
	}

	public double getMinDonors() {
		return minDonors;
	}

	public void setMinDonors(double minDonors) {
		this.minDonors = minDonors;
	}

	public double getCostDays() {
		return costDays;
	}

	public void setCostDays(double costDays) {
		this.costDays = costDays;
	}

	public double getReproductiveCycle() {
		return reproductiveCycle;
	}

	public void setReproductiveCycle(double reproductiveCycle) {
		this.reproductiveCycle = reproductiveCycle;
	}

	public double getMutationRate() {
		return mutationRate;
	}

	public void setMutationRate(double mutationRate) {
		this.mutationRate = mutationRate;
	}

	public int getGroups() {
		return groups;
	}

	public void setGroups(int groups) {
		this.groups = groups;
	}

	public int getMaxGroups() {
		return maxGroups;
	}

	public void setMaxGroups(int maxGroups) {
		this.maxGroups = maxGroups;
	}

	public int getGroupSize() {
		return groupSize;
	}

	public void setGroupSize(int groupSize) {
		this.groupSize = groupSize;
	}

	public int getOffspringGroupSize() {
		return offspringGroupSize;
	}

	public void setOffspringGroupSize(int offspringGroupSize) {
		this.offspringGroupSize = offspringGroupSize;
	}

	public int getGroupFisionSize() {
		return groupFisionSize;
	}

	public void setGroupFisionSize(int groupFisionSize) {
		this.groupFisionSize = groupFisionSize;
	}

	public int getGroupTermination() {
		return groupTermination;
	}

	public void setGroupTermination(int groupTermination) {
		this.groupTermination = groupTermination;
	}

	public int getMaxBats() {
		return maxBats;
	}

	public void setMaxBats(int maxBats) {
		this.maxBats = maxBats;
	}

	public double getMigrateProbability() {
		return migrateProbability;
	}

	public void setMigrateProbability(double migrateProbability) {
		this.migrateProbability = migrateProbability;
	}

	public int getMeanlifeSpan() {
		return meanlifeSpan;
	}

	public void setMeanlifeSpan(int meanlifeSpan) {
		this.meanlifeSpan = meanlifeSpan;
	}

	public int getLifeSpanSD() {
		return lifeSpanSD;
	}

	public void setLifeSpanSD(int lifeSpanSD) {
		this.lifeSpanSD = lifeSpanSD;
	}





	public int getFriends() {
		return friends;
	}

	public void setFriends(int friends) {
		this.friends = friends;
	}

	public BatWorld(long seed, Class observer) {
		super(seed, observer);
	}
	
	/**
	 * At the start of a simulation, all populations consist of adult, 2-year old bats. As bats die from old age or
	 * starvation, they are replaced with juvenile bat that generally have lower foraging rate success than
	 * adult bats.  Thus, there is initially a burn in period before the full evolutionary dynamics are realized.
	 * @return
	 */

	public Bat makeBat(){
		double reproResources;
		//We start by setting the initial reproductive scy
		reproResources = Math.floor(random.nextDouble() * reproductiveCycle);
		Bat a = null;
		switch(model) {
		case NoNetworks: 
		case Mother_Daughters: 
		case Mother_Daughters_Sisters: 
		case Mother_Daughters_Sisters_Friends:
			a = new Bat(this, BatBiology.TWOYEARS, reproResources, Strategies.CoopCoop);//universal cooperators at start
			break;
		case OnlyDefectors:
			a = new Bat(this, BatBiology.TWOYEARS, reproResources, Strategies.DefDef);//universal defectors at start
			break;
		}

		return a;
	}

	/**
	 * Make a group, fill it with adult bats, and place it in space
	 * @param x
	 * @param y
	 * @param size
	 * @return
	 */

	public Group makeGroup(int x, int y, int size){
		final int ordering = 0;//schedule bat at 0 ordering, group ordering = 1, population ordering = 2
		Bag bats = new Bag();
		for(int i=0;i<size;i++){
			Bat b = makeBat();
			bats.add(b);
			b.event = schedule.scheduleRepeating(schedule.getTime()+1,ordering,b);
		}
		Group group = new Group(this,bats,spaces,x,y);
		group.setgDynamics(gDynamics);
		group.scheduleSelf(this);//the group will be scheduled internally with ordering 1
		sparseSpace.setObjectLocation(group, x, y);
		return group;
	}
	
	/**
	 * Make all the groups and find their random location.
	 */

	public void makeGroups(){
		gDynamics = Groups.valueOf(group_dynamics);//group dynamics
		if(maxBats < groups * groupSize){
			System.out.println("The maximum number of agents will be changed from "+maxBats+" to "+(groups * groupSize));
			maxBats = groups * groupSize;
		}
		for(int i=0;i<groups;i++){
			if(i <= gridWidth*gridHeight){
				int x = random.nextInt(gridWidth);
				int y = random.nextInt(gridHeight);
				while(sparseSpace.getObjectsAtLocation(x, y) != null){
					x = random.nextInt(gridWidth);
					y = random.nextInt(gridHeight);
				}
				Group group = makeGroup(x,y,groupSize);
				group.probe = probe;//add the probe
			}
			else{
				System.out.println("System too many groups for the space");
				break; 
			}
		}
	}

	public void start(){
		super.start();
		spaces = Spaces.SPARSE;
		setModels(this.models);
		if(this.fullStrategySet) {
			strategySet = new Strategies[4];
			strategySet[0] =Strategies.CoopCoop;
			strategySet[1] =Strategies.CoopDef;
			strategySet[2] =Strategies.DefCoop;
			strategySet[3] =Strategies.DefDef;
			
		}
		else {
			strategySet = new Strategies[2];
			strategySet[0] =Strategies.CoopCoop;
			strategySet[1] =Strategies.DefDef; //changed 7-7-25 from CoopDef, which is functionally equivelent in this context
		}
		makeSpace(gridWidth, gridHeight);//make the space
		probe = new BatProbe(this, burnIn, 0.0, 1.0, 0.01);//make the probe
		makeGroups();//make the group
		Population pop = new Population(sparseSpace,this, probe);//make the population
		if(observer != null){
			observer.initialize(space, spaces);//send the space to the experimenter
			((Experimenter)observer).setProbe(probe);//give it access to the experimenter
			pop.setExperimenter((Experimenter)observer);
		}
		if(this.gui.arrayDisplayChartXY==null) charts = false;
	}

}
