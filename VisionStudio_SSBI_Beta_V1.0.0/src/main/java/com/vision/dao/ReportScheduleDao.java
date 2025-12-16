package com.vision.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.ReportScheduleVb;
import com.vision.vb.SmartSearchVb;
import com.vision.vb.VisionUsersVb;
@Component
public class ReportScheduleDao extends AbstractDao<ReportScheduleVb>{
	protected RowMapper getMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportScheduleVb vObject = new ReportScheduleVb();
				vObject.setReportId(rs.getString("REPORT_ID"));
				vObject.setReportDescription(rs.getString("REPORT_DESCRIPTION"));
				vObject.setScheduleSequenceNo(rs.getString("RS_SCHEDULE_SEQ"));
				vObject.setVisionId(rs.getInt("VISION_ID"));
				vObject.setRssFrequencyDesc(rs.getString("RSS_FREQUENCY_DESC"));
				vObject.setNextScheduleDate(rs.getString("NEXT_SCHEDULE_DATE"));
				vObject.setRssStatusDesc(rs.getString("RSS_STATUS_DESC"));
				vObject.setUserName(rs.getString("USER_NAME"));
				vObject.setEmailTo(rs.getString("EMAIL_TO"));
				vObject.setEmailCc(rs.getString("EMAIL_CC"));
				vObject.setReportType(rs.getString("REPORT_TYPE"));
				vObject.setReportTypeDesc(rs.getString("REPORT_TYPE_DESC"));
				vObject.setAllowOperation(rs.getString("ALLOW_MODIFY"));
				vObject.setMaker(rs.getInt("MAKER"));
				return vObject;
			}
		};
		return mapper;
	}
	public RowMapper getQueryResultsMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportScheduleVb reportScheduleVb = new ReportScheduleVb();
				reportScheduleVb.setReportId(rs.getString("REPORT_ID"));
				reportScheduleVb.setScheduleSequenceNo(rs.getString("RS_SCHEDULE_SEQ"));
				reportScheduleVb.setVisionId(rs.getInt("VISION_ID"));
				reportScheduleVb.setUserName(rs.getString("User_Name"));
				reportScheduleVb.setBurstId(rs.getString("BURST_ID"));
				reportScheduleVb.setBurstFlag(rs.getString("BURST_FLAG"));
				//reportScheduleVb.setScheduleType(rs.getString("SCHEDULE_TYPE"));
				reportScheduleVb.setScheduleStartDate(rs.getString("SCHEDULE_START_DATE"));
				reportScheduleVb.setScheduleEndDate(rs.getString("SCHEDULE_END_DATE"));
				reportScheduleVb.setRssFrequencyAt(rs.getInt("RSS_FREQUENCY_AT"));
				reportScheduleVb.setRssFrequency(rs.getString("RSS_FREQUENCY"));
				reportScheduleVb.setRssFrequencyDesc(rs.getString("RSS_FREQUENCY_DESC"));
				reportScheduleVb.setAttachXlFlag(rs.getString("ATTACH_XL_FLAG"));
				reportScheduleVb.setAttachHtmlFlag(rs.getString("ATTACH_HTML_FLAG"));
				reportScheduleVb.setAttachPdfFlag(rs.getString("ATTACH_PDF_FLAG"));
				reportScheduleVb.setEmailFileFlag(rs.getString("EMAIL_FILE_FLAG"));
				reportScheduleVb.setFtpFileFlag(rs.getString("FTP_FILE_FLAG"));
				reportScheduleVb.setFtpConnectivityDetails(rs.getString("FTP_CONNECTIVITY_DETAILS"));
				reportScheduleVb.setXlExportTypeAt(rs.getInt("XL_EXPORT_TYPE_AT"));
				reportScheduleVb.setXlExportType(rs.getString("XL_EXPORT_TYPE"));
				reportScheduleVb.setBlankReportFlag(rs.getString("SCH_BLANK_REPORT_FLAG"));
				reportScheduleVb.setEmailSubject(rs.getString("EMAIL_SUBJECT"));
				reportScheduleVb.setEmailHeader(rs.getString("EMAIL_HEADER"));
				reportScheduleVb.setEmailFooter(rs.getString("EMAIL_FOOTER"));
				reportScheduleVb.setScalingFactorValue(rs.getString("SCALLING_FACTOR"));
				reportScheduleVb.setPromptvalue1(rs.getString("PROMPT_VALUE_1"));
				reportScheduleVb.setPromptvalue2(rs.getString("PROMPT_VALUE_2"));
				reportScheduleVb.setPromptvalue3(rs.getString("PROMPT_VALUE_3"));
				reportScheduleVb.setPromptvalue4(rs.getString("PROMPT_VALUE_4"));
				reportScheduleVb.setPromptvalue5(rs.getString("PROMPT_VALUE_5"));
				reportScheduleVb.setPromptvalue6(rs.getString("PROMPT_VALUE_6"));
				reportScheduleVb.setPromptvalue7(rs.getString("PROMPT_VALUE_7"));
				reportScheduleVb.setPromptvalue8(rs.getString("PROMPT_VALUE_8"));
				reportScheduleVb.setPromptvalue9(rs.getString("PROMPT_VALUE_9"));
				reportScheduleVb.setPromptvalue10(rs.getString("PROMPT_VALUE_10"));
				reportScheduleVb.setPromptdesc1(rs.getString("PROMPT_VALUE_1_DESC"));
				reportScheduleVb.setPromptdesc2(rs.getString("PROMPT_VALUE_2_DESC"));
				reportScheduleVb.setPromptdesc3(rs.getString("PROMPT_VALUE_3_DESC"));
				reportScheduleVb.setPromptdesc4(rs.getString("PROMPT_VALUE_4_DESC"));
				reportScheduleVb.setPromptdesc5(rs.getString("PROMPT_VALUE_5_DESC"));
				reportScheduleVb.setPromptdesc6(rs.getString("PROMPT_VALUE_6_DESC"));
				reportScheduleVb.setPromptdesc7(rs.getString("PROMPT_VALUE_7_DESC"));
				reportScheduleVb.setPromptdesc8(rs.getString("PROMPT_VALUE_8_DESC"));
				reportScheduleVb.setPromptdesc9(rs.getString("PROMPT_VALUE_9_DESC"));
				reportScheduleVb.setPromptdesc10(rs.getString("PROMPT_VALUE_10_DESC"));
				reportScheduleVb.setPromptLabel1(rs.getString("PROMPT_LABEL_1"));
				reportScheduleVb.setPromptLabel2(rs.getString("PROMPT_LABEL_2"));
				reportScheduleVb.setPromptLabel3(rs.getString("PROMPT_LABEL_3"));
				reportScheduleVb.setPromptLabel4(rs.getString("PROMPT_LABEL_4"));
				reportScheduleVb.setPromptLabel5(rs.getString("PROMPT_LABEL_5"));
				reportScheduleVb.setPromptLabel6(rs.getString("PROMPT_LABEL_6"));
				reportScheduleVb.setPromptLabel7(rs.getString("PROMPT_LABEL_7"));
				reportScheduleVb.setPromptLabel8(rs.getString("PROMPT_LABEL_8"));
				reportScheduleVb.setPromptLabel9(rs.getString("PROMPT_LABEL_9"));
				reportScheduleVb.setPromptLabel10(rs.getString("PROMPT_LABEL_10"));
				reportScheduleVb.setRsScheduleStatusNt(rs.getInt("RSS_STATUS_NT"));
				reportScheduleVb.setRsScheduleStatus(rs.getInt("RSS_STATUS"));
				reportScheduleVb.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				reportScheduleVb.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				reportScheduleVb.setMaker(rs.getLong("MAKER"));
				reportScheduleVb.setVerifier(rs.getLong("VERIFIER"));
				reportScheduleVb.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				reportScheduleVb.setDateCreation(rs.getString("DATE_CREATION"));
				reportScheduleVb.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				reportScheduleVb.setDateLastUpdated(rs.getString("DATE_LAST_UPDATED"));
				reportScheduleVb.setStartTime(rs.getString("INTERVAL_X_STARTTIME"));
				reportScheduleVb.setEndTime(rs.getString("INTERVAL_X_ENDTIME"));
				reportScheduleVb.setDays(rs.getString("INTERVAL_X_DAYS"));
				reportScheduleVb.setHours(rs.getString("INTERVAL_X_HOURS"));
				reportScheduleVb.setMinutes(rs.getString("INTERVAL_X_MINS"));
				reportScheduleVb.setDaysOfWeek(rs.getString("DAYS_OF_WEEK"));
				reportScheduleVb.setMonthOfYear(rs.getString("MONTHS_OF_YEAR"));
				reportScheduleVb.setDayOfMonth(rs.getString("DAY_OF_THE_MONTH"));
				reportScheduleVb.setReadinessScriptsTypeAt(rs.getInt("READINESS_SCRIPTS_TYPE_AT"));
				reportScheduleVb.setReadinessScriptsType(rs.getString("READINESS_SCRIPTS_TYPE"));
				reportScheduleVb.setReadinessScripts(rs.getString("READINESS_SCRIPTS"));
				reportScheduleVb.setSchIterationMins(rs.getInt("SCH_ITERATION_MINS"));
				reportScheduleVb.setSchMaxIterationCounts(rs.getInt("SCH_MAX_ITERATION_COUNT"));
				reportScheduleVb.setRssNextSchTypeAt(rs.getInt("RSS_NEXT_SCH_TYPE_AT"));
				reportScheduleVb.setRssNextSchType(rs.getString("RSS_NEXT_SCH_TYPE"));
				reportScheduleVb.setNextScheduleDate(rs.getString("NEXT_SCHEDULE_DATE"));
				reportScheduleVb.setPrevScheduleDate(rs.getString("PREV_SCHEDULE_DATE"));
				reportScheduleVb.setBurstScriptsTypeAt(rs.getInt("BURST_SCRIPTS_TYPE_AT"));
				reportScheduleVb.setBurstScriptsType(rs.getString("BURST_SCRIPTS_TYPE"));
				reportScheduleVb.setBurstScripts(rs.getString("BURST_SCRIPTS"));
				reportScheduleVb.setAttachFileName(rs.getString("ATTACH_FILE_NAME"));
				reportScheduleVb.setPriority(rs.getInt("PRIORITY"));
				reportScheduleVb.setTimeZoneCountryCode(rs.getString("TIMEZONE_COUNTRY_CODE"));
				reportScheduleVb.setScheduleGroupAt(rs.getInt("SCHEDULE_GROUP_AT"));
				reportScheduleVb.setScheduleGroup(rs.getString("SCHEDULE_GROUP"));
				reportScheduleVb.setScheduleSubGroupAt(rs.getInt("SCHEDULE_SUBGROUP_AT"));
				reportScheduleVb.setScheduleSubGroup(rs.getString("SCHEDULE_SUBGROUP"));
				reportScheduleVb.setEmailTo(rs.getString("EMAIL_TO"));
				reportScheduleVb.setEmailCc(rs.getString("EMAIL_CC"));
				reportScheduleVb.setEmailBcc(rs.getString("EMAIL_BCC"));
				reportScheduleVb.setEmailFcc(rs.getString("EMAIL_FCC"));
				reportScheduleVb.setEmailToStatus(rs.getString("EMAIL_TO_Status"));
				reportScheduleVb.setEmailCcStatus(rs.getString("EMAIL_CC_Status"));
				reportScheduleVb.setEmailBccStatus(rs.getString("EMAIL_BCC_Status"));
				reportScheduleVb.setEmailFccStatus(rs.getString("EMAIL_FCC_Status"));
				reportScheduleVb.setDatabaseConnectivityDetails(rs.getString("DB_CONNECTIVITY_DETAILS"));
				reportScheduleVb.setServerConnectivityDetails(rs.getString("SERVER_CONNECTIVITY_DETAILS"));
				reportScheduleVb.setReportType(rs.getString("REPORT_TYPE"));
				return reportScheduleVb;
			}
		};
		return mapper;
	}
	public List<AlphaSubTabVb> getScheduledReportIdLst() throws DataAccessException {
		String sql = "select DISTINCT REPORT_ID,(SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE RS.REPORT_ID = T1.REPORT_ID) REPORT_DESCRIPTION "
				+ " from PRD_RS_SCHEDULE RS ";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObject = new AlphaSubTabVb();
				vObject.setAlphaSubTab(rs.getString("REPORT_ID"));
				vObject.setDescription(rs.getString("REPORT_ID") + " - " + rs.getString("REPORT_DESCRIPTION"));
				return vObject;
			}
		};
		List<AlphaSubTabVb> ScheduledreportLst = getJdbcTemplate().query(sql, mapper);
		return ScheduledreportLst;
	}
	public List<AlphaSubTabVb> getMasterReportIdLst() { 
		String sql = "";
		try {
			if("ORACLE".equalsIgnoreCase(databaseType)){
				sql = " SELECT REPORT_ID ALPHA_TAB,REPORT_ID||' - '||REPORT_TITLE ALPHA_TAB_DESCRIPTION,SCHEDULE_FILTER FROM PRD_REPORT_MASTER where STATUS = 0 and REPORT_TYPE = 'G'";
			}else if("MSSQL".equalsIgnoreCase(databaseType)){
				sql = " SELECT REPORT_ID ALPHA_TAB,REPORT_ID+' - '+REPORT_TITLE ALPHA_TAB_DESCRIPTION,SCHEDULE_FILTER FROM PRD_REPORT_MASTER where STATUS = 0 and REPORT_TYPE = 'G'";
			}
			return getJdbcTemplate().query(sql, getMasterReportIdLstMapper());
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("error");
			return new ArrayList<>();
		}
		
	}
	public List<AlphaSubTabVb> getCatalogIdLst() { 
			String sql = "";
			setServiceDefaults();
			try {
				if("ORACLE".equalsIgnoreCase(databaseType)){
					sql =" select DISTINCT T1.CATALOG_ID,  T1.REPORT_ID ALPHA_TAB, T1.REPORT_ID || ' - ' || T1.REPORT_DESCRIPTION ALPHA_TAB_DESCRIPTION "+
						" from (VC_REPORT_DEFS_SELFBI T1 JOIN VCQD_QUERIES T2  " +
						"     ON (T1.REPORT_ID = T2.VCQD_QUERY_ID))  Left outer JOIN  VCQD_QUERIES_ACCESS T3 ON (T2.VCQD_QUERY_ID = T3.VCQD_QUERY_ID) " +
						" WHERE (   T3.MAKER = '"+intCurrentUserId+"' "+
						" OR (T3.USER_GROUP||'-'|| T3.USER_PROFILE IN ("+userGrpProfile+") AND T3.MAKER = '0')) or (T2.MAKER = '"+intCurrentUserId+"')  ";
				}else if("MSSQL".equalsIgnoreCase(databaseType)){
					sql =" select  DISTINCT T1.CATALOG_ID, T1.REPORT_ID ALPHA_TAB, T1.REPORT_ID + ' - ' + T1.REPORT_DESCRIPTION ALPHA_TAB_DESCRIPTION "+
						" from (VC_REPORT_DEFS_SELFBI T1 JOIN VCQD_QUERIES T2  " +
						"     ON (T1.REPORT_ID = T2.VCQD_QUERY_ID))  Left outer JOIN  VCQD_QUERIES_ACCESS T3 ON (T2.VCQD_QUERY_ID = T3.VCQD_QUERY_ID) " +
						" WHERE (   T3.MAKER = '"+intCurrentUserId+"' "+
						" OR (T3.USER_GROUP+'-'+T3.USER_PROFILE IN ("+userGrpProfile+") AND T3.MAKER = '0')) or (T2.MAKER = '"+intCurrentUserId+"')  ";
				}
				return getJdbcTemplate().query(sql, getCatalogIdLstMapper());
			} catch (Exception e) {
				e.printStackTrace();
				logger.error("error");
				return new ArrayList<>();
			}
			
		}
	protected RowMapper getMasterReportIdLstMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaSubTab(rs.getString("ALPHA_TAB"));
				alphaSubTabVb.setDescription(rs.getString("ALPHA_TAB_DESCRIPTION"));
				alphaSubTabVb.setMakerName(rs.getString("SCHEDULE_FILTER"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}
	protected RowMapper getCatalogIdLstMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaSubTab(rs.getString("ALPHA_TAB"));
				alphaSubTabVb.setDescription(rs.getString("ALPHA_TAB_DESCRIPTION"));
				alphaSubTabVb.setMakerName(rs.getString("CATALOG_ID"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}
	public List<ReportScheduleVb> getQueryPopupResults(ReportScheduleVb dObj) {
		Vector<Object> params = new Vector<Object>();
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		StringBuffer strBufApprove = null;
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			strBufApprove = new StringBuffer("SELECT * FROM ( SELECT RS.REPORT_ID,RS.MAKER,TO_NUMBER(RS.RS_SCHEDULE_SEQ) RS_SCHEDULE_SEQ,RS.VISION_ID,"
				+ " CASE WHEN RS.REPORT_type = 'R' THEN (SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE RS.REPORT_ID = T1.REPORT_ID) "
				+ "	WHEN RS.REPORT_type = 'C' THEN (SELECT REPORT_DESCRIPTION FROM VC_REPORT_DEFS_SELFBI  WHERE  REPORT_ID = RS.REPORT_ID) "
				+ " END REPORT_DESCRIPTION,  " 
				+ "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =RS.RSS_FREQUENCY_AT  AND ALPHA_SUB_TAB =RS.RSS_FREQUENCY )RSS_FREQUENCY_DESC, "
				+ "TO_CHAR(RS.NEXT_SCHEDULE_DATE,'DD-Mon-RRRR HH24:MI:SS') NEXT_SCHEDULE_DATE, " 
				+ "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB =RS.RSS_STATUS_NT  AND NUM_SUB_TAB =RS.RSS_STATUS )RSS_STATUS_DESC, "
				+ "(SELECT USER_NAME FROM VISION_USERS_VW WHERE VISION_ID = RS.MAKER ) USER_NAME,"
				+ "(SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = RS.REPORT_ID "
				+ " AND VISION_ID = RS.VISION_ID AND RS_SCHEDULE_SEQ= RS.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'TO') EMAIL_TO, "
	            + " (SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = RS.REPORT_ID "
	            + " AND VISION_ID = RS.VISION_ID AND RS_SCHEDULE_SEQ= RS.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'CC') EMAIL_CC,RS.REPORT_TYPE, "
	            + "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =RS.REPORT_TYPE_AT  AND ALPHA_SUB_TAB =RS.REPORT_TYPE ) REPORT_TYPE_DESC, "
	            + " case WHEN MAKER not IN ('"+visionUsersVb.getVisionId()+"') THEN 'N'  ELSE 'Y' END ALLOW_MODIFY "
				+ " FROM PRD_RS_SCHEDULE RS) APPR "
				+ " where (MAKER  = '"+visionUsersVb.getVisionId()+"' OR upper(email_to) LIKE upper('%"+visionUsersVb.getUserEmailId()+"%')) ");
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			strBufApprove = new StringBuffer("SELECT * FROM ( SELECT RS.REPORT_ID,RS.MAKER,RS.RS_SCHEDULE_SEQ RS_SCHEDULE_SEQ,RS.VISION_ID,(SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE RS.REPORT_ID = T1.REPORT_ID) REPORT_DESCRIPTION,  " 
				+ "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =RS.RSS_FREQUENCY_AT  AND ALPHA_SUB_TAB =RS.RSS_FREQUENCY )RSS_FREQUENCY_DESC, "
				+ "FORMAT(RS.NEXT_SCHEDULE_DATE,'dd-MMM-yyyy HH:mm:ss') NEXT_SCHEDULE_DATE, " 
				+ "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB =RS.RSS_STATUS_NT  AND NUM_SUB_TAB =RS.RSS_STATUS )RSS_STATUS_DESC, "
				+ "(SELECT USER_NAME FROM VISION_USERS_VW WHERE VISION_ID = RS.MAKER ) USER_NAME,"
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = RS.REPORT_ID "
				+ "  AND VISION_ID = RS.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = RS.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'TO' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_TO, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = RS.REPORT_ID "
				+ "  AND VISION_ID = RS.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = RS.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'CC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_CC, "
	            + "RS.REPORT_TYPE, "
	            + "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =RS.REPORT_TYPE_AT  AND ALPHA_SUB_TAB =RS.REPORT_TYPE ) REPORT_TYPE_DESC, "
	            + " case WHEN MAKER not IN ('"+visionUsersVb.getVisionId()+"') THEN 'N'  ELSE 'Y' END ALLOW_MODIFY "
				+ " FROM PRD_RS_SCHEDULE RS) APPR "
				+ " where (MAKER  = '"+visionUsersVb.getVisionId()+"' OR upper(email_to) LIKE upper('%"+visionUsersVb.getUserEmailId()+"%')) ");
		}
		   
		try {
			/*if (ValidationUtil.isValid(visionUsersVb.getVisionId())) {
				params.addElement(new Integer(visionUsersVb.getVisionId()));
				CommonUtils.addToQuery("APPR.VISION_ID = ?", strBufApprove);
			}*/
			Boolean flag = true;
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
					if (flag) {
						strBufApprove = strBufApprove.append(" AND ");
						flag = false;
					}
					switch (data.getObject()) {
					case "scheduleSequenceNo":
						CommonUtils.addToQuerySearch(" upper(APPR.RS_SCHEDULE_SEQ) "+ val, strBufApprove, data.getJoinType());
						break;

					case "reportId":
						CommonUtils.addToQuerySearch(" upper(APPR.REPORT_ID) "+ val, strBufApprove, data.getJoinType());
						break;
						
					case "reportDescription":
						CommonUtils.addToQuerySearch(" upper(APPR.REPORT_DESCRIPTION) "+ val, strBufApprove, data.getJoinType());
						break;

					case "rssFrequencyDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.RSS_FREQUENCY_DESC) "+ val, strBufApprove, data.getJoinType());
						break;
						
					case "nextScheduleDate":
						CommonUtils.addToQuerySearch(" upper(APPR.NEXT_SCHEDULE_DATE) "+ val, strBufApprove, data.getJoinType());
						break;
						
					case "rssStatusDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.RSS_STATUS_DESC) "+ val, strBufApprove, data.getJoinType());
						break;	
						
					case "userName":
						CommonUtils.addToQuerySearch(" upper(APPR.USER_NAME) "+ val, strBufApprove, data.getJoinType());
						break;
						
					case "reportTypeDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.REPORT_TYPE_DESC) "+ val, strBufApprove, data.getJoinType());
						break;	
						
					default:
					}
					count++;
				}
			}
			String orderBy = " Order By RS_SCHEDULE_SEQ,REPORT_ID";
			return getQueryPopupResults(dObj,new StringBuffer(), strBufApprove, null, orderBy, params);

		} catch (Exception ex) {
			ex.printStackTrace();
			/*logger.error(((strBufApprove == null) ? "strBufApprove is Null" : strBufApprove.toString()));

			if (params != null)
				for (int i = 0; i < params.size(); i++)
					logger.error("objParams[" + i + "]" + params.get(i).toString());
*/			return null;

		}
	}
	public List<ReportScheduleVb> getQueryResults(ReportScheduleVb dObj, int intStatus){
		setServiceDefaults();
		List<ReportScheduleVb> collTemp = null;
		StringBuffer strQueryAppr = null;
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			strQueryAppr = new StringBuffer("SELECT TAPPR.REPORT_ID, TAPPR.VISION_ID,(SELECT USER_NAME FROM VISION_USERS_VW WHERE VISION_ID = '"+dObj.getVisionId()+"') USER_NAME, TAPPR.RS_SCHEDULE_SEQ, TAPPR.BURST_ID, TAPPR.BURST_FLAG, "
				+ " TO_CHAR(FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.SCHEDULE_START_DATE),'DD-Mon-RRRR HH24:MI') SCHEDULE_START_DATE, "
				+ " TO_CHAR(FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.SCHEDULE_END_DATE),'DD-Mon-RRRR HH24:MI') SCHEDULE_END_DATE, TAPPR.RSS_FREQUENCY_AT, TAPPR.RSS_FREQUENCY, "
				+ " (SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =TAPPR.RSS_FREQUENCY_AT  AND ALPHA_SUB_TAB =TAPPR.RSS_FREQUENCY )RSS_FREQUENCY_DESC,TAPPR.ATTACH_XL_FLAG,"
				+ " TAPPR.ATTACH_HTML_FLAG, TAPPR.ATTACH_PDF_FLAG, TAPPR.EMAIL_FILE_FLAG, TAPPR.FTP_FILE_FLAG, TAPPR.FTP_CONNECTIVITY_DETAILS,"
				+ " TAPPR.XL_EXPORT_TYPE_AT, TAPPR.XL_EXPORT_TYPE, TAPPR.SCH_BLANK_REPORT_FLAG,  TO_CHAR(EMAIL_SUBJECT) EMAIL_SUBJECT,TO_CHAR(EMAIL_HEADER)"
				+ " EMAIL_HEADER,TO_CHAR(EMAIL_FOOTER) EMAIL_FOOTER, TAPPR.SCALLING_FACTOR, TAPPR.PROMPT_VALUE_1, TAPPR.PROMPT_VALUE_2, "
				+ " TAPPR.PROMPT_VALUE_3, TAPPR.PROMPT_VALUE_4, TAPPR.PROMPT_VALUE_5,TAPPR.PROMPT_VALUE_6, "
				+ " TAPPR.PROMPT_VALUE_7, TAPPR.PROMPT_VALUE_8 ,TAPPR.PROMPT_VALUE_9 ,TAPPR.PROMPT_VALUE_10 ,"
				+ " TAPPR.PROMPT_VALUE_1_DESC, TAPPR.PROMPT_VALUE_2_DESC, TAPPR.PROMPT_VALUE_3_DESC, TAPPR.PROMPT_VALUE_4_DESC,"
				+ " TAPPR.PROMPT_VALUE_5_DESC, TAPPR.PROMPT_VALUE_6_DESC, TAPPR.PROMPT_VALUE_7_DESC, TAPPR.PROMPT_VALUE_8_DESC,"
				+ " TAPPR.PROMPT_VALUE_9_DESC, TAPPR.PROMPT_VALUE_10_DESC, TAPPR.PROMPT_LABEL_1, TAPPR.PROMPT_LABEL_2, TAPPR.PROMPT_LABEL_3, "
				+ " TAPPR.PROMPT_LABEL_4, TAPPR.PROMPT_LABEL_5, TAPPR.PROMPT_LABEL_6, TAPPR.PROMPT_LABEL_7, TAPPR.PROMPT_LABEL_8,"
				+ " TAPPR.PROMPT_LABEL_9, TAPPR.PROMPT_LABEL_10, "
				+ " TAPPR.RSS_STATUS_NT, TAPPR.RSS_STATUS, TAPPR.RECORD_INDICATOR_NT,"
				+ " TAPPR.RECORD_INDICATOR, TAPPR.MAKER, TAPPR.VERIFIER, TAPPR.INTERNAL_STATUS, TAPPR.DATE_LAST_MODIFIED, TAPPR.DATE_CREATION, "
				+ " TAPPR.DATE_LAST_UPDATED, TAPPR.INTERVAL_X_DAYS,INTERVAL_X_STARTTIME,INTERVAL_X_ENDTIME, TAPPR.INTERVAL_X_HOURS, TAPPR.INTERVAL_X_MINS, "
				+ " TAPPR.DAYS_OF_WEEK, TAPPR.MONTHS_OF_YEAR, TAPPR.DAY_OF_THE_MONTH, TAPPR.DB_CONNECTIVITY_DETAILS, "
				+ " TAPPR.READINESS_SCRIPTS_TYPE_AT, TAPPR.READINESS_SCRIPTS_TYPE, TAPPR.READINESS_SCRIPTS, TAPPR.SCH_ITERATION_MINS,"
				+ " TAPPR.SCH_MAX_ITERATION_COUNT, TAPPR.RSS_NEXT_SCH_TYPE_AT, TAPPR.RSS_NEXT_SCH_TYPE, "
				+ " TO_CHAR(FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.NEXT_SCHEDULE_DATE),'DD-Mon-RRRR HH24:MI') NEXT_SCHEDULE_DATE, "
				+ " TO_CHAR(FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.PREV_SCHEDULE_DATE),'DD-Mon-RRRR HH24:MI') PREV_SCHEDULE_DATE, TAPPR.BURST_SCRIPTS_TYPE_AT, TAPPR.BURST_SCRIPTS_TYPE, TAPPR.BURST_SCRIPTS, TAPPR.ATTACH_FILE_NAME, "
				+ " TAPPR.PRIORITY, TAPPR.PROMPT_HASH_SCRIPT, TAPPR.TIMEZONE_COUNTRY_CODE, TAPPR.SCHEDULE_GROUP_AT, TAPPR.SCHEDULE_GROUP, TAPPR.SCHEDULE_SUBGROUP_AT, TAPPR.SCHEDULE_SUBGROUP,"
				+ " (SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
				+ " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'TO') EMAIL_TO, "
	            + " (SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'CC') EMAIL_CC,  "
	            + " (SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'BCC') EMAIL_BCC,  "
	            + " (SELECT LISTAGG(EMAIL_ID,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'FCC') EMAIL_FCC, "
	            + " (SELECT LISTAGG(RS_EMAIL_STATUS,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'TO') EMAIL_TO_STATUS, "
	            + " (SELECT LISTAGG(RS_EMAIL_STATUS,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID  "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'CC') EMAIL_CC_STATUS, "
	            + " (SELECT LISTAGG(RS_EMAIL_STATUS,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'BCC') EMAIL_BCC_STATUS,  "
	            + " (SELECT LISTAGG(RS_EMAIL_STATUS,';') WITHIN GROUP (ORDER BY NULL) FROM PRD_RS_SCHEDULE_EMAIL WHERE REPORT_ID = TAPPR.REPORT_ID "
	            + " AND VISION_ID = TAPPR.VISION_ID AND RS_SCHEDULE_SEQ= TAPPR.RS_SCHEDULE_SEQ AND EMAIL_TYPE = 'FCC') EMAIL_FCC_STATUS, "
	            + " SERVER_CONNECTIVITY_DETAILS,REPORT_TYPE "
				+ "  FROM PRD_RS_SCHEDULE TAPPR " +
				" WHERE TAPPR.REPORT_ID = ? AND TAPPR.RS_SCHEDULE_SEQ= ?");
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			strQueryAppr = new StringBuffer("SELECT TAPPR.REPORT_ID, TAPPR.VISION_ID,(SELECT USER_NAME FROM VISION_USERS_VW WHERE VISION_ID = '"+dObj.getVisionId()+"') USER_NAME, TAPPR.RS_SCHEDULE_SEQ, TAPPR.BURST_ID, TAPPR.BURST_FLAG, "
				+ " FORMAT(dbo.FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.SCHEDULE_START_DATE),'dd-MMM-yyyy HH:mm') SCHEDULE_START_DATE, "
				+ " FORMAT(dbo.FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.SCHEDULE_END_DATE),'dd-MMM-yyyy HH:mm') SCHEDULE_END_DATE, TAPPR.RSS_FREQUENCY_AT, TAPPR.RSS_FREQUENCY, "
				+ " (SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB =TAPPR.RSS_FREQUENCY_AT  AND ALPHA_SUB_TAB =TAPPR.RSS_FREQUENCY )RSS_FREQUENCY_DESC,TAPPR.ATTACH_XL_FLAG,"
				+ " TAPPR.ATTACH_HTML_FLAG, TAPPR.ATTACH_PDF_FLAG, TAPPR.EMAIL_FILE_FLAG, TAPPR.FTP_FILE_FLAG, TAPPR.FTP_CONNECTIVITY_DETAILS,"
				+ " TAPPR.XL_EXPORT_TYPE_AT, TAPPR.XL_EXPORT_TYPE, TAPPR.SCH_BLANK_REPORT_FLAG, EMAIL_SUBJECT,"
				+ " EMAIL_HEADER,EMAIL_FOOTER, TAPPR.SCALLING_FACTOR, TAPPR.PROMPT_VALUE_1, TAPPR.PROMPT_VALUE_2, "
				+ " TAPPR.PROMPT_VALUE_3, TAPPR.PROMPT_VALUE_4, TAPPR.PROMPT_VALUE_5,TAPPR.PROMPT_VALUE_6, "
				+ " TAPPR.PROMPT_VALUE_7, TAPPR.PROMPT_VALUE_8 ,TAPPR.PROMPT_VALUE_9 ,TAPPR.PROMPT_VALUE_10 ,"
				+ " TAPPR.PROMPT_VALUE_1_DESC, TAPPR.PROMPT_VALUE_2_DESC, TAPPR.PROMPT_VALUE_3_DESC, TAPPR.PROMPT_VALUE_4_DESC,"
				+ " TAPPR.PROMPT_VALUE_5_DESC, TAPPR.PROMPT_VALUE_6_DESC, TAPPR.PROMPT_VALUE_7_DESC, TAPPR.PROMPT_VALUE_8_DESC,"
				+ " TAPPR.PROMPT_VALUE_9_DESC, TAPPR.PROMPT_VALUE_10_DESC, TAPPR.PROMPT_LABEL_1, TAPPR.PROMPT_LABEL_2, TAPPR.PROMPT_LABEL_3, "
				+ " TAPPR.PROMPT_LABEL_4, TAPPR.PROMPT_LABEL_5, TAPPR.PROMPT_LABEL_6, TAPPR.PROMPT_LABEL_7, TAPPR.PROMPT_LABEL_8,"
				+ " TAPPR.PROMPT_LABEL_9, TAPPR.PROMPT_LABEL_10, "
				+ " TAPPR.RSS_STATUS_NT, TAPPR.RSS_STATUS, TAPPR.RECORD_INDICATOR_NT,"
				+ " TAPPR.RECORD_INDICATOR, TAPPR.MAKER, TAPPR.VERIFIER, TAPPR.INTERNAL_STATUS, TAPPR.DATE_LAST_MODIFIED, TAPPR.DATE_CREATION, "
				+ " TAPPR.DATE_LAST_UPDATED, TAPPR.INTERVAL_X_DAYS,INTERVAL_X_STARTTIME,INTERVAL_X_ENDTIME, TAPPR.INTERVAL_X_HOURS, TAPPR.INTERVAL_X_MINS, "
				+ " TAPPR.DAYS_OF_WEEK, TAPPR.MONTHS_OF_YEAR, TAPPR.DAY_OF_THE_MONTH, TAPPR.DB_CONNECTIVITY_DETAILS, "
				+ " TAPPR.READINESS_SCRIPTS_TYPE_AT, TAPPR.READINESS_SCRIPTS_TYPE, TAPPR.READINESS_SCRIPTS, TAPPR.SCH_ITERATION_MINS,"
				+ " TAPPR.SCH_MAX_ITERATION_COUNT, TAPPR.RSS_NEXT_SCH_TYPE_AT, TAPPR.RSS_NEXT_SCH_TYPE, "
				+ " FORMAT(dbo.FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.NEXT_SCHEDULE_DATE),'dd-MMM-yyyy HH:mm') NEXT_SCHEDULE_DATE, "
				+ " FORMAT(dbo.FN_GET_RSS_DISPLAY_TIME((SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE ='DEFAULT_COUNTRY'),TAPPR.TIMEZONE_COUNTRY_CODE,TAPPR.PREV_SCHEDULE_DATE),'dd-MMM-yyyy HH:mm') PREV_SCHEDULE_DATE, TAPPR.BURST_SCRIPTS_TYPE_AT, TAPPR.BURST_SCRIPTS_TYPE, TAPPR.BURST_SCRIPTS, TAPPR.ATTACH_FILE_NAME, "
				+ " TAPPR.PRIORITY, TAPPR.PROMPT_HASH_SCRIPT, TAPPR.TIMEZONE_COUNTRY_CODE, TAPPR.SCHEDULE_GROUP_AT, TAPPR.SCHEDULE_GROUP, TAPPR.SCHEDULE_SUBGROUP_AT, TAPPR.SCHEDULE_SUBGROUP,"
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'TO' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_TO, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'CC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_CC, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'BCC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_BCC, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + t1.EMAIL_ID"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'FCC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_FCC, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + Convert(varchar(10),t1.RS_EMAIL_STATUS)"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'TO' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_TO_STATUS, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + Convert(varchar(10),t1.RS_EMAIL_STATUS)"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'CC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_CC_STATUS, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + Convert(varchar(10),t1.RS_EMAIL_STATUS)"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'BCC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_BCC_STATUS, "
				+ "(SELECT distinct STUFF(( "
				+ "  SELECT ',' + Convert(varchar(10),t1.RS_EMAIL_STATUS)"
				+ " FROM PRD_RS_SCHEDULE_EMAIL t1"
				+ "  WHERE     REPORT_ID = TAPPR.REPORT_ID "
				+ "  AND VISION_ID = TAPPR.VISION_ID "
                + " AND RS_SCHEDULE_SEQ = TAPPR.RS_SCHEDULE_SEQ"
                + " AND EMAIL_TYPE = 'FCC' "
				+ " ORDER BY t1.EMAIL_ID  "
				+ " FOR XML PATH('')), 1, LEN(','), '') AS FieldBs "
				+ " FROM PRD_RS_SCHEDULE_EMAIL t0 "
				+ "GROUP BY t0.EMAIL_ID "
				+ " ) "
				+ "EMAIL_FCC_STATUS, "
	            + " SERVER_CONNECTIVITY_DETAILS,REPORT_TYPE "
				+ "  FROM PRD_RS_SCHEDULE TAPPR " +
				" WHERE TAPPR.REPORT_ID = ? AND TAPPR.RS_SCHEDULE_SEQ= ?");
		}
		
		
		Object objParams[] = new Object[2];
		try{
			objParams[0] = new String(dObj.getReportId());//[REPORT_ID]
			objParams[1] = new String(dObj.getScheduleSequenceNo());//[Sequence Number]
			///objParams[2] = new Integer(dObj.getVisionId());//CustomContextHolder.getContext().getVisionId();//[VISION_ID]
			
			//logger.info("Executing approved query");
			collTemp = getJdbcTemplate().query(strQueryAppr.toString(),objParams,getQueryResultsMapper());
			return collTemp;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Error: getQueryResults Exception :   ");
			//logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));
			return null;
		}
	}
	public ExceptionCode doInsertionRsSchedule(ReportScheduleVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		if(vObject.getVisionId() == 0){
			vObject.setVisionId(visionUsersVb.getVisionId());
		}
		vObject.setMaker(visionUsersVb.getVisionId());
		vObject.setVerifier(visionUsersVb.getVisionId());
		if("Y".equalsIgnoreCase(vObject.getNewFlag())){
			int maxSeq = getMaxSequenceforSelfBI(vObject);
			vObject.setScheduleSequenceNo(String.valueOf(maxSeq));	
		}
		String serverConnectivityDetail =null;
		String dbConnectivityDetail = null;
		if(ValidationUtil.isValid(vObject.getServerConnectivityDetails())){
			serverConnectivityDetail = vObject.getServerConnectivityDetails().toUpperCase();
		}
		if(ValidationUtil.isValid(vObject.getDatabaseConnectivityDetails())){
			dbConnectivityDetail = vObject.getDatabaseConnectivityDetails().toUpperCase();
		}
		if(!"INTERVAL".equalsIgnoreCase(vObject.getRssFrequency())){
			vObject.setDays(null);
			vObject.setHours(null);
			vObject.setMinutes(null);
		}
		int daysOfMonth = 99;
		if("DLY".equalsIgnoreCase(vObject.getRssFrequency()) || "INTERVAL".equalsIgnoreCase(vObject.getRssFrequency()) || "ADHOC".equalsIgnoreCase(vObject.getRssFrequency()) ){
			daysOfMonth=99;
		}else{
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				daysOfMonth = getJdbcTemplate().queryForObject("select "+
					" case when trunc(to_date('"+vObject.getScheduleStartDate()+"','DD-MM-YYYY HH24:MI')) = trunc(last_day(to_date('"+vObject.getScheduleStartDate()+"','DD-MM-YYYY HH24:MI'))) then 99 "+ 
					" else to_number(to_char(to_date('"+vObject.getScheduleStartDate()+"','DD-MM-YYYY HH24:MI'),'DD')) end  "+
					" from dual",Integer.class);
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				daysOfMonth = getJdbcTemplate().queryForObject("select "+
						" case when Convert(Date, '"+vObject.getScheduleStartDate()+"') = EOMONTH(Convert(date, '"+vObject.getScheduleStartDate()+"')) then 99 "+
						" else convert(Numeric,Format(Convert(Datetime,'"+vObject.getScheduleStartDate()+"'),'dd')) end",Integer.class);
						  
			}
			
		}
		if(!ValidationUtil.isValid(vObject.getNextScheduleDate())){
			vObject.setNextScheduleDate(vObject.getScheduleStartDate());
		}
		if(!ValidationUtil.isValid(vObject.getPrevScheduleDate())){
			vObject.setPrevScheduleDate(vObject.getScheduleStartDate());
		}
		if(!ValidationUtil.isValid(vObject.getScheduleEndDate())){
			vObject.setScheduleEndDate(null);
		}
		if(ValidationUtil.isValid(vObject.getStartTime())){
			vObject.setStartTime(vObject.getStartTime().replace(" ", ""));
		}else {
			vObject.setStartTime(null);
		}
			
		if(ValidationUtil.isValid(vObject.getEndTime())){
			vObject.setEndTime(vObject.getEndTime().replace(" ", ""));
		}else {
			vObject.setEndTime(null);
		}
		if(!ValidationUtil.isValid(vObject.getDays())){
			vObject.setDays(null);
		}
		if(!ValidationUtil.isValid(vObject.getHours())){
			vObject.setHours(null);
		}
		if(!ValidationUtil.isValid(vObject.getMinutes())){
			vObject.setMinutes(null);
		}
		if(ValidationUtil.isValid(vObject.getFtpConnectivityDetails())){
			vObject.setFtpConnectivityDetails(vObject.getFtpConnectivityDetails().toUpperCase());
		}else {
			vObject.setFtpConnectivityDetails(null);
		}
		vObject.setBurstId(ValidationUtil.isValid(vObject.getBurstId()) ? vObject.getBurstId() : null);
		vObject.setEmailHeader(ValidationUtil.isValid(vObject.getEmailHeader()) ? vObject.getEmailHeader() : null);
		vObject.setEmailFooter(ValidationUtil.isValid(vObject.getEmailFooter()) ? vObject.getEmailFooter() : null);
		vObject.setEmailSubject(ValidationUtil.isValid(vObject.getEmailSubject()) ? vObject.getEmailSubject() : null);
		
		vObject.setPromptvalue1(ValidationUtil.isValid(vObject.getPromptvalue1()) ? vObject.getPromptvalue1().replaceAll("'", "") : null);
		vObject.setPromptvalue2(ValidationUtil.isValid(vObject.getPromptvalue2()) ? vObject.getPromptvalue2().replaceAll("'","") : null);
		vObject.setPromptvalue3(ValidationUtil.isValid(vObject.getPromptvalue3()) ? vObject.getPromptvalue3().replaceAll("'","") : null);
		vObject.setPromptvalue4(ValidationUtil.isValid(vObject.getPromptvalue4()) ? vObject.getPromptvalue4().replaceAll("'","") : null);
		vObject.setPromptvalue5(ValidationUtil.isValid(vObject.getPromptvalue5()) ? vObject.getPromptvalue5().replaceAll("'","") : null);
		vObject.setPromptvalue6(ValidationUtil.isValid(vObject.getPromptvalue6()) ? vObject.getPromptvalue6().replaceAll("'","") : null);
		vObject.setPromptvalue7(ValidationUtil.isValid(vObject.getPromptvalue7()) ? vObject.getPromptvalue7().replaceAll("'","") : null);
		vObject.setPromptvalue8(ValidationUtil.isValid(vObject.getPromptvalue8()) ? vObject.getPromptvalue8().replaceAll("'","") : null);
		vObject.setPromptvalue9(ValidationUtil.isValid(vObject.getPromptvalue9()) ? vObject.getPromptvalue9().replaceAll("'","") : null);
		vObject.setPromptvalue10(ValidationUtil.isValid(vObject.getPromptvalue10()) ? vObject.getPromptvalue10().replaceAll("'","") : null);
		vObject.setPromptdesc1(ValidationUtil.isValid(vObject.getPromptdesc1()) ? vObject.getPromptdesc1() : null);
		vObject.setPromptdesc2(ValidationUtil.isValid(vObject.getPromptdesc2()) ? vObject.getPromptdesc2() : null);
		vObject.setPromptdesc3(ValidationUtil.isValid(vObject.getPromptdesc3()) ? vObject.getPromptdesc3() : null);
		vObject.setPromptdesc4(ValidationUtil.isValid(vObject.getPromptdesc4()) ? vObject.getPromptdesc4() : null);
		vObject.setPromptdesc5(ValidationUtil.isValid(vObject.getPromptdesc5()) ? vObject.getPromptdesc5() : null);
		vObject.setPromptdesc6(ValidationUtil.isValid(vObject.getPromptdesc6()) ? vObject.getPromptdesc6() : null);
		vObject.setPromptdesc7(ValidationUtil.isValid(vObject.getPromptdesc7()) ? vObject.getPromptdesc7() : null);
		vObject.setPromptdesc8(ValidationUtil.isValid(vObject.getPromptdesc8()) ? vObject.getPromptdesc8() : null);
		vObject.setPromptdesc9(ValidationUtil.isValid(vObject.getPromptdesc8()) ? vObject.getPromptdesc9() : null);
		vObject.setPromptdesc10(ValidationUtil.isValid(vObject.getPromptdesc10()) ? vObject.getPromptdesc10() : null);
		vObject.setDaysOfWeek(ValidationUtil.isValid(vObject.getDaysOfWeek()) ? vObject.getDaysOfWeek() : null);
		vObject.setMonthOfYear(ValidationUtil.isValid(vObject.getMonthOfYear()) ? vObject.getMonthOfYear() : null);
		vObject.setReadinessScripts(ValidationUtil.isValid(vObject.getReadinessScripts()) ? vObject.getReadinessScripts() : null);
		vObject.setBurstScripts(ValidationUtil.isValid(vObject.getBurstScripts()) ? vObject.getBurstScripts() : null);
		vObject.setAttachFileName(ValidationUtil.isValid(vObject.getAttachFileName()) ? vObject.getAttachFileName() : null);
		vObject.setStartTime(ValidationUtil.isValid(vObject.getStartTime()) ? vObject.getStartTime() : null);
		vObject.setEndTime(ValidationUtil.isValid(vObject.getEndTime()) ? vObject.getEndTime() : null);
		vObject.setCatalogId(ValidationUtil.isValid(vObject.getCatalogId()) ? vObject.getCatalogId() : null);
		vObject.setBlankReportFlag(ValidationUtil.isValid(vObject.getBlankReportFlag()) ? vObject.getBlankReportFlag() : "N");
		vObject.setScalingFactorValue(ValidationUtil.isValid(vObject.getScalingFactorValue()) ? vObject.getScalingFactorValue() : "1");
		vObject.setPromptLabel1(ValidationUtil.isValid(vObject.getPromptLabel1()) ? vObject.getPromptLabel1() : null);
		vObject.setPromptLabel2(ValidationUtil.isValid(vObject.getPromptLabel2()) ? vObject.getPromptLabel2() : null);
		vObject.setPromptLabel3(ValidationUtil.isValid(vObject.getPromptLabel3()) ? vObject.getPromptLabel3() : null);
		vObject.setPromptLabel4(ValidationUtil.isValid(vObject.getPromptLabel4()) ? vObject.getPromptLabel4() : null);
		vObject.setPromptLabel5(ValidationUtil.isValid(vObject.getPromptLabel5()) ? vObject.getPromptLabel5() : null);
		vObject.setPromptLabel6(ValidationUtil.isValid(vObject.getPromptLabel6()) ? vObject.getPromptLabel6() : null);
		vObject.setPromptLabel7(ValidationUtil.isValid(vObject.getPromptLabel7()) ? vObject.getPromptLabel7() : null);
		vObject.setPromptLabel8(ValidationUtil.isValid(vObject.getPromptLabel8()) ? vObject.getPromptLabel8() : null);
		vObject.setPromptLabel9(ValidationUtil.isValid(vObject.getPromptLabel9()) ? vObject.getPromptLabel9() : null);
		vObject.setPromptLabel10(ValidationUtil.isValid(vObject.getPromptLabel10()) ? vObject.getPromptLabel10() : null);
		
		String val = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			val = "?, ?, ?, ?, ?, "
				+ " "+getDbFunction("NVL")+"(FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',TO_DATE(?,'DD-Mon-RRRR HH24:MI:SS')),SYSDATE),"
				+ " (FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',TO_DATE(?,'DD-Mon-RRRR HH24:MI:SS'))),"
				+ "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SysDate, SysDate, SysDate, ?, ?, ?, ?, ?, ?, ?, ?, ? , ?, ?, ?, ?, ?, "
				+ " "+getDbFunction("NVL")+"(FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',TO_DATE(?,'DD-Mon-RRRR HH24:MI:SS')),SYSDATE),"
				+ " "+getDbFunction("NVL")+"(FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',TO_DATE(?,'DD-Mon-RRRR HH24:MI:SS')),SYSDATE),"
				+ "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?";
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			val = "?, ?, ?, ?, ?, "
				+ " "+getDbFunction("NVL")+"(dbo.FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',FORMAT(Convert(Datetime,?),'dd-MMM-yyyy HH:mm:ss')),GetDate()),"
				+ " (dbo.FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',FORMAT(Convert(Datetime,?),'dd-MMM-yyyy HH:mm:ss'))),"
				+ "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, GetDate(), GetDate(), GetDate(), ?, ?, ?, ?, ?, ?, ?, ?, ? , ?, ?, ?, ?, ?, "
				+ " "+getDbFunction("NVL")+"(dbo.FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',FORMAT(Convert(Datetime,?),'dd-MMM-yyyy HH:mm:ss')),GetDate()),"
				+ " "+getDbFunction("NVL")+"(dbo.FN_GET_RSS_HOME_TIME((select VALUE FROM Vision_Variables where Variable ='DEFAULT_COUNTRY'),'"+vObject.getTimeZoneCountryCode()+"',FORMAT(Convert(Datetime,?),'dd-MMM-yyyy HH:mm:ss')),GetDate()),"
				+ "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?,?";
		}
		String query = "Insert Into PRD_RS_SCHEDULE (REPORT_ID, VISION_ID, RS_SCHEDULE_SEQ, BURST_ID, BURST_FLAG, SCHEDULE_START_DATE, SCHEDULE_END_DATE, "
				+ "RSS_FREQUENCY_AT, RSS_FREQUENCY, ATTACH_XL_FLAG, ATTACH_HTML_FLAG, ATTACH_PDF_FLAG, EMAIL_FILE_FLAG, FTP_FILE_FLAG, "
				+ "FTP_CONNECTIVITY_DETAILS, XL_EXPORT_TYPE_AT, XL_EXPORT_TYPE, SCH_BLANK_REPORT_FLAG, EMAIL_SUBJECT, EMAIL_HEADER, "
				+ "EMAIL_FOOTER, SCALLING_FACTOR, PROMPT_VALUE_1, PROMPT_VALUE_2, PROMPT_VALUE_3, PROMPT_VALUE_4, PROMPT_VALUE_5, "
				+ "PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9, PROMPT_VALUE_10,"
				+ "PROMPT_VALUE_1_DESC, PROMPT_VALUE_2_DESC, PROMPT_VALUE_3_DESC, PROMPT_VALUE_4_DESC, PROMPT_VALUE_5_DESC, "
				+ "PROMPT_VALUE_6_DESC,PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC, "
				+ "PROMPT_LABEL_1, PROMPT_LABEL_2, PROMPT_LABEL_3,PROMPT_LABEL_4, PROMPT_LABEL_5, PROMPT_LABEL_6,"
				+ "PROMPT_LABEL_7, PROMPT_LABEL_8, PROMPT_LABEL_9,PROMPT_LABEL_10,"
				+ "RSS_STATUS_NT, RSS_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, "
				+ "DATE_LAST_MODIFIED, DATE_CREATION, DATE_LAST_UPDATED, INTERVAL_X_DAYS, INTERVAL_X_HOURS, INTERVAL_X_MINS, DAYS_OF_WEEK, "
				+ "MONTHS_OF_YEAR, DAY_OF_THE_MONTH, DB_CONNECTIVITY_DETAILS, READINESS_SCRIPTS_TYPE_AT, READINESS_SCRIPTS_TYPE, "
				+ "READINESS_SCRIPTS, SCH_ITERATION_MINS, SCH_MAX_ITERATION_COUNT, RSS_NEXT_SCH_TYPE_AT, RSS_NEXT_SCH_TYPE, "
				+ "NEXT_SCHEDULE_DATE, PREV_SCHEDULE_DATE, BURST_SCRIPTS_TYPE_AT, BURST_SCRIPTS_TYPE, BURST_SCRIPTS, ATTACH_FILE_NAME, PRIORITY, TIMEZONE_COUNTRY_CODE, "//PROMPT_HASH_SCRIPT,
				+ "SCHEDULE_GROUP_AT, SCHEDULE_GROUP, SCHEDULE_SUBGROUP_AT, SCHEDULE_SUBGROUP,SERVER_CONNECTIVITY_DETAILS,INTERVAL_X_STARTTIME,"
				+ "INTERVAL_X_ENDTIME,REPORT_TYPE,CATALOG_ID) "+
				" Values ("+val+")";
		Object[] args = {vObject.getReportId(),vObject.getVisionId(),vObject.getScheduleSequenceNo(),vObject.getBurstId(),vObject.getBurstFlag(),
				vObject.getScheduleStartDate(),vObject.getScheduleEndDate(),vObject.getRssFrequencyAt(),vObject.getRssFrequency(),
				vObject.getAttachXlFlag(),vObject.getAttachHtmlFlag(),vObject.getAttachPdfFlag(),vObject.getEmailFileFlag(),vObject.getFtpFileFlag(),
				vObject.getFtpConnectivityDetails(),vObject.getXlExportTypeAt(),vObject.getXlExportType(),vObject.getBlankReportFlag(),vObject.getEmailSubject(),
				vObject.getEmailHeader(),vObject.getEmailFooter(),vObject.getScalingFactorValue(),vObject.getPromptvalue1(),vObject.getPromptvalue2(),vObject.getPromptvalue3(),
				vObject.getPromptvalue4(),vObject.getPromptvalue5(),vObject.getPromptvalue6(),vObject.getPromptvalue7(),vObject.getPromptvalue8(),
				vObject.getPromptvalue9(),vObject.getPromptvalue10(),
				vObject.getPromptdesc1(),vObject.getPromptdesc2(),vObject.getPromptdesc3(),
				vObject.getPromptdesc4(),vObject.getPromptdesc5(),vObject.getPromptdesc6(),
				vObject.getPromptdesc7(),vObject.getPromptdesc8(),vObject.getPromptdesc9(),vObject.getPromptdesc10(),
				vObject.getPromptLabel1(),vObject.getPromptLabel2(),vObject.getPromptLabel3(),vObject.getPromptLabel4(),vObject.getPromptLabel5(),
				vObject.getPromptLabel6(),vObject.getPromptLabel7(),vObject.getPromptLabel8(),vObject.getPromptLabel9(),vObject.getPromptLabel10(),
				vObject.getRsScheduleStatusNt(),vObject.getRsScheduleStatus(),vObject.getRecordIndicatorNt(),
				vObject.getRecordIndicator(),vObject.getMaker(),vObject.getVerifier(),vObject.getInternalStatus(), vObject.getDays(),
				vObject.getHours(),vObject.getMinutes(),vObject.getDaysOfWeek(),vObject.getMonthOfYear(),daysOfMonth,dbConnectivityDetail,
				vObject.getReadinessScriptsTypeAt(),vObject.getReadinessScriptsType(),vObject.getReadinessScripts(),vObject.getSchIterationMins(),vObject.getSchMaxIterationCounts(),
				vObject.getRssNextSchTypeAt(),vObject.getRssNextSchType(),vObject.getNextScheduleDate(),vObject.getPrevScheduleDate(),vObject.getBurstScriptsTypeAt(),
				vObject.getBurstScriptsType(),vObject.getBurstScripts(), vObject.getAttachFileName(), vObject.getPriority(), vObject.getTimeZoneCountryCode(), 
				vObject.getScheduleGroupAt(), vObject.getScheduleGroup(), vObject.getScheduleSubGroupAt(), vObject.getScheduleSubGroup(),serverConnectivityDetail,
				vObject.getStartTime(),vObject.getEndTime(),vObject.getReportType(), vObject.getCatalogId()};
		
		int result=0;
		int argumentLength = args.length;
		try{
			result = getJdbcTemplate().update(query,args);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(UncategorizedSQLException ex){
			ex.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(parseErrorMsg(ex));
		}catch (Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public int getMaxSequenceforSelfBI(ReportScheduleVb vObject) {
		final int intKeyFieldsCount = 1;
		int count = 1;
		String strQuery = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			strQuery = "SELECT NVL(MAX(to_number(RS_SCHEDULE_SEQ)), 0)+1 RS_SCHEDULE_SEQ  FROM PRD_RS_SCHEDULE WHERE REPORT_ID = ? ";
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			strQuery = "SELECT ISNULL(MAX(RS_SCHEDULE_SEQ), 0)+1 RS_SCHEDULE_SEQ  FROM PRD_RS_SCHEDULE WHERE REPORT_ID = ? ";
		}
		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] =vObject.getReportId();
		try
		{
			count = getJdbcTemplate().queryForObject(strQuery.toString(),objParams,Integer.class);
			return  count;
		}catch(Exception ex){
			ex.printStackTrace();
			return 1;
		}
	}
	public int countRsScheduleEmail(ReportScheduleVb vObject){
		String query = "Select count(1) From PRD_RS_SCHEDULE_EMAIL Where REPORT_ID = ? and RS_Schedule_Seq= ?";
		Object[] args = {vObject.getReportId(), vObject.getScheduleSequenceNo()};
		return getJdbcTemplate().queryForObject(query, args,Integer.class);
	}
	public int doDeleteRsScheduleEmail(ReportScheduleVb vObject){
		String query = "Delete From PRD_RS_SCHEDULE_EMAIL Where REPORT_ID = ? and RS_Schedule_Seq= ?";
		Object[] args = {vObject.getReportId(),vObject.getScheduleSequenceNo()};
		return getJdbcTemplate().update(query,args);
	}
	public int doRsScheduleEmailInsert(ReportScheduleVb vObject,String emailIds,String emailStatus){
		String query = "Insert into PRD_RS_SCHEDULE_EMAIL(Report_Id,VISION_ID,RS_Schedule_Seq,Email_Type_AT,Email_Type,Email_ID,"+
				" RS_Email_Status_NT,RS_Email_Status,Record_Indicator_NT,Record_Indicator,"+
				" Maker,verifier,Date_Last_Modified,Date_Creation) "+
				" Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+")";
		Object[] args = {vObject.getReportId(),vObject.getVisionId(),vObject.getScheduleSequenceNo(),vObject.getEmailTypeAT(),
				vObject.getEmailType(),emailIds,vObject.getEmailTypeAT(),emailStatus,vObject.getRecordIndicatorNt(),vObject.getRecordIndicator(), vObject.getMaker(),
				vObject.getVerifier()};
		
		return getJdbcTemplate().update(query,args);
	}
	public int doDeleteRsSchedule(ReportScheduleVb vObject){
		String query = "Delete From PRD_RS_SCHEDULE Where REPORT_ID = ? and RS_Schedule_Seq= ? ";
		Object[] args = {vObject.getReportId(), vObject.getScheduleSequenceNo()};
		return getJdbcTemplate().update(query,args);
	}
	@Override
	public ExceptionCode doDeleteApprRecordForNonTrans(ReportScheduleVb vObject) throws RuntimeCustomException {
		List<ReportScheduleVb> collTemp = null;
		ExceptionCode exceptionCode = null;
		ReportScheduleVb vObjectlocal = null;
		strCurrentOperation = Constants.DELETE;
		strApproveOperation = Constants.DELETE;
		setServiceDefaults();
		vObject.setMaker(getIntCurrentUserId());
		collTemp = selectApprovedRecord(vObject);
		if (collTemp == null) {
			exceptionCode = getResultObject(Constants.ERRONEOUS_OPERATION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		// If record already exists in the approved table, reject the addition
		if (collTemp.size() > 0) {
			int intStaticDeletionFlag = getStatus(((ArrayList<ReportScheduleVb>) collTemp).get(0));
			if (intStaticDeletionFlag == Constants.PASSIVATE) {
				exceptionCode = getResultObject(Constants.CANNOT_DELETE_AN_INACTIVE_RECORD);
				throw buildRuntimeCustomException(exceptionCode);
			}
		} else {
			exceptionCode = getResultObject(Constants.ATTEMPT_TO_DELETE_UNEXISTING_RECORD);
			throw buildRuntimeCustomException(exceptionCode);
		}
		vObjectlocal = ((ArrayList<ReportScheduleVb>) collTemp).get(0);
		vObject.setDateCreation(vObjectlocal.getDateCreation());
		retVal = doDeleteRsSchedule(vObject);
		if ("Y".equalsIgnoreCase(vObject.getEmailFileFlag())) {
			int retVal = 0;
			int existCount = countRsScheduleEmail(vObject);
			if (existCount > 0) {
				retVal = doDeleteRsScheduleEmail(vObject);
			}
			if (retVal != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode = getResultObject(retVal);
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error while Deeting email");
			}
		}

		/*
		 * exceptionCode = writeAuditLog(vObject, vObjectlocal);
		 * if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION){
		 * exceptionCode = getResultObject(Constants.AUDIT_TRAIL_ERROR); throw
		 * buildRuntimeCustomException(exceptionCode); }
		 */
		exceptionCode = getResultObject(Constants.SUCCESSFUL_OPERATION);
		exceptionCode.setOtherInfo(vObject);
		return exceptionCode;
	}

	public ExceptionCode doInsertUpdateRecordForDbpopup(ReportScheduleVb vObject)throws RuntimeCustomException {
		List<ReportScheduleVb> collTemp = null;
		ExceptionCode exceptionCode = null;
		ReportScheduleVb reportScheduleVb = new ReportScheduleVb();
		//setServiceDefaults1();
		vObject.setMaker(getIntCurrentUserId());
		collTemp = getHashVariableQuery(vObject);
		if (collTemp == null) {
			logger.error("Collection is null for Select Approved Record");
			exceptionCode = getResultObject(Constants.ERRONEOUS_OPERATION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		if (collTemp.size() > 0) {
			reportScheduleVb = collTemp.get(0);
			//reportScheduleVb.setAuditDbPop(vObject.isAuditDbPop());
		}else {
			vObject.setNewConFlag("Y");
		}
		String systemDate = getSystemDate();
		vObject.setDateLastModified(systemDate);
		if (collTemp.size() > 0)
			vObject.setDateCreation(reportScheduleVb.getDateCreation());
		else
			vObject.setDateCreation(systemDate);
		try {
			exceptionCode = doDbInsertUpdateToDynVarTable(vObject, reportScheduleVb);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return exceptionCode;
	}

	public List<ReportScheduleVb> getHashVariableQuery(ReportScheduleVb dObj) {
		final int intKeyFieldsCount = 1;
		List<ReportScheduleVb> collTemp = null;

		String strQueryAppr = new String("Select VARIABLE_NAME, "
				+ "SCRIPT_TYPE,VARIABLE_SCRIPT,MAKER,DATE_LAST_MODIFIED,DATE_CREATION FROM VISION_DYNAMIC_HASH_VAR Where VARIABLE_NAME = ? ");

		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = new String(dObj.getVariableName().toUpperCase());
		try {
			collTemp = getJdbcTemplate().query(strQueryAppr.toString(), objParams, getHashMapper());

			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Error: getQueryResults Exception :   ");
			return null;
		}
	}
	public RowMapper getHashMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportScheduleVb vObject = new ReportScheduleVb();
				vObject.setVariableName(rs.getString("VARIABLE_NAME"));
				vObject.setDatabaseType(rs.getString("SCRIPT_TYPE"));
				vObject.setConnectionScript(rs.getString("VARIABLE_SCRIPT"));
				vObject.setMaker(rs.getLong("MAKER"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				return vObject;
			}
		};
		return mapper;
	}
	public ExceptionCode doDbInsertUpdateToDynVarTable(ReportScheduleVb data ,ReportScheduleVb QueryData) throws SQLException{
			int result=0;
			ExceptionCode exceptionCode =new ExceptionCode();
			//setServiceDefaults1();
			
			try{
				String VarSript=data.getConnectionScript().replaceAll("\\'", "\\'\\'");
				if(data.getNewConFlag().equalsIgnoreCase("Y")){
					String query ="Insert into VISION_DYNAMIC_HASH_VAR "+
							" (VARIABLE_NAME, VARIABLE_TYPE_NT, VARIABLE_TYPE, SCRIPT_TYPE_AT, SCRIPT_TYPE, VARIABLE_SCRIPT, SORT_ORDER, VARIABLE_STATUS_NT, VARIABLE_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION) "+ 
							"Values "+
							"('"+data.getVariableName().toUpperCase()+"', 1056, 2, 1083, 'MACROVAR', "+ 
							"'"+data.getConnectionScript()+"', 1, 1, 0, 7,  "+
							"0, '"+intCurrentUserId+"', '"+intCurrentUserId+"', 0, "+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+")";
					result = getJdbcTemplate().update(query);
					strApproveOperation =Constants.ADD;
					//exceptionCode = writeAuditLog(data, null);
					exceptionCode.setErrorMsg("Success");
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					return exceptionCode;
				}else{
				    String query ="UPDATE VISION_DYNAMIC_HASH_VAR SET VARIABLE_SCRIPT='"+VarSript+"', "
							 	+ "MAKER='"+intCurrentUserId+"', VERIFIER='"+intCurrentUserId+"', DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+"  WHERE UPPER(VARIABLE_NAME)=UPPER('"+data.getVariableName().toUpperCase()+"') ";
					result= getJdbcTemplate().update(query);
					strApproveOperation =Constants.MODIFY;
					//exceptionCode = writeAuditLog(data,QueryData);
					exceptionCode.setErrorMsg("Success");
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					return exceptionCode;
				}  
			}catch (CannotGetJdbcConnectionException e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			} 
	  }

	public String getScriptValue(String variableName,Boolean flag) {
		Object params[] = new Object[1];
		params[0] = variableName;
		String scriptType = "";
		if(flag)
			scriptType = " AND SCRIPT_TYPE='MACROVAR' ";
		String returnValue = getJdbcTemplate().queryForObject("select VARIABLE_SCRIPT from VISION_DYNAMIC_HASH_VAR WHERE UPPER(VARIABLE_NAME)=UPPER(?) "+scriptType+"",
				params, String.class);
		return (!ValidationUtil.isValid(returnValue) ? "" : returnValue);
	}

	public String getValue(String source, String key) {
		try {
//			 Matcher regexMatcher = Pattern.compile(key+"(.*?\\$@!)(.*?)#\\}").matcher(source);
			Matcher regexMatcher = Pattern.compile("\\{" + key + ":#(.*?)\\$@!(.*?)\\#}").matcher(source);
			return regexMatcher.find() ? regexMatcher.group(2) : null;
		} catch (Exception e) {
			return null;
		}
	}

	public String checkExist(String variableName) {
		Object params[] = new Object[1];
		params[0] = variableName;
		String returnValue = getJdbcTemplate().queryForObject("select VARIABLE_NAME from VISION_DYNAMIC_HASH_VAR WHERE SCRIPT_TYPE='MACROVAR' AND UPPER(VARIABLE_NAME)=UPPER(?) ",
				params, String.class);
		return (!ValidationUtil.isValid(returnValue) ? "" : returnValue);
	}
	public List<AlphaSubTabVb> getType(int pAlphaTab) throws DataAccessException {
		String sql = "SELECT * FROM ALPHA_SUB_TAB WHERE ALPHA_SUBTAB_STATUS = 0 AND ALPHA_TAB = ?  AND ALPHA_SUB_TAB !='MACROVAR' ORDER BY ALPHA_SUB_TAB";
		Object[] lParams = new Object[1];
		lParams[0] = pAlphaTab;
		return  getJdbcTemplate().query(sql, lParams, getMapperForType());
	}
	
	protected RowMapper getMapperForType(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaTab(rs.getInt("ALPHA_TAB"));
				alphaSubTabVb.setAlphaSubTab(rs.getString("ALPHA_SUB_TAB"));
				alphaSubTabVb.setDescription(rs.getString("ALPHA_SUBTAB_DESCRIPTION"));
				alphaSubTabVb.setAlphaSubTabStatusNt(rs.getInt("ALPHA_SUBTAB_STATUS_NT"));
				alphaSubTabVb.setAlphaSubTabStatus(rs.getInt("ALPHA_SUBTAB_STATUS"));
				alphaSubTabVb.setDbStatus(rs.getInt("ALPHA_SUBTAB_STATUS"));
				alphaSubTabVb.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				alphaSubTabVb.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				alphaSubTabVb.setMaker(rs.getLong("MAKER"));
				alphaSubTabVb.setVerifier(rs.getLong("VERIFIER"));
				alphaSubTabVb.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				alphaSubTabVb.setDateCreation(rs.getString("DATE_CREATION"));
				alphaSubTabVb.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}
	public List<ReportScheduleVb> getDataQuery( ReportScheduleVb vObject) throws DataAccessException {
		String macrovarType = "";
		String macrovarName = "";
		 String sql = "";
		if("FTP".equalsIgnoreCase(vObject.getConnectionType())) {
			macrovarType = vObject.getConnectivityOption();
			macrovarName = "CONNECTIVITY_DETAILS";
			if(!ValidationUtil.isValid(macrovarType))
				macrovarType = "VPNDIRECTFTP";
		}else if("DB".equalsIgnoreCase(vObject.getConnectionType())) {
			macrovarType = vObject.getConnectivityOption();
			macrovarName = "DB_DETAILS";
			if(!ValidationUtil.isValid(macrovarType))
				macrovarType = "ORACLE";
		}else if ("SERVER".equalsIgnoreCase(vObject.getConnectionType())) {
			macrovarType = vObject.getConnectivityOption();
			macrovarName = "CONNECTIVITY_DETAILS";
			if(!ValidationUtil.isValid(macrovarType))
				macrovarType = "MACROVAR";
		}
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql = "Select MACROVAR_NAME,MACROVAR_TYPE,TAG_NAME,DISPLAY_NAME,MASKED_FLAG,ENCRYPTION,SUBSTR(SUBSTR(STR,INSTR(STR,'$@!',1)+3),1,INSTR(SUBSTR(STR,INSTR(STR,'$@!',1)+3),'#}')-1) Value "+
				"From "+
				"(SELECT X1.MACROVAR_NAME,X1.MACROVAR_TYPE,X1.TAG_NAME,X1.TAG_NO,X1.DISPLAY_NAME,X1.MASKED_FLAG,X1.ENCRYPTION, "+
				"(SELECT Case When INSTR( ?,REPLACE((TAG_NAME),' ','_')) > 0 "+
				"      Then SUBSTR( ? , "+
				"                INSTR( ? , REPLACE((TAG_NAME),' ','_') )+LENGTH(REPLACE((TAG_NAME),' ','_'))) "+
				"                Else NULL End STR FROM DUAL) STR "+
				"FROM MACROVAR_TAGGING X1 "+
				"WHERE X1.MACROVAR_NAME = ? "+
				"and X1.MACROVAR_TYPE = ?) ORDER BY TAG_NO";
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {;
			sql = "Select MACROVAR_NAME,MACROVAR_TYPE,TAG_NAME,DISPLAY_NAME,MASKED_FLAG,ENCRYPTION,  "+
				" Substring(Substring(STR,CharIndex('$@!',STR,1)+3, Len(STR)),1,CharIndex('#}',  "+
				" Substring(STR,CharIndex('$@!',STR,1)+3, Len(STR)))-1) Value   "+
				" From   (SELECT X1.MACROVAR_NAME,X1.MACROVAR_TYPE,X1.TAG_NAME,X1.TAG_NO,X1.DISPLAY_NAME,X1.MASKED_FLAG,"+
				" X1.ENCRYPTION,   (SELECT Case When CharIndex(REPLACE((TAG_NAME),' ','_'), ?) > 0      "+
				" Then Substring(? ,  CharIndex(REPLACE((TAG_NAME),' ','_'), ?)+LEN(REPLACE((TAG_NAME),' ','_')), Len(?))  Else NULL End STR) STR "+
				" FROM MACROVAR_TAGGING X1  WHERE X1.MACROVAR_NAME = ? and X1.MACROVAR_TYPE = ?) T1 ORDER BY TAG_NO";
		}
		Object[] lParams = null;
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			lParams = new Object[5];
			lParams[0] = vObject.getConnectionScript();
			lParams[1] = vObject.getConnectionScript();
			lParams[2] = vObject.getConnectionScript();
			lParams[3] = macrovarName;
			lParams[4] = macrovarType;
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			lParams = new Object[6];
			lParams[0] = vObject.getConnectionScript();
			lParams[1] = vObject.getConnectionScript();
			lParams[2] = vObject.getConnectionScript();
			lParams[3] = vObject.getConnectionScript();
			lParams[4] = macrovarName;
			lParams[5] = macrovarType;
		}
		return  getJdbcTemplate().query(sql, lParams, getDataMapper());
	}
	
	protected RowMapper getDataMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportScheduleVb vObject = new ReportScheduleVb();
				vObject.setMacroName(rs.getString("MACROVAR_NAME"));
				vObject.setMacroType(rs.getString("MACROVAR_TYPE"));
				vObject.setTagName(rs.getString("TAG_NAME"));
				vObject.setTagValue(rs.getString("Value"));
				vObject.setDisplayName(rs.getString("DISPLAY_NAME"));
				vObject.setMasked(rs.getString("MASKED_FLAG"));
				vObject.setEncryption(rs.getString("ENCRYPTION"));
				return vObject;
			}
		};
		return mapper;
	}	
	@Override
	protected List<ReportScheduleVb> selectApprovedRecord(ReportScheduleVb vObject) {
		return getQueryResults(vObject, Constants.STATUS_ZERO);
	}
	public int doRsScheduleNow(ReportScheduleVb vObject){
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		int currentUserID = visionUsersVb.getVisionId();
		String query = "";
		String node = System.getenv("VISION_NODE_NAME");
		try{
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				query =	" Insert Into PRD_RSS_Process_Control  "+        
	                " (NEXT_PROCESS_TIME,PROCESS_VERSION_NO,PROCESS_START_TIME,PROCESS_END_TIME   "+
	                " ,REPORT_ID,VISION_ID,RS_SCHEDULE_SEQ,SCHEDULE_DATE,PREV_SCHEDULE_DATE,SCH_ITERATION_COUNT  "+
	                " ,RSS_PROCESS_STATUS,BURST_ID,BURST_FLAG,BURST_ID_SEQ,SCHEDULE_START_DATE,SCHEDULE_END_DATE "+
	                " ,RSS_FREQUENCY,ATTACH_XL_FLAG,ATTACH_HTML_FLAG,ATTACH_PDF_FLAG,EMAIL_FILE_FLAG             "+
	                " ,FTP_FILE_FLAG,FTP_CONNECTIVITY_DETAILS,XL_EXPORT_TYPE,SCH_BLANK_REPORT_FLAG               "+
	                " ,EMAIL_SUBJECT,EMAIL_HEADER,EMAIL_FOOTER,SCALLING_FACTOR,RS_VISION_ID                      "+
	                " ,PROMPT_VALUE_1,PROMPT_VALUE_2,PROMPT_VALUE_3,PROMPT_VALUE_4,PROMPT_VALUE_5                "+
	                " ,PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10,"+
	                " PROMPT_VALUE_1_DESC,PROMPT_VALUE_2_DESC,PROMPT_VALUE_3_DESC ,               "+
	                " PROMPT_VALUE_4_DESC,PROMPT_VALUE_5_DESC,PROMPT_VALUE_6_DESC,PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,                               "+
	                " PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC,PROMPT_LABEL_1, PROMPT_LABEL_2, PROMPT_LABEL_3, "+
	                " PROMPT_LABEL_4, PROMPT_LABEL_5, PROMPT_LABEL_6, PROMPT_LABEL_7, PROMPT_LABEL_8,"+
	                " PROMPT_LABEL_9, PROMPT_LABEL_10"+
	                " ,RSS_STATUS,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED             "+
	                " ,DATE_CREATION,INTERVAL_X_STARTTIME,INTERVAL_X_ENDTIME,INTERVAL_X_DAYS,INTERVAL_X_HOURS,INTERVAL_X_MINS,DAYS_OF_WEEK               "+
	                " ,MONTHS_OF_YEAR,DAY_OF_THE_MONTH,DB_CONNECTIVITY_DETAILS,READINESS_SCRIPTS_TYPE            "+
	                " ,READINESS_SCRIPTS,SCH_ITERATION_MINS,SCH_MAX_ITERATION_COUNT,RSS_NEXT_SCH_TYPE            "+
	                " ,EMAIL_TO,EMAIL_CC,EMAIL_BCC,EMAIL_FCC,NODE_REQUEST,NODE_REQUEST_TIME,BURST_SCRIPTS_TYPE   "+
	                " ,BURST_SCRIPTS,ATTACH_FILE_NAME,PRIORITY,SERVER_CONNECTIVITY_DETAILS,TIMEZONE_COUNTRY_CODE "+
	                " ,SCHEDULE_GROUP,SCHEDULE_SUBGROUP,PROMPT_HASH_SCRIPT,REPORT_TITLE,REPORT_TYPE)                         "+
	                " Select sysdate NEXT_PROCESS_TIME,0 PROCESS_VERSION_NO,null PROCESS_START_TIME,null PROCESS_END_TIME "+
	                " ,T1.REPORT_ID,? VISION_ID,T1.RS_SCHEDULE_SEQ,T1.NEXT_SCHEDULE_DATE SCHEDULE_DATE      "+
	                " ,NVL(T1.PREV_SCHEDULE_DATE,To_Date('01-JAN-1900','DD-Mon-YYYY')) PREV_SCHEDULE_DATE    "+
	                " ,0 SCH_ITERATION_COUNT,'P' RSS_PROCESS_STATUS,T1.BURST_ID,T1.BURST_FLAG,0 BURST_ID_SEQ "+
	                " ,T1.SCHEDULE_START_DATE,T1.SCHEDULE_END_DATE,T1.RSS_FREQUENCY,T1.ATTACH_XL_FLAG        "+
	                " ,T1.ATTACH_HTML_FLAG,T1.ATTACH_PDF_FLAG,T1.EMAIL_FILE_FLAG,T1.FTP_FILE_FLAG            "+
	                " ,T1.FTP_CONNECTIVITY_DETAILS,T1.XL_EXPORT_TYPE,T1.SCH_BLANK_REPORT_FLAG                "+
	                " ,Replace(T1.EMAIL_SUBJECT,'#REPORT_TITLE#',RS.REPORT_TITLE) EMAIL_SUBJECT              "+
	                " ,Replace(T1.EMAIL_HEADER ,'#REPORT_TITLE#',RS.REPORT_TITLE) EMAIL_HEADER               "+
	                " ,T1.EMAIL_FOOTER,T1.SCALLING_FACTOR,T1.VISION_ID RS_VISION_ID                          "+
	                " ,Case When instr(T1.PROMPT_VALUE_1,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_1||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_1) End PROMPT_VALUE_1 "+
	                " ,Case When instr(T1.PROMPT_VALUE_2,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_2||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_2) End PROMPT_VALUE_2 "+
	                " ,Case When instr(T1.PROMPT_VALUE_3,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_3||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_3) End PROMPT_VALUE_3 "+
	                " ,Case When instr(T1.PROMPT_VALUE_4,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_4||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_4) End PROMPT_VALUE_4 "+
	                " ,Case When instr(T1.PROMPT_VALUE_5,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_5||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_5) End PROMPT_VALUE_5 "+
	                " ,Case When instr(T1.PROMPT_VALUE_6,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_6||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_6) End PROMPT_VALUE_6 "+
	                " ,Case When instr(T1.PROMPT_VALUE_7,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_7||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_7) End PROMPT_VALUE_7 "+
	                " ,Case When instr(T1.PROMPT_VALUE_8,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_8||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_8) End PROMPT_VALUE_8 "+
	                " ,Case When instr(T1.PROMPT_VALUE_9,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_9||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_9) End PROMPT_VALUE_9 "+
	                " ,Case When instr(T1.PROMPT_VALUE_10,'AUTO') > 0 then prd_FN_GET_RSS_PROMPTVALUE(T1.PROMPT_VALUE_10||' ',T1.NEXT_SCHEDULE_DATE,T1.PREV_SCHEDULE_DATE,null) else FN_GET_RSS_MANUAL_PROMPTVALAUE(T1.PROMPT_VALUE_10) End PROMPT_VALUE_10 "+
	                " ,T1.PROMPT_VALUE_1_DESC,T1.PROMPT_VALUE_2_DESC,T1.PROMPT_VALUE_3_DESC,T1.PROMPT_VALUE_4_DESC "+
	                " ,T1.PROMPT_VALUE_5_DESC,T1.PROMPT_VALUE_6_DESC,T1.PROMPT_VALUE_7_DESC,"
	                + "T1.PROMPT_VALUE_8_DESC,T1.PROMPT_VALUE_9_DESC,T1.PROMPT_VALUE_10_DESC," +
	                " T1.PROMPT_LABEL_1,T1.PROMPT_LABEL_2,T1.PROMPT_LABEL_3,T1.PROMPT_LABEL_4,T1.PROMPT_LABEL_5,"
	                + "T1.PROMPT_LABEL_6,T1.PROMPT_LABEL_7,T1.PROMPT_LABEL_8,T1.PROMPT_LABEL_9,T1.PROMPT_LABEL_10,T1.RSS_STATUS                                 "+
	                " ,T1.RECORD_INDICATOR,T1.MAKER,T1.VERIFIER,T1.INTERNAL_STATUS                                 "+
	                " ,sysdate DATE_LAST_MODIFIED,sysdate DATE_CREATION,T1.INTERVAL_X_STARTTIME,T1.INTERVAL_X_ENDTIME"+
	                " ,T1.INTERVAL_X_DAYS,T1.INTERVAL_X_HOURS   "+
	                " ,T1.INTERVAL_X_MINS,T1.DAYS_OF_WEEK,T1.MONTHS_OF_YEAR,T1.DAY_OF_THE_MONTH,T1.DB_CONNECTIVITY_DETAILS "+
	                " ,T1.READINESS_SCRIPTS_TYPE,T1.READINESS_SCRIPTS,T1.SCH_ITERATION_MINS,T1.SCH_MAX_ITERATION_COUNT     "+
	                " ,T1.RSS_NEXT_SCH_TYPE,? EMAIL_TO,? EMAIL_CC,"+
	                " ? EMAIL_BCC,? EMAIL_FCC                      "+
	                " ,? Node_Request,sysdate Node_Request_Time,T1.BURST_SCRIPTS_TYPE                                  "+
	                " ,T1.BURST_SCRIPTS,Replace(T1.ATTACH_FILE_NAME,'#REPORT_TITLE#',RS.REPORT_TITLE) ATTACH_FILE_NAME     "+
	                " ,T1.PRIORITY,T1.SERVER_CONNECTIVITY_DETAILS,T1.TIMEZONE_COUNTRY_CODE,T1.SCHEDULE_GROUP               "+
	                " ,T1.SCHEDULE_SUBGROUP,T1.PROMPT_HASH_SCRIPT,RS.REPORT_TITLE,T1.REPORT_TYPE From PRD_RS_SCHEDULE T1, PRD_REPORT_MASTER RS     "+
	                " Where T1.Report_Id = ? And T1.Vision_Id = ? "+
	                " And T1.RS_Schedule_Seq = ?   "+
	                " And T1.Report_Id = RS.Report_Id ";
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				query =	" Insert Into PRD_RSS_Process_Control  "+        
	                " (NEXT_PROCESS_TIME,PROCESS_VERSION_NO,PROCESS_START_TIME,PROCESS_END_TIME   "+
	                " ,REPORT_ID,VISION_ID,RS_SCHEDULE_SEQ,SCHEDULE_DATE,PREV_SCHEDULE_DATE,SCH_ITERATION_COUNT  "+
	                " ,RSS_PROCESS_STATUS,BURST_ID,BURST_FLAG,BURST_ID_SEQ,SCHEDULE_START_DATE,SCHEDULE_END_DATE "+
	                " ,RSS_FREQUENCY,ATTACH_XL_FLAG,ATTACH_HTML_FLAG,ATTACH_PDF_FLAG,EMAIL_FILE_FLAG             "+
	                " ,FTP_FILE_FLAG,FTP_CONNECTIVITY_DETAILS,XL_EXPORT_TYPE,SCH_BLANK_REPORT_FLAG               "+
	                " ,EMAIL_SUBJECT,EMAIL_HEADER,EMAIL_FOOTER,SCALLING_FACTOR,RS_VISION_ID                      "+
	                " ,PROMPT_VALUE_1,PROMPT_VALUE_2,PROMPT_VALUE_3,PROMPT_VALUE_4,PROMPT_VALUE_5                "+
	                " ,PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10,"+
	                " PROMPT_VALUE_1_DESC,PROMPT_VALUE_2_DESC,PROMPT_VALUE_3_DESC ,               "+
	                " PROMPT_VALUE_4_DESC,PROMPT_VALUE_5_DESC,PROMPT_VALUE_6_DESC,PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,                               "+
	                " PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC,PROMPT_LABEL_1, PROMPT_LABEL_2, PROMPT_LABEL_3, "+
	                " PROMPT_LABEL_4, PROMPT_LABEL_5, PROMPT_LABEL_6, PROMPT_LABEL_7, PROMPT_LABEL_8,"+
	                " PROMPT_LABEL_9, PROMPT_LABEL_10"+
	                " ,RSS_STATUS,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED             "+
	                " ,DATE_CREATION,INTERVAL_X_STARTTIME,INTERVAL_X_ENDTIME,INTERVAL_X_DAYS,INTERVAL_X_HOURS,INTERVAL_X_MINS,DAYS_OF_WEEK               "+
	                " ,MONTHS_OF_YEAR,DAY_OF_THE_MONTH,DB_CONNECTIVITY_DETAILS,READINESS_SCRIPTS_TYPE            "+
	                " ,READINESS_SCRIPTS,SCH_ITERATION_MINS,SCH_MAX_ITERATION_COUNT,RSS_NEXT_SCH_TYPE            "+
	                " ,EMAIL_TO,EMAIL_CC,EMAIL_BCC,EMAIL_FCC,NODE_REQUEST,NODE_REQUEST_TIME,BURST_SCRIPTS_TYPE   "+
	                " ,BURST_SCRIPTS,ATTACH_FILE_NAME,PRIORITY,SERVER_CONNECTIVITY_DETAILS,TIMEZONE_COUNTRY_CODE "+
	                " ,SCHEDULE_GROUP,SCHEDULE_SUBGROUP,PROMPT_HASH_SCRIPT,REPORT_TITLE,REPORT_TYPE)                         "+
	                " Select GetDate() NEXT_PROCESS_TIME,0 PROCESS_VERSION_NO,null PROCESS_START_TIME,null PROCESS_END_TIME "+
	                " ,T1.REPORT_ID,? VISION_ID,T1.RS_SCHEDULE_SEQ,T1.NEXT_SCHEDULE_DATE SCHEDULE_DATE      "+
	                " , ISNULL (T1.PREV_SCHEDULE_DATE,format (Convert(date,'01-JAN-1900'), 'dd-MMM-yyyy'))  PREV_SCHEDULE_DATE, "+
	                " 0 SCH_ITERATION_COUNT,'P' RSS_PROCESS_STATUS,T1.BURST_ID,T1.BURST_FLAG,0 BURST_ID_SEQ "+
	                " ,T1.SCHEDULE_START_DATE,T1.SCHEDULE_END_DATE,T1.RSS_FREQUENCY,T1.ATTACH_XL_FLAG        "+
	                " ,T1.ATTACH_HTML_FLAG,T1.ATTACH_PDF_FLAG,T1.EMAIL_FILE_FLAG,T1.FTP_FILE_FLAG            "+
	                " ,T1.FTP_CONNECTIVITY_DETAILS,T1.XL_EXPORT_TYPE,T1.SCH_BLANK_REPORT_FLAG                "+
	                " ,Replace(T1.EMAIL_SUBJECT,'#REPORT_TITLE#',RS.REPORT_TITLE) EMAIL_SUBJECT              "+
	                " ,Replace(T1.EMAIL_HEADER ,'#REPORT_TITLE#',RS.REPORT_TITLE) EMAIL_HEADER               "+
	                " ,T1.EMAIL_FOOTER,T1.SCALLING_FACTOR,T1.VISION_ID RS_VISION_ID ,                         "+
	                " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_1) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_1 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_1  END PROMPT_VALUE_1, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_2) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_2 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_2  END PROMPT_VALUE_2, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_3) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_3 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_3  END PROMPT_VALUE_3, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_4) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_4 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_4  END PROMPT_VALUE_4, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_5) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_5 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_5  END PROMPT_VALUE_5, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_6) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_6 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_6  END PROMPT_VALUE_6, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_7) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_7 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_7  END PROMPT_VALUE_7, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_8) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_8 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_8  END PROMPT_VALUE_8, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_9) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_9 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_9  END PROMPT_VALUE_9, "+
                    " CASE  WHEN CharIndex ('AUTO',T1.PROMPT_VALUE_10) > 0  THEN "+
	                " dbo.prd_FN_GET_RSS_PROMPTVALUE (T1.PROMPT_VALUE_10 + ' ', "+
                    "                        T1.NEXT_SCHEDULE_DATE, "+
                    "                        T1.PREV_SCHEDULE_DATE, "+
                    "                        NULL) "+
	                " ELSE  T1.PROMPT_VALUE_10  END PROMPT_VALUE_10, "+
	                " T1.PROMPT_VALUE_1_DESC,T1.PROMPT_VALUE_2_DESC,T1.PROMPT_VALUE_3_DESC,T1.PROMPT_VALUE_4_DESC "+
	                " ,T1.PROMPT_VALUE_5_DESC,T1.PROMPT_VALUE_6_DESC,T1.PROMPT_VALUE_7_DESC,"
	                + "T1.PROMPT_VALUE_8_DESC,T1.PROMPT_VALUE_9_DESC,T1.PROMPT_VALUE_10_DESC," +
	                " T1.PROMPT_LABEL_1,T1.PROMPT_LABEL_2,T1.PROMPT_LABEL_3,T1.PROMPT_LABEL_4,T1.PROMPT_LABEL_5,"
	                + "T1.PROMPT_LABEL_6,T1.PROMPT_LABEL_7,T1.PROMPT_LABEL_8,T1.PROMPT_LABEL_9,T1.PROMPT_LABEL_10,T1.RSS_STATUS                                 "+
	                " ,T1.RECORD_INDICATOR,T1.MAKER,T1.VERIFIER,T1.INTERNAL_STATUS                                 "+
	                " ,GetDate() DATE_LAST_MODIFIED,GetDate() DATE_CREATION,T1.INTERVAL_X_STARTTIME,T1.INTERVAL_X_ENDTIME"+
	                " ,T1.INTERVAL_X_DAYS,T1.INTERVAL_X_HOURS   "+
	                " ,T1.INTERVAL_X_MINS,T1.DAYS_OF_WEEK,T1.MONTHS_OF_YEAR,T1.DAY_OF_THE_MONTH,T1.DB_CONNECTIVITY_DETAILS "+
	                " ,T1.READINESS_SCRIPTS_TYPE,T1.READINESS_SCRIPTS,T1.SCH_ITERATION_MINS,T1.SCH_MAX_ITERATION_COUNT     "+
	                " ,T1.RSS_NEXT_SCH_TYPE,? EMAIL_TO,? EMAIL_CC,"+
	                " ? EMAIL_BCC,? EMAIL_FCC                      "+
	                " ,? Node_Request,GetDate() Node_Request_Time,T1.BURST_SCRIPTS_TYPE                                  "+
	                " ,T1.BURST_SCRIPTS,Replace(T1.ATTACH_FILE_NAME,'#REPORT_TITLE#',RS.REPORT_TITLE) ATTACH_FILE_NAME     "+
	                " ,T1.PRIORITY,T1.SERVER_CONNECTIVITY_DETAILS,T1.TIMEZONE_COUNTRY_CODE,T1.SCHEDULE_GROUP               "+
	                " ,T1.SCHEDULE_SUBGROUP,T1.PROMPT_HASH_SCRIPT,RS.REPORT_TITLE,T1.REPORT_TYPE From PRD_RS_SCHEDULE T1, PRD_REPORT_MASTER RS     "+
	                " Where T1.Report_Id = ? And T1.Vision_Id = ? "+
	                " And T1.RS_Schedule_Seq = ?   "+
	                " And T1.Report_Id = RS.Report_Id ";
			}
			Object lParams[] = new Object[9];
			lParams[0] = currentUserID;
			lParams[1] = vObject.getEmailTo();
			lParams[2] = vObject.getEmailCc();
			lParams[3] = vObject.getEmailBcc();
			lParams[4] = vObject.getEmailFcc();
			lParams[5] = node;
			lParams[6] = vObject.getReportId();
			lParams[7] = vObject.getVisionId();
			lParams[8] = vObject.getScheduleSequenceNo();
			return getJdbcTemplate().update(query,lParams);
		}catch(Exception e){
			e.printStackTrace();
			return 0;
		}
	}
	public List<AlphaSubTabVb> getTimeZoneCountryCode(){
		StringBuffer strQueryAppr = new StringBuffer("Select t1.Country ,t2.Country_description from PRD_RS_GMT_OFFSET t1,Countries t2"+
									" where t1.Country = t2.Country");
		try
		{ 
			return getJdbcTemplate().query(strQueryAppr.toString(),getTimeZoneMapper());
		}
		catch(Exception ex){
			ex.printStackTrace();
			logger.error("Error: getQueryResultsForReview Exception :   ");
			logger.error(((strQueryAppr == null) ? "strQueryAppr is null" : strQueryAppr.toString()));
			return null;
		}
	}
	protected RowMapper getTimeZoneMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObject = new AlphaSubTabVb();
				vObject.setAlphaSubTab(rs.getString("COUNTRY"));
				vObject.setDescription(rs.getString("COUNTRY_DESCRIPTION"));
				return vObject;
			}
		};
		return mapper;
	}
	public List<String> getUserEmailList(){
		setServiceDefaults();
		String strQueryAppr = "";
		strQueryAppr = new String(" Select distinct Mail_ID from ("+
				" Select User_EMail_ID Mail_ID from VISION_USERS_VW where User_Status = 0 "+
				" Union all "+
				" Select Email_Id Mail_ID from PRD_RS_SCHEDULE_EMAIL) T"); 
		try
		{
			return getJdbcTemplate().query(strQueryAppr, new ResultSetExtractor<List<String>>() {
				@Override
				public List<String> extractData(ResultSet rs) throws SQLException, DataAccessException {
					List<String> collTemp = new ArrayList<>();
					while(rs.next()) {
						collTemp.add(rs.getString("Mail_ID"));
					}
					return collTemp;
				}});
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));
			return null;
		}
	}
	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode doUpdateRecordRsSchedule(ReportScheduleVb vObject) throws RuntimeCustomException {
		List<ReportScheduleVb> collTemp = null;
		ReportScheduleVb vObjectlocal = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		strApproveOperation = Constants.MODIFY;
		strErrorDesc = "";
		int retVal = 0;
		strCurrentOperation = Constants.MODIFY;
			/* setServiceDefaults(); */
		vObject.setMaker(getIntCurrentUserId());

		collTemp = getQueryResults(vObject, 0);
		if (collTemp == null) {
			exceptionCode = getResultObject(Constants.ERRONEOUS_OPERATION);
			throw buildRuntimeCustomException(exceptionCode);
		}
		vObjectlocal = ((ArrayList<ReportScheduleVb>) collTemp).get(0);

		if (ValidationUtil.isValid(vObject.getFormatType())) {
			String[] formatTypes = vObject.getFormatType().split(",");
			for (int i = 0; i < formatTypes.length; i++) {
				if ("Excel".equalsIgnoreCase(formatTypes[i]))
					vObject.setAttachXlFlag("Y");
				else if ("Html".equalsIgnoreCase(formatTypes[i]))
					vObject.setAttachHtmlFlag("Y");
				else if ("Pdf".equalsIgnoreCase(formatTypes[i]))
					vObject.setAttachPdfFlag("Y");
			}
		}
		if (ValidationUtil.isValid(vObject.getScheduleOption())) {
			String[] scheduleOptions = vObject.getScheduleOption().split(",");
			for (int i = 0; i < scheduleOptions.length; i++) {
				if ("Email".equalsIgnoreCase(scheduleOptions[i]))
					vObject.setEmailFileFlag("Y");
				else if ("Ftp".equalsIgnoreCase(scheduleOptions[i]))
					vObject.setFtpFileFlag("Y");
			}
		}
		// Even if record is not there in Appr. table reject the record
		if (collTemp.size() == 0) {
			exceptionCode = getResultObject(Constants.ATTEMPT_TO_MODIFY_UNEXISTING_RECORD);
			throw buildRuntimeCustomException(exceptionCode);
		} else {
			vObject.setRecordIndicator(Constants.STATUS_ZERO);
			vObject.setVerifier(getIntCurrentUserId());
			vObject.setDateCreation(vObjectlocal.getDateCreation());
			retVal = doDeleteRsSchedule(vObject);
			if (retVal != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
				/*
				 * exceptionCode = getResultObject(retVal); throw
				 * buildRuntimeCustomException(exceptionCode);
				 */
			}
			exceptionCode = doInsertionRsSchedule(vObject);
			if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				throw buildRuntimeCustomException(exceptionCode);
				/*
				 * exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION); return
				 * exceptionCode;
				 */
			}
		}
		if ("Y".equalsIgnoreCase(vObject.getEmailFileFlag())) {
			int existCount = countRsScheduleEmail(vObject);
			if (existCount > 0) {
				retVal = doDeleteRsScheduleEmail(vObject);
			}
			String emailToIds[] = null;
			String emailStatus[] = null;
			int ctr = 0;
			if (ValidationUtil.isValid(vObject.getEmailTo())) {
				vObject.setEmailType("TO");
				emailToIds = vObject.getEmailTo().split(";");
				emailStatus = vObject.getEmailToStatus().split(";");
				for (ctr = 0; ctr < emailToIds.length; ctr++) {
					retVal = doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);

				}
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					/*
					 * exceptionCode = getResultObject(retVal); throw
					 * buildRuntimeCustomException(exceptionCode);
					 */
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				}
			}
			if (ValidationUtil.isValid(vObject.getEmailCc())) {
				vObject.setEmailType("CC");
				emailToIds = null;
				emailStatus = null;
				emailToIds = vObject.getEmailCc().split(";");
				emailStatus = vObject.getEmailCcStatus().split(";");
				for (ctr = 0; ctr < emailToIds.length; ctr++) {
					retVal = doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);
				}
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					/*
					 * exceptionCode = getResultObject(retVal); throw
					 * buildRuntimeCustomException(exceptionCode);
					 */
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				}
			}
			if (ValidationUtil.isValid(vObject.getEmailBcc())) {
				vObject.setEmailType("BCC");
				emailToIds = null;
				emailStatus = null;
				emailToIds = vObject.getEmailBcc().split(";");
				emailStatus = vObject.getEmailBccStatus().split(";");
				for (ctr = 0; ctr < emailToIds.length; ctr++) {
					retVal = doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);
				}
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					/*
					 * exceptionCode = getResultObject(retVal); throw
					 * buildRuntimeCustomException(exceptionCode);
					 */
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				}
			}
			if (ValidationUtil.isValid(vObject.getEmailFcc())) {
				vObject.setEmailType("FCC");
				emailToIds = null;
				emailStatus = null;
				emailToIds = vObject.getEmailFcc().split(";");
				emailStatus = vObject.getEmailFccStatus().split(";");
				for (ctr = 0; ctr < emailToIds.length; ctr++) {
					retVal = doRsScheduleEmailInsert(vObject, emailToIds[ctr].replaceAll(";", ""),
							emailStatus[ctr].replaceAll(";", ""));
				}
				if (retVal != Constants.SUCCESSFUL_OPERATION) {
					/*
					 * exceptionCode = getResultObject(retVal); throw
					 * buildRuntimeCustomException(exceptionCode);
					 */
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				}
			}
		}

		String systemDate = getSystemDate();
		vObject.setDateLastModified(systemDate);
		exceptionCode = getResultObject(retVal);
		exceptionCode.setErrorMsg("Report scheduled Successfully");
		exceptionCode.setOtherInfo(vObject);
		/*
		 * exceptionCode = writeAuditLog(vObject, vObjectlocal);
		 * if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION){
		 * exceptionCode = getResultObject(Constants.AUDIT_TRAIL_ERROR); throw
		 * buildRuntimeCustomException(exceptionCode); }
		 */
		exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		return exceptionCode;
	}
	@Override
	public void setServiceDefaults() {
		serviceName = "Report Scheduler";
		serviceDesc = "Report Scheduler";
		tableName = "PRD_RS_SCHEDULE";
		childTableName = "PRD_RS_SCHEDULE";
		VisionUsersVb vObj = CustomContextHolder.getContext();
		intCurrentUserId = vObj.getVisionId();
		userGrpProfile = vObj.getUserGrpProfile();
	}
}
