package com.vision.util;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.ServletContextAware;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.vision.dao.CommonDao;
import com.vision.exception.ExceptionCode;
import com.vision.vb.PrdSsbiChartAttributesVb;
import com.vision.vb.PrdSsbiChartMasterVb;
import com.vision.vb.ReportStgVb;

import jakarta.servlet.ServletContext;

@Component
public class ChartUtils implements ServletContextAware{
	@Autowired
	CommonDao commonDao;
	@Value("${app.serverType}")
	private String serverType;
	
	private ServletContext servletContext;
	public static Logger logger = LoggerFactory.getLogger(ChartUtils.class);
	public void setServletContext(ServletContext arg0) {
		servletContext = arg0;
	}
	public ExceptionCode updateReturnXmlForSingleRepeatTag(String repeatTagMain, String chartXML, PrdSsbiChartAttributesVb chartAttrVb,  String returnChartXml,StringBuffer dataExistCheck,String chartType,
			String sumLabel,List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal) throws SQLException{
		ExceptionCode exceptionCode = new ExceptionCode();
		Map<String, String> m1 = new HashMap<String, String>();
		try {
			if ("FCMap".equalsIgnoreCase(chartType)) {
				String assetFolderUrl = servletContext.getRealPath("/WEB-INF/classes/chart_xml/country_state.properties");
				BufferedReader in = new BufferedReader(new FileReader(assetFolderUrl));
				String line = "";
				while ((line = in.readLine()) != null) {
					String parts[] = line.split("=");
					m1.put(parts[0], parts[1]);
				}
				in.close();
			}
			Matcher matcherObj = Pattern.compile("\\<" + repeatTagMain + "(.*?)\\<\\/" + repeatTagMain + "\\>", Pattern.DOTALL)
					.matcher(chartXML);
			if (matcherObj.find()) {
				String tagString = "<" + repeatTagMain + matcherObj.group(1) + "</" + repeatTagMain + ">";
				ArrayList<String> patternStrAL = new ArrayList<String>();
				ArrayList<String> patternStrColNameAL = new ArrayList<String>();
				Matcher valColMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#", Pattern.DOTALL).matcher(tagString);

				while (valColMatcher.find()) {
					patternStrAL.add(valColMatcher.group(1));
					patternStrColNameAL.add(
							getColumnName(valColMatcher.group(1), chartAttrVb));
					if (!ValidationUtil.isValid(chartAttrVb.getDrillDownKey())) {
						patternStrColNameAL.remove(chartAttrVb.getDrillDownKey());
					}
				}

				
				StringBuffer formedXmlSB = new StringBuffer();
				int i = 0;
				if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
					for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
						if (patternStrColNameAL.size() == 1) {
							if (dataExistCheck.indexOf("," + jsonDataSet.get(ctr).get(patternStrColNameAL.get(0)) + ",") == -1) {
								String value = String.valueOf( jsonDataSet.get(ctr).get(patternStrColNameAL.get(0)));
								
								if("Y_AXIS".equalsIgnoreCase(patternStrColNameAL.get(0)) && "Y".equalsIgnoreCase(showAbsVal)) {
									value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
								}
								
								formedXmlSB.append(tagString.replaceAll("\\!\\@\\#" + patternStrAL.get(0) + "\\!\\@\\#",
										ValidationUtil.isValid(value) ? value : ""));
								dataExistCheck.append("," + jsonDataSet.get(ctr).get(patternStrColNameAL.get(0)) + ",");
								String newXml = formedXmlSB.toString();
								if (newXml.contains("@#CNT@#")) {
									i = i + 10;
									newXml = newXml.replace("@#CNT@#", Integer.toString(i));
									formedXmlSB = new StringBuffer();
									formedXmlSB.append(newXml);
								}
							}
						} else if (patternStrColNameAL.size() > 1) {
							int arrListIndex = 0;
							String tempTagString = tagString;
							for (String colName : patternStrColNameAL) {
								String value = "";
								try {
									value = String.valueOf(jsonDataSet.get(ctr).get(colName));
									if("Y_AXIS".equalsIgnoreCase(patternStrAL.get(arrListIndex))) {
										if(ValidationUtil.isValid(value) && "Y".equalsIgnoreCase(showAbsVal))
											value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
									}
									if(value.contains("<"))
										value = value.replaceAll("<", "&lt;");
									if(value.contains(">"))
										value = value.replaceAll(">", "&gt;");
									if(ValidationUtil.isValid(value) && value.contains(","))
										value  = value.replaceAll(",", "");
								} catch (Exception e) {
									exceptionCode.setErrorMsg(e.getMessage());
									exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
									if (!ValidationUtil.isValid(exceptionCode.getErrorMsg()))
										exceptionCode.setErrorMsg(e.getMessage());
									return exceptionCode;
								}
								tempTagString = tempTagString.replaceAll(
										"\\!\\@\\#" + patternStrAL.get(arrListIndex) + "\\!\\@\\#",
										ValidationUtil.isValid(value) ? value : "");
								if ("Waterfall2D".equalsIgnoreCase(chartType)) {
									double retVal = 0;
									boolean result = value.matches(".*[a-zA-Z]+.*");
									if (!result)
										retVal = Double.parseDouble(value);
									if (retVal >= 0)
										tempTagString = tempTagString.replaceAll("#COLOR_CODE#", "6baa01");
									else if (retVal < 0)
										tempTagString = tempTagString.replaceAll("#COLOR_CODE#", "CE3132");
									if (ValidationUtil.isValid(sumLabel) && sumLabel.equalsIgnoreCase(value))
										tempTagString = tempTagString.replaceAll("6baa01", "00BCD4");
								}
								if ("FCMap".equalsIgnoreCase(chartType)) {
									if(m1.containsKey(value)) {
										tempTagString = tempTagString.replace(value, m1.get(value));
									}
									
								}
								arrListIndex++;
							}
							formedXmlSB.append(tempTagString);
						}
					}
				}
				/* Update to return XML */
				Matcher returnMatcher = Pattern
						.compile("^(.*?)\\<" + repeatTagMain + "(.*?)\\<\\/" + repeatTagMain + "\\>(.*?)$",
								Pattern.DOTALL)
						.matcher(returnChartXml);
				if (returnMatcher.find()) {
					returnChartXml = returnMatcher.group(1) + formedXmlSB + returnMatcher.group(3);
				}
			}
			if (ValidationUtil.isValid(returnChartXml)) {
				exceptionCode.setResponse(returnChartXml);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("sucessful operation");
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		
		return exceptionCode;
	}
	public ExceptionCode updateReturnXmlForMultipleRepeatTagMultiY_NoSeries(String repeatTagMain, PrdSsbiChartAttributesVb chartAttrVb, String chartXML, StringBuffer dataExistCheck, String returnChartXml,
			List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal) throws SQLException{
		ExceptionCode exceptionCode = new ExceptionCode();
		String[] repeatTagArr = repeatTagMain.split(",");
		try {
			if(repeatTagArr.length==2){
				Matcher matcherObj = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>",Pattern.DOTALL).matcher(chartXML);
				if(matcherObj.find()){
					String fullTagString = "<"+repeatTagArr[0]+matcherObj.group(1)+"</"+repeatTagArr[0]+">";
					String parentTagStr = "";
					String childTagString = "";
					String parentReplaceString = "";
					String childReplaceString = "";
					StringBuffer formedXmlSB = new StringBuffer();
					
					/* Form parent tag String */
					Matcher parentTagMatcher = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\>",Pattern.DOTALL).matcher(fullTagString);
					if(parentTagMatcher.find()){
						parentTagStr = "<"+repeatTagArr[0]+parentTagMatcher.group(1)+">";
					}
					
					
					/* Get exact pattern from parent tag to be replaced with Y_AXIS column name */
					String yAxisColArr[] = chartAttrVb.getyAxis().split(",");
					Matcher replaceMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(parentTagStr);
					if(replaceMatcher.find()){
						parentReplaceString = replaceMatcher.group(1);
					}
					
					/* Form child tag String */
					Matcher matcherChildObj = Pattern.compile("\\<"+repeatTagArr[1]+"(.*?)\\<\\/"+repeatTagArr[1]+"\\>",Pattern.DOTALL).matcher(fullTagString);
					if(matcherChildObj.find()){
						childTagString = "<"+repeatTagArr[1]+matcherChildObj.group(1)+"</"+repeatTagArr[1]+">";
					}
					
					replaceMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(childTagString);
					if(replaceMatcher.find()){
						childReplaceString = replaceMatcher.group(1);
					}
					
					/* For every Y_AXIS column Name from parent tag string [dataset] */
					for(String yCol:yAxisColArr){
						formedXmlSB.append(parentTagStr.replaceAll("\\!\\@\\#"+parentReplaceString+"\\!\\@\\#", yCol));
						
						if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
							for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
								String value = String.valueOf(jsonDataSet.get(ctr).get(yCol)); 
								if("Y_AXIS".equalsIgnoreCase(childReplaceString) && "Y".equalsIgnoreCase(showAbsVal)) {
									value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
								}
								formedXmlSB.append(childTagString.replaceAll("\\!\\@\\#"+childReplaceString+"\\!\\@\\#", value));
							}
						}
						formedXmlSB.append("</"+repeatTagArr[0]+">");
					}
					
			    	/* Update return XML */
			    	Matcher returnMatcher = Pattern.compile("^(.*?)\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>(.*?)$",Pattern.DOTALL).matcher(returnChartXml);
			    	if(returnMatcher.find()){
			    		returnChartXml = returnMatcher.group(1)+formedXmlSB+returnMatcher.group(3);
			    	}
				}
			}
			if(ValidationUtil.isValid(returnChartXml)) {
				exceptionCode.setResponse(returnChartXml);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("sucessful operation");
			}
			return exceptionCode;
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
		
		
	}
	public String getColumnName(String pattern, PrdSsbiChartAttributesVb chartAttrVb){
		switch(pattern){
			case "X_AXIS":
				return chartAttrVb.getxAxis();
			case "Y_AXIS":
				return chartAttrVb.getyAxis();
			case "Z_AXIS":
				return chartAttrVb.getzAxis();
			case "SERIES_AXIS":
				return chartAttrVb.getSeries();
			case "DRILLDOWN_KEY":
				return chartAttrVb.getDrillDownKey();
			default:
				return ".";
		}
	}
	public ExceptionCode updateReturnXmlForSingleRepeatTag_OnlyMeasure(String repeatTagMain, String chartXML, PrdSsbiChartAttributesVb chartAttrVb, String returnChartXml, StringBuffer dataExistCheck,
			List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal) throws SQLException{
		ExceptionCode exceptionCode = new ExceptionCode();
		Matcher matcherObj = Pattern.compile("\\<"+repeatTagMain+"(.*?)\\<\\/"+repeatTagMain+"\\>",Pattern.DOTALL).matcher(chartXML);
		if(matcherObj.find()){
			String tagString = "<"+repeatTagMain+matcherObj.group(1)+"</"+repeatTagMain+">";
			String replaceTagString = "";
			Matcher valColMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(tagString);
			while(valColMatcher.find()){
				replaceTagString = "Y_AXIS".equalsIgnoreCase(valColMatcher.group(1))?replaceTagString:valColMatcher.group(1);
			}
			
			StringBuffer formedXmlSB = new StringBuffer();
			String columnArr[] = chartAttrVb.getyAxis().split(",");
			if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
				for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
					for(String columnName:columnArr){
						String value ="";
						try{
							value = String.valueOf(jsonDataSet.get(ctr).get(columnName));
							if("Y_AXIS".equalsIgnoreCase(replaceTagString)) {
								value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
							}
							if (value.contains("<"))
								value = value.replaceAll("<", "&lt;");
							if (value.contains(">"))
								value = value.replaceAll(">", "&gt;");
							if(ValidationUtil.isValid(value) && value.contains(","))
								value  = value.replaceAll(",", "");
						}catch(Exception e){
							e.printStackTrace();
	    					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	    					exceptionCode.setErrorMsg(e.getMessage());
							return exceptionCode;
						}
						value = tagString.replaceAll("\\!\\@\\#"+replaceTagString+"\\!\\@\\#", columnName).replaceAll("\\!\\@\\#Y_AXIS\\!\\@\\#", ValidationUtil.isValid(value)?value:"");
						if(formedXmlSB.indexOf(value)==-1)
							formedXmlSB.append(value);
					}
				}
			}
	    	/* Update to return XML */
	    	Matcher returnMatcher = Pattern.compile("^(.*?)\\<"+repeatTagMain+"(.*?)\\<\\/"+repeatTagMain+"\\>(.*?)$",Pattern.DOTALL).matcher(returnChartXml);
	    	if(returnMatcher.find()){
	    		returnChartXml = returnMatcher.group(1)+formedXmlSB+returnMatcher.group(3);
	    	}
		}
		if(ValidationUtil.isValid(returnChartXml)) {
			exceptionCode.setResponse(returnChartXml);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}
		return exceptionCode;
	}
	public ExceptionCode updateReturnXmlForMultipleRepeatTagMultiY(String repeatTagMain, PrdSsbiChartAttributesVb chartAttrVb, String chartXML, StringBuffer dataExistCheck,  
			String returnChartXml, List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal) throws SQLException{
		ExceptionCode exceptionCode =new ExceptionCode();
		try {
			String[] repeatTagArr = repeatTagMain.split(",");
			if(repeatTagArr.length==2){
				Matcher matcherObj = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>",Pattern.DOTALL).matcher(chartXML);
				if(matcherObj.find()){
					String fullTagString = "<"+repeatTagArr[0]+matcherObj.group(1)+"</"+repeatTagArr[0]+">";
					String parentTagStr = "";
					String colNameForParent = "";
					Matcher parentTagMatcher = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\>",Pattern.DOTALL).matcher(fullTagString);
					if(parentTagMatcher.find()){
						parentTagStr = "<"+repeatTagArr[0]+parentTagMatcher.group(1)+">";
					}
					Matcher valColMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(parentTagStr);
					if(valColMatcher.find()){
						colNameForParent = getColumnName(valColMatcher.group(1), chartAttrVb);
					}
					StringBuffer formedXmlSB = new StringBuffer();
					if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
						for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
							String value = String.valueOf(jsonDataSet.get(ctr).get(colNameForParent));
							if("Y_AXIS".equalsIgnoreCase(valColMatcher.group(1)) && "Y".equalsIgnoreCase(showAbsVal)) {
								value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
							}
				    		if(dataExistCheck.indexOf(","+value+",")==-1){
				    			formedXmlSB.append(parentTagStr.replaceAll("\\!\\@\\#"+valColMatcher.group(1)+"\\!\\@\\#", ValidationUtil.isValid(value)?value:"" ));
				    			
				    			Matcher matcherChildObj = Pattern.compile("\\<"+repeatTagArr[1]+"(.*?)\\<\\/"+repeatTagArr[1]+"\\>",Pattern.DOTALL).matcher(fullTagString);
								if(matcherChildObj.find()){
									String childTagString = "<"+repeatTagArr[1]+matcherChildObj.group(1)+"</"+repeatTagArr[1]+">";
									
									ArrayList<String> patternStrAL = new ArrayList<String>();
									ArrayList<String> patternStrColNameAL = new ArrayList<String>();
									Matcher valColMatcherChild = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(childTagString);
									
									while(valColMatcherChild.find()){
										patternStrAL.add(valColMatcherChild.group(1));
										patternStrColNameAL.add(getColumnName(valColMatcherChild.group(1),chartAttrVb));
									}
									for(String pattern:patternStrAL){
										for(int ctr1 =0;ctr1 < jsonDataSet.size();ctr1++) {
											if(String.valueOf(jsonDataSet.get(ctr1).get(colNameForParent)).equalsIgnoreCase(String.valueOf(jsonDataSet.get(ctr).get(colNameForParent))) ){
												for(String colName:patternStrColNameAL.get(0).split(",")){
													String valueChild = String.valueOf(jsonDataSet.get(ctr1).get(colName));
													if("Y_AXIS".equalsIgnoreCase(pattern) && "Y".equalsIgnoreCase(showAbsVal)) {
														valueChild = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(valueChild.replaceAll(",", "")),showAbsVal));
													}
													formedXmlSB.append(childTagString.replaceAll("\\!\\@\\#"+pattern+"\\!\\@\\#", ValidationUtil.isValid(valueChild)?valueChild:""));
								    			}
											}
								    	}
									}
								}
								
								formedXmlSB.append("</"+repeatTagArr[0]+">");
					    		dataExistCheck.append(","+value+",");
				    		}
				    	}
					} 
			    	/* Update return XML */
			    	Matcher returnMatcher = Pattern.compile("^(.*?)\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>(.*?)$",Pattern.DOTALL).matcher(returnChartXml);
			    	if(returnMatcher.find()){
			    		returnChartXml = returnMatcher.group(1)+formedXmlSB+returnMatcher.group(3);
			    	}
			    	if(ValidationUtil.isValid(returnChartXml)) {
						exceptionCode.setResponse(returnChartXml);
						exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					}
				}
			}
			return exceptionCode;
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
		
	}
	public ExceptionCode updateReturnXmlForMultipleRepeatTag(String repeatTagMain,PrdSsbiChartAttributesVb chartAttrVb, String chartXML,
			StringBuffer dataExistCheck,String returnChartXml,String chartType,
			List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal) throws SQLException{
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
		String[] repeatTagArr = repeatTagMain.split(",");
		int xCordVal = 0;
		if(repeatTagArr.length==2){
			Matcher matcherObj = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>",Pattern.DOTALL).matcher(chartXML);
			if(matcherObj.find()){
				String fullTagString = "<"+repeatTagArr[0]+matcherObj.group(1)+"</"+repeatTagArr[0]+">";
				String parentTagStr = "";
				String colNameForParent = "";
				Matcher parentTagMatcher = Pattern.compile("\\<"+repeatTagArr[0]+"(.*?)\\>",Pattern.DOTALL).matcher(fullTagString);
				if(parentTagMatcher.find()){
					parentTagStr = "<"+repeatTagArr[0]+parentTagMatcher.group(1)+">";
				}
				Matcher valColMatcher = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(parentTagStr);
				if(valColMatcher.find()){
					colNameForParent = getColumnName(valColMatcher.group(1), chartAttrVb);
				}
				StringBuffer formedXmlSB = new StringBuffer();
				if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
					for(int ctr =0; ctr < jsonDataSet.size(); ctr++) {
						xCordVal = 0;
						String value = String.valueOf(jsonDataSet.get(ctr).get(colNameForParent));
						if (value.contains("<"))
							value = value.replaceAll("<", "&lt;");
						if (value.contains(">"))
							value = value.replaceAll(">", "&gt;");
			    		if(ValidationUtil.isValid(colNameForParent) && dataExistCheck.indexOf(","+value+",")==-1){
			    			if("Y_AXIS".equalsIgnoreCase(valColMatcher.group(1)) && "Y".equalsIgnoreCase(showAbsVal)) {
								value = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(value.replaceAll(",", "")),showAbsVal));
							}
			    			formedXmlSB.append(parentTagStr.replaceAll("\\!\\@\\#"+valColMatcher.group(1)+"\\!\\@\\#", ValidationUtil.isValid(value)?value:"" ));
			    			
			    			Matcher matcherChildObj = Pattern.compile("\\<"+repeatTagArr[1]+"(.*?)\\<\\/"+repeatTagArr[1]+"\\>",Pattern.DOTALL).matcher(fullTagString);
							if(matcherChildObj.find()){
								String childTagString = "<"+repeatTagArr[1]+matcherChildObj.group(1)+"</"+repeatTagArr[1]+">";
								
								ArrayList<String> patternStrAL = new ArrayList<String>();
								ArrayList<String> patternStrColNameAL = new ArrayList<String>();
								Matcher valColMatcherChild = Pattern.compile("\\!\\@\\#(.*?)\\!\\@\\#",Pattern.DOTALL).matcher(childTagString);
								while (valColMatcherChild.find()) {
									patternStrAL.add(valColMatcherChild.group(1));
									patternStrColNameAL.add(getColumnName(valColMatcherChild.group(1), chartAttrVb));
									if (!ValidationUtil.isValid(chartAttrVb.getDrillDownKey())) {
										patternStrColNameAL.remove(chartAttrVb.getDrillDownKey());
									}
								}
								for(int ctr1 =0; ctr1 < jsonDataSet.size(); ctr1++) {
									String tempTagString = childTagString;
									if(String.valueOf(jsonDataSet.get(ctr1).get(colNameForParent)).equalsIgnoreCase(String.valueOf(jsonDataSet.get(ctr).get(colNameForParent))) ){
										xCordVal = xCordVal+10;
										int arrListIndex = 0;
										for(String colName:patternStrColNameAL){
											String valueChild = String.valueOf(jsonDataSet.get(ctr1).get(colName));
											if("Y_AXIS".equalsIgnoreCase(valColMatcher.group(1)) && "Y".equalsIgnoreCase(showAbsVal)) {
												valueChild = String.valueOf(ValidationUtil.absoluteValue(Double.parseDouble(valueChild.replaceAll(",", "")),showAbsVal));
											}
											if (value.contains("<"))
												value = value.replaceAll("<", "&lt;");
											if (value.contains(">"))
												value = value.replaceAll(">", "&gt;");
						    				tempTagString = tempTagString.replaceAll("\\!\\@\\#"+patternStrAL.get(arrListIndex)+"\\!\\@\\#", ValidationUtil.isValid(valueChild)?valueChild:"");
						    				if(tempTagString.contains("@#CNT@#")) {
						    					tempTagString = tempTagString.replace("@#CNT@#", Integer.toString(xCordVal));
						    				}
						    				arrListIndex++;
						    			}
										formedXmlSB.append(tempTagString);
									}
						    	}
							}
							
							formedXmlSB.append("</"+repeatTagArr[0]+">");
				    		dataExistCheck.append(","+value+",");
			    		}
			    	}
				}
		    	/* Update return XML */
		    	Matcher returnMatcher = Pattern.compile("^(.*?)\\<"+repeatTagArr[0]+"(.*?)\\<\\/"+repeatTagArr[0]+"\\>(.*?)$",Pattern.DOTALL).matcher(returnChartXml);
		    	if(returnMatcher.find()){
		    		returnChartXml = returnMatcher.group(1)+formedXmlSB+returnMatcher.group(3);
		    	}
		    	if(chartType.equalsIgnoreCase("MSCombiDY2D") || chartType.equalsIgnoreCase("MSCombi2D") || chartType.equalsIgnoreCase("stackedarea2dlinedy")) {
    			    Pattern pattern3 = Pattern.compile("<dataset.*?(?=</dataset>)");
		    		Matcher countEmailMatcher = pattern3.matcher(returnChartXml);
		    		int count = 0;
		    		while (countEmailMatcher.find()) {
		    		    count++;
		    		}
    			    Matcher matcher3 = pattern3.matcher(returnChartXml);
    			    String s = null;
    			    String original ="";
    			    int f=0;
    			    while (matcher3.find()) {
    			        s = matcher3.group();
    			        original =matcher3.group();
    			        f++;
    			        if(f == count) {
    			        	if(chartType.equalsIgnoreCase("MSCombi2D") || chartType.equalsIgnoreCase("MSCombiDY2D")) {
    			        		s =s.replaceAll( "<dataset ", "<dataset renderas='line' ");	
        			        	s =s.replaceAll( "!@#SHOW_VALUE!@#", "0");	
    			        	}else if(chartType.equalsIgnoreCase("stackedarea2dlinedy")) {
    			        		s =s.replaceAll( "<dataset ", "<dataset renderas='line' showanchors=\"1\" parentyaxis=\"S\" showvalues=\"0\" ");	
    			        	}
    			        	s =s.replaceAll( "!@#SHOW_VALUE!@#", "0");
        			        returnChartXml =returnChartXml.replaceAll(original, s);
    			        }else if(f == count-1  && (chartType.equalsIgnoreCase("MSCombiDY2D") || chartType.equalsIgnoreCase("MSCombi2D") )) {
    			        	s =s.replaceAll( "<dataset ", "<dataset #AREA_COMBI# ");
							s =s.replaceAll( "!@#SHOW_VALUE!@#", "0");	
        			        returnChartXml =returnChartXml.replaceAll(original, s);
    			        }else {
    			         	s =s.replaceAll( "!@#SHOW_VALUE!@#", "1");
        			        returnChartXml =returnChartXml.replaceAll(original, s);
    			        }
    			    } 
    			}
			}
		}
		if(ValidationUtil.isValid(returnChartXml)) {
			exceptionCode.setResponse(returnChartXml);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setErrorMsg("sucessful operation");
		}
		return exceptionCode;
		}catch(Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
	}
	public List<String> returnColorListBasedOnColorCount(int colorCount,String singleColor){
		Color randomColor = null;
		List<String> colorList = new ArrayList<String>();
		final int maxLimit = 255;
		colorList.add(singleColor);
		int difference = calculateDifferenceCountBase(colorCount);
		int breakMark = difference;
		if("ff0000".equalsIgnoreCase(singleColor)){
			do{
				randomColor = new Color(maxLimit, breakMark, breakMark);
				colorList.add(CommonUtils.rgb2Hex(randomColor));
				breakMark+=difference;
			}while(breakMark<maxLimit);
		}else if("00ff00".equalsIgnoreCase(singleColor)){
			do{
				randomColor = new Color(breakMark, maxLimit, breakMark);
				colorList.add(CommonUtils.rgb2Hex(randomColor));
				breakMark+=difference;
			}while(breakMark<maxLimit);
		}else if("0000ff".equalsIgnoreCase(singleColor)){
			do{
				randomColor = new Color(breakMark, breakMark, maxLimit);
				colorList.add(CommonUtils.rgb2Hex(randomColor));
				breakMark+=difference;
			}while(breakMark<maxLimit);
		}else{
			colorList = new ArrayList<String>();
			colorList.add("000000");
			do{
				randomColor = new Color(breakMark, breakMark, breakMark);
				colorList.add(CommonUtils.rgb2Hex(randomColor));
				breakMark+=difference;
			}while(breakMark<maxLimit);
		}
		return colorList;
	}
	public  int calculateDifferenceCountBase(int count){
		if(count<5)return 50; if(count<10)return 25; if(count<12)return 20; if(count<15)return 15;
		if(count<25)return 10; if(count<50)return 5; if(count<85)return 3; if(count<125)return 2;
		return  1;
	}
	public ExceptionCode getChartXML(String chartXmlFileName,String chartXml,PrdSsbiChartAttributesVb chartAttrVb,
			String widgetTheme,List<LinkedHashMap<Object,Object>> jsonDataSet,String tabThemeColors) {
		ExceptionCode exceptionCode = new ExceptionCode();
		boolean multiY_NoSeries = false;
		boolean onlyX_NoSeries = false;
		boolean onlyY_onlyMeasure = false;
		boolean onlyY_WithSeries = false;
		
		String enableAreaCombi = CommonUtils.getXmlTagValue(chartXml, "ENABLE_AREA_COMBI");
		String sumLabel = CommonUtils.getXmlTagValue(chartXml,"sumlabel");
		String genricChartProperties = CommonUtils.getXmlTagValue(chartXml,"GenericAttributes");
		String showAbsVal = "N";
		if("1".equalsIgnoreCase(CommonUtils.getXmlTagValue(genricChartProperties, "SHOWABSOLUTE")))
			showAbsVal = "Y";
		
		String selectedTheme = this.getSelectedTheme(chartAttrVb,tabThemeColors,widgetTheme);
		
		String[] selectedThemeArr = selectedTheme.split(","); 
		if(!ValidationUtil.isValid(chartAttrVb.getColorCode()))
			chartAttrVb.setColorCode(selectedThemeArr[0]); 
		
		try {
			if (ValidationUtil.isValid(chartAttrVb.getxAxis()) && !ValidationUtil.isValid(chartAttrVb.getyAxis())
					&& !ValidationUtil.isValid(chartAttrVb.getSeries()))
				onlyX_NoSeries = true;
			else if (ValidationUtil.isValid(chartAttrVb.getxAxis()) && ValidationUtil.isValid(chartAttrVb.getyAxis()) && chartAttrVb.getyAxis().indexOf(",") != -1
					&& !ValidationUtil.isValid(chartAttrVb.getSeries()))
				multiY_NoSeries = true;
			else if (!ValidationUtil.isValid(chartAttrVb.getxAxis()) && ValidationUtil.isValid(chartAttrVb.getyAxis())
					&& chartAttrVb.getyAxis().indexOf(",") != -1 && !ValidationUtil.isValid(chartAttrVb.getSeries()))
				onlyY_onlyMeasure = true;
			else if (!ValidationUtil.isValid(chartAttrVb.getxAxis()) && ValidationUtil.isValid(chartAttrVb.getyAxis())
					&& chartAttrVb.getyAxis().indexOf(",") != -1 && ValidationUtil.isValid(chartAttrVb.getSeries()))
				onlyY_WithSeries = true;
			String chartXmlPath = servletContext.getRealPath("/WEB-INF/classes/chart_xml/");
			if("JBOSS".equalsIgnoreCase(serverType))
				chartXmlPath = commonDao.findVisionVariableValue("PRD_CHARTXML_PATH");
			String chartXML="";
			if(!ValidationUtil.isValid(chartXmlPath)) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Chart Xml Path not maintained in Vision_Variables[PRD_CHARTXML_PATH]");
				return exceptionCode;
			}
			if(chartXmlFileName.contains("FCMap"))
				chartXmlFileName = "FCMap";
			
			File file = new File(chartXmlPath+chartXmlFileName+".xml");
			if(!file.exists()) {
	        	exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(chartXmlPath+chartXmlFileName+ ".xml file not found!!");
				return exceptionCode;
		    }
			BufferedReader br = new BufferedReader(new FileReader(chartXmlPath+chartXmlFileName+".xml"));
			StringBuilder chartXmlB = new StringBuilder();
	        String line = br.readLine();
	        while (line != null) {
	        	chartXmlB.append(line);
	        	chartXmlB.append("\n");
	            line = br.readLine();
	        }
	        br.close();
	        String chartMataDataXml = chartXmlB.toString();
			List<String> repeatTagList = new ArrayList<String>();
			Matcher matcherObj = Pattern.compile("\\<REPEATING_TAG\\>(.*?)\\<\\/REPEATING_TAG\\>", Pattern.DOTALL)
					.matcher(chartMataDataXml);
			while (matcherObj.find()) {
				String repeatTags = matcherObj.group(1).replaceAll("\n", "").replaceAll("\r", "")
						.replaceAll("\\s+", " ").trim();
				repeatTagList.add(repeatTags);
			}
			matcherObj = Pattern.compile("\\<chart(.*?)\\<\\/chart\\>", Pattern.DOTALL).matcher(chartMataDataXml);
			if (matcherObj.find()) {
	    		String tempChartXml = matcherObj.group(1);
	    		String postChartXml = tempChartXml.substring(tempChartXml.indexOf('>'),tempChartXml.length());
	    		tempChartXml = tempChartXml.substring(0, tempChartXml.indexOf('>'));
	    		if(ValidationUtil.isValid(genricChartProperties)){
		    		Matcher attributeMatcherObj = Pattern.compile("</(.*?)>",Pattern.DOTALL).matcher(genricChartProperties);
					while(attributeMatcherObj.find()){
						if(tempChartXml.indexOf(" "+attributeMatcherObj.group(1))==-1)
							if("exportFileName".equalsIgnoreCase(attributeMatcherObj.group(1))){
								String value = CommonUtils.getXmlTagValue(genricChartProperties, attributeMatcherObj.group(1));
								if(!ValidationUtil.isValid(value)){
									value = ValidationUtil.isValid(CommonUtils.getXmlTagValue(genricChartProperties, "caption"))
													? CommonUtils.getXmlTagValue(genricChartProperties,"caption")
													: ValidationUtil.isValid(CommonUtils.getXmlTagValue(genricChartProperties, "subcaption"))
																	? CommonUtils.getXmlTagValue(genricChartProperties, "subcaption")
																	: "VisionCharts";
								}
								tempChartXml = tempChartXml + " exportFileName=\"" + value + "\"";
							}else
								tempChartXml = tempChartXml + " " + attributeMatcherObj.group(1) + "=\"" +CommonUtils.getXmlTagValue(genricChartProperties, attributeMatcherObj.group(1)) + "\"";
					}
	    		}
				tempChartXml = tempChartXml + postChartXml;
	    		
	    		chartXML = "<chart"+tempChartXml+"</chart>";
	    	}
			String returnChartXml = chartXML;
			if (ValidationUtil.isValid(chartXML)) {
				if("Sankey".equalsIgnoreCase(chartXmlFileName)) {
					exceptionCode  =updateReturnXmlForSankeyChart( chartXml,returnChartXml, repeatTagList,jsonDataSet);
					if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION)
						returnChartXml = (String) exceptionCode.getResponse();
					else
						return exceptionCode;
				} else if("AngularGauge".equalsIgnoreCase(chartXmlFileName)) {
						exceptionCode  =updateReturnXmlForGaugeAndWidgets(chartXML,chartAttrVb,returnChartXml,jsonDataSet,showAbsVal);
						if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION)
								returnChartXml = (String) exceptionCode.getResponse();
							else
								return exceptionCode;
					}else if("HLinearGauge".equalsIgnoreCase(chartXmlFileName)) {
						exceptionCode  = getWidgetGrowthRatios(chartXML, chartAttrVb, returnChartXml,jsonDataSet,showAbsVal);
						if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION)
								returnChartXml = (String) exceptionCode.getResponse();
							else
								return exceptionCode;
					}else {
						for (String repeatTagMain : repeatTagList) {
							StringBuffer dataExistCheck = new StringBuffer();
							if (onlyX_NoSeries && repeatTagList.size() == 1) {
								exceptionCode = updateReturnXmlForSingleRepeatTag(repeatTagMain, chartXML, chartAttrVb, returnChartXml, dataExistCheck,chartXmlFileName,"",jsonDataSet,showAbsVal);
							} else if (multiY_NoSeries && repeatTagList.size() == 2) {
								if (repeatTagMain.indexOf(",") == -1) {
									exceptionCode = updateReturnXmlForSingleRepeatTag(repeatTagMain, chartXML, chartAttrVb, returnChartXml, dataExistCheck,chartXmlFileName,"",jsonDataSet,showAbsVal);
								} else {
									exceptionCode = updateReturnXmlForMultipleRepeatTagMultiY_NoSeries(repeatTagMain, chartAttrVb, chartXML, dataExistCheck, returnChartXml,jsonDataSet,showAbsVal);
								}
							} else if (onlyY_onlyMeasure) {
								exceptionCode = updateReturnXmlForSingleRepeatTag_OnlyMeasure(repeatTagMain, chartXML,chartAttrVb,returnChartXml, dataExistCheck,jsonDataSet,showAbsVal);
							} else if (onlyY_WithSeries) {
								if (repeatTagMain.indexOf(",") == -1) {
									exceptionCode = updateReturnXmlForSingleRepeatTag_OnlyMeasure(repeatTagMain, chartXML,chartAttrVb, returnChartXml, dataExistCheck,jsonDataSet,showAbsVal);
								} else {
									exceptionCode = updateReturnXmlForMultipleRepeatTagMultiY(repeatTagMain, chartAttrVb, chartXML, dataExistCheck,returnChartXml,jsonDataSet,showAbsVal);
								}
							} else {
								if (repeatTagMain.indexOf(",") == -1) {
									exceptionCode = updateReturnXmlForSingleRepeatTag(repeatTagMain, chartXML, chartAttrVb, returnChartXml, dataExistCheck,chartXmlFileName,sumLabel,jsonDataSet,showAbsVal);
									
								} else {
									exceptionCode = updateReturnXmlForMultipleRepeatTag(repeatTagMain, chartAttrVb, chartXML, dataExistCheck,returnChartXml,chartXmlFileName,jsonDataSet,showAbsVal);
								}
							}
							if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION)
								returnChartXml = (String) exceptionCode.getResponse();
							else
								return exceptionCode;
							
						}
					}
			}
			
			if(chartXmlFileName.contains("FCMap") || chartXmlFileName.contains("HeatMap")) {
				List<Double> valueslst = new ArrayList();
				if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
					for(int ctr =0; ctr < jsonDataSet.size(); ctr++) {
						valueslst.add(Double.parseDouble((String) jsonDataSet.get(ctr).get(chartAttrVb.getyAxis())));
					}
				}
				Double minval =(Double) valueslst.stream()
							.min(Double::compare).get();
				
				Double maxval =(Double) valueslst.stream()
						.max(Double::compare).get();
				
				Double avgVal = maxval/2;
				
				returnChartXml = returnChartXml.replaceAll("!@#MIN!@#", ""+minval);
				returnChartXml = returnChartXml.replaceAll("!@#MAX!@#", ""+maxval);
				returnChartXml = returnChartXml.replaceAll("!@#AVG!@#", ""+avgVal);
				returnChartXml = returnChartXml.replaceAll("></set>", " />");
				String colorPalette[] = selectedTheme.split(",");
				for(int ctr = 1;ctr <= colorPalette.length;ctr++) {
					if(returnChartXml.contains("!@#COLOR_CODE_"+ctr+"!@#")) {
						returnChartXml = returnChartXml.replaceAll("!@#COLOR_CODE_"+ctr+"!@#", colorPalette[ctr-1]);
					}else {
						break;
					}
				}
			}
				
			if (ValidationUtil.isValid(returnChartXml)) {
				returnChartXml = returnChartXml.replaceAll("\n", "").replaceAll("\r", "").replaceAll("\\s+", " ");
			}
			List<String> colorAL = new ArrayList<String>();
			String systemPalette = "426FC0,59B697,F57E56,FFD700,DE7CB6,F8BB00,2B9C2B,ba40c3,b95c65,bac883,b96f13,bb5509,b9e5bb,bae653,ba36a1,ba5e94,bb425b,b965ef,ba8e7a,baddc8,b9048c,ba7242,b948b7,bafa01,ba989d,baf076,bb9a35,baca1b,b9abb3,baac4b,ba06bb,b9a090,bb69b6,babff7,b98b4b,bbde60,b9d10e,b90d17,ba7bcc,b9be61,b9789d,b92ae7,bb7c64,b9efde,b9ee47,ba8f12,b9215c,bab5d5,ba671f,b9b43e,baa228,b99706,b93e95,ba0524,ba494f,bb8687,b9bdc9,b86359,ba1a69,ba4be6,b94720,b9da99,bbade1,b98de2,ba0eae,b920c4,bb11dd,ba23f3,bb248b,ba0f46,b9966e,bae7ea,b982c0,b8a884,bad3a5,b902f4,bac18f,b9a91c,ba85ef,bab66d,ba2c7f,ba53d9,ba5471,bb3739,ba5dfc,b9c7eb,b96687,b9350a,bad43d,bbfc30,b97935,b93372,ba3f2d,ba2d17,baa3bf,bbcbb2,ba18d1,bafb98,b95143,ba8458,b9dc31,b9173a,b8edaf,ba70aa,b81f2d,bbf20e";
			if (ValidationUtil.isValid(selectedTheme)) {
				systemPalette = selectedTheme;
			}
			String color[] = systemPalette.split(",");
			//colorAL = Arrays.asList(color[1].split(","));
			if (ValidationUtil.isValid(chartAttrVb.getEnableColorPalette()) && "Y".equalsIgnoreCase(chartAttrVb.getEnableColorPalette())) {
				int colorReplaceIndex = 0;
				matcherObj = Pattern.compile("\\#COLOR\\_CODE\\#", Pattern.DOTALL).matcher(returnChartXml);
				while (matcherObj.find()) {
					colorReplaceIndex++;
				}
				String singleColor = "ba40c3";
				colorAL = returnColorListBasedOnColorCount(colorReplaceIndex, singleColor);
				colorReplaceIndex = 0;
				matcherObj = Pattern.compile("\\#COLOR\\_CODE\\#", Pattern.DOTALL).matcher(returnChartXml);
				while (matcherObj.find()) {
					try {
						if(colorReplaceIndex < colorAL.size()) {
							returnChartXml = returnChartXml.replaceFirst("\\#COLOR\\_CODE\\#", color[colorReplaceIndex]);
						}
					} catch (Exception e) {
						colorReplaceIndex = 0;
						returnChartXml = returnChartXml.replaceFirst("\\#COLOR\\_CODE\\#", color[colorReplaceIndex]);
					}
					colorReplaceIndex++; 
				}
			} else {
				matcherObj = Pattern.compile("\\#COLOR\\_CODE\\#", Pattern.DOTALL).matcher(returnChartXml);
				while (matcherObj.find()) {
					try {
						returnChartXml = returnChartXml.replaceFirst("\\#COLOR\\_CODE\\#",
								ValidationUtil.isValid(chartAttrVb.getColorCode()) ? chartAttrVb.getColorCode() : color[0]);
					} catch (Exception e) {
						returnChartXml = returnChartXml.replaceFirst("\\#COLOR\\_CODE\\#",
								ValidationUtil.isValid(chartAttrVb.getColorCode()) ? chartAttrVb.getColorCode() : color[0]);
					}
				}
			}
			if(ValidationUtil.isValid(enableAreaCombi) && "Y".equals(enableAreaCombi)) {
				returnChartXml = returnChartXml.replaceAll("\\#AREA\\_COMBI\\#","renderas ='Area'");
			}else{
				returnChartXml = returnChartXml.replaceAll("\\#AREA\\_COMBI\\#"," ");
			}
			String temp = "ddkey=";
			String temp1 = "!@#DRILLDOWN_KEY!@#";
			temp = temp+"\""+temp1+"\"";
			if(returnChartXml.contains(temp))
				returnChartXml=returnChartXml.replaceAll(temp, "");
			if(chartXmlFileName.equals("SparkLine")) {
				returnChartXml ="<chart caption=\"Stock Price\" subcaption=\"Last month\" numberprefix=\"$\" canvasleftmargin=\"145\" charttopmargin=\"10\" chartrightmargin=\"10\" theme=\"fusion\"><dataset><data value=\"38.42\" ></data><data value=\"41.43\" ></data> <data value=\"34.78\" ></data></dataset></chart>";
				
			}
			if(ValidationUtil.isValid(returnChartXml)) {
				exceptionCode.setResponse(returnChartXml);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				return exceptionCode;
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("error while getting chartxml");
				return exceptionCode;
			}
		}catch(Exception e) {
			e.printStackTrace();
			logger.error("Exception while getting the Chart xml");
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
	}
	public ExceptionCode updateReturnXmlForGaugeAndWidgets(String chartXML, PrdSsbiChartAttributesVb chartAttrVb, String returnChartXml,
			List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsolute) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			long xAxisColVal = 0;
			long yAxisColVal = 0;
			long endValue = 0;
			long divisionVal = 0;
			if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
				for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
					xAxisColVal = Long.parseLong((String) jsonDataSet.get(ctr).get(chartAttrVb.getxAxis()));
					yAxisColVal = Long.parseLong((String) jsonDataSet.get(ctr).get(chartAttrVb.getyAxis()));
					//xAxisColVal = (long) (jsonDataSet.get(ctr).get(chartAttrVb.getxAxis()));
					//yAxisColVal = (long) (jsonDataSet.get(ctr).get(chartAttrVb.getyAxis()));
				}
			} 
			if(yAxisColVal > xAxisColVal) {
				endValue = yAxisColVal+(yAxisColVal*25/100);
				divisionVal = yAxisColVal;
			}
			else {
				endValue = xAxisColVal+(xAxisColVal*25/100);
				divisionVal = xAxisColVal;
			}
			
			long divVal = divisionVal/3;
			int range[]= new int[3];
			int value1 = 0;
			chartXML = chartXML.replaceAll("!@#TREND_LINE!@#", ""+yAxisColVal);
			chartXML = chartXML.replaceAll("!@#METER_VALUE!@#", ""+xAxisColVal);
			chartXML = chartXML.replaceAll("!@#END_VALUE!@#", ""+endValue);
			for(int i =0;i < 3;i++) {
				chartXML = chartXML.replaceAll("!@#R_VALUE_"+(i+1)+"!@#", ""+value1);
				range[i] = value1;
				value1 = value1+(int)divVal;
			}
			String prefix = "";
			Double trendVal = (double) yAxisColVal;
			if(trendVal > 1000000000) {
				trendVal = (double) (trendVal/1000000000);
				prefix = " B";
			}else if(trendVal > 1000000) {
				trendVal = (double) trendVal/1000000;
				prefix = " M";
			}else if(trendVal > 10000) {
				trendVal = (double) trendVal/1000;
				prefix = " K";
			}
			trendVal = ValidationUtil.absoluteValue(trendVal,showAbsolute);
			BigDecimal a = new BigDecimal(trendVal);
			BigDecimal roundOffTrendVal = a.setScale(2, BigDecimal.ROUND_HALF_EVEN);
			
			chartXML = chartXML.replaceAll("!@#TREND_VALUE!@#", ""+roundOffTrendVal+prefix);
			returnChartXml = chartXML;
			if (ValidationUtil.isValid(returnChartXml)) {
				returnChartXml = CommonUtils.replaceTagValues(returnChartXml);
			}
			exceptionCode.setResponse(returnChartXml);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}
		catch(Exception e) {
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		}
		return exceptionCode;
	}
	private static String transformDOMtoString(org.w3c.dom.Document document) throws TransformerException{
		DOMSource source = new DOMSource(document);
		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();
		StringWriter sw = new StringWriter();
		StreamResult result = new StreamResult(sw);
		transformer.transform(source, result);
		String output = sw.toString().replaceAll("\"", "'");
		output = output.replace("<?xml version='1.0' encoding='UTF-8' standalone='no'?>", "");
		return output;
	}
	
	public static String createReturnAssetRatioWidgetChartData(List<ReportStgVb> result,String minRange,String maxRange,String ratio,String Rev,String margin) throws ParserConfigurationException, TransformerException {
		
		/*if(result == null || result.size() <= 0 || reportsWriterVb==null){
			return "";
		}*/
		
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		org.w3c.dom.Document document = db.newDocument();
		org.w3c.dom.Element rootElement = document.createElement("chart");
		document.appendChild(rootElement);
		//rootElement.setAttribute("caption", reportsWriterVb.getReportTitle());
		
		org.w3c.dom.Element styles = document.createElement("styles"); 	
		org.w3c.dom.Element definition = document.createElement("definition");
		org.w3c.dom.Element style = document.createElement("style");
		style.setAttribute("name", "myCaptionFont");
		style.setAttribute("type", "font");
		style.setAttribute("font", "Arial");
		style.setAttribute("size", "10");
		style.setAttribute("bold", "1");
		style.setAttribute("color", "000000");
		style.setAttribute("showToolTip", "1");

		definition.appendChild(style);
		org.w3c.dom.Element application = document.createElement("application");
		org.w3c.dom.Element apply = document.createElement("apply");
		apply.setAttribute("toObject", "Caption");
		apply.setAttribute("styles", "myCaptionFont");
		application.appendChild(apply);
		styles.appendChild(definition);
		styles.appendChild(application);
		rootElement.appendChild(styles);
		
		rootElement.setAttribute("manageResize","1");
		//rootElement.setAttribute("paletteColors", colorPallet1);
		rootElement.setAttribute("bgcolor", "FFFFFF");
		rootElement.setAttribute("origW","420");
		rootElement.setAttribute("origH","90");
		rootElement.setAttribute("numberSuffix","%");
		rootElement.setAttribute("showBorder","0");
		rootElement.setAttribute("bgColor","FFFFFF");
		rootElement.setAttribute("ticksBelowGauge","1");
		rootElement.setAttribute("valuePadding","0");
		rootElement.setAttribute("showToolTip", "1");

		rootElement.setAttribute("gaugeFillMix","");
		rootElement.setAttribute("showGaugeBorder","0");
		rootElement.setAttribute("pointerOnTop","0");
		rootElement.setAttribute("pointerRadius","5");
		rootElement.setAttribute("pointerBorderColor","000000");
		rootElement.setAttribute("pointerBgColor","000000");
		rootElement.setAttribute("annRenderDelay","0");
		rootElement.setAttribute("showShadow","0");
		rootElement.setAttribute("minorTMNumber","0");
		rootElement.setAttribute("baseFontColor","000000");
		rootElement.setAttribute("animation","0");
		
		org.w3c.dom.Element categ = document.createElement("annotations");

		//rootElement.setAttribute("yAxisName",resultCatagory);

		for(ReportStgVb vObject: result){
			
			rootElement.setAttribute("lowerLimit",minRange);
			rootElement.setAttribute("upperLimit",maxRange);
		
			
			org.w3c.dom.Element colorRange = document.createElement("colorRange");
			org.w3c.dom.Element color = document.createElement("color");
			color.setAttribute("minValue","0");
			color.setAttribute("maxValue","100");
			color.setAttribute("alpha", "0");
			colorRange.appendChild(color);
			rootElement.appendChild(colorRange);

			org.w3c.dom.Element pointers = document.createElement("pointers");
			org.w3c.dom.Element pointer = document.createElement("pointer");
			pointer.setAttribute("value",ratio.trim());
			pointers.appendChild(pointer);
			rootElement.appendChild(pointers);
			org.w3c.dom.Element categories = document.createElement("annotationGroup");
			org.w3c.dom.Element categories1 = document.createElement("annotation");
			categories.setAttribute("showBelow","0");
			categories.setAttribute("x", "210");
			categories.setAttribute("y", "-765");
			categories1.setAttribute("type", "circle");
			categories1.setAttribute("radius", "800");
			categories1.setAttribute("color", "FFFFFF");
			categories.appendChild(categories1);
			categ.appendChild(categories);
				
			org.w3c.dom.Element categories21 = document.createElement("annotationGroup");
			org.w3c.dom.Element categories2 = document.createElement("annotation");
			categories21.setAttribute("showBelow","1");
			categories2.setAttribute("type", "rectangle");
			categories2.setAttribute("x", "$gaugeStartX");
			categories2.setAttribute("y", "$gaugeStartY");
			categories2.setAttribute("toX", "$gaugeEndX");
			categories2.setAttribute("toY", "$gaugeEndY");
			if("margin".equalsIgnoreCase(margin)){
				categories2.setAttribute("fillColor", "E00000,FCEF27,678000");
			}else{
				if(Rev==""){
					categories2.setAttribute("fillColor", "678000,FCEF27,E00000");
				}else{
					categories2.setAttribute("fillColor", "E00000,FCEF27,678000");
				}

			}
			categories21.appendChild(categories2);
			categ.appendChild(categories21);

			org.w3c.dom.Element categories31 = document.createElement("annotationGroup");
			org.w3c.dom.Element categories3 = document.createElement("annotation");
			org.w3c.dom.Element categories4 = document.createElement("annotation");
			
			categories31.setAttribute("showBelow","0");
			categories3.setAttribute("type", "text");
			categories3.setAttribute("x", "$gaugeStartX+25");
			categories3.setAttribute("y", "40");
			categories3.setAttribute("size", "10");
			categories3.setAttribute("color", "FFFFFF");
			categories3.setAttribute("bold", "1");
			if("margin".equalsIgnoreCase(margin)){
				categories3.setAttribute("label", "Bad");
			}else{
				String disp="Bad";
				if(Rev==""){
					disp="Good";
				}
				categories3.setAttribute("label", disp);
			}
			categories4.setAttribute("type", "text");
			categories4.setAttribute("x", "$gaugeEndX-25");
			categories4.setAttribute("y", "40");
			categories4.setAttribute("size", "10");
			categories4.setAttribute("color", "FFFFFF");
			categories4.setAttribute("bold", "1");
			if("margin".equalsIgnoreCase(margin)){
				categories4.setAttribute("label", "Good");
			}else{
				String disp1="Good";
				if(Rev==""){
					disp1="Bad";
				}
				categories4.setAttribute("label", disp1);
			}
		
			categories31.appendChild(categories3);
			categories31.appendChild(categories4);
			categ.appendChild(categories31);
			
			rootElement.appendChild(categ);

		}
		return transformDOMtoString(document);
	}
	public ExceptionCode getWidgetGrowthRatios(String chartXML, PrdSsbiChartAttributesVb chartAttrVb, String returnChartXml, 
			List<LinkedHashMap<Object,Object>> jsonDataSet,String showAbsVal){
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String chartData = "";
			int minVal = 0;
			int maxVal = 0;
			float ratio = 0;
			String margin = "";
			StringBuffer resChartData = new StringBuffer();
			int i = 1;
			if(jsonDataSet != null && !jsonDataSet.isEmpty()) {
				for(int ctr =0;ctr < jsonDataSet.size();ctr++) {
					chartData = "";
					minVal = (int) (jsonDataSet.get(ctr).get(chartAttrVb.getxAxis()));
					maxVal = (int) (jsonDataSet.get(ctr).get(chartAttrVb.getyAxis()));
					ratio = (int) (jsonDataSet.get(ctr).get(chartAttrVb.getzAxis()));
					margin = (String) jsonDataSet.get(ctr).get(chartAttrVb.getSeries());
					if("Y".equalsIgnoreCase(showAbsVal)) {
						minVal = Math.abs(minVal);
						maxVal = Math.abs(maxVal);
						ratio = Math.abs(ratio);
					}
					chartData = chartXML.replaceAll("!@#X_AXIS!@#", "" + minVal);
					chartData = chartData.replaceAll("!@#Y_AXIS!@#", "" + maxVal);
					chartData = chartData.replaceAll("!@#Z_AXIS!@#", "" + ratio);
					resChartData.append(chartData);
					if (i == 3)
						break;
					i++;
				}
			} 
			exceptionCode.setResponse(resChartData.toString());
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception ex){
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	public String getSelectedTheme(PrdSsbiChartAttributesVb chartAttrVb, String tabThemeColors,String widgetTheme) {
		String[] singleColorPalette = null;
		String singleColorCode = "";
		String paletteColors = tabThemeColors;
		if(ValidationUtil.isValid(chartAttrVb.getColorPalette())) {
			if(chartAttrVb.getColorPalette().contains(",")) {
				paletteColors = chartAttrVb.getColorPalette();
			} else {
				paletteColors = commonDao.getColors(chartAttrVb.getColorPalette());
				if(ValidationUtil.isValid(paletteColors)) {
					singleColorPalette = paletteColors.split(",");
					if(singleColorPalette != null && singleColorPalette.length > 0)
						singleColorCode = singleColorPalette[0];
				}
			}
		}
		singleColorCode = ValidationUtil.isValid(chartAttrVb.getColorCode())?
				chartAttrVb.getColorCode():singleColorCode;
		
		String selectedTheme = "N".equalsIgnoreCase(chartAttrVb.getEnableColorPalette())?singleColorCode:paletteColors;
		
		if(!ValidationUtil.isValid(selectedTheme))
			selectedTheme = determineFallbackWidgetTheme(tabThemeColors,widgetTheme);

		return selectedTheme;
	}
	private String determineFallbackWidgetTheme(String tabThemeColors, String widgetTheme) {
	    if (ValidationUtil.isValid(tabThemeColors)) 
	        return tabThemeColors;

	    String defaultTheme = commonDao.findVisionVariableValue("PRD_WIDGET_BLUE");
	    if (!ValidationUtil.isValid(defaultTheme)) 
	        defaultTheme = "0072A7,24B8FD,5BCBFF,A3E2FF,004F74,112299,122833,6bd0ff,0072A7,24B8FD,5BCBFF,A3E2FF,004F74,112299,122833,6bd0ff";
	    return ValidationUtil.isValid(widgetTheme) ? commonDao.findVisionVariableValue("PRD_WIDGET_" + widgetTheme) : defaultTheme;
	}
	/*public ExceptionCode getAttributesValue(String chartXml,String chartType) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdSsbiChartAttributesVb chartAttrVb = new PrdSsbiChartAttributesVb();
			chartAttrVb.setxAxis(CommonUtils.getXmlTagValue(chartXml, "X-AXIS"));
			chartAttrVb.setyAxis(CommonUtils.getXmlTagValue(chartXml, "Y-AXIS"));
			if(!chartType.equalsIgnoreCase("SANKEY")) {
				if(!ValidationUtil.isValid(chartAttrVb.getxAxis()) || !ValidationUtil.isValid(chartAttrVb.getyAxis())) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("X-Axis/Y-AXIS value not maintained");
					return exceptionCode;
				}
			}
			chartAttrVb.setzAxis(CommonUtils.getXmlTagValue(chartXml, "Z-AXIS"));
			chartAttrVb.setSeries(CommonUtils.getXmlTagValue(chartXml, "SERIES"));
			chartAttrVb.setColorCode(CommonUtils.getXmlTagValue(chartXml, "ColorCode"));
			chartAttrVb.setEnableColorPalette(CommonUtils.getXmlTagValue(chartXml, "EnableColorPalette"));
			if(!ValidationUtil.isValid(chartAttrVb.getEnableColorPalette()))
				chartAttrVb.setEnableColorPalette("N");
			
			chartAttrVb.setColorPalette(CommonUtils.getXmlTagValue(chartXml, "ColorPalette"));
			String genricChartProperties = CommonUtils.getXmlTagValue(chartXml,"GenericAttributes");
			chartAttrVb.setDrillDownKey(CommonUtils.getXmlTagValue(chartXml,"DRILLDOWN_KEY"));
			String showAbsVal = CommonUtils.getXmlTagValue(genricChartProperties, "SHOWABSOLUTE");
			chartAttrVb.setShowAbsolute(ValidationUtil.isValid(showAbsVal) && Integer.parseInt(showAbsVal) == 1  ? "Y" : "N");
			
			exceptionCode.setResponse(chartAttrVb);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}*/
	public ExceptionCode setBasicChartAttributesfromXml(PrdSsbiChartAttributesVb chatAttr, String propertyAttr,Boolean isConfigFlag,String chartType) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			chatAttr.setxAxis(CommonUtils.getXmlTagValue(propertyAttr, "X-AXIS").toUpperCase());
		    chatAttr.setyAxis(CommonUtils.getXmlTagValue(propertyAttr, "Y-AXIS").toUpperCase());
		    if(ValidationUtil.isValid(chartType) && !chartType.equalsIgnoreCase("SANKEY")) {
				if(!ValidationUtil.isValid(chatAttr.getxAxis()) || !ValidationUtil.isValid(chatAttr.getyAxis())) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("X-Axis/Y-AXIS value not maintained");
					return exceptionCode;
				}
			}
		    chatAttr.setzAxis(CommonUtils.getXmlTagValue(propertyAttr, "Z-AXIS").toUpperCase());
		    chatAttr.setSeries(CommonUtils.getXmlTagValue(propertyAttr, "SERIES").toUpperCase());
		    chatAttr.setEnableColorPalette(CommonUtils.getXmlTagValue(propertyAttr, "EnableColorPalette"));
		    chatAttr.setColorPalette(CommonUtils.getXmlTagValue(propertyAttr, "ColorPalette"));
		    chatAttr.setColorCode(CommonUtils.getXmlTagValue(propertyAttr, "ColorCode"));
		    String showAbsVal = CommonUtils.getXmlTagValue(propertyAttr, "SHOWABSOLUTE");
		    chatAttr.setDrillDownKey(CommonUtils.getXmlTagValue(propertyAttr,"DRILLDOWN_KEY"));
		    if(isConfigFlag)
		    	chatAttr.setShowAbsolute(showAbsVal);
		    else
		    	chatAttr.setShowAbsolute(ValidationUtil.isValid(showAbsVal) && Integer.parseInt(showAbsVal) == 1  ? "Y" : "N");
		    exceptionCode.setResponse(chatAttr);
		    exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
	    return exceptionCode;
	}

	public void setGenericAttributes(String propertyAttr, PrdSsbiChartAttributesVb chatAttr) throws Exception {
	    String genericAttributes = CommonUtils.getXmlTagValue(propertyAttr, "GenericAttributes");
	    if (ValidationUtil.isValid(genericAttributes)) {
	        String wrappedAttributes = "<root>" + genericAttributes + "</root>";

	        // Parse and map generic attributes
	        Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(wrappedAttributes.getBytes()));
	        NodeList nodeList = document.getDocumentElement().getChildNodes();
	        List<PrdSsbiChartAttributesVb> genericAttrLst = IntStream.range(0, nodeList.getLength())
	                .mapToObj(i -> nodeList.item(i))
	                .filter(node -> node.getNodeType() == Node.ELEMENT_NODE)
	                .map(node -> createChartAttributeFromNode(node))
	                .collect(Collectors.toList());

	        chatAttr.setGenericAttrLst(genericAttrLst);
	    }
	}
	private PrdSsbiChartAttributesVb createChartAttributeFromNode(Node node) {
	    PrdSsbiChartAttributesVb attributesMap = new PrdSsbiChartAttributesVb();
	    attributesMap.setTagName(node.getNodeName());
	    attributesMap.setTagValue(Optional.ofNullable(node.getTextContent()).filter(ValidationUtil::isValid).orElse(""));
	    return attributesMap;
	}
	public ExceptionCode updateReturnXmlForSankeyChart(String chartXml, String returnChartXml, List<String> repeatTagList,List<LinkedHashMap<Object,Object>> jsonDataSet) {
		ExceptionCode exceptionCode = new ExceptionCode();
		String chartResultXml = "";
		StringBuilder linkBuilder = new StringBuilder();
		StringBuilder nodeBuilder = new StringBuilder(); 
		String sourceCol = CommonUtils.getValueForXmlTag(chartXml, "SOURCE");
		String receiveCol = CommonUtils.getValueForXmlTag(chartXml, "DESTINATION");
		String value = CommonUtils.getValueForXmlTag(chartXml, "AMOUNT");
		try {
	        HashSet<String> nodesSet = new HashSet<String>();
			if (jsonDataSet != null && !jsonDataSet.isEmpty()) {
				for (int ctr = 0; ctr < jsonDataSet.size(); ctr++) {
					String sourceVal = (String) jsonDataSet.get(ctr).get(sourceCol.toUpperCase());
					String receiverVal = (String) jsonDataSet.get(ctr).get(receiveCol.toUpperCase());
					String valueVal = (String) jsonDataSet.get(ctr).get(value.toUpperCase());
	                String stringBuilder = String.format("<link from=\"%s\" to=\"%s\" value=\"%s\" />", sourceVal, receiverVal, valueVal);
					nodesSet.add(sourceVal);
					nodesSet.add(receiverVal);
	                linkBuilder.append(stringBuilder).append("\n");
				}
			}
	        // Use forEach to iterate through the HashSet
	        nodesSet.forEach(label -> nodeBuilder.append("<nodes label=\"").append(label).append("\" />\n"));
	        chartResultXml = returnChartXml.replaceAll("#NODE_TAG#", nodeBuilder.toString());
	        chartResultXml = chartResultXml.replaceAll("#LINK_TAG#", linkBuilder.toString());
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		}
		exceptionCode.setResponse(chartResultXml);
		return exceptionCode;
	}
	public List getSupportChartCategory(String chartId,List<PrdSsbiChartMasterVb> chartsList) {
		try {
			return Optional.ofNullable(chartsList)
		            .filter(list -> !list.isEmpty())
		            .map(list -> list.stream()
		                    .filter(chart -> chart.getChartId().equals(chartId))
		                    .map(PrdSsbiChartMasterVb::getDimension)
		                    .findFirst()
		                    .map(targetDimension -> list.stream()
		                            .filter(chart -> chart.getDimension().equals(targetDimension))
		                            .collect(Collectors.toList()))
		                    .orElseGet(ArrayList::new))
		            .orElseGet(ArrayList::new);
		} catch (Exception e) {
			return new ArrayList<>();
		}
	}
}

