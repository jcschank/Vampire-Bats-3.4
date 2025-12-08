package vb;

import sim.engine.SimState;
import sim.engine.Steppable;
import sim.engine.Stoppable;
import sim.util.Bag;
import spaces.SparseGrid2Dex;

public class Population implements Steppable {
	public Stoppable event = null;
	public static int schedule = 2;//after groups 1/16/2019
	public Groups gDynamics = Groups.FISSION_EXTINCTION;//FISSION_FUSION,FISSION_MIGRATION, FISSION_EXTINCTION
	public SparseGrid2Dex sparseSpace = null;
	BatWorld bw = null;
	public BatProbe probe = null;
	public Experimenter experimenter = null;
	
	
	public void setExperimenter(Experimenter experimenter) {
		this.experimenter = experimenter;
	}

	public SparseGrid2Dex getSparseSpace() {
		return sparseSpace;
	}

	public void setSparseSpace(SparseGrid2Dex sparseSpace, BatWorld bw) {
		this.sparseSpace = sparseSpace;
		
	}

	public Population(SparseGrid2Dex sparseSpace, BatWorld bw, BatProbe probe) {
		super();
		this.sparseSpace = sparseSpace;
		this.bw = bw;
		event = this.bw.schedule.scheduleRepeating(bw.schedule.getTime()+1.0, schedule, this);//schedule self
		this.probe = probe;
	}
	
	public void die(BatWorld bw) {
		event.stop(); //remove from schedule
	}

	public void step(SimState state) {
		Bag agents = bw.sparseSpace.getAllObjects(); //get all the groups in space
		if(agents == null || agents.numObjs == 0) {
			
			die(bw);// stop the population
		}
		for(int i=0;i<agents.numObjs;i++){
			Group g = (Group)agents.objs[i];
			g.groupMigratePoisson (bw);
			switch(g.gDynamics){
			case FISSION_FUSION:
				g.fission (bw, bw.offspringGroupSize);
				g.fusion (bw);
				break;
			case FISSION_MIGRATION:
				g.fission (bw, bw.offspringGroupSize);
				g.groupMigrate (bw);
				break;
			case FISSION_EXTINCTION:
				g.fission (bw, bw.offspringGroupSize); //do nothing for small fgroups
				break;
			}
		}
		//System.out.println(m);
	}

}
