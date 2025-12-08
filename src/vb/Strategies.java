package vb;

public enum Strategies {
	CoopCoop (0), CoopDef (1), DefCoop (2), DefDef (3);
	
	private final int id;
	Strategies(int id){
		this.id = id;
	}
	 
	public int id() {
		return id;
	}
}
