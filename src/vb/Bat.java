package vb;

import sim.engine.SimState;
import sim.engine.Steppable;
import sim.engine.Stoppable;
import sim.util.Bag;
import sweep.SimStateSweep;


/**
 * Bat is the class representing vampire bats. Bats feed, beg for blood meals, donate blood meals, and reproduce.
 * 
 * @author jeffreyschank
 *
 */
public class Bat implements Steppable {
	double maxBloodToShare = 0.0;  //this is the maximum blood to share and is updated on each bout
	double bloodLeftToShare = 0.0; //the remaining about of blood left to share, set to maxBloodToShare at beginning of bout
	double weightOfbloodShared = 0.0;
	boolean donated = false;
	Strategies cooperate;
	int range;//range of mutations
	Strategies[] mutationList; //7-8-25

	int age;//this is the current age of a bat
	double share;//the maximum amount a fed bat will share with other starving bat
	double weight;//This is the bat's weight from Wilkinson. Bat's share some portion of their weight for the quantity of blood meals.
	double resourcesForReproduction;//This is an accumulation of resources to successfully reproduce an offspring when x units have to achieved
	double lifeSpan;//a preassigned age is set for each agent, and either they die of old age or starve

	//Data structures required for mother-daughter-sister sharing
	Bag daughters= new Bag();//an array list for all the daughters
	Bag sisters = null; //this array points to the daughters of mother
	Bag friends = null; //This bag points to the friends of a bat that are not relatives
	Bag allRelativesAndFriends = new Bag();
	Bat mom = null;



	BatProbe probe = null;
	Stoppable event;
	Group group;
	BatWorld state;
	
	//Data structures to handle blood sharing 
	Bag possibleDonors = new Bag();//global bag used to randomly shuffle the members of a group
	Bag partners = new Bag();
	Bag relativesAndFriends = new Bag();
	Bag donors = new Bag();
	

	//data collection variables
	double totalOffspring = 0;
	double reproductivePeriod = 0;
	double ibiN = 0.0;
	double ibiTotal = 0.0;

	public Bat(SimStateSweep state, int age,  double startReproResource, Strategies sharing) {
		this.state =(BatWorld)state;
		this.age = age;
		this.resourcesForReproduction = startReproResource;
		this.cooperate = sharing;
		this.share = this.state.maxBloodMealShare;//if cooperat, this is what they share
		weight = BatBiology.weightAt8HoursAfterFeeding;//start out fed
		probe = this.state.probe;
		lifeSpan = BatBiology.lifeSpan(this.state.meanlifeSpan, this.state.lifeSpanSD,this.state.random);
		while(lifeSpan < this.age){
			lifeSpan = BatBiology.lifeSpan(this.state.meanlifeSpan, this.state.lifeSpanSD, this.state.random); //one time only so that bats live a while
		}
		
		
		mutationList= this.state.strategySet;
		range = mutationList.length;
		
	}


	/**
	 * Sets the group for the agent.
	 * @param group
	 */
	public void setGroup(Group group){
		this.group = group;
	}

	public void feed(BatWorld state){
		if(age < BatBiology.TWOYEARS){
			if(state.random.nextBoolean(state.foragingSuccessUnder2)){
				//start out at the donation time
				weight = BatBiology.FED_AT_T0;
				maxBloodToShare = BatBiology.weightAt8HoursAfterFeeding ;//* share;//this is the maximum amount it will share 8 hours after feeding
			}
			else{
				maxBloodToShare = 0.0;
			}
		}
		else if(state.random.nextBoolean(state.foragingSuccess)){
			weight =BatBiology.FED_AT_T0;
			maxBloodToShare = BatBiology.weightAt8HoursAfterFeeding ;//* share;//this is the maximum amount it will share
		}
		else{
			maxBloodToShare = 0.0;
			
		}
		bloodLeftToShare = maxBloodToShare; //the amount that can be shared to begin with.
	}
	
