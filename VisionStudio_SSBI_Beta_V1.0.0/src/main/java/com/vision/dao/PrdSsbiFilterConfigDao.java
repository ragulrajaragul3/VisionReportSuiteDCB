package com.vision.dao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.SmartSearchVb;

@Component
public class PrdSsbiFilterConfigDao extends AbstractDao<PrdSsbiFilterConfigVb> {

/*******Mapper Start**********/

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
				PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
				vObject.setFilterId(rs.getString("FILTER_ID"));
				vObject.setCaption(rs.getString("CAPTION"));
				vObject.setFilterSourceId(rs.getString("FILTER_SOURCE_ID"));
				vObject.setDefaultSourceId(rs.getString("DEFAULT_SOURCE_ID"));
				vObject.setFilterTypeAt(rs.getInt("FILTER_TYPE_AT"));
				vObject.setFilterType(rs.getString("FILTER_TYPE"));
				vObject.setFilterTypeDesc(rs.getString("FILTER_TYPE_DESC"));
				vObject.setMultiSelect(rs.getString("MULTI_SELECT"));
				vObject.setCalendarFormat(rs.getString("CALENDAR_FORMAT"));
				vObject.setCalendarFormatDesc(rs.getString("CALENDAR_FORMAT_DESC"));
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
				vObject.setDefaultValueText(rs.getString("DEFAULT_VALUE"));
				return vObject;
			}
		};
		return mapper;
	}

