package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DrillDownDetailVb implements Serializable {

	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String tabId = "";
	private String tileId= "";
	private String tileCaption= "";
	private int tileSequence= 0;
	private String queryId= "";
	private String tileType= "";
	private String propertyAttr = "";
	private int placeHolderCnt = 0;
	private String chartType = "";
	private String doubleWidthFlag ="N";
	private int parentSequence= 0;
	private String chartFamily = "";
	private Boolean drillDownFlag = false;
	private String savedChart = "";
	List gridDataSet = null;
	List gridColumnSet = null;
	
	public Boolean getDrillDownFlag() {
		return drillDownFlag;
	}
	public void setDrillDownFlag(Boolean drillDownFlag) {
		this.drillDownFlag = drillDownFlag;
	}
	public String getDashboardId() {
		return dashboardId;
	}
	public void setDashboardId(String dashboardId) {
		this.dashboardId = dashboardId;
	}
	public String getTabId() {
		return tabId;
	}
	public void setTabId(String tabId) {
		this.tabId = tabId;
	}
	public String getTileId() {
		return tileId;
	}
	public void setTileId(String tileId) {
		this.tileId = tileId;
	}
	public String getTileCaption() {
		return tileCaption;
	}
	public void setTileCaption(String tileCaption) {
		this.tileCaption = tileCaption;
	}
	public int getTileSequence() {
		return tileSequence;
	}
	public void setTileSequence(int tileSequence) {
		this.tileSequence = tileSequence;
	}
	public String getQueryId() {
		return queryId;
	}
	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
	public String getTileType() {
		return tileType;
	}
	public void setTileType(String tileType) {
		this.tileType = tileType;
	}
	public String getPropertyAttr() {
		return propertyAttr;
	}
	public void setPropertyAttr(String propertyAttr) {
		this.propertyAttr = propertyAttr;
	}
	public int getPlaceHolderCnt() {
		return placeHolderCnt;
	}
	public void setPlaceHolderCnt(int placeHolderCnt) {
		this.placeHolderCnt = placeHolderCnt;
	}
	public String getChartType() {
		return chartType;
	}
	public void setChartType(String chartType) {
		this.chartType = chartType;
	}
	public String getDoubleWidthFlag() {
		return doubleWidthFlag;
	}
	public void setDoubleWidthFlag(String doubleWidthFlag) {
		this.doubleWidthFlag = doubleWidthFlag;
	}
	public int getParentSequence() {
		return parentSequence;
	}
	public void setParentSequence(int parentSequence) {
		this.parentSequence = parentSequence;
	}
	public String getChartFamily() {
		return chartFamily;
	}
	public void setChartFamily(String chartFamily) {
		this.chartFamily = chartFamily;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public String getSavedChart() {
		return savedChart;
	}
	public void setSavedChart(String savedChart) {
		this.savedChart = savedChart;
	}
	public List getGridDataSet() {
		return gridDataSet;
	}
	public void setGridDataSet(List gridDataSet) {
		this.gridDataSet = gridDataSet;
	}
	public List getGridColumnSet() {
		return gridColumnSet;
	}
	public void setGridColumnSet(List gridColumnSet) {
		this.gridColumnSet = gridColumnSet;
	}
	
}
