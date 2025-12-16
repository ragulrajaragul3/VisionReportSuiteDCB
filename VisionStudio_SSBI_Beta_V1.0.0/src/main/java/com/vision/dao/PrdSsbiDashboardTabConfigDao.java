package com.vision.dao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardTilesVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.PrdQueryConfig;

@Component
public class PrdSsbiDashboardTabConfigDao extends AbstractDao<DashboardVb> {
	@Value("${app.productName}")
	private String productName;
	
	@Autowired
	PrdSsbiDashboardTileConfigDao dashboardTilesDao;
	
	public int insertDashboardTabsAppr(DashboardTabVb vObject){
		setServiceDefaults();
		String sql = "INSERT INTO PRD_DASHBOARD_TABS (DASHBOARD_ID,TAB_ID,TAB_NAME,TAB_SEQUENCE,TEMPLATE_ID,STATUS_NT,STATUS, "
				+ " RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS, "
				+ " DATE_LAST_MODIFIED,DATE_CREATION,PDF_WIDTH,THEMES) "												
				+ " Values (?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getTabId(),vObject.getTabName(),
				vObject.getTabSeq(),vObject.getTemplateId(),
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(),vObject.getPdfWidth(),vObject.getThemes()};
		 return getJdbcTemplate().update(sql,args);
	}
	public int insertDashboardTabsPend(DashboardTabVb vObject) {
		setServiceDefaults();
		String sql = "INSERT INTO PRD_DASHBOARD_TABS_PEND (DASHBOARD_ID,TAB_ID,TAB_NAME,TAB_SEQUENCE,TEMPLATE_ID,STATUS_NT,STATUS, "
				+ " RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS, "
				+ " DATE_LAST_MODIFIED,DATE_CREATION,PDF_WIDTH,THEMES) "												
				+ " Values (?,?,?,?,?,?,?,?,?,?,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+",?,?) ";
		Object[] args = {vObject.getDashboardId(), vObject.getTabId(),vObject.getTabName(),
				vObject.getTabSeq(),vObject.getTemplateId(),
				vObject.getStatusNt(),vObject.getDbStatus(),vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(),
				intCurrentUserId,intCurrentUserId,vObject.getInternalStatus(),vObject.getPdfWidth(),vObject.getThemes()};
		 return getJdbcTemplate().update(sql,args);
	}
	public List getDashboardTabs(DashboardVb vObject,int status) {
		String tableName = "";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TABS_PEND";
		else
			tableName = "PRD_DASHBOARD_TABS";
		
		String sql = "SELECT DASHBOARD_ID,TAB_ID,TAB_NAME,TAB_SEQUENCE,TEMPLATE_ID,STATUS_NT,STATUS, "
				+ " RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS, "
				+ " DATE_LAST_MODIFIED,DATE_CREATION,PDF_WIDTH,THEMES "
				+ " FROM "+tableName+" "
				+ " WHERE DASHBOARD_ID  = ? ";
		Object[] args = {vObject.getDashboardId()};
		return getJdbcTemplate().query(sql, args,getDashboardTabsMapper());
	}
	public int getDashboardTabCount(DashboardVb vObject,int status) {
		String tableName = "";
		if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
			tableName = "PRD_DASHBOARD_TABS_PEND";
		else
			tableName = "PRD_DASHBOARD_TABS";
		
		String sql = "SELECT count(*) FROM "+tableName+" WHERE DASHBOARD_ID  = ? ";
		Object[] args = {vObject.getDashboardId()};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	private RowMapper getDashboardTabsMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				DashboardTabVb vObject = new DashboardTabVb();
				vObject.setDashboardId(rs.getString("Dashboard_Id"));
				vObject.setTabId(rs.getString("TAB_ID"));
				vObject.setTabName(rs.getString("TAB_NAME"));
				vObject.setTabSeq(rs.getInt("TAB_SEQUENCE"));
				vObject.setTemplateId(rs.getString("TEMPLATE_ID"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setVerifier(rs.getLong("VERIFIER"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setThemes(rs.getString("THEMES"));
				return vObject;
			}
		};
		return mapper;
	}
	public int deleteDashboardTabs(DashboardVb vObject,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_DASHBOARD_TABS_PEND";
			else
				tableName = "PRD_DASHBOARD_TABS";
			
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
	@Override
	protected void setServiceDefaults(){
		serviceName = "DashboardConfigDao";
		serviceDesc = "DashboardConfigDao";;
		tableName = "PRD_DASHBOARD_TABS";
		childTableName = "PRD_DASHBOARD_TABS";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
	}
	public ExceptionCode saveDashboardTabs(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(vObject.getDashboardTabs() != null && vObject.getDashboardTabs().size() > 0 ) {
				if(getDashboardTabCount(vObject, Constants.WIP) > 0) 
					deleteDashboardTabs(vObject,Constants.WIP);
				for(DashboardTabVb tabVb : vObject.getDashboardTabs()){
					tabVb.setRecordIndicator(vObject.getRecordIndicator());
					tabVb.setDashboardId(vObject.getDashboardId());
					int tabRetVal = insertDashboardTabsPend(tabVb);
					if(tabRetVal == Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = dashboardTilesDao.saveDashboardTiles(tabVb);
					} else {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Inserting into Dashboard Tabs");
						throw buildRuntimeCustomException(exceptionCode);
					}
				}
			}
		}catch (Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	public ExceptionCode publishDashboardTabs(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<DashboardTabVb> dashboardTabsList = getDashboardTabs(vObject,Constants.WIP);
			if (dashboardTabsList != null && dashboardTabsList.size() > 0) {
				deleteDashboardTabs(vObject, Constants.STATUS_ZERO);
				for (DashboardTabVb tabVb : dashboardTabsList) {
					tabVb.setDashboardId(vObject.getDashboardId());
					tabVb.setDbStatus(0);
					tabVb.setRecordIndicator(Constants.STATUS_ZERO);
					int tabRetVal = insertDashboardTabsAppr(tabVb);
					if(tabRetVal == Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = dashboardTilesDao.publishDashboardTiles(tabVb);
					}else {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Error While Publishing into Dashboard Tabs");
						throw buildRuntimeCustomException(exceptionCode);
					}
				}
				deleteDashboardTabs(vObject, Constants.WIP);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Dashboard Tabs not Maintained! Unable to Publish.. Contact System Admin!!");
				throw buildRuntimeCustomException(exceptionCode);
			}
		}catch (Exception e) {
			strErrorDesc = e.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	public ExceptionCode rejectDashboardTabs(DashboardVb vObject,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		int detCnt = 0;
		try {
			if (getDashboardTabCount(vObject, status) > 0) {
				detCnt = deleteDashboardTabs(vObject, status);
				if (detCnt != Constants.ERRONEOUS_OPERATION) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				}  else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Reject Dashboard Tabs");
					throw buildRuntimeCustomException(exceptionCode);
				}
			}
			DashboardTabVb tabVb = new DashboardTabVb();
			tabVb.setDashboardId(vObject.getDashboardId());
			if (dashboardTilesDao.getDashboardTilesCount(tabVb, status, false) > 0) {
				detCnt = dashboardTilesDao.rejectDashboardTiles(vObject, status);
				if (detCnt != Constants.ERRONEOUS_OPERATION) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Rejecting Dashboard Tiles");
					throw buildRuntimeCustomException(exceptionCode);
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
	public ExceptionCode deleteDashboardAllTabs(DashboardVb vObject,int status) {
		ExceptionCode exceptionCode = new ExceptionCode();
		int detCnt = 0;
		try {
			if (getDashboardTabCount(vObject, status) > 0) {
				detCnt = deleteDashboardTabs(vObject, status);
				if (detCnt != Constants.ERRONEOUS_OPERATION) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				}  else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Deleting Dashboard Tabs");
					throw buildRuntimeCustomException(exceptionCode);
				}
			}
			DashboardTabVb tabVb = new DashboardTabVb();
			tabVb.setDashboardId(vObject.getDashboardId());
			if (dashboardTilesDao.getDashboardTilesCount(tabVb, status, false) > 0) {
				detCnt = dashboardTilesDao.rejectDashboardTiles(vObject, status);
				if (detCnt != Constants.ERRONEOUS_OPERATION) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error While Deleting Dashboard Tiles");
					throw buildRuntimeCustomException(exceptionCode);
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
}
