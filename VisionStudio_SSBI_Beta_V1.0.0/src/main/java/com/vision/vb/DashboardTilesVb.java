package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


public class DashboardTilesVb extends CommonScreenVb implements Serializable{

	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String tabId = "";
	private String tileId= "";
	private String tileCaption= "";
	private int tileSequence= 0;
	private String tileType= "";
	private Boolean drillDownFlag = false;
	private String queryId= "";
	private String queryDesc= "";
	private int chartTypeAt = 7005;
	private String chartType = "";
	private String chartXmlFileName = "";
	private String propertyAttr = "";
	private int placeHolderCnt = 0;
	String singletonDataSet = "";
	String chartDataSet = "";
	List<ColumnHeadersVb> gridColumnSet = null;
	List gridDataSet = null;
	
	private String promptValue1 ="";
	private String promptValue2 ="";
	private String promptValue3 ="";
	private String promptValue4 ="";
	private String promptValue5 ="";
	private String promptValue6 ="";
	private String promptValue7 ="";
	private String promptValue8 ="";
	private String promptValue9 ="";
	private String promptValue10 ="";
	private List<DashboardTilesVb> drillDownlst = new ArrayList<DashboardTilesVb>();
	
	private int	transitionEffectAT = 7000;
	private String transitionEffect = "";
	private int	themeAT = 0;
	private String theme = "";
	
	private String drillDownKey1 = "";
	private String drillDownKey2 = "";
	private String drillDownKey3 = "";
	private String drillDownKey4 = "";
	private String drillDownKey5 = "";
	private String drillDownKey6 = "";
	private String drillDownKey7 = "";
	private String drillDownKey8 = "";
	private String drillDownKey9 = "";
	private String drillDownKey10 = "";
	private String drillDownKey0 = "";
	private String ddKeyColName = "";
	
	private int scalingFactor = 0;
	private String filterPosition = "";
	private PromptTreeVb promptTree = null;
	private String dbConnection= "";
	private Boolean isDrillDown = false;
	private int parentSequence= 0;
	private String promptLabel = "";
	private String applicationTheme = "";
	private String savedChart  = "";
	private List<SingletonTileVb> placeHolderLst = new ArrayList<SingletonTileVb>(); 
	private String exportImage = "";
	private String chartFamily = "";
	private String externalConnection = "";
	private PrdSsbiChartAttributesVb chartAttributes = new PrdSsbiChartAttributesVb();
	private LinkedHashMap<String, String> dynamicFiltersMap = new LinkedHashMap<>();
	private String dynamicFilters = "";
	private String tabThemeColor = "";
	private int gridStyleAt = 7502;
	private String gridStyle = "DEFAULT";
	private int chartNativeVal = 0;
	private String parentKeyColName = "";
	private PrdQueryConfig queryConfigVb = new PrdQueryConfig();
	
