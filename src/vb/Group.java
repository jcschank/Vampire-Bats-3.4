package vb;

import java.awt.Color;
import java.util.ArrayList;
import sim.engine.SimState;
import sim.engine.Steppable;
import sim.engine.Stoppable;
import sim.portrayal.simple.OvalPortrayal2D;
import sim.util.Bag;
import sim.util.Int2D;
import spaces.Spaces;
import sweep.GUIStateSweep;

public class Group implements Steppable {
	Bag members;
	int x;
	int y;
	int groupAge = 0;
	public int size = 0;
	public Stoppable event = null;
	public static int schedule = 1;//after agents 1/16/2019
	public Groups gDynamics = Groups.FISSION_EXTINCTION;//FISSION_FUSION,FISSION_MIGRATION, FISSION_EXTINCTION
	public Spaces spaces;
	public BatProbe probe = null;
	public double age = 0;
	public Spaces getSpaces() {
		return spaces;
	}

	public Group(){
		super();
		members = new Bag();
	}

	public Group(BatWorld state,Bag agents, Spaces space, int x, int y) {
		super();
		this.spaces = space;
		members = new Bag(agents);
		for(int i=0;i<members.numObjs;i++){
			((Bat)members.objs[i]).setGroup(this);
		}
		size = members.numObjs;
		this.x = x;
		this.y = y;
		colorGroup((BatWorld) state);
		gDynamics = state.gDynamics;
	}

	public Group(Spaces spaces, int x, int y) {
		super();
		members = new Bag();
		this.x = x;
		this.y = y;
		this.spaces = spaces;
	}
	
	public void setgDynamics(Groups gDynamics) {
		this.gDynamics = gDynamics;
	}

	public int getSize() {
		return size = members.numObjs;
	}


	public boolean add(BatWorld state,Bat bat){
		final boolean result = members.add(bat);
		if(result){
			size = members.numObjs;
			bat.setGroup(this);
			colorGroup(state);
			return true;
		}
		else{
			return false;
		}
	}

	public boolean remove(BatWorld state,Bat bat){
		final boolean result = members.removeNondestructively(bat);
		if(result){
			size = members.numObjs;
			colorGroup(state);
			return true;
		}
		else{
			return false;
		}
	}

	public boolean remove(BatWorld state,Group group){
		if(group != null){
			for(int i=0;i<group.members.numObjs;i++){
				members.remove(group.members.objs[i]);
			}
			size= members.numObjs;
			colorGroup(state);
			return true;
		}
		else{
			return false;
		}
	}

	public boolean add(BatWorld state,Group group){
		if(group != null){
			for(int i=0;i<group.members.numObjs;i++){
				Bat bat = (Bat) group.members.objs[i];
				this.members.add(bat);
				bat.setGroup(this);
			}
			size = members.numObjs;
			colorGroup(state);
			return true;
		}
		else{
			return false;
		}
	}

	public void fusion (BatWorld state){
		if(size <= state.groupTermination){
			Bag groups = state.sparseSpace.getAllObjects();
			if(groups.numObjs >1){
				Group other = (Group)groups.objs[state.random.nextInt(groups.numObjs)];
				while(this.equals(other)){
					other = (Group)groups.objs[state.random.nextInt(groups.numObjs)];
				}
				this.add(state, other);
				other.die(state);
			}
		}
	}

	public void groupMigrate (BatWorld state){
		if(size <= state.groupTermination){
			for(int i=0;i<members.numObjs;i++){
				Bat bat = (Bat)members.objs[i];
				bat.changeGroup(state);
			}
		}
	}
	
	public void groupMigratePoisson (BatWorld state){
		final double mp = state.migrateProbability/((double)state.groupSize);
		int r = 0;
		for(int i=0;i<members.numObjs;i++) {//find the number of mutations
			if(state.random.nextBoolean(mp))
				r++;
		}
		probe.setMigrate(r,members.numObjs);
		for(int i=0;i<r;i++) {//there may be more than one on a step
			if(members.numObjs == 0)
				break;//break the loop, the group is empty
			Bat bat = (Bat)members.objs[state.random.nextInt(members.numObjs)];//choose random bat to migrate
			bat.changeGroup(state);
			
		}
	}

	/*public void groupMigratePoisson (BatWorld state){
		final double mp = state.migrateProbability;
		int r = 0;
		for(int i=0;i<members.numObjs;i++) {//find the number of mutations
			if(state.random.nextBoolean(mp))
				r++;
		}
		probe.setMigrate(r,members.numObjs);
		for(int i=0;i<r;i++) {//there may be more than one on a step
			if(members.numObjs == 0)
				break;//break the loop, the group is empty
			Bat bat = (Bat)members.objs[state.random.nextInt(members.numObjs)];//choose random bat to migrate
			bat.changeGroup(state);
			
		}
	}*/

