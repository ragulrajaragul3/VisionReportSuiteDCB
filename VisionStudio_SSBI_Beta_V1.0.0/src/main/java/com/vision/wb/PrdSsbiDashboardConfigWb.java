package com.vision.wb;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.vision.dao.AbstractDao;
import com.vision.dao.CommonApiDao;
import com.vision.dao.CommonDao;
import com.vision.dao.DashboardsDao;
import com.vision.dao.PrdSsbiDashboardConfigDao;
import com.vision.dao.PrdSsbiDashboardFilterDao;
import com.vision.dao.PrdSsbiQueryConfigDao;
import com.vision.dao.ReportsDao;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.ChartUtils;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.CommonVb;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardTilesVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.HashVariablesVb;
import com.vision.vb.LevelOfDisplayUserVb;
import com.vision.vb.LevelOfDisplayVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.PrdSsbiChartAttributesVb;
import com.vision.vb.PrdSsbiConditionalFormatVb;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.ReportFilterVb;
import com.vision.vb.ReportsVb;
import com.vision.vb.SingletonTileVb;

@Component
public class PrdSsbiDashboardConfigWb extends AbstractDynaWorkerBean<DashboardVb> {
	
	@Autowired
	PrdSsbiDashboardConfigDao dashboardConfigDao;
	@Autowired
	DashboardsDao dashboardsDao;
	@Autowired
	PrdSsbiDashboardFilterDao dashboardFilterDao;
	@Autowired
	ReportsWb reportsWb;
	@Autowired
	ReportsDao reportsDao;
	@Autowired
	CommonApiDao commonApiDao;
	@Autowired
	PrdSsbiQueryConfigDao prdQueryConfigDao;
	@Autowired
	CommonDao commonDao;
	@Autowired
	ChartUtils chartUtils;
	
	public static Logger logger = LoggerFactory.getLogger(PrdSsbiDashboardConfigWb.class);
	
	@Value("${app.databaseType}")
	 private String databaseType;

