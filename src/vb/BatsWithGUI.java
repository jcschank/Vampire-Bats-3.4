package vb;

import java.awt.Color;
import spaces.Spaces;
import sweep.SimStateSweep;
import sweep.GUIStateSweep;

public class BatsWithGUI extends GUIStateSweep {
	static boolean keyExists(String key, String[] args)
	{
		for(int x=0;x<args.length;x++)
			if (args[x].equalsIgnoreCase(key))
				return true;
		return false;
	}

	static String argumentForKey(String key, String[] args)
	{
		for(int x=0;x<args.length-1;x++) {  // if a key has an argument, it can't be the last string
			if (args[x].equalsIgnoreCase(key)) {
				return args[x + 1];
			}
		}
		return null;
	}

	public static void main(String[] args) {
		final boolean noCharts = keyExists("-nocharts", args);//check to see if nocharts: used for parameter sweeps
		if(!noCharts) {
			//default charts
			String[] title = {"Cooperators", "Number of Bats at t","Birth Ratio: Cooperator/Cheat", "Age Ratio: Cooperator/Cheat","Reproductive Cycle Length", "Donations"};
			String[] x = {"Days", "Days", "Days", "Days","Days", "Days"};
			String[] y = {"Frequency", "Number", "Frequency", "Frequency", "Length", "Number"};
			BatsWithGUI.initializeArrayTimeSeriesChart(6, title, x, y);
			String[] titleH = {"Strategy Distribution"};
			String[] xH = {"Strategy"};
			String[] yH = {"Strategy Frequency"};
			int[] bins = {11};
			BatsWithGUI.initializeArrayHistogramChart(1, titleH, xH, yH,bins);
			//BatsWithGUI.initializeHistogramChart( "Offer Distribuion", "Steps", "Offer Portions",11);
		}
		final String runTimeFileName = argumentForKey("-runfile",args);//for non-default runtime files
		if(runTimeFileName==null) {
			initialize (BatWorld.class,Experimenter.class,BatsWithGUI.class, 400, 400, Color.WHITE, Color.BLUE,false,Spaces.SPARSE);
		}
		else {
			initialize (BatWorld.class,Experimenter.class,BatsWithGUI.class, 400, 400, Color.WHITE, Color.BLUE,false,Spaces.SPARSE, runTimeFileName);
		}
	}

	public BatsWithGUI(SimStateSweep state, int gridWidth, int gridHeight, Color backdrop,
			Color agentDefaultColor, boolean agentPortrayal) {
		super(state, gridWidth, gridHeight, backdrop, agentDefaultColor, agentPortrayal);
	
	}

}
