/**
 * Author : Deepak.s
 */
package com.vision.dao;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.exception.ExceptionCodeHandler;
import com.vision.util.ChartUtils;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.ColumnHeadersVb;
import com.vision.vb.DashboarUserDefVb;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardTilesVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.DrillDownDetailVb;
import com.vision.vb.ExportVb;
import com.vision.vb.GridResultVb;
import com.vision.vb.HashVariablesVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.PromptTreeVb;
import com.vision.vb.ReportsVb;
import com.vision.vb.VisionUsersVb;

@Component
public class DashboardsDao extends AbstractDao<DashboardVb> {
	@Autowired
	CommonDao commonDao;
	@Value("${app.clientName}")
	private String clientName;
	@Value("${app.productName}")
	private String productName;
	@Value("${app.databaseType}")
	private String databaseType;
	@Autowired
	ChartUtils chartUtils;
	@Autowired
	ReportsDao reportsDao;
	@Autowired
	CommonApiDao commonApiDao;
	
	public DashboardVb getDashboardDetail(DashboardVb dObj,int status) {
		setServiceDefaults();
		DashboardVb dashboardVb = new DashboardVb();
		String query = "";
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP) {
				query = " SELECT t1.Dashboard_Id,Dashboard_Name,Total_Tabs,Data_Source_Ref,Filter,Filter_Ref_Code,"
						+ "  "+getDbFunction("NVL", null)+"((Select Min(t2.DS_Theme) from PRD_USER_Dashboard_Theme t2 where t2.dashboard_ID=t1.dashboard_ID and t2.vision_ID= ?),t1.DS_THEME) DS_THEME,"
						+ "  t1.DS_THEME_AT,t1.DASHBOARD_GROUP ,t1.RECORD_INDICATOR, "
						+ " (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 8001 AND NUM_SUB_TAB = t1.RECORD_INDICATOR) RECORD_INDICATOR_DESC "
						+ " from PRD_DASHBOARDS_PEND t1 where Dashboard_ID = ? ";
			}else {
				query = " SELECT t1.Dashboard_Id,Dashboard_Name,Total_Tabs,Data_Source_Ref,Filter,Filter_Ref_Code,"
						+ "  "+getDbFunction("NVL", null)+"((Select Min(t2.DS_Theme) from PRD_USER_Dashboard_Theme t2 where t2.dashboard_ID=t1.dashboard_ID and t2.vision_ID= ?),t1.DS_THEME) DS_THEME,"
						+ "  t1.DS_THEME_AT ,t1.DASHBOARD_GROUP,t1.RECORD_INDICATOR, "
						+ " (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 8001 AND NUM_SUB_TAB = t1.RECORD_INDICATOR) RECORD_INDICATOR_DESC "
						+ "  from PRD_DASHBOARDS t1 where Dashboard_ID = ? ";
			}
			Object args[] = {CustomContextHolder.getContext().getVisionId(),dObj.getDashboardId()};
			List<DashboardVb> list = getJdbcTemplate().query(query, args,getDashboardDetMapper());
			return (list != null && list.size() > 0) ? list.get(0) : dashboardVb;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting Dashboard Detail...!!");
			return dashboardVb;
		}
	}

	private RowMapper getDashboardDetMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardVb vObject = new DashboardVb();
				vObject.setDashboardId(rs.getString("Dashboard_Id"));
				vObject.setDashboardName(rs.getString("Dashboard_Name"));
				vObject.setTotalTabs(rs.getString("Total_Tabs"));
				vObject.setDataSourceRef(rs.getString("Data_Source_Ref"));
				vObject.setFilterFlag(rs.getString("Filter"));
				vObject.setFilterRefCode(rs.getString("Filter_Ref_Code"));
				vObject.setDashboardTheme(rs.getString("DS_THEME"));
				vObject.setDashboardThemeAT(rs.getInt("DS_THEME_AT"));
				vObject.setDashboardGroup(rs.getString("DASHBOARD_GROUP"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				return vObject;
			}
		};
		return mapper;
	}

	public List<DashboardTabVb> getDashboardTabDetails(DashboardVb dObj,int status) {
		setServiceDefaults();
		List<DashboardTabVb> collTemp = null;
		try {
			String query = "";
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP) {
				query = " Select Tab_ID,Tab_Name,Template_ID,Themes from PRD_DASHBOARD_TABS_PEND where Status = 0 and Dashboard_id= ?  order by Tab_Sequence ";
			}else {
				query = " Select Tab_ID,Tab_Name,Template_ID,Themes from PRD_DASHBOARD_TABS where Status = 0 and Dashboard_id= ?  order by Tab_Sequence ";
			}
			Object args[] = {dObj.getDashboardId()};
			collTemp = getJdbcTemplate().query(query,args,getDashboardTabMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting Dashboard Detail...!!");
			return null;
		}
	}

	private RowMapper getDashboardTabMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardTabVb vObject = new DashboardTabVb();
				vObject.setTabId(rs.getString("Tab_ID"));
				vObject.setTabName(rs.getString("Tab_Name"));
				vObject.setTemplateId(rs.getString("Template_ID"));
				vObject.setThemes(rs.getString("Themes"));
				return vObject;
			}
		};
		return mapper;
	}

	public List<DashboardTilesVb> getDashboardTileDetails(DashboardTabVb dObj,Boolean exportFlag,int status) {
		setServiceDefaults();
		List<DashboardTilesVb> collTemp = null;
		String tileType = "";
		String tableName = "";
		if(exportFlag)
			tileType = " AND TILE_TYPE = 'G'";
		try {
			String query = "";
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES";
			query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,"+
					" (select min(DESCRIPTION) QUERY_DESC from prd_query_config where t1.Query_ID = data_ref_id ) QUERY_DESC,"+
					" TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,SCALING_FACTOR,"
					+ "TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,DOUBLE_WIDTH_FLAG,Transition_Effect,"
					+ " CHART_FAMILY,EXT_CONNECTION,DYNAMIC_FILTER,GRID_STYLE, "
					+ "Theme,PARENT_SEQUENCE,RECORD_INDICATOR from "+tableName+" T1 where Dashboard_ID = ? "
				    + " and Tab_ID = ? "+tileType+" Order by Sequence ";
			Object args[] = { dObj.getDashboardId(),dObj.getTabId()};
			collTemp = getJdbcTemplate().query(query, args,getDashboardTileMapper(true));
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	private RowMapper getDashboardTileMapper(Boolean parentTileFlag) {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardTilesVb vObject = new DashboardTilesVb();
				vObject.setDashboardId(rs.getString("Dashboard_ID"));
				vObject.setTabId(rs.getString("Tab_ID"));
				vObject.setTileId(rs.getString("Tile_ID"));
				vObject.setTileCaption(rs.getString("Tile_Caption"));
				vObject.setTileSequence(rs.getInt("Sequence"));
				vObject.setQueryId(rs.getString("Query_ID"));
				vObject.setQueryDesc(rs.getString("QUERY_DESC"));
				vObject.setTileType(rs.getString("TILE_TYPE"));
				vObject.setPropertyAttr(rs.getString("TILE_PROPERTY_XML"));
				vObject.setPlaceHolderCnt(rs.getInt("PLACE_HOLDER_COUNT"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				if ("Y".equalsIgnoreCase(rs.getString("DRILL_DOWN_FLAG"))) {
					vObject.setDrillDownFlag(true);
				} else {
					vObject.setDrillDownFlag(false);
				}
				//vObject.setSubTiles(rs.getString("SUB_TILES"));
				vObject.setTransitionEffect(rs.getString("Transition_Effect"));
				vObject.setTheme(rs.getString("Theme"));
				vObject.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				vObject.setChartFamily(rs.getString("CHART_FAMILY"));
				vObject.setExternalConnection(rs.getString("EXT_CONNECTION"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				if(parentTileFlag)
					vObject.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				vObject.setDynamicFilters(rs.getString("DYNAMIC_FILTER"));
				vObject.setGridStyle(rs.getString("GRID_STYLE"));
				return vObject;
			}
		};
		return mapper;
	}
	public List getTileDrillDownDetails(DashboardTilesVb vObject,int status) {
		setServiceDefaults();
		List<DashboardTilesVb> collTemp = null;
		String tableName = "";
		try {
			String query = "";
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_DD_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES_DD";
			query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,"
					+ " (select DESCRIPTION QUERY_DESC from prd_query_config where t1.Query_ID = data_ref_id ) QUERY_DESC,"
					+ " TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,"
					+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,'' Transition_Effect,Theme,PARENT_SEQUENCE,"
					+ " CHART_FAMILY,EXT_CONNECTION,RECORD_INDICATOR,DYNAMIC_FILTER,GRID_STYLE  "
					+ " from "+tableName+" T1"
					+ " where Dashboard_ID = ? and Tab_ID = ? and Parent_Sequence = ? ";
			Object args[] = {vObject.getDashboardId(),vObject.getTabId(),vObject.getTileSequence()};
			collTemp = getJdbcTemplate().query(query,args, getDashboardTileMapper(false));
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	public List<DashboardTilesVb> getTileDrillDownDetailsforExport(String dashboardId, String tabId, int parentSequence) {
		setServiceDefaults();
		List<DashboardTilesVb> collTemp = null;
		try {
			String query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,"
					+ " (select DESCRIPTION QUERY_DESC from prd_query_config where t1.Query_ID = data_ref_id ) QUERY_DESC,"
					+ " TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,"
					+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,DOUBLE_WIDTH_FLAG,'' Transition_Effect,Theme,PARENT_SEQUENCE,"
					+ " CHART_FAMILY,EXT_CONNECTION,RECORD_INDICATOR,DYNAMIC_FILTER,GRID_STYLE "
					+ " from PRD_DASHBOARD_TILES_DD T1"
					+ " where Dashboard_ID = ? and Tab_ID = ? and Parent_Sequence = ?  and tile_type = ? ";
				Object args[] = {dashboardId,tabId,parentSequence,"G"};
				collTemp = getJdbcTemplate().query(query,args, getDashboardTileMapper(false));
				return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	
	public ExceptionCode getGridData(DashboardTilesVb vObject,ExceptionCode exceptionCode) throws SQLException{
		setServiceDefaults();
		String orginalQuery = "";
		String colHeaderXml = "";
		try {
			exceptionCode = getColumnHeadersList(exceptionCode, vObject);
			if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION)
				return exceptionCode;
        	vObject = (DashboardTilesVb) exceptionCode.getResponse();
        	ReportsVb reportsVb = (ReportsVb) exceptionCode.getResponse1();
			
        	GridResultVb gridResultVb = new GridResultVb();
			BeanUtils.copyProperties(vObject, gridResultVb);
			
			orginalQuery = reportsVb.getFinalExeQuery();
			gridResultVb.setDdKeyColName(CommonUtils.getXmlTagValue(colHeaderXml, "DRILLDOWN_KEY"));
			gridResultVb.setParentKeyColName(CommonUtils.getXmlTagValue(colHeaderXml, "PARENT_KEY"));
			reportsVb.setDdKeyColName(gridResultVb.getDdKeyColName());
			reportsVb.setParentKeyColName(gridResultVb.getParentKeyColName());
			ArrayList datalst = new ArrayList();
			ArrayList totalLst = new ArrayList();
			reportsVb.setFinalExeQuery(orginalQuery);
			reportsVb.setTotalRows(vObject.getTotalRows());
			//Temporary Solution used only for export. need a change -Deepak
			if(vObject.getMaxRecords() != 20000)
				reportsVb.setMaxRecords(1000);
			else
				reportsVb.setMaxRecords(vObject.getMaxRecords());
			reportsVb.setObjectType(Constants.GRID);
			reportsVb.setCurrentLevel(Integer.toString(vObject.getCurrentPage()));
			reportsVb.setColumnHeaderslst(vObject.getGridColumnSet());
			reportsVb.setScalingFactor(vObject.getScalingFactor());
			//Fetching Data
			exceptionCode = reportsDao.getResultData(reportsVb,false);
			if(exceptionCode.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				return exceptionCode;
			}
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				reportsVb = (ReportsVb)exceptionCode.getResponse();
				datalst = (ArrayList)reportsVb.getGridDataSet();
				totalLst = (ArrayList)reportsVb.getTotal();
			}		
			if(datalst == null && datalst.isEmpty()) {
				exceptionCode =  getResultObject(Constants.NO_RECORDS_FOUND);
				return exceptionCode;
			}
			
			gridResultVb.setGridDataSet(datalst);
			gridResultVb.setTotalLst(totalLst);
			exceptionCode.setResponse(gridResultVb);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setErrorMsg("successful operation");
			return exceptionCode;
		} catch(Exception ex){
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		} 
		return exceptionCode;
	}

	public String getReportQuery(String reportId) {
		setServiceDefaults();
		String strQueryAppr = new String("Select QUERY from PRD_QUERY_CONFIG where Report_ID = ? ");
		Object args[] = {reportId};
		try {
			String i = getJdbcTemplate().queryForObject(strQueryAppr, args, String.class);
			return i;
		} catch (Exception ex) {
			return "";
		}
	}

	public LinkedHashMap<String, String> getDashboardFilterValue(String sourceQuery) {
		ResultSetExtractor mapper = new ResultSetExtractor() {
			public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
				ResultSetMetaData metaData = rs.getMetaData();
				LinkedHashMap<String, String> filterMap = new LinkedHashMap<String, String>();
				while (rs.next()) {
					filterMap.put(rs.getString(1), rs.getString(2));
				}
				return filterMap;
			}
		};
		return (LinkedHashMap<String, String>) getJdbcTemplate().query(sourceQuery, mapper);
	}

	public String getDashboardDefaultValue(String sourceQuery) {
		ResultSetExtractor mapper = new ResultSetExtractor() {
			String defaultValue = "";

			public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
				ResultSetMetaData metaData = rs.getMetaData();
				while (rs.next()) {
					defaultValue = rs.getString(1);
				}
				return defaultValue;
			}
		};
		return (String) getJdbcTemplate().query(sourceQuery, mapper);
	}


	// V1.02 Version New Features
	public List<AlphaSubTabVb> getDashboadList(String dashboardGroup, String applicationId) throws DataAccessException {
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		String sql = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql = " Select t2.DASHBOARD_ID,t2.DASHBOARD_NAME from PRD_DASHBOARD_ACCESS t1,PRD_DASHBOARDS t2 "
				+ " where t1.Dashboard_ID  = t2.DASHBOARD_ID and T1.USER_GROUP||'-'||T1.USER_PROFILE = ? "
				+ " AND T2.APPLICATION_ID  = ? AND  T2.Dashboard_Group = ? AND T1.PRODUCT_NAME = T2.APPLICATION_ID ";
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			sql = " Select t2.DASHBOARD_ID,t2.DASHBOARD_NAME from PRD_DASHBOARD_ACCESS t1,PRD_DASHBOARDS t2 "
				+ " where t1.Dashboard_ID  = t2.DASHBOARD_ID and T1.USER_GROUP+'-'+T1.USER_PROFILE = ? "
				+ " AND T2.APPLICATION_ID  = ? AND  T2.Dashboard_Group = ? AND T1.PRODUCT_NAME = T2.APPLICATION_ID ";
		}
				
		Object[] lParams = new Object[3];
		lParams[0] = visionUsersVb.getUserGrpProfile();
		lParams[1] = applicationId;
		lParams[2] = dashboardGroup;
		return getJdbcTemplate().query(sql, lParams, getDashboardMapper());
	}

	protected RowMapper getDashboardMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaSubTab(rs.getString("Dashboard_ID"));
				alphaSubTabVb.setDescription(rs.getString("Dashboard_Name"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}

	public String getTilePropertyXml(DashboardTilesVb dObj) {
		String query = "";
		String tilePropertyXml = "";
		try {
			String tableName = "PRD_DASHBOARD_TILES";
			String ddTableName = "PRD_DASHBOARD_TILES_DD";
			if(dObj.getRecordIndicator() == Constants.WIP || dObj.getRecordIndicator() == Constants.PUBLISHED_WIP) {
				tableName = "PRD_DASHBOARD_TILES_PEND";
				ddTableName = "PRD_DASHBOARD_TILES_DD_PEND";
			}
			
			if (!dObj.getIsDrillDown()) {
				
				query = "SELECT TILE_PROPERTY_XML FROM "+tableName+" WHERE DASHBOARD_ID  = ?"
						+ " AND TAB_ID  = ? AND SEQUENCE = ? ";
				Object[] lParams = new Object[3];
				lParams[0] = dObj.getDashboardId();
				lParams[1] = dObj.getTabId();
				lParams[2] = dObj.getTileSequence();
				
				tilePropertyXml = getJdbcTemplate().queryForObject(query, lParams,String.class);
			}else {
				query = "SELECT TILE_PROPERTY_XML FROM "+ddTableName+" WHERE DASHBOARD_ID  = ?"
						+ " AND TAB_ID  = ? AND SEQUENCE = ? AND PARENT_SEQUENCE = ?";
				Object[] lParams = new Object[4];
				lParams[0] = dObj.getDashboardId();
				lParams[1] = dObj.getTabId();
				lParams[2] = dObj.getTileSequence();
				lParams[3] = dObj.getParentSequence();
				tilePropertyXml = getJdbcTemplate().queryForObject(query, lParams,String.class);
			}
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
		return tilePropertyXml;
	}
	public int savedThemeExists(String dashboardId){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "SELECT COUNT(1) FROM PRD_DASHBOARD_USER_DEF WHERE DASHBOARD_ID = ? AND VISION_ID = ? ";	
			Object[] args = {dashboardId,intCurrentUserId};
			retVal= getJdbcTemplate().queryForObject(query,args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_USER_WIDGETS...!!");
			return 0;
		}
	}
	public int saveDashboardUserSefExists(DashboardTilesVb dObj,Boolean ddFlag){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			if(!ddFlag)
				dObj.setParentSequence(0);
			query = "SELECT COUNT(1) FROM PRD_DASHBOARDS_USER_DET WHERE DASHBOARD_ID = ? AND VISION_ID = ? "
					+ " AND TAB_ID = ? AND SEQUENCE = ? AND PARENT_SEQUENCE = ? and TILE_ID = ?	";	
			Object[] args = {dObj.getDashboardId(),intCurrentUserId,dObj.getTabId(),dObj.getTileSequence(),dObj.getParentSequence(),dObj.getTileId()};
			retVal= getJdbcTemplate().queryForObject(query,args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_USER_WIDGETS...!!");
			return 0;
		}
	}
	public int deleteDashboardThemeExists(DashboarUserDefVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "DELETE FROM PRD_DASHBOARD_USER_DEF WHERE DASHBOARD_ID = ? AND VISION_ID = ? ";	
			Object[] args = {dObj.getDashboardId(),intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleteing into the PRD_DASHBOARD_USER_DEF...!!");
			return 0;
		}
	}
	public int saveDashboardTheme(DashboarUserDefVb dObj) {
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_DASHBOARD_USER_DEF (VISION_ID, DASHBOARD_ID,  DS_THEME,  "+
					" PROMPT_VALUE_1,PROMPT_VALUE_2,PROMPT_VALUE_3,PROMPT_VALUE_4,PROMPT_VALUE_5, "+
					" PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10, "+
					" STATUS,RECORD_INDICATOR,MAKER,VERIFIER,DATE_LAST_MODIFIED,DATE_CREATION) "+
					"Values (?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+")";	

			Object[] args = {intCurrentUserId,dObj.getDashboardId(),dObj.getDsTheme(),
					dObj.getPromptValue1(),dObj.getPromptValue2(),dObj.getPromptValue3(),dObj.getPromptValue4(),dObj.getPromptValue5(),
					dObj.getPromptValue6(),dObj.getPromptValue7(),dObj.getPromptValue8(),dObj.getPromptValue9(),dObj.getPromptValue10(),
					intCurrentUserId,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_DASHBOARD_USER_DEF...!!");
			return 0;
		}
	}
	public int deleteDashboardUserSettingExists(DashboardTilesVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "DELETE FROM PRD_DASHBOARDS_USER_DET WHERE DASHBOARD_ID = ? AND VISION_ID = ? "
					+ " AND TAB_ID = ? AND SEQUENCE = ? AND PARENT_SEQUENCE = ? AND TILE_ID = ?";	
			Object[] args = {dObj.getDashboardId(),intCurrentUserId,dObj.getTabId(),dObj.getTileSequence(),
					dObj.getParentSequence(),dObj.getTileId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS_USER_DET...!!");
			return 0;
		}
	}
	public int deleteDashboardUserSettingExists(String dashboardId){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "DELETE FROM PRD_DASHBOARDS_USER_DET WHERE DASHBOARD_ID = ? AND VISION_ID = ? ";
			Object[] args = {dashboardId,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS_USER_DET...!!");
			return 0;
		}
	}
	public int saveDashboardUserSettings(DashboardTilesVb dObj) {
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_DASHBOARDS_USER_DET (VISION_ID,DASHBOARD_ID,TAB_ID,SEQUENCE,PARENT_SEQUENCE,TILE_ID,CHART_TYPE,THEME, "+
					" STATUS,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION) "+
					"Values (?,?,?,?,?,?,?,?,0,0,?,?,0,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+")";	

			Object[] args = {intCurrentUserId,dObj.getDashboardId(),
					dObj.getTabId(),dObj.getTileSequence(),dObj.getParentSequence(),dObj.getTileId(),dObj.getChartType(),
					dObj.getTheme(),intCurrentUserId,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_DASHBOARD_USER_DEF...!!");
			return 0;
		}
	}
	public String getSavedChart(DashboardTilesVb dObj,Boolean ddFlag) {
		setServiceDefaults();
		String savedChartType  = "";
		try {
			if(!ddFlag)
				dObj.setParentSequence(0);
			String sql = "SELECT CHART_TYPE FROM PRD_DASHBOARDS_USER_DET  WHERE DASHBOARD_ID = ? AND VISION_ID = ? "
					+ " AND TAB_ID = ? AND SEQUENCE = ? AND PARENT_SEQUENCE = ? AND TILE_ID = ?";
			Object[] args = {dObj.getDashboardId(),intCurrentUserId,dObj.getTabId(),dObj.getTileSequence(),
					dObj.getParentSequence(),dObj.getTileId()};
			savedChartType =  getJdbcTemplate().queryForObject(sql, args, String.class);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return savedChartType;
	}
	public String getSavedTheme(String dashboardId) {
		String savedChartType  = "";
		try {
			String sql = "SELECT DS_THEME FROM PRD_DASHBOARD_USER_DEF  WHERE DASHBOARD_ID = ? AND VISION_ID = ? ";
			Object[] args = {dashboardId,intCurrentUserId};
			return getJdbcTemplate().queryForObject(sql, args, String.class);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return savedChartType;
	}
	@Override
	protected void setServiceDefaults(){
		serviceName = "DashboardsDao";
		serviceDesc = "DashboardsDao";;
		tableName = "PRD_DASHBOARDS";
		childTableName = "PRD_DASHBOARDS";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
	}
	public List<ReportsVb> getDashboardFolderStructure() throws SQLException{
		setServiceDefaults();
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		String query = "";
		String extraCondition = "";
		visionUsersVb.setApplicationAccess(visionUsersVb.getApplicationAccess().replaceAll(",", "','"));
		if("UBA".equalsIgnoreCase(clientName)) {
			
			extraCondition ="  UNION ALL                                                               		"+
						"          SELECT TRIM (vu.auto_grp_profile) vu_grp_profile                         "+
						"            FROM vision_users_vw vu                                                "+
						"           WHERE vu.vision_id = ? AND vu.allow_auto_profile_Flag = 'Y'   "+
						"          UNION ALL                                                                "+
						"          SELECT vulink.user_group || '-' || vulink.user_profile                   "+
						"                    vu_grp_profile                                                 "+
						"            FROM vision_ad_profile_link vulink                                     "+
						"           WHERE     (SELECT vu.allow_ad_profile_flag                              "+
						"                        FROM vision_users_vw vu                                    "+
						"                       WHERE vu.vision_id = ?) = 'Y'          "+
						"                 AND vulink.profile_linker_status = 0 " ;
		}
		try{
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				query = " WITH vision_user_profile_v1                                                       "+
						"      AS (SELECT TRIM (vu.user_grp_profile) vu_grp_profile                         "+
						"            FROM vision_users_vw vu                                                "+
						"           WHERE vu.vision_id = ?                            "+
						" "+extraCondition+" 																"+
						"          ),                            											"+
						"      vision_user_profile_v2                                                       "+
						"      AS (SELECT LISTAGG (v1.vu_grp_profile, ',') WITHIN GROUP (ORDER BY NULL)     "+
						"                    vu_grp_profile                                                 "+
						"            FROM vision_user_profile_v1 v1),                                       "+
						"      vision_user_profile_v3                                                       "+
						"      AS (    SELECT fn_rs_parsestring (                                           "+
						"                        fn_rs_parsestring (v2.vu_grp_profile, LEVEL, ','),         "+
						"                        1,                                                         "+
						"                        '-')                                                       "+
						"                        vu_grp,                                                    "+
						"                     fn_rs_parsestring (                                           "+
						"                        fn_rs_parsestring (v2.vu_grp_profile, LEVEL, ','),         "+
						"                        2,                                                         "+
						"                        '-')                                                       "+
						"                        vu_profile                                                 "+
						"                FROM vision_user_profile_v2 v2                                     "+
						"          CONNECT BY LEVEL <=                                                      "+
						"                        (  LENGTH (v2.vu_grp_profile)                              "+
						"                         - LENGTH (REPLACE (v2.vu_grp_profile, ',', ''))           "+
						"                         + 1)),                                                    "+
						"      vision_user_profile_v4                                                       "+
						"      AS (SELECT DISTINCT v3.vu_grp, v3.vu_profile                                 "+
						"            FROM vision_user_profile_v3 v3),										"+
						"      rs_access_v1                                                                 "+
						"      AS (SELECT DISTINCT rs.DASHBOARD_ID, rs_rcl.rs_category                      "+
						"            FROM PRD_DASHBOARDS rs,                                                "+
						"                 PRD_DASHBOARD_CAT_LINKER rs_rcl,                                  "+
						"                 PRD_DASHBOARD_ACCESS rs_a,                                        "+
						"                 vision_user_profile_v4 v4,                                        "+
						"                 prd_dashboard_categories rs_c                                     "+
						"           WHERE     rs.dashboard_id = rs_rcl.dashboard_id                         "+
						"                 AND rs_rcl.rs_link_status = 0                                     "+
						"                 AND rs_rcl.rs_category = rs_c.rs_category                         "+
						"                 AND rs_c.rs_cat_status = 0                                        "+
						"                 AND rs.application_id IN ('"+visionUsersVb.getApplicationAccess()+"') "+
						"                 AND rs.status = 0                                                 "+
						"                 AND (   (    rs_a.rs_type = 'CATEGORY'                            "+
						"                          AND rs_rcl.rs_category IN                                "+
						"                                 (    SELECT rs_cat.rs_category                    "+
						"                                        FROM PRD_dashboard_CATEGORIES rs_cat       "+
						"                                  START WITH rs_cat.rs_category = rs_a.rs_id       "+
						"                                  CONNECT BY     PRIOR rs_cat.rs_category =        "+
						"                                                    rs_cat.Rs_Parent_Category      "+
						"                                             AND rs_cat.rs_category !=             "+
						"                                                    rs_cat.Rs_Parent_Category))    "+
						"                      OR (    rs_a.rs_type = 'REPORT'                              "+
						"                          AND rs_rcl.dashboard_id = rs_a.rs_id))                   "+
						"                 AND rs_a.user_group = v4.vu_grp                                   "+
						"                 AND rs_a.user_profile = v4.vu_profile                             "+
						"                 AND rs_a.profile_status = 0 										" +			
						"  AND NVL (rs_a.vision_id, 0) = 0													"+
						"      UNION ALL																	"+
						"      SELECT DISTINCT rs.DASHBOARD_ID, rs_rcl.rs_category							"+
						"   FROM PRD_DASHBOARDS rs,															"+
			            "    PRD_DASHBOARD_CAT_LINKER rs_rcl,												"+
			            "    PRD_DASHBOARD_ACCESS rs_a,														"+
			            "    vision_user_profile_v4 v4,														"+
			            "    prd_dashboard_categories rs_c													"+		
			            " WHERE     rs.dashboard_id = rs_rcl.dashboard_id									"+
			            "    AND rs_rcl.rs_link_status = 0                                                  "+
			            "    AND rs_rcl.rs_category = rs_c.rs_category                                      "+
			            "    AND rs_c.rs_cat_status = 0                                                     "+
			            "    AND rs.application_id IN  ('"+visionUsersVb.getApplicationAccess()+"')         "+
			            "     AND rs.status = 0                                                             "+
			            "    AND (   (    rs_a.rs_type = 'CATEGORY'                                         "+
			            "             AND rs_rcl.rs_category IN                                             "+
			            "                    (    SELECT rs_cat.rs_category                                 "+
			            "                           FROM PRD_dashboard_CATEGORIES rs_cat                    "+
			            "                     START WITH rs_cat.rs_category = rs_a.rs_id                    "+
			            "                     CONNECT BY     PRIOR rs_cat.rs_category =                     "+
			            "                                       rs_cat.Rs_Parent_Category                   "+
			            "                                AND rs_cat.rs_category !=                          "+
			            "                                       rs_cat.Rs_Parent_Category))                 "+
			            "         OR (    rs_a.rs_type = 'REPORT'                                           "+
			            "             AND rs_rcl.dashboard_id = rs_a.rs_id))                                "+
			            "            AND rs_a.profile_status = 0                                            "+
			            "            AND rs_a.vision_id = ?)                                             	"+
						"   SELECT *                                                                        "+
						"     FROM (    SELECT rs_c.rs_parent_category rs_parent_category,                  "+
						"                      (SELECT x1.rs_category_desc                                  "+
						"                         FROM PRD_DASHBOARD_CATEGORIES x1                          "+
						"                        WHERE x1.rs_category = rs_c.rs_parent_category)            "+
						"                         rs_par_category_desc,                                     "+
						"                      rs_c.rs_category,                                            "+
						"                      rs_c.rs_category_desc,                                       "+
						"                      'F' FRONT_END_DISPLAY_TYPE,                                  "+
						"                      1 xx_display_order,                                          "+
						"                      '' REPORT_ID,                                                "+
						"                      '' REPORT_TITLE                                              "+
						"                 FROM PRD_dashboard_CATEGORIES rs_c                                "+
						"           START WITH rs_c.rs_category IN (SELECT DISTINCT v1.rs_category          "+
						"                                             FROM rs_access_v1 v1)                 "+
						"           CONNECT BY NOCYCLE     rs_c.rs_category =                               "+
						"                                     PRIOR rs_c.rs_parent_category                 "+
						"                              AND PRIOR rs_c.rs_category IS NOT NULL               "+
						"           UNION                                                                   "+
						"           SELECT rs_rcl.rs_category rs_parent_category,                           "+
						"                  rs_c.rs_category_desc rs_par_category_desc,                      "+
						"                  rs.dashboard_id rs_category,                                     "+
						"                  rs.dashboard_name rs_category_desc,                              "+
						"                  'R' FRONT_END_DISPLAY_TYPE,                                      "+
						"                  5000 + rs_rcl.DISPLAY_ORDER xx_display_order,                    "+
						"                  rs.dashboard_id REPORT_ID,                                       "+
						"                  rs.dashboard_name REPORT_TITLE                                   "+
						"             FROM PRD_dashboards rs,                                               "+
						"                  PRD_DASHBOARD_CAT_LINKER rs_rcl,                                 "+
						"                  PRD_DASHBOARD_CATEGORIES rs_c,                                   "+
						"                  rs_access_v1 v1                                                  "+
						"            WHERE     rs.dashboard_id = rs_rcl.dashboard_id                        "+
						"                  AND rs_rcl.rs_category = rs_c.rs_category                        "+
						"                  AND rs_rcl.dashboard_id = v1.dashboard_id                        "+
						"                  AND rs_rcl.rs_category = v1.rs_category)                         "+
						" ORDER BY rs_parent_category,                                                      "+
						"          CASE WHEN FRONT_END_DISPLAY_TYPE = 'F' THEN rs_category END,             "+
						"          xx_display_order                                                         ";
			} else if ("MSSQL".equalsIgnoreCase(databaseType)) {
				query = " WITH VISION_USER_PROFILE_V1																						" +																	
						"     AS (SELECT (vu.user_grp_profile) vu_grp_profile                                                          " +
						"           FROM vision_users_vw vu        "+                                                                         
						"           WHERE vu.vision_id = ? ),"
						+ "vision_user_profile_v2                                                                                        " +
						"     AS (SELECT distinct STUFF((                                                                                   " +
						"				SELECT ','+T1.vu_grp_profile                                                                        " +
						"				FROM vision_user_profile_v1 T1                                                                      " +
						"				FOR XML PATH('')), 1, LEN(','), '') AS vu_grp_profile                                               " +
						"				FROM vision_user_profile_v1 t0                                                                      " +
						"				GROUP BY t0.vu_grp_profile),                                                                        " +
						"     vision_user_profile_v3                                                                                        " +
						"     AS (SELECT DBO.fn_rs_parsestring (DBO.fn_rs_parsestring (v2.vu_grp_profile, 1, ','), 1, '-') vu_grp,          " +
						"                    DBO.fn_rs_parsestring (DBO.fn_rs_parsestring (v2.vu_grp_profile, 1, ','), 2, '-') vu_profile,  " +
						"					1 AS number                                                                                     " +
						"		FROM vision_user_profile_v2 V2                                                                              " +
						"     UNION ALL                                                                                                     " +
						"     SELECT DBO.fn_rs_parsestring (DBO.fn_rs_parsestring (v2.vu_grp_profile, CTE.number, ','), 1, '-') vu_grp,     " +
						"                    DBO.fn_rs_parsestring (DBO.fn_rs_parsestring (v2.vu_grp_profile, CTE.number, ','), 2, '-') vu_profile, " +
						"					number+1 AS number																				" +
						"     FROM vision_user_profile_v2 V2, vision_user_profile_v3 CTE                                                    " +
						"	 WHERE                                                                                                          " +
						"	 number<= (LEN (vu_grp_profile) - LEN (REPLACE (vu_grp_profile, ',', '')) + 1)),                                " +
						"					 vision_user_profile_v4 as                                                                      " +
						"					 (SELECT DISTINCT v3.vu_grp, v3.vu_profile FROM vision_user_profile_v3 v3 WHERE number!=1),     " 
						+ "rs_access_v0 as (                                                    "
						+ "select distinct rs.DASHBOARD_ID,rs_rcl.rs_category                   "
						+ "from PRD_DASHBOARDS rs,                                              "
						+ "PRD_DASHBOARD_CAT_LINKER rs_rcl,                                     "
						+ "PRD_DASHBOARD_ACCESS rs_a,                                           "
						+ "vision_user_profile_v4 v4,                                           "
						+ "prd_dashboard_categories rs_c                                        "
						+ "where rs.DASHBOARD_ID = rs_rcl.DASHBOARD_ID                          "
						+ "and rs_rcl.rs_link_status = 0                                        "
						+ "and rs_rcl.rs_category = rs_c.rs_category                            "
						+ "and rs_c.rs_cat_status = 0                                           "
						+ "and rs.application_id in ('"+visionUsersVb.getApplicationAccess()+"')  and rs.status = 0                   "
						+ "and rs_a.rs_type = 'REPORT'                                          "
						+ "and rs_rcl.DASHBOARD_ID = rs_a.DASHBOARD_ID                          "
						+ "and rs_a.user_group = v4.vu_grp                                      "
						+ "and rs_a.user_profile = v4.vu_profile                                "
						+ "and rs_a.profile_status = 0 ),                                       "
						+ "rs_access_v2 as(                                                     "
						+ "select distinct rsa_v1.DASHBOARD_ID,rsa_v1.rs_category               "
						+ "From rs_access_v0 rsa_v1 union                                       "
						+ "select rs_rcl.DASHBOARD_ID, rs_rcl.rs_category                       "
						+ "from PRD_DASHBOARD_CAT_LINKER rs_rcl                                 "
						+ "where rs_rcl.rs_category in (select distinct rsa_v0.rs_category      "
						+ "from rs_access_v0 rsa_v0)),                                          "
						+ "rs_final_category as( select  rs_c.rs_parent_category,               "
						+ "(select x1.rs_category_desc                                          "
						+ "from PRD_DASHBOARD_CATEGORIES x1                                     "
						+ "where x1.rs_category=rs_c.rs_parent_category)                        "
						+ " rs_par_category_desc,                                               "
						+ "rs_c.rs_category,  rs_c.rs_category_desc,                            "
						+ "'F' FRONT_END_DISPLAY_TYPE,                                          "
						+ "1 xx_display_order                                                   "
						+ "from PRD_DASHBOARD_CATEGORIES rs_c                                   "
						+ "where rs_c.rs_category in (select x.rs_category from rs_access_v2 x) "
						+ "union all select                                                     "
						+ "rs_c.rs_parent_category,                                             "
						+ "(select x1.rs_category_desc                                          "
						+ "from PRD_dashboard_CATEGORIES x1 where                               "
						+ "x1.rs_category=rs_c.rs_parent_category) rs_par_category_desc,        "
						+ "rs_c.rs_category,                                                    "
						+ "rs_c.rs_category_desc,                                               "
						+ "'F' FRONT_END_DISPLAY_TYPE,                                          "
						+ "1 xx_display_order                                                   "
						+ "from prd_dashboard_categories rs_c, rs_final_category priorr         "
						+ "where rs_c.rs_category = priorr.rs_parent_category                   "
						+ "and rs_c.rs_parent_category != priorr.rs_category )                  "
						+ "select distinct *,                                                   "
						+ " null REPORT_ID,'' REPORT_TITLE                                         "
						+ "from rs_final_category                                               "
						+ "union all select                                                     "
						+ "rs_rcl.rs_category rs_parent_category,                               "
						+ "rs_c.rs_category_desc rs_par_category_desc,                          "
						+ "rs.DASHBOARD_ID rs_category,                                         "
						+ "rs.DASHBOARD_NAME rs_category_desc,                                  "
						+ "'R' FRONT_END_DISPLAY_TYPE,                                          "
						+ "5000 + rs_rcl.DISPLAY_ORDER xx_display_order,                        "
						+ "RS.DASHBOARD_ID REPORT_ID,                                           "
						+ "RS.DASHBOARD_NAME REPORT_TITLE                                       "
						+ "from PRD_DASHBOARDS rs,                                              "
						+ "PRD_DASHBOARD_CAT_LINKER rs_rcl,                                     "
						+ "PRD_dashboard_CATEGORIES rs_c,                                       "
						+ "rs_access_v0 v1                                                      "
						+ "Where rs.DASHBOARD_ID = rs_rcl.DASHBOARD_ID                          "
						+ "and rs_rcl.rs_category = rs_c.rs_category                            "
						+ "and rs_rcl.DASHBOARD_ID = v1.DASHBOARD_ID                            "
						+ "and rs_rcl.rs_category = v1.rs_category                              ";

			}
			List<ReportsVb> tempPromptsList = null;
			if("UBA".equalsIgnoreCase(clientName)) {
				Object args[] = {intCurrentUserId,intCurrentUserId,intCurrentUserId};
				 tempPromptsList = getJdbcTemplate().query(query, args, getDashboardListMapper());
			}else {
				Object args[] = {intCurrentUserId,intCurrentUserId};
				 tempPromptsList = getJdbcTemplate().query(query, args, getDashboardListMapper());
			}
			return tempPromptsList;
		}
		catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			strErrorDesc = ex.getMessage(); 
			throw buildRuntimeCustomException(getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION));
		}
	}
	protected RowMapper getDashboardListMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb vObject = new ReportsVb();
				vObject.setReportCategory(rs.getString("RS_PARENT_CATEGORY"));
				vObject.setCategoryDesc(rs.getString("RS_PAR_CATEGORY_DESC"));
				vObject.setSubCategory(rs.getString("RS_CATEGORY"));
				vObject.setSubCategoryDesc(rs.getString("RS_CATEGORY_DESC"));
				vObject.setDisplayType(rs.getString("FRONT_END_DISPLAY_TYPE"));
				vObject.setReportId(rs.getString("REPORT_ID"));
				if(vObject.getReportId() != null && vObject.getReportId() == "") {
					vObject.setReportId(null);
				}
				vObject.setReportTitle(rs.getString("REPORT_TITLE"));
				return vObject;
			}
		};
		return mapper;
	}
	public String getPdfGrwthWidth(ExportVb dObj) {
		String pdfWidth = "";
		try {
			String sql = "";
			sql = " SELECT PDF_WIDTH FROM PRD_DASHBOARD_TABS "+ 
				" WHERE DASHBOARD_ID = ? AND TAB_ID = ? ";
			Object[] lParams = new Object[2];
			lParams[0] = dObj.getDashboardId();
			lParams[1] = dObj.getTabId();
			pdfWidth = getJdbcTemplate().queryForObject(sql,lParams,String.class);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return pdfWidth;
	}
	public List<DashboardTilesVb> getDashboardTileDetailsPdf(DashboardTabVb dObj,Boolean exportFlag,String tileType) {
		setServiceDefaults();
		List<DashboardTilesVb> collTemp = null;
		String tileTypeQuery = "";
		/*if(!ValidationUtil.isValid(tileType))
			tileType = "'G','T'";
		else
			tileType = "'T'";*/
		
		if(exportFlag)
			tileTypeQuery  = " AND TILE_TYPE IN ("+tileType+")";
		try {
			String query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,"
					+ " (select DESCRIPTION QUERY_DESC from prd_query_config where t1.Query_ID = data_ref_id ) QUERY_DESC,"
					+ " TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,SCALING_FACTOR,"
					/*+ "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE "
					+ " ALPHA_TAB = 7005 AND ALPHA_SUB_TAB = T1.CHART_TYPE) CHART_TYPE,"*/
					+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,DOUBLE_WIDTH_FLAG,Transition_Effect,Theme,PARENT_SEQUENCE," 
					+ " CHART_FAMILY,EXT_CONNECTION,RECORD_INDICATOR,DYNAMIC_FILTER,GRID_STYLE "
					+ " from PRD_DASHBOARD_TILES T1 where Dashboard_ID = ?"
					+ " and Tab_ID = ? "+tileTypeQuery+" Order by Sequence ";
			Object args[] = {dObj.getDashboardId(),dObj.getTabId()};
			collTemp = getJdbcTemplate().query(query, args,getDashboardTileMapper(true));
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	public int insertReportsAudit(ReportsVb dObj,String auditMsg,String type){
		VisionUsersVb visionUsersVb =  CustomContextHolder.getContext();
		String referenceId = commonDao.getReferenceNumforAudit();
		String promptXml = reportsDao.convertToXml(dObj);
		if(!ValidationUtil.isValid(promptXml)) 
			promptXml = "";
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_AUDIT_DASHBOARDS (APPLICATION_ID,REFERENCE_NO,DASHBOARD_ID, PROMPT_XML," + 
					"RUN_DATE ,AUDIT_MESSAGE,USER_LOGIN_ID,VISION_ID,IP_ADDRESS,	MAC_ADDRESS,HOST_NAME,type ) "+
					"Values (?,?,?,?,"+getDbFunction("SYSDATE")+",?,?,?,?,?,?,?)";
			
			Object[] args = {productName,referenceId,dObj.getReportId(),promptXml,auditMsg,visionUsersVb.getUserLoginId(),visionUsersVb.getVisionId() ,visionUsersVb.getIpAddress(), 
					visionUsersVb.getMacAddress(),visionUsersVb.getRemoteHostName(),type};  
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_AUDIT_DASHBOARDS...!!");
			return 0;
		}
	}
	
	

	public List<DrillDownDetailVb> getTileDrillDownDetail(DashboardTilesVb vObject, int status) {
		setServiceDefaults();
		List<DrillDownDetailVb> collTemp = null;
		try {
			setServiceDefaults();
			String tableName = "";
			if (status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TILES_DD_PEND";
			else
				tableName = "PRD_DASHBOARD_TILES_DD";
			String query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,"
					+ " (select DESCRIPTION QUERY_DESC from prd_query_config where t1.Query_ID = data_ref_id ) QUERY_DESC,"
					+ " TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,"
					+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,DOUBLE_WIDTH_FLAG,'' Transition_Effect,Theme,PARENT_SEQUENCE,"
					+ " CHART_FAMILY,EXT_CONNECTION,RECORD_INDICATOR,DYNAMIC_FILTER,GRID_STYLE from " + tableName+ " T1 "
					+ " where Dashboard_ID = ? and Tab_ID = ? and Parent_Sequence = ? ";
			Object args[] = { vObject.getDashboardId(), vObject.getTabId(), vObject.getTileSequence() };
			collTemp = getJdbcTemplate().query(query, args, getDrilDownTileDetailMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	private RowMapper getDrilDownTileDetailMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DrillDownDetailVb vObject = new DrillDownDetailVb();
				vObject.setDashboardId(rs.getString("Dashboard_ID"));
				vObject.setTabId(rs.getString("Tab_ID"));
				vObject.setTileId(rs.getString("Tile_ID"));
				vObject.setTileCaption(rs.getString("Tile_Caption"));
				vObject.setTileSequence(rs.getInt("Sequence"));
				vObject.setQueryId(rs.getString("Query_ID"));
				vObject.setTileType(rs.getString("TILE_TYPE"));
				vObject.setPropertyAttr(rs.getString("TILE_PROPERTY_XML"));
				vObject.setPlaceHolderCnt(rs.getInt("PLACE_HOLDER_COUNT"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				vObject.setDoubleWidthFlag(rs.getString("DOUBLE_WIDTH_FLAG"));
				if ("Y".equalsIgnoreCase(rs.getString("DRILL_DOWN_FLAG"))) {
					vObject.setDrillDownFlag(true);
				} else {
					vObject.setDrillDownFlag(false);
				}
				vObject.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				vObject.setChartFamily(rs.getString("CHART_FAMILY"));
				return vObject;
			}
		};
		return mapper;
	}
	public List<DrillDownDetailVb> checkChildTileExists(DashboardTilesVb vObject,int status) {
		setServiceDefaults();
		List<DrillDownDetailVb> collTemp = null;
		setServiceDefaults();
		String tableName = "PRD_DASHBOARD_TILES";
		if (status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TILES_PEND";
		try {
			String query = "Select Dashboard_ID,Tab_ID,Tile_ID,Tile_Caption,Sequence,Query_ID,TILE_TYPE,DRILL_DOWN_FLAG,CHART_TYPE,"
					+ " TILE_PROPERTY_XML,PLACE_HOLDER_COUNT,DOUBLE_WIDTH_FLAG,Theme,PARENT_SEQUENCE,CHART_FAMILY"
					+ " from "+tableName+" T1"
					+ " where Dashboard_ID = ? and Tab_ID = ? and PARENT_SEQUENCE = ? ";
			Object args[] = {vObject.getDashboardId(), vObject.getTabId(), vObject.getTileSequence()};
			collTemp = getJdbcTemplate().query(query, args, getDrilDownTileDetailMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getDashboardTileDetails...!!");
			return null;
		}
	}
	public ExceptionCode getColumnHeadersList(ExceptionCode exceptionCode,DashboardTilesVb vObject) {
		String colHeaderXml = "";
		ArrayList<ColumnHeadersVb> colHeaders = new ArrayList<ColumnHeadersVb>();
		HashVariablesVb hashVarsVb = new HashVariablesVb();
		try {
			ReportsVb reportsVb = new ReportsVb();
			BeanUtils.copyProperties(vObject, reportsVb);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				if(ValidationUtil.isValid(exceptionCode.getRequest())) 
					hashVarsVb = (HashVariablesVb) exceptionCode.getRequest();
				PrdQueryConfig prdQueryConfig = (PrdQueryConfig) exceptionCode.getResponse();
				reportsVb.setSortField(prdQueryConfig.getSortField());
				reportsVb.setFinalExeQuery(prdQueryConfig.getQueryProc());
				
				if ("QUERY".equalsIgnoreCase(prdQueryConfig.getDataRefType())) {
					colHeaderXml = getTilePropertyXml(vObject);
					if (!ValidationUtil.isValid(colHeaderXml)) {
						exceptionCode.setOtherInfo(vObject);
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Column Headers/Tile Property XML Not Maintained for the Dashboard Id[" + vObject.getDashboardId()+ "] and Tab Id[" + vObject.getTabId() + vObject.getTileSequence() + "] !!");
						return exceptionCode;
					}
					colHeaders = reportsDao.getColumnHeaders(colHeaderXml,reportsVb,hashVarsVb);
				} else if("PROCEDURE".equalsIgnoreCase(prdQueryConfig.getDataRefType()) ) {
					if(ValidationUtil.isValid(exceptionCode.getResponse1())) {
						PromptTreeVb promptTreeVb = (PromptTreeVb) exceptionCode.getResponse1();
						if(ValidationUtil.isValid(promptTreeVb.getColumnHeaderTable())) {
							colHeaders = (ArrayList<ColumnHeadersVb>)reportsDao.getColumnHeaderFromTable(promptTreeVb,reportsVb);
						}
					}
					Boolean headerPresent = false;
					
					if(colHeaders != null && !colHeaders.isEmpty()) {
						headerPresent = true;
					}else {
						colHeaderXml = getTilePropertyXml(vObject);
						colHeaders = reportsDao.getColumnHeaders(colHeaderXml,reportsVb,hashVarsVb);
						headerPresent = true;
					}
					if (!headerPresent) {
						exceptionCode.setOtherInfo(vObject);
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Column Headers/Tile Property XML Not Maintained for the Dashboard Id[" + vObject.getDashboardId()+ "] and Tab Id[" + vObject.getTabId() + vObject.getTileSequence() + "] !!");
						return exceptionCode;
					}
				}
				if(colHeaders != null && !colHeaders.isEmpty()) {
					vObject.setGridColumnSet(colHeaders);
				} else {
					exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
					exceptionCode.setErrorMsg("No Records Found");
					return exceptionCode;
				}
			}
			exceptionCode.setResponse(vObject);
			exceptionCode.setResponse1(reportsVb);
		} catch (Exception e) {
			return ExceptionCodeHandler.createErrorExceptionCode(e);
		}
		return exceptionCode;
	}
	public ExceptionCode getFinalQuery(DashboardTilesVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			HashVariablesVb hashVariablesVb = new HashVariablesVb();
			BeanUtils.copyProperties(vObject, hashVariablesVb);
			Boolean sortFlag = false;
			if(Constants.GRID.equalsIgnoreCase(vObject.getTileType())) sortFlag = true;
			hashVariablesVb.setReportId(vObject.getDashboardId()+vObject.getTabId()+vObject.getTileSequence());
			exceptionCode = reportsDao.getQueryConfigDetails(vObject.getQueryId(), vObject.getDashboardId(), vObject.getTileId(), hashVariablesVb,sortFlag);
			exceptionCode.setRequest(hashVariablesVb);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
}