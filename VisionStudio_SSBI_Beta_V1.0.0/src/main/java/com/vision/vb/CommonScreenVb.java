package com.vision.vb;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class CommonScreenVb implements Serializable{
	
	private static final long serialVersionUID = -2724404220637666443L;
	private int recordIndicatorNt = 7;
	private int recordIndicator = -1;
	private long maker;
	private String makerName = "";
	private long verifier;
	private String verifierName = "";
	private int internalStatus = 0;
	private long totalRows = 0l;
	private int currentPage = 1;
	protected int maxRecords = 20;//Constants.PAGE_DISPLAY_SIZE;
	private boolean newRecord = false;
	private String dateLastModified = "";
	private String dateCreation = "";
	private int dbStatus = 0;
	private String screenName = "";
	private Integer startIndex = 0;
	private Integer lastIndex = 3000;
	
	private String actionType = "";
	private String statusDesc="";
	private String recordIndicatorDesc = "";
	private int statusNt = 1;
	
	public String getStatusDesc() {
		return statusDesc;
	}
	public void setStatusDesc(String statusDesc) {
		this.statusDesc = statusDesc;
	}
	public String getScreenName() {
		return screenName;
	}
	public void setScreenName(String screenName) {
		this.screenName = screenName;
	}
	public int getRecordIndicatorNt() {
		return recordIndicatorNt;
	}
	public void setRecordIndicatorNt(int recordIndicatorNt) {
		this.recordIndicatorNt = recordIndicatorNt;
	}
	public int getRecordIndicator() {
		return recordIndicator;
	}
	public void setRecordIndicator(int recordIndicator) {
		this.recordIndicator = recordIndicator;
	}
	public long getMaker() {
		return maker;
	}
	public void setMaker(long maker) {
		this.maker = maker;
	}
	public long getVerifier() {
		return verifier;
	}
	public void setVerifier(long verifier) {
		this.verifier = verifier;
	}
	public int getInternalStatus() {
		return internalStatus;
	}
	public void setInternalStatus(int internalStatus) {
		this.internalStatus = internalStatus;
	}
	public long getTotalRows() {
		return totalRows;
	}
	public void setTotalRows(long totalRows) {
		this.totalRows = totalRows;
	}
	public int getCurrentPage() {
		return currentPage;
	}
	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}
	public int getMaxRecords() {
		return maxRecords;
	}
	public void setMaxRecords(int maxRecords) {
		this.maxRecords = maxRecords;
	}
	public boolean isNewRecord() {
		return newRecord;
	}
	public void setNewRecord(boolean isNewRecord) {
		this.newRecord = isNewRecord;
	}
	public String getDateLastModified() {
		return dateLastModified;
	}
	public void setDateLastModified(String dateLastModified) {
		this.dateLastModified = dateLastModified;
	}
	public String getDateCreation() {
		return dateCreation;
	}
	public void setDateCreation(String dateCreation) {
		this.dateCreation = dateCreation;
	}
	public String getMakerName() {
		return makerName;
	}
	public void setMakerName(String makerName) {
		this.makerName = makerName;
	}
	public String getVerifierName() {
		return verifierName;
	}
	public void setVerifierName(String verifierName) {
		this.verifierName = verifierName;
	}
	public int getDbStatus() {
		return dbStatus;
	}
	public void setDbStatus(int dbStatus) {
		this.dbStatus = dbStatus;
	}
	public Integer getStartIndex() {
		return startIndex;
	}
	public void setStartIndex(Integer startIndex) {
		this.startIndex = startIndex;
	}
	public Integer getLastIndex() {
		return lastIndex;
	}
	public void setLastIndex(Integer lastIndex) {
		this.lastIndex = lastIndex;
	}
	public String getActionType() {
		return actionType;
	}
	public void setActionType(String actionType) {
		this.actionType = actionType;
	}
	public String getRecordIndicatorDesc() {
		return recordIndicatorDesc;
	}
	public void setRecordIndicatorDesc(String recordIndicatorDesc) {
		this.recordIndicatorDesc = recordIndicatorDesc;
	}
	public int getStatusNt() {
		return statusNt;
	}
	public void setStatusNt(int statusNt) {
		this.statusNt = statusNt;
	}
}