	/**
	 * Gets potential donors (partners) for a starving bat.  It does so according to the underlying
	 * model specified in a simulation.  Currently, it returns either random partners from an agent 
	 * social group, mothers and daughters plus random partners from an agents social group if needed and
	 * mothers, daughters, and sisters pluse random partners from an agent's social group if needed.
	 * @param state
	 * @return
	 */
	public Bag getPartners(BatWorld state) {
		possibleDonors.clear();//clear the shuffle bag
		possibleDonors.addAll(group.members); //add all the members so that we can change the membership of these members
		possibleDonors.remove(this);//remove self
		partners.clear();//This bag will hold the partners and needs to be cleared.
		relativesAndFriends.clear();//This bag will hold the relatives
		allRelativesAndFriends.clear();//This holds all the relatives from which the relative bag will be formed
		int n =BatBiology.getUniformInt(state.random,state.minDonors,state.maxDonors);
		switch(state.model) {
		case NoNetworks:
		case OnlyDefectors:
			partners = BatBiology.getPartnersUniform(possibleDonors, partners, state.random, n);//get n random partners
			return partners;
		case Mother_Daughters://we need to get mom and any daughters
			if(mom != null && this.group.equals(mom.group)) {//add only in group
				allRelativesAndFriends.add(mom);//add mom if mom is still alive
				possibleDonors.remove(mom);//remove mom from the possible donors
			}
			if(this.daughters.numObjs > 0) {
				for(int i=0;i<this.daughters.numObjs;i++) {
					Bat d = (Bat)daughters.objs[i];
					if(this.group.equals(d.group)) {//add only in group.  If an agent has daughters, she can't be in the bag
						allRelativesAndFriends.add(d); //add a daughter that is in the same social group
						possibleDonors.remove(d);//remove the daughter from the possible donors
					}
				}
			}
			if(allRelativesAndFriends.numObjs > 0) {//now we have all the available relatives
				if(allRelativesAndFriends.numObjs > 1) {
					allRelativesAndFriends.shuffle(state.random);//randomly shuffle if there is more than one
				}
				int i = 0;
				while(relativesAndFriends.numObjs < n && i < allRelativesAndFriends.numObjs) {//add up to n relatives
					relativesAndFriends.add(allRelativesAndFriends.objs[i]);
					i++;
				}
			}
			partners.addAll(relativesAndFriends);//add the relatives to the partners
			int rn = relativesAndFriends.numObjs;//the number of relative donors ≤ n
			if(rn < n ) {//if the number of relatives does not equal n, then we need to add more random partners from the social group
				partners = BatBiology.getPartnersUniform(possibleDonors, partners, state.random, (n-rn));//get more random partners
			}
			return partners;//return the partners
		case Mother_Daughters_Sisters://In addition to mothers and daughters, let's get the sisters.
			if(mom != null && this.group.equals(mom.group)) {//add only in group
				allRelativesAndFriends.add(mom);//add mom if she exists
			}
			if(this.daughters.numObjs > 0) {//add the daughters.
				for(int i=0;i<this.daughters.numObjs;i++) {
					Bat d = (Bat)daughters.objs[i];
					if(this.group.equals(d.group)) {//add only in group
						allRelativesAndFriends.add(d);
						possibleDonors.remove(d);
					}
				}
			}
			if(this.sisters != null && this.sisters.numObjs>0) {//Finally, we get the sisters
				for(int i=0;i<this.sisters.numObjs;i++) {
					Bat s = (Bat)sisters.objs[i];
					if(!this.equals(s) && this.group.equals(s.group)) {//add only in group and if not equal to the self!
						allRelativesAndFriends.add(s);
						possibleDonors.remove(s);//remove sister from possibe donors (we already removed the self)
					}
				}
			}
			if(allRelativesAndFriends.numObjs > 0) {
				if(allRelativesAndFriends.numObjs > 1) {
					allRelativesAndFriends.shuffle(state.random);//shuffle the relatives if there is more than one
				}
				int i = 0;
				while(relativesAndFriends.numObjs < n && i < allRelativesAndFriends.numObjs) {
					relativesAndFriends.add(allRelativesAndFriends.objs[i]);//add up to n relatives
					i++;
				}
			}
			partners.addAll(relativesAndFriends);//add the relatives to the partners
			rn = partners.numObjs;//the number of relative donors ≤ n
			if(rn < n ) {
				partners = BatBiology.getPartnersUniform(possibleDonors, partners, state.random, (n-rn));
			}
			
			//System.out.println(relatives.numObjs + "  "+ partners.numObjs+ "  "+ n);
			return partners;
		case Mother_Daughters_Sisters_Friends://In addition to mothers and daughters, let's get the sisters.
			if(mom != null && this.group.equals(mom.group)) {//add only in group
				allRelativesAndFriends.add(mom);//add mom if she exists
			}
			if(this.daughters.numObjs > 0) {//add the daughters.
				for(int i=0;i<this.daughters.numObjs;i++) {
					Bat d = (Bat)daughters.objs[i];
					if(this.group.equals(d.group)) {//add only in group
						allRelativesAndFriends.add(d);
						possibleDonors.remove(d);
					}
				}
			}
			if(this.sisters != null && this.sisters.numObjs>0) {//Finally, we get the sisters
				for(int i=0;i<this.sisters.numObjs;i++) {
					Bat s = (Bat)sisters.objs[i];
					if(!this.equals(s) && this.group.equals(s.group)) {//add only in group and if not equal to the self!
						allRelativesAndFriends.add(s);
						possibleDonors.remove(s);//remove sister from possibe donors (we already removed the self)
					}
				}
			}
			if(this.friends != null && this.friends.numObjs>0) {//Finally, we get the sisters
				for(int i=0;i<this.friends.numObjs;i++) {
					Bat f = (Bat)friends.objs[i];
					if(!this.equals(f) && this.group.equals(f.group)) {//add only in group and if not equal to the self!
						allRelativesAndFriends.add(f);
						possibleDonors.remove(f);//remove sister from possibe donors (we already removed the self)
					}
				}
			}
			if(allRelativesAndFriends.numObjs > 0) {
				if(allRelativesAndFriends.numObjs > 1) {
					allRelativesAndFriends.shuffle(state.random);//shuffle the relatives if there is more than one
				}
				int i = 0;
				while(relativesAndFriends.numObjs < n && i < allRelativesAndFriends.numObjs) {
					relativesAndFriends.add(allRelativesAndFriends.objs[i]);//add up to n relatives
					i++;
				}
			}
			partners.addAll(relativesAndFriends);//add the relatives to the partners
			rn = partners.numObjs;//the number of relative donors ≤ n
			if(rn < n ) {
				partners = BatBiology.getPartnersUniform(possibleDonors, partners, state.random, (n-rn));
			}
			
			//System.out.println(relatives.numObjs + "  "+ partners.numObjs+ "  "+ n);
			return partners;
		}//end switch
		
		return null;
	}

