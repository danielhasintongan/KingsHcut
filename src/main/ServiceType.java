package main;

public class ServiceType {
	
	private String id, typeID, name;
	private int price, duration;
	
	public ServiceType(String id, String typeID, String name, int price, int duration) {
		super();
		this.id = id;
		this.typeID = typeID;
		this.name = name;
		this.price = price;
		this.duration = duration;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public int getPrice() {
		return price;
	}
	public void setPrice(int price) {
		this.price = price;
	}
	public int getDuration() {
		return duration;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}

}
