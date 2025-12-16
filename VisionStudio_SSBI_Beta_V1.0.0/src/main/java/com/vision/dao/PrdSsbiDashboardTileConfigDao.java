package com.vision.dao;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.PrdSsbiChartAttributesVb;
import com.vision.vb.PrdSsbiConditionalFormatVb;
import com.vision.vb.ColumnHeadersVb;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardTilesVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.SingletonTileVb;

@Component
public class PrdSsbiDashboardTileConfigDao extends AbstractDao<DashboardVb> {
	@Value("${app.productName}")
	private String productName;
	@Autowired
	CommonApiDao commonApiDao;
	
	public int insertDashboardTilesAppr(DashboardTilesVb vObject){
		setServiceDefaults();
		String drillDownFlag = "N";
		if(vObject.getDrillDownFlag())
			drillDownFlag = "Y";
		String sql = "INSERT INTO PRD_DASHBOARD_TILES (DASHBOARD_ID,TAB_ID,SEQUENCE,TILE_ID,TILE_CAPTION,TILE_TYPE,QUERY_ID,				"
				+ " CHART_TYPE_AT,CHART_TYPE,DRILL_DOWN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT,		"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,	"
				+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,PARENT_SEQUENCE,GRID_STYLE,"
				+ " SCALING_FACTOR,DYNAMIC_FILTER) "												
				+ " Values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?,?,?,?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getTabId(),vObject.getTileSequence(),
				vObject.getTileId(),vObject.getTileCaption(),vObject.getTileType(),vObject.getQueryId(),
				vObject.getChartTypeAt(),vObject.getChartType(),drillDownFlag,
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),vObject.getPropertyAttr(),
				vObject.getPlaceHolderCnt(),vObject.getParentSequence(),vObject.getGridStyle(),
				vObject.getScalingFactor(),vObject.getDynamicFilters()};
		 return getJdbcTemplate().update(sql,args);
	}
	public int insertDashboardTilesPend(DashboardTilesVb vObject) {
		setServiceDefaults();
		String drillDownFlag = "N";
		if(vObject.getDrillDownFlag())
			drillDownFlag = "Y";
		String sql = "INSERT INTO PRD_DASHBOARD_TILES_PEND (DASHBOARD_ID,TAB_ID,SEQUENCE,TILE_ID,TILE_CAPTION,TILE_TYPE,QUERY_ID,				"
				+ " CHART_TYPE_AT,CHART_TYPE,DRILL_DOWN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT,		"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,	"
				+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,PARENT_SEQUENCE,GRID_STYLE,			"
				+ " SCALING_FACTOR,DYNAMIC_FILTER) "												
				+ " Values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?,?,?,?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getTabId(),vObject.getTileSequence(),
				vObject.getTileId(),vObject.getTileCaption(),vObject.getTileType(),vObject.getQueryId(),
				vObject.getChartTypeAt(),vObject.getChartType(),drillDownFlag,
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				intCurrentUserId,intCurrentUserId,vObject.getInternalStatus(),vObject.getPropertyAttr(),
				vObject.getPlaceHolderCnt(),vObject.getParentSequence(),vObject.getGridStyle(),
				vObject.getScalingFactor(),vObject.getDynamicFilters()};
		 return getJdbcTemplate().update(sql,args);
	}
	public List getDashboardTiles(DashboardTabVb vObject,int status) {
		String tableName = "";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_PEND";
		else
			tableName = "PRD_DASHBOARD_TILES";
		
		String sql = "SELECT  DASHBOARD_ID,TAB_ID,SEQUENCE,TILE_ID,TILE_CAPTION,TILE_TYPE,QUERY_ID,				"
				+ " CHART_TYPE_AT,CHART_TYPE,DRILL_DOWN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT,		"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,	"
				+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,PARENT_SEQUENCE,GRID_STYLE,			"
				+ " SCALING_FACTOR,DYNAMIC_FILTER,CHART_FAMILY "
				+ " FROM "+tableName+"													"
				+ " WHERE DASHBOARD_ID  = ? and TAB_ID = ? ";
		Object[] args = {vObject.getDashboardId(),vObject.getTabId()};
		return getJdbcTemplate().query(sql, args,getDashboardTilesMapper());
	}
	public int getDashboardTilesCount(DashboardTabVb vObject,int status,Boolean flag) {
		String tableName = "";
		String tabIdColumn = "";
		Object[] args = null;
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_PEND";
		else
			tableName = "PRD_DASHBOARD_TILES";
		if(flag) {
			tabIdColumn = " AND TAB_ID = ? ";
			args = new Object[]{vObject.getDashboardId(),vObject.getTabId()};
		} else {
			args = new Object[]{vObject.getDashboardId()};
		}
		String sql = "SELECT count(*) FROM "+tableName+" WHERE DASHBOARD_ID  = ? "+tabIdColumn+"";
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public int getDashboardDrillDownTilesCount(DashboardTabVb vObject,int status,Boolean flag) {
		String tableName = "";
		String tabIdColumn = "";
		Object[] args = null;
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_DD_PEND";
		else
			tableName = "PRD_DASHBOARD_TILES_DD";
		if(flag) {
			tabIdColumn = " AND TAB_ID = ? ";
			args = new Object[]{vObject.getDashboardId(),vObject.getTabId()};
		} else {
			args = new Object[]{vObject.getDashboardId()};
		}
		String sql = "SELECT count(*) FROM "+tableName+" WHERE DASHBOARD_ID  = ? "+tabIdColumn+"";
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	private RowMapper getDashboardTilesMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardTilesVb vObject = new DashboardTilesVb();
				vObject.setDashboardId(rs.getString("Dashboard_Id"));
				vObject.setTabId(rs.getString("TAB_ID"));
				vObject.setTileSequence(rs.getInt("SEQUENCE"));
				vObject.setTileId(rs.getString("TILE_ID"));
				vObject.setTileCaption(rs.getString("TILE_CAPTION"));
				vObject.setTileType(rs.getString("TILE_TYPE"));
				vObject.setQueryId(rs.getString("QUERY_ID"));
				vObject.setChartTypeAt(rs.getInt("CHART_TYPE_AT"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				if(ValidationUtil.isValid(rs.getString("DRILL_DOWN_FLAG")) && "Y".equalsIgnoreCase(rs.getString("DRILL_DOWN_FLAG")))
					vObject.setDrillDownFlag(true);
				else
					vObject.setDrillDownFlag(false);
				vObject.setTileCaption(rs.getString("TILE_CAPTION"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setVerifier(rs.getLong("VERIFIER"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setPropertyAttr (rs.getString("TILE_PROPERTY_XML"));
				vObject.setPlaceHolderCnt(rs.getInt("PLACE_HOLDER_COUNT"));
				vObject.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				vObject.setGridStyle(rs.getString("GRID_STYLE"));
				vObject.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				vObject.setDynamicFilters(rs.getString("DYNAMIC_FILTER"));
				vObject.setChartFamily(rs.getString("CHART_FAMILY"));
				return vObject;
			}
		};
		return mapper;
	}
	public int deleteDashboardTiles(DashboardTabVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES";
			
			String query = "DELETE FROM "+tableName+" WHERE DASHBOARD_ID = ? AND TAB_ID = ?";
			Object[] args = {vObject.getDashboardId(),vObject.getTabId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}
	public int deleteDashboardDrillDownTiles(DashboardTabVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_DD_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES_DD";
			
			String query = "DELETE FROM "+tableName+" WHERE DASHBOARD_ID = ? AND TAB_ID = ?";
			Object[] args = {vObject.getDashboardId(),vObject.getTabId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}
	public int delDashboardTilesDrillDown(DashboardTabVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_DD_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES_DD";
			
			String query = "DELETE FROM "+tableName+" WHERE DASHBOARD_ID = ? AND TAB_ID = ?";
			Object[] args = {vObject.getDashboardId(),vObject.getTabId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}

	@Override
	protected void setServiceDefaults(){
		serviceName = "DashboardConfigDao";
		serviceDesc = "DashboardConfigDao";;
		tableName = "PRD_DASHBOARD_TILES";
		childTableName = "PRD_DASHBOARD_TILES";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
	}
	public String generateSingletonPropAttr(DashboardTilesVb dashboardTilesVb) {
		 StringWriter writer = new StringWriter();
		try {
			List<SingletonTileVb> placeHoldersLst = dashboardTilesVb.getPlaceHolderLst();
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
	        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

	        Document doc = dBuilder.newDocument();

	        Element rootElement = doc.createElement("PLACEHOLDERS");
	        doc.appendChild(rootElement);
	        String displayType = "";
	        for (int i = 0; i < placeHoldersLst.size(); i++) {
	            String placeholderName = "PLACEHOLDER" + (i + 1);
	            SingletonTileVb singletonTileVb = placeHoldersLst.get(i); // Access the current SingletonTileVb object

	            Element placeholderElement = doc.createElement(placeholderName);
	            rootElement.appendChild(placeholderElement);
	            if(i==2) {
	            	displayType = singletonTileVb.getDisplayType();
	            	createElement(doc, placeholderElement, "DISPLAY_TYPE", singletonTileVb.getDisplayType());
	            }
	            createElement(doc, placeholderElement, "SOURCECOL", singletonTileVb.getSourceCol());
	            createElement(doc, placeholderElement, "DATA_TYPE", singletonTileVb.getDataType());
	            createElement(doc, placeholderElement, "PREFIX", singletonTileVb.getPrefix());
	            createElement(doc, placeholderElement, "SUFFIX", singletonTileVb.getSuffix());
	            createElement(doc, placeholderElement, "NUMBERFORMAT", singletonTileVb.getNumberFormat());
	            createElement(doc, placeholderElement, "DECIMAL_COUNT", singletonTileVb.getDecimalCount());
	            createElement(doc, placeholderElement, "FORMAT_TYPE", singletonTileVb.getFormatType());
	            createElement(doc, placeholderElement, "SCALING", singletonTileVb.getScaling());
	            createElement(doc, placeholderElement, "PRECAPTION", singletonTileVb.getPreCaption());
	            createElement(doc, placeholderElement, "POSTCAPTION", singletonTileVb.getPostCaption());
	            createElement(doc, placeholderElement, "COLORCODE", singletonTileVb.getColorCode());
	            createElement(doc, placeholderElement, "COLOR_DIFF", singletonTileVb.getColorDiff());
	            createElement(doc, placeholderElement, "FONT_COLOR", singletonTileVb.getFontColor());
	            createElement(doc, placeholderElement, "FONT_SIZE", singletonTileVb.getFontSize());
	            createElement(doc, placeholderElement, "FONT_STYLE", singletonTileVb.getFontStyle());
	            createElement(doc, placeholderElement, "SHOW_ABSOLUTE", singletonTileVb.getShowAbsolute());
	            createElement(doc, placeholderElement, "TOOLTIP", singletonTileVb.getToolTip());
	            
	            if(singletonTileVb.getCondFormatLst() != null && !singletonTileVb.getCondFormatLst().isEmpty()) {
	            	ExceptionCode exceptionCode = generateConditionalFormatting(doc,placeholderElement,singletonTileVb.getCondFormatLst());
	            	if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
	            		//to do
	            		
	            	}
	            }
	        }
	        // Add X-AXIS and Y-AXIS outside the loop if displayType is SLC
	        if ("SLC".equalsIgnoreCase(displayType)) {
	        	PrdSsbiChartAttributesVb chartAttr = dashboardTilesVb.getChartAttributes();
	            Element xAxisElement = doc.createElement("X-AXIS");
	            xAxisElement.setTextContent(chartAttr.getxAxis());
	            rootElement.appendChild(xAxisElement);

	            Element yAxisElement = doc.createElement("Y-AXIS");
	            yAxisElement.setTextContent(chartAttr.getyAxis());
	            rootElement.appendChild(yAxisElement);
	        }
	        TransformerFactory transformerFactory = TransformerFactory.newInstance();
	        Transformer transformer = transformerFactory.newTransformer();
	        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
	        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4"); // Set indentation amount
	        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
	        DOMSource domSource = new DOMSource(doc);
	       
	        StreamResult result = new StreamResult(writer);
	        transformer.transform(domSource, result);
		} catch(Exception e) {
			e.printStackTrace();
			return null;
		}
      return writer.toString();
  }

	private static void createElement(Document doc, Element parent, String tagName, String textContent) {
		try {
			Element element = doc.createElement(tagName);
			element.appendChild(doc.createTextNode(textContent != null ? textContent : ""));
			parent.appendChild(element);
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}

	}
	private static void addElement(Document document, StringWriter writer, String tagName, String textContent) throws Exception {
        writer.append("<" + tagName + ">" + textContent + "</" + tagName + ">\n");
    }
	public String generateChartPropAttr(DashboardTilesVb dashboardTilesVb) {
		 StringWriter writer = new StringWriter();
		try {
			PrdSsbiChartAttributesVb chartAttrVb = dashboardTilesVb.getChartAttributes();
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
	        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

	        Document document = dBuilder.newDocument();
	        
	        
	        addElement(document, writer, "X-AXIS", chartAttrVb.getxAxis());
	        addElement(document, writer, "Y-AXIS", chartAttrVb.getyAxis());
	        addElement(document, writer, "Z-AXIS", chartAttrVb.getzAxis());
	        addElement(document, writer, "SERIES", chartAttrVb.getSeries());
	        addElement(document, writer, "EnableColorPalette", chartAttrVb.getEnableColorPalette());
	        addElement(document, writer, "ColorPalette", chartAttrVb.getColorPalette());
	        addElement(document, writer, "ColorCode", chartAttrVb.getColorCode());
	        addElement(document, writer, "SHOW_ABSOLUTE", String.valueOf(chartAttrVb.getShowAbsolute()));
	        addElement(document, writer, "DRILLDOWN_KEY", dashboardTilesVb.getDdKeyColName());
	        addElement(document, writer, "PARENT_KEY", dashboardTilesVb.getParentKeyColName());
	      //  addElement(document, writer, "MULTI_COLOR", chartAttrVb.getMultiColor());

	        if(chartAttrVb.getGenericAttrLst() != null && !chartAttrVb.getGenericAttrLst().isEmpty()) {
	        	 writer.append("<GenericAttributes>\n");
	        	 for(PrdSsbiChartAttributesVb attribute : chartAttrVb.getGenericAttrLst()) {
	        		 String value = ValidationUtil.isValid(attribute.getTagValue()) ? attribute.getTagValue() : 
	        			 ValidationUtil.isValid(attribute.getDefaultValue()) ? attribute.getDefaultValue() : "";
	        		 if("Y".equalsIgnoreCase(value)) value = "1"; 
			         else if ("N".equalsIgnoreCase(value)) value = "0";
			         writer.append("<"+attribute.getTagName()+">" +value+ "</"+attribute.getTagName()+">\n");
	        	 }
					/*
					 * for (HashMap<String, String> attribute : chartAttrVb.getGenericAttrLst()) {
					 * String value = ValidationUtil.isValid(attribute.get("TAG_VALUE")) ?
					 * attribute.get("TAG_VALUE") : attribute.get("DEFAULT_VALUE");
					 * if("Y".equalsIgnoreCase(value)) value = "1"; else if
					 * ("N".equalsIgnoreCase(value)) value = "0";
					 * writer.append("<"+attribute.get("TAG_NAME")+">" +value+
					 * "</"+attribute.get("TAG_NAME")+">\n"); }
					 */
	        	writer.append("</GenericAttributes>\n");
	        }
	        
		} catch(Exception e) {
			e.printStackTrace();
			return null;
		}
     return writer.toString();
 }
	@SuppressWarnings("unchecked")
	public ExceptionCode saveDashboardTiles(DashboardTabVb  tabVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(tabVb.getTileDetails() != null && tabVb.getTileDetails().size() > 0) {
				if(getDashboardTilesCount(tabVb, Constants.WIP,true) > 0)
					deleteDashboardTiles(tabVb,Constants.WIP);
				if(getDashboardDrillDownTilesCount(tabVb, Constants.WIP,true) > 0)
					delDashboardTilesDrillDown(tabVb, Constants.WIP);
				for(DashboardTilesVb tileVb : tabVb.getTileDetails()) {
					String tilePropXml = "";
					tileVb.setTabId(tabVb.getTabId());
					tileVb.setDashboardId(tabVb.getDashboardId());
					if("T".equalsIgnoreCase(tileVb.getTileType())) {
						if(tileVb.getPlaceHolderLst() != null && tileVb.getPlaceHolderLst().size() > 0) {
							tileVb.setPlaceHolderCnt(tileVb.getPlaceHolderLst().size());
							tilePropXml = generateSingletonPropAttr(tileVb);
						}
					} else if("C".equalsIgnoreCase(tileVb.getTileType())) {
						tilePropXml = generateChartPropAttr(tileVb);
					} else if("G".equalsIgnoreCase(tileVb.getTileType())) {
						tilePropXml = generateGridPropAttr(tileVb);
					}
					//tilePropXml = ValidationUtil.reverseHtmlCompliantStringToStandardString(tilePropXml);
					tileVb.setPropertyAttr(tilePropXml);
					if(!ValidationUtil.isValid(tileVb.getPropertyAttr())){
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Generating Property Attr for the "
								+ "Tile Id["+tileVb.getTileId()+ " - "+tileVb.getTileCaption()+ "]");
						throw buildRuntimeCustomException(exceptionCode);
					}
					if(tileVb.getDynamicFiltersMap() != null && tileVb.getDynamicFiltersMap().size() > 0) 
						tileVb.setDynamicFilters(formDynamicFiltersXml(tileVb.getDynamicFiltersMap()));
					tileVb.setRecordIndicator(tabVb.getRecordIndicator());
					int tileRetVal = insertDashboardTilesPend(tileVb);
					if(tileRetVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Inserting into Dashboard Tiles for the "
								+ "Tile Id["+tileVb.getTileId()+ " - "+tileVb.getTileCaption()+ "]");
						throw buildRuntimeCustomException(exceptionCode);
					}
					if(tileVb.getDrillDownFlag()) {
						exceptionCode = saveDrillDownTilesConfig(tileVb);
						if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
							throw buildRuntimeCustomException(exceptionCode);
						}
					}
				}
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	
	public ExceptionCode publishDashboardTiles(DashboardTabVb  tabVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<DashboardTilesVb> dashboardTilesList = getDashboardTiles(tabVb,Constants.WIP);
			if (dashboardTilesList != null && dashboardTilesList.size() > 0) {
				deleteDashboardTiles(tabVb, Constants.STATUS_ZERO);
				if(getDashboardDrillDownTilesCount(tabVb, Constants.STATUS_ZERO,true) > 0)
					delDashboardTilesDrillDown(tabVb, Constants.STATUS_ZERO);
				for(DashboardTilesVb tileVb : dashboardTilesList) {
					tileVb.setDashboardId(tabVb.getDashboardId());
					tileVb.setDbStatus(0);
					tileVb.setRecordIndicator(Constants.STATUS_ZERO);
					if(!ValidationUtil.isValid(tileVb.getQueryId())) {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Query Id is not Configured for the "
								+ "Tile Id["+tileVb.getTileId()+ " - "+tileVb.getTileCaption()+ "]! Unable to Publish.. Contact System Admin!!");
						throw buildRuntimeCustomException(exceptionCode);
					}
					int tileRetVal = insertDashboardTilesAppr(tileVb);
					if (tileRetVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Publishing Dashboard Tiles for the "
								+ "Tile Id["+tileVb.getTileId()+ " - "+tileVb.getTileCaption()+ "]");
						throw buildRuntimeCustomException(exceptionCode);
					}
				}
				List<DashboardTilesVb> drillDownTilesLst = getDashboardDrillDownTiles(tabVb,Constants.WIP);
				if(drillDownTilesLst != null && !drillDownTilesLst.isEmpty()) {
					exceptionCode = publishDashboardDrillDown(drillDownTilesLst,Constants.WIP);
				}
				deleteDashboardTiles(tabVb, Constants.WIP);
				delDashboardTilesDrillDown(tabVb, Constants.WIP);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Dashboard Tiles not Maintained! Unable to Publish.. Contact System Admin!!");
				throw buildRuntimeCustomException(exceptionCode);
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	public int rejectDashboardTiles(DashboardVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES";
			
			String query = "DELETE FROM "+tableName+" WHERE DASHBOARD_ID = ?";
			Object[] args = {vObject.getDashboardId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARD_TILES...!!");
			return 0;
		}
	}
	public String generateGridPropAttr(DashboardTilesVb dashboardTilesVb) {
		 StringWriter writer = new StringWriter();
		try {
			List<ColumnHeadersVb> columnHeaderLst = dashboardTilesVb.getGridColumnSet();
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
	        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

	        Document doc = dBuilder.newDocument();

	        Element rootElement = doc.createElement("COLUMNS");
	        doc.appendChild(rootElement);
	        
	        Element columnCountElement = doc.createElement("COLUMN_COUNT");
	        columnCountElement.appendChild(doc.createTextNode(String.valueOf(columnHeaderLst.size())));
	        rootElement.appendChild(columnCountElement);
	        
	        Optional.ofNullable(dashboardTilesVb.getDdKeyColName())
	        .filter(ValidationUtil::isValid)
	        .ifPresent(ddKeyColName -> {
	            Element drillDownKeyEle = doc.createElement("DRILLDOWN_KEY");
	            drillDownKeyEle.appendChild(doc.createTextNode(ddKeyColName));
	            rootElement.appendChild(drillDownKeyEle);
	        });
	        Optional.ofNullable(dashboardTilesVb.getParentKeyColName())
	        .filter(ValidationUtil::isValid)
	        .ifPresent(parentKeyColName -> {
	            Element parentKeyEle = doc.createElement("PARENT_KEY");
	            parentKeyEle.appendChild(doc.createTextNode(parentKeyColName));
	            rootElement.appendChild(parentKeyEle);
	        });
	        
	        for (int i = 0; i < columnHeaderLst.size(); i++) {
	            String placeholderName = "COLUMN" + (i + 1);
	            ColumnHeadersVb colHeaderVb = columnHeaderLst.get(i); // Access the current SingletonTileVb object

	            Element placeholderElement = doc.createElement(placeholderName);
	            rootElement.appendChild(placeholderElement);
	            
	            createElement(doc, placeholderElement, "LABLE_ROW_NUM", ""+colHeaderVb.getLabelRowNum());
	            createElement(doc, placeholderElement, "LABLE_COL_NUM", ""+colHeaderVb.getLabelColNum());
	            createElement(doc, placeholderElement, "CAPTION", colHeaderVb.getCaption());
	            createElement(doc, placeholderElement, "COL_TYPE", colHeaderVb.getColType());
	            createElement(doc, placeholderElement, "ROW_SPAN", ""+colHeaderVb.getRowspan());
	            createElement(doc, placeholderElement, "COL_SPAN", ""+colHeaderVb.getColspan());
	           /* createElement(doc, placeholderElement, "SOURCE_COLUMN",colHeaderVb.getDbColumnName());*/
	           createElement(doc, placeholderElement, "SOURCE_COLUMN", "PF".equalsIgnoreCase(colHeaderVb.getColType())
	        		   || "UF".equalsIgnoreCase(colHeaderVb.getColType()) ? 
	        		   colHeaderVb.getDbColumnName()+"_"+i : colHeaderVb.getDbColumnName());
	            String ddLabelFlag = "N";
	            if(colHeaderVb.getDrillDownLabel()) ddLabelFlag = "Y";
	            createElement(doc, placeholderElement, "DRILLDOWN_LABEL_FLAG",ddLabelFlag);
	            createElement(doc, placeholderElement, "SCALING", ""+colHeaderVb.getScalingFactor());
	            createElement(doc, placeholderElement, "DECIMALCNT", colHeaderVb.getDecimalCnt());
	            createElement(doc, placeholderElement, "COLUMN_WIDTH", colHeaderVb.getColumnWidth());
	            createElement(doc, placeholderElement, "GROUPING_FLAG", colHeaderVb.getGroupingFlag());
	            createElement(doc, placeholderElement, "FREEZE_COLUMN", colHeaderVb.getFreezeColumn());
	            createElement(doc, placeholderElement, "FONT_COLOR", colHeaderVb.getFontColor());
	            createElement(doc, placeholderElement, "FONT_SIZE", colHeaderVb.getFontSize());
	            createElement(doc, placeholderElement, "FONT_STYLE", colHeaderVb.getFontStyle());
	            createElement(doc, placeholderElement, "BG_COLOR", colHeaderVb.getBgColor());
	            createElement(doc, placeholderElement, "SUM_FLAG", colHeaderVb.getSumFlag());
	            createElement(doc, placeholderElement, "SHOW_ABSOLUTE", colHeaderVb.getShowAbsolute());
	            createElement(doc, placeholderElement, "DISPLAY_ORDER", colHeaderVb.getDisplayOrder());
	            createElement(doc, placeholderElement, "PREFIX", ValidationUtil.isValid(colHeaderVb.getPrefix()) ? colHeaderVb.getPrefix() : "");
	            createElement(doc, placeholderElement, "SUFFIX", ValidationUtil.isValid(colHeaderVb.getSuffix()) ? colHeaderVb.getSuffix() : "");
	            if(ValidationUtil.isValid(colHeaderVb.getColType()) && "UF".equalsIgnoreCase(colHeaderVb.getColType()) || "PF".equalsIgnoreCase(colHeaderVb.getColType())) {
	            	createElement(doc, placeholderElement, "FORMULA", colHeaderVb.getFormula());
	            	createElement(doc, placeholderElement, "FORMULA_ID", colHeaderVb.getFormulaId());
	            }
	            if(colHeaderVb.getCondFormatLst() != null && !colHeaderVb.getCondFormatLst().isEmpty()) {
					ExceptionCode exceptionCode = generateConditionalFormatting(doc,placeholderElement,colHeaderVb.getCondFormatLst());
					/*
					 * if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) { return
					 * exceptionCode; }
					 */
					 
	            }
	        }

	        TransformerFactory transformerFactory = TransformerFactory.newInstance();
	        Transformer transformer = transformerFactory.newTransformer();
	        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
	        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4"); // Set indentation amount
	        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
	        DOMSource domSource = new DOMSource(doc);
	       
	        StreamResult result = new StreamResult(writer);
	        transformer.transform(domSource, result);
		} catch(Exception e) {
			e.printStackTrace();
			return null;
		}
		return writer.toString();
	}
	public ExceptionCode generateConditionalFormatting(Document doc, Element placeholderElement, List<PrdSsbiConditionalFormatVb> condFormatLst) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        // Create the CONDITION_FORMAT element and append it to the placeholderElement (not rootElement)
	        Element condFormatElement = doc.createElement("CONDITION_FORMAT");
	        placeholderElement.appendChild(condFormatElement);

	        for (int i = 0; i < condFormatLst.size(); i++) {
	            String ruleName = "RULE" + (i + 1);
	            PrdSsbiConditionalFormatVb condFormatVb = condFormatLst.get(i); // Access the current conditional format object

	            Element ruleElement = doc.createElement(ruleName);
	            condFormatElement.appendChild(ruleElement);

	            createElement(doc, ruleElement, "OPERATION1", "" + condFormatVb.getOperation1());
	            createElement(doc, ruleElement, "COND_VAL1", "" + condFormatVb.getValue1());
	            if (ValidationUtil.isValid(condFormatVb.getOperand())) {
	                createElement(doc, ruleElement, "OPERAND", condFormatVb.getOperand());
	                createElement(doc, ruleElement, "OPERATION2", "" + condFormatVb.getOperation2());
	                createElement(doc, ruleElement, "COND_VAL2", "" + condFormatVb.getValue2());
	            }
	            createElement(doc, ruleElement, "FONT_COLOR", condFormatVb.getFontColor());
	            createElement(doc, ruleElement, "BG_COLOR", "" + condFormatVb.getBgColor());
	            createElement(doc, ruleElement, "ICON", "" + condFormatVb.getIcon());
	        }

	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	public String formDynamicFiltersXml(LinkedHashMap<String, String> dynamicFiltersMap) {
		try {
			StringBuilder dynamicFilterXml = new StringBuilder();
			for (Map.Entry<String, String> entry : dynamicFiltersMap.entrySet()) {
				String[] filterVal = entry.getValue().split("!@#");
				if(filterVal != null && filterVal.length > 0) {
					dynamicFilterXml.append("<"+entry.getKey()).append(">\n")
                    .append("    <FILTER_NAME>").append(filterVal[0]).append("</FILTER_NAME>\n")
                    .append("    <FILTER_VALUE>#PROMPT_VALUE_").append(filterVal[1]).append("#</FILTER_VALUE>\n")
                    .append("</"+entry.getKey()).append(">\n");
				}
			}
			return dynamicFilterXml.toString();
		} catch(Exception e) {
			return "";
		}
	}
	private ExceptionCode saveDrillDownTilesConfig(DashboardTilesVb tileVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String tilePropXml = "";
			for(DashboardTilesVb drillDownVb : tileVb.getDrillDownlst()) {
				drillDownVb.setDashboardId(tileVb.getDashboardId());
				drillDownVb.setTabId(tileVb.getTabId());
				drillDownVb.setParentSequence(tileVb.getTileSequence());
				if("C".equalsIgnoreCase(drillDownVb.getTileType())) {
					tilePropXml = generateChartPropAttr(drillDownVb);
				} else if("G".equalsIgnoreCase(drillDownVb.getTileType())) {
					tilePropXml = generateGridPropAttr(drillDownVb);
				}
				drillDownVb.setPropertyAttr(tilePropXml);
				if(!ValidationUtil.isValid(drillDownVb.getPropertyAttr())){
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Generating Property Attr for the "
							+ "Drill Down Tile Id["+drillDownVb.getTileId()+ " - "+drillDownVb.getTileCaption()+ "]");
					throw buildRuntimeCustomException(exceptionCode);
				}
				if(drillDownVb.getDynamicFiltersMap() != null && drillDownVb.getDynamicFiltersMap().size() > 0) 
					drillDownVb.setDynamicFilters(formDynamicFiltersXml(drillDownVb.getDynamicFiltersMap()));
				drillDownVb.setRecordIndicator(tileVb.getRecordIndicator());
				int retVal = insertDashboardDrillDownTiles(drillDownVb,Constants.WIP);
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Saving Dashboard Drill Down Tile for the "
							+ "Tile Id["+tileVb.getTileId()+ " - "+tileVb.getTileCaption()+ "]");
					throw buildRuntimeCustomException(exceptionCode);
				} else {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				}
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode publishDashboardDrillDown(List<DashboardTilesVb> drillDownTilesLst,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			for(DashboardTilesVb drillDownVb : drillDownTilesLst) {
				drillDownVb.setDbStatus(0);
				drillDownVb.setRecordIndicator(Constants.STATUS_ZERO);
				if(!ValidationUtil.isValid(drillDownVb.getQueryId())) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Query Id is not Configured for the "
							+ "Tile Id["+drillDownVb.getTileId()+ " - "+drillDownVb.getTileCaption()+ "]! Unable to Publish.. Contact System Admin!!");
					throw buildRuntimeCustomException(exceptionCode);
				}
				int retVal = insertDashboardDrillDownTiles(drillDownVb,Constants.STATUS_ZERO);
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Publishing Dashboard Drill Down Tiles for the "
							+ "Tile Id["+drillDownVb.getTileId()+ " - "+drillDownVb.getTileCaption()+ "]");
					throw buildRuntimeCustomException(exceptionCode);
				}
			}
		}  catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public int insertDashboardDrillDownTiles(DashboardTilesVb vObject,int status){
		setServiceDefaults();
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_DD_PEND";
		else
			tableName = "PRD_DASHBOARD_TILES_DD";
		String sql = "INSERT INTO "+tableName+" (DASHBOARD_ID, TAB_ID, SEQUENCE, PARENT_SEQUENCE, TILE_ID, TILE_CAPTION,  "
					+ " TILE_TYPE, QUERY_ID, CHART_TYPE_AT, CHART_TYPE, DRILL_DOWN_FLAG, STATUS_NT, STATUS, "
					+ " RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, "
					+ " DATE_CREATION, TILE_PROPERTY_XML,GRID_STYLE, DYNAMIC_FILTER) "												
					+ " Values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getTabId(),vObject.getTileSequence(),vObject.getParentSequence(),
				vObject.getTileId(),vObject.getTileCaption(),vObject.getTileType(),vObject.getQueryId(),
				vObject.getChartTypeAt(),vObject.getChartType(),vObject.getDrillDownFlag(),
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),vObject.getPropertyAttr(),
				vObject.getGridStyle(),vObject.getDynamicFilters()};
		 return getJdbcTemplate().update(sql,args);
	}
	public List getDashboardDrillDownTiles(DashboardTabVb vObject,int status) {
		String tableName = "";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_DD_PEND";
		else
			tableName = "PRD_DASHBOARD_TILES_DD";
		
		String sql = "SELECT  DASHBOARD_ID,TAB_ID,SEQUENCE,PARENT_SEQUENCE,TILE_ID,TILE_CAPTION,TILE_TYPE,QUERY_ID,				"
				+ " CHART_TYPE_AT,CHART_TYPE,DRILL_DOWN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT,		"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,	"
				+ " TILE_PROPERTY_XML,GRID_STYLE,DYNAMIC_FILTER,CHART_FAMILY  						"
				+ " FROM "+tableName+"													"
				+ " WHERE DASHBOARD_ID  = ? and TAB_ID = ?  ";
		Object[] args = {vObject.getDashboardId(),vObject.getTabId()};
		return getJdbcTemplate().query(sql, args,getDrillDownTilesMapper());
	}
	private RowMapper getDrillDownTilesMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardTilesVb vObject = new DashboardTilesVb();
				vObject.setDashboardId(rs.getString("Dashboard_Id"));
				vObject.setTabId(rs.getString("TAB_ID"));
				vObject.setTileSequence(rs.getInt("SEQUENCE"));
				vObject.setTileId(rs.getString("TILE_ID"));
				vObject.setTileCaption(rs.getString("TILE_CAPTION"));
				vObject.setTileType(rs.getString("TILE_TYPE"));
				vObject.setQueryId(rs.getString("QUERY_ID"));
				vObject.setChartTypeAt(rs.getInt("CHART_TYPE_AT"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				if(ValidationUtil.isValid(rs.getString("DRILL_DOWN_FLAG")) && "Y".equalsIgnoreCase(rs.getString("DRILL_DOWN_FLAG")))
					vObject.setDrillDownFlag(true);
				else
					vObject.setDrillDownFlag(false);
				vObject.setTileCaption(rs.getString("TILE_CAPTION"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setVerifier(rs.getLong("VERIFIER"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setPropertyAttr (rs.getString("TILE_PROPERTY_XML"));
				vObject.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				vObject.setGridStyle(rs.getString("GRID_STYLE"));
				vObject.setDynamicFilters(rs.getString("DYNAMIC_FILTER"));
				vObject.setChartFamily(rs.getString("CHART_FAMILY"));
				return vObject;
			}
		};
		return mapper;
	}
}