	public String getTileType() {
		return tileType;
	}
	public void setTileType(String tileType) {
		this.tileType = tileType;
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
	public Boolean getDrillDownFlag() {
		return drillDownFlag;
	}
	public void setDrillDownFlag(Boolean drillDownFlag) {
		this.drillDownFlag = drillDownFlag;
	}
	public String getQueryId() {
		return queryId;
	}
	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
	public String getChartType() {
		return chartType;
	}
	public void setChartType(String chartType) {
		this.chartType = chartType;
	}
	public List<DashboardTilesVb> getDrillDownlst() {
		return drillDownlst;
	}
	public void setDrillDownlst(List<DashboardTilesVb> drillDownlst) {
		this.drillDownlst = drillDownlst;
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
	public String getChartDataSet() {
		return chartDataSet;
	}
	public void setChartDataSet(String chartDataSet) {
		this.chartDataSet = chartDataSet;
	}
	public String getPromptValue1() {
		return promptValue1;
	}
	public void setPromptValue1(String promptValue1) {
		this.promptValue1 = promptValue1;
	}
	public String getPromptValue2() {
		return promptValue2;
	}
	public void setPromptValue2(String promptValue2) {
		this.promptValue2 = promptValue2;
	}
	public String getPromptValue3() {
		return promptValue3;
	}
	public void setPromptValue3(String promptValue3) {
		this.promptValue3 = promptValue3;
	}
	public String getPromptValue4() {
		return promptValue4;
	}
	public void setPromptValue4(String promptValue4) {
		this.promptValue4 = promptValue4;
	}
	public String getPromptValue5() {
		return promptValue5;
	}
	public void setPromptValue5(String promptValue5) {
		this.promptValue5 = promptValue5;
	}
	public String getPromptValue6() {
		return promptValue6;
	}
	public void setPromptValue6(String promptValue6) {
		this.promptValue6 = promptValue6;
	}
	public String getPromptValue7() {
		return promptValue7;
	}
	public void setPromptValue7(String promptValue7) {
		this.promptValue7 = promptValue7;
	}
	public String getPromptValue8() {
		return promptValue8;
	}
	public void setPromptValue8(String promptValue8) {
		this.promptValue8 = promptValue8;
	}
	public String getPromptValue9() {
		return promptValue9;
	}
	public void setPromptValue9(String promptValue9) {
		this.promptValue9 = promptValue9;
	}
	public String getPromptValue10() {
		return promptValue10;
	}
	public void setPromptValue10(String promptValue10) {
		this.promptValue10 = promptValue10;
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
	public int getTransitionEffectAT() {
		return transitionEffectAT;
	}
	public void setTransitionEffectAT(int transitionEffectAT) {
		this.transitionEffectAT = transitionEffectAT;
	}
	public String getTransitionEffect() {
		return transitionEffect;
	}
	public void setTransitionEffect(String transitionEffect) {
		this.transitionEffect = transitionEffect;
	}
	public int getThemeAT() {
		return themeAT;
	}
	public void setThemeAT(int themeAT) {
		this.themeAT = themeAT;
	}
	public String getTheme() {
		return theme;
	}
	public void setTheme(String theme) {
		this.theme = theme;
	}
	public String getDrillDownKey1() {
		return drillDownKey1;
	}
	public void setDrillDownKey1(String drillDownKey1) {
		this.drillDownKey1 = drillDownKey1;
	}
	public String getDrillDownKey2() {
		return drillDownKey2;
	}
	public void setDrillDownKey2(String drillDownKey2) {
		this.drillDownKey2 = drillDownKey2;
	}
	public String getDrillDownKey3() {
		return drillDownKey3;
	}
	public void setDrillDownKey3(String drillDownKey3) {
		this.drillDownKey3 = drillDownKey3;
	}
	public String getDrillDownKey4() {
		return drillDownKey4;
	}
	public void setDrillDownKey4(String drillDownKey4) {
		this.drillDownKey4 = drillDownKey4;
	}
	public String getDrillDownKey5() {
		return drillDownKey5;
	}
	public void setDrillDownKey5(String drillDownKey5) {
		this.drillDownKey5 = drillDownKey5;
	}
	public String getDrillDownKey6() {
		return drillDownKey6;
	}
	public void setDrillDownKey6(String drillDownKey6) {
		this.drillDownKey6 = drillDownKey6;
	}
	public String getDrillDownKey7() {
		return drillDownKey7;
	}
	public void setDrillDownKey7(String drillDownKey7) {
		this.drillDownKey7 = drillDownKey7;
	}
	public String getDrillDownKey8() {
		return drillDownKey8;
	}
	public void setDrillDownKey8(String drillDownKey8) {
		this.drillDownKey8 = drillDownKey8;
	}
	public String getDrillDownKey9() {
		return drillDownKey9;
	}
	public void setDrillDownKey9(String drillDownKey9) {
		this.drillDownKey9 = drillDownKey9;
	}
	public String getDrillDownKey10() {
		return drillDownKey10;
	}
	public void setDrillDownKey10(String drillDownKey10) {
		this.drillDownKey10 = drillDownKey10;
	}
	public String getDrillDownKey0() {
		return drillDownKey0;
	}
	public void setDrillDownKey0(String drillDownKey0) {
		this.drillDownKey0 = drillDownKey0;
	}
	
	public String getFilterPosition() {
		return filterPosition;
	}
	public void setFilterPosition(String filterPosition) {
		this.filterPosition = filterPosition;
	}
	public PromptTreeVb getPromptTree() {
		return promptTree;
	}
	public void setPromptTree(PromptTreeVb promptTree) {
		this.promptTree = promptTree;
	}
	public String getDbConnection() {
		return dbConnection;
	}
	public void setDbConnection(String dbConnection) {
		this.dbConnection = dbConnection;
	}
	public Boolean getIsDrillDown() {
		return isDrillDown;
	}
	public void setIsDrillDown(Boolean isDrillDown) {
		this.isDrillDown = isDrillDown;
	}
	public int getParentSequence() {
		return parentSequence;
	}
	public void setParentSequence(int parentSequence) {
		this.parentSequence = parentSequence;
	}
	public String getPromptLabel() {
		return promptLabel;
	}
	public void setPromptLabel(String promptLabel) {
		this.promptLabel = promptLabel;
	}
	public String getApplicationTheme() {
		return applicationTheme;
	}
	public void setApplicationTheme(String applicationTheme) {
		this.applicationTheme = applicationTheme;
	}
	public String getSavedChart() {
		return savedChart;
	}
	public void setSavedChart(String savedChart) {
		this.savedChart = savedChart;
	}
	public List<SingletonTileVb> getPlaceHolderLst() {
		return placeHolderLst;
	}
	public void setPlaceHolderLst(List<SingletonTileVb> placeHolderLst) {
		this.placeHolderLst = placeHolderLst;
	}
	public String getExportImage() {
		return exportImage;
	}
	public void setExportImage(String exportImage) {
		this.exportImage = exportImage;
	}
	public String getChartFamily() {
		return chartFamily;
	}
	public void setChartFamily(String chartFamily) {
		this.chartFamily = chartFamily;
	}
	public String getExternalConnection() {
		return externalConnection;
	}
	public void setExternalConnection(String externalConnection) {
		this.externalConnection = externalConnection;
	}
	public int getChartTypeAt() {
		return chartTypeAt;
	}
	public void setChartTypeAt(int chartTypeAt) {
		this.chartTypeAt = chartTypeAt;
	}
	public PrdSsbiChartAttributesVb getChartAttributes() {
		return chartAttributes;
	}
	public void setChartAttributes(PrdSsbiChartAttributesVb chartAttributes) {
		this.chartAttributes = chartAttributes;
	}
	public String getQueryDesc() {
		return queryDesc;
	}
	public void setQueryDesc(String queryDesc) {
		this.queryDesc = queryDesc;
	}
	public LinkedHashMap<String, String> getDynamicFiltersMap() {
		return dynamicFiltersMap;
	}
	public void setDynamicFiltersMap(LinkedHashMap<String, String> dynamicFiltersMap) {
		this.dynamicFiltersMap = dynamicFiltersMap;
	}
	public String getDynamicFilters() {
		return dynamicFilters;
	}
	public void setDynamicFilters(String dynamicFilters) {
		this.dynamicFilters = dynamicFilters;
	}
	public String getTabThemeColor() {
		return tabThemeColor;
	}
	public void setTabThemeColor(String tabThemeColor) {
		this.tabThemeColor = tabThemeColor;
	}
	public int getGridStyleAt() {
		return gridStyleAt;
	}
	public void setGridStyleAt(int gridStyleAt) {
		this.gridStyleAt = gridStyleAt;
	}
	public String getGridStyle() {
		return gridStyle;
	}
	public void setGridStyle(String gridStyle) {
		this.gridStyle = gridStyle;
	}
	public String getDdKeyColName() {
		return ddKeyColName;
	}
	public void setDdKeyColName(String ddKeyColName) {
		this.ddKeyColName = ddKeyColName;
	}
	public int getChartNativeVal() {
		return chartNativeVal;
	}
	public void setChartNativeVal(int chartNativeVal) {
		this.chartNativeVal = chartNativeVal;
	}
	public String getChartXmlFileName() {
		return chartXmlFileName;
	}
	public void setChartXmlFileName(String chartXmlFileName) {
		this.chartXmlFileName = chartXmlFileName;
	}
	public String getParentKeyColName() {
		return parentKeyColName;
	}
	public void setParentKeyColName(String parentKeyColName) {
		this.parentKeyColName = parentKeyColName;
	}
	public int getScalingFactor() {
		return scalingFactor==0?1:scalingFactor;
	}
	public void setScalingFactor(int scalingFactor) {
		this.scalingFactor = scalingFactor;
	}
	public PrdQueryConfig getQueryConfigVb() {
		return queryConfigVb;
	}
	public void setQueryConfigVb(PrdQueryConfig queryConfigVb) {
		this.queryConfigVb = queryConfigVb;
	}
	public List<ColumnHeadersVb> getGridColumnSet() {
		return gridColumnSet;
	}
	public void setGridColumnSet(List<ColumnHeadersVb> gridColumnSet) {
		this.gridColumnSet = gridColumnSet;
	}
	public List getGridDataSet() {
		return gridDataSet;
	}
	public void setGridDataSet(List gridDataSet) {
		this.gridDataSet = gridDataSet;
	}
	public String getSingletonDataSet() {
		return singletonDataSet;
	}
	public void setSingletonDataSet(String singletonDataSet) {
		this.singletonDataSet = singletonDataSet;
	}
}
