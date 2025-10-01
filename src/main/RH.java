package main;

import java.sql.Time;
import java.util.Date;

public class RH {private String reservId, usrID;
	
	private Date date;
	private Time startTime, endTime;
	private String status;

	public RH(String reservId, String usrID, Date date, Time startTime, Time endTime, String status) {
		super();
		this.reservId = reservId;
		this.usrID = usrID;
		this.date = date;
		this.startTime = startTime;
		this.endTime = endTime;
		this.status = status;
		}
	public String getReservId() {
		return reservId;
	}
	
	public void setReservId(String reservId) {
		this.reservId = reservId;
	}
	
	public String getUsrID() {
		return usrID;
	}
	
	public void setUsrID(String usrID) {
		this.usrID = usrID;
	}
	
	public Date getDate() {
		return date;
	}
	
	public void setDate(Date date) {
		this.date = date;
	}
	
	public Time getStartTime() {
		return startTime;
	}

	public void setStartTime(Time startTime) {
		this.startTime = startTime;
	}

	public Time getEndTime() {
		return endTime;
	}

	public void setEndTime(Time endTime) {
		this.endTime = endTime;
	}

	public String getStatus() {
		return status;
	}
	
	public void setStatus(String status) {
		this.status = status;
	}

}