	/**
	 * The central method of this model.  It handles blood meal sharing.
	 * @param state
	 */
	
	public void requestBlood(BatWorld state){
		double quantityBlood = 0; //this sums up the blood-meal quantity given
		if(group.members.numObjs > 1){//make sure there are enough members
			donors.clear();//contains the agents that contribute to a blood meal
			partners = getPartners(state); //get all the partners that the starving bat will beg

			final double share = state.sharedPerBout;//proportion shared on each bout of sharing

			//relatives, first we go through the relatives.  Then we go to random non relatives
			while (weight <BatBiology.EndDonation &&  partners.numObjs > 0) {//we randomly go through the partners until
				//no more blood will be shared or enough blood is donated
				Bat donor = (Bat)partners.objs[state.random.nextInt(partners.numObjs)];//pick a random donor
			
				double offer = 0;//get the offer
				if(relativesAndFriends.contains(donor)) {
					switch(donor.cooperate) {
					case CoopCoop: case CoopDef:
						offer = donor.maxBloodToShare *donor.share * share;//get the offer for relatives
						break;
					case DefCoop: case DefDef:
						offer = 0.0; //offers nothing
						break;
					}
					
				}
				else {
					switch(donor.cooperate) {
					case CoopCoop: case DefCoop:
						offer = donor.maxBloodToShare *donor.share * share;//get the offer for relatives
						break;
					case CoopDef: case DefDef:
						offer = 0.0; //offers nothing
						break;
					}
				}
				
				if(offer > 0) {//we keep track of the donors for data purposes and put them into the donor bag
					if(!donors.contains(donor)) {
						donors.add(donor);
					}
				}
				if(offer == 0) {//this was a cheat or may have been out of blood or starved itself
					partners.remove(donor);//nothing to offer
				}
				if(donor.bloodLeftToShare < offer) {//check to see if bat can make this offer
					if (donor.bloodLeftToShare > 0) {//There is only so much a bat can give
						offer = donor.bloodLeftToShare;//give down to the last drop
						donor.bloodLeftToShare =0.0;//no more to give
					}
					else {
						offer = 0.0;//was 0, make sure
					}
				}
				else {
					donor.bloodLeftToShare -=offer;//deduct the offer from the donor
					if(donor.bloodLeftToShare < 0)//make sure we don't go below 0
						donor.bloodLeftToShare = 0.0;
				}
				if(donor.bloodLeftToShare == 0.0) {//out of blood, remove it from the donors
					partners.remove(donor);//nothing to offer
				}
				weight += offer;//add the offer to starving bat
				donor.weightOfbloodShared+=offer;//recorded for possible costs to reproduction
				if(offer > 0 && !donated) {	
					donor.donated = true; //flag that it donated for potential cost
				}
				quantityBlood += offer;//keep track of total quantity offered
			}

		}//end group size if
		//collect data
		probe.donations+= donors.numObjs;
		probe.begs++;

	}


