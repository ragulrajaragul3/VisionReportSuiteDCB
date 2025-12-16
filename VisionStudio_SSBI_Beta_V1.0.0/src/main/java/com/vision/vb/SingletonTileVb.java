package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class SingletonTileVb implements Serializable{
	private static final long serialVersionUID = -3560810828175889720L;
	
	private int placeHolder;
	private String sourceCol = "";
	private String dataType = "";
	private String numberFormat = "";
	private String scaling = "";
	private String decimalCount = "";
	private String preCaption = "";
	private String postCaption = "";
	private String toolTip = "";
	private String tileCaption = "";
	private String fontSize = "";
	private String fontColor = "";
	private String fontStyle = "";
	private String colorCode = "";
	private String colorDiff = "";
	private String displayType = "";
	private String formatType = "N";
	private String showAbsolute = "N";
	private List<PrdSsbiConditionalFormatVb> condFormatLst = new ArrayList<>();
	
	public String getTileCaption() {
		return tileCaption;
	}
	public void setTileCaption(String tileCaption) {
		this.tileCaption = tileCaption;
	}
	public String getToolTip() {
		return toolTip;
	}
	public void setToolTip(String toolTip) {
		this.toolTip = toolTip;
	}
	public String getPreCaption() {
		return preCaption;
	}
	public void setPreCaption(String preCaption) {
		this.preCaption = preCaption;
	}
	public String getPostCaption() {
		return postCaption;
	}
	public void setPostCaption(String postCaption) {
		this.postCaption = postCaption;
	}
	public String getPrefix() {
		return prefix;
	}
	public void setPrefix(String prefix) {
		this.prefix = prefix;
	}
	public String getSuffix() {
		return suffix;
	}
	public void setSuffix(String suffix) {
		this.suffix = suffix;
	}
	private String prefix = "";
	private String suffix = "";
	
	public int getPlaceHolder() {
		return placeHolder;
	}
	public void setPlaceHolder(int placeHolder) {
		this.placeHolder = placeHolder;
	}
	public String getSourceCol() {
		return sourceCol;
	}
	public void setSourceCol(String sourceCol) {
		this.sourceCol = sourceCol;
	}
	public String getDataType() {
		return dataType;
	}
	public void setDataType(String dataType) {
		this.dataType = dataType;
	}
	public String getNumberFormat() {
		return numberFormat;
	}
	public void setNumberFormat(String numberFormat) {
		this.numberFormat = numberFormat;
	}
	public String getScaling() {
		return scaling;
	}
	public void setScaling(String scaling) {
		this.scaling = scaling;
	}
	public String getDecimalCount() {
		return decimalCount;
	}
	public void setDecimalCount(String decimalCount) {
		this.decimalCount = decimalCount;
	}
	public String getColorCode() {
		return colorCode;
	}
	public void setColorCode(String colorCode) {
		this.colorCode = colorCode;
	}
	public String getColorDiff() {
		return colorDiff;
	}
	public void setColorDiff(String colorDiff) {
		this.colorDiff = colorDiff;
	}
	public String getDisplayType() {
		return displayType;
	}
	public void setDisplayType(String displayType) {
		this.displayType = displayType;
	}
	public String getFontSize() {
		return fontSize;
	}
	public void setFontSize(String fontSize) {
		this.fontSize = fontSize;
	}
	public String getFontColor() {
		return fontColor;
	}
	public void setFontColor(String fontColor) {
		this.fontColor = fontColor;
	}
	public String getFontStyle() {
		return fontStyle;
	}
	public void setFontStyle(String fontStyle) {
		this.fontStyle = fontStyle;
	}
	public List<PrdSsbiConditionalFormatVb> getCondFormatLst() {
		return condFormatLst;
	}
	public void setCondFormatLst(List<PrdSsbiConditionalFormatVb> condFormatLst) {
		this.condFormatLst = condFormatLst;
	}
	public String getFormatType() {
		return formatType;
	}
	public void setFormatType(String formatType) {
		this.formatType = formatType;
	}
	public String getShowAbsolute() {
		return showAbsolute;
	}
	public void setShowAbsolute(String showAbsolute) {
		this.showAbsolute = showAbsolute;
	}
	
	
}
