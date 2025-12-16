package com.vision.dao;

import java.io.BufferedReader;
import java.io.Reader;
import java.io.StringReader;
import java.sql.Clob;
//import java.sql.Clob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.Paginationhelper;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.BurstFlagVb;
import com.vision.vb.SmartSearchVb;
@Component
public class BurstFlagDao extends AbstractDao<BurstFlagVb> {
	@Autowired
	CommonDao commonDao;
	private final String Separator = "!|#";

	protected void setServiceDefaults() {
		serviceName = "PRD_RS_BURST_ID";
		serviceDesc = "RS Burst";
		tableName = "PRD_RS_BURST_ID";
		childTableName = "PRD_RS_BURST_ID";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
	}

	protected RowMapper getMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				BurstFlagVb burstFlagVb = new BurstFlagVb();
				burstFlagVb.setReportId(rs.getString("REPORT_ID"));
				burstFlagVb.setBurstId(rs.getString("BURST_ID"));
				burstFlagVb.setBurstIdDesc(rs.getString("BURSTID_DESCRIPTION"));
				burstFlagVb.setSequence(rs.getString("SEQUENCE_NO"));
				burstFlagVb.setPromptvalue1(rs.getString("PROMPT_VALUE_1"));
				burstFlagVb.setPromptvalue2(rs.getString("PROMPT_VALUE_2"));
				burstFlagVb.setPromptvalue3(rs.getString("PROMPT_VALUE_3"));
				burstFlagVb.setPromptvalue4(rs.getString("PROMPT_VALUE_4"));
				burstFlagVb.setPromptvalue5(rs.getString("PROMPT_VALUE_5"));
				burstFlagVb.setPromptvalue6(rs.getString("PROMPT_VALUE_6"));
				burstFlagVb.setPromptvalue7(rs.getString("PROMPT_VALUE_7"));
				burstFlagVb.setPromptvalue8(rs.getString("PROMPT_VALUE_8"));
				burstFlagVb.setPromptvalue9(rs.getString("PROMPT_VALUE_9"));
				burstFlagVb.setPromptvalue10(rs.getString("PROMPT_VALUE_10"));
				burstFlagVb.setPromptdesc1(rs.getString("PROMPT_VALUE_1_DESC"));
				burstFlagVb.setPromptdesc2(rs.getString("PROMPT_VALUE_2_DESC"));
				burstFlagVb.setPromptdesc3(rs.getString("PROMPT_VALUE_3_DESC"));
				burstFlagVb.setPromptdesc4(rs.getString("PROMPT_VALUE_4_DESC"));
				burstFlagVb.setPromptdesc5(rs.getString("PROMPT_VALUE_5_DESC"));
				burstFlagVb.setPromptdesc6(rs.getString("PROMPT_VALUE_6_DESC"));
				burstFlagVb.setPromptdesc7(rs.getString("PROMPT_VALUE_7_DESC"));
				burstFlagVb.setPromptdesc8(rs.getString("PROMPT_VALUE_8_DESC"));
				burstFlagVb.setPromptdesc9(rs.getString("PROMPT_VALUE_9_DESC"));
				burstFlagVb.setPromptdesc10(rs.getString("PROMPT_VALUE_10_DESC"));
				burstFlagVb.setEmailto(rs.getString("EMAIL_TO"));
				burstFlagVb.setEmailsubject(rs.getString("EMAIL_SUBJECT"));
				burstFlagVb.setEmailstatus(rs.getString("EMAIL_STATUS"));
				burstFlagVb.setRsbstatusNt(rs.getInt("RSB_STATUS_NT"));
				burstFlagVb.setRsbStatus(rs.getInt("RSB_STATUS"));
				burstFlagVb.setRsbStatusDesc(rs.getString("RSB_STATUS_DESC"));
				burstFlagVb.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				burstFlagVb.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				burstFlagVb.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				burstFlagVb.setMaker(rs.getInt("MAKER"));
				burstFlagVb.setMakerName(rs.getString("MAKER_NAME"));
				burstFlagVb.setVerifier(rs.getInt("VERIFIER"));
				burstFlagVb.setVerifierName(rs.getString("VERIFIER_NAME"));
				burstFlagVb.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				burstFlagVb.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				burstFlagVb.setDateCreation(rs.getString("DATE_CREATION"));
				if (ValidationUtil.isValid(rs.getString("EMAIL_BODY")))
					burstFlagVb.setEmailbody(rs.getString("EMAIL_BODY").replaceAll("\n", "").replaceAll("\r", "").replaceAll("\"", " "));
				else
					burstFlagVb.setEmailbody(rs.getString("EMAIL_BODY"));
				/*Clob clobObject = (Clob) rs.getObject("EMAIL_BODY");
				final StringBuilder sb = new StringBuilder();
				try {
					final Reader reader = clobObject.getCharacterStream();
					final BufferedReader br = new BufferedReader(reader);
					int b;
					while (-1 != (b = br.read())) {
						sb.append((char) b);
					}
					br.close();
					String theName = sb.toString();
					burstFlagVb.setEmailbody(theName);
				} catch (Exception ex) {

				}*/
				return burstFlagVb;
			}
		};
		return mapper;
	}
	public RowMapper getQueryResultsMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				BurstFlagVb burstFlagVb = new BurstFlagVb();
				burstFlagVb.setReportId(rs.getString("REPORT_ID"));
				burstFlagVb.setReportdescription(rs.getString("REPORT_DESCRIPTION"));
				burstFlagVb.setBurstId(rs.getString("BURST_ID"));
				burstFlagVb.setBurstIdDesc(rs.getString("BURSTID_DESCRIPTION"));
				burstFlagVb.setSequence(rs.getString("SEQUENCE_NO"));
				burstFlagVb.setPromptvalue1(rs.getString("PROMPT_VALUE_1"));
				burstFlagVb.setPromptvalue2(rs.getString("PROMPT_VALUE_2"));
				burstFlagVb.setPromptvalue3(rs.getString("PROMPT_VALUE_3"));
				burstFlagVb.setPromptvalue4(rs.getString("PROMPT_VALUE_4"));
				burstFlagVb.setPromptvalue5(rs.getString("PROMPT_VALUE_5"));
				burstFlagVb.setPromptvalue6(rs.getString("PROMPT_VALUE_6"));
				burstFlagVb.setPromptvalue7(rs.getString("PROMPT_VALUE_7"));
				burstFlagVb.setPromptvalue8(rs.getString("PROMPT_VALUE_8"));
				burstFlagVb.setPromptvalue9(rs.getString("PROMPT_VALUE_9"));
				burstFlagVb.setPromptvalue10(rs.getString("PROMPT_VALUE_10"));
				burstFlagVb.setPromptdesc1(rs.getString("PROMPT_VALUE_1_DESC"));
				burstFlagVb.setPromptdesc2(rs.getString("PROMPT_VALUE_2_DESC"));
				burstFlagVb.setPromptdesc3(rs.getString("PROMPT_VALUE_3_DESC"));
				burstFlagVb.setPromptdesc4(rs.getString("PROMPT_VALUE_4_DESC"));
				burstFlagVb.setPromptdesc5(rs.getString("PROMPT_VALUE_5_DESC"));
				burstFlagVb.setPromptdesc6(rs.getString("PROMPT_VALUE_6_DESC"));
				burstFlagVb.setPromptdesc7(rs.getString("PROMPT_VALUE_7_DESC"));
				burstFlagVb.setPromptdesc8(rs.getString("PROMPT_VALUE_8_DESC"));
				burstFlagVb.setPromptdesc9(rs.getString("PROMPT_VALUE_9_DESC"));
				burstFlagVb.setPromptdesc10(rs.getString("PROMPT_VALUE_10_DESC"));
				burstFlagVb.setEmailto(rs.getString("EMAIL_TO"));
				burstFlagVb.setEmailsubject(rs.getString("EMAIL_SUBJECT"));
				burstFlagVb.setEmailstatus(rs.getString("EMAIL_STATUS"));
				burstFlagVb.setRsbstatusNt(rs.getInt("RSB_STATUS_NT"));
				burstFlagVb.setRsbStatus(rs.getInt("RSB_STATUS"));
				burstFlagVb.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				burstFlagVb.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				burstFlagVb.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				burstFlagVb.setMaker(rs.getInt("MAKER"));
				burstFlagVb.setMakerName(rs.getString("MAKER_NAME"));
				burstFlagVb.setVerifier(rs.getInt("VERIFIER"));
				burstFlagVb.setVerifierName(rs.getString("VERIFIER_NAME"));
				burstFlagVb.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				burstFlagVb.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				burstFlagVb.setDateCreation(rs.getString("DATE_CREATION"));
				if (ValidationUtil.isValid(rs.getString("EMAIL_BODY")))
					burstFlagVb.setEmailbody(rs.getString("EMAIL_BODY").replaceAll("\n", "").replaceAll("\r", "").replaceAll("\"", " "));
				else
					burstFlagVb.setEmailbody(rs.getString("EMAIL_BODY"));
				/*Clob clobObject = (Clob) rs.getObject("EMAIL_BODY");
				final StringBuilder sb = new StringBuilder();
				try {
					final Reader reader = clobObject.getCharacterStream();
					final BufferedReader br = new BufferedReader(reader);
					int b;
					while (-1 != (b = br.read())) {
						sb.append((char) b);
					}
					br.close();
					String theName = sb.toString();
					burstFlagVb.setEmailbody(theName);
				} catch (Exception ex) {
					ex.printStackTrace();
				}*/
				return burstFlagVb;
			}
		};
		return mapper;
	}


	public List<BurstFlagVb> getQueryPopupResults(BurstFlagVb dObj) {
		Vector<Object> params = new Vector<Object>();
		StringBuffer strBufApprove = new StringBuffer("	SELECT * FROM (SELECT TAppr.REPORT_ID, TAppr.BURST_ID ,TAppr.BURSTID_DESCRIPTION ,TAppr.SEQUENCE_NO, TAppr.PROMPT_VALUE_1, TAppr.PROMPT_VALUE_2, "+
			" TAppr.PROMPT_VALUE_3, TAppr.PROMPT_VALUE_4, TAppr.PROMPT_VALUE_5, TAppr.PROMPT_VALUE_6, "+
			" TAppr.PROMPT_VALUE_7,TAppr.PROMPT_VALUE_8,TAppr.PROMPT_VALUE_9,TAppr.PROMPT_VALUE_10, "+
			" TAppr.PROMPT_VALUE_1_DESC, TAppr.PROMPT_VALUE_2_DESC, "+
			" TAppr.PROMPT_VALUE_3_DESC, TAppr.PROMPT_VALUE_4_DESC, TAppr.PROMPT_VALUE_5_DESC ,TAppr.PROMPT_VALUE_6_DESC ,"+
			" TAppr.PROMPT_VALUE_7_DESC,TAppr.PROMPT_VALUE_8_DESC,TAppr.PROMPT_VALUE_9_DESC,TAppr.PROMPT_VALUE_10_DESC,"+
			" TAppr.EMAIL_TO, TAppr.EMAIL_STATUS, "+
			" TAppr.EMAIL_SUBJECT, TAppr.EMAIL_BODY , TAppr.RSB_STATUS_NT, "+//TO_CHAR(TAppr.EMAIL_BODY) EMAILBODY,
			" TAppr.RSB_STATUS,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TAPPR.RSB_STATUS_NT AND T1.NUM_SUB_TAB  = TAPPR.RSB_STATUS) RSB_STATUS_DESC,"+
			" TAppr.RECORD_INDICATOR_NT, TAppr.RECORD_INDICATOR , (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TAPPR.RECORD_INDICATOR_NT AND T1.NUM_SUB_TAB  = TAPPR.RECORD_INDICATOR) RECORD_INDICATOR_DESC, "+
			" TAppr. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME, "+
			" TAppr. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME, "+
			"  TAppr.INTERNAL_STATUS, "+
		//	" To_Char(TAppr.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24 : MI') DATE_LAST_MODIFIED, To_Char(TAppr.DATE_CREATION,'DD-MM-YYYY HH24 : MI') DATE_CREATION "+
			" "+getDbFunction("DATEFUNC")+"(TAppr.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " +
			" "+getDbFunction("DATEFUNC")+"(TAppr.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION " +
			" FROM PRD_RS_BURST_ID TAppr) APPR ");   
	
	String strWhereNotExists = new String(" Not Exists (Select 'X' From PRD_RS_BURST_ID_PEND TPend Where TPend.REPORT_ID = APPR.REPORT_ID "
			+ "AND TPend.BURST_ID = APPR.BURST_ID AND TPEND.SEQUENCE_NO = APPR.SEQUENCE_NO )");
	
	StringBuffer strBufPending = new StringBuffer("SELECT * FROM (SELECT TPend.REPORT_ID, TPend.BURST_ID, TPEND.BURSTID_DESCRIPTION ,TPend.SEQUENCE_NO, TPend.PROMPT_VALUE_1, TPend.PROMPT_VALUE_2, "+
			" TPend.PROMPT_VALUE_3, TPend.PROMPT_VALUE_4, TPend.PROMPT_VALUE_5, TPend.PROMPT_VALUE_6,"+
			" TPend.PROMPT_VALUE_7,TPend.PROMPT_VALUE_8,TPend.PROMPT_VALUE_9,TPend.PROMPT_VALUE_10, "+
			" TPend.PROMPT_VALUE_1_DESC, TPend.PROMPT_VALUE_2_DESC, "+
			" TPend.PROMPT_VALUE_3_DESC, TPend.PROMPT_VALUE_4_DESC, TPend.PROMPT_VALUE_5_DESC ,TPend.PROMPT_VALUE_6_DESC ,"+
			" TPend.PROMPT_VALUE_7_DESC,TPend.PROMPT_VALUE_8_DESC,TPend.PROMPT_VALUE_9_DESC,TPend.PROMPT_VALUE_10_DESC, "+
			" TPend.EMAIL_TO, TPend.EMAIL_STATUS, "+
			" TPend.EMAIL_SUBJECT,TPend.EMAIL_BODY , TPend.RSB_STATUS_NT, "+//TO_CHAR(TPend.EMAIL_BODY) EMAILBODY
			" TPend.RSB_STATUS, (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TPend.RSB_STATUS_NT AND T1.NUM_SUB_TAB  = TPend.RSB_STATUS) RSB_STATUS_DESC,"
			+ "TPend.RECORD_INDICATOR_NT, TPend.RECORD_INDICATOR ,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TPend.RECORD_INDICATOR_NT AND T1.NUM_SUB_TAB  = TPend.RECORD_INDICATOR) RECORD_INDICATOR_DESC,  "+
			" TPend. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.MAKER,0) ) MAKER_NAME, "+
			" TPend. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.VERIFIER,0) ) VERIFIER_NAME, "+
			" TPend.INTERNAL_STATUS, "+
			//" To_Char(TPend.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24 : MI') DATE_LAST_MODIFIED, To_Char(TPend.DATE_CREATION,'DD-MM-YYYY HH24 : MI') DATE_CREATION "+
			" "+getDbFunction("DATEFUNC")+"(TPend.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " +
			" "+getDbFunction("DATEFUNC")+"(TPend.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION " +
			" FROM PRD_RS_BURST_ID_PEND TPend ) PEND ");
		try {
			if (ValidationUtil.isValid(dObj.getReportId())) {
				params.addElement(new String(dObj.getReportId()));
				CommonUtils.addToQuery("APPR.REPORT_ID = ?", strBufApprove);
				CommonUtils.addToQuery("PEND.REPORT_ID = ?", strBufPending);
			}

			if (ValidationUtil.isValid(dObj.getBurstId())) {
				params.addElement(new String(dObj.getBurstId()));
				CommonUtils.addToQuery("APPR.BURST_ID = ?", strBufApprove);
				CommonUtils.addToQuery("PEND.BURST_ID = ?", strBufPending);
			}
			
			if (ValidationUtil.isValid(dObj.getSequence())) {
				params.addElement(new String(dObj.getSequence()));
				CommonUtils.addToQuery("APPR.SEQUENCE_NO = ?", strBufApprove);
				CommonUtils.addToQuery("PEND.SEQUENCE_NO = ?", strBufPending);
			}
			if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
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
					strBufPending = strBufPending.append(" AND ");
					switch (data.getObject()) {
					case "reportdescription":
						CommonUtils.addToQuerySearch(" upper(APPR.REPORT_DESCRIPTION) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.REPORT_DESCRIPTION) "+ val, strBufPending, data.getJoinType());
						break;

					case "burstIdDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.BURSTID_DESCRIPTION) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.BURSTID_DESCRIPTION) "+ val, strBufPending, data.getJoinType());
						break;

					case "reportId":
						CommonUtils.addToQuerySearch(" upper(APPR.REPORT_ID) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.REPORT_ID) "+ val, strBufPending, data.getJoinType());
						break;

					case "burstId":
						CommonUtils.addToQuerySearch(" upper(APPR.BURST_ID) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.BURST_ID) "+ val, strBufPending, data.getJoinType());
						break;
						
					case "sequence":
						CommonUtils.addToQuerySearch(" upper(APPR.SEQUENCE_NO) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.SEQUENCE_NO) "+ val, strBufPending, data.getJoinType());
						break;	
						
					case "emailto":
						CommonUtils.addToQuerySearch(" upper(APPR.EMAIL_TO) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.EMAIL_TO) "+ val, strBufPending, data.getJoinType());
						break;		
						
					case "emailsubject":
						CommonUtils.addToQuerySearch(" upper(APPR.EMAIL_SUBJECT) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.EMAIL_SUBJECT) "+ val, strBufPending, data.getJoinType());
						break;	
						
					case "emailbody":
						CommonUtils.addToQuerySearch(" upper(APPR.EMAIL_BODY) " + val, strBufApprove,data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.EMAIL_BODY) "+ val, strBufPending, data.getJoinType());
						break;
						
					case "rsbStatusDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.RSB_STATUS_DESC) "+ val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.RSB_STATUS_DESC) "+ val, strBufPending, data.getJoinType());
						break;
						
					case "recordIndicatorDesc":
						CommonUtils.addToQuerySearch(" upper(APPR.RECORD_INDICATOR_DESC) "+ val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.RECORD_INDICATOR_DESC) "+ val, strBufPending, data.getJoinType());
						break;
						
					case "dateCreation":
						CommonUtils.addToQuerySearch(" TO_CHAR(APPR.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS') " + val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" TO_CHAR(PEND.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS')  " + val, strBufPending, data.getJoinType());
						break;
									
					case "dateLastModified":
						CommonUtils.addToQuerySearch(" TO_CHAR(APPR.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') "  + val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" TO_CHAR(PEND.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') "  + val, strBufPending, data.getJoinType());
						break;

					case "makerName":
						CommonUtils.addToQuerySearch(" upper(APPR.MAKER_NAME) "  + val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.MAKER_NAME) "  + val, strBufPending, data.getJoinType());
						break;
						
					case "verifierName":
						CommonUtils.addToQuerySearch(" upper(APPR.VERIFIER_NAME) "  + val, strBufApprove, data.getJoinType());
						CommonUtils.addToQuerySearch(" upper(PEND.VERIFIER_NAME) "  + val, strBufPending, data.getJoinType());
						break;	

					default:
					}
					count++;
				}
			}
			String orderBy = " Order By  SEQUENCE_NO ";
			return getQueryPopupResults(dObj, strBufPending, strBufApprove, strWhereNotExists, orderBy, params);

		} catch (Exception ex) {

			ex.printStackTrace();
			/*logger.error(((strBufApprove == null) ? "strBufApprove is Null" : strBufApprove.toString()));
			logger.error("UNION");
			logger.error(((strBufPending == null) ? "strBufPending is Null" : strBufPending.toString()));

			if (params != null)
				for (int i = 0; i < params.size(); i++)
					logger.error("objParams[" + i + "]" + params.get(i).toString());*/
			return null;

		}
	}

	public List<BurstFlagVb> getQueryResults(BurstFlagVb dObj, int intStatus) {
		List<BurstFlagVb> collTemp = null;
		final int intKeyFieldsCount = 3;
		setServiceDefaults();
		StringBuffer strQueryAppr = new StringBuffer("SELECT TAppr.REPORT_ID, "
				+ " (SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE TAppr.REPORT_ID = T1.REPORT_ID) REPORT_DESCRIPTION,"
				+ " TAppr.BURST_ID ,TAppr.BURSTID_DESCRIPTION ,TAppr.SEQUENCE_NO, TAppr.PROMPT_VALUE_1, TAppr.PROMPT_VALUE_2, "
				+ " TAppr.PROMPT_VALUE_3, TAppr.PROMPT_VALUE_4, TAppr.PROMPT_VALUE_5, TAppr.PROMPT_VALUE_6, "
				+ " TAppr.PROMPT_VALUE_7,TAppr.PROMPT_VALUE_8,TAppr.PROMPT_VALUE_9,TAppr.PROMPT_VALUE_10,"
				+ " TAppr.PROMPT_VALUE_1_DESC, TAppr.PROMPT_VALUE_2_DESC, "
				+ " TAppr.PROMPT_VALUE_3_DESC, TAppr.PROMPT_VALUE_4_DESC, TAppr.PROMPT_VALUE_5_DESC ,TAppr.PROMPT_VALUE_6_DESC ,"
				+ " TAppr.PROMPT_VALUE_7_DESC,TAppr.PROMPT_VALUE_8_DESC,TAppr.PROMPT_VALUE_9_DESC,TAppr.PROMPT_VALUE_10_DESC,"
				+ " TAppr.EMAIL_TO, TAppr.EMAIL_STATUS, "
				+ " TAppr.EMAIL_SUBJECT, TAppr.EMAIL_BODY,  TAppr.RSB_STATUS_NT, "
				+ " TAppr.RSB_STATUS, TAppr.RECORD_INDICATOR_NT, TAppr.RECORD_INDICATOR ,  "
				+ " T1.NUM_SUBTAB_DESCRIPTION RECORD_INDICATOR_DESC, "
				+ " TAppr. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME, "
				+ " TAppr. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME, "
				+ " TAppr.INTERNAL_STATUS, "
				+ ""+getDbFunction("DATEFUNC")+"(TAppr.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " 
				+ ""+getDbFunction("DATEFUNC")+"(TAppr.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION " 
				//+ " To_Char(TAppr.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') DATE_LAST_MODIFIED, To_Char(TAppr.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS') DATE_CREATION "
				+ " FROM PRD_RS_BURST_ID TAppr,NUM_SUB_TAB T1 WHERE  TAppr.REPORT_ID = ? AND TAppr.BURST_ID = ? AND TAppr.SEQUENCE_NO = ?"
				+ " AND  T1.NUM_tab = TAppr.RECORD_INDICATOR_NT" + " and T1.NUM_sub_tab = TAppr.RECORD_INDICATOR");
		StringBuffer strQueryPend = new StringBuffer("SELECT TPEND.REPORT_ID, "
				+ " (SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE TPEND.REPORT_ID = T1.REPORT_ID) REPORT_DESCRIPTION,"
				+ " TPEND.BURST_ID ,TPEND.BURSTID_DESCRIPTION ,TPEND.SEQUENCE_NO, TPEND.PROMPT_VALUE_1, TPEND.PROMPT_VALUE_2, "
				+ " TPEND.PROMPT_VALUE_3, TPEND.PROMPT_VALUE_4, TPEND.PROMPT_VALUE_5, TPEND.PROMPT_VALUE_6, "
				+ " TPEND.PROMPT_VALUE_7,TPEND.PROMPT_VALUE_8,TPEND.PROMPT_VALUE_9,TPEND.PROMPT_VALUE_10,"
				+ " TPEND.PROMPT_VALUE_1_DESC, TPEND.PROMPT_VALUE_2_DESC, "
				+ " TPEND.PROMPT_VALUE_3_DESC, TPEND.PROMPT_VALUE_4_DESC, TPEND.PROMPT_VALUE_5_DESC ,TPEND.PROMPT_VALUE_6_DESC ,"
				+ " TPEND.PROMPT_VALUE_7_DESC,TPEND.PROMPT_VALUE_8_DESC,TPEND.PROMPT_VALUE_9_DESC,TPEND.PROMPT_VALUE_10_DESC,"
				+ " TPEND.EMAIL_TO, TPEND.EMAIL_STATUS, "
				+ " TPEND.EMAIL_SUBJECT, TPEND.EMAIL_BODY,  TPEND.RSB_STATUS_NT, "
				+ " TPEND.RSB_STATUS, TPEND.RECORD_INDICATOR_NT, TPEND.RECORD_INDICATOR ,  "
				+ " T1.NUM_SUBTAB_DESCRIPTION RECORD_INDICATOR_DESC, "
				+ " TPEND. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPEND.MAKER,0) ) MAKER_NAME, "
				+ " TPEND. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPEND.VERIFIER,0) ) VERIFIER_NAME, "
				+ " TPEND.INTERNAL_STATUS, "
				+ " "+getDbFunction("DATEFUNC")+"(TPend.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " 
				+ " "+getDbFunction("DATEFUNC")+"(TPend.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION " 
				//+ " To_Char(TPEND.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') DATE_LAST_MODIFIED, To_Char(TPEND.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS') DATE_CREATION "
				+ " FROM PRD_RS_BURST_ID_PEND TPEND,NUM_SUB_TAB T1 WHERE  TPEND.REPORT_ID = ? AND TPEND.BURST_ID = ? AND TPEND.SEQUENCE_NO = ?"
				+ " AND  T1.NUM_tab = TPEND.RECORD_INDICATOR_NT" + " and T1.NUM_sub_tab = TPEND.RECORD_INDICATOR");
		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = new String(dObj.getReportId());
		objParams[1] = new String(dObj.getBurstId());
		objParams[2] = new String(dObj.getSequence());
		try {
			if (!dObj.isVerificationRequired()) {
				intStatus = 0;
			}
			if (intStatus == 0) {
				logger.info("Executing approved query");
				collTemp = getJdbcTemplate().query(strQueryAppr.toString(), objParams, getQueryResultsMapper());
			} else {
				logger.info("Executing pending query");
				collTemp = getJdbcTemplate().query(strQueryPend.toString(), objParams, getQueryResultsMapper());
			}
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Error: getQueryResults Exception :   ");
			/*if (intStatus == 0)
				logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));
			else
				logger.error(((strQueryPend == null) ? "strQueryPend is Null" : strQueryPend.toString()));

			if (objParams != null)
				for (int i = 0; i < objParams.length; i++)
					logger.error("objParams[" + i + "]" + objParams[i].toString());
*/			return null;
		}
	}

	@Override
	protected int getStatus(BurstFlagVb records) {
		return records.getRsbStatus();
	}

	@Override
	protected void setStatus(BurstFlagVb vObject, int status) {
		vObject.setRsbStatus(status);
	}

	protected int doInsertionAppr(BurstFlagVb vObject) {
		PreparedStatement ps = null;
		int result = 0;
		String query = " INSERT INTO PRD_RS_BURST_ID (REPORT_ID, BURST_ID, BURSTID_DESCRIPTION,SEQUENCE_NO, PROMPT_VALUE_1, PROMPT_VALUE_2, PROMPT_VALUE_3, PROMPT_VALUE_4, PROMPT_VALUE_5, PROMPT_VALUE_6, "
				+ " PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10,"
				+ " PROMPT_VALUE_1_DESC, PROMPT_VALUE_2_DESC, PROMPT_VALUE_3_DESC, PROMPT_VALUE_4_DESC, PROMPT_VALUE_5_DESC,PROMPT_VALUE_6_DESC, "
				+ " PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC, "
				+ " EMAIL_TO, EMAIL_SUBJECT, "
				+ " RSB_STATUS_NT, RSB_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, "
				+ " DATE_LAST_MODIFIED,DATE_CREATION, EMAIL_BODY) Values "
				+ "(?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+", ?)";

		replaceDesc(vObject);
		
		Object[] args = { vObject.getReportId(), vObject.getBurstId().toUpperCase(), vObject.getBurstIdDesc(),
				vObject.getSequence(), vObject.getPromptvalue1(), vObject.getPromptvalue2(),
				vObject.getPromptvalue3(), vObject.getPromptvalue4(), vObject.getPromptvalue5(),
				vObject.getPromptvalue6(), vObject.getPromptvalue7(), vObject.getPromptvalue8(),
				vObject.getPromptvalue9(), vObject.getPromptvalue10(), vObject.getPromptdesc1(),
				vObject.getPromptdesc2(), vObject.getPromptdesc3(), vObject.getPromptdesc4(),
				vObject.getPromptdesc5(), vObject.getPromptdesc6(), vObject.getPromptdesc7(),
				vObject.getPromptdesc8(), vObject.getPromptdesc9(), vObject.getPromptdesc10(), vObject.getEmailto(),
				vObject.getEmailsubject(), vObject.getRsbstatusNt(), vObject.getRsbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(),
				vObject.getVerifier(), vObject.getInternalStatus() };
			try {
				return getJdbcTemplate().update(new PreparedStatementCreator() {
					@Override
					public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {
						int argumentLength = args.length;
						PreparedStatement ps = connection.prepareStatement(query);
						for (int i = 1; i <= argumentLength; i++) {
							ps.setObject(i, args[i - 1]);
						}
						String Emailbody = ValidationUtil.isValid(vObject.getEmailbody())	? vObject.getEmailbody()	: "";
						ps.setCharacterStream(++argumentLength, new StringReader(Emailbody), Emailbody.length());
						if (ValidationUtil.isValid(vObject.getEmailbody())) {
							vObject.setEmailbody(vObject.getEmailbody().replaceAll("\n", "").replaceAll("\r", "").replaceAll("\"", " "));
						}
						return ps;
					}
				});
			} catch (Exception e) {
				e.printStackTrace();
				strErrorDesc = e.getMessage();
			}
			return result;
		}

	protected int doInsertionPend(BurstFlagVb vObject) {
		int result = 0;
		String query = " INSERT INTO PRD_RS_BURST_ID_PEND (REPORT_ID, BURST_ID, BURSTID_DESCRIPTION,SEQUENCE_NO, PROMPT_VALUE_1, PROMPT_VALUE_2, PROMPT_VALUE_3, PROMPT_VALUE_4, PROMPT_VALUE_5, PROMPT_VALUE_6, "
				+ " PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10,"
				+ " PROMPT_VALUE_1_DESC, PROMPT_VALUE_2_DESC, PROMPT_VALUE_3_DESC, PROMPT_VALUE_4_DESC, PROMPT_VALUE_5_DESC,PROMPT_VALUE_6_DESC, "
				+ " PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC, "
				+ " EMAIL_TO, EMAIL_SUBJECT, "
				+ " RSB_STATUS_NT, RSB_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, "
				+ " DATE_LAST_MODIFIED,DATE_CREATION, EMAIL_BODY) Values (?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+", ?)";

		replaceDesc(vObject);
		
		Object[] args = { vObject.getReportId(), vObject.getBurstId().toUpperCase(), vObject.getBurstIdDesc(),
				vObject.getSequence(), vObject.getPromptvalue1(), vObject.getPromptvalue2(),
				vObject.getPromptvalue3(), vObject.getPromptvalue4(), vObject.getPromptvalue5(),
				vObject.getPromptvalue6(), vObject.getPromptvalue7(), vObject.getPromptvalue8(),
				vObject.getPromptvalue9(), vObject.getPromptvalue10(), vObject.getPromptdesc1(),
				vObject.getPromptdesc2(), vObject.getPromptdesc3(), vObject.getPromptdesc4(),
				vObject.getPromptdesc5(), vObject.getPromptdesc6(), vObject.getPromptdesc7(),
				vObject.getPromptdesc8(), vObject.getPromptdesc9(), vObject.getPromptdesc10(), vObject.getEmailto(),
				vObject.getEmailsubject(), vObject.getRsbstatusNt(), vObject.getRsbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(),
				vObject.getVerifier(), vObject.getInternalStatus() };

		try {
			return getJdbcTemplate().update(new PreparedStatementCreator() {
				@Override
				public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {
					int argumentLength = args.length;
					PreparedStatement ps = connection.prepareStatement(query);
					for (int i = 1; i <= argumentLength; i++) {
						ps.setObject(i, args[i - 1]);
					}
					String Emailbody = ValidationUtil.isValid(vObject.getEmailbody())	? vObject.getEmailbody()	: "";
					ps.setCharacterStream(++argumentLength, new StringReader(Emailbody), Emailbody.length());
					if (ValidationUtil.isValid(vObject.getEmailbody())) {
						vObject.setEmailbody(vObject.getEmailbody().replaceAll("\n", "").replaceAll("\r", "").replaceAll("\"", " "));
					}
					return ps;
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
			strErrorDesc = e.getMessage();
		}
		return result;
	}

	protected int doInsertionPendWithDc(BurstFlagVb vObject) {
		PreparedStatement ps = null;
		int result = 0;
		String dateCreation = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			dateCreation = "To_Date(?, 'DD-MM-YYYY HH24:MI:SS')";
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			dateCreation = "CONVERT(datetime, ?, 103)";
		}
		String query = " INSERT INTO PRD_RS_BURST_ID_PEND (REPORT_ID, BURST_ID, BURSTID_DESCRIPTION,SEQUENCE_NO, PROMPT_VALUE_1, PROMPT_VALUE_2, PROMPT_VALUE_3, PROMPT_VALUE_4, PROMPT_VALUE_5, PROMPT_VALUE_6, "
					+ " PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10,"
					+ " PROMPT_VALUE_1_DESC, PROMPT_VALUE_2_DESC, PROMPT_VALUE_3_DESC, PROMPT_VALUE_4_DESC, PROMPT_VALUE_5_DESC,PROMPT_VALUE_6_DESC, "
					+ " PROMPT_VALUE_7_DESC,PROMPT_VALUE_8_DESC,PROMPT_VALUE_9_DESC,PROMPT_VALUE_10_DESC, "
					+ " EMAIL_TO, EMAIL_SUBJECT, "
					+ " RSB_STATUS_NT, RSB_STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, MAKER, VERIFIER, INTERNAL_STATUS, "
					+ " DATE_LAST_MODIFIED,DATE_CREATION, EMAIL_BODY) Values (?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+dateCreation+", ?)";
		replaceDesc(vObject);

		Object[] args = { vObject.getReportId(), vObject.getBurstId().toUpperCase(), vObject.getBurstIdDesc(),
				vObject.getSequence(), vObject.getPromptvalue1(), vObject.getPromptvalue2(),
				vObject.getPromptvalue3(), vObject.getPromptvalue4(), vObject.getPromptvalue5(),
				vObject.getPromptvalue6(), vObject.getPromptvalue7(), vObject.getPromptvalue8(),
				vObject.getPromptvalue9(), vObject.getPromptvalue10(), vObject.getPromptdesc1(),
				vObject.getPromptdesc2(), vObject.getPromptdesc3(), vObject.getPromptdesc4(),
				vObject.getPromptdesc5(), vObject.getPromptdesc6(), vObject.getPromptdesc7(),
				vObject.getPromptdesc8(), vObject.getPromptdesc9(), vObject.getPromptdesc10(), vObject.getEmailto(),
				vObject.getEmailsubject(), vObject.getRsbstatusNt(), vObject.getRsbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(),
				vObject.getVerifier(), vObject.getInternalStatus(), vObject.getDateCreation() };

			try {
				return getJdbcTemplate().update(new PreparedStatementCreator() {
					@Override
					public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {
						int argumentLength = args.length;
						PreparedStatement ps = connection.prepareStatement(query);
						for (int i = 1; i <= argumentLength; i++) {
							ps.setObject(i, args[i - 1]);
						}
						String Emailbody = ValidationUtil.isValid(vObject.getEmailbody())	? vObject.getEmailbody()	: "";
						ps.setCharacterStream(++argumentLength, new StringReader(Emailbody), Emailbody.length());
						if (ValidationUtil.isValid(vObject.getEmailbody())) {
							vObject.setEmailbody(vObject.getEmailbody().replaceAll("\n", "").replaceAll("\r", "").replaceAll("\"", " "));
						}
						return ps;
					}
				});
			} catch (Exception e) {
				e.printStackTrace();
				strErrorDesc = e.getMessage();
			}
			return result;
		}

	protected int doUpdateAppr(BurstFlagVb vObject) {
		String query = " UPDATE PRD_RS_BURST_ID SET  EMAIL_BODY = ?,PROMPT_VALUE_1 =?, PROMPT_VALUE_2 = ?, PROMPT_VALUE_3 =?, PROMPT_VALUE_4 =?,	PROMPT_VALUE_5 = ?, "
				+ " PROMPT_VALUE_6 =?, PROMPT_VALUE_7 =?, PROMPT_VALUE_8 =?, PROMPT_VALUE_9 =?, PROMPT_VALUE_10 =?, "
				+ " PROMPT_VALUE_1_DESC = ?, PROMPT_VALUE_2_DESC = ?, PROMPT_VALUE_3_DESC = ?, PROMPT_VALUE_4_DESC = ?, PROMPT_VALUE_5_DESC = ?,"
				+ " PROMPT_VALUE_6_DESC =?, PROMPT_VALUE_7_DESC = ?, PROMPT_VALUE_8_DESC = ?, PROMPT_VALUE_9_DESC = ?, PROMPT_VALUE_10_DESC = ?, "
				+ " EMAIL_TO = ?, EMAIL_SUBJECT =? ,RSB_STATUS_NT =?, RSB_STATUS = ?, "
				+ " RECORD_INDICATOR_NT =?, RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ? ,INTERNAL_STATUS = ?, DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+"  "
				+ " WHERE REPORT_ID = ? AND BURST_ID = ? AND SEQUENCE_NO = ? ";

		replaceDesc(vObject);
		
		Object[] args = { vObject.getPromptvalue1(), vObject.getPromptvalue2(), vObject.getPromptvalue3(),
				vObject.getPromptvalue4(), vObject.getPromptvalue5(), vObject.getPromptvalue6(),
				vObject.getPromptvalue7(), vObject.getPromptvalue8(), vObject.getPromptvalue9(),
				vObject.getPromptvalue10(), vObject.getPromptdesc1(), vObject.getPromptdesc2(),
				vObject.getPromptdesc3(), vObject.getPromptdesc4(), vObject.getPromptdesc5(), vObject.getPromptdesc6(),
				vObject.getPromptdesc7(), vObject.getPromptdesc8(), vObject.getPromptdesc9(), vObject.getPromptdesc10(),
				vObject.getEmailto(), vObject.getEmailsubject(), vObject.getRsbstatusNt(), vObject.getRsbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(), vObject.getVerifier(),
				vObject.getInternalStatus(), vObject.getReportId(), vObject.getBurstId().toUpperCase(),
				vObject.getSequence() };
		int result = 0;
		try {

			result = getJdbcTemplate().update(new PreparedStatementCreator() {
				@Override
				public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {
					PreparedStatement ps = connection.prepareStatement(query);
					int psIndex = 0;
					String clobData = ValidationUtil.isValid(vObject.getEmailbody()) ? vObject.getEmailbody() : "";
					ps.setCharacterStream(++psIndex, new StringReader(clobData), clobData.length());
					for (int i = 1; i <= args.length; i++) {
						ps.setObject(++psIndex, args[i - 1]);
					}
					return ps;
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
			strErrorDesc = e.getMessage();
			logger.error("Error in update: " + e.getMessage());
		}
		return result;
	}

	@Override
	protected int doUpdatePend(BurstFlagVb vObject) {
		String query = " UPDATE PRD_RS_BURST_ID_PEND SET  EMAIL_BODY = ?,PROMPT_VALUE_1 =?, PROMPT_VALUE_2 = ?, PROMPT_VALUE_3 =?, PROMPT_VALUE_4 =?,	PROMPT_VALUE_5 = ?, "
				+ " PROMPT_VALUE_6 =?, PROMPT_VALUE_7 =?, PROMPT_VALUE_8 =?, PROMPT_VALUE_9 =?, PROMPT_VALUE_10 =?, "
				+ " PROMPT_VALUE_1_DESC = ?, PROMPT_VALUE_2_DESC = ?, PROMPT_VALUE_3_DESC = ?, PROMPT_VALUE_4_DESC = ?, PROMPT_VALUE_5_DESC = ?,"
				+ " PROMPT_VALUE_6_DESC =?, PROMPT_VALUE_7_DESC = ?, PROMPT_VALUE_8_DESC = ?, PROMPT_VALUE_9_DESC = ?, PROMPT_VALUE_10_DESC = ?, "
				+ " EMAIL_TO = ?, EMAIL_SUBJECT =? ,RSB_STATUS_NT =?, RSB_STATUS = ?, "
				+ " RECORD_INDICATOR_NT =?, RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ? ,INTERNAL_STATUS = ?, DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+"  "
				+ " WHERE REPORT_ID = ? AND BURST_ID = ?  AND SEQUENCE_NO = ? ";

		replaceDesc(vObject);
		
		Object[] args = { vObject.getPromptvalue1(), vObject.getPromptvalue2(), vObject.getPromptvalue3(),
				vObject.getPromptvalue4(), vObject.getPromptvalue5(), vObject.getPromptvalue6(),
				vObject.getPromptvalue7(), vObject.getPromptvalue8(), vObject.getPromptvalue9(),
				vObject.getPromptvalue10(), vObject.getPromptdesc1(), vObject.getPromptdesc2(),
				vObject.getPromptdesc3(), vObject.getPromptdesc4(), vObject.getPromptdesc5(), vObject.getPromptdesc6(),
				vObject.getPromptdesc7(), vObject.getPromptdesc8(), vObject.getPromptdesc9(), vObject.getPromptdesc10(),
				vObject.getEmailto(), vObject.getEmailsubject(), vObject.getRsbstatusNt(), vObject.getRsbStatus(),
				vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), vObject.getMaker(), vObject.getVerifier(),
				vObject.getInternalStatus(), vObject.getReportId(), vObject.getBurstId().toUpperCase(),
				vObject.getSequence() };
		int result = 0;
		try {

			result = getJdbcTemplate().update(new PreparedStatementCreator() {
				@Override
				public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {
					PreparedStatement ps = connection.prepareStatement(query);
					int psIndex = 0;
					String clobData = ValidationUtil.isValid(vObject.getEmailbody()) ? vObject.getEmailbody() : "";
					ps.setCharacterStream(++psIndex, new StringReader(clobData), clobData.length());
					for (int i = 1; i <= args.length; i++) {
						ps.setObject(++psIndex, args[i - 1]);
					}
					return ps;
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
			strErrorDesc = e.getMessage();
			logger.error("Error in update: " + e.getMessage());
		}
		return result;

	}

	@Override
	protected int doDeleteAppr(BurstFlagVb vObject) {
		String query = "Delete From PRD_RS_BURST_ID Where REPORT_ID = ? AND BURST_ID = ? AND SEQUENCE_NO = ? ";
		Object[] args = { vObject.getReportId(), vObject.getBurstId().toUpperCase(), vObject.getSequence() };
		return getJdbcTemplate().update(query, args);
	}

	@Override
	protected int deletePendingRecord(BurstFlagVb vObject) {
		String query = "Delete From PRD_RS_BURST_ID_PEND Where REPORT_ID = ? AND BURST_ID = ?  AND SEQUENCE_NO = ? ";
		Object[] args = { vObject.getReportId(), vObject.getBurstId().toUpperCase(),vObject.getSequence() };
		return getJdbcTemplate().update(query, args);
	}

	protected String frameErrorMessage(BurstFlagVb vObject, String strOperation) {
		// specify all the key fields and their values first
		String strErrMsg = new String("");
		try {
			strErrMsg = strErrMsg + "REPORT_ID:" + vObject.getReportId();
			strErrMsg = strErrMsg + "BURST_ID:" + vObject.getBurstId().toUpperCase().toUpperCase();
			strErrMsg = strErrMsg + "SEQUENCE_NO:" + vObject.getSequence();
			// Now concatenate the error message that has been sent
			if ("Approve".equalsIgnoreCase(strOperation))
				strErrMsg = strErrMsg + " failed during approve Operation. Bulk Approval aborted !!";
			else
				strErrMsg = strErrMsg + " failed during reject Operation. Bulk Rejection aborted !!";
		} catch (Exception ex) {
			strErrorDesc = ex.getMessage();
			strErrMsg = strErrMsg + strErrorDesc;
			logger.error(strErrMsg, ex);
		}
		// Return back the error message string
		return strErrMsg;
	}

	public List<BurstFlagVb> getQueryResultsForReview(BurstFlagVb dObj, int intStatus) {
		List<BurstFlagVb> collTemp = null;
		final int intKeyFieldsCount = 3;
		String strQueryAppr = new String("SELECT TAppr.REPORT_ID, TAppr.BURST_ID ,TAppr.BURSTID_DESCRIPTION ,TAppr.SEQUENCE_NO, TAppr.PROMPT_VALUE_1, TAppr.PROMPT_VALUE_2, "
						+ " TAppr.PROMPT_VALUE_3, TAppr.PROMPT_VALUE_4, TAppr.PROMPT_VALUE_5, TAppr.PROMPT_VALUE_6, "
						+ " TAppr.PROMPT_VALUE_7,TAppr.PROMPT_VALUE_8,TAppr.PROMPT_VALUE_9,TAppr.PROMPT_VALUE_10,"
						+ " TAppr.PROMPT_VALUE_1_DESC, TAppr.PROMPT_VALUE_2_DESC, "
						+ " TAppr.PROMPT_VALUE_3_DESC, TAppr.PROMPT_VALUE_4_DESC, TAppr.PROMPT_VALUE_5_DESC ,TAppr.PROMPT_VALUE_6_DESC ,"
						+ " TAppr.PROMPT_VALUE_7_DESC,TAppr.PROMPT_VALUE_8_DESC,TAppr.PROMPT_VALUE_9_DESC,TAppr.PROMPT_VALUE_10_DESC,"
						+ " TAppr.EMAIL_TO, TAppr.EMAIL_STATUS, "
						+ " TAppr.EMAIL_SUBJECT, TAppr.EMAIL_BODY, TAppr.RSB_STATUS_NT, "
						+ " TAppr.RSB_STATUS, (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TAPPR.RSB_STATUS_NT AND T1.NUM_SUB_TAB  = TAPPR.RSB_STATUS) RSB_STATUS_DESC,"
						+ " TAppr.RECORD_INDICATOR_NT, TAppr.RECORD_INDICATOR ,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TAPPR.RECORD_INDICATOR_NT AND T1.NUM_SUB_TAB  = TAPPR.RSB_STATUS) RECORD_INDICATOR_DESC, "
						+ " TAppr.INTERNAL_STATUS, "
						+ " TAppr. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME, "
						+ " TAppr. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME, "
						//+ " To_Char(TAppr.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') DATE_LAST_MODIFIED, To_Char(TAppr.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS') DATE_CREATION "
						+ " "+getDbFunction("DATEFUNC")+"(TAppr.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " 
						+ " "+getDbFunction("DATEFUNC")+"(TAppr.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION "
						+ " FROM PRD_RS_BURST_ID TAppr WHERE TAppr.REPORT_ID = ? AND TAppr.BURST_ID = ? AND TAppr.SEQUENCE_NO = ? ");

		String strQueryPend = new String("SELECT TPend.REPORT_ID, TPend.BURST_ID ,TPend.BURSTID_DESCRIPTION ,TPend.SEQUENCE_NO, TPend.PROMPT_VALUE_1, TPend.PROMPT_VALUE_2, "
						+ " TPend.PROMPT_VALUE_3, TPend.PROMPT_VALUE_4, TPend.PROMPT_VALUE_5, TPend.PROMPT_VALUE_6, "
						+ " TPend.PROMPT_VALUE_7,TPend.PROMPT_VALUE_8,TPend.PROMPT_VALUE_9,TPend.PROMPT_VALUE_10,"
						+ " TPend.PROMPT_VALUE_1_DESC, TPend.PROMPT_VALUE_2_DESC, "
						+ " TPend.PROMPT_VALUE_3_DESC, TPend.PROMPT_VALUE_4_DESC, TPend.PROMPT_VALUE_5_DESC ,TPend.PROMPT_VALUE_6_DESC ,"
						+ " TPend.PROMPT_VALUE_7_DESC,TPend.PROMPT_VALUE_8_DESC,TPend.PROMPT_VALUE_9_DESC,TPend.PROMPT_VALUE_10_DESC,"
						+ " TPend.EMAIL_TO, TPend.EMAIL_STATUS, "
						+ " TPend.EMAIL_SUBJECT, TPend.EMAIL_BODY, TPend.RSB_STATUS_NT, "
						+ " TPend.RSB_STATUS, (SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TPend.RSB_STATUS_NT AND T1.NUM_SUB_TAB  = TPend.RSB_STATUS) RSB_STATUS_DESC,"
						+ " TPend.RECORD_INDICATOR_NT, TPend.RECORD_INDICATOR ,(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB T1 WHERE T1.NUM_TAB = TPend.RECORD_INDICATOR_NT AND T1.NUM_SUB_TAB  = TPend.RSB_STATUS) RECORD_INDICATOR_DESC, "
						+ " TPend.INTERNAL_STATUS, "
						+ " TPend. MAKER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.MAKER,0) ) MAKER_NAME, "
						+ " TPend. VERIFIER,(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.VERIFIER,0) ) VERIFIER_NAME, "
						//+ " To_Char(TPend.DATE_LAST_MODIFIED,'DD-MM-YYYY HH24:MI:SS') DATE_LAST_MODIFIED, To_Char(TPend.DATE_CREATION,'DD-MM-YYYY HH24:MI:SS') DATE_CREATION "
						+ " "+getDbFunction("DATEFUNC")+"(TPend.DATE_LAST_MODIFIED, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_LAST_MODIFIED, " 
						+ " "+getDbFunction("DATEFUNC")+"(TPend.DATE_CREATION, 'dd-MM-yyyy "+getDbFunction("TIME")+"') DATE_CREATION "
						+ " FROM PRD_RS_BURST_ID_PEND TPend WHERE TPend.REPORT_ID = ? AND TPend.BURST_ID = ? AND TPend.SEQUENCE_NO = ? ");

		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = new String(dObj.getReportId());
		objParams[1] = new String(dObj.getBurstId());
		objParams[2] = new String(dObj.getSequence());

		try {
			if (!dObj.isVerificationRequired()) {
				intStatus = 0;
			}
			if (intStatus == 0) {
				logger.info("Executing approved query");
				collTemp = getJdbcTemplate().query(strQueryAppr.toString(), objParams, getMapper());
			} else {
				logger.info("Executing pending query");
				collTemp = getJdbcTemplate().query(strQueryPend.toString(), objParams, getMapper());
			}
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Error: getQueryResults Exception :   ");
			/*if (intStatus == 0)
				logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));
			else
				logger.error(((strQueryPend == null) ? "strQueryPend is Null" : strQueryPend.toString()));

			if (objParams != null)
				for (int i = 0; i < objParams.length; i++)
					logger.error("objParams[" + i + "]" + objParams[i].toString());*/
			return null;
		}
	}

	@Override
	protected List<BurstFlagVb> selectApprovedRecord(BurstFlagVb vObject) {
		return getQueryResultsForReview(vObject, Constants.STATUS_ZERO);
	}

	@Override
	protected List<BurstFlagVb> doSelectPendingRecord(BurstFlagVb vObject) {
		return getQueryResultsForReview(vObject, Constants.STATUS_PENDING);
	}

	protected String getAuditString(BurstFlagVb vObject) {
		final String auditDelimiter = vObject.getAuditDelimiter();
		final String auditDelimiterColVal = vObject.getAuditDelimiterColVal();
		StringBuffer strAudit = new StringBuffer("");

		if (ValidationUtil.isValid(vObject.getReportId()))
			strAudit.append("REPORT_ID" + auditDelimiterColVal + vObject.getReportId().trim());
		else
			strAudit.append("REPORT_ID" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getBurstId()))
			strAudit.append("BURST_ID" + auditDelimiterColVal + vObject.getBurstId().trim());
		else
			strAudit.append("BURST_ID" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getBurstId()))
			strAudit.append("BURST_ID" + auditDelimiterColVal + vObject.getBurstId().trim());
		else
			strAudit.append("BURST_ID" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getSequence()))
			strAudit.append("SEQUENCE_NO" + auditDelimiterColVal + vObject.getSequence().trim());
		else
			strAudit.append("SEQUENCE_NO" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue1()))
			strAudit.append("PROMPT_VALUE_1" + auditDelimiterColVal + vObject.getPromptvalue1().trim());
		else
			strAudit.append("PROMPT_VALUE_1" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue2()))
			strAudit.append("PROMPT_VALUE_2" + auditDelimiterColVal + vObject.getPromptvalue2().trim());
		else
			strAudit.append("PROMPT_VALUE_2" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue3()))
			strAudit.append("PROMPT_VALUE_3" + auditDelimiterColVal + vObject.getPromptvalue3().trim());
		else
			strAudit.append("PROMPT_VALUE_3" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue4()))
			strAudit.append("PROMPT_VALUE_4" + auditDelimiterColVal + vObject.getPromptvalue4().trim());
		else
			strAudit.append("PROMPT_VALUE_4" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue5()))
			strAudit.append("PROMPT_VALUE_5" + auditDelimiterColVal + vObject.getPromptvalue5().trim());
		else
			strAudit.append("PROMPT_VALUE_5" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptvalue6()))
			strAudit.append("PROMPT_VALUE_6" + auditDelimiterColVal + vObject.getPromptvalue6().trim());
		else
			strAudit.append("PROMPT_VALUE_6" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptvalue7()))
			strAudit.append("PROMPT_VALUE_7" + auditDelimiterColVal + vObject.getPromptvalue7().trim());
		else
			strAudit.append("PROMPT_VALUE_7" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptvalue8()))
			strAudit.append("PROMPT_VALUE_8" + auditDelimiterColVal + vObject.getPromptvalue8().trim());
		else
			strAudit.append("PROMPT_VALUE_8" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptvalue8()))
			strAudit.append("PROMPT_VALUE_8" + auditDelimiterColVal + vObject.getPromptvalue8().trim());
		else
			strAudit.append("PROMPT_VALUE_8" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptvalue9()))
			strAudit.append("PROMPT_VALUE_9" + auditDelimiterColVal + vObject.getPromptvalue9().trim());
		else
			strAudit.append("PROMPT_VALUE_9" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptvalue10()))
			strAudit.append("PROMPT_VALUE_10" + auditDelimiterColVal + vObject.getPromptvalue10().trim());
		else
			strAudit.append("PROMPT_VALUE_10" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc1()))
			strAudit.append("PROMPT_VALUE_1_DESC" + auditDelimiterColVal + vObject.getPromptdesc1().trim());
		else
			strAudit.append("PROMPT_VALUE_1_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc2()))
			strAudit.append("PROMPT_VALUE_2_DESC" + auditDelimiterColVal + vObject.getPromptdesc2().trim());
		else
			strAudit.append("PROMPT_VALUE_2_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc3()))
			strAudit.append("PROMPT_VALUE_3_DESC" + auditDelimiterColVal + vObject.getPromptdesc3().trim());
		else
			strAudit.append("PROMPT_VALUE_3_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc4()))
			strAudit.append("PROMPT_VALUE_4_DESC" + auditDelimiterColVal + vObject.getPromptdesc4().trim());
		else
			strAudit.append("PROMPT_VALUE_4_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc5()))
			strAudit.append("PROMPT_VALUE_5_DESC" + auditDelimiterColVal + vObject.getPromptdesc5().trim());
		else
			strAudit.append("PROMPT_VALUE_5_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getPromptdesc6()))
			strAudit.append("PROMPT_VALUE_6_DESC" + auditDelimiterColVal + vObject.getPromptdesc6().trim());
		else
			strAudit.append("PROMPT_VALUE_6_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptdesc7()))
			strAudit.append("PROMPT_VALUE_7_DESC" + auditDelimiterColVal + vObject.getPromptdesc7().trim());
		else
			strAudit.append("PROMPT_VALUE_7_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptdesc8()))
			strAudit.append("PROMPT_VALUE_8_DESC" + auditDelimiterColVal + vObject.getPromptdesc8().trim());
		else
			strAudit.append("PROMPT_VALUE_8_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptdesc9()))
			strAudit.append("PROMPT_VALUE_9_DESC" + auditDelimiterColVal + vObject.getPromptdesc9().trim());
		else
			strAudit.append("PROMPT_VALUE_9_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		
		if (ValidationUtil.isValid(vObject.getPromptdesc10()))
			strAudit.append("PROMPT_VALUE_10_DESC" + auditDelimiterColVal + vObject.getPromptdesc10().trim());
		else
			strAudit.append("PROMPT_VALUE_10_DESC" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getEmailto()))
			strAudit.append("EMAIL_TO" + auditDelimiterColVal + vObject.getEmailto().trim());
		else
			strAudit.append("EMAIL_TO" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getEmailsubject()))
			strAudit.append("EMAIL_SUBJECT" + auditDelimiterColVal + vObject.getEmailsubject().trim());
		else
			strAudit.append("EMAIL_SUBJECT" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getEmailbody()))
			strAudit.append("EMAIL_BODY" + auditDelimiterColVal + vObject.getEmailbody().trim());
		else
			strAudit.append("EMAIL_BODY" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		strAudit.append("RSB_STATUS_NT" + auditDelimiterColVal + vObject.getRsbstatusNt());
		strAudit.append(auditDelimiter);

		strAudit.append("RSB_STATUS" + auditDelimiterColVal + vObject.getRsbStatus());
		strAudit.append(auditDelimiter);

		strAudit.append("RECORD_INDICATOR_NT" + auditDelimiterColVal + vObject.getRecordIndicatorNt());
		strAudit.append(auditDelimiter);

		if (vObject.getRecordIndicator() == -1) {
			vObject.setRecordIndicator(0);
		}
		strAudit.append("RECORD_INDICATOR" + auditDelimiterColVal + vObject.getRecordIndicator());
		strAudit.append(auditDelimiter);

		strAudit.append("MAKER" + auditDelimiterColVal + vObject.getMaker());
		strAudit.append(auditDelimiter);

		strAudit.append("VERIFIER" + auditDelimiterColVal + vObject.getVerifier());
		strAudit.append(auditDelimiter);

		strAudit.append("INTERNAL_STATUS" + auditDelimiterColVal + vObject.getInternalStatus());
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getDateLastModified()))
			strAudit.append("DATE_LAST_MODIFIED" + auditDelimiterColVal + vObject.getDateLastModified().trim());
		else
			strAudit.append("DATE_LAST_MODIFIED" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);

		if (ValidationUtil.isValid(vObject.getDateCreation()))
			strAudit.append("DATE_CREATION" + auditDelimiterColVal + vObject.getDateCreation().trim());
		else
			strAudit.append("DATE_CREATION" + auditDelimiterColVal + "NULL");
		strAudit.append(auditDelimiter);
		return strAudit.toString();
	}

	public List<AlphaSubTabVb> getBurstReportIdLst() throws DataAccessException {
		String sql = "select DISTINCT REPORT_ID,(SELECT REPORT_TITLE FROM PRD_REPORT_MASTER T1 WHERE RS.REPORT_ID = T1.REPORT_ID) REPORT_DESCRIPTION from( "
				+ " SELECT  REPORT_ID FROM PRD_RS_BURST_ID  WHERE RSB_STATUS = 0  UNION ALL  "
				+ " SELECT REPORT_ID FROM PRD_RS_BURST_ID_PEND  WHERE RSB_STATUS = 0  )  RS ";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObject = new AlphaSubTabVb();
				vObject.setAlphaSubTab(rs.getString("REPORT_ID"));
				vObject.setDescription(rs.getString("REPORT_ID") + " - " + rs.getString("REPORT_DESCRIPTION"));
				return vObject;
			}
		};
		List<AlphaSubTabVb> reportIdLst = getJdbcTemplate().query(sql, mapper);
		return reportIdLst;
	}

	public List<AlphaSubTabVb> getBurstIdLst(String reportId) {
		String sql = "";
		try {
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				sql = " Select DISTINCT BURST_ID ALPHA_TAB,BURST_ID||' - '||BURSTID_DESCRIPTION ALPHA_TAB_DESCRIPTION from "
					+ " ( Select BURST_ID,BURSTID_DESCRIPTION from PRD_RS_BURST_ID where RSB_STATUS = 0  AND REPORT_ID = ? "
					+ " UNION ALL "
					+ " Select BURST_ID,BURSTID_DESCRIPTION from PRD_RS_BURST_ID_PEND where RSB_STATUS = 0  AND REPORT_ID = ? ) RS ";
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				sql = " Select DISTINCT BURST_ID ALPHA_TAB,BURST_ID+' - '+BURSTID_DESCRIPTION ALPHA_TAB_DESCRIPTION from "
					+ " ( Select BURST_ID,BURSTID_DESCRIPTION from PRD_RS_BURST_ID where RSB_STATUS = 0  AND REPORT_ID = ? "
					+ " UNION ALL "
					+ " Select BURST_ID,BURSTID_DESCRIPTION from PRD_RS_BURST_ID_PEND where RSB_STATUS = 0  AND REPORT_ID = ? ) RS ";
			}
			Object args[] = {reportId,reportId};
			return getJdbcTemplate().query(sql,args, getAlpSubTabMapper());
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error in getting Burst Id");
			return null;
		}
	}

	protected RowMapper getAlpSubTabMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb alphaSubTabVb = new AlphaSubTabVb();
				alphaSubTabVb.setAlphaSubTab(rs.getString("ALPHA_TAB"));
				alphaSubTabVb.setDescription(rs.getString("ALPHA_TAB_DESCRIPTION"));
				return alphaSubTabVb;
			}
		};
		return mapper;
	}

	public List<AlphaSubTabVb> getMasterReportIdLst() {
		String sql = "";
		try {
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				sql = " Select REPORT_ID ALPHA_TAB,REPORT_ID||' - '||REPORT_TITLE ALPHA_TAB_DESCRIPTION,SCHEDULE_FILTER from PRD_REPORT_MASTER where STATUS = 0";
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				sql = " Select REPORT_ID ALPHA_TAB,REPORT_ID+' - '+REPORT_TITLE ALPHA_TAB_DESCRIPTION,SCHEDULE_FILTER from PRD_REPORT_MASTER where STATUS = 0";
			}
			return getJdbcTemplate().query(sql, getMasterReportIdLstMapper());
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("error");
			return null;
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

	public int generateSeqNo(BurstFlagVb vObject) {
		int seqNo = 1;
		String sql = "";
		
		try {
			sql = " SELECT "+getDbFunction("NVL")+"(MAX(SEQUENCE_NO),0)+1 SEQ_NO FROM (SELECT SEQUENCE_NO FROM PRD_RS_BURST_ID "
					+ " WHERE REPORT_ID = ? and BURST_ID = ?  UNION ALL "
					+ " SELECT SEQUENCE_NO FROM PRD_RS_BURST_ID_PEND WHERE REPORT_ID = ? and BURST_ID = ?) T1  ";
			Object args[] = {vObject.getReportId(),vObject.getBurstId(),vObject.getReportId(),vObject.getBurstId()};
			seqNo = getJdbcTemplate().queryForObject(sql,args, Integer.class);
			return seqNo;
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error while generating Sequence No for the Report Id" + vObject.getReportId());
			return 0;
		}
	}
	public String getBurstDescription(BurstFlagVb vObject) {
		String burstDesc = "";
		try {
			String sql = " SELECT DISTINCT BURSTID_DESCRIPTION FROM ( " +
				" SELECT BURSTID_DESCRIPTION FROM PRD_RS_BURST_ID "+
                " WHERE REPORT_ID = ? and BURST_ID = ?  UNION ALL "+ 
                " SELECT BURSTID_DESCRIPTION FROM PRD_RS_BURST_ID_PEND WHERE REPORT_ID = ? and BURST_ID = ?)  t1 ";
			Object args[] = {vObject.getReportId(),vObject.getBurstId(),vObject.getReportId(),vObject.getBurstId()};
			burstDesc = getJdbcTemplate().queryForObject(sql,args, String.class);
			return burstDesc;
		}catch(Exception e) {
			//e.printStackTrace();
			return "";
		}
	}
	protected List<BurstFlagVb> getQueryPopupResults(BurstFlagVb dObj,StringBuffer pendingQuery, StringBuffer approveQuery, 
			String whereNotExistsQuery,	String orderBy, Vector<Object> params, RowMapper rowMapper){
		Object objParams[]=null;
		int Ctr = 0;
		int Ctr2 = 0;
		List<BurstFlagVb> result;
		// Now the params are ready with the values.Create an object array and insert the values into it
		if(dObj.isVerificationRequired() && dObj.getRecordIndicator() != 0){
			objParams = new Object[params.size()*2];
		}else{
			objParams = new Object[params.size()];
		}

		for(Ctr=0; Ctr < params.size(); Ctr++)
			objParams[Ctr] = params.elementAt(Ctr);
		
		//pendingQuery.append(orderBy);
		
		Paginationhelper<BurstFlagVb> paginationhelper = new Paginationhelper<BurstFlagVb>(); 
		if(dObj.isVerificationRequired() && dObj.getRecordIndicator() != 0){
			//Same set of parameters are needed for the Pending table query too
			//So add another set of similar values to the objects array
			for(Ctr2=0 ; Ctr2 < params.size(); Ctr2++, Ctr++)
				objParams[Ctr] = params.elementAt(Ctr2);
			if(whereNotExistsQuery != null && !whereNotExistsQuery.isEmpty() && approveQuery != null)
				CommonUtils.addToQuery(whereNotExistsQuery, approveQuery);
			String query = "";
			if(approveQuery == null || pendingQuery == null){
				if(approveQuery == null){
					query = pendingQuery.toString();
				}else{
					query = approveQuery.toString();
				}
				//query = ValidationUtil.convertQuery(query, orderBy);
			}else{
				query = approveQuery.toString() + " Union All " + pendingQuery.toString();
				//query = ValidationUtil.convertQuery(approveQuery.toString(), orderBy) + " Union " + ValidationUtil.convertQuery(pendingQuery.toString(), orderBy);
			}
			query = ValidationUtil.convertQuery(query, orderBy);
			if(dObj.getTotalRows()  <= 0){
				result = paginationhelper.fetchPage(getJdbcTemplate(), query, 
						objParams, dObj.getCurrentPage(), dObj.getMaxRecords(), rowMapper == null ? getMapper(): rowMapper);
				dObj.setTotalRows(paginationhelper.getTotalRows());
			}else{
				result = paginationhelper.fetchPage(getJdbcTemplate(), query, 
						objParams, dObj.getCurrentPage(), dObj.getMaxRecords(), dObj.getTotalRows(), rowMapper == null ? getMapper(): rowMapper); 
			}
		}else{
			if(dObj.getTotalRows()  <= 0){
				result = paginationhelper.fetchPage(getJdbcTemplate(), ValidationUtil.convertQuery(approveQuery.toString(), orderBy), 
						objParams, dObj.getCurrentPage(), dObj.getMaxRecords(), rowMapper == null ? getMapper(): rowMapper);
				dObj.setTotalRows(paginationhelper.getTotalRows());
			}else{
				result = paginationhelper.fetchPage(getJdbcTemplate(), ValidationUtil.convertQuery(approveQuery.toString(), orderBy), 
						objParams, dObj.getCurrentPage(), dObj.getMaxRecords(), dObj.getTotalRows(), rowMapper == null ? getMapper(): rowMapper); 
			}
		}
		return result;
	}

	public BurstFlagVb replaceDesc(BurstFlagVb vObject) {
		String[] arr;
		if (ValidationUtil.isValid(vObject.getPromptdesc1())) {
			arr = vObject.getPromptdesc1().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc1(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc2())) {
			arr = vObject.getPromptdesc2().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc2(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc3())) {
			arr = vObject.getPromptdesc3().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc3(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc4())) {
			arr = vObject.getPromptdesc4().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc4(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc5())) {
			arr = vObject.getPromptdesc5().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc5(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc6())) {
			arr = vObject.getPromptdesc6().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc6(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc7())) {
			arr = vObject.getPromptdesc7().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc7(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc8())) {
			arr = vObject.getPromptdesc8().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc8(arr[0] + ",+" + (arr.length - 1));
		}
		if (ValidationUtil.isValid(vObject.getPromptdesc9())) {
			arr = vObject.getPromptdesc9().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc9(arr[0] + ",+" + (arr.length - 1));

		}
		if (ValidationUtil.isValid(vObject.getPromptdesc10())) {
			arr = vObject.getPromptdesc10().split(",");
			if (arr.length > 1)
				vObject.setPromptdesc10(arr[0] + ",+" + (arr.length - 1));
		}
		return vObject;

	}
}
