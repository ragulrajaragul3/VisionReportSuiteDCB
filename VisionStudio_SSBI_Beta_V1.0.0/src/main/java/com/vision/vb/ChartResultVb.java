package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;

public class ChartResultVb implements Serializable {

	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String tabId = "";
	private String tileId= "";
	private String tileCaption= "";
	private int tileSequence= 0;
	private String queryId= "";
	private String chartDataSet = null;
	private String tileType= "";
	private String chartType= "";
	private String savedChart = "";
	private Boolean drillDownFlag = false;
	private String drillDownKey0 = "";
	private List chartList  = new ArrayList<>();
	private int chartNativeVal = 0;
	private String chartXmlFileName = "";
	private String chartFamily = "";
	List gridDataSet = null;
	private String parentKeyColName = "";
	private String ddKeyColName = "";
	private String filterPosition = "";
	private PrdSsbiChartAttributesVb chartAttributes = new PrdSsbiChartAttributesVb();
	
	private List<DrillDownDetailVb> drillDownlst = new ArrayList<DrillDownDetailVb>();
	
	public String getChartDataSet() {
		return chartDataSet;
	}
	public void setChartDataSet(String chartDataSet) {
		this.chartDataSet = chartDataSet;
	}
	public List<DrillDownDetailVb> getDrillDownlst() {
		return drillDownlst;
	}
	public void setDrillDownlst(List<DrillDownDetailVb> drillDownlst) {
		this.drillDownlst = drillDownlst;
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
	public String getTileType() {
		return tileType;
	}
	public void setTileType(String tileType) {
		this.tileType = tileType;
	}
	public String getChartType() {
		return chartType;
	}
	public void setChartType(String chartType) {
		this.chartType = chartType;
	}
	public List getChartList() {
		return chartList;
	}
	public void setChartList(List chartList) {
		this.chartList = chartList;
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
	public int getChartNativeVal() {
		return chartNativeVal;
	}
	public void setChartNativeVal(int chartNativeVal) {
		this.chartNativeVal = chartNativeVal;
	}
	public List getGridDataSet() {
		return gridDataSet;
	}
	public void setGridDataSet(List gridDataSet) {
		this.gridDataSet = gridDataSet;
	}
	public String getChartXmlFileName() {
		return chartXmlFileName;
	}
	public void setChartXmlFileName(String chartXmlFileName) {
		this.chartXmlFileName = chartXmlFileName;
	}
	public String getChartFamily() {
		return chartFamily;
	}
	public void setChartFamily(String chartFamily) {
		this.chartFamily = chartFamily;
	}
	public String getParentKeyColName() {
		return parentKeyColName;
	}
	public void setParentKeyColName(String parentKeyColName) {
		this.parentKeyColName = parentKeyColName;
	}
	public String getDdKeyColName() {
		return ddKeyColName;
	}
	public void setDdKeyColName(String ddKeyColName) {
		this.ddKeyColName = ddKeyColName;
	}
	public String getQueryId() {
		return queryId;
	}
	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
	public String getFilterPosition() {
		return filterPosition;
	}
	public void setFilterPosition(String filterPosition) {
		this.filterPosition = filterPosition;
	}
	
	
}
