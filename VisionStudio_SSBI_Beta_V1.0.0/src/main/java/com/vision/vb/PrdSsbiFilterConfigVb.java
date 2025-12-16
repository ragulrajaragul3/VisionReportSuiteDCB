package com.vision.vb;

import java.util.List;

public class PrdSsbiFilterConfigVb extends CommonVb{

	private String filterId = "";
	private String caption = "";
	private String filterSourceId = "";
	private String defaultSourceId = "";
	private String defaultValueText = "";
	private int filterTypeAt = 8011 ;
	private String filterType = "";
	private String filterTypeDesc = "";
	private String multiSelect = "";
	private int calendarFormatAt = 8012 ;
	private String calendarFormat = "";
	private String calendarFormatDesc = "";
	private int filterSeq = 0;
	private int statusNt = 1 ;
	List<SmartSearchVb> smartSearchOpt = null;
	
	public void setFilterId(String filterId) {
		this.filterId = filterId; 
	}

	public String getFilterId() {
		return filterId; 
	}
	public void setCaption(String caption) {
		this.caption = caption; 
	}

	public String getCaption() {
		return caption; 
	}
	public void setFilterSourceId(String filterSourceId) {
		this.filterSourceId = filterSourceId; 
	}

	public String getFilterSourceId() {
		return filterSourceId; 
	}
	public void setDefaultSourceId(String defaultSourceId) {
		this.defaultSourceId = defaultSourceId; 
	}

	public String getDefaultSourceId() {
		return defaultSourceId; 
	}
	public void setFilterTypeAt(int filterTypeAt) {
		this.filterTypeAt = filterTypeAt; 
	}

	public int getFilterTypeAt() {
		return filterTypeAt; 
	}
	public void setFilterType(String filterType) {
		this.filterType = filterType; 
	}

	public String getFilterType() {
		return filterType; 
	}
	public void setMultiSelect(String multiSelect) {
		this.multiSelect = multiSelect; 
	}

	public String getMultiSelect() {
		return multiSelect; 
	}
	public void setCalendarFormat(String calendarFormat) {
		this.calendarFormat = calendarFormat; 
	}

	public String getCalendarFormat() {
		return calendarFormat; 
	}
	public void setStatusNt(int statusNt) {
		this.statusNt = statusNt; 
	}

	public int getStatusNt() {
		return statusNt; 
	}

	public List<SmartSearchVb> getSmartSearchOpt() {
		return smartSearchOpt;
	}

	public void setSmartSearchOpt(List<SmartSearchVb> smartSearchOpt) {
		this.smartSearchOpt = smartSearchOpt;
	}

	public String getFilterTypeDesc() {
		return filterTypeDesc;
	}

	public void setFilterTypeDesc(String filterTypeDesc) {
		this.filterTypeDesc = filterTypeDesc;
	}

	public String getCalendarFormatDesc() {
		return calendarFormatDesc;
	}

	public void setCalendarFormatDesc(String calendarFormatDesc) {
		this.calendarFormatDesc = calendarFormatDesc;
	}

	public int getCalendarFormatAt() {
		return calendarFormatAt;
	}

	public void setCalendarFormatAt(int calendarFormatAt) {
		this.calendarFormatAt = calendarFormatAt;
	}

	public int getFilterSeq() {
		return filterSeq;
	}

	public void setFilterSeq(int filterSeq) {
		this.filterSeq = filterSeq;
	}

	public String getDefaultValueText() {
		return defaultValueText;
	}

	public void setDefaultValueText(String defaultValueText) {
		this.defaultValueText = defaultValueText;
	}
}