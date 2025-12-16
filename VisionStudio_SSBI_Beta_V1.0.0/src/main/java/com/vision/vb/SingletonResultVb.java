package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;


public class SingletonResultVb implements Serializable{

	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String tabId = "";
	private String tileId= "";
	private String tileCaption= "";
	private int tileSequence= 0;
	private JsonNode tileDataSet = null;
	String singletonDataSet = "";
	private String tileType= "";
	private Boolean drillDownFlag = false;
	private String drillDownKey0 = "";
	List gridDataSet = null;
	private PrdSsbiChartAttributesVb chartAttributes = new PrdSsbiChartAttributesVb();
	private List<SingletonTileVb> placeHolderLst = new ArrayList<SingletonTileVb>(); 
	private List<DrillDownDetailVb> drillDownlst = new ArrayList<DrillDownDetailVb>();
	private String filterPosition = "";
	private String queryId= "";
	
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
	public JsonNode getTileDataSet() {
		return tileDataSet;
	}
	public void setTileDataSet(JsonNode tileDataSet) {
		this.tileDataSet = tileDataSet;
	}
	public static long getSerialversionuid() {
		return serialVersionUID;
	}
	public List<DrillDownDetailVb> getDrillDownlst() {
		return drillDownlst;
	}
	public void setDrillDownlst(List<DrillDownDetailVb> drillDownlst1) {
		this.drillDownlst = drillDownlst1;
	}
	public String getTileType() {
		return tileType;
	}
	public void setTileType(String tileType) {
		this.tileType = tileType;
	}
	public Boolean getDrillDownFlag() {
		return drillDownFlag;
	}
	public void setDrillDownFlag(Boolean drillDownFlag) {
		this.drillDownFlag = drillDownFlag;
	}
	public String getDrillDownKey0() {
		return drillDownKey0;
	}
	public void setDrillDownKey0(String drillDownKey0) {
		this.drillDownKey0 = drillDownKey0;
	}
	public PrdSsbiChartAttributesVb getChartAttributes() {
		return chartAttributes;
	}
	public void setChartAttributes(PrdSsbiChartAttributesVb chartAttributes) {
		this.chartAttributes = chartAttributes;
	}
	public List<SingletonTileVb> getPlaceHolderLst() {
		return placeHolderLst;
	}
	public void setPlaceHolderLst(List<SingletonTileVb> placeHolderLst) {
		this.placeHolderLst = placeHolderLst;
	}
	public List getGridDataSet() {
		return gridDataSet;
	}
	public void setGridDataSet(List gridDataSet) {
		this.gridDataSet = gridDataSet;
	}
	public String getFilterPosition() {
		return filterPosition;
	}
	public void setFilterPosition(String filterPosition) {
		this.filterPosition = filterPosition;
	}
	public String getQueryId() {
		return queryId;
	}
	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
	public String getSingletonDataSet() {
		return singletonDataSet;
	}
	public void setSingletonDataSet(String singletonDataSet) {
		this.singletonDataSet = singletonDataSet;
	}
	
}