	/**
	 * Count the bats in the entire population.
	 * @param state
	 * @return
	 */
	public int totalBats(BatWorld state) {
		Bag groups = null;
		groups = state.sparseSpace.getAllObjects();
		int total = 0;
		for(int i=0; i< groups.numObjs;i++){
			Group g = (Group)groups.objs[i];
			total+=g.members.numObjs;
		}
		return total;
	}

	public Bag getFriends(SimStateSweep state, Bag friends) {
		BatWorld bstate = (BatWorld)state;
		if(friends != null && friends.numObjs >= bstate.friends)
			return friends;// has enough friends
		
		if(friends == null)
			friends = new Bag();
		Bag temp = new Bag(group.members.numObjs);
		temp.addAll(group.members);
		if(mom != null)
			temp.remove(mom);
		if(daughters != null && daughters.numObjs > 0)
			temp.removeAll(daughters);
		if(sisters != null && sisters.numObjs> 0)
			temp.removeAll(sisters);
		if(friends != null && friends.numObjs > 0)
			temp.removeAll(friends);
		
		while(temp.numObjs > 0 && friends.numObjs < bstate.friends) {
			Bat f = (Bat)(temp.objs[state.random.nextInt(temp.numObjs)]);
			friends.add(f);
			if(f.friends == null) {
				f.friends = new Bag();
				f.friends.add(this); //mutual friends
			}
			else {
				f.friends.add(this); //mutual friends
			}
			temp.remove(f);
		}
		
		return friends;
	}

	/**
	 * Uses a supplied Reproducible method to replicate offspring. Mode of reproduction, parental care, mutation or recombination
	 * are dependent on the specifics of the implementing class.
	 * 
	 * When there are too many bats to add another to the population, the new-born offspring dies.  The assumption is that
	 * the random death dates assigned to all bats at birth accounts for all deaths due to natural causes as independent
	 * juveniles and adults. A "new-born" bat really refers to a juvenile bat 10 months or 12 months old that can feed on its
	 * own and not directly dependent on its mother.  It is these bats that randomly die to control population size.  This
	 * makes sense, since most deaths occur early in life.
	 * 
	 * @param state
	 * @param method
	 * @return
	 */

	public boolean reproduce(SimStateSweep state){
		if(resourcesForReproduction >= this.state.reproductiveCycle){
			resourcesForReproduction =0; //reduce to 0
			ibiTotal += reproductivePeriod;
			ibiN++;
			reproductivePeriod = 0;
			
			if(totalBats( this.state) < this.state.maxBats) {
				Strategies offspringStrategy = cooperate;//inherit it
				if(	state.random.nextBoolean(this.state.mutationRate)) {
					int mutation = state.random.nextInt(range);
					offspringStrategy = mutationList[mutation];
					while(offspringStrategy == cooperate) {//make sure it is not the same
						mutation = state.random.nextInt(range);
						offspringStrategy = mutationList[mutation];
					}
				}

				Bat offspring = null;
				if(state.random.nextBoolean(0.5)) {//is a female
					offspring = new Bat(state,(int) BatBiology.TEN_MONTHS, 0.0, offspringStrategy);
					group.add((BatWorld)state, offspring);
					offspring.event =state.schedule.scheduleRepeating(offspring);//schedule the offspring
					switch(this.state.model) {
					case NoNetworks:
					case OnlyDefectors:
						//do nothing for now
						break;
					case Mother_Daughters:
						offspring.mom = this;//provide a pointer to mom
						this.daughters.add(offspring);//add the daughter to the mother's daughter bag
						break;
					case Mother_Daughters_Sisters:
						offspring.mom = this;//provide a pointer to mome
						this.daughters.add(offspring);//add the daught to the mother's daughter bag
						offspring.sisters = this.daughters;//daughters of mom are her sisters, so we attach the
						//mom's daughter bag to each daughter and this is the daughters sisters.
						break;
					case Mother_Daughters_Sisters_Friends:
						offspring.mom = this;//provide a pointer to mome
						this.daughters.add(offspring);//add the daught to the mother's daughter bag
						offspring.sisters = this.daughters;//daughters of mom are her sisters, so we attach the
						//mom's daughter bag to each daughter and this is the daughters sisters.
						this.friends = getFriends(state, this.friends);
						break;
					}
					probe.batsBorn++; 
					totalOffspring++;
				}
				return true;
			}
			probe.batsDiedYoung++;
			return false;
		}
		return false;
	}


