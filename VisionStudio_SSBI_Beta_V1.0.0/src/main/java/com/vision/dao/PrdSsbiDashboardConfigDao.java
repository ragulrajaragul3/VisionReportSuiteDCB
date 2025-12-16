package com.vision.dao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Vector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardTilesVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.LevelOfDisplayUserVb;
import com.vision.vb.LevelOfDisplayVb;
import com.vision.vb.PrdSsbiChartAttributesVb;
import com.vision.vb.ReportsVb;
import com.vision.vb.VisionUsersVb;

@Component
public class PrdSsbiDashboardConfigDao extends AbstractDao<DashboardVb> {
	
	@Value("${app.productName}")
	private String productName;
	@Value("${app.clientName}")
	private String clientName;
	@Value("${app.databaseType}")
	private String databaseType;
	
	@Autowired
	PrdSsbiDashboardTabConfigDao dashboardTabDao;
	
	@Autowired
	CommonApiDao commonApiDao;
	
	@Autowired
	CommonDao commonDao;
	
	String StatusNtDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 1 AND NUM_SUB_TAB = STATUS) STATUS_DESC, ";

	//String RecordIndicatorNtDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 7 AND NUM_SUB_TAB = RECORD_INDICATOR) RECORD_INDICATOR_DESC, ";
	
	String makerDesc =  "(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(MAKER,0) ) MAKER_NAME";
	
	String verifierDesc =  "(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(VERIFIER,0) ) VERIFIER_NAME";
	
	public int insertDashboardAppr(DashboardVb vObject){
		setServiceDefaults();
		String query =	" Insert Into  PRD_DASHBOARDS (DASHBOARD_ID,DASHBOARD_NAME,HOME_SCREEN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT, 				"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,TOTAL_TABS,	"
				+ " DATA_SOURCE_REF,FILTER,FILTER_REF_CODE,DS_THEME_AT,DS_THEME,DASHBOARD_GROUP_AT,DASHBOARD_GROUP,	"
				+ " APPLICATION_ID_AT,APPLICATION_ID)													"
				+ " Values (?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?,?,?,?,?,?,?,?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getDashboardName(),vObject.getHomeScreenFlag(),
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),vObject.getTotalTabs(),vObject.getDataSourceRef(),
				vObject.getFilterFlag(),vObject.getFilterRefCode(),vObject.getDashboardThemeAT(),vObject.getDashboardTheme(),
				6016,vObject.getDashboardGroup(),vObject.getApplicationIdAT(),productName};
		 return getJdbcTemplate().update(query,args);
	}
	public int insertDashboardPend(DashboardVb vObject) {
		setServiceDefaults();
		String query = " Insert Into  PRD_DASHBOARDS_PEND (DASHBOARD_ID,DASHBOARD_NAME,HOME_SCREEN_FLAG,STATUS_NT,STATUS,RECORD_INDICATOR_NT, 				"
				+ " RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,TOTAL_TABS,	"
				+ " DATA_SOURCE_REF,FILTER,FILTER_REF_CODE,DS_THEME_AT,DS_THEME,DASHBOARD_GROUP_AT,DASHBOARD_GROUP,	"
				+ " APPLICATION_ID_AT,APPLICATION_ID)													"
				+ " Values (?,?,?,?,?,?,?,?,?,?," + getDbFunction("SYSDATE") + "," + getDbFunction("SYSDATE")
				+ ",?,?,?,?,?,?,?,?,?,?) ";
		Object[] args = { vObject.getDashboardId(), vObject.getDashboardName(), vObject.getHomeScreenFlag(),
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(),
				vObject.getRecordIndicator(), intCurrentUserId, intCurrentUserId, vObject.getInternalStatus(),
				vObject.getTotalTabs(), vObject.getDataSourceRef(), vObject.getFilterFlag(), vObject.getFilterRefCode(),
				vObject.getDashboardThemeAT(), vObject.getDashboardTheme(), 6016, vObject.getDashboardGroup(), 
				vObject.getApplicationIdAT(), productName };
		return getJdbcTemplate().update(query, args);
	}
	public List getDashboardDetail(DashboardVb vObject,int status) {
		String tableName = "";
		String sql ="";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP) 
			tableName = "PRD_DASHBOARDS_PEND";
		else 
				tableName = "PRD_DASHBOARDS ";
				
		sql = "SELECT  DASHBOARD_ID,DASHBOARD_NAME,HOME_SCREEN_FLAG,STATUS_NT,STATUS,"+StatusNtDesc+"RECORD_INDICATOR_NT, 				"
				+ " RECORD_INDICATOR,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 8001 AND NUM_SUB_TAB = RECORD_INDICATOR) RECORD_INDICATOR_DESC,"
				+ " MAKER,"+makerDesc+",VERIFIER,"+verifierDesc+",INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,TOTAL_TABS,	"
				+ " FILTER,FILTER_REF_CODE,DS_THEME,DASHBOARD_GROUP "
				+ " FROM  "+tableName+" "
				+ " WHERE DASHBOARD_ID  = ? ";
		
		Object[] args = {vObject.getDashboardId()};
	   return getJdbcTemplate().query(sql, args,getDashboardDetMapper());
		}
	private RowMapper getDashboardDetMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardVb vObject = new DashboardVb();
				vObject.setDashboardId(rs.getString("Dashboard_Id"));
				vObject.setDashboardName(rs.getString("Dashboard_Name"));
				vObject.setHomeScreenFlag(rs.getString("HOME_SCREEN_FLAG"));
				vObject.setTotalTabs(rs.getString("Total_Tabs"));
				vObject.setFilterFlag(rs.getString("Filter"));
				vObject.setFilterRefCode(rs.getString("Filter_Ref_Code"));
				vObject.setDashboardTheme(rs.getString("DS_THEME"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setStatusDesc(rs.getString("STATUS_DESC"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setMakerName(rs.getString("MAKER_NAME"));
				vObject.setVerifier(rs.getLong("VERIFIER"));
				vObject.setVerifierName(rs.getString("VERIFIER_NAME"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setDashboardGroup(rs.getString("DASHBOARD_GROUP"));
				return vObject;
			}
		};
		return mapper;
	}
	public int deleteDashboardDetail(DashboardVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARDS_PEND";
			else
				tableName = "PRD_DASHBOARDS";
			
			String query = "DELETE FROM "+tableName+" WHERE DASHBOARD_ID = ? ";
			Object[] args = {vObject.getDashboardId()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}
	public List<DashboardVb> getDashboardsList(DashboardVb dObj){
		dObj.setMaxRecords(10000);
		setServiceDefaults();
		Vector<Object> params = new Vector<Object>();
		StringBuffer strBufApprove = new StringBuffer("select * from (SELECT  TAPPR.DASHBOARD_ID,TAPPR.DASHBOARD_NAME,TAPPR.HOME_SCREEN_FLAG,TAPPR.STATUS_NT,"
				+ "TAPPR.STATUS,"+StatusApprNtDesc+"TAPPR.RECORD_INDICATOR_NT, 				"
				+ " TAPPR.RECORD_INDICATOR,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 8001 AND NUM_SUB_TAB = TAPPR.RECORD_INDICATOR) RECORD_INDICATOR_DESC,"
				+ "TAPPR.MAKER,"+makerApprDesc+",TAPPR.VERIFIER,"+verifierApprDesc+",TAPPR.INTERNAL_STATUS,"+
				""+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TAPPR.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "+
				""+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION, "
				+ " TAPPR.TOTAL_TABS,	"
				+ " TAPPR.FILTER,TAPPR.FILTER_REF_CODE,TAPPR.DS_THEME,TAPPR.DASHBOARD_GROUP from PRD_DASHBOARDS  TAPPR )TAPPR");
		
		String strWhereNotExists = new String( "  Not Exists (Select 'X' From PRD_DASHBOARDS_PEND TPend Where TPend.DASHBOARD_ID = TAppr.DASHBOARD_ID)");
		
		StringBuffer strBufPend = new StringBuffer("select * from (SELECT  TPEND.DASHBOARD_ID,TPEND.DASHBOARD_NAME,TPEND.HOME_SCREEN_FLAG,TPEND.STATUS_NT,TPEND.STATUS,"
				+ " "+StatusPendNtDesc+"TPEND.RECORD_INDICATOR_NT, 				"
				+ " TPEND.RECORD_INDICATOR,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 8001 AND NUM_SUB_TAB = TPEND.RECORD_INDICATOR) RECORD_INDICATOR_DESC,"
				+"  TPEND.MAKER,"+makerPendDesc+",TPEND.VERIFIER,"+verifierPendDesc+",TPEND.INTERNAL_STATUS,"+
				" "+dbFunctionFormats("TPEND.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, TPEND.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1,"+
				""+dbFunctionFormats("TPEND.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION, "
				+ " TPEND.TOTAL_TABS,	"
				+ " TPEND.FILTER,TPEND.FILTER_REF_CODE,TPEND.DS_THEME,TPEND.DASHBOARD_GROUP from PRD_DASHBOARDS_PEND  TPEND )TPEND ");
		
		params.addElement("SSBI");
		CommonUtils.addToQuery("TAPPR.DASHBOARD_GROUP = ?", strBufApprove);
		CommonUtils.addToQuery("TPEND.DASHBOARD_GROUP = ?", strBufPend);
		params.addElement(intCurrentUserId);
		CommonUtils.addToQuery("TAPPR.MAKER = ?", strBufApprove);
		CommonUtils.addToQuery("TPEND.MAKER = ?", strBufPend);
		
		if(ValidationUtil.isValid(dObj.getSearchString())) {
			dObj.setSearchString(dObj.getSearchString().toUpperCase());
			strBufApprove.append(" AND ( ");
			strBufApprove.append(" UPPER(TAPPR.DASHBOARD_ID) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufApprove.append(" UPPER(TAPPR.DASHBOARD_NAME) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufApprove.append(" UPPER(TAPPR.STATUS_DESC) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufApprove.append(" UPPER(TAPPR.RECORD_INDICATOR_DESC) LIKE '%"+dObj.getSearchString()+"%' ");
			strBufApprove.append(" ) ");
			
			strBufPend.append(" AND ( ");
			strBufPend.append(" UPPER(TPEND.DASHBOARD_ID) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufPend.append(" UPPER(TPEND.DASHBOARD_NAME) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufPend.append(" UPPER(TPEND.STATUS_DESC) LIKE '%"+dObj.getSearchString()+"%' OR ");
			strBufPend.append(" UPPER(TPEND.RECORD_INDICATOR_DESC) LIKE '%"+dObj.getSearchString()+"%' ");
			strBufPend.append(" ) ");
		}
		
		String orderBy="  Order by DATE_LAST_MODIFIED_1 DESC ";
		/*if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
			int count = 1;
			for (SmartSearchVb data : dObj.getSmartSearchOpt()) {
				if (count == dObj.getSmartSearchOpt().size()) {
					data.setJoinType("");
				} else {
					if (!ValidationUtil.isValid(data.getJoinType()) && !("AND".equalsIgnoreCase(data.getJoinType())
							|| "OR".equalsIgnoreCase(data.getJoinType()))) {
						data.setJoinType("AND");
					}
				}
				String val = CommonUtils.criteriaBasedVal(data.getCriteria(), data.getValue());
				strBufApprove = strBufApprove.append(" AND ");
				strBufPend = strBufPend.append(" AND ");
				switch (data.getObject()) {
				case "dashboardId":
					CommonUtils.addToQuerySearch(" upper(TAPPR.DASHBOARD_ID) " + val, strBufApprove,data.getJoinType());
					CommonUtils.addToQuerySearch(" upper(TPEND.DASHBOARD_ID) "+ val, strBufPend, data.getJoinType());
					break;
				case "dashboardName":
					CommonUtils.addToQuerySearch(" upper(TAPPR.DASHBOARD_NAME) "+ val, strBufApprove, data.getJoinType());
					CommonUtils.addToQuerySearch(" upper(TPEND.DASHBOARD_NAME) "+ val, strBufPend, data.getJoinType());
					break;
				case "recordIndicatordesc":
					CommonUtils.addToQuerySearch(" upper(TAPPR.RECORD_INDICATOR_DESC) "+ val, strBufApprove, data.getJoinType());
					CommonUtils.addToQuerySearch(" upper(TPEND.RECORD_INDICATOR_DESC) "+ val, strBufPend, data.getJoinType());
					break;
				case "statusDesc":
					CommonUtils.addToQuerySearch(" upper(TAPPR.STATUS_DESC) "+ val, strBufApprove, data.getJoinType());
					CommonUtils.addToQuerySearch(" upper(TPEND.STATUS_DESC) "+ val, strBufPend, data.getJoinType());
					break;
				
				default:
				}
				count++;
			}
		}*/
		return getQueryPopupResults(dObj,strBufPend, strBufApprove, strWhereNotExists, orderBy, params,getDashboardDetMapper());
	}
	public String getTilePropertyXml(DashboardTilesVb dObj,int status) {
		String query = "";
		String tilePropertyXml = "";
		try {
			if (status == Constants.WIP || status == Constants.PUBLISHED_WIP) {
				query = "SELECT TILE_PROPERTY_XML FROM PRD_DASHBOARD_TILES_PEND WHERE DASHBOARD_ID  = ?"
						+ " AND TAB_ID  = ? AND SEQUENCE = ? ";
			}else {
				query = "SELECT TILE_PROPERTY_XML FROM PRD_DASHBOARD_TILES WHERE DASHBOARD_ID  = ?"
						+ " AND TAB_ID  = ? AND SEQUENCE = ? ";
			}
			Object[] lParams = new Object[3];
			lParams[0] = dObj.getDashboardId();
			lParams[1] = dObj.getTabId();
			lParams[2] = dObj.getTileSequence();
			tilePropertyXml = getJdbcTemplate().queryForObject(query, lParams,String.class);
		}catch(Exception e) {
			e.printStackTrace();
			return null;
		}
		return tilePropertyXml;
	}
	
	@Override
	protected void setServiceDefaults(){
		serviceName = "DashboardConfigDao";
		serviceDesc = "Dashboard Config";
		tableName = "PRD_DASHBOARDS";
		childTableName = "PRD_DASHBOARDS";
		VisionUsersVb userVb = CustomContextHolder.getContext();
		intCurrentUserId = userVb.getVisionId();
		userGroup = userVb.getUserGroup();
		userProfile = userVb.getUserProfile();
		userGrpProfile = userVb.getUserGrpProfile();
	}
	public ExceptionCode saveDashboardConfigs(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<DashboardVb> dashboardLst = getDashboardDetail(vObject, Constants.WIP);
			if(dashboardLst != null && dashboardLst.size() > 0) {
				deleteDashboardDetail(vObject,Constants.WIP);
			}
			int retVal = insertDashboardPend(vObject);
			if(retVal == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode = dashboardTabDao.saveDashboardTabs(vObject);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Inserting into Dashboards");
				throw buildRuntimeCustomException(exceptionCode);
			}
		}catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode publishDashboardConfigs(DashboardVb dashboardVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			deleteDashboardDetail(dashboardVb, Constants.STATUS_ZERO);
			dashboardVb.setRecordIndicator(Constants.STATUS_ZERO);
			int retVal = insertDashboardAppr(dashboardVb);
			if (retVal == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode = dashboardTabDao.publishDashboardTabs(dashboardVb);
				if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					deleteDashboardDetail(dashboardVb, Constants.WIP);
					// Publishing the dashboard into catlinker
					if(ValidationUtil.isValid(dashboardVb.getRsCategory())) {
						String dashboardCategories[] = dashboardVb.getRsCategory().split("!@#");
						if(dashboardCategories != null && dashboardCategories.length > 0) {
							for(String str : dashboardCategories) {
								dashboardVb.setRsCategory(str);
								if (getDashCatLinkerCnt(dashboardVb) > 0) {
									deleteDashboardCatLinker(dashboardVb);
								}
								retVal = insertDashboardCatLinker(dashboardVb);
								if (retVal == Constants.ERRONEOUS_OPERATION) {
									exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
									exceptionCode.setErrorMsg("Error While Publishing the Dashboard into PRD_DASHBOARD_CAT_LINKER ");
									throw buildRuntimeCustomException(exceptionCode);
								}	
							}
							if(getDashboardAccessCnt(dashboardVb) > 0)
								deleteDashboardAccess(dashboardVb);
							retVal = insertDashboardAccess(dashboardVb);
							if (retVal != Constants.SUCCESSFUL_OPERATION) {
								exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
								exceptionCode.setErrorMsg("Error While Publishing the Dashboard into PRD_DASHBOARD_ACCESS ");
								throw buildRuntimeCustomException(exceptionCode);
							}
						}
					}
				}
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Inserting into Dashboards");
				throw buildRuntimeCustomException(exceptionCode);
			}
		}catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode rejectDashboardConfig(DashboardVb vObject,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<DashboardVb> dashboardLst = getDashboardDetail(vObject,status);
			if (dashboardLst != null && dashboardLst.size() > 0) {
				retVal = deleteDashboardDetail(vObject, status);
				if (retVal != Constants.ERRONEOUS_OPERATION) {
					exceptionCode = dashboardTabDao.rejectDashboardTabs(vObject, status);
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode = getResultObject(Constants.ATTEMPT_TO_DELETE_UNEXISTING_RECORD);
					throw buildRuntimeCustomException(exceptionCode);
				}
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode = getResultObject(Constants.ATTEMPT_TO_DELETE_UNEXISTING_RECORD);
				throw buildRuntimeCustomException(exceptionCode);
			}
		} catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode deleteDashboardConfig(DashboardVb vObject,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		setServiceDefaults();
		try {
			List<DashboardVb> dashboardLst = getDashboardDetail(vObject,status);
			if (dashboardLst != null && dashboardLst.size() > 0) {
				if(intCurrentUserId != dashboardLst.get(0).getMaker()) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Only the maker is allowed to delete the dashboard configuration!");
					return exceptionCode;
				}
				if(getSharedDashboardCnt(vObject) > 0) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("This dashboard is shared with other users and cannot be deleted. Please Contact System Admin!!");
					return exceptionCode;
				}
				retVal = deleteDashboardDetail(vObject, status);
				if (retVal != Constants.ERRONEOUS_OPERATION) {
					exceptionCode = dashboardTabDao.rejectDashboardTabs(vObject, status);
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode = getResultObject(Constants.ATTEMPT_TO_DELETE_UNEXISTING_RECORD);
					throw buildRuntimeCustomException(exceptionCode);
				}
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode = getResultObject(Constants.ATTEMPT_TO_DELETE_UNEXISTING_RECORD);
				throw buildRuntimeCustomException(exceptionCode);
			}
		} catch(Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	@SuppressWarnings("unchecked")
	public List<AlphaSubTabVb> getChartList() throws DataAccessException {
		String sql = " SELECT ALPHA_SUB_TAB,ALPHA_SUBTAB_DESCRIPTION,INTERNAL_STATUS "
				+ " FROM ALPHA_SUB_TAB WHERE ALPHA_TAB = ? AND upper(ALPHA_SUB_TAB) NOT LIKE ?";
		Object[] lParams = new Object[2];
		lParams[0] = 7501;
		lParams[1] = "%_FL%";
		return  getJdbcTemplate().query(sql, lParams, getMapper());
	}
	protected RowMapper getMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaSubTab(rs.getString("ALPHA_SUB_TAB"));
				alphaSubTabVb.setDescription(rs.getString("ALPHA_SUBTAB_DESCRIPTION"));
				alphaSubTabVb.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}
	/*@SuppressWarnings("unchecked")
	public List<PrdSsbiChartMasterVb> getChartList() throws DataAccessException {
		String sql = "SELECT CHART_ID, CHART_NAME, XML_FILE_NAME, DIMENSION, CHART_CATEGORY, "
			 + " CHART_FAMILY, STATUS_NT, STATUS, RECORD_INDICATOR_NT, "
			 + " RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION,DEFAULT_COLOR  "
			 + " FROM  PRD_SSBI_CHART_MASTER ";
		return  getJdbcTemplate().query(sql, getMapper());
	}
	protected RowMapper getMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdSsbiChartMasterVb vObject = new PrdSsbiChartMasterVb();
				vObject.setChartId(rs.getString("CHART_ID"));
				vObject.setChartFamily(rs.getString("CHART_NAME"));
				vObject.setChartXmlFileName(rs.getString("XML_FILE_NAME"));
				vObject.setDimension(rs.getString("DIMENSION"));
				vObject.setChartCategory(rs.getString("CHART_CATEGORY"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setVerifier(rs.getLong("VERIFIER"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setDefaultColor(rs.getString("DEFAULT_COLOR"));
				return vObject;
			}
		};
		return mapper;
	}*/
	public int getDashboardsCount(DashboardVb vObject,int status) {
		String tableName = "";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARDS_PEND";
		else
			tableName = "PRD_DASHBOARDS";
		
		String sql = "SELECT count(*) FROM "+tableName+" WHERE DASHBOARD_ID  = ? ";
		Object[] args = {vObject.getDashboardId()};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	
	public List<PrdSsbiChartAttributesVb> getChartGenericAttr() {
		List<PrdSsbiChartAttributesVb> chartAttrLst = new ArrayList<>();
		try {
			String sql = "SELECT TAG_NAME,DESCRIPTION,DISPLAY_TYPE,DEFAULT_VALUE,SOURCE_QUERY,SEQUENCE FROM PRD_SSBI_CHART_GENERIC_ATTR";
			chartAttrLst = getJdbcTemplate().query(sql,getChartAttrMapper());
		} catch(Exception e) {
		}
		return chartAttrLst;
	}
	private RowMapper getChartAttrMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdSsbiChartAttributesVb vObject = new PrdSsbiChartAttributesVb();
				vObject.setTagName(rs.getString("TAG_NAME"));
				vObject.setTagDesc(rs.getString("DESCRIPTION"));
				vObject.setDisplayType(rs.getString("DISPLAY_TYPE"));
				vObject.setDefaultValue(rs.getString("DEFAULT_VALUE"));
				vObject.setSequence(String.valueOf(rs.getInt("SEQUENCE")));
				String sourceQuery = rs.getString("SOURCE_QUERY");
				if(ValidationUtil.isValid(sourceQuery)) {
					ExceptionCode exceptionCode = commonApiDao.getCommonResultDataQuery(sourceQuery);
					if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
						vObject.setSrcQueryMap((List<HashMap<String, String>>)exceptionCode.getResponse());
					}
				}
				return vObject;
			}
		};
		return mapper;
	}
	public List<ReportsVb> getDashboardFoldersList() throws SQLException{
		setServiceDefaults();
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		String query = "";
		visionUsersVb.setApplicationAccess(visionUsersVb.getApplicationAccess().replaceAll(",", "','"));
		try{
			query = " SELECT rs_c.rs_parent_category rs_parent_category, "
                  + " (SELECT x1.rs_category_desc				"
                  + "   FROM PRD_DASHBOARD_CATEGORIES x1	"
                  + "  WHERE x1.rs_category = rs_c.rs_parent_category)	"
                  + "   rs_par_category_desc,	"
                  + " rs_c.rs_category,	"
                  + " rs_c.rs_category_desc,	"
                  + " 'F' FRONT_END_DISPLAY_TYPE	"
                  + "  FROM PRD_dashboard_CATEGORIES rs_c "
                  + " where rs_c.rs_parent_category != 'ZZZ'";

			List<ReportsVb> tempPromptsList = null;
			tempPromptsList = getJdbcTemplate().query(query,  getDashboardListMapper());
			return tempPromptsList;
		}
		catch(Exception ex){
			ex.printStackTrace();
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
				return vObject;
			}
		};
		return mapper;
	}
	public int getDashCatLinkerCnt(DashboardVb vObject) {
		String sql = "SELECT COUNT(*) FROM prd_dashboard_cat_linker WHERE DASHBOARD_ID = ? and RS_CATEGORY = ? ";
		Object[] args = {vObject.getDashboardId(),vObject.getRsCategory()};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public String getCategoryfromCatLinker(String dashboardId) {
		String sql = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql = "SELECT LISTAGG(RS_CATEGORY, '!@#') WITHIN GROUP (ORDER BY RS_CATEGORY) AS RS_CATEGORY "
					+ " FROM PRD_DASHBOARD_CAT_LINKER WHERE DASHBOARD_ID = ? ";
		} else if("MSSQL".equalsIgnoreCase(databaseType)) {
			sql = "SELECT STRING_AGG(RS_CATEGORY, '!@#') AS RS_CATEGORY  "
					+ " FROM PRD_DASHBOARD_CAT_LINKER WHERE DASHBOARD_ID = ? ";
		}
		Object[] args = {dashboardId};
		return getJdbcTemplate().queryForObject(sql, args,String.class);
	}
	public int deleteDashboardCatLinker(DashboardVb vObject){
		setServiceDefaults();
		try {
			String query = "DELETE FROM PRD_DASHBOARD_CAT_LINKER WHERE DASHBOARD_ID = ? and RS_CATEGORY = ? ";
			Object[] args = {vObject.getDashboardId(),vObject.getRsCategory()};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}
	public int insertDashboardCatLinker(DashboardVb vObject){
		setServiceDefaults();
		String query =	" Insert Into  PRD_DASHBOARD_CAT_LINKER (DASHBOARD_ID,RS_CATEGORY,RS_LINK_STATUS_NT,RS_LINK_STATUS,  "
						+ " RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER, "
						+ " DATE_LAST_MODIFIED,DATE_CREATION,INTERNAL_STATUS,DISPLAY_ORDER)							 						"
						+ " Values (?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getRsCategory(),vObject.getStatusNt(),vObject.getDbStatus(),
				vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),1};
		 return getJdbcTemplate().update(query,args);
	}
	public int insertDashboardAccess(DashboardVb vObject){
		setServiceDefaults();
		String query =	" INSERT INTO PRD_DASHBOARD_ACCESS (						"
				+ " PRODUCT_NAME,USER_GROUP_AT,USER_GROUP,USER_PROFILE_AT,USER_PROFILE,DASHBOARD_ID,	"
				+ " PROFILE_STATUS_NT,PROFILE_STATUS,RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,	"
				+ " VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,RS_TYPE,RS_TYPE_AT,RS_ID,VISION_ID)	"
				+ " VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?,?,?) ";
		
		Object[] args = {productName,1,userGroup,2,userProfile,
				vObject.getDashboardId(), vObject.getStatusNt(),vObject.getDbStatus(),
				vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),"REPORT",1208,
				vObject.getDashboardId(),intCurrentUserId};
		 return getJdbcTemplate().update(query,args);
	}
	public int deleteDashboardAccess(DashboardVb vObject){
		setServiceDefaults();
		try {
			String query = "DELETE FROM PRD_DASHBOARD_ACCESS WHERE RS_ID = ? and RS_TYPE = ? "
					+ " AND PRODUCT_NAME = ? AND USER_GROUP = ? AND USER_PROFILE = ? AND VISION_ID = ?  ";
			Object[] args = {vObject.getDashboardId(),"REPORT",productName,userGroup,userProfile,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARDS...!!");
			return 0;
		}
	}
	public int getDashboardAccessCnt(DashboardVb vObject){
		setServiceDefaults();
		try {
			String query = "select count(*) FROM PRD_DASHBOARD_ACCESS WHERE RS_ID = ? and RS_TYPE = ? "
					+ " AND PRODUCT_NAME = ? AND USER_GROUP = ? AND USER_PROFILE = ? AND VISION_ID = ?  ";
			Object[] args = {vObject.getDashboardId(),"REPORT",productName,userGroup,userProfile,intCurrentUserId};
			retVal = getJdbcTemplate().queryForObject(query, args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_DASHBOARD_ACCESS...!!");
			return 0;
		}
	}
	public int chkDashboardExistCnt(String dashboardId) {
		String sql = "select COUNT (*) COUNT from (SELECT  DASHBOARD_ID FROM PRD_DASHBOARDS WHERE dashboard_id = ? "+
                " UNION " +
                " SELECT DASHBOARD_ID FROM PRD_DASHBOARDS_PEND WHERE dashboard_id = ?) T1";
		Object[] args = {dashboardId,dashboardId};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public List<AlphaSubTabVb> getColorThemes(){
		String sql = "select COLOR_PALETTE_ID,COLOR_PALETTE_DESCRIPTION,PALETTE_COLORS from PRD_SSBI_COLOR_PALETTE";
		return getJdbcTemplate().query(sql, getColorThemesMapper());
	}
	protected RowMapper getColorThemesMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObject = new AlphaSubTabVb();
				vObject.setAlphaSubTab(rs.getString("COLOR_PALETTE_ID"));
				vObject.setDescription(rs.getString("COLOR_PALETTE_DESCRIPTION"));
				vObject.setScreenName(rs.getString("PALETTE_COLORS"));
				return vObject;
			}
		};
		return mapper;
	}
	public int saveThemesForDashboard(DashboardTabVb vObject) {
		setServiceDefaults();
		if(vObject.getRecordIndicator() == Constants.WIP || vObject.getRecordIndicator() == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TABS_PEND";
		else
			tableName = "PRD_DASHBOARD_TABS";
		String sql = "UPDATE "+tableName+" set THEMES = ? WHERE DASHBOARD_ID = ?  AND TAB_ID = ? AND TAB_SEQUENCE = ? and maker = ?";
		Object[] args = {vObject.getThemes(),vObject.getDashboardId(),vObject.getTabId(),vObject.getTabSeq(),intCurrentUserId};
		return getJdbcTemplate().update(sql,args);
	}
	public PrdSsbiDashboardTabConfigDao getDashboardTabDao() {
		return dashboardTabDao;
	}
	public void setDashboardTabDao(PrdSsbiDashboardTabConfigDao dashboardTabDao) {
		this.dashboardTabDao = dashboardTabDao;
	}

	public List getUserListBasedonUserGrpProf(String usrGroupAndProfile, String dashboardId) {
		String sql = "";
		setServiceDefaults();
		sql =   " SELECT T1.VISION_ID,                                                		 "    
				+ "           T1.USER_NAME,                                                   "
				+ "           T1.USER_LOGIN_ID,                                               "
				+ "           T1.USER_GROUP,                                                  "
				+ "           T1.USER_PROFILE,                                                "
				+ "           T1.USER_GRP_PROFILE,                                            "
				+ "           NVL(T2.share_flag,'N') share_flag                               "
				+ "      FROM VISION_USERS_VW T1,                                             "
				+ "           (SELECT User_Group || '-' || User_Profile USER_GRP_PROFILE,     "
				+ "                   VISION_ID,                                              "
				+ "                     share_flag                                            "
				+ "              FROM PRD_DASHBOARD_ACCESS                                    "
				+ "             WHERE dashboard_id = ? ) T2                                   "
				+ "     WHERE     T1.USER_GRP_PROFILE IN (?)                                  "
				+ "           AND T1.USER_STATUS = 0                                          "
				+ "           AND T1.USER_GRP_PROFILE = T2.USER_GRP_PROFILE(+)                "
				+ "           AND T1.VISION_ID = T2.VISION_ID(+)                             "
				+ "			  and t1.vision_id != ?										     "
				+ "   ORDER BY VISION_ID, USER_NAME                                           ";

		Object[] args = { dashboardId,usrGroupAndProfile,intCurrentUserId};

		try {
			return getJdbcTemplate().query(String.valueOf(sql), args, new RowMapper<LevelOfDisplayUserVb>() {
				@Override
				public LevelOfDisplayUserVb mapRow(ResultSet rs, int rowNum) throws SQLException {
					return new LevelOfDisplayUserVb(rs.getInt("VISION_ID"), rs.getString("USER_NAME"),
							rs.getString("USER_LOGIN_ID"), rs.getString("USER_GROUP"), rs.getString("USER_PROFILE"),
							rs.getString("USER_GRP_PROFILE"), "N", rs.getString("share_flag"));
				}

			});
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}
	public ExceptionCode shareDashboardfortheProfile(List<LevelOfDisplayUserVb> userPrfList) {
		ExceptionCode exceptionCode = new ExceptionCode();
		String sql = "";
		setServiceDefaults();
		String sharedFolderName = "ZZZ";
		if(getShareFolderExistCnt(sharedFolderName) != 1) {
			int retVal = createDashboardShareFolder(sharedFolderName);
			if(retVal != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error while creating a Share Folder");
				return exceptionCode;
			}
		}
		try {
			String dashboardId = Optional.ofNullable(userPrfList)
			        .filter(list -> !list.isEmpty())
			        .map(list -> list.get(0))
			        .map(LevelOfDisplayUserVb::getQueryId)
			        .orElse("");
			DashboardVb vObject = new DashboardVb();
			vObject.setDashboardId(dashboardId);
			vObject.setRsCategory(sharedFolderName);
			vObject.setStatusNt(1);
			vObject.setDbStatus(0);
			vObject.setRecordIndicator(0);
			vObject.setRecordIndicatorNt(0);
			vObject.setMaker(intCurrentUserId);
			vObject.setVerifier(intCurrentUserId);
			deleteDashboardCatLinker(vObject);
			int retVal = insertDashboardCatLinker(vObject);
			if (retVal != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Inserting into Dashboard Cat Linker");
				throw buildRuntimeCustomException(exceptionCode);
			}
			
			sql = " INSERT INTO PRD_DASHBOARD_ACCESS (						"
					+ " PRODUCT_NAME,USER_GROUP_AT,USER_GROUP,USER_PROFILE_AT,USER_PROFILE,DASHBOARD_ID,	"
					+ " PROFILE_STATUS_NT,PROFILE_STATUS,RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,	"
					+ " VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED,DATE_CREATION,RS_TYPE,RS_TYPE_AT,RS_ID,VISION_ID,SHARE_FLAG)	"
					+ " VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?," + getDbFunction("SYSDATE") + "," + getDbFunction("SYSDATE")
					+ ",?,?,?,?,?) ";
			
			
			if (userPrfList != null && !userPrfList.isEmpty()) {
				String sqlDel = "DELETE FROM PRD_DASHBOARD_ACCESS WHERE RS_ID = ? AND USER_GROUP ||'-'|| USER_PROFILE = ? and SHARE_FLAG = ? ";
			    userPrfList.stream()
			        .map(userVb -> userVb.getUserGroup() + "-" + userVb.getUserProfile())
			        .distinct()
			        .forEach(usrGrpPrf -> {
			            Object[] params = new Object[]{dashboardId, usrGrpPrf,"Y"};
			            getJdbcTemplate().update(sqlDel, params);
			        });
			
				for (LevelOfDisplayUserVb userVb : userPrfList) {
					
					Object[] args = { productName, 1, userVb.getUserGroup(), 2, userVb.getUserProfile(), userVb.getQueryId(), 1, 0, 7, 0,
							intCurrentUserId, intCurrentUserId, 0, "REPORT", 1208, userVb.getQueryId(),
							userVb.getVisionId() ,userVb.getUserShared()};

					retVal = getJdbcTemplate().update(sql, args);
					if (retVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Inserting into Dashboard Access");
						throw buildRuntimeCustomException(exceptionCode);
					}
				}
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public List<LevelOfDisplayVb> getQueryUserGroupProfile(String dashboardId) throws DataAccessException{
		String menuGroup = "";
		Object[] args = null;
		String sql  = " SELECT DISTINCT														"
				+ "          USER_GROUP,                                               "
				+ "          USER_PROFILE,                                             "
				+ "          USER_GROUP || ' - ' || USER_PROFILE USER_GRP_PRF,         "
				+ "          (SELECT MIN (NVL (SHARE_FLAG, 'N'))                       "
				+ "             FROM PRD_DASHBOARD_ACCESS t2                           "
				+ "            WHERE     VISION_ID = 0                                 "
				+ "                  AND SHARE_FLAG = 'Y'                              "
				+ "                  AND t2.USER_GROUP || '-' || t2.USER_PROFILE =     "
				+ "                         T1.USER_GROUP || '-' || T1.USER_PROFILE    "
				+ "                  AND DASHBOARD_ID = ?)                             "
				+ "             SHARE_FLAG                                             "
				+ "     FROM PRD_PROFILE_PRIVILEGES_NEW T1                             "
				+ "    WHERE MENU_GROUP = ?		                                       "
				+ " GROUP BY USER_GROUP, USER_PROFILE                                  "
				+ " ORDER BY USER_GROUP, USER_PROFILE                                  ";
		args = new Object[] {dashboardId,"9999"};
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				LevelOfDisplayVb lodVb = new LevelOfDisplayVb();
				lodVb.setUserGroup(rs.getString("USER_GROUP"));
				lodVb.setUserProfile(rs.getString("USER_PROFILE"));
				lodVb.setUserGrpPrf(rs.getString("USER_GRP_PRF"));
				lodVb.setUserShared(rs.getString("SHARE_FLAG"));
				return lodVb;
			}
		};
		List<LevelOfDisplayVb> lodVbList = getJdbcTemplate().query(sql, args,mapper);
		return lodVbList;
	}
	private int getShareFolderExistCnt(String sharedFolderName) {
		String sql = "SELECT COUNT(*) FROM PRD_DASHBOARD_CATEGORIES WHERE RS_CATEGORY = ? AND RS_PARENT_CATEGORY = ? ";
		Object[] args = {sharedFolderName,sharedFolderName};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public int createDashboardShareFolder(String sharedFolderName){
		setServiceDefaults();
		String query =	" INSERT INTO PRD_DASHBOARD_CATEGORIES(RS_CATEGORY, RS_CATEGORY_DESC, RS_PARENT_CATEGORY, "
				+ " RS_CAT_STATUS_NT, RS_CAT_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, "
				+ " INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION)							 						"
						+ " Values (?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+") ";
		Object[] args = {sharedFolderName, "Shared Dashboards",sharedFolderName,1,0,7,0,9999,9999,0};
		return getJdbcTemplate().update(query,args);
	}
	public int getSharedDashboardCnt(DashboardVb vObject){
		setServiceDefaults();
		try {
			String query = "select count(*) FROM PRD_DASHBOARD_ACCESS WHERE RS_ID = ? and RS_TYPE = ? "
					+ " AND PRODUCT_NAME = ? AND SHARE_FLAG = ?  ";
			Object[] args = {vObject.getDashboardId(),"REPORT",productName,"Y"};
			retVal= getJdbcTemplate().queryForObject(query, args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Error While Getting the Shared Dash...!!");
			return 0;
		}
	}
}
