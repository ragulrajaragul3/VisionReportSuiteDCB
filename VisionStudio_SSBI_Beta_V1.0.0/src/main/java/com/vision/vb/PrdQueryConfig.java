package com.vision.vb;

import java.util.List;

public class PrdQueryConfig  extends CommonVb{
	private static final long serialVersionUID = 1L;
	private String dataRefId="";
	private String queryProc="";
	private int dataRefTypeAt = 7001 ;
	private String dataRefType="";
	private String dataRefTypeDesc="";
	private String sortField = "";
	private String dbConnectionName = "";
	private String applicationIdAt = "8000";
	private String applicationId = "REPORTS";
	private String applicationIdDesc = "";
	private String description = "";
	private int statusNt = 1 ;
	private int designTypeAt = 8013 ;
	private String designType = "";
	private String designTypeDesc = "";
	private String catalogId = "";
	private int queryMethodAt = 8014 ;
	private String queryMethod = "";
	private String queryMethodDesc = "";
	private String columnMetaData = "";
	List<SmartSearchVb> smartSearchOpt = null;
	
	public int getDataRefTypeAt() {
		return dataRefTypeAt;
	}
	public void setDataRefTypeAt(int dataRefTypeAt) {
		this.dataRefTypeAt = dataRefTypeAt;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getApplicationIdAt() {
		return applicationIdAt;
	}
	public void setApplicationIdAt(String applicationIdAt) {
		this.applicationIdAt = applicationIdAt;
	}
	public String getApplicationId() {
		return applicationId;
	}
	public void setApplicationId(String applicationId) {
		this.applicationId = applicationId;
	}
	public String getDataRefId() {
		return dataRefId;
	}
	public void setDataRefId(String dataRefId) {
		this.dataRefId = dataRefId;
	}
	public String getQueryProc() {
		return queryProc;
	}
	public void setQueryProc(String queryProc) {
		this.queryProc = queryProc;
	}
	public String getDataRefType() {
		return dataRefType;
	}
	public void setDataRefType(String dataRefType) {
		this.dataRefType = dataRefType;
	}
	public String getSortField() {
		return sortField;
	}
	public void setSortField(String sortField) {
		this.sortField = sortField;
	}
	public String getDbConnectionName() {
		return dbConnectionName;
	}
	public void setDbConnectionName(String dbConnectionName) {
		this.dbConnectionName = dbConnectionName;
	}
	public List<SmartSearchVb> getSmartSearchOpt() {
		return smartSearchOpt;
	}
	public void setSmartSearchOpt(List<SmartSearchVb> smartSearchOpt) {
		this.smartSearchOpt = smartSearchOpt;
	}
	public int getStatusNt() {
		return statusNt;
	}
	public void setStatusNt(int statusNt) {
		this.statusNt = statusNt;
	}
	public String getDataRefTypeDesc() {
		return dataRefTypeDesc;
	}
	public void setDataRefTypeDesc(String dataRefTypeDesc) {
		this.dataRefTypeDesc = dataRefTypeDesc;
	}
	public String getApplicationIdDesc() {
		return applicationIdDesc;
	}
	public void setApplicationIdDesc(String applicationIdDesc) {
		this.applicationIdDesc = applicationIdDesc;
	}
	public String getDesignType() {
		return designType;
	}
	public void setDesignType(String designType) {
		this.designType = designType;
	}
	public String getCatalogId() {
		return catalogId;
	}
	public void setCatalogId(String catalogId) {
		this.catalogId = catalogId;
	}
	public int getDesignTypeAt() {
		return designTypeAt;
	}
	public void setDesignTypeAt(int designTypeAt) {
		this.designTypeAt = designTypeAt;
	}
	public String getDesignTypeDesc() {
		return designTypeDesc;
	}
	public void setDesignTypeDesc(String designTypeDesc) {
		this.designTypeDesc = designTypeDesc;
	}
	public String getQueryMethod() {
		return queryMethod;
	}
	public void setQueryMethod(String queryMethod) {
		this.queryMethod = queryMethod;
	}
	public int getQueryMethodAt() {
		return queryMethodAt;
	}
	public void setQueryMethodAt(int queryMethodAt) {
		this.queryMethodAt = queryMethodAt;
	}
	public String getQueryMethodDesc() {
		return queryMethodDesc;
	}
	public void setQueryMethodDesc(String queryMethodDesc) {
		this.queryMethodDesc = queryMethodDesc;
	}
	public String getColumnMetaData() {
		return columnMetaData;
	}
	public void setColumnMetaData(String columnMetaData) {
		this.columnMetaData = columnMetaData;
	}
}
