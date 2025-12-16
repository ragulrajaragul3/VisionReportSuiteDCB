package com.vision.dao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.DashboardVb;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.PrdSsbiTemplateConfigVb;

@Component
public class PrdSsbiTemplateConfigDao extends AbstractDao<PrdSsbiTemplateConfigVb> {

	String FilterTypeAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8011 AND ALPHA_SUB_TAB = TAPPR.FILTER_TYPE) FILTER_TYPE_DESC, ";
	String FilterTypeAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8011 AND ALPHA_SUB_TAB = TPEND.FILTER_TYPE) FILTER_TYPE_DESC, ";
	
	String calendarFormatAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8012 AND ALPHA_SUB_TAB = TAPPR.CALENDAR_FORMAT) CALENDAR_FORMAT_DESC, ";
	String calendarFormatAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8012 AND ALPHA_SUB_TAB = TPEND.CALENDAR_FORMAT) CALENDAR_FORMAT_DESC, ";
	
	String StatusNtApprDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 1 AND NUM_SUB_TAB = TAPPR.STATUS) STATUS_DESC, ";
	String StatusNtPendDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 1 AND NUM_SUB_TAB = TPEND.STATUS) STATUS_DESC, ";

	String RecordIndicatorNtApprDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 7 AND NUM_SUB_TAB = TAPPR.RECORD_INDICATOR) RECORD_INDICATOR_DESC, ";
	String RecordIndicatorNtPendDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 7 AND NUM_SUB_TAB = TPEND.RECORD_INDICATOR) RECORD_INDICATOR_DESC, ";
	@Override
	protected RowMapper getMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdSsbiTemplateConfigVb vObject = new PrdSsbiTemplateConfigVb();
				vObject.setTemplateId(rs.getString("TEMPLATE_ID"));
				vObject.setTemplateName(rs.getString("TEMPLATE_NAME"));
				//JSONObject jsonObject = new JSONObject(rs.getString("TEMPLATE_DETAIL"));
				vObject.setTemplateDetails(rs.getString("TEMPLATE_DETAIL"));
				vObject.setStatusNt(rs.getInt("STATUS_NT"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setStatusDesc(rs.getString("STATUS_DESC"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				vObject.setMaker(rs.getInt("MAKER"));
				vObject.setMakerName(rs.getString("MAKER_NAME"));
				vObject.setVerifier(rs.getInt("VERIFIER"));
				vObject.setVerifierName(rs.getString("VERIFIER_NAME"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				return vObject;
			}
		};
		return mapper;
	}

/*******Mapper End**********/
	public List<PrdSsbiTemplateConfigVb> getAllTemplatesList(PrdSsbiTemplateConfigVb dObj){
		List<PrdSsbiTemplateConfigVb> templateLst = new ArrayList<>();
			
		String sql = "SELECT TAPPR.TEMPLATE_ID, TAPPR.TEMPLATE_NAME, TAPPR.TEMPLATE_DETAIL, "
				+ " TAppr.STATUS_NT "
				+ ",TAppr.STATUS,"+StatusNtApprDesc+""
				+ " TAppr.RECORD_INDICATOR_NT"
				+ ",TAppr.RECORD_INDICATOR,"+RecordIndicatorNtApprDesc+""
				+ " TAppr.MAKER, "+makerApprDesc+""
				+ ",TAppr.VERIFIER, "+verifierApprDesc+""
				+ ",TAppr.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
				+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ " FROM prd_ssbi_template_config TAPPR ";
		try {
			templateLst = getJdbcTemplate().query(sql, getMapper());
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return templateLst;
	}
	public int insertTemplateDetails(PrdSsbiTemplateConfigVb vObject){
		setServiceDefaults();
		String query =	"insert into  prd_ssbi_template_config (TEMPLATE_ID, TEMPLATE_NAME, TEMPLATE_DETAIL,"
				+ " STATUS_NT, STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, "
				+ " VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION) "
				+ " values (?,?,?,1,0,7,0,?,?,0,"+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+")";
		Object[] args = {vObject.getTemplateId(), vObject.getTemplateName(), vObject.getTemplateDetails(), 
				 intCurrentUserId, intCurrentUserId };
		 return getJdbcTemplate().update(query,args);
	}
	public int updateTemplateDetails(PrdSsbiTemplateConfigVb vObject){
		setServiceDefaults();
		String query =	"UPDATE  PRD_SSBI_TEMPLATE_CONFIG set TEMPLATE_NAME = ?,"
				+ " TEMPLATE_DETAIL = ? , MAKER = ?,VERIFIER =? , "
				+ " DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+" "
				+ " WHERE TEMPLATE_ID = ? ";
		Object[] args = {vObject.getTemplateName(), vObject.getTemplateDetails(), 
				 intCurrentUserId, intCurrentUserId,  vObject.getTemplateId()};
		 return getJdbcTemplate().update(query,args);
	}
	public int deleteTemplateDetails(PrdSsbiTemplateConfigVb vObject){
		setServiceDefaults();
		String query =	"DELETE  FROM PRD_SSBI_TEMPLATE_CONFIG  "
				+ " WHERE TEMPLATE_ID = ? ";
		Object[] args = {vObject.getTemplateId()};
		 return getJdbcTemplate().update(query,args);
	}
	public int getTemplateExistCount(PrdSsbiTemplateConfigVb templateConfigVb) {
		String sql = "SELECT count(*) FROM PRD_SSBI_TEMPLATE_CONFIG WHERE TEMPLATE_ID  = ? ";
		Object[] args = {templateConfigVb.getTemplateId()};
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public String getMaxTemplateId() {
		String sql = "Select (case when max(TEMPLATE_ID) is null then 'T00000' else max(TEMPLATE_ID) end) as TEMPLATE_ID FROM PRD_SSBI_TEMPLATE_CONFIG ";
		return getJdbcTemplate().queryForObject(sql, String.class);
	}
	public int checkTempUsedinOtherDashboard(String templateId,String dashboardId) {
		String dashboardIdCol = "";
		Object[] args = {templateId,templateId};
		if(ValidationUtil.isValid(dashboardId)) {
			dashboardIdCol = " AND DASHBOARD_ID  != ?";
			args = new Object[] {templateId,dashboardId,templateId,dashboardId};
		}
		String sql = "select count(*) from( " 
				+ " SELECT * FROM prd_dashboard_tabs WHERE TEMPLATE_ID  = ?	"+dashboardIdCol+"	"
				+ " union all 							"
				+ " SELECT *  FROM prd_dashboard_tabs_pend WHERE TEMPLATE_ID  = ? "+dashboardIdCol+")T1 ";
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public List<PrdSsbiTemplateConfigVb> getTemplateDetail(PrdSsbiTemplateConfigVb dObj){
		List<PrdSsbiTemplateConfigVb> templateLst = new ArrayList<>();
			
		String sql = "SELECT TAPPR.TEMPLATE_ID, TAPPR.TEMPLATE_NAME, TAPPR.TEMPLATE_DETAIL, "
				+ " TAppr.STATUS_NT "
				+ ",TAppr.STATUS,"+StatusNtApprDesc+""
				+ " TAppr.RECORD_INDICATOR_NT"
				+ ",TAppr.RECORD_INDICATOR,"+RecordIndicatorNtApprDesc+""
				+ " TAppr.MAKER, "+makerApprDesc+""
				+ ",TAppr.VERIFIER, "+verifierApprDesc+""
				+ ",TAppr.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
				+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ " FROM prd_ssbi_template_config TAPPR "
				+ " WHERE TAPPR.TEMPLATE_ID = ? ";
		Object[] args = {dObj.getTemplateId()};
		try {
			templateLst = getJdbcTemplate().query(sql, args ,getMapper());
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return templateLst;
	}
	@Override
	protected void setServiceDefaults(){
		serviceName = "prd_ssbi_template_config";
		serviceDesc = "Template Config";
		tableName = "prd_ssbi_template_config";
		childTableName = "prd_ssbi_template_config";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
		
	}

}
