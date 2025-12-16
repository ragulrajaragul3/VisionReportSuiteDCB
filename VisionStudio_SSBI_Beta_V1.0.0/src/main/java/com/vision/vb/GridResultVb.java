package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GridResultVb implements Serializable {
	
	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String tabId = "";
	private String tileId= "";
	private String tileCaption= "";
	private int tileSequence= 0;
	private String tileType= "";
	private String gridStyle = "DEFAULT";
	List gridDataSet = null;
	List gridColumnSet = null;
	List totalLst = null;
	private Boolean drillDownFlag = false;
	private String drillDownKey0 ="";
	private int scalingFactor = 0;
	private String parentKeyColName = "";
	private String ddKeyColName = "";
	private List<DrillDownDetailVb> drillDownlst = new ArrayList<DrillDownDetailVb>();
	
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
	public List<DrillDownDetailVb> getDrillDownlst() {
		return drillDownlst;
	}
	public void setDrillDownlst(List<DrillDownDetailVb> drillDownlst) {
		this.drillDownlst = drillDownlst;
	}
	public String getGridStyle() {
		return gridStyle;
	}
	public void setGridStyle(String gridStyle) {
		this.gridStyle = gridStyle;
	}
	public int getScalingFactor() {
		return scalingFactor;
	}
	public void setScalingFactor(int scalingFactor) {
		this.scalingFactor = scalingFactor;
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
	public List getTotalLst() {
		return totalLst;
	}
	public void setTotalLst(List totalLst) {
		this.totalLst = totalLst;
	}
}
