package main;

public class SM {
	private String typeID; 
	private String name;
	
	public SM(String typeID, String name) {
		super();
		this.typeID = typeID;
		this.name = name;
	}

	public String getTypeID() {
		return typeID;
	}

	public void setTypeID(String typeID) {
		this.typeID = typeID;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
}