	public void changeGroup(BatWorld state){
		Bag groups = null;
		groups = state.sparseSpace.getAllObjects();

		if(groups != null && groups.numObjs > 1){//there must be another group
			Group g  = (Group)groups.get(state.random.nextInt(groups.numObjs));//pick one randomly
			while (group.equals(g) ) {//find a different group
				g  = (Group)groups.get(state.random.nextInt(groups.numObjs));//pick one randomly
			}
			group.remove(state, this);
			g.add(state, this);
			if(Models.Mother_Daughters_Sisters_Friends == state.model) {
				if(friends != null && friends.numObjs > 0) {
					for(int i=0;i<friends.numObjs;i++) {
						Bat f = (Bat)friends.objs[i];
						if(f.friends != null)
							f.friends.remove(this); //remover from all of her current friends
					}
					friends.clear();//since she is moving, she loses her friends
				}
			}
		}
	}

	public void die(SimStateSweep state){
		switch(((BatWorld)state).model) {

		case Mother_Daughters://remove all connections
			if(mom != null) {
				mom.daughters.remove(this);//remove from moms daughter bag
				mom = null;//set mom to null
			}
			for(int i=0;i< daughters.size();i++) {
				Bat d = (Bat)daughters.objs[i];//If the bat has any daughters, set their mom to null
				d.mom = null;//no mom
			}
			break;

		case Mother_Daughters_Sisters:
			if(mom != null) {
				mom.daughters.remove(this);//remove from moms daughter bag
				mom = null;//set mom to null
			}
			for(int i=0;i< daughters.size();i++) {
				Bat d = (Bat)daughters.objs[i];//If the bat has any daughters, set their mom to null
				d.mom = null;//no mom
			}
			daughters = null;//since their mom died
			if(sisters != null) {//If a bat has sisters
				sisters.remove(this);//remove from the sisters bag
			}
			sisters = null;//set sisters to null for this agent.  Note, the bag may still be present in
			//other sisters or her mom as the daughter bag
			break;
		case Mother_Daughters_Sisters_Friends:
			if(mom != null) {
				mom.daughters.remove(this);//remove from moms daughter bag
				mom = null;//set mom to null
			}
			for(int i=0;i< daughters.size();i++) {
				Bat d = (Bat)daughters.objs[i];//If the bat has any daughters, set their mom to null
				d.mom = null;//no mom
			}
			daughters = null;//since their mom died
			if(sisters != null) {//If a bat has sisters
				sisters.remove(this);//remove from the sisters bag
			}
			sisters = null;//set sisters to null for this agent.  Note, the bag may still be present in
			//other sisters or her mom as the daughter bag
			if(friends != null) {
				if(friends.numObjs > 0) {
					for(int i=0;i<friends.numObjs;i++) {
						Bat f = (Bat)friends.objs[i];
						if(f.friends != null)
							f.friends.remove(this); //remove self from all friends
					}
				}
				this.friends = null; //for garbage collections
			}
			break;
		case NoNetworks:
			//TODO
			break;
		}
		event.stop();
		group.remove((BatWorld)state, this);
		group = null;
		probe.observe(this);//record relevant data

	}


	public void step(SimState state){
		BatWorld bw = (BatWorld)state;
		if(age > lifeSpan){
			die(bw);
			return;
		}
		if(bw.model == Models.Mother_Daughters_Sisters_Friends)
			friends = getFriends(bw,  friends);
		if(age >= BatBiology.AGE_OF_FIRST_IBI) {//start adding resources for first IBI
			resourcesForReproduction += BatBiology.RESOURCES;	
			reproductivePeriod++;
		}
		
		reproduce(bw);
		age++;
		if(weight == BatBiology.FED_AT_T0)System.out.println("Bastard!");
	}
}
