package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PrdSsbiChartMasterVb extends CommonVb implements Serializable{

	private static final long serialVersionUID = -2010835009684844752L;
	private String chartId = "";
	private String chartName = "";
	private String chartXmlFileName = "";
	private String dimension = "";
	private String chartFamily = "";
	private String chartCategory = "";
	private String defaultColor = "";
	public String getChartId() {
		return chartId;
	}
	public void setChartId(String chartId) {
		this.chartId = chartId;
	}
	public String getChartName() {
		return chartName;
	}
	public void setChartName(String chartName) {
		this.chartName = chartName;
	}
	public String getChartXmlFileName() {
		return chartXmlFileName;
	}
	public void setChartXmlFileName(String chartXmlFileName) {
		this.chartXmlFileName = chartXmlFileName;
	}
	public String getDimension() {
		return dimension;
	}
	public void setDimension(String dimension) {
		this.dimension = dimension;
	}
	public String getChartFamily() {
		return chartFamily;
	}
	public void setChartFamily(String chartFamily) {
		this.chartFamily = chartFamily;
	}
	public String getChartCategory() {
		return chartCategory;
	}
	public void setChartCategory(String chartCategory) {
		this.chartCategory = chartCategory;
	}
	public String getDefaultColor() {
		return defaultColor;
	}
	public void setDefaultColor(String defaultColor) {
		this.defaultColor = defaultColor;
	}
	
}