/*******Mapper End**********/
	public List<PrdSsbiFilterConfigVb> getQueryPopupResults(PrdSsbiFilterConfigVb dObj){
		
		Vector<Object> params = new Vector<Object>();
		String statusApprCol = "";
		if(dObj.isNewRecord()) {
			statusApprCol = " WHERE TAppr.STATUS = ? ";
			params.addElement(0);
		}
		
		StringBuffer strBufApprove = new StringBuffer("Select * from ( Select TAppr.FILTER_ID"
			+ ",TAppr.CAPTION"
			+ ",TAppr.FILTER_SOURCE_ID"
			+ ",TAppr.DEFAULT_SOURCE_ID"
			+ ",TAppr.DEFAULT_VALUE"
			+ ",TAppr.FILTER_TYPE_AT"
			+ ",TAppr.FILTER_TYPE,  "+FilterTypeAtApprDesc+""
			+ " TAppr.MULTI_SELECT"
			+ ",TAppr.CALENDAR_FORMAT,"+calendarFormatAtApprDesc+""
			+ " TAppr.STATUS_NT"
			+ ",TAppr.STATUS,"+StatusNtApprDesc+""
			+ " TAppr.RECORD_INDICATOR_NT"
			+ ",TAppr.RECORD_INDICATOR,"+RecordIndicatorNtApprDesc+""
			+ " TAppr.MAKER, "+makerApprDesc+""
			+ ",TAppr.VERIFIER, "+verifierApprDesc+""
			+ ",TAppr.INTERNAL_STATUS,"
			+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TAPPR.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "
			+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
			+ " from PRD_SSBI_FILTER_CONFIG TAppr "+statusApprCol+" )TAppr ");
		String strWhereNotExists = new String( " Not Exists (Select 'X' From PRD_SSBI_FILTER_CONFIG_PEND TPend WHERE TAppr.FILTER_ID = TPend.FILTER_ID )");
		StringBuffer strBufPending = new StringBuffer("Select * from ( Select TPend.FILTER_ID"
				+ ",TPend.CAPTION"
				+ ",TPend.FILTER_SOURCE_ID"
				+ ",TPend.DEFAULT_SOURCE_ID"
				+ ",TPend.DEFAULT_VALUE"
				+ ",TPend.FILTER_TYPE_AT"
				+ ",TPend.FILTER_TYPE,  "+FilterTypeAtPendDesc+""
				+ " TPend.MULTI_SELECT"
				+ ",TPend.CALENDAR_FORMAT,"+calendarFormatAtPendDesc+" "
				+ " TPend.STATUS_NT"
				+ ",TPend.STATUS,"+StatusNtPendDesc+""
				+ " TPend.RECORD_INDICATOR_NT"
				+ ",TPend.RECORD_INDICATOR,"+RecordIndicatorNtPendDesc+""
				+ " TPend.MAKER, "+makerPendDesc+""
				+ ",TPend.VERIFIER, "+verifierPendDesc+""
				+ ",TPend.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TPend.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TPend.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "
				+ "	"+dbFunctionFormats("TPend.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ " from PRD_SSBI_FILTER_CONFIG_PEND TPend ) TPend");
		try {
				if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
					int count = 1;
					for (SmartSearchVb data: dObj.getSmartSearchOpt()){
						if(count == dObj.getSmartSearchOpt().size()) {
							data.setJoinType("");
						} else {
							if(!ValidationUtil.isValid(data.getJoinType()) && !("AND".equalsIgnoreCase(data.getJoinType()) || "OR".equalsIgnoreCase(data.getJoinType()))) {
								data.setJoinType("AND");
							}
						}
						String val = CommonUtils.criteriaBasedVal(data.getCriteria(), data.getValue());
						switch (data.getObject()) {
							case "filterId":
								CommonUtils.addToQuerySearch(" upper(TAppr.FILTER_ID) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.FILTER_ID) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "caption":
								CommonUtils.addToQuerySearch(" upper(TAppr.CAPTION) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.CAPTION) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "filterSourceId":
								CommonUtils.addToQuerySearch(" upper(TAppr.FILTER_SOURCE_ID) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.FILTER_SOURCE_ID) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "defaultSourceId":
								CommonUtils.addToQuerySearch(" upper(TAppr.DEFAULT_SOURCE_ID) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.DEFAULT_SOURCE_ID) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "filterType":
								CommonUtils.addToQuerySearch(" upper(TAppr.FILTER_TYPE_DESC) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.FILTER_TYPE_DESC) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "multiSelect":
								CommonUtils.addToQuerySearch(" upper(TAppr.MULTI_SELECT) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.MULTI_SELECT) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "calendarFormat":
								CommonUtils.addToQuerySearch(" upper(TAppr.CALENDAR_FORMAT_DESC) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.CALENDAR_FORMAT_DESC) "+ val, strBufPending, data.getJoinType());
								break;
								
							case "dbStatus":
								CommonUtils.addToQuerySearch(" upper(TAppr.STATUS_DESC) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.STATUS_DESC) "+ val, strBufPending, data.getJoinType());
								break;
		
							case "recordIndicatorDesc":
								CommonUtils.addToQuerySearch(" upper(TAppr.RECORD_INDICATOR_DESC) "+ val, strBufApprove, data.getJoinType());
								CommonUtils.addToQuerySearch(" upper(TPend.RECORD_INDICATOR_DESC) "+ val, strBufPending, data.getJoinType());
								break;
	
							default:
						}
						count++;
					}
				}
				String orderBy=" Order By DATE_LAST_MODIFIED_1 DESC ";
				if(dObj.isNewRecord()) {
					dObj.setVerificationRequired(false);
					return getQueryPopupResults(dObj, null,strBufApprove, null, orderBy, params);
				}
				else {
					return getQueryPopupResults(dObj,strBufPending, strBufApprove, strWhereNotExists, orderBy, params);
				}
	
			} catch(Exception ex){
				ex.printStackTrace();
				logger.error(((strBufApprove==null)? "strBufApprove is Null":strBufApprove.toString()));
				logger.error("UNION");
				logger.error(((strBufPending==null)? "strBufPending is Null":strBufPending.toString()));
	
				if (params != null) {
					for(int i=0 ; i< params.size(); i++)
						logger.error("objParams[" + i + "]" + params.get(i).toString());
				}
				return null;
			}
		}



	public List<PrdSsbiFilterConfigVb> getQueryResults(PrdSsbiFilterConfigVb dObj, int intStatus){

		setServiceDefaults();

		List<PrdSsbiFilterConfigVb> collTemp = null;

		final int intKeyFieldsCount = 1;
		String strQueryAppr = new String("Select TAppr.FILTER_ID"
			+ ",TAppr.CAPTION "
			+ ",TAppr.FILTER_SOURCE_ID "
			+ ",TAppr.DEFAULT_SOURCE_ID "
			+ ",TAppr.DEFAULT_VALUE"
			+ ",TAppr.FILTER_TYPE_AT "
			+ ",TAppr.FILTER_TYPE,  "+FilterTypeAtApprDesc+""
			+ " TAppr.MULTI_SELECT "
			+ ",TAppr.CALENDAR_FORMAT,"+calendarFormatAtApprDesc+" "
			+ " TAppr.STATUS_NT "
			+ ",TAppr.STATUS,"+StatusNtApprDesc+""
			+ " TAppr.RECORD_INDICATOR_NT"
			+ ",TAppr.RECORD_INDICATOR,"+RecordIndicatorNtApprDesc+""
			+ " TAppr.MAKER, "+makerApprDesc+""
			+ ",TAppr.VERIFIER, "+verifierApprDesc+""
			+ ",TAppr.INTERNAL_STATUS,"
			+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
			+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
			+ " from PRD_SSBI_FILTER_CONFIG TAppr  WHERE FILTER_ID = ?  ");
		String strQueryPend = new String("Select TPend.FILTER_ID"
			+ ",TPend.CAPTION "
			+ ",TPend.FILTER_SOURCE_ID "
			+ ",TPend.DEFAULT_SOURCE_ID "
			+ ",TPend.DEFAULT_VALUE"
			+ ",TPend.FILTER_TYPE_AT "
			+ ",TPend.FILTER_TYPE,  "+FilterTypeAtPendDesc+""
			+ " TPend.MULTI_SELECT "
			+ ",TPend.CALENDAR_FORMAT,"+calendarFormatAtPendDesc+" "
			+ " TPend.STATUS_NT "
			+ ",TPend.STATUS,"+StatusNtPendDesc+""
			+ " TPend.RECORD_INDICATOR_NT"
			+ ",TPend.RECORD_INDICATOR,"+RecordIndicatorNtPendDesc+""
			+ " TPend.MAKER, "+makerPendDesc+""
			+ ",TPend.VERIFIER, "+verifierPendDesc+""
			+ ",TPend.INTERNAL_STATUS,"
			+ "	"+dbFunctionFormats("TPend.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
			+ "	"+dbFunctionFormats("TPend.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
			+ " from PRD_SSBI_FILTER_CONFIG_PEND TPend WHERE FILTER_ID = ?   ");

		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = dObj.getFilterId();

		try{
			if(!dObj.isVerificationRequired()){intStatus =0;}
			if(intStatus == 0){
				//logger.info("Executing approved query");
				collTemp = getJdbcTemplate().query(strQueryAppr.toString(),objParams,getMapper());
			}else{
				//logger.info("Executing pending query");
				collTemp = getJdbcTemplate().query(strQueryPend.toString(),objParams,getMapper());
			}
			return collTemp;
		}catch(Exception ex){
				ex.printStackTrace();
				logger.error("Error: getQueryResults Exception :   ");
				if(intStatus == 0)
					logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));
				else
					logger.error(((strQueryPend == null) ? "strQueryPend is Null" : strQueryPend.toString()));

				if (objParams != null)
				for(int i=0 ; i< objParams.length; i++)
					logger.error("objParams[" + i + "]" + objParams[i].toString());
				return null;
				}
	}
	@Override
	protected List<PrdSsbiFilterConfigVb> selectApprovedRecord(PrdSsbiFilterConfigVb vObject){
		return getQueryResults(vObject, Constants.STATUS_ZERO);
	}


	@Override
	protected List<PrdSsbiFilterConfigVb> doSelectPendingRecord(PrdSsbiFilterConfigVb vObject){
		return getQueryResults(vObject, Constants.STATUS_PENDING);
	}


	@Override
	protected int getStatus(PrdSsbiFilterConfigVb records){return records.getDbStatus();}


	@Override
	protected void setStatus(PrdSsbiFilterConfigVb vObject,int status){vObject.setDbStatus(status);}


	@Override
	protected int doInsertionAppr(PrdSsbiFilterConfigVb vObject){
		String query =	"Insert Into PRD_SSBI_FILTER_CONFIG (FILTER_ID, CAPTION, FILTER_SOURCE_ID, DEFAULT_SOURCE_ID, FILTER_TYPE_AT,"
				+ " FILTER_TYPE, MULTI_SELECT, CALENDAR_FORMAT, STATUS_NT, STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER,"
				+ " VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION,DEFAULT_VALUE)"+ 
		 "Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+",?)"; 
		Object[] args = { vObject.getFilterId(), vObject.getCaption(), vObject.getFilterSourceId(),
				vObject.getDefaultSourceId(), vObject.getFilterTypeAt(), vObject.getFilterType(),
				vObject.getMultiSelect(), vObject.getCalendarFormat(), vObject.getStatusNt(), vObject.getDbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(), vObject.getVerifier(),
				vObject.getInternalStatus() ,vObject.getDefaultValueText() };

		 return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doInsertionPend(PrdSsbiFilterConfigVb vObject){
		String query =	"Insert Into PRD_SSBI_FILTER_CONFIG_PEND (FILTER_ID, CAPTION, FILTER_SOURCE_ID, "
				+ "DEFAULT_SOURCE_ID, FILTER_TYPE_AT, FILTER_TYPE, MULTI_SELECT, CALENDAR_FORMAT, STATUS_NT, "
				+ "STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, "
				+ "DATE_LAST_MODIFIED, DATE_CREATION,DEFAULT_VALUE)"+ 
		 " Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+",?)"; 
		
		Object[] args = {vObject.getFilterId(), vObject.getCaption(), vObject.getFilterSourceId(), vObject.getDefaultSourceId(), 
				vObject.getFilterTypeAt(), vObject.getFilterType(), vObject.getMultiSelect(), vObject.getCalendarFormat(),
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), 
				vObject.getMaker(), vObject.getVerifier(), vObject.getInternalStatus(),vObject.getDefaultValueText() };
		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doInsertionPendWithDc(PrdSsbiFilterConfigVb vObject){
		String query =	"Insert Into PRD_SSBI_FILTER_CONFIG_PEND (FILTER_ID, CAPTION, FILTER_SOURCE_ID,"
				+ " DEFAULT_SOURCE_ID, FILTER_TYPE_AT, FILTER_TYPE, MULTI_SELECT, CALENDAR_FORMAT, STATUS_NT, "
				+ " STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, "
				+ " DATE_CREATION,DEFAULT_VALUE)"+ 
		 "Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("DATE_CREATION")+",?)";
		
		Object[] args = {vObject.getFilterId(), vObject.getCaption(), vObject.getFilterSourceId(), vObject.getDefaultSourceId(), 
				vObject.getFilterTypeAt(), vObject.getFilterType(), vObject.getMultiSelect(), vObject.getCalendarFormat(), 
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), 
				vObject.getMaker(), vObject.getVerifier(), vObject.getInternalStatus(),
				vObject.getDateCreation(),vObject.getDefaultValueText()};
		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doUpdateAppr(PrdSsbiFilterConfigVb vObject){
	String query = "Update PRD_SSBI_FILTER_CONFIG Set CAPTION = ?, FILTER_SOURCE_ID = ?, DEFAULT_SOURCE_ID = ?, DEFAULT_VALUE = ?,"
			+ " FILTER_TYPE_AT = ?, FILTER_TYPE = ?, MULTI_SELECT = ?, CALENDAR_FORMAT = ?, STATUS_NT = ?, STATUS = ?, "
			+ " RECORD_INDICATOR_NT = ?, RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ?, INTERNAL_STATUS = ?, "
			+ " DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+" WHERE FILTER_ID = ? ";
		Object[] args = {vObject.getCaption() , vObject.getFilterSourceId() , vObject.getDefaultSourceId() ,
				vObject.getDefaultValueText(),vObject.getFilterTypeAt() , vObject.getFilterType() , vObject.getMultiSelect() , 
				vObject.getCalendarFormat() , vObject.getStatusNt() , vObject.getDbStatus() , 
				vObject.getRecordIndicatorNt() , vObject.getRecordIndicator() , vObject.getMaker() , 
				vObject.getVerifier() , vObject.getInternalStatus() ,  vObject.getFilterId() };

		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doUpdatePend(PrdSsbiFilterConfigVb vObject){
	String query = "Update PRD_SSBI_FILTER_CONFIG_PEND Set CAPTION = ?, FILTER_SOURCE_ID = ?,DEFAULT_VALUE = ?,"
			+ " DEFAULT_SOURCE_ID = ?, FILTER_TYPE_AT = ?, FILTER_TYPE = ?, "
			+ "MULTI_SELECT = ?, CALENDAR_FORMAT = ?, STATUS_NT = ?, STATUS = ?,"
			+ " RECORD_INDICATOR_NT = ?, RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ?, "
			+ "INTERNAL_STATUS = ?, DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+"  WHERE FILTER_ID = ? ";
		Object[] args = {vObject.getCaption() , vObject.getFilterSourceId() , vObject.getDefaultValueText(),vObject.getDefaultSourceId() , 
				vObject.getFilterTypeAt() , vObject.getFilterType() , vObject.getMultiSelect() , 
				vObject.getCalendarFormat() , vObject.getStatusNt() , vObject.getDbStatus() ,
				vObject.getRecordIndicatorNt() , vObject.getRecordIndicator() , vObject.getMaker() , 
				vObject.getVerifier() , vObject.getInternalStatus(), vObject.getFilterId()};

		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doDeleteAppr(PrdSsbiFilterConfigVb vObject){
		String query = "Delete From PRD_SSBI_FILTER_CONFIG Where FILTER_ID = ?  ";
		Object[] args = { vObject.getFilterId() };
		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int deletePendingRecord(PrdSsbiFilterConfigVb vObject){
		String query = "Delete From PRD_SSBI_FILTER_CONFIG_PEND Where FILTER_ID = ?  ";
		Object[] args = { vObject.getFilterId() };
		return getJdbcTemplate().update(query,args);
	}


	@Override
	protected String getAuditString(PrdSsbiFilterConfigVb vObject){
		final String auditDelimiter = vObject.getAuditDelimiter();
		final String auditDelimiterColVal = vObject.getAuditDelimiterColVal();
		StringBuffer strAudit = new StringBuffer("");
			if(ValidationUtil.isValid(vObject.getFilterId()))
				strAudit.append("FILTER_ID"+auditDelimiterColVal+vObject.getFilterId().trim());
			else
				strAudit.append("FILTER_ID"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getCaption()))
				strAudit.append("CAPTION"+auditDelimiterColVal+vObject.getCaption().trim());
			else
				strAudit.append("CAPTION"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getFilterSourceId()))
				strAudit.append("FILTER_SOURCE_ID"+auditDelimiterColVal+vObject.getFilterSourceId().trim());
			else
				strAudit.append("FILTER_SOURCE_ID"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDefaultSourceId()))
				strAudit.append("DEFAULT_SOURCE_ID"+auditDelimiterColVal+vObject.getDefaultSourceId().trim());
			else
				strAudit.append("DEFAULT_SOURCE_ID"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

				strAudit.append("FILTER_TYPE_AT"+auditDelimiterColVal+vObject.getFilterTypeAt());
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getFilterType()))
				strAudit.append("FILTER_TYPE"+auditDelimiterColVal+vObject.getFilterType().trim());
			else
				strAudit.append("FILTER_TYPE"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getMultiSelect()))
				strAudit.append("MULTI_SELECT"+auditDelimiterColVal+vObject.getMultiSelect().trim());
			else
				strAudit.append("MULTI_SELECT"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getCalendarFormat()))
				strAudit.append("CALENDAR_FORMAT"+auditDelimiterColVal+vObject.getCalendarFormat().trim());
			else
				strAudit.append("CALENDAR_FORMAT"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

				strAudit.append("STATUS_NT"+auditDelimiterColVal+vObject.getStatusNt());
			strAudit.append(auditDelimiter);

				strAudit.append("STATUS"+auditDelimiterColVal+vObject.getDbStatus());
			strAudit.append(auditDelimiter);

				strAudit.append("RECORD_INDICATOR_NT"+auditDelimiterColVal+vObject.getRecordIndicatorNt());
			strAudit.append(auditDelimiter);

				strAudit.append("RECORD_INDICATOR"+auditDelimiterColVal+vObject.getRecordIndicator());
			strAudit.append(auditDelimiter);

				strAudit.append("MAKER"+auditDelimiterColVal+vObject.getMaker());
			strAudit.append(auditDelimiter);

				strAudit.append("VERIFIER"+auditDelimiterColVal+vObject.getVerifier());
			strAudit.append(auditDelimiter);

				strAudit.append("INTERNAL_STATUS"+auditDelimiterColVal+vObject.getInternalStatus());
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDateLastModified()))
				strAudit.append("DATE_LAST_MODIFIED"+auditDelimiterColVal+vObject.getDateLastModified().trim());
			else
				strAudit.append("DATE_LAST_MODIFIED"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDateCreation()))
				strAudit.append("DATE_CREATION"+auditDelimiterColVal+vObject.getDateCreation().trim());
			else
				strAudit.append("DATE_CREATION"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

		return strAudit.toString();
		}

	@Override
	protected void setServiceDefaults(){
		serviceName = "PrdFilterConfig";
		serviceDesc = "Filter Config";
		tableName = "PRD_SSBI_FILTER_CONFIG";
		childTableName = "PRD_SSBI_FILTER_CONFIG";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
		
	}


}
