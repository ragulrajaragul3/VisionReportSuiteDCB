package com.vision.vb;

import java.util.List;

public class VcForQueryReportFieldsWrapperVb {

	private VcForQueryReportVb mainModel;
	private List<VcForQueryReportFieldsVb> reportFields  = null;
	private String[] hashArray = null;
	private String[] hashValueArray = null;
	private List<WidgetFilterVb> widgetFilterList = null;
	private String dataViewName = null;
	private String applicationTheme = "";
	private PrdQueryConfig prdQueryConfigDet;
	private Boolean save = false;
	
	public Boolean getSave() {
		return save;
	}
	public void setSave(Boolean save) {
		this.save = save;
	}
	public VcForQueryReportVb getMainModel() {
		return mainModel;
	}
	public void setMainModel(VcForQueryReportVb mainModel) {
		this.mainModel = mainModel;
	}
	public List<VcForQueryReportFieldsVb> getReportFields() {
		return reportFields;
	}
	public void setReportFields(List<VcForQueryReportFieldsVb> reportFields) {
		this.reportFields = reportFields;
	}
	public String[] getHashArray() {
		return hashArray;
	}
	public void setHashArray(String[] hashArray) {
		this.hashArray = hashArray;
	}
	public String[] getHashValueArray() {
		return hashValueArray;
	}
	public void setHashValueArray(String[] hashValueArray) {
		this.hashValueArray = hashValueArray;
	}

	public List<WidgetFilterVb> getWidgetFilterList() {
		return widgetFilterList;
	}

	public void setWidgetFilterList(List<WidgetFilterVb> widgetFilterList) {
		this.widgetFilterList = widgetFilterList;
	}
	public String getDataViewName() {
		return dataViewName;
	}
	public void setDataViewName(String dataViewName) {
		this.dataViewName = dataViewName;
	}
	public String getApplicationTheme() {
		return applicationTheme;
	}
	public void setApplicationTheme(String applicationTheme) {
		this.applicationTheme = applicationTheme;
	}
	public PrdQueryConfig getPrdQueryConfigDet() {
		return prdQueryConfigDet;
	}
	public void setPrdQueryConfigDet(PrdQueryConfig prdQueryConfigDet) {
		this.prdQueryConfigDet = prdQueryConfigDet;
	}
}