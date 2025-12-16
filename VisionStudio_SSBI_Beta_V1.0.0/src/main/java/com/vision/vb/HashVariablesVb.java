package com.vision.vb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;

public class HashVariablesVb implements Serializable {

	private static final long serialVersionUID = 1L;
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
	
	private String dataFilter1 = "";
	private String dataFilter2 = ""; 
	private String dataFilter3 =  "";
	private String dataFilter4 =  "";
	private String dataFilter5 =  "";
	private String dataFilter6 =  "";
	private String dataFilter7 =  "";
	private String dataFilter8 =  "";
	private String dataFilter9 = "";
	private String dataFilter10 = "";
	
	private String filter1Val = "";
	private String filter2Val = "";
	private String filter3Val = "";
	private String filter4Val = "";
	private String filter5Val = "";
	private String filter6Val = "";
	private String filter7Val = ""; 
	private String filter8Val = "";
	private String filter9Val = "";
	private String filter10Val = "";
	
	private String reportId = "";
	private String queryId = "";
	private int scalingFactor = 0;
	private String filterPosition = "";
	private String sessionId = "";
	private LinkedHashMap<String, String> hashVarXmlMap = null;
	private String dynamicFilters = "";
	private String nextLevelColumnPrecision = "";
	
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
	public String getDynamicFilters() {
		return dynamicFilters;
	}
	public void setDynamicFilters(String dynamicFilters) {
		this.dynamicFilters = dynamicFilters;
	}
	public String getReportId() {
		return reportId;
	}
	public void setReportId(String reportId) {
		this.reportId = reportId;
	}
	public String getQueryId() {
		return queryId;
	}
	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
	public int getScalingFactor() {
		return scalingFactor;
	}
	public void setScalingFactor(int scalingFactor) {
		this.scalingFactor = scalingFactor;
	}
	public String getFilterPosition() {
		return filterPosition;
	}
	public void setFilterPosition(String filterPosition) {
		this.filterPosition = filterPosition;
	}
	public String getSessionId() {
		return sessionId;
	}
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	public String getDataFilter1() {
		return dataFilter1;
	}
	public void setDataFilter1(String dataFilter1) {
		this.dataFilter1 = dataFilter1;
	}
	public String getDataFilter2() {
		return dataFilter2;
	}
	public void setDataFilter2(String dataFilter2) {
		this.dataFilter2 = dataFilter2;
	}
	public String getDataFilter3() {
		return dataFilter3;
	}
	public void setDataFilter3(String dataFilter3) {
		this.dataFilter3 = dataFilter3;
	}
	public String getDataFilter4() {
		return dataFilter4;
	}
	public void setDataFilter4(String dataFilter4) {
		this.dataFilter4 = dataFilter4;
	}
	public String getDataFilter5() {
		return dataFilter5;
	}
	public void setDataFilter5(String dataFilter5) {
		this.dataFilter5 = dataFilter5;
	}
	public String getDataFilter6() {
		return dataFilter6;
	}
	public void setDataFilter6(String dataFilter6) {
		this.dataFilter6 = dataFilter6;
	}
	public String getDataFilter7() {
		return dataFilter7;
	}
	public void setDataFilter7(String dataFilter7) {
		this.dataFilter7 = dataFilter7;
	}
	public String getDataFilter8() {
		return dataFilter8;
	}
	public void setDataFilter8(String dataFilter8) {
		this.dataFilter8 = dataFilter8;
	}
	public String getDataFilter9() {
		return dataFilter9;
	}
	public void setDataFilter9(String dataFilter9) {
		this.dataFilter9 = dataFilter9;
	}
	public String getDataFilter10() {
		return dataFilter10;
	}
	public void setDataFilter10(String dataFilter10) {
		this.dataFilter10 = dataFilter10;
	}
	public String getFilter1Val() {
		return filter1Val;
	}
	public void setFilter1Val(String filter1Val) {
		this.filter1Val = filter1Val;
	}
	public String getFilter2Val() {
		return filter2Val;
	}
	public void setFilter2Val(String filter2Val) {
		this.filter2Val = filter2Val;
	}
	public String getFilter3Val() {
		return filter3Val;
	}
	public void setFilter3Val(String filter3Val) {
		this.filter3Val = filter3Val;
	}
	public String getFilter4Val() {
		return filter4Val;
	}
	public void setFilter4Val(String filter4Val) {
		this.filter4Val = filter4Val;
	}
	public String getFilter5Val() {
		return filter5Val;
	}
	public void setFilter5Val(String filter5Val) {
		this.filter5Val = filter5Val;
	}
	public String getFilter6Val() {
		return filter6Val;
	}
	public void setFilter6Val(String filter6Val) {
		this.filter6Val = filter6Val;
	}
	public String getFilter7Val() {
		return filter7Val;
	}
	public void setFilter7Val(String filter7Val) {
		this.filter7Val = filter7Val;
	}
	public String getFilter8Val() {
		return filter8Val;
	}
	public void setFilter8Val(String filter8Val) {
		this.filter8Val = filter8Val;
	}
	public String getFilter9Val() {
		return filter9Val;
	}
	public void setFilter9Val(String filter9Val) {
		this.filter9Val = filter9Val;
	}
	public String getFilter10Val() {
		return filter10Val;
	}
	public void setFilter10Val(String filter10Val) {
		this.filter10Val = filter10Val;
	}
	public LinkedHashMap<String, String> getHashVarXmlMap() {
		return hashVarXmlMap;
	}
	public void setHashVarXmlMap(LinkedHashMap<String, String> hashVarXmlMap) {
		this.hashVarXmlMap = hashVarXmlMap;
	}
	public String getNextLevelColumnPrecision() {
		return nextLevelColumnPrecision;
	}
	public void setNextLevelColumnPrecision(String nextLevelColumnPrecision) {
		this.nextLevelColumnPrecision = nextLevelColumnPrecision;
	}
	
	
}
