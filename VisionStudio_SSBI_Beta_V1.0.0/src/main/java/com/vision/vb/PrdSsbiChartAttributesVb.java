package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.vision.util.ValidationUtil;

public class PrdSsbiChartAttributesVb implements Serializable{
	
	private static final long serialVersionUID = -3560810828175889720L;
	
	private String xAxis = "";
	private String yAxis = "";
	private String zAxis = "";
	private String series = "";
	private String colorCode = "";
	private String colorPalette = "";
	private String enableColorPalette = "";
	private String tagName = "";
	private String tagDesc = "";
	private String tagValue = "";
	private String displayType = "";
	private String defaultValue = "";
	private String sequence = "";
	private String showAbsolute = "0";
	private String drillDownKey = "";
	//private String multiColor = "";
	private List<HashMap<String, String>> srcQueryMap = new ArrayList<>();
	private List<PrdSsbiChartAttributesVb> genericAttrLst = new ArrayList<>();
	
	public String getxAxis() {
		return xAxis;
	}
	public void setxAxis(String xAxis) {
		this.xAxis = xAxis;
	}
	public String getyAxis() {
		return yAxis;
	}
	public void setyAxis(String yAxis) {
		this.yAxis = yAxis;
	}
	public String getSeries() {
		return series;
	}
	public void setSeries(String series) {
		this.series = series;
	}
	public String getColorCode() {
		return colorCode;
	}
	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}
	public String getColorPalette() {
		return colorPalette;
	}
	public void setColorPalette(String colorPalette) {
		this.colorPalette = colorPalette;
	}
	
	public String getEnableColorPalette() {
		return ValidationUtil.isValid(enableColorPalette)?enableColorPalette:"N";
	}

	public void setEnableColorPalette(String enableColorPalette) {
		this.enableColorPalette = enableColorPalette;
	}
	public String getTagName() {
		return tagName;
	}
	public void setTagName(String tagName) {
		this.tagName = tagName;
	}
	public String getTagDesc() {
		return tagDesc;
	}
	public void setTagDesc(String tagDesc) {
		this.tagDesc = tagDesc;
	}
	public String getDisplayType() {
		return displayType;
	}
	public void setDisplayType(String displayType) {
		this.displayType = displayType;
	}
	public String getDefaultValue() {
		return defaultValue;
	}
	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}
	public String getSequence() {
		return sequence;
	}
	public void setSequence(String sequence) {
		this.sequence = sequence;
	}
	public List<HashMap<String, String>> getSrcQueryMap() {
		return srcQueryMap;
	}
	public void setSrcQueryMap(List<HashMap<String, String>> srcQueryMap) {
		this.srcQueryMap = srcQueryMap;
	}
	public List<PrdSsbiChartAttributesVb> getGenericAttrLst() {
		return genericAttrLst;
	}
	public void setGenericAttrLst(List<PrdSsbiChartAttributesVb> genericAttrLst) {
		this.genericAttrLst = genericAttrLst;
	}
	public String getTagValue() {
		return tagValue;
	}
	public void setTagValue(String tagValue) {
		this.tagValue = tagValue;
	}
	public String getShowAbsolute() {
		return showAbsolute;
	}
	public void setShowAbsolute(String showAbsolute) {
		this.showAbsolute = showAbsolute;
	}
	public String getzAxis() {
		return zAxis;
	}
	public void setzAxis(String zAxis) {
		this.zAxis = zAxis;
	}
	/*
	 * public String getMultiColor() { return multiColor; } public void
	 * setMultiColor(String multiColor) { this.multiColor = multiColor; }
	 */
	public String getDrillDownKey() {
		return drillDownKey;
	}
	public void setDrillDownKey(String drillDownKey) {
		this.drillDownKey = drillDownKey;
	}
}