	public ArrayList getPageLoadValues() {
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try {
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(1);//Status
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(7);//Record Indicator
			arrListLocal.add(collTemp);
			collTemp =  getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8016);//Cond Operation
			arrListLocal.add(collTemp);
			collTemp =  getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8017);//Operand
			arrListLocal.add(collTemp);
			collTemp =  getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8018);//Column Type
			arrListLocal.add(collTemp);
			List<AlphaSubTabVb> themesLst = dashboardConfigDao.getColorThemes();
			arrListLocal.add(themesLst);
			String defaultTheme = commonDao.findVisionVariableValue("PRD_SSBI_DEF_TAB_THEME");
			arrListLocal.add(defaultTheme);
			collTemp = reportsDao.getFormulaDetails();
			arrListLocal.add(collTemp);
			return arrListLocal;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}


	@Override
	protected void setAtNtValues(DashboardVb vObject) {
		// set AT NT Values here
	}

	@Override
	protected void setVerifReqDeleteType(DashboardVb vObject) {
		ArrayList<CommonVb> lCommVbList = (ArrayList<CommonVb>) getCommonDao().findVerificationRequiredAndStaticDelete("PRD_DASHBOARDS");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}
	
	public ExceptionCode doValidate(PrdQueryConfig vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		String operation = vObject.getActionType();
		String srtRestrion = getCommonDao().getRestrictionsByUsers("40", operation);
		if(!"Y".equalsIgnoreCase(srtRestrion)) {
			exceptionCode = new ExceptionCode();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(operation +" "+Constants.userRestrictionMsg);
			return exceptionCode;
		}
		return exceptionCode;
	}
	
	public ExceptionCode saveDashboard(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = checkDashboardExists(vObject);
			if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				return exceptionCode;
			}
			vObject.setRecordIndicator(Constants.WIP);
			if(!vObject.isNewRecord() && dashboardConfigDao.getDashboardsCount(vObject, Constants.STATUS_ZERO) > 0)//for Modify
			  vObject.setRecordIndicator(Constants.PUBLISHED_WIP);
			exceptionCode = dashboardConfigDao.saveDashboardConfigs(vObject);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setResponse(vObject);
				exceptionCode.setErrorMsg("Dashboard Saved Successfully");
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}


	@Override
	protected AbstractDao<DashboardVb> getScreenDao() {
		// TODO Auto-generated method stub
		return dashboardConfigDao;
	}
	public ExceptionCode getIndividualFilters(ReportFilterVb dObj) {
		List <PrdSsbiFilterConfigVb> prdFilterConfiglst = new ArrayList<PrdSsbiFilterConfigVb>();
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			prdFilterConfiglst = dashboardFilterDao.getFilterConfigList(dObj);
			if (prdFilterConfiglst != null && prdFilterConfiglst.size() > 0) {
				exceptionCode.setResponse(prdFilterConfiglst);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				return exceptionCode;
			}
		} catch (Exception e) {
			exceptionCode.setOtherInfo("Exception in getting the Filters");
			e.printStackTrace();
		}
		return exceptionCode;
	}
	public ExceptionCode getColumnsList(PrdQueryConfig dObj) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        List<PrdQueryConfig> queryConfigLst = reportsDao.getPrdQueryConfig(dObj.getDataRefId());
	        
	        PrdQueryConfig queryConfigVb = queryConfigLst != null && !queryConfigLst.isEmpty()
	                ? queryConfigLst.get(0)
	                : new PrdQueryConfig();

	        boolean validSql = Optional.ofNullable(queryConfigVb.getQueryProc())
	                .map(proc -> proc.toUpperCase().startsWith("SELECT") || proc.toUpperCase().startsWith("WITH"))
	                .orElse(false);

	        if ("NA".equalsIgnoreCase(queryConfigVb.getQueryProc()) && !validSql) {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Invalid Query");
	            return exceptionCode;
	        }

	        // Extract hash variables using regex
	        String regex = "(?i)#dv\\w*#";
	        ArrayList<String> hashVariables = new ArrayList<>();
	        Matcher matcher = Pattern.compile(regex).matcher(Optional.ofNullable(queryConfigVb.getQueryProc()).orElse(""));
	        while (matcher.find()) {
	            hashVariables.add(matcher.group().replaceAll("#", ""));
	        }

	        String query = reportsDao.replacePromptVariables(queryConfigVb.getQueryProc(), new HashVariablesVb(), false);

	        exceptionCode = prdQueryConfigDao.checkValidQuery(query);
	        if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
	            exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	            exceptionCode.setErrorMsg("No Records Found");
	            return exceptionCode;
	        }

	        queryConfigVb.setColumnMetaData(Optional.ofNullable(exceptionCode.getResponse())
	                .map(Object::toString)
	                .orElse(""));

	        prdQueryConfigDao.updateColMetaData(queryConfigVb);

	        exceptionCode = getColumnMetaData(queryConfigVb.getColumnMetaData());
	        exceptionCode.setRequest(hashVariables);
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	private static String convertColNamesInCamelCase(String columnName) {
	    return Arrays.stream(columnName.split("_"))
	            .map(word -> word.isEmpty() ? "" : Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase())
	            .collect(Collectors.joining(" "));
	}
	public ExceptionCode getColumnMetaData(String columnMetaData) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        List<HashMap<String, String>> columnsList = Optional.ofNullable(columnMetaData)
	                .filter(ValidationUtil::isValid)
	                .map(String::toUpperCase)
	                .map(data -> CommonUtils.getXmlTagValue(data, "COLUMNS"))
	                .map(columns -> Arrays.stream(columns.split("</COLUMN>"))
	                        .map(columnEntry -> {
	                            HashMap<String, String> columnDetails = new HashMap<>();
	                            String upperEntry = columnEntry.toUpperCase();
	                            String colName = CommonUtils.getXmlTagValue(upperEntry, "NAME");
	                            columnDetails.put("COLUMN_NAME", colName);
	                            columnDetails.put("COLUMN_TYPE", CommonUtils.getXmlTagValue(upperEntry, "TYPE"));
	                            columnDetails.put("DISPLAY_NAME", convertColNamesInCamelCase(colName));
	                            return columnDetails;
	                        })
	                        .collect(Collectors.toList()))
	                .orElse(Collections.emptyList());

	        if (!columnsList.isEmpty()) {
	            exceptionCode.setResponse(columnsList);
	            exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        } else {
	            exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	            exceptionCode.setErrorMsg("No Records Found");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	public ExceptionCode getAllQueryPopupResult(DashboardVb queryPopupObj){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			setVerifReqDeleteType(queryPopupObj);
			doFormateDataForQuery(queryPopupObj);
			List<DashboardVb> arrListResult = dashboardConfigDao.getDashboardsList(queryPopupObj);
			exceptionCode.setErrorCode(
			    Optional.ofNullable(arrListResult)
			            .filter(list -> !list.isEmpty())
			            .map(list -> {
			                exceptionCode.setResponse(list);
			                return Constants.SUCCESSFUL_OPERATION;
			            })
			            .orElse(Constants.NO_RECORDS_FOUND)
			);
			exceptionCode.setOtherInfo(queryPopupObj);
			
		} catch (Exception ex) {
			ex.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
			return null;
		}
		return exceptionCode;
	}
	public ExceptionCode getAllQueryConfigList(PrdQueryConfig queryPopupObj) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        List<PrdQueryConfig> arrListResult = prdQueryConfigDao.getQueryConfigLst(queryPopupObj);
	        exceptionCode.setErrorCode(Optional.ofNullable(arrListResult)
	                .filter(list -> !list.isEmpty())
	                .map(list -> {
	                    exceptionCode.setResponse(list);
	                    return Constants.SUCCESSFUL_OPERATION;
	                })
	                .orElse(Constants.NO_RECORDS_FOUND));

	        exceptionCode.setOtherInfo(queryPopupObj);
	    } catch (Exception ex) {
	        logger.error("Exception in getting the Query Configs List.", ex);
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(ex.getMessage());
	    }
	    return exceptionCode;
	}


	public ExceptionCode getSingletonPropAttrDetails(DashboardTilesVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String fieldProp = Optional.ofNullable(vObject.getPropertyAttr())
                    .map(attr -> attr.replaceAll("\n", "").replaceAll("\r", ""))
                    .orElse("");
			if ("T".equalsIgnoreCase(vObject.getTileType()) && ValidationUtil.isValid(fieldProp)) {
	            List<SingletonTileVb> placeHolderLst = IntStream.rangeClosed(1, vObject.getPlaceHolderCnt())
	                .mapToObj(ctr -> createSingletonTile(fieldProp, ctr, vObject, exceptionCode))
	                .filter(Objects::nonNull)
	                .collect(Collectors.toList());

	            if (!placeHolderLst.isEmpty()) {
	            	boolean containsSLC = placeHolderLst.stream()
                            .anyMatch(tile -> "SLC".equalsIgnoreCase(tile.getDisplayType()));
	            	if(containsSLC) {
	            		vObject.getChartAttributes().setxAxis(CommonUtils.getXmlTagValue(vObject.getPropertyAttr(), "X-AXIS"));
		            	vObject.getChartAttributes().setyAxis(CommonUtils.getXmlTagValue(vObject.getPropertyAttr(), "Y-AXIS"));
	            	}
	                vObject.setPlaceHolderLst(placeHolderLst);
	                exceptionCode.setRequest(placeHolderLst);
	                exceptionCode.setResponse(vObject);
	                exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	            }
	        }
		} catch (Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	private SingletonTileVb createSingletonTile(String fieldProp, int ctr, DashboardTilesVb vObject, ExceptionCode exceptionCode) {
	    String placeHolder = CommonUtils.getXmlTagValue(fieldProp, "PLACEHOLDER" + ctr);
	    if (!ValidationUtil.isValid(placeHolder)) {
	        return null;
	    }

	    SingletonTileVb singletonVb = new SingletonTileVb();
	    singletonVb.setPlaceHolder(ctr);
	    singletonVb.setDisplayType(CommonUtils.getXmlTagValue(placeHolder, "DISPLAY_TYPE"));
	    singletonVb.setDataType(CommonUtils.getXmlTagValue(placeHolder, "DATA_TYPE"));
	    singletonVb.setScaling(CommonUtils.getXmlTagValue(placeHolder, "SCALING"));
	    singletonVb.setNumberFormat(CommonUtils.getXmlTagValue(placeHolder, "NUMBERFORMAT"));
	    
	    singletonVb.setDecimalCount(Optional.ofNullable(CommonUtils.getXmlTagValue(placeHolder, "DECIMAL_COUNT")).orElse("2"));
	    singletonVb.setFormatType(Optional.ofNullable(CommonUtils.getXmlTagValue(placeHolder, "FORMAT_TYPE")).orElse("N"));
	    
	    singletonVb.setSourceCol(CommonUtils.getXmlTagValue(placeHolder, "SOURCECOL"));
	    singletonVb.setPreCaption(CommonUtils.getXmlTagValue(placeHolder, "PRECAPTION"));
	    singletonVb.setPostCaption(CommonUtils.getXmlTagValue(placeHolder, "POSTCAPTION"));
	    singletonVb.setPrefix(CommonUtils.getXmlTagValue(placeHolder, "PREFIX"));
	    singletonVb.setSuffix(CommonUtils.getXmlTagValue(placeHolder, "SUFFIX"));
	    singletonVb.setToolTip(CommonUtils.getXmlTagValue(placeHolder, "TOOLTIP"));
	    singletonVb.setFontColor(CommonUtils.getXmlTagValue(placeHolder, "FONT_COLOR"));
	    singletonVb.setFontSize(CommonUtils.getXmlTagValue(placeHolder, "FONT_SIZE"));
	    singletonVb.setFontStyle(CommonUtils.getXmlTagValue(placeHolder, "FONT_STYLE"));
	    singletonVb.setShowAbsolute(CommonUtils.getXmlTagValue(placeHolder, "SHOW_ABSOLUTE"));
	    singletonVb.setColorCode(CommonUtils.getXmlTagValue(placeHolder, "COLORCODE"));
	    singletonVb.setTileCaption(vObject.getTileCaption());

	    String condFormatStr = CommonUtils.getXmlTagValue(placeHolder, "CONDITION_FORMAT");
	    if (ValidationUtil.isValid(condFormatStr)) {
	        ExceptionCode formatCode = commonApiDao.getConditionalFormatLst(condFormatStr);
	        if (formatCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
	            List<PrdSsbiConditionalFormatVb> condFormatLst = (List<PrdSsbiConditionalFormatVb>) formatCode.getResponse();
	            singletonVb.setCondFormatLst(condFormatLst);
	        }
	    }

	    return singletonVb;
	}
	public ExceptionCode getChartAttrDetails(DashboardTilesVb vObject) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        PrdSsbiChartAttributesVb chatAttr = Optional.ofNullable(vObject.getChartAttributes()).orElse(new PrdSsbiChartAttributesVb());
	        exceptionCode = chartUtils.setBasicChartAttributesfromXml(chatAttr, vObject.getPropertyAttr(),true,null);
	        if(exceptionCode.getErrorCode() != Constants.ERRONEOUS_OPERATION) {
	        	chatAttr = (PrdSsbiChartAttributesVb) exceptionCode.getResponse();
	        }
	        chartUtils.setGenericAttributes(vObject.getPropertyAttr(), chatAttr);
	        exceptionCode.setResponse(chatAttr);
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	/*private void setBasicChartAttributes(PrdSsbiChartAttributesVb chatAttr, String propertyAttr) {
	    chatAttr.setxAxis(CommonUtils.getXmlTagValue(propertyAttr, "X-AXIS"));
	    chatAttr.setyAxis(CommonUtils.getXmlTagValue(propertyAttr, "Y-AXIS"));
	    chatAttr.setzAxis(CommonUtils.getXmlTagValue(propertyAttr, "Z-AXIS"));
	    chatAttr.setSeries(CommonUtils.getXmlTagValue(propertyAttr, "SERIES"));
	    chatAttr.setEnableColorPalette(CommonUtils.getXmlTagValue(propertyAttr, "EnableColorPalette"));
	    chatAttr.setColorPalette(CommonUtils.getXmlTagValue(propertyAttr, "ColorPalette"));
	    chatAttr.setColorCode(CommonUtils.getXmlTagValue(propertyAttr, "ColorCode"));
	    chatAttr.setShowAbsolute(CommonUtils.getXmlTagValue(propertyAttr, "SHOW_ABSOLUTE"));
	}

	private void setGenericAttributes(String propertyAttr, PrdSsbiChartAttributesVb chatAttr) throws Exception {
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
	}*/

	public ExceptionCode publishDashboard(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			DashboardVb dashboardVb = new DashboardVb();
			List<DashboardVb> dashboardLst = dashboardConfigDao.getDashboardDetail(vObject, Constants.WIP);
			 Optional<DashboardVb> optionalDashboard = Optional.ofNullable(dashboardLst)
		                .filter(list -> !list.isEmpty())
		                .map(list -> list.get(0));
			 if (optionalDashboard.isPresent()) {
				dashboardVb = dashboardLst.get(0);
				dashboardVb.setRsCategory(vObject.getRsCategory());
				exceptionCode = dashboardConfigDao.publishDashboardConfigs(dashboardVb);
				if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setResponse(vObject);
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("Dashboard Published Successfully");
				}
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode rejectDashboardConfig(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			int status = Constants.WIP;
			exceptionCode = dashboardConfigDao.rejectDashboardConfig(vObject,status);
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorMsg("Dashboard Rejected Sucessfully");
				exceptionCode.setResponse(vObject);
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode deleteDashboardConfig(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			int status = Constants.STATUS_ZERO;
			exceptionCode = dashboardConfigDao.deleteDashboardConfig(vObject,status);
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorMsg("Dashboard Deleted Sucessfully");
				exceptionCode.setResponse(vObject);
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}


	public ExceptionCode getDashboardDetail(DashboardVb dObj) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			int status = dObj.getRecordIndicator();
			DashboardVb dashboardVb = dashboardsDao.getDashboardDetail(dObj,status);
			if (dashboardsDao.savedThemeExists(dashboardVb.getDashboardId()) > 0) {
				dashboardVb.setSavedDashboardTheme(dashboardsDao.getSavedTheme(dObj.getDashboardId()));
			}
			if(ValidationUtil.isValid(dashboardVb.getFilterFlag()) && "Y".equalsIgnoreCase(dashboardVb.getFilterFlag()) 
					&& ValidationUtil.isValid(dashboardVb.getFilterRefCode())) {
				List<ReportFilterVb> filterlst = new ArrayList<ReportFilterVb>();
				exceptionCode = reportsWb.reportFilterProcess(dashboardVb.getFilterRefCode(),null);
				if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					filterlst = (List<ReportFilterVb>) exceptionCode.getResponse();
					dashboardVb.setDashboardFilterlst(filterlst);
				} else {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					return exceptionCode;
				}
			}
			List<DashboardTabVb> tabslst = dashboardsDao.getDashboardTabDetails(dObj,status);
			ArrayList<DashboardTabVb> tabDetails = new ArrayList<DashboardTabVb>();
			for(DashboardTabVb tabsVb : tabslst) {
				tabsVb.setDashboardId(dObj.getDashboardId());
				List<DashboardTilesVb> tileslst = dashboardsDao.getDashboardTileDetails(tabsVb,false,status);
				for(DashboardTilesVb dashboardTilesVb:tileslst) {
					
					exceptionCode = getDashboardTileConfigDetails(dashboardTilesVb,status);
					if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
						dashboardTilesVb = (DashboardTilesVb) exceptionCode.getResponse();
						if (dashboardTilesVb.getDrillDownFlag()) {
							dashboardTilesVb.setParentSequence(dashboardTilesVb.getTileSequence());
							List<DashboardTilesVb> drillDownTileslst = dashboardsDao.getTileDrillDownDetails(dashboardTilesVb,status);
							if(drillDownTileslst != null && !drillDownTileslst.isEmpty()) {
								DashboardTilesVb drillDownTileVb = drillDownTileslst.get(0);
								exceptionCode = getDashboardTileConfigDetails(drillDownTileVb,status);
								if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
									drillDownTileVb = (DashboardTilesVb) exceptionCode.getResponse();
									List<DashboardTilesVb> drillDownlst = new ArrayList<DashboardTilesVb>();
									drillDownlst.add(drillDownTileVb);
									dashboardTilesVb.setDrillDownlst(drillDownlst);
								}
							}
						}
					}
				}
				tabsVb.setTileDetails(tileslst);
				tabDetails.add(tabsVb);
			}
			if(status != Constants.WIP)
				dashboardVb.setRsCategory(dashboardConfigDao.getCategoryfromCatLinker(dashboardVb.getDashboardId()));
			dashboardVb.setDashboardTabs(tabDetails);
			exceptionCode.setResponse(dashboardVb);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception ex){
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
			return exceptionCode;
		}
		return exceptionCode;	
	}


	public ExceptionCode getChartList() {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        List<?> collTemp = commonApiDao.getChartList();
	        Optional.ofNullable(collTemp)
	                .filter(list -> !list.isEmpty())
	                .map(list -> {
	                    exceptionCode.setResponse(list);
	                    exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	                    return exceptionCode;
	                })
	                .orElseGet(() -> {
	                    exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	                    exceptionCode.setErrorMsg("No Records Found");
	                    return exceptionCode;
	                });
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	public ExceptionCode getChartAttributes() {
		ExceptionCode exceptionCode = new ExceptionCode();
		List<PrdSsbiChartAttributesVb> chartAttrLst = new ArrayList<>();
		try {
			chartAttrLst = dashboardConfigDao.getChartGenericAttr();
			if(chartAttrLst != null && chartAttrLst.size() > 0) {
				exceptionCode.setResponse(chartAttrLst);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode getDashboardFoldersList() {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<ReportsVb> reportTree = null;
			List<ReportsVb> lResult = new ArrayList<ReportsVb>(0);
			reportTree = dashboardConfigDao.getDashboardFoldersList();
			lResult = reportsWb.createPraentChildReportsTree(reportTree, null);
			exceptionCode.setResponse(lResult);
			if(lResult != null && lResult.size() > 0) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			}else {
				exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
			}
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}


	public ExceptionCode saveDashboardTheme(DashboardTabVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			int cnt = dashboardConfigDao.saveThemesForDashboard(vObject);
			if (cnt != Constants.ERRONEOUS_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Theme Saved Sucessfully");
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Saving the Theme");
			}
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode getDashboardTileConfigDetails(DashboardTilesVb dashboardTilesVb,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdQueryConfig queryConfigVb = new PrdQueryConfig();
			queryConfigVb.setDataRefId(dashboardTilesVb.getQueryId());
			queryConfigVb = prdQueryConfigDao.getQueryResults(queryConfigVb, Constants.STATUS_ZERO)
			        .stream()
			        .findFirst()
			        .orElse(queryConfigVb);
			dashboardTilesVb.setQueryConfigVb(queryConfigVb);
			String fieldProp = dashboardTilesVb.getPropertyAttr();//dashboardConfigDao.getTilePropertyXml(dashboardTilesVb,status);
			fieldProp = ValidationUtil.isValid(fieldProp) ? fieldProp.replaceAll("\n", "").replaceAll("\r", "") : "";
			dashboardTilesVb.setPropertyAttr(fieldProp);
			if("T".equalsIgnoreCase(dashboardTilesVb.getTileType())) {
				exceptionCode = getSingletonPropAttrDetails(dashboardTilesVb);
				if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					List<SingletonTileVb> placeHoldersLst = (List<SingletonTileVb>) exceptionCode.getRequest();
					dashboardTilesVb.setPlaceHolderLst(placeHoldersLst);
				}
			} else if("C".equalsIgnoreCase(dashboardTilesVb.getTileType())) {
				exceptionCode = getChartAttrDetails(dashboardTilesVb);
				if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					PrdSsbiChartAttributesVb chartAttr = (PrdSsbiChartAttributesVb)exceptionCode.getResponse();
					dashboardTilesVb.setChartAttributes(chartAttr);
				}
			} else if("G".equalsIgnoreCase(dashboardTilesVb.getTileType())) {
				ReportsVb reportsVb = new ReportsVb();
				reportsVb.setPromptValue1(dashboardTilesVb.getPromptValue1());
				reportsVb.setPromptValue2(dashboardTilesVb.getPromptValue2());
				reportsVb.setPromptValue3(dashboardTilesVb.getPromptValue3());
				reportsVb.setPromptValue4(dashboardTilesVb.getPromptValue4());
				reportsVb.setPromptValue5(dashboardTilesVb.getPromptValue5());
				reportsVb.setPromptValue6(dashboardTilesVb.getPromptValue6());
				reportsVb.setPromptValue7(dashboardTilesVb.getPromptValue7());
				reportsVb.setPromptValue8(dashboardTilesVb.getPromptValue8());
				reportsVb.setPromptValue9(dashboardTilesVb.getPromptValue9());
				reportsVb.setPromptValue10(dashboardTilesVb.getPromptValue10());
				dashboardTilesVb.setGridColumnSet(reportsDao.getColumnHeaders(fieldProp,reportsVb,null));
			}
			
			if(ValidationUtil.isValid(dashboardTilesVb.getDynamicFilters())) {
				 DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		            DocumentBuilder builder = factory.newDocumentBuilder();
		            Document document = builder.parse(new ByteArrayInputStream(dashboardTilesVb.getDynamicFilters().getBytes()));
		            LinkedHashMap<String, String> filterValues = new LinkedHashMap<>();
		            NodeList dvList = document.getElementsByTagName("*");
		            for (int i = 0; i < dvList.getLength(); i++) {
		                Element element = (Element) dvList.item(i);
		                if ("FILTER_NAME".equals(element.getTagName())) {
		                    String dvTag = element.getParentNode().getNodeName();
		                    filterValues.put(dvTag, element.getTextContent());
		                }
		            }
		            dashboardTilesVb.setDynamicFiltersMap(filterValues);
			}
			dashboardTilesVb.setDdKeyColName(CommonUtils.getXmlTagValue(fieldProp,"DRILLDOWN_KEY"));
			dashboardTilesVb.setParentKeyColName(CommonUtils.getXmlTagValue(fieldProp,"PARENT_KEY"));
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setResponse(dashboardTilesVb);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}

	public ExceptionCode shareDashboardConfigs(List<LevelOfDisplayUserVb> usersVbList) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = dashboardConfigDao.shareDashboardfortheProfile(usersVbList);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorMsg("Dashboard Shared Successfully");
			}	
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
			return exceptionCode;
	}
	public ExceptionCode getUserGroupProfile(String dashboardId) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<LevelOfDisplayVb> usrGrpPrfLst = dashboardConfigDao.getQueryUserGroupProfile(dashboardId);
			for (LevelOfDisplayVb userGrpPrf : usrGrpPrfLst) {
				List<Object> usersList = dashboardConfigDao.getUserListBasedonUserGrpProf(userGrpPrf.getUserGroup()+"-"+userGrpPrf.getUserProfile(),dashboardId);
				userGrpPrf.setUserList(usersList);
			}
			if(usrGrpPrfLst != null && !usrGrpPrfLst.isEmpty()) {
				exceptionCode.setResponse(usrGrpPrfLst);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Success");
			} else {
				exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
				exceptionCode.setErrorMsg("No Records Found");
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	private ExceptionCode checkDashboardExists(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(ValidationUtil.isValid(vObject.getActionType()) && "COPY".equalsIgnoreCase(vObject.getActionType())) {
				if(dashboardConfigDao.chkDashboardExistCnt(vObject.getDashboardId()) > 0) {
					exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), Constants.DUPLICATE_KEY_INSERTION, Constants.SAVE, "");
					return exceptionCode;
				}
			} else if(ValidationUtil.isValid(vObject.getActionType()) && "ADD".equalsIgnoreCase(vObject.getActionType()) && vObject.isNewRecord()) {
				if(dashboardConfigDao.chkDashboardExistCnt(vObject.getDashboardId()) > 0) {
					exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), Constants.DUPLICATE_KEY_INSERTION, Constants.SAVE, "");
					return exceptionCode;
				}
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}

}