	public void fission (BatWorld state, int offspringGroupSize){
		if(state.sparseSpace.getAllObjects().numObjs >= state.maxGroups)
			return;
		if(size >= state.groupFisionSize){
			ArrayList<Int2D> locations = null;
			if(spaces == Spaces.SPARSE){
				locations = state.sparseSpace.getAllEmptyLocations();
			}
			else if(spaces == Spaces.OBJECT){
				locations = state.objectSpace.getAllEmptyLocations();
			}
			if(locations == null){
				System.out.println(spaces);
				return;
			}
			Int2D newLocation = locations.get(state.random.nextInt(locations.size()));
			members.shuffle(state.random);
			Group group = new Group(spaces,newLocation.x,newLocation.y);
			group.probe = probe;//pass on the probe
			for(int i=0; i< offspringGroupSize;i++){
				group.add(state,(Bat)members.objs[i]);
			}
			for(int i=0;i<group.members.numObjs;i++){
				members.remove(group.members.objs[i]);
			}
			if(spaces == Spaces.SPARSE){
				state.sparseSpace.setObjectLocation(group, newLocation);
			}
			else if(spaces == Spaces.OBJECT){
				state.objectSpace.setObjectLocation(group, newLocation);
			}
			group.scheduleSelf(state);
		}
	}


	public void scheduleSelf(BatWorld state){
		event = state.schedule.scheduleRepeating(state.schedule.getTime()+1,schedule,this);
	}

	
	public void setColor(BatWorld state, float red, float green, float blue, float opacity){
		Color c = new Color(red,green,blue,opacity);
		OvalPortrayal2D o = new OvalPortrayal2D(c);
		GUIStateSweep guiState = (GUIStateSweep)state.gui;
		if(spaces == Spaces.OBJECT)
			guiState.agentsPortrayalObject.setPortrayalForObject(this, o);
		else if(spaces == Spaces.SPARSE)
			guiState.agentsPortrayalSparseGrid.setPortrayalForObject(this, o);

	}	

	public void colorGroup(BatWorld state){
		if(!state.graphics) {
			return; //don't color the group, saves time and maybe subtle crashes
		}
		final double maxGroupSize = (double)state.groupFisionSize;
		float groupDegree = (float)((double)members.numObjs/(double)maxGroupSize);
		if(groupDegree < 0) groupDegree = 0;
		if(groupDegree > 1) groupDegree = 1;
		float sharing = 0;
		for(int i=0;i<members.numObjs;i++){
			if(((Bat)members.objs[i]).share > 0)
				sharing ++;
		}
		sharing = sharing/(float)members.numObjs;
		setColor(state,(float)(1-sharing),(float)0,(float)sharing,groupDegree);
	}
	
	public void die(BatWorld state){
		state.sparseSpace.remove(this);
		event.stop();
		members.clear();
		size = members.numObjs;
		probe.setGroupAge(this.age);
	}


	/**
	 * The step method of group handles the feeding, starvation, and begging of bats. This is required
	 * because begging for blood by starving bats must occur after they feed. To accomplish these tasks
	 * three stages are computed.  First, we check to see which bats survive to the next evening of feeding.
	 * 
	 */


	
	public void step(SimState state) {
		if(getSize()==0) {
			die((BatWorld) state);//group dies
			return;
		}
		age++;
		BatWorld bw = (BatWorld)state; //explicitly cast state to the BatWorld state

		//First, now they can feed
		for(int j=0; j< members.numObjs;j++){//all feed
			Bat a = (Bat)members.objs[j]; //cast to a bat
			a.feed(bw); //they all feed. 
		}

		//Second check for those who need a blood meal.
		members.shuffle(state.random);//shuffle the members so that there are no systematic effects
		for(int j=0; j< members.numObjs;j++){
			Bat a = (Bat)members.get(j); //cast a bat
			if(a.weight <= BatBiology.WeightAtTwelveHours) { //if a did not feed, then i needs to beg for food
				a.requestBlood((BatWorld)state);

			}
		}

		//Third step is to determine who survives to feeding
		for(int j=0; j< members.numObjs;j++){
			Bat a = (Bat)members.objs[j]; //cast to a bat
			if(a.donated) {//the 
				a.weight = BatBiology.weightAt8HoursAfterFeeding -a.weightOfbloodShared; //subtract the amount shared
				probe.setDonationArray(a.weightOfbloodShared/a.maxBloodToShare);
				if(age >= BatBiology.AGE_OF_FIRST_IBI)//start cost for first IBI and there after
					a.resourcesForReproduction-= bw.costDays * a.weightOfbloodShared;
				a.weightOfbloodShared = 0.0;
				a.weight = BatBiology.deduct16hours(a.weight);
				a.donated = false;
			}
			else {//we know they did not donate blood
				a.weight = BatBiology.deduct24hours(a.weight); //this is the weight at the time of the next feeding
			}
			
			
			
		}//end for
		for(int j=0; j< members.numObjs;j++){
			Bat a = (Bat)members.objs[j]; //cast to a bat
			if(a.weight < BatBiology.minSurvivalWeight) {//if they have insufficient body weight to survive to feed again
				a.die(bw);
			}
		}

	}

}
