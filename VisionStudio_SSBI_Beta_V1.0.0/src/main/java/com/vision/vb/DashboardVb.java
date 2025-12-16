package com.vision.vb;

import java.io.Serializable;
import java.util.List;


public class DashboardVb extends CommonVb implements Serializable {

	private static final long serialVersionUID = 1L;
	private String dashboardId = "";
	private String dashboardName = "";
	private String totalTabs = "";
	private String dataSourceRef = "";
	private String filterFlag = "";
	private String filterRefCode = "";
	private String filterListDesc = "";
	private int	dashboardThemeAT = 7002;
	private String dashboardTheme = "";
	private int	applicationIdAT = 8000;
	
	private List<ReportFilterVb> dashboardFilterlst = null; 
	private List<DashboardTabVb> dashboardTabs = null;
	private String savedDashboardTheme = "";
	private String homeScreenFlag = "N";
	private String dashboardGroup = "";
	List<SmartSearchVb> smartSearchOpt = null;
	private Boolean newFilterFlag = true;
	private String searchString = "";
	private String rsCategory = "";
	
	public String getDashboardId() {
		return dashboardId;
	}

	public void setDashboardId(String dashboardId) {
		this.dashboardId = dashboardId;
	}

	public String getDashboardName() {
		return dashboardName;
	}

	public void setDashboardName(String dashboardName) {
		this.dashboardName = dashboardName;
	}

	public List<DashboardTabVb> getDashboardTabs() {
		return dashboardTabs;
	}

	public void setDashboardTabs(List<DashboardTabVb> dashboardTabs) {
		this.dashboardTabs = dashboardTabs;
	}
	public String getTotalTabs() {
		return totalTabs;
	}

	public void setTotalTabs(String totalTabs) {
		this.totalTabs = totalTabs;
	}

	public String getDataSourceRef() {
		return dataSourceRef;
	}

	public void setDataSourceRef(String dataSourceRef) {
		this.dataSourceRef = dataSourceRef;
	}

	public String getFilterFlag() {
		return filterFlag;
	}

	public void setFilterFlag(String filterFlag) {
		this.filterFlag = filterFlag;
	}

	public String getFilterRefCode() {
		return filterRefCode;
	}

	public void setFilterRefCode(String filterRefCode) {
		this.filterRefCode = filterRefCode;
	}

	public String getSavedDashboardTheme() {
		return savedDashboardTheme;
	}

	public void setSavedDashboardTheme(String savedDashboardTheme) {
		this.savedDashboardTheme = savedDashboardTheme;
	}

	public String getHomeScreenFlag() {
		return homeScreenFlag;
	}

	public String getDashboardTheme() {
		return dashboardTheme;
	}

	public void setDashboardTheme(String dashboardTheme) {
		this.dashboardTheme = dashboardTheme;
	}

	public int getDashboardThemeAT() {
		return dashboardThemeAT;
	}

	public void setDashboardThemeAT(int dashboardThemeAT) {
		this.dashboardThemeAT = dashboardThemeAT;
	}

	public void setHomeScreenFlag(String homeScreenFlag) {
		this.homeScreenFlag = homeScreenFlag;
	}

	public int getApplicationIdAT() {
		return applicationIdAT;
	}

	public void setApplicationIdAT(int applicationIdAT) {
		this.applicationIdAT = applicationIdAT;
	}

	public List<ReportFilterVb> getDashboardFilterlst() {
		return dashboardFilterlst;
	}

	public void setDashboardFilterlst(List<ReportFilterVb> dashboardFilterlst) {
		this.dashboardFilterlst = dashboardFilterlst;
	}

	public String getDashboardGroup() {
		return dashboardGroup;
	}

	public void setDashboardGroup(String dashboardGroup) {
		this.dashboardGroup = dashboardGroup;
	}

	public List<SmartSearchVb> getSmartSearchOpt() {
		return smartSearchOpt;
	}

	public void setSmartSearchOpt(List<SmartSearchVb> smartSearchOpt) {
		this.smartSearchOpt = smartSearchOpt;
	}

	public Boolean getNewFilterFlag() {
		return newFilterFlag;
	}

	public void setNewFilterFlag(Boolean newFilterFlag) {
		this.newFilterFlag = newFilterFlag;
	}

	public String getSearchString() {
		return searchString;
	}

	public void setSearchString(String searchString) {
		this.searchString = searchString;
	}

	public String getFilterListDesc() {
		return filterListDesc;
	}

	public void setFilterListDesc(String filterListDesc) {
		this.filterListDesc = filterListDesc;
	}

	public String getRsCategory() {
		return rsCategory;
	}

	public void setRsCategory(String rsCategory) {
		this.rsCategory = rsCategory;
	}
}
