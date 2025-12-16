package com.vision.dao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;
import org.springframework.web.context.ServletContextAware;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.exception.ExceptionCodeHandler;
import com.vision.util.ChartUtils;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.Paginationhelper;
import com.vision.util.ValidationUtil;
import com.vision.vb.CbWordDocumentStgVb;
import com.vision.vb.ChartResultVb;
import com.vision.vb.ColumnHeadersVb;
import com.vision.vb.ColumnHeadersWordVb;
import com.vision.vb.CommonApiModel;
import com.vision.vb.HashVariablesVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.PrdSsbiChartAttributesVb;
import com.vision.vb.PrdSsbiConditionalFormatVb;
import com.vision.vb.PrdSsbiFormulaConfigVb;
import com.vision.vb.PromptTreeVb;
import com.vision.vb.RCReportFieldsVb;
import com.vision.vb.ReportFilterVb;
import com.vision.vb.ReportStgVb;
import com.vision.vb.ReportUserDefVb;
import com.vision.vb.ReportsVb;
import com.vision.vb.SingletonResultVb;
import com.vision.vb.SingletonTileVb;
import com.vision.vb.VisionUsersVb;

import jakarta.servlet.ServletContext;

@Component
public class ReportsDao extends AbstractDao<ReportsVb> implements ServletContextAware {
	private ServletContext servletContext;
	public void setServletContext(ServletContext arg0) {
		servletContext = arg0;
	}
	@Value("${app.productName}")
	private String productName;
	@Autowired
	CommonDao commonDao;
	@Autowired
	ChartUtils chartUtils;
	@Autowired
	CommonApiDao commonApiDao;
	@Value("${app.databaseType}")
	private String databaseType;
	
	@Value("${app.clientName}")
	private String clientName;
	
	private String reportUnusedColumns="";
	private String reportcolTypes = "";
	
	String themeXml =  "<TABLE-WIDTH>97</TABLE-WIDTH>								"
			+ "<TITLE-COLOR>1e9b6e</TITLE-COLOR>                           "
			+ "<HEAD>                                                      "
			+ "    <FONT-COLOR>3c4043</FONT-COLOR>                         "
			+ "    <FONT-SIZE>13</FONT-SIZE>                               "
			+ "    <FONT-WEIGHT>500</FONT-WEIGHT>                          "
			+ "    <FONT-STYLE>NORMAL</FONT-STYLE>                         "
			+ "    <BG-COLOR>FFFFFF</BG-COLOR>                             "
			+ "    <TABLE-BORDER-ENABLE>N</TABLE-BORDER-ENABLE>            "
			+ "    <TABLE-BORDER-COLOR></TABLE-BORDER-COLOR>               "
			+ "	<TABLE-BORDER-PIXEL></TABLE-BORDER-PIXEL>                  "
			+ "    <HEADER-BORDER-ENABLE>N</HEADER-BORDER-ENABLE>          "
			+ "    <HEADER-BORDER-COLOR></HEADER-BORDER-COLOR>             "
			+ "    <LINE-HEIGHT>24</LINE-HEIGHT>                           "
			+ "</HEAD>                                                     "
			+ "<BODY>                                                      "
			+ "    <FONT-COLOR>616161</FONT-COLOR>                         "
			+ "    <FONT-SIZE>13</FONT-SIZE>                               "
			+ "    <FONT-WEIGHT>NORMAL</FONT-WEIGHT>                       "
			+ "    <FONT-STYLE>NORMAL</FONT-STYLE>                         "
			+ "    <SUBTOTAL-FONT-COLOR>3c4044</SUBTOTAL-FONT-COLOR>       "
			+ "    <ROW-ALT>N</ROW-ALT>                                    "
			+ "    <ROW-BG-COLOR>FFFFFF</ROW-BG-COLOR>                     "
			+ "    <COL-ALT>N</COL-ALT>                                    "
			+ "    <COLUMN-BORDER-ENABLE>N</COLUMN-BORDER-ENABLE>          "
			+ "    <COLUMN-BORDER-COLOR></COLUMN-BORDER-COLOR>             "
			+ "    <ROW-BORDER-ENABLE>Y</ROW-BORDER-ENABLE>                "
			+ "    <ROW-BORDER-COLOR>E9E9E9</ROW-BORDER-COLOR>             "
			+ "    <ROW-BORDER-STYLE>solid</ROW-BORDER-STYLE>              "
			+ "    <LINE-HEIGHT>24</LINE-HEIGHT>                           "
			+ "</BODY>                                                     ";
	
	public List<ReportFilterVb> getReportFilterDetail(String filterRefCode) {
		setServiceDefaults();
		List<ReportFilterVb> collTemp = null;
		try {
			String query = " SELECT FILTER_REF_CODE,FILTER_XML,USER_RESTRICTION_XML,USER_RESTRICT_FLAG ,FILTER_LIST_DESC "
					+ " FROM PRD_REPORT_FILTERS WHERE STATUS = 0 AND FILTER_REF_CODE = ? ";
			Object args[] = { filterRefCode };
			collTemp = getJdbcTemplate().query(query, args, getReportFilterMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting Dashboard Detail...!!");
			return null;
		}
	}

	private RowMapper getReportFilterMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportFilterVb vObject = new ReportFilterVb();
				vObject.setFilterRefCode(rs.getString("FILTER_REF_CODE"));
				vObject.setFilterRefXml(rs.getString("FILTER_XML"));
				vObject.setUserRestrictionXml(rs.getString("USER_RESTRICTION_XML"));
				vObject.setUserRestrictFlag(rs.getString("USER_RESTRICT_FLAG"));
				vObject.setFilterListDesc(rs.getString("FILTER_LIST_DESC"));
				return vObject;
			}
		};
		return mapper;
	}

	public List<ReportsVb> findReportCategory(String productId) throws DataAccessException {
		String sql = "SELECT DISTINCT REPORT_GROUP ALPHA_SUB_TAB,(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE "
				+ " ALPHA_TAB = 6016 AND ALPHA_SUB_TAB = REPORT_GROUP) ALPHA_SUBTAB_DESCRIPTION "
				+ " FROM PRD_REPORT_MASTER WHERE APPLICATION_ID = ? ORDER BY ALPHA_SUB_TAB ";
		Object[] lParams = new Object[1];
		lParams[0] = productId;
		return getJdbcTemplate().query(sql, lParams, getCategoryMapper());
	}

	private RowMapper getCategoryMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb vObject = new ReportsVb();
				vObject.setReportCategory(rs.getString("ALPHA_SUB_TAB"));
				vObject.setCategoryDesc(rs.getString("ALPHA_SUBTAB_DESCRIPTION"));
				return vObject;
			}
		};
		return mapper;
	}
	
	public ExceptionCode extractReportData(ReportsVb vObj) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = extractReportData(vObj, false);
		} catch (Exception e) {
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		}
		return exceptionCode;
	}
	@SuppressWarnings("unchecked")
	public ExceptionCode extractReportData(ReportsVb vObj,Boolean exportFlag) {
		ExceptionCode exceptionCode = new ExceptionCode();
		int totalRows = 0;
		//Statement stmt1 = null;
		String resultFetchTable = "";
		String sqlQuery = "";
		String tempSequence = getMaxTempTableSeq();
		Paginationhelper<ReportsVb> paginationhelper = new Paginationhelper<ReportsVb>();
		String tmpTableOrg = String.valueOf("TMP"+"_"+CustomContextHolder.getContext().getVisionId()+"_"+tempSequence);
		String tmpTableGrp = String.valueOf("TMPG"+"_"+CustomContextHolder.getContext().getVisionId()+"_"+tempSequence);
		String finalTmpTable = "";
		Boolean tempTableAlreadyAvail = false;
		if(ValidationUtil.isValid(vObj.getPreviousActionType())){
			tempTableAlreadyAvail = true;
		}
								
		try {
			String sqlTempTable = "";
			if(!tempTableAlreadyAvail) {
				List<ColumnHeadersVb> formulaCols = vObj.getColumnHeaderslst().stream()
						.filter(n -> n.getColType().equals(Constants.PRE_DEF_FORMULA)
								|| n.getColType().equals(Constants.USER_DEF_FORMULA))
						.collect(Collectors.toList());
				
				String derivedCols = (formulaCols != null && !formulaCols.isEmpty())
						? this.generateFormulaScript(formulaCols)
						: "";
				
				sqlQuery = vObj.getFinalExeQuery();
				sqlTempTable = "SELECT TA1.* "+derivedCols+" FROM ("+sqlQuery+ " ) TA1";
				sqlTempTable = ValidationUtil.convertQuery(sqlTempTable,vObj.getSortField());
				ExceptionCode excepCreateTable = createTempTable(tmpTableOrg,sqlTempTable);
				if(excepCreateTable.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg(excepCreateTable.getErrorMsg());
					return exceptionCode;
				}
				totalRows = (int)excepCreateTable.getResponse();
				
				String checkFormatTypeQuery = String.format( "SELECT COUNT(*) FROM %s WHERE TABLE_NAME = ? "
						+ "AND COLUMN_NAME = 'FORMAT_TYPE'",userTabColTab);
				Object[] args = {tmpTableOrg};
				Integer formatTypeAvailCnt = getJdbcTemplate().queryForObject(checkFormatTypeQuery, args, Integer.class);

				resultFetchTable = tmpTableOrg;
				String formatTypeCond = "";
				if(formatTypeAvailCnt > 0 && "Y".equalsIgnoreCase(vObj.getApplyGrouping()))
					formatTypeCond = "WHERE FORMAT_TYPE NOT IN ('S','FT') ";
				else
					formatTypeCond= "";
				if ("Y".equalsIgnoreCase(vObj.getApplyGrouping())) {
					String ddKeyId = "";
					if(sqlQuery.toUpperCase().contains("DDKEYID"))
						ddKeyId = " , DDKEYID ";
					else if(sqlQuery.toUpperCase().contains("DD_KEY_ID"))
						ddKeyId = " , DD_KEY_ID ";
					
					String showMeasures = ValidationUtil.isValid(vObj.getShowMeasures())?","+vObj.getShowMeasures():"";
					String groupByQuery = "SELECT " + vObj.getShowDimensions() + showMeasures +ddKeyId+ " FROM "+tmpTableOrg+ " "+formatTypeCond+ " GROUP BY " + vObj.getShowDimensions()+ddKeyId;
					String query = ValidationUtil.convertQuery(groupByQuery,vObj.getSortField());	
					totalRows = createTemporaryTable(tmpTableGrp,query);
					resultFetchTable = tmpTableGrp;
				}
				if(totalRows == 0) {
					exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
					exceptionCode.setErrorMsg("No Records Found!!");
					return exceptionCode;
				}
				/*Report Suite having the functionality of Pagination for every 5000 rows
				(Rows per page in parameterized in Vision_Variable PRD_REPORT_MAXROW/PRD_REPORT_MAX_PERPAGE */
				if(exportFlag) {
					vObj.setPreviousActionType(resultFetchTable);
					vObj.setTotalRows(totalRows);
				}
				sqlTempTable = "SELECT * FROM "+resultFetchTable+"";
				sqlQuery = paginationhelper.reportFetchPage(sqlTempTable,vObj.getCurrentPage(), vObj.getMaxRecords(),totalRows);
			}else {
				if(exportFlag) {
					finalTmpTable = vObj.getPreviousActionType();
					sqlTempTable = "Select * from "+finalTmpTable+" ";
					sqlQuery = paginationhelper.reportFetchPage(sqlTempTable,vObj.getCurrentPage(), vObj.getMaxRecords(),(int)vObj.getTotalRows());
					vObj.setPreviousActionType(finalTmpTable);
					vObj.setTotalRows(vObj.getTotalRows());
					//float noOfPages = (float)vObj.getTotalRows()/(float)vObj.getMaxRecPerPage();
					float noOfPages = (float)vObj.getTotalRows()/(float)vObj.getMaxRecords();
					int MaxPageNo = (int) Math.ceil(noOfPages);
					if(vObj.getCurrentPage() > MaxPageNo)
						exportFlag = false;
				}
			}
			exceptionCode = getReportsResultData(sqlQuery,vObj);
			if(exceptionCode.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				return exceptionCode;
			}
			if(totalRows != 0) {
				vObj.setTotalRows(totalRows);
				exceptionCode.setRequest((int)totalRows);
			}else {
				vObj.setTotalRows(vObj.getTotalRows());
				exceptionCode.setRequest((int)vObj.getTotalRows());
			}
				
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setOtherInfo(vObj);
		}catch(Exception e) {
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			if(!ValidationUtil.isValid(exceptionCode.getErrorMsg())) {
				exceptionCode.setErrorMsg(e.getMessage());
			}
			return exceptionCode;
		}finally {
			if(!exportFlag) {
				try {
					dropTemporaryCreatedTable(resultFetchTable);
					dropTemporaryCreatedTable(finalTmpTable);
					vObj.setPreviousActionType("");
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		return exceptionCode;
	}

	public List<ReportsVb> getSubReportDetail(ReportsVb dObj) {
		List<ReportsVb> collTemp = null;
		try {
			String query = "SELECT REPORT_ID,SUBREPORT_SEQ,SUB_REPORT_ID,DATA_REF_ID,COUNT_FETCH_FLAG,DD_FLAG, "
					+ "REPORT_ORIENTATION,PDF_GROUP_COLUMNS,PARENT_SUBREPORT_ID,SORTING_ENABLE,SEARCH_ENABLE,"
					+ getDbFunction("NVL") + "(PDF_WIDTH_GRPERCENT,0) PDF_WIDTH_GRPERCENT,"
					+ " CHART_TYPE,OBJECT_TYPE,"
					+ "REPORT_HELP,REPORT_DESIGN_XML,CSV_DELIMITER,SCALING_FACTOR,FREEZE_COLUMN  "
					+ " FROM PRD_REPORT_DETAILS T1 WHERE SUBREPORT_SEQ = ? AND REPORT_ID = ? " + "AND STATUS = 0";

			Object[] lParams = new Object[2];
			lParams[0] = dObj.getNextLevel();
			lParams[1] = dObj.getReportId();
			collTemp = getJdbcTemplate().query(query, lParams, getSubReportsMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting sub Report Details...!!" + ex.getMessage());
			return null;
		}
	}

	private RowMapper getSubReportsMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb reportsVb = new ReportsVb();
				reportsVb.setReportId(rs.getString("REPORT_ID"));
				reportsVb.setIntReportSeq(rs.getInt("SUBREPORT_SEQ"));
				reportsVb.setCurrentLevel(rs.getString("SUBREPORT_SEQ").replaceAll(".0", ""));
				reportsVb.setSubReportId(rs.getString("SUB_REPORT_ID"));
				reportsVb.setQueryId(rs.getString("DATA_REF_ID"));
				reportsVb.setFetchFlag(rs.getString("COUNT_FETCH_FLAG"));
				reportsVb.setDdFlag(rs.getString("DD_FLAG"));
				reportsVb.setReportOrientation(
						ValidationUtil.isValid(rs.getString("REPORT_ORIENTATION")) ? rs.getString("REPORT_ORIENTATION"): "P");
				reportsVb.setPdfGroupColumn(rs.getString("PDF_GROUP_COLUMNS"));
				reportsVb.setParentSubReportID(rs.getString("PARENT_SUBREPORT_ID"));
				reportsVb.setSortFlag(rs.getString("SORTING_ENABLE"));
				reportsVb.setSearchFlag(rs.getString("SEARCH_ENABLE"));
				reportsVb.setPdfGrwthPercent(rs.getInt("PDF_WIDTH_GRPERCENT"));
				reportsVb.setChartType(rs.getString("CHART_TYPE"));
				reportsVb.setObjectType(rs.getString("OBJECT_TYPE"));
				reportsVb.setReportInfo(rs.getString("REPORT_HELP"));
				reportsVb.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				try {
					if (ValidationUtil.isValid(rs.getString("REPORT_DESIGN_XML"))) {
						JSONObject xmlJSONObj = XML.toJSONObject(rs.getString("REPORT_DESIGN_XML"));
						int PRETTY_PRINT_INDENT_FACTOR = 4;
						String resultData;
						resultData = xmlJSONObj.toString(PRETTY_PRINT_INDENT_FACTOR).replaceAll("[\\n\\t ]", "");
						reportsVb.setReportDesignXml(resultData);
					}
				} catch (JSONException e) {
					e.printStackTrace();
				}
				reportsVb.setCsvDelimiter(rs.getString("CSV_DELIMITER"));
				reportsVb.setFreezeColumn(rs.getInt("FREEZE_COLUMN"));
				return reportsVb;
			}
		};
		return mapper;
	}
	public String getNextLevel(ReportsVb dObj){
		String nextLevel = "";
		String query = "";
		try
		{
			query = " SELECT "+getDbFunction("NVL")+"(MIN(SUBREPORT_SEQ),0) FROM PRD_REPORT_DETAILS WHERE SUBREPORT_SEQ > ? "
					+ " AND REPORT_ID = ?  ";
			Object[] lParams = new Object[2];
			lParams[0] = dObj.getCurrentLevel();
			lParams[1] = dObj.getReportId();
			nextLevel = getJdbcTemplate().queryForObject(query, lParams, String.class);
			return nextLevel;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while getting Next Level Sequence...!!");
			return "0";
		}
	}
	public List<ColumnHeadersVb> getReportColumns(ReportsVb dObj){
		List<ColumnHeadersVb> collTemp = null;
		try {			
			String query = " Select REPORT_ID,SUB_REPORT_ID,COLUMN_XML,HASHVAR_XML from PRD_REPORT_COLUMN " + 
					" WHERE REPORT_ID = ? AND SUB_REPORT_ID = ?";
			
			Object[] lParams = new Object[2];
			lParams[0] = dObj.getReportId();
			lParams[1] = dObj.getSubReportId();
			collTemp = getJdbcTemplate().query(query,lParams,getReportColumnHeadersMapper());
			return collTemp;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while getting Report Columns for the sub Report Id["+dObj.getSubReportId()+"]");
			return null;
		}
	}
	private RowMapper getReportColumnHeadersMapper(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ColumnHeadersVb columnHeadersVb = new ColumnHeadersVb();
				columnHeadersVb.setReportId(rs.getString("REPORT_ID"));
				columnHeadersVb.setSubReportId(rs.getString ("SUB_REPORT_ID"));
				columnHeadersVb.setColumnXml(rs.getString ("COLUMN_XML"));
				columnHeadersVb.setHashVarXml(rs.getString ("HASHVAR_XML"));
				return columnHeadersVb;
			}
		};
		return mapper;
	}

	public List<PrdQueryConfig> getPrdQueryConfig(String dataRefId) {
		List<PrdQueryConfig> collTemp = null;
		try {
			String query = "SELECT DATA_REF_ID, QUERY, DATA_REF_TYPE,DB_CONNECTION_NAME,COLUMNS_METADATA from PRD_QUERY_CONFIG "
					+ " WHERE DATA_REF_ID = ? AND STATUS = 0 ";

			Object[] lParams = new Object[1];
			lParams[0] = dataRefId;
			collTemp = getJdbcTemplate().query(query, lParams, getSqlQueryMapper());
			return collTemp;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting the Query for the Data Ref Id[" + dataRefId + "]");
			return null;
		}
	}

	private RowMapper getSqlQueryMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdQueryConfig prdQueryConfig = new PrdQueryConfig();
				prdQueryConfig.setDataRefId(rs.getString("DATA_REF_ID"));
				prdQueryConfig.setQueryProc(rs.getString("QUERY"));
				prdQueryConfig.setDataRefType(rs.getString("DATA_REF_TYPE"));
				prdQueryConfig.setDbConnectionName(rs.getString("DB_CONNECTION_NAME"));
				prdQueryConfig.setColumnMetaData(rs.getString("COLUMNS_METADATA"));
				return prdQueryConfig;
			}
		};
		return mapper;
	}
	public int insertReportsAudit( ReportsVb dObj,String auditMsg,String type){
		VisionUsersVb visionUsersVb =  CustomContextHolder.getContext();
		String referenceId = commonDao.getReferenceNumforAudit();
		String promptXml = convertToXml(dObj);
		if(!ValidationUtil.isValid(promptXml)) 
			promptXml = "";
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_AUDIT_REPORTS (REFERENCE_NO,REPORT_ID, PROMPT_XML," + 
					" RUN_DATE ,AUDIT_MESSAGE,USER_LOGIN_ID,VISION_ID,IP_ADDRESS,	"+
					" MAC_ADDRESS,HOST_NAME,TYPE) "+
					" Values (?,?,?,"+getDbFunction("SYSDATE")+",?,?,?,?,?,?,?)";
			Object[] args = {referenceId,dObj.getReportId(),promptXml,auditMsg,visionUsersVb.getUserLoginId(),
					visionUsersVb.getVisionId() ,visionUsersVb.getIpAddress(), 
					visionUsersVb.getMacAddress(),visionUsersVb.getRemoteHostName(),type};  
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_AUDIT_REPORTS...!!");
			return 0;
		}
	}
	
	public ExceptionCode callProcforReportData(String reportId, String sessionId, String subReportId, String procedure) {
	    setServiceDefaults();
	    strCurrentOperation = "Query";
	    strErrorDesc = "";
	    ExceptionCode exceptionCode = new ExceptionCode();
	    if (!ValidationUtil.isValid(procedure)) {
	        String strErrorDesc = "Invalid Procedure in PRD_QUERY_CONFIG table for report Id["
	                + reportId + "].";
	        throw buildRuntimeCustomException(getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION));
	    }
	    try {
	        return getJdbcTemplate().execute((Connection con) -> {
	            try (CallableStatement cs = con.prepareCall("{call " + procedure + "}")) {
	                cs.registerOutParameter(1, java.sql.Types.INTEGER); // Status
	                cs.registerOutParameter(2, java.sql.Types.VARCHAR); // Error Message
	                cs.registerOutParameter(3, java.sql.Types.VARCHAR); // Table Name
	                cs.registerOutParameter(4, java.sql.Types.VARCHAR); // Column Headers
	                cs.execute();

	                exceptionCode.setErrorCode(cs.getInt(1));
	                exceptionCode.setErrorMsg(cs.getString(2));
	                
	                PromptTreeVb promptTreeVb = new PromptTreeVb();
	                promptTreeVb.setTableName(cs.getString(3));
	                promptTreeVb.setColumnHeaderTable(cs.getString(4));
	                promptTreeVb.setSessionId(sessionId);
	                promptTreeVb.setReportId(subReportId);
	                exceptionCode.setResponse(promptTreeVb);
	            } catch(Exception e) {
	            	exceptionCode.setErrorMsg(e.getMessage());
	    	        exceptionCode.setErrorCode(Constants.PASSIVATE);
	            }
	            return exceptionCode;
	        });
	    } catch (Exception ex) {
	        exceptionCode.setErrorMsg(ex.getMessage());
	        exceptionCode.setErrorCode(Constants.PASSIVATE);
	    }
	    return exceptionCode;
	}
	public void deleteTempTable(String tableName){
		try
		{			
			String query = " DROP TABLE  "+tableName+" PURGE ";
			getJdbcTemplate().update(query);
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while dropping the temp table...!!");
		}
	}
	public String convertToXml(ReportsVb vObject) {
		String promptsXml = "";
		promptsXml = "<Prompts>";
		 String promptvalue1 = "<Prompt1>"+vObject.getPromptValue1()+"</Prompt1>"; 
		promptsXml = promptsXml+promptvalue1;
		 String promptvalue2 = "<Prompt2>"+vObject.getPromptValue2()+"</Prompt2>"; 
		promptsXml = promptsXml+promptvalue2;
		String promptvalue3 = "<Prompt3>"+vObject.getPromptValue3()+"</Prompt3>"; 
		promptsXml = promptsXml+promptvalue3;
		String promptvalue4 = "<Prompt4>"+vObject.getPromptValue4()+"</Prompt4>"; 
		promptsXml = promptsXml+promptvalue4;
		String promptvalue5 = "<Prompt5>"+vObject.getPromptValue5()+"</Prompt5>"; 
		promptsXml = promptsXml+promptvalue5;
		String promptvalue6 = "<Prompt6>"+vObject.getPromptValue6()+"</Prompt6>"; 
		promptsXml = promptsXml+promptvalue6;
		String promptvalue7 = "<Prompt7>"+vObject.getPromptValue7()+"</Prompt7>"; 
		promptsXml = promptsXml+promptvalue7;
		String promptvalue8 = "<Prompt8>"+vObject.getPromptValue8()+"</Prompt8>"; 
		promptsXml = promptsXml+promptvalue8;
		String promptvalue9 = "<Prompt9>"+vObject.getPromptValue9()+"</Prompt9>"; 
		promptsXml = promptsXml+promptvalue9;
		String promptvalue10 = "<Prompt10>"+vObject.getPromptValue10()+"</Prompt10>"; 
		promptsXml = promptsXml+promptvalue10;
		promptsXml = promptsXml + "</Prompts>";
		return promptsXml;
	}
	public List<ReportsVb> getReportsDetail(ReportsVb dObj){
		List<ReportsVb> collTemp = null;
		try
		{
			String query = " SELECT * FROM (SELECT REPORT_ID,SUBREPORT_SEQ,SUB_REPORT_ID,DATA_REF_ID,COUNT_FETCH_FLAG,DD_FLAG,"
					+ " REPORT_ORIENTATION, PARENT_SUBREPORT_ID, OBJECT_TYPE_AT, OBJECT_TYPE,"
					+ " CHART_TYPE, CHART_TYPE_AT,SCALING_FACTOR, "
					+ " CASE WHEN SUB_REPORT_ID != PARENT_SUBREPORT_ID THEN 'Y'"
					+ " ELSE 'N' END ISDRILLDOWN "
					+ " FROM PRD_REPORT_DETAILS T1 WHERE REPORT_ID = ? ) A1 WHERE A1.ISDRILLDOWN = 'N' "
					+ " ORDER BY A1.SUB_REPORT_ID";
			Object[] lParams = new Object[1];
			lParams[0] = dObj.getReportId();
			collTemp = getJdbcTemplate().query(query, lParams, getInteractiveReportsMapper());
			return collTemp;
		}catch(Exception ex){ 
			ex.printStackTrace();
			logger.error("Exception while getting interactive report detail...!!");
			return null;
		}
	}

	private RowMapper getInteractiveReportsMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb reportsVb = new ReportsVb();
				reportsVb.setReportId(rs.getString("REPORT_ID"));
				reportsVb.setIntReportSeq(rs.getInt("SUBREPORT_SEQ"));
				reportsVb.setSubReportId(rs.getString("SUB_REPORT_ID"));
				reportsVb.setQueryId(rs.getString("DATA_REF_ID"));
				reportsVb.setFetchFlag(rs.getString("COUNT_FETCH_FLAG"));
				reportsVb.setDdFlag(rs.getString("DD_FLAG"));
				reportsVb.setReportOrientation(rs.getString("REPORT_ORIENTATION"));
				reportsVb.setParentSubReportID(rs.getString("PARENT_SUBREPORT_ID"));
				reportsVb.setObjectTypeAT(rs.getInt("OBJECT_TYPE_AT"));
				reportsVb.setObjectType(rs.getString("OBJECT_TYPE"));
				reportsVb.setChartType(rs.getString("CHART_TYPE"));
				reportsVb.setChartTypeAT(rs.getInt("CHART_TYPE_AT"));
				reportsVb.setCurrentLevel(rs.getString("SUBREPORT_SEQ").replaceAll(".0", ""));
				reportsVb.setNextLevel(rs.getString("SUBREPORT_SEQ").replaceAll(".0", ""));
				reportsVb.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				return reportsVb;
			}
		};
		return mapper;
	}
	public ExceptionCode getChartReportData(ChartResultVb chartResultVb,String query,String tilePropAttrXml,
			String widgetTheme,String tabThemeColor) {
		ExceptionCode exceptionCode =new ExceptionCode();
		setServiceDefaults();
		try {
			PrdSsbiChartAttributesVb chartAttrVb =  new PrdSsbiChartAttributesVb();
			if(!ValidationUtil.isValid(chartResultVb.getChartType())){
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Chart Type not Maintained");
				return exceptionCode;
			}
			exceptionCode = chartUtils.setBasicChartAttributesfromXml(chartAttrVb,tilePropAttrXml,false,chartResultVb.getChartType());
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				chartAttrVb = (PrdSsbiChartAttributesVb) exceptionCode.getResponse();
				chartResultVb.setChartAttributes(chartAttrVb);
			}
			List<LinkedHashMap<Object, Object>>  jsonDataSet = new ArrayList();
			if(ValidationUtil.isValid(chartResultVb.getChartDataSet())) {
		        jsonDataSet = CommonUtils.jsonArrayToHashMap(chartResultVb.getChartDataSet());
				if(!ValidationUtil.isValid(tilePropAttrXml)) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Chart Config Xml missing is Tile_Property_xml in PRD_Dashboard_Tiles");
				}
			}else {
				ExceptionCode excepCodeData = commonApiDao.getCommonResultDataQuery(query);
				if(excepCodeData.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setErrorCode(excepCodeData.getErrorCode());
					exceptionCode.setErrorMsg(excepCodeData.getErrorMsg());
					return exceptionCode;
				} 
				jsonDataSet = (List<LinkedHashMap<Object, Object>>) excepCodeData.getResponse();
			}
			if(!ValidationUtil.isValid(chartResultVb.getChartXmlFileName()))
				chartResultVb.setChartXmlFileName(commonApiDao.getChartXmlFileName(chartResultVb.getChartType().toUpperCase()));
				
			exceptionCode = chartUtils.getChartXML(chartResultVb.getChartXmlFileName(),tilePropAttrXml,chartAttrVb,widgetTheme,jsonDataSet,tabThemeColor);
			
			if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				return exceptionCode;
			}
			//Supported Charts Grouping
			chartResultVb.setChartList(chartUtils.getSupportChartCategory(chartResultVb.getChartType(), commonApiDao.getChartList()));
			
			/*JSONObject tilePropAttr = XML.toJSONObject(vObject.getPropertyAttr());
			vObject.setPropertyAttr(tilePropAttr.toString());*/
			//Pavithra to check
			/*if (saveDashboardUserSefExists(vObject,false) > 0) {
				chartResultVb.setSavedChart(getSavedChart(vObject,false));
			}*/
			chartResultVb.setChartDataSet((String) exceptionCode.getResponse());
			exceptionCode.setResponse(chartResultVb);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception ex){
			ex.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
			//exceptionCode.setRequest(orginalQuery);
		}
		return exceptionCode;
	}
	public ExceptionCode getQueryConfigDetails(String queryId,String dashboardId,String tileId,HashVariablesVb hashVariablesVb,Boolean sortFlag) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = fetchQueryConfigDetail(queryId);
			if(exceptionCode.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				return exceptionCode;
			} else {
				PrdQueryConfig prdQueryConfig = (PrdQueryConfig)exceptionCode.getResponse();
				if(!ValidationUtil.isValid(prdQueryConfig.getQueryProc())) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Query is empty for this tile");
				}
				exceptionCode = this.getFinalSelectQuery(prdQueryConfig,hashVariablesVb,dashboardId,tileId,sortFlag);
			}
		} catch (Exception e) {
			return ExceptionCodeHandler.createErrorExceptionCode(e);
		}
		return exceptionCode;
	}
	private ExceptionCode fetchQueryConfigDetail(String queryId) {
		ExceptionCode exceptionCode = new ExceptionCode();
		PrdQueryConfig prdQueryConfig = new PrdQueryConfig();
		List<PrdQueryConfig> sqlQueryList = getPrdQueryConfig(queryId);
		if (sqlQueryList == null || sqlQueryList.isEmpty()) {
			exceptionCode.setOtherInfo(queryId);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("Query not maintained for the Data Ref Id[" + queryId + "]");
		} else {
			prdQueryConfig = sqlQueryList.get(0);
			exceptionCode.setResponse(prdQueryConfig);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}
		return exceptionCode;
	}
	public ExceptionCode getFinalSelectQuery(PrdQueryConfig prdQueryConfig,HashVariablesVb vObject,String dashboardId,String tileId,
			Boolean sortFlag) {
		ExceptionCode exceptionCode = new ExceptionCode();
		PromptTreeVb promptTreeVb = new PromptTreeVb();
		String orginalQuery = "";
		try {
			if("QUERY".equalsIgnoreCase(prdQueryConfig.getDataRefType())) {
				if(sortFlag) {
					String queryTmp = prdQueryConfig.getQueryProc();
					queryTmp = queryTmp.toUpperCase();
					if (queryTmp.contains("ORDER BY")) {
						String orderBy = queryTmp.substring(queryTmp.lastIndexOf("ORDER BY"), queryTmp.length());
						prdQueryConfig.setQueryProc(prdQueryConfig.getQueryProc().substring(0, queryTmp.lastIndexOf("ORDER BY")));
						prdQueryConfig.setSortField(orderBy);
					}
					if (!ValidationUtil.isValid(prdQueryConfig.getSortField())) {
						exceptionCode.setOtherInfo(vObject);
						exceptionCode.setErrorMsg("ORDER BY is mandatory in Query for [" + vObject.getQueryId() + "] !!");
						return exceptionCode;
					}
				}
				orginalQuery = replacePromptVariables(prdQueryConfig.getQueryProc(), vObject, false);
			}else if ("PROCEDURE".equalsIgnoreCase(prdQueryConfig.getDataRefType())) {
				vObject.setSessionId(String.valueOf(Math.abs(ThreadLocalRandom.current().nextInt())));
				orginalQuery = replacePromptVariables(prdQueryConfig.getQueryProc(), vObject, true);
				exceptionCode = callProcforReportData(dashboardId,vObject.getSessionId(),tileId, orginalQuery);
				if (exceptionCode.getErrorCode() == Constants.STATUS_ZERO) {
					promptTreeVb = (PromptTreeVb) exceptionCode.getResponse();
					promptTreeVb.setReportId(vObject.getQueryId());
					if (ValidationUtil.isValid(promptTreeVb.getTableName())) {
						if ("REPORTS_STG".equalsIgnoreCase(promptTreeVb.getTableName().toUpperCase())) {
							orginalQuery = "SELECT * FROM " + promptTreeVb.getTableName() + " WHERE SESSION_ID='"
									+ promptTreeVb.getSessionId() + "' AND REPORT_ID='" + promptTreeVb.getReportId()+ "' ";
						} else {
							orginalQuery = "SELECT * FROM " + promptTreeVb.getTableName() + " ";
						}
						prdQueryConfig.setSortField("ORDER BY SORT_FIELD");
						exceptionCode.setResponse1(promptTreeVb);
					} else {
						exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
						exceptionCode.setErrorMsg("Output Table not returned from Procedure");
						return exceptionCode;
					}
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				}
			}
			prdQueryConfig.setQueryProc(orginalQuery);
			exceptionCode.setResponse(prdQueryConfig);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}

	public String getIntReportNextLevel(ReportsVb dObj) {
		String nextLevel = "";
		String query = "";
		try {
			query = " SELECT " + getDbFunction("NVL")
					+ "(MIN(SUBREPORT_SEQ),0) FROM PRD_REPORT_DETAILS WHERE SUBREPORT_SEQ = ? "
					+ " AND REPORT_ID = ?  ";
			
			Object[] lParams = new Object[2];
			double levelCount = 0.1;
			double currentLevel = Double.parseDouble(dObj.getCurrentLevel());
			lParams[0] = currentLevel+levelCount;
			lParams[1] = dObj.getReportId();
			nextLevel = getJdbcTemplate().queryForObject(query, lParams, String.class);
			return nextLevel;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception while getting Next Level Sequence...!!");
			return "0";
		}
	}
	public String getDateFormat(String promptDate,String format){
		setServiceDefaults();
		String query = "";
		if("PYM".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),-1),'RRRRMM') from Dual";
		}else if("NYM".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),+1),'RRRRMM') from Dual";
		}else if("PM".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),-1),'MM') from Dual";
		}else if("NM".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),+1),'MM') from Dual";
		}else if("CM".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),0),'MM') from Dual";
		}else if("CY".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),0),'RRRR') from Dual";
		}else if("PY".equalsIgnoreCase(format)) {
			query = "Select TO_char(Add_Months(To_Date("+promptDate+",'RRRRMM'),-12),'RRRR') from Dual";
		}
		
		try
		{
			String i = getJdbcTemplate().queryForObject(query, null, String.class);
			return i;
		}catch(Exception ex){
			return "";
		}
	}
	@Override
	protected void setServiceDefaults(){
		serviceName = "ReportsDao";
		serviceDesc = "ReportsDao";;
		tableName = "PRD_REPORTS";
		childTableName = "PRD_REPORTS";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
	}
	public ExceptionCode getTreePromptData(ReportFilterVb vObject, PrdQueryConfig prdQueryConfigVb) {
	    setServiceDefaults();
	    ExceptionCode exceptionCode = new ExceptionCode();
	    List<PromptTreeVb> tempPromptsList = new ArrayList<>();
	    
	    try {
	        String sessionId = String.valueOf(System.currentTimeMillis());
	        PromptTreeVb promptTreeVb = getJdbcTemplate().execute((Connection con) -> {
	            try (CallableStatement cs = con.prepareCall("{call " + prdQueryConfigVb.getQueryProc() + "}")) {
	                cs.setString(1, "" + intCurrentUserId);
	                cs.setString(2, sessionId);
	                cs.setString(3, vObject.getFilterSourceId());

	                cs.registerOutParameter(4, java.sql.Types.VARCHAR); // filterString
	                cs.registerOutParameter(5, java.sql.Types.VARCHAR); // Status
	                cs.registerOutParameter(6, java.sql.Types.VARCHAR); // Error Message
	                cs.execute();

	                PromptTreeVb result = new PromptTreeVb();
	                result.setFilterString(cs.getString(4));
	                result.setStatus(cs.getString(5));
	                result.setErrorMessage(cs.getString(6));
	                return result;
	            }
	        });
	        if (promptTreeVb == null || !"0".equalsIgnoreCase(promptTreeVb.getStatus())) {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Problem in executing procedure: " +
	                (promptTreeVb != null ? promptTreeVb.getErrorMessage() : "Unknown error"));
	            return exceptionCode;
	        }
	        if (promptTreeVb != null && "0".equalsIgnoreCase(promptTreeVb.getStatus())) {
	            vObject.setFilterString(promptTreeVb.getFilterString());
	            String query = "SELECT FIELD_1, FIELD_2, FIELD_3, FIELD_4, PROMPT_ID FROM "
	                    + "PROMPTS_STG WHERE VISION_ID = ? AND SESSION_ID= ? AND PROMPT_ID = ? ";
	            Object[] args = {intCurrentUserId, sessionId, vObject.getFilterSourceId()};
	            
	            tempPromptsList = getJdbcTemplate().query(query, args, (rs, rowNum) -> {
	                PromptTreeVb obj = new PromptTreeVb();
	                obj.setField1(rs.getString("FIELD_1"));
	                obj.setField2(rs.getString("FIELD_2"));
	                obj.setField3(rs.getString("FIELD_3"));
	                obj.setField4(rs.getString("FIELD_4"));
	                obj.setPromptId(rs.getString("PROMPT_ID"));
	                return obj;
	            });
	            
	            String deleteQuery = "DELETE FROM PROMPTS_STG WHERE VISION_ID = ? AND SESSION_ID= ? AND PROMPT_ID = ? ";
	            getJdbcTemplate().update(deleteQuery, args);
	        }
	        
	        if (tempPromptsList == null || tempPromptsList.isEmpty()) {
	            exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	            exceptionCode.setErrorMsg("No data found");
	            return exceptionCode;
	        }
	        
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        exceptionCode.setResponse(tempPromptsList);
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }
	    return exceptionCode;
	}

	private RowMapper getPromptTreeMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PromptTreeVb promptTreeVb = new PromptTreeVb();
				promptTreeVb.setField1(rs.getString("FIELD_1"));
				promptTreeVb.setField2(rs.getString("FIELD_2"));
				promptTreeVb.setField3(rs.getString("FIELD_3"));
				promptTreeVb.setField4(rs.getString("FIELD_4"));
				promptTreeVb.setPromptId(rs.getString("PROMPT_ID"));
				return promptTreeVb;
			}
		};
		return mapper;
	}
	class TreePromptCallableStatement implements CallableStatementCreator,CallableStatementCallback  {
		private ReportFilterVb vObject = null;
		private String currentTimeAsSessionId = null;
		private String visionId = null; 
		private String procSrc = null;
		public TreePromptCallableStatement(ReportFilterVb vObject,String currentTimeAsSessionId,String visionId,String procSrc,Connection conExt){
			this.vObject = vObject;
			this.currentTimeAsSessionId = currentTimeAsSessionId;
			this.visionId = visionId;
			this.procSrc = procSrc;
		}
		public CallableStatement createCallableStatement(Connection connection) throws SQLException {
			CallableStatement cs = connection.prepareCall("{call "+procSrc+"}");
			cs.setString(1, visionId);
	        cs.setString(2, currentTimeAsSessionId);
        	cs.setString(3, vObject.getFilterSourceId());
        	cs.registerOutParameter(4, java.sql.Types.VARCHAR);//filterString
	        cs.registerOutParameter(5, java.sql.Types.VARCHAR); //Status 
	        cs.registerOutParameter(6, java.sql.Types.VARCHAR);  //Error Message
			return cs;
		}

		public Object doInCallableStatement(CallableStatement cs)	throws SQLException, DataAccessException {
            ResultSet rs = cs.executeQuery();
            PromptTreeVb promptTreeVb = new PromptTreeVb();
            promptTreeVb.setFilterString(cs.getString(4));
            promptTreeVb.setStatus(cs.getString(5));
            promptTreeVb.setErrorMessage(cs.getString(6));
 	        rs.close();
            return promptTreeVb;
		}
	}
	public List<ColumnHeadersVb> getColumnHeaderFromTable(PromptTreeVb promptTreeVb,ReportsVb vObject) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String(" SELECT REPORT_ID,                           "+
				"          SESSION_ID,                                          "+
				"          LABEL_ROW_NUM,                                       "+
				"          (SELECT MAX (t2.Label_Row_Num)                       "+
				"             FROM column_Headers_stg t2                        "+
				"            WHERE     t2.REPORT_ID = t1.Report_ID              "+
				"                  AND t2.SESSION_ID = t1.Session_Id            "+
				"                  AND t2.Label_Col_Num = t1.Label_Col_Num)     "+
				"             Max_Row,                                          "+
				"          LABEL_COL_NUM,                                       "+
				"          CAPTION,                                             "+
				"          COLUMN_WIDTH,                                        "+
				"          COL_TYPE,                                            "+
				"          ROW_SPAN,                                            "+
				"          COL_SPAN,                                            "+
				"          NUMERIC_COLUMN_NO,                                   "+
				"          UPPER (DB_COLUMN) DB_COLUMN,                         "+
				"          COLUMN_WIDTH,                                        "+
				"          SUM_FLAG,                                            "+
				"          DRILLDOWN_LABEL_FLAG,                                "+
				"          SCALING,                                             "+
				"          DECIMAL_CNT,                                         "+
				"          GROUPING_FLAG,                                       "+
				"          COLOR_DIFF,                                           "+
				"		   DECIMAL_SRC,											"+
				"		   EXTRA_ATTR_DECIMAL									"+
				"     FROM "+promptTreeVb.getColumnHeaderTable()+" t1           "+
				"    WHERE REPORT_ID = ? AND SESSION_ID = ? 					"+
				" ORDER BY LABEL_COL_NUM, LABEL_ROW_NUM                         ");
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTreeVb.getReportId();
		params[1] = promptTreeVb.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getColumnHeadersTableMapper(vObject));
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}
	private RowMapper getColumnHeadersTableMapper(ReportsVb vObject){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ColumnHeadersVb columnHeadersVb = new ColumnHeadersVb();
				columnHeadersVb.setReportId(rs.getString("REPORT_ID"));
				columnHeadersVb.setSessionId(rs.getString("SESSION_ID"));
				columnHeadersVb.setLabelRowNum(rs.getInt("LABEL_ROW_NUM"));
				int maxRow = rs.getInt("MAX_ROW");
				columnHeadersVb.setLabelColNum(rs.getInt("LABEL_COL_NUM"));
				columnHeadersVb.setCaption(rs.getString("CAPTION"));
				columnHeadersVb.setColType(rs.getString("COL_TYPE"));
				columnHeadersVb.setRowSpanNum(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setRowspan(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setNumericColumnNo(rs.getInt("NUMERIC_COLUMN_NO"));
				columnHeadersVb.setColSpanNum(rs.getInt("COL_SPAN"));
				columnHeadersVb.setColspan(rs.getInt("COL_SPAN"));
				columnHeadersVb.setDbColumnName(rs.getString("DB_COLUMN"));
				
				if(!ValidationUtil.isValid(columnHeadersVb.getDbColumnName()))
					columnHeadersVb.setDbColumnName(columnHeadersVb.getCaption().toUpperCase());
				if(columnHeadersVb.getLabelRowNum() < maxRow) {
					columnHeadersVb.setDbColumnName("NA");
				}
				columnHeadersVb.setColumnWidth(rs.getString("COLUMN_WIDTH"));
				columnHeadersVb.setSumFlag(rs.getString("SUM_FLAG"));
				String drillDownLabel = rs.getString("DRILLDOWN_LABEL_FLAG");
				if (ValidationUtil.isValid(drillDownLabel) && "Y".equalsIgnoreCase(drillDownLabel)) {
					columnHeadersVb.setDrillDownLabel(true);
				} else {
					columnHeadersVb.setDrillDownLabel(false);
				}
				columnHeadersVb.setScalingFactor(rs.getInt("SCALING"));
				
				columnHeadersVb.setGroupingFlag(rs.getString("GROUPING_FLAG"));
				if(ValidationUtil.isValid(rs.getString("COLOR_DIFF")))
					columnHeadersVb.setColorDiff(rs.getString("COLOR_DIFF"));
				
				if(ValidationUtil.isValid(rs.getString("EXTRA_ATTR_DECIMAL")))
					columnHeadersVb.setExtraAttrDecimal(rs.getString("EXTRA_ATTR_DECIMAL"));
				else
					columnHeadersVb.setExtraAttrDecimal(null);
					
				HashMap<String,String> precisionMap = new HashMap<String,String>(); 
				if(ValidationUtil.isValid(vObject.getNextLevelColumnPrecision())) {
					String columns[] = vObject.getNextLevelColumnPrecision().split("!@#");
					for(String str : columns) {
						String decPrec[] = str.split("@");
						if(decPrec.length != 2)
							break;
						precisionMap.put(decPrec[0].toUpperCase(), decPrec[1]);
					}
				}
				if(precisionMap != null && precisionMap.size() > 0) {
					String decimal = precisionMap.get(columnHeadersVb.getCaption().toUpperCase());
					if(ValidationUtil.isValid(decimal))
						columnHeadersVb.setDecimalCnt(decimal);
				} else if (ValidationUtil.isValid(rs.getString("DECIMAL_SRC"))) {
					columnHeadersVb.setDecimalSrc(rs.getString("DECIMAL_SRC"));
					columnHeadersVb.setDecimalCnt(getDecimalCount(vObject,columnHeadersVb.getDecimalSrc()));
				} else {
					columnHeadersVb.setDecimalCnt(rs.getString("DECIMAL_CNT"));
				}
				if(!ValidationUtil.isValid(columnHeadersVb.getDecimalCnt()) || "0".equals(columnHeadersVb.getDecimalCnt()))
					columnHeadersVb.setDecimalCnt("2");
				
				/*String groupingFlag = rs.getString("GROUPING_FLAG");
				if (ValidationUtil.isValid(groupingFlag) && "Y".equalsIgnoreCase(groupingFlag)) {
					columnHeadersVb.setGroupingFlag(true);
				} else {
					columnHeadersVb.setGroupingFlag(false);
				}*/
				return columnHeadersVb;
			}
		};
		return mapper;
	}
	private RowMapper getColumnHeadersTableMapper(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ColumnHeadersVb columnHeadersVb = new ColumnHeadersVb();
				columnHeadersVb.setReportId(rs.getString("REPORT_ID"));
				columnHeadersVb.setSessionId(rs.getString("SESSION_ID"));
				columnHeadersVb.setLabelRowNum(rs.getInt("LABEL_ROW_NUM"));
				int maxRow = rs.getInt("MAX_ROW");
				columnHeadersVb.setLabelColNum(rs.getInt("LABEL_COL_NUM"));
				columnHeadersVb.setCaption(rs.getString("CAPTION"));
				columnHeadersVb.setColType(rs.getString("COL_TYPE"));
				columnHeadersVb.setRowSpanNum(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setRowspan(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setNumericColumnNo(rs.getInt("NUMERIC_COLUMN_NO"));
				columnHeadersVb.setColSpanNum(rs.getInt("COL_SPAN"));
				columnHeadersVb.setColspan(rs.getInt("COL_SPAN"));
				columnHeadersVb.setDbColumnName(rs.getString("DB_COLUMN"));
				
				if(!ValidationUtil.isValid(columnHeadersVb.getDbColumnName()))
					columnHeadersVb.setDbColumnName(columnHeadersVb.getCaption().toUpperCase());
				if(columnHeadersVb.getLabelRowNum() < maxRow) {
					columnHeadersVb.setDbColumnName("NA");
				}
				columnHeadersVb.setColumnWidth(rs.getString("COLUMN_WIDTH"));
				columnHeadersVb.setSumFlag(rs.getString("SUM_FLAG"));
				String drillDownLabel = rs.getString("DRILLDOWN_LABEL_FLAG");
				if (ValidationUtil.isValid(drillDownLabel) && "Y".equalsIgnoreCase(drillDownLabel)) {
					columnHeadersVb.setDrillDownLabel(true);
				} else {
					columnHeadersVb.setDrillDownLabel(false);
				}
				columnHeadersVb.setScalingFactor(rs.getInt("SCALING"));
				
				columnHeadersVb.setGroupingFlag(rs.getString("GROUPING_FLAG"));
				if(ValidationUtil.isValid(rs.getString("COLOR_DIFF")))
					columnHeadersVb.setColorDiff(rs.getString("COLOR_DIFF"));
				columnHeadersVb.setDecimalCnt(rs.getString("DECIMAL_CNT"));
				/*String groupingFlag = rs.getString("GROUPING_FLAG");
				if (ValidationUtil.isValid(groupingFlag) && "Y".equalsIgnoreCase(groupingFlag)) {
					columnHeadersVb.setGroupingFlag(true);
				} else {
					columnHeadersVb.setGroupingFlag(false);
				}*/
				return columnHeadersVb;
			}
		};
		return mapper;
	}
	public int deleteReportsStgData(PromptTreeVb vObject){
		String query = "DELETE FROM REPORTS_STG WHERE REPORT_ID = ?  And SESSION_ID = ? ";
		Object args[] = {vObject.getReportId(), vObject.getSessionId()};
		return getJdbcTemplate().update(query,args);
	}
	public int deleteColumnHeadersData(PromptTreeVb vObject){
		String query = "DELETE FROM COLUMN_HEADERS_STG WHERE REPORT_ID = ?  And SESSION_ID = ? ";
		Object args[] = {vObject.getReportId(), vObject.getSessionId()};
		return getJdbcTemplate().update(query,args);
	}

	public ExceptionCode getComboPromptData(ReportFilterVb vObject, PrdQueryConfig prdQueryConfigVb) {
	    setServiceDefaults();
	    ExceptionCode exceptionCode = new ExceptionCode();
	    String query = "SELECT FIELD_1, FIELD_2, FIELD_3, FIELD_4, PROMPT_ID FROM PROMPTS_STG WHERE VISION_ID = ? AND SESSION_ID= ? AND PROMPT_ID = ? ORDER BY SORT_FIELD ";

	    String sessionId = String.valueOf(System.currentTimeMillis());
	    try {
	    	PromptTreeVb result = new PromptTreeVb();
	        PromptTreeVb promptTreeVb = getJdbcTemplate().execute((Connection con) -> {
	            try (CallableStatement cs = con.prepareCall("{call " + prdQueryConfigVb.getQueryProc() + "}")) {
	                int parameterCount = prdQueryConfigVb.getQueryProc().split("\\?").length - 1;
	                String filterVal = getValidFilterVal(vObject).replaceAll("'", "");

	                cs.setString(1, String.valueOf(intCurrentUserId));
	                cs.setString(2, sessionId);
	                cs.setString(3, vObject.getFilterSourceId());

	                if (parameterCount > 6) {
	                    cs.setString(4, ValidationUtil.isValid(filterVal) ? filterVal : "");
	                    cs.registerOutParameter(5, java.sql.Types.VARCHAR);
	                    cs.registerOutParameter(6, java.sql.Types.VARCHAR);
	                    cs.registerOutParameter(7, java.sql.Types.VARCHAR);
	                } else if (parameterCount == 7) {
	                    cs.setString(4, ValidationUtil.isValid(filterVal) ? filterVal : "");
	                    cs.setString(5, "");
	                    cs.registerOutParameter(6, java.sql.Types.VARCHAR);
	                    cs.registerOutParameter(7, java.sql.Types.VARCHAR);
	                } else if (parameterCount == 6) {
	                    cs.setString(4, filterVal);
	                    cs.registerOutParameter(5, java.sql.Types.VARCHAR);
	                    cs.registerOutParameter(6, java.sql.Types.VARCHAR);
	                } else {
	                    cs.registerOutParameter(4, java.sql.Types.VARCHAR);
	                    cs.registerOutParameter(5, java.sql.Types.VARCHAR);
	                }

	                cs.execute();
	                if (parameterCount > 6) {
	                    result.setFilterString(cs.getString(5));
	                    result.setStatus(cs.getString(6));
	                    result.setErrorMessage(cs.getString(7));
	                } else if (parameterCount == 7) {
	                    result.setStatus(cs.getString(6));
	                    result.setErrorMessage(cs.getString(7));
	                } else if (parameterCount == 6) {
	                    result.setStatus(cs.getString(5));
	                    result.setErrorMessage(cs.getString(6));
	                } else {
	                    result.setStatus(cs.getString(4));
	                    result.setErrorMessage(cs.getString(5));
	                }
	                return result;
	            } catch(Exception e) {
	            	exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	    	        exceptionCode.setErrorMsg(e.getMessage());
	            }
	            return result;
	        });
	        if (promptTreeVb == null || !"0".equalsIgnoreCase(promptTreeVb.getStatus())) {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Problem in executing procedure: " +
	                (promptTreeVb != null ? promptTreeVb.getErrorMessage() : "Unknown error"));
	            return exceptionCode;
	        }
            String[] params = new String[]{String.valueOf(intCurrentUserId), sessionId, vObject.getFilterSourceId()};
            

            // ✅ Replaced '?' placeholders with actual values
            String resultQuery = query;
            for (int i = 0; i < params.length; i++) {
                resultQuery = resultQuery.replaceFirst("\\?", "'?'");  // Escape protection
                resultQuery = resultQuery.replaceFirst("\\?", params[i]);
            }

            ExceptionCode reportPrompts = getReportPromptsFilterValue(prdQueryConfigVb, resultQuery);
            LinkedHashMap<String, String> comboValueMap = new LinkedHashMap<>();
            if (reportPrompts.getErrorCode() == Constants.SUCCESSFUL_OPERATION && reportPrompts.getResponse() != null) {
                comboValueMap = (LinkedHashMap<String, String>) reportPrompts.getResponse();
            }

            String deleteQuery = query.toUpperCase();
            if (deleteQuery.contains("ORDER BY")) {
                deleteQuery = deleteQuery.substring(query.indexOf("FROM "), query.indexOf("ORDER BY") - 1);
            } else {
                deleteQuery = deleteQuery.substring(query.indexOf("FROM "));
            }

            deleteQuery = "DELETE " + deleteQuery;
            getJdbcTemplate().update(deleteQuery, (Object[]) params);

            exceptionCode.setResponse(comboValueMap);
            exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	    } catch (Exception ex) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(ex.getMessage());
	    }
	    return exceptionCode;
	}

	private String getValidFilterVal(ReportFilterVb vObject) {
		if (ValidationUtil.isValid(vObject.getFilter1Val()))  return vObject.getFilter1Val();
		if (ValidationUtil.isValid(vObject.getFilter2Val()))  return vObject.getFilter2Val();
		if (ValidationUtil.isValid(vObject.getFilter3Val()))  return vObject.getFilter3Val();
		if (ValidationUtil.isValid(vObject.getFilter4Val()))  return vObject.getFilter4Val();
		if (ValidationUtil.isValid(vObject.getFilter5Val()))  return vObject.getFilter5Val();
		if (ValidationUtil.isValid(vObject.getFilter6Val()))  return vObject.getFilter6Val();
		if (ValidationUtil.isValid(vObject.getFilter7Val()))  return vObject.getFilter7Val();
		if (ValidationUtil.isValid(vObject.getFilter8Val()))  return vObject.getFilter8Val();
		if (ValidationUtil.isValid(vObject.getFilter9Val()))  return vObject.getFilter9Val();
		if (ValidationUtil.isValid(vObject.getFilter10Val())) return vObject.getFilter10Val();
		return "";
	}
	public ExceptionCode getReportFilterValue(String sourceQuery){
		ExceptionCode exceptionCode =new ExceptionCode();
		LinkedHashMap<String,String> filterMapNew = new LinkedHashMap<String,String>();
		ResultSetExtractor mapper = new ResultSetExtractor() {
			public Object extractData(ResultSet rs)  throws SQLException, DataAccessException {
				ResultSetMetaData metaData = rs.getMetaData();
				LinkedHashMap<String,String> filterMap = new LinkedHashMap<String,String>();
				int colCount = metaData.getColumnCount();
				while(rs.next()){
					if(colCount == 1)
						filterMap.put("@"+rs.getString(1),rs.getString(1));
					else 
						filterMap.put("@"+rs.getString(1),rs.getString(2));
				}
				return filterMap;
			}
		};
		filterMapNew =  (LinkedHashMap<String,String>)getJdbcTemplate().query(sourceQuery, mapper);
		exceptionCode.setResponse(filterMapNew);
		return exceptionCode;
	}

	public ExceptionCode getReportPromptsFilterValue(PrdQueryConfig vObject, String query) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    LinkedHashMap<String, String> filterMap = new LinkedHashMap<>();
	    try {
	        if (ValidationUtil.isValid(query)) 
	        	vObject.setQueryProc(query);
	        if (!ValidationUtil.isValid(vObject.getQueryProc())) {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Invalid query provided.");
	            return exceptionCode;
	        }
	        List<Map<String, Object>> results = getJdbcTemplate().queryForList(vObject.getQueryProc());
	        if (results.isEmpty()) {
	            exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	            return exceptionCode;
	        }
	        if(results != null && !results.isEmpty()) {
	        	for (Map<String, Object> row : results) {  
		            Object[] values = row.values().toArray();  
		            String key = "@" + values[0].toString();  
		            String value = (values.length > 1) ? values[1].toString() : key;  
		            filterMap.put(key, value);  
		        }
	        }
	        exceptionCode.setResponse(filterMap);
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(e.getMessage());
	    }

	    return exceptionCode;
	}


	public String getReportFilterDefaultValue(String sourceQuery){
		ResultSetExtractor mapper = new ResultSetExtractor() {
			String defaultValue = "";
			public Object extractData(ResultSet rs)  throws SQLException, DataAccessException {
				ResultSetMetaData metaData = rs.getMetaData();
				while(rs.next()){
					defaultValue = rs.getString(1);
				}
				return defaultValue;
			}
		};
		return (String)getJdbcTemplate().query(sourceQuery, mapper);
	}
	public List<RCReportFieldsVb> getCBKReportData(ReportsVb reportsVb, PromptTreeVb prompts,long min, long max) {
		String query = "";
		try{
			query = "SELECT TAB_ID, ROW_ID, COL_ID, CELL_DATA, COL_TYPE, CREATE_NEW,SHEET_NAME,FORMAT_TYPE,FILE_NAME FROM TEMPLATES_STG WHERE SORT_FIELD <=? AND SORT_FIELD >? " +
					"AND SESSION_ID=? ORDER BY TAB_ID,ROW_ID,COL_ID";
			ResultSetExtractor mapper = new ResultSetExtractor() {
				public Object extractData(ResultSet rs)  throws SQLException, DataAccessException {
					List<RCReportFieldsVb> result = new ArrayList<RCReportFieldsVb>();
					while(rs.next()){
						RCReportFieldsVb fieldsVb = new RCReportFieldsVb();
						fieldsVb.setTabelId(rs.getString("TAB_ID"));
						fieldsVb.setRowId(rs.getString("ROW_ID"));
						fieldsVb.setColId(rs.getString("COL_ID"));
						fieldsVb.setValue1(rs.getString("CELL_DATA"));
						fieldsVb.setColType(rs.getString("COL_TYPE"));
						fieldsVb.setSheetName(rs.getString("SHEET_NAME"));
						fieldsVb.setRowStyle(rs.getString("FORMAT_TYPE"));
						fieldsVb.setExcelFileName(rs.getString("FILE_NAME"));
						//M - Mandatory create new Line. Y -- Create new Line only if does not exists N-- Do not create new Line.
						fieldsVb.setCreateNew("Y".equalsIgnoreCase(rs.getString("CREATE_NEW")) || "M".equalsIgnoreCase(rs.getString("CREATE_NEW")) ? true:false);
						fieldsVb.setCreateNewRow(rs.getString("CREATE_NEW"));
						result.add(fieldsVb);
					}
					return result;
				}
			};
			Object[] promptValues = new Object[3];
			promptValues[0] = max;
			promptValues[1] = min;
			promptValues[2] = prompts.getSessionId();
			/*int retVal =InsetAuditTrialDataForReports(reportWriterVb, prompts);
			if(retVal!=Constants.SUCCESSFUL_OPERATION){
				logger.error("Error  inserting into rs_Schedule Audit");
			}*/
			
			return (List<RCReportFieldsVb>)getJdbcTemplate().query(query, promptValues, mapper);
		}catch(BadSqlGrammarException ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			strErrorDesc = parseErrorMsg(new UncategorizedSQLException( "","", ex.getSQLException())); 
			throw buildRuntimeCustomException(getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION));
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			strErrorDesc = ex.getMessage(); 
			throw buildRuntimeCustomException(getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION));
		}
	}
	public void callProcToCleanUpTables(PromptTreeVb promptTree) {
		setServiceDefaults();
	    String procedureCall = "{call PR_RS_CLEANUP(?, ?, ?, ?, ?)}";
	    getJdbcTemplate().execute(procedureCall, (CallableStatementCallback<Void>) cs -> {
	        cs.setString(1, String.valueOf(intCurrentUserId)); 
	        cs.setString(2, promptTree.getSessionId());
	        cs.setString(3, promptTree.getReportId());
	        cs.registerOutParameter(4, java.sql.Types.VARCHAR);
	        cs.registerOutParameter(5, java.sql.Types.VARCHAR);
	        cs.execute();
	        return null;
	    });
	}

	
	public List<ReportsVb> getWidgetList() throws DataAccessException {
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		String sql = "";
		try
		{
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				sql = " Select DISTINCT T2.Report_ID,T2.REPORT_TITLE,T2.FILTER_FLAG,T2.FILTER_REF_CODE,T2.APPLY_USER_RESTRCT, "
						+ " (SELECT "+getDbFunction("NVL")+"(MIN(SUBREPORT_SEQ),0) FROM PRD_REPORT_DETAILS WHERE REPORT_ID = T2.REPORT_ID) NEXT_LEVEL,T2.GROUPING_FLAG, "
						+ " T2.REPORT_ORDER, T2.Report_Type_AT, T2.Report_Type, T2.Template_ID,"
						+ " (SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE = 'PRD_REPORT_MAXROW') MAX_PERPAGE,"
						+ "(SELECT "+getDbFunction("NVL")+"(MIN (SCALING_FACTOR), 0) "
						+ "        FROM PRD_REPORT_DETAILS "
					    + "       WHERE REPORT_ID = T2.REPORT_ID AND SUBREPORT_SEQ = (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS "
					    + "      WHERE REPORT_ID = T2.REPORT_ID)  "
					    + "      ) "
					    + "      SCALING_FACTOR, T2.REPORT_TYPE,"
						+ "	(SELECT "+getDbFunction("NVL")+"(REPORT_ORIENTATION,'P') FROM PRD_REPORT_DETAILS PRD WHERE PRD.REPORT_ID= T2.REPORT_ID AND "
	                    + " SUBREPORT_SEQ = (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS PR WHERE PR.REPORT_ID= T2.REPORT_ID) "
	                    + ") REPORT_ORIENTATION,(SELECT OBJECT_TYPE FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID  "
                        + "   AND SUBREPORT_SEQ= (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID)) OBJECT_TYPE, "
                        + " (SELECT CHART_TYPE FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID  "
                        + "    AND SUBREPORT_SEQ= (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID)) CHART_TYPE, "
                        + " WIDGET_THEME,REPORT_PERIOD, "
                        + " (SELECT SORTING_ENABLE FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID "
                        + " AND SUBREPORT_SEQ = (SELECT MIN (SUBREPORT_SEQ) "
                        + " FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID)) SORTING_ENABLE,"
                         + " (SELECT WIDGET_PAGINATION FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID "
                        + " AND SUBREPORT_SEQ = (SELECT MIN (SUBREPORT_SEQ) "
                        + " FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID)) WIDGET_PAGINATION"
						+ " FROM PRD_REPORT_ACCESS T1,PRD_REPORT_MASTER T2 "
						+ " WHERE t1.REPORT_ID  = t2.REPORT_ID AND T1.PRODUCT_NAME = T2.APPLICATION_ID AND T1.USER_GROUP||'-'||T1.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+") " + 
						" AND T2.STATUS = 0 AND REPORT_TYPE ='W' AND T2.APPLICATION_ID IN ('"+visionUsersVb.getApplicationAccess().replaceAll(",", "','") +"') ";
			}else {
				sql = " Select DISTINCT T2.Report_ID,T2.REPORT_TITLE,T2.FILTER_FLAG,T2.FILTER_REF_CODE,T2.APPLY_USER_RESTRCT, "
						+ " (SELECT "+getDbFunction("NVL")+"(MIN(SUBREPORT_SEQ),0) FROM PRD_REPORT_DETAILS WHERE REPORT_ID = T2.REPORT_ID) NEXT_LEVEL,T2.GROUPING_FLAG, "
						+ " T2.REPORT_ORDER, T2.Report_Type_AT, T2.Report_Type, T2.Template_ID,"
						+ " (SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE = 'PRD_REPORT_MAXROW') MAX_PERPAGE,"
						+ "(SELECT "+getDbFunction("NVL")+"(MIN (SCALING_FACTOR), 0) "
						+ "        FROM PRD_REPORT_DETAILS "
					    + "       WHERE REPORT_ID = T2.REPORT_ID AND SUBREPORT_SEQ = (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS "
					    + "      WHERE REPORT_ID = T2.REPORT_ID)  "
					    + "      ) "
					    + "      SCALING_FACTOR,T2.REPORT_TYPE, "
						+ "	(SELECT "+getDbFunction("NVL")+"(REPORT_ORIENTATION,'P') FROM PRD_REPORT_DETAILS PRD WHERE PRD.REPORT_ID= T2.REPORT_ID AND "
	                    + " SUBREPORT_SEQ = (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS PR WHERE PR.REPORT_ID= T2.REPORT_ID) "
	                    + ") REPORT_ORIENTATION,(SELECT OBJECT_TYPE FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID  "
                        + "   AND SUBREPORT_SEQ= (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID)) OBJECT_TYPE, "
                        + " (SELECT CHART_TYPE FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID  "
                        + "    AND SUBREPORT_SEQ= (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS S1 WHERE S1.REPORT_ID = T2.REPORT_ID)) CHART_TYPE, "
                        + " WIDGET_THEME,REPORT_PERIOD, "
                        + " (SELECT SORTING_ENABLE FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID "
                        + " AND SUBREPORT_SEQ = (SELECT MIN (SUBREPORT_SEQ) "
                        + " FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID)) SORTING_ENABLE,"
                        + " (SELECT WIDGET_PAGINATION FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID "
                        + " AND SUBREPORT_SEQ = (SELECT MIN (SUBREPORT_SEQ) "
                        + " FROM PRD_REPORT_DETAILS S1 "
                        + " WHERE S1.REPORT_ID = T2.REPORT_ID)) WIDGET_PAGINATION"
						+ " FROM PRD_REPORT_ACCESS T1,PRD_REPORT_MASTER T2 "
						+ " WHERE t1.REPORT_ID  = t2.REPORT_ID AND T1.PRODUCT_NAME = T2.APPLICATION_ID AND T1.USER_GROUP+'-'+T1.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+") " + 
						" AND T2.STATUS = 0 AND REPORT_TYPE ='W'  AND T2.APPLICATION_ID IN ('"+visionUsersVb.getApplicationAccess().replaceAll(",", "','") +"') ";
			}
			
			String orderBy = " ORDER BY REPORT_TITLE";
			sql = sql + orderBy;
			return getJdbcTemplate().query(sql,getWidgetListMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while getting Report List...!!");
			return null;
		}
			
	}
	protected RowMapper getWidgetListMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb vObject = new ReportsVb();
				vObject.setReportId(rs.getString("REPORT_ID"));
				vObject.setReportTitle(rs.getString("REPORT_TITLE"));
				vObject.setFilterFlag(rs.getString("FILTER_FLAG"));
				vObject.setFilterRefCode(rs.getString("FILTER_REF_CODE"));
				vObject.setApplyUserRestrct(rs.getString("APPLY_USER_RESTRCT"));
				vObject.setCurrentLevel(rs.getString("NEXT_LEVEL").replaceAll(".0", ""));
				vObject.setNextLevel(rs.getString("NEXT_LEVEL").replaceAll(".0", ""));
				vObject.setGroupingFlag(rs.getString("GROUPING_FLAG"));
				vObject.setMaxRecords(rs.getInt("MAX_PERPAGE"));
				vObject.setReportTypeAT(rs.getInt("Report_Type_AT"));
				vObject.setReportType(rs.getString("Report_Type"));
				vObject.setTemplateId(rs.getString("Template_ID"));
				vObject.setReportOrientation(rs.getString("REPORT_ORIENTATION"));
				vObject.setObjectType(rs.getString("OBJECT_TYPE"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				String widgetTheme = rs.getString("WIDGET_THEME");
			    vObject.setWidgetTheme(widgetTheme);
			    JSONObject xmlJSONObj = XML.toJSONObject(themeXml);
				int PRETTY_PRINT_INDENT_FACTOR = 4;
				String resultData = xmlJSONObj.toString(PRETTY_PRINT_INDENT_FACTOR).replaceAll("[\\n\\t ]", "");
				vObject.setReportDesignXml(resultData);
				/*if(ValidationUtil.isValid(widgetTheme)) {
					String widgetThemePath = servletContext.getRealPath("/WEB-INF/classes/Widget_Theme/");
					widgetThemePath = widgetThemePath+widgetTheme+".txt";
					String data = "";
					try {
						data = new String(Files.readAllBytes(Paths.get(widgetThemePath)));
						JSONObject xmlJSONObj = XML.toJSONObject(data);
						int PRETTY_PRINT_INDENT_FACTOR = 4;
						String resultData = xmlJSONObj.toString(PRETTY_PRINT_INDENT_FACTOR).replaceAll("[\\n\\t ]", "");
						vObject.setReportDesignXml(resultData);
					} catch (IOException e) {
						//System.out.println(e.getMessage());
					}catch(Exception e) {
						//System.out.println(e.getMessage());
					}
				}*/
				vObject.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				/*if(ValidationUtil.isValid(rs.getString("SCALING_FACTOR"))) {
					if("1000000".equalsIgnoreCase(rs.getString("SCALING_FACTOR"))) {
						vObject.setScalingFactor("(In Millions)");
					}else if("1000".equalsIgnoreCase(rs.getString("SCALING_FACTOR"))) {
						vObject.setScalingFactor("(In Thousands)");
					}else if("1000000000".equalsIgnoreCase(rs.getString("SCALING_FACTOR"))) {
						vObject.setScalingFactor("(In Billions)");
					}else {
						vObject.setScalingFactor("");
					}
				}*/
				if(ValidationUtil.isValid(rs.getString("REPORT_PERIOD"))) {
					VisionUsersVb visionUsers = CustomContextHolder.getContext();
					String country = ValidationUtil.isValid(visionUsers.getCountry()) 
					        ? visionUsers.getCountry() 
					        : commonDao.findVisionVariableValue("DEFAULT_COUNTRY");
					    
				    String leBook = ValidationUtil.isValid(visionUsers.getCountry()) && !visionUsers.getCountry().contains("-") 
				        ? visionUsers.getLeBook() 
				        : commonDao.findVisionVariableValue("DEFAULT_LE_BOOK");
					    
					String entity = country.contains("-") ? country : country + "-" + leBook;
					vObject.setReportPeriod(commonDao.getCurrentDateInfo(rs.getString("REPORT_PERIOD"), entity.replaceAll("'", "")));
					vObject.setReportPeriodFormat(ValidationUtil.isValid(rs.getString("REPORT_PERIOD")) ? rs.getString("REPORT_PERIOD") : "");
				}
				vObject.setSortFlag(rs.getString("SORTING_ENABLE"));
				vObject.setWidgetPagination(rs.getInt("WIDGET_PAGINATION"));
				vObject.setReportType(rs.getString("REPORT_TYPE"));
				return vObject;
			}
		};
		return mapper;
	}
		public int saveWidget(ReportsVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_USER_WIDGETS (APPLICATION_ID,VISION_ID, TEMPLATE_ID,WIDGET_IDS,WIDGET_THEME,USER_WIDGET_STATUS,MAKER,VERIFIER,DATE_LAST_MODIFIED,DATE_CREATION) "
					+ "Values (?,?,?,?,?,?,?,?," + getDbFunction("SYSDATE") + ","
					+ getDbFunction("SYSDATE") + ")";

			Object[] args = { productName, intCurrentUserId, dObj.getTemplateId(), dObj.getSavedWidgetId(),
					dObj.getWidgetTheme(), 0, intCurrentUserId, intCurrentUserId };
			retVal = getJdbcTemplate().update(query, args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_USER_WIDGETS...!!");
			return 0;
		}
	}
	public int userWidgetExists(ReportsVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "SELECT COUNT(1) FROM PRD_USER_WIDGETS WHERE APPLICATION_ID = ? AND VISION_ID = ? ";	
			Object[] args = {productName,intCurrentUserId};
			retVal= getJdbcTemplate().queryForObject(query,args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_USER_WIDGETS...!!");
			return 0;
		}
	}
	public int deleteWidgetExists(ReportsVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "DELETE FROM PRD_USER_WIDGETS WHERE APPLICATION_ID = ? AND VISION_ID = ? ";	
			Object[] args = {productName,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_USER_WIDGETS...!!");
			return 0;
		}
	}
	public List<ReportsVb> getUserWidgets() throws DataAccessException {
		setServiceDefaults();
		List <ReportsVb> savedWidgetList = new ArrayList();
		try
		{
			String sql = " SELECT TEMPLATE_ID,WIDGET_IDS,WIDGET_THEME FROM PRD_USER_WIDGETS WHERE APPLICATION_ID = ? AND USER_WIDGET_STATUS = 0 AND VISION_ID = ? ";
			Object[] lParams = new Object[2];
			lParams[0] = productName;
			lParams[1] = intCurrentUserId;
			savedWidgetList = getJdbcTemplate().query(sql, lParams, getUserWidgetMapper());
			
			/*If No widgets saved, show the default landing page widgets for every user*/
			if(savedWidgetList == null || savedWidgetList.size() == 0) {
				String defaultWidgetApply = commonDao.findVisionVariableValue("PRD_DEFAULT_WIDGET_INS");
				if(!ValidationUtil.isValid(defaultWidgetApply)) {
					defaultWidgetApply = "N";
				}
				String defaultWidgetUser = commonDao.findVisionVariableValue("PRD_DEFAULT_WIDGET_USER");
				if(!ValidationUtil.isValid(defaultWidgetUser)) {
					defaultWidgetUser = "9999";
				}
				lParams[1] = defaultWidgetUser;
				savedWidgetList = getJdbcTemplate().query(sql, lParams, getUserWidgetMapper());
			}
			return savedWidgetList;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while getting Report List...!!");
			return null;
		}
			
	}
	protected RowMapper getUserWidgetMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb vObject = new ReportsVb();
				vObject.setTemplateId(rs.getString("Template_ID"));
				vObject.setSavedWidgetId(rs.getString("WIDGET_IDS"));
				vObject.setWidgetTheme(rs.getString("WIDGET_THEME"));
				return vObject;
			}
		};
		return mapper;
	}
	public ExceptionCode getTilesReportData(SingletonResultVb vObject,String query,String fieldProp) throws SQLException {
		setServiceDefaults();
		ExceptionCode exceptionCode = new ExceptionCode();
		fieldProp = ValidationUtil.isValid(fieldProp)
				? fieldProp.replaceAll("\n", "").replaceAll("\r", "") : "";
		PrdSsbiChartAttributesVb chartAttrVb = new PrdSsbiChartAttributesVb();
		chartAttrVb.setxAxis(CommonUtils.getXmlTagValue(fieldProp,"X-AXIS"));
		chartAttrVb.setyAxis(CommonUtils.getXmlTagValue(fieldProp,"Y-AXIS"));
		chartAttrVb.setShowAbsolute(fieldProp);
		vObject.setChartAttributes(chartAttrVb);
		try {
			HashMap<Object, Object> columns = new HashMap<Object, Object>();
			List<LinkedHashMap<Object, Object>> jsonDataSet = new ArrayList();
			if (ValidationUtil.isValid(vObject.getSingletonDataSet())) {
				jsonDataSet = CommonUtils.jsonArrayToHashMap(vObject.getSingletonDataSet());
				if (jsonDataSet != null && !jsonDataSet.isEmpty()) {
					for (int ctr = 0; ctr < jsonDataSet.size(); ctr++) {
						HashMap<Object, Object> tileDataSet = jsonDataSet.get(ctr);
						for (Map.Entry<Object, Object> entry : tileDataSet.entrySet()) {
							columns.put(entry.getKey(), entry.getValue());
						}
					}
				}
			} else {
				exceptionCode = getResultDataQuery(query, chartAttrVb);
				if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				    @SuppressWarnings("unchecked")
				    List<LinkedHashMap<String, Object>> dataLst = (List<LinkedHashMap<String, Object>>) exceptionCode.getResponse();
				    if (dataLst != null && !dataLst.isEmpty()) {
				        columns = new LinkedHashMap<>(dataLst.get(0));
				        dataLst.remove(0);
				        vObject.setGridDataSet(dataLst);
				    } else {
				        exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
				        exceptionCode.setErrorMsg("No Records Found");
				        return exceptionCode;
				    }
				} else {
				    return exceptionCode;
				}
			}
			return processSingleton(vObject, columns,fieldProp);
		} catch (Exception ex) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	private ExceptionCode processSingleton(SingletonResultVb vObject,HashMap<Object, Object> columns,String placeHolderXml) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String fieldProp = ValidationUtil.isValid(placeHolderXml)
					? placeHolderXml.replaceAll("\n", "").replaceAll("\r", "") : "";
			PrdSsbiChartAttributesVb chartAttrVb = vObject.getChartAttributes(); 
			String displayType = "";
			List<SingletonTileVb> tilePropAttrLst = new ArrayList<>();
			//if(vObject.getPlaceHolderCnt() == 0) vObject.setPlaceHolderCnt(5);
				
			for (int ctr = 1; ctr <= 5; ctr++) {
				String placeHolder = CommonUtils.getXmlTagValue(fieldProp, "PLACEHOLDER" + ctr);
				if(ctr == 3)
					displayType = CommonUtils.getXmlTagValue(placeHolder, "DISPLAY_TYPE");
				String sourceCol = CommonUtils.getXmlTagValue(placeHolder, "SOURCECOL");
					
				if (columns.containsKey("LABEL") && chartAttrVb.getxAxis().equalsIgnoreCase(sourceCol)) {
		            String value = (String) columns.get("LABEL");
		            columns.remove("LABEL");           
		            columns.put(sourceCol, value);        
		        } else if  (columns.containsKey("VALUE") && chartAttrVb.getyAxis().equalsIgnoreCase(sourceCol)) {
		            String value = (String) columns.get("VALUE"); 
		            columns.remove("VALUE");          
		            columns.put(sourceCol, value);        
		        }
				String dataType = CommonUtils.getXmlTagValue(placeHolder, "DATA_TYPE");
				String numberFormat = CommonUtils.getXmlTagValue(placeHolder, "NUMBERFORMAT");
				String formatType = CommonUtils.getXmlTagValue(placeHolder, "FORMAT_TYPE");//T-Text,C-Count,N-Number
				if(!ValidationUtil.isValid(formatType)) formatType = "N";
				String scaling = CommonUtils.getXmlTagValue(placeHolder, "SCALING");
				if(!ValidationUtil.isValid(scaling)) scaling = "Y";
				String decimalCount = CommonUtils.getXmlTagValue(placeHolder, "DECIMAL_COUNT");
				if(!ValidationUtil.isValid(decimalCount))
					decimalCount = "2";
				String preCaption = CommonUtils.getXmlTagValue(placeHolder, "PRECAPTION");
				String postCaption = CommonUtils.getXmlTagValue(placeHolder, "POSTCAPTION");
				String prefixStr = CommonUtils.getXmlTagValue(placeHolder, "PREFIX");
				String suffix = CommonUtils.getXmlTagValue(placeHolder, "SUFFIX");
				String toolTip = CommonUtils.getXmlTagValue(placeHolder, "TOOLTIP");
				String tileImage = CommonUtils.getXmlTagValue(placeHolder, "TILE_IMAGE");
				String fontColor = CommonUtils.getXmlTagValue(placeHolder, "FONT_COLOR");
				String fontSize = CommonUtils.getXmlTagValue(placeHolder, "FONT_SIZE");
				String fontStyle = CommonUtils.getXmlTagValue(placeHolder, "FONT_STYLE");
				String colorCode = CommonUtils.getXmlTagValue(placeHolder, "COLORCODE");
				String showAbsVal = CommonUtils.getXmlTagValue(placeHolder, "SHOW_ABSOLUTE");
				if(!ValidationUtil.isValid(showAbsVal)) showAbsVal = "N";
				if (!ValidationUtil.isValid(placeHolder)) {
					continue;
				}
				String fieldValue = "";
				if (ValidationUtil.isValid(sourceCol)) {
					fieldValue = (String) columns.get(sourceCol.toUpperCase());
					fieldValue = (ValidationUtil.isValid(fieldValue)) ? fieldValue : "";
					String prefix = "";
					if(ValidationUtil.isValid(fieldValue) && ValidationUtil.numericDecimal(fieldValue)) {
						fieldValue = fieldValue.replaceAll(",", "");
						Double dbValue = Double.parseDouble(fieldValue);
						if ("Y".equalsIgnoreCase(scaling)) {
							Double absVal = Math.abs(dbValue);
							if (absVal > 1000000000) {
								dbValue = dbValue / 1000000000;
								prefix = " B";
							} else if (absVal > 1000000) {
								dbValue = dbValue / 1000000;
								prefix = " M";
							} else if (absVal > 10000) {
								dbValue = dbValue / 1000;
								prefix = " K";
							}
						}
						dbValue = ValidationUtil.absoluteValue(dbValue,showAbsVal);
						fieldValue = ValidationUtil.dynamicDecimalFormat(dbValue,Integer.parseInt(decimalCount))+prefix;
					}
					fieldProp = fieldProp.replaceFirst("<SOURCECOL>"+sourceCol+"</SOURCECOL>", "<SOURCECOL>"+fieldValue+"</SOURCECOL>");
				}
				SingletonTileVb singletonVb = new SingletonTileVb();
				singletonVb.setPlaceHolder(ctr);
				singletonVb.setDataType(dataType);
				singletonVb.setDecimalCount(decimalCount);
				singletonVb.setNumberFormat(numberFormat);
				singletonVb.setFormatType(formatType);
				singletonVb.setSourceCol(fieldValue);
				singletonVb.setPreCaption(preCaption);
				singletonVb.setPostCaption(postCaption);
				singletonVb.setPrefix(prefixStr);
				singletonVb.setSuffix(suffix);
				singletonVb.setToolTip(toolTip);
				singletonVb.setTileCaption(vObject.getTileCaption());
				singletonVb.setFontColor(fontColor);
				singletonVb.setFontSize(fontSize);
				singletonVb.setFontStyle(fontStyle);
				singletonVb.setShowAbsolute(showAbsVal);
				singletonVb.setColorCode(colorCode);
				String condFormat = CommonUtils.getXmlTagValue(placeHolder, "CONDITION_FORMAT");
				exceptionCode = commonApiDao.getConditionalFormatLst(condFormat);
				if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					ArrayList<PrdSsbiConditionalFormatVb> condFormatLst = (ArrayList<PrdSsbiConditionalFormatVb>) exceptionCode.getResponse();
					singletonVb.setCondFormatLst(condFormatLst);
				}
				tilePropAttrLst.add(singletonVb);
			}
			
			int PRETTY_PRINT_INDENT_FACTOR = 4;
			JSONObject xmlJSONObj = XML.toJSONObject(fieldProp);
			String resultData = xmlJSONObj.toString(PRETTY_PRINT_INDENT_FACTOR).replaceAll("[\\n\\t]", "");
			vObject.setSingletonDataSet(resultData);
			//vObject.setTileDataSet(fieldProp);
			vObject.setPlaceHolderLst(tilePropAttrLst);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		exceptionCode.setResponse(vObject);
		return exceptionCode;
	}
	public ExceptionCode getResultDataQuery(String query, PrdSsbiChartAttributesVb chartAttrVb) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	   
	    try {
	        List<LinkedHashMap<String, Object>> resultList = jdbcTemplate.query(query, rs -> {
	            List<LinkedHashMap<String, Object>> tempResultList = new ArrayList<>();
	            boolean hasPositive = false;
	            boolean hasNegative = false;
	            int resultNat = 0;
	            while (rs.next()) {
	                LinkedHashMap<String, Object> rowMap = new LinkedHashMap<>();
	                int columnCount = rs.getMetaData().getColumnCount();
	                ResultSetMetaData metaData = rs.getMetaData();
	                for (int i = 1; i <= columnCount; i++) {
	                    String columnName = metaData.getColumnName(i);
	                    String columnValue = rs.getString(columnName);

	                    if (ValidationUtil.isValid(chartAttrVb.getxAxis()) 
	                        && chartAttrVb.getxAxis().equalsIgnoreCase(columnName)) {
	                        rowMap.put("LABEL", columnValue);
	                    } else if (ValidationUtil.isValid(chartAttrVb.getyAxis()) 
	                        && chartAttrVb.getyAxis().equalsIgnoreCase(columnName)) {
	                        columnValue = ValidationUtil.changeAbsolute(columnValue, chartAttrVb.getShowAbsolute());
	                        rowMap.put("VALUE", columnValue);

	                        if (ValidationUtil.isValid(columnValue) && ValidationUtil.numericDecimal(columnValue)) {
	                            double value = Double.parseDouble(columnValue);
	                            hasPositive = hasPositive || value >= 0;
	                            hasNegative = hasNegative || value < 0;
	                        }
	                    } else if (chartAttrVb.getSeries() != null 
	                        && chartAttrVb.getSeries().equalsIgnoreCase(columnName)) {
	                        rowMap.put("SERIESNAME", columnValue);
	                    } else {
	                        rowMap.put(columnName, columnValue);
	                    }
	                }
	                tempResultList.add(rowMap);
	            }

	            if (hasPositive && hasNegative) {
	                resultNat = 2; // Both positive and negative
	            } else if (hasNegative) {
	                resultNat = 1; // Only negative
	            } else if (hasPositive) {
	                resultNat = 0; // Only positive
	            }
	            exceptionCode.setOtherInfo(resultNat);
	            return tempResultList;
	        });
			exceptionCode.setErrorCode((resultList != null && !resultList.isEmpty()) ? Constants.SUCCESSFUL_OPERATION
					: Constants.NO_RECORDS_FOUND);
			exceptionCode.setErrorMsg(exceptionCode.getErrorCode() == Constants.NO_RECORDS_FOUND ? "No Records Found" : "");
	        exceptionCode.setResponse(resultList);
	        
	    } catch (Exception e) {
	        exceptionCode.setErrorMsg("An error occurred: " + e.getMessage());
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        logger.error(exceptionCode.getErrorMsg());
	    } 
	    return exceptionCode;
	}
	public ExceptionCode getTilesReportData(ReportsVb vObject,String orginalQuery) throws SQLException{
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"); 
		setServiceDefaults();
		String resultData = "";
		DecimalFormat dfDec = new DecimalFormat("0.00");
		DecimalFormat dfNoDec = new DecimalFormat("0");
		List<PrdQueryConfig> sqlQueryList = new ArrayList<PrdQueryConfig>();
		PrdQueryConfig prdQueryConfig = new PrdQueryConfig();
		ExceptionCode exceptionCode = new ExceptionCode();
		Statement stmt1 = null;
		try
		{	
			boolean dataAvail = false;
			HashMap<String, String> columns = new HashMap<>();
			SqlRowSet rowSet = getJdbcTemplate().queryForRowSet(orginalQuery);

		    if (rowSet.next()) {
		        int colCount = rowSet.getMetaData().getColumnCount();
		        for (int cn = 1; cn <= colCount; cn++) {
		            String columnName = rowSet.getMetaData().getColumnName(cn);
		            columns.put(columnName.toUpperCase(), rowSet.getString(columnName));
		        }
		        dataAvail = true;
		    }

		    if (!dataAvail) {
		        exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
		        exceptionCode.setErrorMsg("No Records Found");
		        return exceptionCode;
		    }
			String fieldProp = vObject.getColHeaderXml();
			fieldProp = ValidationUtil.isValid(fieldProp)?fieldProp.replaceAll("\n", "").replaceAll("\r", ""):"";
			for(int ctr = 1;ctr <= 5;ctr++) {
				String placeHolder = CommonUtils.getXmlTagValue(fieldProp, "PLACEHOLDER"+ctr);
				String sourceCol = CommonUtils.getXmlTagValue(placeHolder, "SOURCECOL");
				String dataType = CommonUtils.getXmlTagValue(placeHolder, "DATA_TYPE");
				String numberFormat = CommonUtils.getXmlTagValue(placeHolder, "NUMBERFORMAT");
				String scaling = CommonUtils.getXmlTagValue(placeHolder, "SCALING");
				if(!ValidationUtil.isValid(placeHolder) || !ValidationUtil.isValid(sourceCol)) {
					continue;
				}
				if(ValidationUtil.isValid(sourceCol)) {
					String fieldValue = columns.get(sourceCol);
					if(!ValidationUtil.isValid(fieldValue))
						continue;
					/*Double val = 0.00;*/
					String prefix="";
					if(ValidationUtil.isValid(scaling) && "Y".equalsIgnoreCase(scaling) && ValidationUtil.isValid(fieldValue)) {
						Double dbValue = Math.abs(Double.parseDouble(fieldValue));
						if(dbValue > 1000000000) {
							dbValue = Double.parseDouble(fieldValue)/1000000000;
							prefix = "B";
						}else if(dbValue > 1000000) {
							dbValue = Double.parseDouble(fieldValue)/1000000;
							prefix = "M";
						}else if(dbValue > 10000) {
							dbValue = Double.parseDouble(fieldValue)/1000;
							prefix = "K";
						}
						String afterDecimalVal = String.valueOf(dbValue);
						if(!afterDecimalVal.contains("E")) {
							afterDecimalVal = afterDecimalVal.substring(afterDecimalVal.indexOf ( "." )+1);
							if(Double.parseDouble(afterDecimalVal) > 0)
								fieldValue = dfDec.format(dbValue)+" "+prefix;
							else
								fieldValue = dfNoDec.format(dbValue)+" "+prefix;
						}else {
							fieldValue = "0.00";
						}
					}
					if(ValidationUtil.isValid(fieldValue) && ValidationUtil.isValid(numberFormat) && "Y".equalsIgnoreCase(numberFormat) && !ValidationUtil.isValid(prefix)) {
						DecimalFormat decimalFormat = new DecimalFormat("#,###.##");
						double tmpVal = Double.parseDouble(fieldValue);
						fieldValue = decimalFormat.format(tmpVal);
					}
					/*if(ValidationUtil.isValid(fieldValue))*/
					fieldProp = fieldProp.replaceAll(sourceCol, fieldValue);
				}
			}
			String drillDownKey = CommonUtils.getXmlTagValue(fieldProp,"DRILLDOWN_KEY");
			if(ValidationUtil.isValid(drillDownKey) && "DD_KEY_ID".equalsIgnoreCase(drillDownKey)) {
				String value = columns.get(drillDownKey);
				if(ValidationUtil.isValid(value))
					fieldProp = fieldProp.replaceAll(drillDownKey, value);
				else
					fieldProp = fieldProp.replaceAll(drillDownKey, "");
			}
			int PRETTY_PRINT_INDENT_FACTOR = 4;
			JSONObject xmlJSONObj = XML.toJSONObject(fieldProp);
			resultData = xmlJSONObj.toString(PRETTY_PRINT_INDENT_FACTOR).replaceAll("[\\n\\t ]", "");
			exceptionCode.setResponse(resultData);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception ex){
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	public int saveReportUserDef(ReportUserDefVb dObj){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "Insert Into PRD_REPORT_USER_DEF (VISION_ID, REPORT_ID,SUB_REPORT_ID,GROUP_COLUMNS,SORTING_COLUMN,SEARCH_COLUMN,HIDE_COLUMNS,"+
					" DATA_FILTER_1,DATA_FILTER_2,DATA_FILTER_3,DATA_FILTER_4,DATA_FILTER_5, "+
					" DATA_FILTER_6,DATA_FILTER_7,DATA_FILTER_8,DATA_FILTER_9,DATA_FILTER_10, "+
					" PROMPT_VALUE_1,PROMPT_VALUE_2,PROMPT_VALUE_3,PROMPT_VALUE_4,PROMPT_VALUE_5, "+
					" PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10, SCALING_FACTOR,GROUPING_FLAG, "+
					" SHOW_MEASURES,SHOW_DIMENSIONS,CHART_TYPE_AT,CHART_TYPE, "+
					" STATUS,RECORD_INDICATOR,MAKER,VERIFIER,DATE_LAST_MODIFIED,DATE_CREATION) "+
					"Values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,0,0,?,?,"+getDbFunction("SYSDATE")+","+getDbFunction("SYSDATE")+")";	

			Object[] args = {intCurrentUserId,dObj.getReportId(),dObj.getSubReportId(),dObj.getGroupingColumn(),dObj.getSortColumn(),dObj.getSearchColumn(),
					dObj.getColumnsToHide(),dObj.getDataFilter1(),dObj.getDataFilter2(),dObj.getDataFilter3(),dObj.getDataFilter4(),dObj.getDataFilter5(),
					dObj.getDataFilter6(),dObj.getDataFilter7(),dObj.getDataFilter8(),dObj.getDataFilter9(),dObj.getDataFilter10(),	
					dObj.getPromptValue1(),dObj.getPromptValue2(),dObj.getPromptValue3(),dObj.getPromptValue4(),dObj.getPromptValue5(),
					dObj.getPromptValue6(),dObj.getPromptValue7(),dObj.getPromptValue8(),dObj.getPromptValue9(),dObj.getPromptValue10(),
					dObj.getScalingFactor(),dObj.getApplyGrouping(),dObj.getShowMeasures(),dObj.getShowDimensions(),dObj.getChartTypeAT(),
					dObj.getChartType(),intCurrentUserId,intCurrentUserId};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the PRD_REPORT_USER_DEF...!!");
			return 0;
		}
	}
	public int deleteReportUserDef(ReportUserDefVb vObject){
		String query = "DELETE FROM PRD_REPORT_USER_DEF WHERE VISION_ID= ? AND  REPORT_ID = ?  And SUB_REPORT_ID = ? ";
		Object args[] = {intCurrentUserId,vObject.getReportId(), vObject.getSubReportId()};
		return getJdbcTemplate().update(query,args);
	}
	public int reportUserDefExists(ReportUserDefVb vObject){
		setServiceDefaults();
		int retVal = 0;
		String query = "";
		try {
			query = "SELECT COUNT(1) FROM PRD_REPORT_USER_DEF WHERE  VISION_ID= ? AND  REPORT_ID = ?  And SUB_REPORT_ID = ? ";	
			Object args[] = {intCurrentUserId,vObject.getReportId(), vObject.getSubReportId()};
			retVal= getJdbcTemplate().queryForObject(query,args,Integer.class);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while inserting into the Report User Defs...!!");
			return 0;
		}
	}
	public List<ReportsVb> getSavedUserDefSetting(ReportsVb reportvb,Boolean checkFlag) throws DataAccessException {
		setServiceDefaults();
		Object[] lParams = null;
		try
		{
			String sql = "SELECT T1.REPORT_ID,T1.SUB_REPORT_ID,GROUP_COLUMNS,SORTING_COLUMN,SEARCH_COLUMN,HIDE_COLUMNS, "+
					" DATA_FILTER_1,DATA_FILTER_2,DATA_FILTER_3,DATA_FILTER_4,DATA_FILTER_5, "+
					" DATA_FILTER_6,DATA_FILTER_7,DATA_FILTER_8,DATA_FILTER_9,DATA_FILTER_10, "+
					" PROMPT_VALUE_1,PROMPT_VALUE_2,PROMPT_VALUE_3,PROMPT_VALUE_1,PROMPT_VALUE_4,PROMPT_VALUE_5, "+
					" PROMPT_VALUE_6,PROMPT_VALUE_7,PROMPT_VALUE_8,PROMPT_VALUE_9,PROMPT_VALUE_10, T1.SCALING_FACTOR,T1.GROUPING_FLAG,"+
					" SHOW_MEASURES,SHOW_DIMENSIONS,T1.CHART_TYPE "+
					" FROM PRD_REPORT_USER_DEF T1, PRD_REPORT_MASTER T2,PRD_REPORT_DETAILS T3"
					+ " WHERE T1.VISION_ID = ? AND T1.STATUS = 0 "+
					" AND T1.REPORT_ID = T3.REPORT_ID "+
                    " AND T1.SUB_REPORT_ID = T3.SUB_REPORT_ID "+
                    " AND T2.REPORT_ID = T3.REPORT_ID";
			if(checkFlag) {
				sql =  sql+" AND T2.REPORT_TYPE != ?  AND T1.REPORT_ID = ?  AND T1.SUB_REPORT_ID = ? ";
				lParams = new Object[4];
				lParams[0] = intCurrentUserId;
				lParams[1] = "W";
				lParams[2] = reportvb.getReportId();
				lParams[3] = reportvb.getSubReportId();
			}else {
				sql =  sql+" AND T2.REPORT_TYPE = ? ";
				lParams = new Object[2];
				lParams[0] = intCurrentUserId;
				lParams[1] = "W";
			}
			
			return getJdbcTemplate().query(sql, lParams, getUserDefSettingMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while getting Report List...!!");
			return null;
		}
			
	}
	protected RowMapper getUserDefSettingMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportUserDefVb vObject = new ReportUserDefVb();
				vObject.setReportId(rs.getString("REPORT_ID"));
				vObject.setSubReportId(rs.getString("SUB_REPORT_ID"));
				vObject.setGroupingColumn(rs.getString("GROUP_COLUMNS"));
				vObject.setSortColumn(rs.getString("SORTING_COLUMN"));
				vObject.setSearchColumn(rs.getString("SEARCH_COLUMN"));
				vObject.setColumnsToHide(rs.getString("HIDE_COLUMNS"));
				vObject.setDataFilter1(rs.getString("DATA_FILTER_1"));
				vObject.setDataFilter2(rs.getString("DATA_FILTER_2"));
				vObject.setDataFilter3(rs.getString("DATA_FILTER_3"));
				vObject.setDataFilter4(rs.getString("DATA_FILTER_4"));
				vObject.setDataFilter5(rs.getString("DATA_FILTER_5"));
				vObject.setDataFilter6(rs.getString("DATA_FILTER_6"));
				vObject.setDataFilter7(rs.getString("DATA_FILTER_7"));
				vObject.setDataFilter8(rs.getString("DATA_FILTER_8"));
				vObject.setDataFilter9(rs.getString("DATA_FILTER_9"));
				vObject.setDataFilter10(rs.getString("DATA_FILTER_10"));
				vObject.setPromptValue1(rs.getString("PROMPT_VALUE_1"));
				vObject.setPromptValue2(rs.getString("PROMPT_VALUE_2"));
				vObject.setPromptValue3(rs.getString("PROMPT_VALUE_3"));
				vObject.setPromptValue4(rs.getString("PROMPT_VALUE_4"));
				vObject.setPromptValue5(rs.getString("PROMPT_VALUE_5"));
				vObject.setPromptValue6(rs.getString("PROMPT_VALUE_6"));
				vObject.setPromptValue7(rs.getString("PROMPT_VALUE_7"));
				vObject.setPromptValue8(rs.getString("PROMPT_VALUE_8"));
				vObject.setPromptValue9(rs.getString("PROMPT_VALUE_9"));
				vObject.setPromptValue10(rs.getString("PROMPT_VALUE_10"));
				vObject.setScalingFactor(rs.getString("SCALING_FACTOR"));
				vObject.setApplyGrouping(rs.getString("GROUPING_FLAG"));
				vObject.setShowMeasures(rs.getString("SHOW_MEASURES"));
				vObject.setShowDimensions(rs.getString("SHOW_DIMENSIONS"));
				vObject.setChartType(rs.getString("CHART_TYPE"));
				return vObject;
			}
		};
		return mapper;
	}
	public String getReportType(String reportId) {
		String reportType = "";
		String query = "";
		try {
			query = "SELECT REPORT_TYPE FROM PRD_REPORT_MASTER WHERE REPORT_ID = ? ";
			Object args[] = {reportId};
			reportType = getJdbcTemplate().queryForObject(query, args,String.class);
		}catch(Exception e) {
			return null;
		}
		return reportType;
	}
	public List getChartList(String chartType) {
		String sql = "";
		List collTemp = new ArrayList<>();
		try {
		sql = " SELECT S1.ALPHA_SUB_TAB,                                                 "+
					"          (SELECT ALPHA_SUBTAB_DESCRIPTION                                "+
					"             FROM ALPHA_SUB_TAB                                           "+
					"            WHERE ALPHA_TAB = 7005 AND ALPHA_SUB_TAB = S1.ALPHA_SUB_TAB)  "+
					"             ALPHA_SUB_TAB_DESC,                                               "+
					"          (SELECT ALPHA_SUBTAB_DESCRIPTION                                "+
					"             FROM ALPHA_SUB_TAB                                           "+
					"            WHERE ALPHA_TAB = 7501 AND ALPHA_SUB_TAB = S1.ALPHA_SUB_TAB)  "+
					"             DESCR                                                        "+
					"     FROM ALPHA_SUB_TAB S1,Alpha_Sub_tab S2                               "+
					"    WHERE     s1.ALPHA_TAB = 7500                                         "+
					"    and s2.Alpha_tab = 7501                                               "+
					"             AND S1.Alpha_Sub_tab = s2.Alpha_Sub_Tab                      "+
					"          AND s1.ALPHA_SUBTAB_DESCRIPTION IN                              "+
					"                 (SELECT T2.ALPHA_SUBTAB_DESCRIPTION TYPE                 "+
					"                    FROM ALPHA_SUB_TAB T1, ALPHA_SUB_TAB T2               "+
					"                   WHERE     T1.ALPHA_TAB = 7005                          "+
					"                         AND T2.ALPHA_TAB = 7500                          "+
					"                         AND T1.ALPHA_SUB_TAB = ?       		   "+
					"                         AND T1.ALPHA_SUB_TAB = T2.ALPHA_SUB_TAB)         "+
					" ORDER BY DESCR ";
			Object args[] = {chartType};
			ResultSetExtractor mapper = new ResultSetExtractor() {
				public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
					while (rs.next()) {
						LinkedHashMap<String,String> resultData = new LinkedHashMap<String,String>();
						for(int cn = 1;cn < 2;cn++) {
							resultData.put(rs.getString("ALPHA_SUB_TAB"), rs.getString("DESCR"));
						}
						collTemp.add(resultData);
					}
					return collTemp;
				}
			};
			return (List) getJdbcTemplate().query(sql,args, mapper);
		} catch (Exception e) {
			logger.error("Error while getting chart List");
		}
		return collTemp;
	}
	public List<ReportsVb> getReportSuiteFolderStructure() throws SQLException{
		setServiceDefaults();
		VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
		visionUsersVb.setApplicationAccess("'"+visionUsersVb.getApplicationAccess().replaceAll(",", "','")+"'");
		String query = "";
		String extraCondition = "";
		List<ReportsVb> tempPromptsList = new ArrayList<>();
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
				query = "WITH vision_user_profile_v1                                                                                   "+
						"                              AS (SELECT TRIM (vu.user_grp_profile) vu_grp_profile                            "+
						"                                    FROM vision_users_vw vu                                                   "+
						"                                   WHERE vu.vision_id = ?                                "+
						"									"+extraCondition+"                                                         "+
						"                                  ),                                                                          "+
						"                              vision_user_profile_v2                                                          "+
						"                              AS (SELECT LISTAGG (v1.vu_grp_profile, ',') WITHIN GROUP (ORDER BY NULL)        "+
						"                                            vu_grp_profile                                                    "+
						"                                    FROM vision_user_profile_v1 v1),                                          "+
						"                              vision_user_profile_v3                                                          "+
						"                              AS (    SELECT fn_rs_parsestring (                                              "+
						"                                                fn_rs_parsestring (v2.vu_grp_profile, LEVEL, ','),            "+
						"                                                1,                                                            "+
						"                                                '-')                                                          "+
						"                                                vu_grp,                                                       "+
						"                                             fn_rs_parsestring (                                              "+
						"                                                fn_rs_parsestring (v2.vu_grp_profile, LEVEL, ','),            "+
						"                                                2,                                                            "+
						"                                                '-')                                                          "+
						"                                                vu_profile                                                    "+
						"                                        FROM vision_user_profile_v2 v2                                        "+
						"                                  CONNECT BY LEVEL <=                                                         "+
						"                                                (  LENGTH (v2.vu_grp_profile)                                 "+
						"                                                 - LENGTH (REPLACE (v2.vu_grp_profile, ',', ''))              "+
						"                                                 + 1)),                                                       "+
						"                              vision_user_profile_v4                                                          "+
						"                              AS (SELECT DISTINCT v3.vu_grp, v3.vu_profile                                    "+
						"                                    FROM vision_user_profile_v3 v3),                                          "+
						"                              rs_access_v1                                                                    "+
						"                              AS (SELECT DISTINCT rs.report_id, rs_rcl.rs_category                            "+
						"                                    FROM PRD_REPORT_MASTER rs,                                                "+
						"                                         PRD_REPORT_CAT_LINKER rs_rcl,                                        "+
						"                                         prd_report_access rs_a,                                              "+
						"                                         vision_user_profile_v4 v4,                                           "+
						"                                         prd_report_categories rs_c                                           "+
						"                                   WHERE     rs.report_id = rs_rcl.report_id                                  "+
						"                                         AND rs_rcl.rs_link_status = 0                                        "+
						"                                         AND rs_rcl.rs_category = rs_c.rs_category                            "+
						"                                         AND rs_c.rs_cat_status = 0                                           "+
						"                                         AND rs.application_id IN ("+visionUsersVb.getApplicationAccess()+") "+
						"                                         AND rs.status = 0                                                    "+
						"                                         AND rs.report_type != 'W'                                            "+
						"                                         AND (   (    rs_a.rs_type = 'CATEGORY'                               "+
						"                                                  AND rs_rcl.rs_category IN                                   "+
						"                                                         (    SELECT rs_cat.rs_category                       "+
						"                                                                FROM PRD_REPORT_CATEGORIES rs_cat             "+
						"                                                          START WITH rs_cat.rs_category = rs_a.rs_id          "+
						"                                                          CONNECT BY     PRIOR rs_cat.rs_category =           "+
						"                                                                            rs_cat.Rs_Parent_Category         "+
						"                                                                     AND rs_cat.rs_category !=                "+
						"                                                                            rs_cat.Rs_Parent_Category))       "+
						"                                              OR (    rs_a.rs_type = 'REPORT'                                 "+
						"                                                  AND rs_rcl.report_id = rs_a.rs_id))                         "+
						"                                         AND rs_a.user_group = v4.vu_grp                                      "+
						"                                         AND rs_a.user_profile = v4.vu_profile                                "+
						"                                         AND rs_a.profile_status = 0)                                         "+
						"                             Select * from                                                                    "+
						"                             (SELECT rs_c.rs_parent_category rs_parent_category,                              "+
						"                                    (SELECT x1.rs_category_desc                                               "+
						"                                       FROM PRD_REPORT_CATEGORIES x1                                          "+
						"                                      WHERE x1.rs_category = rs_c.rs_parent_category)                         "+
						"                                       rs_par_category_desc,                                                  "+
						"                                    rs_c.rs_category,                                                         "+
						"                                    rs_c.rs_category_desc,                                                    "+
						"                                    'F' FRONT_END_DISPLAY_TYPE,                                               "+
						"                                    rs_c.rs_category FRONT_END_DISPLAY_TYPE_ORDER,                            "+
						"                                    0.1 xx_display_order,                                                     "+
						"                                    '' REPORT_ID,                                                             "+
						"                                    '' REPORT_TITLE,                                                          "+
						"                                    '' FILTER_FLAG,                                                           "+
						"                                    '' FILTER_REF_CODE,                                                       "+
						"                                    0 NEXT_LEVEL,                                                             "+
						"                                    '' GROUPING_FLAG,                                                         "+
						"                                    '' Report_Type,                                                           "+
						"                                    '' Template_ID,                                                           "+
						"                                    '0' MAX_PERPAGE,                                                          "+
						"                                    '' SCALING_FACTOR,                                                        "+
						"                                    '' REPORT_ORIENTATION                                                     "+
						"                               FROM PRD_REPORT_CATEGORIES rs_c                                                "+
						"                         START WITH rs_c.rs_category IN (SELECT DISTINCT v1.rs_category                       "+
						"                                                           FROM rs_access_v1 v1)                              "+
						"                         CONNECT BY NOCYCLE     rs_c.rs_category = PRIOR rs_c.rs_parent_category              "+
						"                                            AND PRIOR rs_c.rs_category IS NOT NULL                            "+
						"                          UNION                                                                               "+
						"                         SELECT rs_rcl.rs_category rs_parent_category,                                        "+
						"                                rs_c.rs_category_desc rs_par_category_desc,                                   "+
						"                                rs.report_id rs_category,                                                     "+
						"                                rs.report_title rs_category_desc,                                             "+
						"                                'R' FRONT_END_DISPLAY_TYPE,                                                   "+
						"                                'ZZZZ' FRONT_END_DISPLAY_TYPE_ORDER,                                          "+
						"                                5000 + rs_rcl.DISPLAY_ORDER xx_display_order,                                 "+
						"                                RS.REPORT_ID,                                                                 "+
						"                                RS.REPORT_TITLE,                                                              "+
						"                                RS.FILTER_FLAG,                                                               "+
						"                                RS.FILTER_REF_CODE,                                                           "+
						"                                (SELECT NVL (MIN (SUBREPORT_SEQ), 0)                                          "+
						"                                   FROM PRD_REPORT_DETAILS                                                    "+
						"                                  WHERE REPORT_ID = RS.REPORT_ID)                                             "+
						"                                   NEXT_LEVEL,                                                                "+
						"                                RS.GROUPING_FLAG,                                                             "+
						"                                RS.Report_Type,                                                               "+
						"                                RS.Template_ID,                                                               "+
						"                                (SELECT VALUE                                                                 "+
						"                                   FROM VISION_VARIABLES                                                      "+
						"                                  WHERE VARIABLE = 'PRD_REPORT_MAXROW')                                       "+
						"                                   MAX_PERPAGE,                                                               "+
						"                                RS.SCALING_FACTOR,                                                            "+
						"                                (SELECT NVL (REPORT_ORIENTATION, 'P')                                         "+
						"                                   FROM PRD_REPORT_DETAILS PRD                                                "+
						"                                  WHERE     PRD.REPORT_ID = RS.REPORT_ID                                      "+
						"                                       AND SUBREPORT_SEQ = (SELECT MIN (SUBREPORT_SEQ)                        "+
						"                                                               FROM PRD_REPORT_DETAILS PR                     "+
						"                                                              WHERE PR.REPORT_ID = RS.REPORT_ID))             "+
						"                                   REPORT_ORIENTATION                                                         "+
						"                           FROM PRD_REPORT_MASTER rs,                                                         "+
						"                                PRD_REPORT_CAT_LINKER rs_rcl,                                                 "+
						"                                PRD_REPORT_CATEGORIES rs_c,                                                   "+
						"                                rs_access_v1 v1                                                               "+
						"                          WHERE     rs.report_id = rs_rcl.report_id                                           "+
						"                                AND rs_rcl.rs_category = rs_c.rs_category                                     "+
						"                                AND rs_rcl.report_id = v1.report_id                                           "+
						"                                AND rs_rcl.rs_category = v1.rs_category                                       "+
						"                        )                                                                                     "+
						"                         ORDER BY                                                                             "+
						"                         rs_parent_category,                                                                  "+
						"                         FRONT_END_DISPLAY_TYPE_ORDER,                                                        "+
						"                         xx_display_order                                                                     ";
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				query = " WITH VISION_USER_PROFILE_V1																						" +																	
						"     AS (SELECT rtrim(ltrim(vu.user_grp_profile)) vu_grp_profile                                                          " +
						"           FROM vision_users_vw vu                                                                                 " +
						"          WHERE vu.vision_id = ?),                                                                            " +
						"     vision_user_profile_v2                                                                                        " +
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
						"					 (SELECT DISTINCT v3.vu_grp, v3.vu_profile FROM vision_user_profile_v3 v3 WHERE number!=1),     " +
						"					 rs_access_v0 as                                                                                " +
						"					 (select  rs_c.rs_category, rs_c.rs_parent_category                                             " +
						"					  from prd_report_access rs_a,                                                                  " +
						"					       vision_user_profile_v4 v4,                                                               " +
						"					       prd_report_categories rs_c                                                               " +
						"					  where rs_a.rs_type = 'CATEGORY'                                                               " +
						"					    and rs_a.rs_id = rs_c.rs_category                                                           " +
						"					    and rs_a.user_group = v4.vu_grp                                                             " +
						"					    and rs_a.user_profile = v4.vu_profile                                                       " +
						"					    and rs_a.profile_status = 0                                                                 " +
						"					  union all                                                                                     " +
						"					  select  rs_c.rs_category, rs_c.rs_parent_category                                             " +
						"					  from prd_report_categories rs_c, rs_access_v0 priorr                                          " +
						"					  where priorr.rs_category = rs_c.rs_parent_category                                            " +
						"					    and rs_c.rs_category != rs_c.rs_parent_category),                                           " +
						"					 rs_access_v1 as                                                                                " +
						"					 (select distinct rs.report_id,rs_rcl.rs_category                                               " +
						"					  from PRD_REPORT_MASTER rs,                                                                    " +
						"					       PRD_REPORT_CAT_LINKER rs_rcl,                                                            " +
						"					 	  prd_report_access rs_a,                                                                   " +
						"					 	  vision_user_profile_v4 v4,                                                                " +
						"					 	  prd_report_categories rs_c                                                                " +
						"					  where rs.report_id = rs_rcl.report_id                                                         " +
						"					    and rs_rcl.rs_link_status = 0                                                               " +
						"					    and rs_rcl.rs_category = rs_c.rs_category                                                   " +
						"					    and rs_c.rs_cat_status = 0                                                                  " +
						"					    and rs.application_id in ("+visionUsersVb.getApplicationAccess()+")                                                       " +
						"					    and rs.status = 0                                                                           " +
						"					    and rs.report_type != 'W'                                                                   " +
						"					    and rs_a.rs_type = 'REPORT' and rs_rcl.report_id = rs_a.rs_id                               " +
						"					    and rs_a.user_group = v4.vu_grp                                                             " +
						"					    and rs_a.user_profile = v4.vu_profile                                                       " +
						"					    and rs_a.profile_status = 0),                                                               " +
						"					 rs_access_v2 as(                                                                               " +
						"					   select distinct rsa_v1.report_id,rsa_v1.rs_category                                          " +
						"					   From rs_access_v1 rsa_v1                                                                     " +
						"					   union                                                                                        " +
						"					   select rs_rcl.report_id, rs_rcl.rs_category                                                  " +
						"					   from PRD_REPORT_CAT_LINKER rs_rcl                                                            " +
						"					   where rs_rcl.rs_category in (select distinct rsa_v0.rs_category from rs_access_v0 rsa_v0)),  " +
						"					 rs_final_category as(                                                                          " +
						"					   select                                                                                       " +
						"					     rs_c.rs_parent_category,                                                                   " +
						"					 	(select x1.rs_category_desc                                                                 " +
						"					 	 from PRD_REPORT_CATEGORIES x1                                                              " +
						"					 	 where x1.rs_category=rs_c.rs_parent_category) rs_par_category_desc,                        " +
						"					 	rs_c.rs_category,                                                                           " +
						"					 	rs_c.rs_category_desc,                                                                      " +
						"					     'F' FRONT_END_DISPLAY_TYPE,                                                                " +
						"					     1 xx_display_order                                                                         " +
						"					   from PRD_REPORT_CATEGORIES rs_c                                                              " +
						"					   where rs_c.rs_category in (select x.rs_category from rs_access_v2 x)                         " +
						"					   union all                                                                                    " +
						"					   select                                                                                       " +
						"					     rs_c.rs_parent_category,                                                                   " +
						"					 	(select x1.rs_category_desc                                                                 " +
						"					 	 from PRD_REPORT_CATEGORIES x1                                                              " +
						"					 	 where x1.rs_category=rs_c.rs_parent_category) rs_par_category_desc,                        " +
						"					 	rs_c.rs_category,                                                                           " +
						"					 	rs_c.rs_category_desc,                                                                      " +
						"					     'F' FRONT_END_DISPLAY_TYPE,                                                                " +
						"					     1 xx_display_order                                                                         " +
						"					   from prd_report_categories rs_c, rs_final_category priorr                                    " +
						"					   where rs_c.rs_category = priorr.rs_parent_category                                           " +
						"					     and rs_c.rs_parent_category != priorr.rs_category)                                         " +
						"					 select distinct *,                                                                             " +
						"					   null REPORT_ID,                                                                                " +
						"					 	'' REPORT_TITLE,                                                                            " +
						"					 	'' FILTER_FLAG,                                                                             " +
						"					 	'' FILTER_REF_CODE,                                                                         " +
						"					 	0 NEXT_LEVEL,                                                                               " +
						"					 	'' GROUPING_FLAG,                                                                           " +
						"					 	'' Report_Type,                                                                             " +
						"					 	'' Template_ID,                                                                             " +
						"					 	'0' MAX_PERPAGE,                                                                            " +
						"					 	'' SCALING_FACTOR,                                                                          " +
						"					 	'' REPORT_ORIENTATION                                                                       " +
						"					 from rs_final_category                                                                         " +
						"					 union all                                                                                      " +
						"					 select                                                                                         " +
						"					   rs_rcl.rs_category rs_parent_category,                                                       " +
						"					   rs_c.rs_category_desc rs_par_category_desc,                                                  " +
						"					   rs.report_id rs_category,                                                                    " +
						"					   rs.report_title rs_category_desc,                                                            " +
						"					   'R' FRONT_END_DISPLAY_TYPE,                                                                  " +
						"					   5000 + rs_rcl.DISPLAY_ORDER xx_display_order,                                                " +
						"					     RS.REPORT_ID,                                                                              " +
						"					 	RS.REPORT_TITLE,                                                                            " +
						"					 	RS.FILTER_FLAG,                                                                             " +
						"					 	RS.FILTER_REF_CODE,                                                                         " +
						"					 	(SELECT ISNULL(MIN(SUBREPORT_SEQ),0) FROM PRD_REPORT_DETAILS WHERE REPORT_ID = RS.REPORT_ID) NEXT_LEVEL, " +
						"					 	RS.GROUPING_FLAG,																						 " +
						"					 	RS.Report_Type,                                                                                          " +
						"					 	RS.Template_ID,                                                                                          " +
						"					 	(SELECT VALUE FROM VISION_VARIABLES WHERE VARIABLE = 'PRD_REPORT_MAXROW') MAX_PERPAGE,                   " +
						"					 	RS.SCALING_FACTOR,                                                                                       " +
						"					 	(SELECT ISNULL(REPORT_ORIENTATION,'P') FROM PRD_REPORT_DETAILS PRD WHERE PRD.REPORT_ID= RS.REPORT_ID AND " +
						"					 	SUBREPORT_SEQ = (SELECT MIN(SUBREPORT_SEQ) FROM PRD_REPORT_DETAILS PR WHERE PR.REPORT_ID= RS.REPORT_ID)  " +
						"					 	) REPORT_ORIENTATION                                                                                     " +
						"					 from PRD_REPORT_MASTER rs,                                                                                  " +
						"					      PRD_REPORT_CAT_LINKER rs_rcl,                                                                          " +
						"					 	 PRD_REPORT_CATEGORIES rs_c,                                                                             " +
						"					 	 rs_access_v2 v1                                                                                         " +
						"					 Where rs.report_id = rs_rcl.report_id                                                                       " +
						"					   and rs_rcl.rs_category = rs_c.rs_category                                                                 " +
						"					   and rs_rcl.report_id = v1.report_id                                                                       " +
						"					   and rs_rcl.rs_category = v1.rs_category                                                                   " ;
				
			}
			
			if("UBA".equalsIgnoreCase(clientName)) { 
				Object args[] = {intCurrentUserId,intCurrentUserId,intCurrentUserId};
				tempPromptsList = getJdbcTemplate().query(query, args, getReportListMapper());
			} else {
				Object args[] = {intCurrentUserId};
				tempPromptsList = getJdbcTemplate().query(query, args, getReportListMapper());
			}
			return tempPromptsList;
		}
		catch(Exception ex){
			ex.printStackTrace();
			logger.error(((query==null)? "query is Null":query));
			strErrorDesc = ex.getMessage(); 
			throw buildRuntimeCustomException(getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION));
		}
	}
	protected RowMapper getReportListMapper(){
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
				vObject.setFilterFlag(rs.getString("FILTER_FLAG"));
				vObject.setFilterRefCode(rs.getString("FILTER_REF_CODE"));
				vObject.setCurrentLevel(rs.getString("NEXT_LEVEL").replaceAll(".0", ""));
				vObject.setNextLevel(rs.getString("NEXT_LEVEL").replaceAll(".0", ""));
				vObject.setGroupingFlag(rs.getString("GROUPING_FLAG"));
				vObject.setMaxRecords(ValidationUtil.isValid(rs.getInt("MAX_PERPAGE")) ? rs.getInt("MAX_PERPAGE") :5000);
				vObject.setReportType(rs.getString("Report_Type"));
				vObject.setTemplateId(rs.getString("Template_ID"));
				vObject.setScalingFactor(rs.getInt("SCALING_FACTOR"));
				vObject.setReportOrientation(rs.getString("REPORT_ORIENTATION"));
				return vObject;
			}
		};
		return mapper;
	}
	public ExceptionCode getFilterPromptWithHashVar(ReportFilterVb vObject, PrdQueryConfig prdQueryConfigVb, String type) {
	    setServiceDefaults();
	    ExceptionCode exceptionCode = new ExceptionCode();
	    strCurrentOperation = "Prompts";
	    try {
	        String sessionId = String.valueOf(System.currentTimeMillis());
	        PromptTreeVb promptTreeVb = getJdbcTemplate().execute((Connection con) -> {
	            try (CallableStatement cs = con.prepareCall("{call " + prdQueryConfigVb.getQueryProc() + "}")) {
	                int parameterCount = prdQueryConfigVb.getQueryProc().split("\\?").length - 1;
	                
	                if (parameterCount == 3) {
	                    cs.registerOutParameter(1, java.sql.Types.VARCHAR); // Filter String
	                    cs.registerOutParameter(2, java.sql.Types.VARCHAR); // Status
	                    cs.registerOutParameter(3, java.sql.Types.VARCHAR); // Error Msg
	                } else if (parameterCount == 2) {
	                    cs.registerOutParameter(1, java.sql.Types.VARCHAR); // Status
	                    cs.registerOutParameter(2, java.sql.Types.VARCHAR); // Error Msg
	                } else {
	                    throw new IllegalArgumentException("Invalid number of output parameters (expected 2 or 3)");
	                }

	                cs.execute();
	                PromptTreeVb result = new PromptTreeVb();
	                if (parameterCount == 3) {
	                    result.setFilterString(cs.getString(1));
	                    result.setStatus(cs.getString(2));
	                    result.setErrorMessage(cs.getString(3));
	                } else if (parameterCount == 2) {
	                    result.setStatus(cs.getString(1));
	                    result.setErrorMessage(cs.getString(2));
	                }
	                return result;
	            } 
	        });

	        if (promptTreeVb == null || !"0".equalsIgnoreCase(promptTreeVb.getStatus())) {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Problem in executing procedure: " +
	                (promptTreeVb != null ? promptTreeVb.getErrorMessage() : "Unknown error"));
	            return exceptionCode;
	        }
	        if ("0".equalsIgnoreCase(promptTreeVb.getStatus())) {
	        	String resultQuery = "SELECT FIELD_1, FIELD_2, FIELD_3, FIELD_4, PROMPT_ID FROM PROMPTS_STG WHERE VISION_ID = '"+intCurrentUserId+"' "
						+ "AND SESSION_ID= '"+vObject.getDateCreation()+"' AND PROMPT_ID = '"+vObject.getFilterSourceId()+"' ";

	            if ("TREE".equalsIgnoreCase(type)) {
	                vObject.setFilterString(promptTreeVb.getFilterString());
	                List<PromptTreeVb> tempPromptsList = getJdbcTemplate().query(resultQuery, 
	                        (rs, rowNum) -> {
	                            PromptTreeVb obj = new PromptTreeVb();
	                            obj.setField1(rs.getString("FIELD_1"));
	                            obj.setField2(rs.getString("FIELD_2"));
	                            obj.setField3(rs.getString("FIELD_3"));
	                            obj.setField4(rs.getString("FIELD_4"));
	                            obj.setPromptId(rs.getString("PROMPT_ID"));
	                            return obj;
	                        });

	                exceptionCode.setResponse(tempPromptsList);
	            } else {
	                resultQuery += " ORDER BY SORT_FIELD";
	                LinkedHashMap<String, String> comboValueMap = new LinkedHashMap<>();
	                exceptionCode = getReportPromptsFilterValue(prdQueryConfigVb, resultQuery);
	                if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION && exceptionCode.getResponse() != null) {
	                    comboValueMap = (LinkedHashMap<String, String>) exceptionCode.getResponse();
	                }
	                exceptionCode.setResponse(comboValueMap);
	            }

	            String deletionQuery = "DELETE FROM PROMPTS_STG WHERE VISION_ID = ? AND SESSION_ID= ? AND PROMPT_ID = ?";
	            getJdbcTemplate().update(deletionQuery, intCurrentUserId, vObject.getDateCreation(), vObject.getFilterSourceId());

	            exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        } else {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg(promptTreeVb.getErrorMessage());
	        }
	    } catch (Exception ex) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(ex.getMessage());
	    }
	    return exceptionCode;
	}

	public String getDependentPrompt(String reportId, String depPromptString){
		Object args[] = {reportId};
		return getJdbcTemplate().queryForObject("SELECT "+depPromptString+" FROM PRD_REPORT_MASTER  WHERE REPORT_ID = ?",
				args,String.class);
	}
	public String[] getKeyValue(String source){
		try {
			String[] arr = new String[3];
			Matcher regexMatcher = Pattern.compile("\\{(.*?):#(.*?)\\$@!(.*?)$").matcher(source);
			arr[0] = regexMatcher.find()? regexMatcher.group(1) :"";
			arr[1] = regexMatcher.group(2);
			arr[2] = regexMatcher.group(3);
			return arr;
		} catch (Exception e) {
			return null;
		}
	}
	@SuppressWarnings("unchecked")
	public List<ReportsVb> findServerCredentials(String enironmentVariable, String node, String serverName) throws DataAccessException {
		String sql ="";
		List<ReportsVb> collTemp = new ArrayList<>();
		try {
			//check
			if (!ValidationUtil.isValid(node)) {
				sql = "SELECT NODE_IP,NODE_USER, NODE_PWD FROM VISION_NODE_CREDENTIALS WHERE SERVER_ENVIRONMENT='"
						+ enironmentVariable + "' AND SERVER_NAME IN ('" + serverName + "')";
				Object args[] = {enironmentVariable};
			} else {
				sql = "SELECT NODE_IP,NODE_USER, NODE_PWD FROM VISION_NODE_CREDENTIALS WHERE SERVER_ENVIRONMENT='"
						+ enironmentVariable + "' AND NODE_NAME='" + node + "'";
				Object args[] = {enironmentVariable,node};
			}
			
			collTemp =  getJdbcTemplate().query(sql, getCredentialsMapper());
		}catch(Exception e) {
			e.printStackTrace();
		}
		return collTemp;
		
	}
	protected RowMapper getCredentialsMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportsVb reportsWriterVb = new ReportsVb();
				reportsWriterVb.setHostName(rs.getString("NODE_IP"));
				reportsWriterVb.setUserName(rs.getString("NODE_USER"));
				reportsWriterVb.setPassword(rs.getString("NODE_PWD"));
				/*if(ValidationUtil.isValid(reportsWriterVb.getPassword())){
					reportsWriterVb.setPassword(ValidationUtil.passwordDecrypt(reportsWriterVb.getPassword()));
				}*/
				reportsWriterVb.setPassword(reportsWriterVb.getPassword());
				return reportsWriterVb;
			}
		};
		return mapper;
	}
	public List<ReportStgVb> getReportsStgMaxData(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String totalQuery = "SELECT COUNT(1) FROM REPORTS_STG WHERE REPORT_ID = ? AND SESSION_ID= ? ORDER BY SORT_FIELD";
		Object args[] = {promptTree.getReportId(),promptTree.getSessionId()};
		promptTree.setTotalRows(getJdbcTemplate().queryForObject(totalQuery,args,Long.class));
		String query = new String("SELECT REPORT_ID, "
				 +" SESSION_ID, "
				 +"  CAPTION_COLUMN_1, " 
				 +" CAPTION_COLUMN_2, " 
				 +" CAPTION_COLUMN_3, " 
				 +" CAPTION_COLUMN_4, "
				 +" CAPTION_COLUMN_5, "   
				 +" trim(DATA_COLUMN_1) DATA_COLUMN_1,"
				 +" trim(DATA_COLUMN_2) DATA_COLUMN_2," 
				 +" trim(DATA_COLUMN_3) DATA_COLUMN_3,"
				 +" trim(DATA_COLUMN_4) DATA_COLUMN_4,"
				 +" trim(DATA_COLUMN_5) DATA_COLUMN_5, "
				 +" trim(DATA_COLUMN_6) DATA_COLUMN_6, "
				 +" trim(DATA_COLUMN_7) DATA_COLUMN_7, "
				 +" trim(DATA_COLUMN_8) DATA_COLUMN_8, "
				 +" trim(DATA_COLUMN_9) DATA_COLUMN_9, "
				 +" trim(DATA_COLUMN_10) DATA_COLUMN_10, " 
				 +" trim(DATA_COLUMN_11) DATA_COLUMN_11, "  
				 +" trim(DATA_COLUMN_12) DATA_COLUMN_12, " 
				 +" trim(DATA_COLUMN_13) DATA_COLUMN_13, " 
				 +" trim(DATA_COLUMN_14) DATA_COLUMN_14, " 
				 +" trim(DATA_COLUMN_15) DATA_COLUMN_15, " 
				 +" trim(DATA_COLUMN_16) DATA_COLUMN_16, " 
				 +" trim(DATA_COLUMN_17) DATA_COLUMN_17, " 
				 +" trim(DATA_COLUMN_18) DATA_COLUMN_18, " 
				 +" trim(DATA_COLUMN_19) DATA_COLUMN_19, "  
				 +" trim(DATA_COLUMN_20) DATA_COLUMN_20, " 
				 +" trim(DATA_COLUMN_21) DATA_COLUMN_21, " 
				 +" trim(DATA_COLUMN_22) DATA_COLUMN_22, " 
				 +" trim(DATA_COLUMN_23) DATA_COLUMN_23, " 
				 +" trim(DATA_COLUMN_24) DATA_COLUMN_24, " 
				 +" trim(DATA_COLUMN_25) DATA_COLUMN_25, " 
				 +" trim(DATA_COLUMN_26) DATA_COLUMN_26, " 
				 +" trim(DATA_COLUMN_27) DATA_COLUMN_27, "  
				 +" trim(DATA_COLUMN_28) DATA_COLUMN_28, " 
				 +" trim(DATA_COLUMN_29) DATA_COLUMN_29, " 
				 +" trim(DATA_COLUMN_30) DATA_COLUMN_30, " 
				 +" trim(DATA_COLUMN_31) DATA_COLUMN_31, " 
				 +" trim(DATA_COLUMN_32) DATA_COLUMN_32, " 
				 +" trim(DATA_COLUMN_33) DATA_COLUMN_33, " 
				 +" trim(DATA_COLUMN_34) DATA_COLUMN_34, " 
				 +" trim(DATA_COLUMN_35) DATA_COLUMN_35, "  
				 +" trim(DATA_COLUMN_36) DATA_COLUMN_36, " 
				 +" trim(DATA_COLUMN_37) DATA_COLUMN_37, " 
				 +" trim(DATA_COLUMN_38) DATA_COLUMN_38, " 
				 +" trim(DATA_COLUMN_39) DATA_COLUMN_39, " 
				 +" trim(DATA_COLUMN_40) DATA_COLUMN_40, "
				 +" FORMAT_TYPE, "
				 +" DD_KEY_ID,   "
				 +" DD_KEY_VALUE, " 
				 +" DD_KEY_LABEL " 
				 +" FROM REPORTS_STG "
				 +" WHERE REPORT_ID = ? "
				 +" AND SESSION_ID= ? "
				 +" ORDER BY SORT_FIELD");
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getReportsStgMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}	
	private RowMapper getReportsStgMapper(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportStgVb reportStgVb = new ReportStgVb();
				reportStgVb.setReportId(rs.getString("REPORT_ID"));
				reportStgVb.setSessionId(rs.getString("SESSION_ID"));
				reportStgVb.setCaptionColumn1(rs.getString("CAPTION_COLUMN_1"));
				reportStgVb.setCaptionColumn2(rs.getString("CAPTION_COLUMN_2"));
				reportStgVb.setCaptionColumn3(rs.getString("CAPTION_COLUMN_3"));
				reportStgVb.setCaptionColumn4(rs.getString("CAPTION_COLUMN_4"));
				reportStgVb.setCaptionColumn5(rs.getString("CAPTION_COLUMN_5"));
				reportStgVb.setDataColumn1(rs.getString("DATA_COLUMN_1"));
				reportStgVb.setDataColumn2(rs.getString("DATA_COLUMN_2"));
				reportStgVb.setDataColumn3(rs.getString("DATA_COLUMN_3"));
				reportStgVb.setDataColumn4(rs.getString("DATA_COLUMN_4"));
				reportStgVb.setDataColumn5(rs.getString("DATA_COLUMN_5"));
				reportStgVb.setDataColumn6(rs.getString("DATA_COLUMN_6"));
				reportStgVb.setDataColumn7(rs.getString("DATA_COLUMN_7"));
				reportStgVb.setDataColumn8(rs.getString("DATA_COLUMN_8"));
				reportStgVb.setDataColumn9(rs.getString("DATA_COLUMN_9"));
				reportStgVb.setDataColumn10(rs.getString("DATA_COLUMN_10"));
				reportStgVb.setDataColumn11(rs.getString("DATA_COLUMN_11"));
				reportStgVb.setDataColumn12(rs.getString("DATA_COLUMN_12"));
				reportStgVb.setDataColumn13(rs.getString("DATA_COLUMN_13"));
				reportStgVb.setDataColumn14(rs.getString("DATA_COLUMN_14"));
				reportStgVb.setDataColumn15(rs.getString("DATA_COLUMN_15"));
				reportStgVb.setDataColumn16(rs.getString("DATA_COLUMN_16"));
				reportStgVb.setDataColumn17(rs.getString("DATA_COLUMN_17"));
				reportStgVb.setDataColumn18(rs.getString("DATA_COLUMN_18"));
				reportStgVb.setDataColumn19(rs.getString("DATA_COLUMN_19"));
				reportStgVb.setDataColumn20(rs.getString("DATA_COLUMN_20"));
				reportStgVb.setDataColumn21(rs.getString("DATA_COLUMN_21"));
				reportStgVb.setDataColumn22(rs.getString("DATA_COLUMN_22"));
				reportStgVb.setDataColumn23(rs.getString("DATA_COLUMN_23"));
				reportStgVb.setDataColumn24(rs.getString("DATA_COLUMN_24"));
				reportStgVb.setDataColumn25(rs.getString("DATA_COLUMN_25"));
				reportStgVb.setDataColumn26(rs.getString("DATA_COLUMN_26"));
				reportStgVb.setDataColumn27(rs.getString("DATA_COLUMN_27"));
				reportStgVb.setDataColumn28(rs.getString("DATA_COLUMN_28"));
				reportStgVb.setDataColumn29(rs.getString("DATA_COLUMN_29"));
				reportStgVb.setDataColumn30(rs.getString("DATA_COLUMN_30"));
				reportStgVb.setDataColumn31(rs.getString("DATA_COLUMN_31"));
				reportStgVb.setDataColumn32(rs.getString("DATA_COLUMN_32"));
				reportStgVb.setDataColumn33(rs.getString("DATA_COLUMN_33"));
				reportStgVb.setDataColumn34(rs.getString("DATA_COLUMN_34"));
				reportStgVb.setDataColumn35(rs.getString("DATA_COLUMN_35"));
				reportStgVb.setDataColumn36(rs.getString("DATA_COLUMN_36"));
				reportStgVb.setDataColumn37(rs.getString("DATA_COLUMN_37"));
				reportStgVb.setDataColumn38(rs.getString("DATA_COLUMN_38"));
				reportStgVb.setDataColumn39(rs.getString("DATA_COLUMN_39"));
				reportStgVb.setDataColumn40(rs.getString("DATA_COLUMN_40"));
				reportStgVb.setFormatType(rs.getString("FORMAT_TYPE"));
				if(rs.getString("DD_KEY_ID")!=null)
					reportStgVb.setDdKeyFieldId(rs.getString("DD_KEY_ID"));
				else
					reportStgVb.setDdKeyFieldId("");
				if(rs.getString("DD_KEY_VALUE")!=null)
					reportStgVb.setDdKeyFieldValue(rs.getString("DD_KEY_VALUE"));
				else
					reportStgVb.setDdKeyFieldValue("");
				if(rs.getString("DD_KEY_LABEL")!=null)
					reportStgVb.setDdKeyFieldLabel(rs.getString("DD_KEY_LABEL"));
				else
					reportStgVb.setDdKeyFieldLabel("");

				return reportStgVb;
			}
		};
		return mapper;
	}
	public int getMaxOfRowsInHeader(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String("SELECT max(LABEL_ROW_NUM) FROM COLUMN_HEADERS_STG WHERE REPORT_ID = ? AND SESSION_ID=? ");
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().queryForObject(query, params,Integer.class);
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return 1;
		}
	}
	public int getMaxOfColumCountInHeader(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String("SELECT MAX(LABEL_COL_NUM) FROM COLUMN_HEADERS_STG WHERE REPORT_ID = ? AND SESSION_ID=? ");
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().queryForObject(query, params,Integer.class);
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return 1;
		}
	}
	public List<ReportStgVb> getReportsOtherData(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String(
				 "SELECT REPORT_ID, "
				 +" SESSION_ID, "
				 +"  KEY_COLUMN, " 
				 +" VALUE_COLUMN_1, " 
				 +" VALUE_COLUMN_2, " 
				 +" SORT_FIELD FROM REPORTS_STG_OTHER WHERE REPORT_ID = ? "
					+ "AND SESSION_ID=? order by SORT_FIELD, KEY_COLUMN "); 
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getReportsOtherData());
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}
	private RowMapper getReportsOtherData(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportStgVb reportStgVb = new ReportStgVb();
				reportStgVb.setReportId(rs.getString("REPORT_ID"));
				reportStgVb.setSessionId(rs.getString("SESSION_ID"));
				reportStgVb.setCaptionColumn1(rs.getString("KEY_COLUMN"));
				if(rs.getString("VALUE_COLUMN_1") != null)
					reportStgVb.setDataColumn1(rs.getString("VALUE_COLUMN_1"));
				else
					reportStgVb.setDataColumn1("___________");
				if(rs.getString("VALUE_COLUMN_2") != null)
					reportStgVb.setDataColumn2(rs.getString("VALUE_COLUMN_2"));
				else 
					reportStgVb.setDataColumn2("___________");

				return reportStgVb;
			}
		};
		return mapper;
	}
	//Family Bank - Word Format CBK
	public List<ColumnHeadersVb> getColumnHeaderForCbkWork(PromptTreeVb promptTreeVb) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String(" SELECT REPORT_ID,                           "+
				"          SESSION_ID,                                          "+
				"          LABEL_ROW_NUM,                                       "+
				"          (SELECT MAX (t2.Label_Row_Num)                       "+
				"             FROM column_Headers_stg t2                        "+
				"            WHERE     t2.REPORT_ID = t1.Report_ID              "+
				"                  AND t2.SESSION_ID = t1.Session_Id            "+
				"                  AND t2.Label_Col_Num = t1.Label_Col_Num)     "+
				"             Max_Row,                                          "+
				"          LABEL_COL_NUM,                                       "+
				"          CAPTION,                                             "+
				"          COLUMN_WIDTH,                                        "+
				"          COL_TYPE,                                            "+
				"          ROW_SPAN,                                            "+
				"          COL_SPAN,                                            "+
				"          NUMERIC_COLUMN_NO,                                   "+
				"          UPPER (DB_COLUMN) DB_COLUMN,                         "+
				"          COLUMN_WIDTH,                                        "+
				"          SUM_FLAG,                                            "+
				"          DRILLDOWN_LABEL_FLAG,                                "+
				"          SCALING,                                             "+
				"          DECIMAL_CNT,                                         "+
				"          GROUPING_FLAG,                                       "+
				"          COLOR_DIFF                                           "+
				"     FROM "+promptTreeVb.getColumnHeaderTable()+" t1           "+
				"    WHERE REPORT_ID = ? AND SESSION_ID = ? 					"+
				" ORDER BY LABEL_ROW_NUM,LABEL_COL_NUM                         ");
		
		//check
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTreeVb.getReportId();
		params[1] = promptTreeVb.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getColumnHeadersTableMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}
	
	public List<ColumnHeadersVb> getColumnHeadersCBWord(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String("SELECT REPORT_ID, SESSION_ID, LABEL_ROW_NUM, LABEL_COL_NUM, CAPTION, COLUMN_WIDTH, COL_TYPE, ROW_SPAN, COL_SPAN, NUMERIC_COLUMN_NO, DB_COLUMN " +
				"FROM COLUMN_HEADERS_STG WHERE REPORT_ID = ? AND SESSION_ID=? ORDER BY 3,4");
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getColumnHeadersMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}	
	private RowMapper getColumnHeadersMapper(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ColumnHeadersVb columnHeadersVb = new ColumnHeadersVb();
				columnHeadersVb.setReportId(rs.getString("REPORT_ID"));
				columnHeadersVb.setSessionId(rs.getString("SESSION_ID"));
				columnHeadersVb.setLabelRowNum(rs.getInt("LABEL_ROW_NUM"));
				columnHeadersVb.setLabelColNum(rs.getInt("LABEL_COL_NUM"));
				columnHeadersVb.setCaption(rs.getString("CAPTION"));
//				columnHeadersVb.setColumnWidth(rs.getLong("COLUMN_WIDTH"));
				columnHeadersVb.setColType(rs.getString("COL_TYPE"));
				columnHeadersVb.setRowSpanNum(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setRowspan(rs.getInt("ROW_SPAN"));
				columnHeadersVb.setNumericColumnNo(rs.getInt("NUMERIC_COLUMN_NO"));
				columnHeadersVb.setColSpanNum(rs.getInt("COL_SPAN"));
				columnHeadersVb.setColspan(rs.getInt("COL_SPAN"));
				columnHeadersVb.setDbColumnName(rs.getString("DB_COLUMN"));
				return columnHeadersVb;
			}
		};
		return mapper;
	}
	public List<ReportStgVb> getReportsStgDataCBWord(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String(
						 "SELECT REPORT_ID, "
						 +" SESSION_ID, "
						 +"  CAPTION_COLUMN_1, " 
						 +" CAPTION_COLUMN_2, " 
						 +" CAPTION_COLUMN_3, " 
						 +" CAPTION_COLUMN_4, "
						 +" CAPTION_COLUMN_5, "   
						 +" trim(DATA_COLUMN_1) DATA_COLUMN_1,"
						 +" trim(DATA_COLUMN_2) DATA_COLUMN_2," 
						 +" trim(DATA_COLUMN_3) DATA_COLUMN_3,"
						 +" trim(DATA_COLUMN_4) DATA_COLUMN_4,"
						 +" trim(DATA_COLUMN_5) DATA_COLUMN_5, "
						 +" trim(DATA_COLUMN_6) DATA_COLUMN_6, "
						 +" trim(DATA_COLUMN_7) DATA_COLUMN_7, "
						 +" trim(DATA_COLUMN_8) DATA_COLUMN_8, "
						 +" trim(DATA_COLUMN_9) DATA_COLUMN_9, "
						 +" trim(DATA_COLUMN_10) DATA_COLUMN_10, " 
						 +" trim(DATA_COLUMN_11) DATA_COLUMN_11, "  
						 +" trim(DATA_COLUMN_12) DATA_COLUMN_12, " 
						 +" trim(DATA_COLUMN_13) DATA_COLUMN_13, " 
						 +" trim(DATA_COLUMN_14) DATA_COLUMN_14, " 
						 +" trim(DATA_COLUMN_15) DATA_COLUMN_15, " 
						 +" trim(DATA_COLUMN_16) DATA_COLUMN_16, " 
						 +" trim(DATA_COLUMN_17) DATA_COLUMN_17, " 
						 +" trim(DATA_COLUMN_18) DATA_COLUMN_18, " 
						 +" trim(DATA_COLUMN_19) DATA_COLUMN_19, "  
						 +" trim(DATA_COLUMN_20) DATA_COLUMN_20, " 
						 +" trim(DATA_COLUMN_21) DATA_COLUMN_21, " 
						 +" trim(DATA_COLUMN_22) DATA_COLUMN_22, " 
						 +" trim(DATA_COLUMN_23) DATA_COLUMN_23, " 
						 +" trim(DATA_COLUMN_24) DATA_COLUMN_24, " 
						 +" trim(DATA_COLUMN_25) DATA_COLUMN_25, " 
						 +" trim(DATA_COLUMN_26) DATA_COLUMN_26, " 
						 +" trim(DATA_COLUMN_27) DATA_COLUMN_27, "  
						 +" trim(DATA_COLUMN_28) DATA_COLUMN_28, " 
						 +" trim(DATA_COLUMN_29) DATA_COLUMN_29, " 
						 +" trim(DATA_COLUMN_30) DATA_COLUMN_30, " 
						 +" trim(DATA_COLUMN_31) DATA_COLUMN_31, " 
						 +" trim(DATA_COLUMN_32) DATA_COLUMN_32, " 
						 +" trim(DATA_COLUMN_33) DATA_COLUMN_33, " 
						 +" trim(DATA_COLUMN_34) DATA_COLUMN_34, " 
						 +" trim(DATA_COLUMN_35) DATA_COLUMN_35, "  
						 +" trim(DATA_COLUMN_36) DATA_COLUMN_36, " 
						 +" trim(DATA_COLUMN_37) DATA_COLUMN_37, " 
						 +" trim(DATA_COLUMN_38) DATA_COLUMN_38, " 
						 +" trim(DATA_COLUMN_39) DATA_COLUMN_39, " 
						 +" trim(DATA_COLUMN_40) DATA_COLUMN_40, "
						 +" FORMAT_TYPE, "
						 +" DD_KEY_ID,   "
						 +" DD_KEY_VALUE, " 
						 +" DD_KEY_LABEL " 
						 +" FROM REPORTS_STG "
						 +" WHERE REPORT_ID = ? "
						 +" AND SESSION_ID= ? "
						 +" ORDER BY SORT_FIELD");
				
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getReportsStgMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
		
	}
	
	public List<CbWordDocumentStgVb> getWordDocmentData(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String("SELECT REPORT_ID, SESSION_ID, TEXT_ORDER, TEXT_TYPE_AT, "
				+ "TEXT_TYPE, TEXT_CONTENT, PAGE_NUMBER, STARTING_INDEX, FONT_NAME, "
				+ "FONT_SIZE, FONT_COLOUR, TEXT_HIGHLIGHT_COLOUR, EMPHASIS_TYPE_AT, "
				+ "EMPHASIS_TYPE, ALIGNMENT_TYPE_AT, ALIGNMENT_TYPE, "
				+ "LINE_BREAK_COUNT, "
				+ "LINE_SPACING, INDENT_COUNT, NEW_PAGE, TABLE_REPORT_ID, TABLE_SESSION_ID, CAPTION_COL_CNT " + 
				 " FROM WORD_DOC_STG WHERE REPORT_ID = ? AND SESSION_ID=? ORDER BY REPORT_ID, SESSION_ID, TEXT_ORDER "); 
				
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			return getJdbcTemplate().query(query, params, getWordDocmentDataMapper());
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}
	private RowMapper getWordDocmentDataMapper(){
		RowMapper mapper = new RowMapper(){
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				CbWordDocumentStgVb vObject = new CbWordDocumentStgVb();
				if(rs.getString("REPORT_ID")!= null){ 
					vObject.setReportId(rs.getString("REPORT_ID"));
				}else{
					vObject.setReportId("");
				}
				if(rs.getString("SESSION_ID")!= null){ 
					vObject.setSessionId(rs.getString("SESSION_ID"));
				}else{
					vObject.setSessionId("");
				}
				vObject.setTextOrder(rs.getInt("TEXT_ORDER"));
				vObject.setTextTypeAt(rs.getInt("TEXT_TYPE_AT"));
				if(rs.getString("TEXT_TYPE")!= null){ 
					vObject.setTextType(rs.getString("TEXT_TYPE"));
				}else{
					vObject.setTextType("");
				}
				if(rs.getString("TEXT_CONTENT")!= null){ 
					vObject.setTextContent(rs.getString("TEXT_CONTENT"));
				}else{
					vObject.setTextContent("");
				}
				vObject.setPageNumber(rs.getInt("PAGE_NUMBER"));
				vObject.setStartingIndex(rs.getInt("STARTING_INDEX"));
				if(rs.getString("FONT_NAME")!= null){ 
					vObject.setFontName(rs.getString("FONT_NAME"));
				}else{
					vObject.setFontName("");
				}
				vObject.setFontSize(rs.getInt("FONT_SIZE"));
				if(rs.getString("FONT_COLOUR")!= null){ 
					vObject.setFontColour(rs.getString("FONT_COLOUR"));
				}else{
					vObject.setFontColour("");
				}
				if(rs.getString("TEXT_HIGHLIGHT_COLOUR")!= null){ 
					vObject.setTextHighlightColour(rs.getString("TEXT_HIGHLIGHT_COLOUR"));
				}else{
					vObject.setTextHighlightColour("");
				}
				vObject.setEmphasisTypeAt(rs.getInt("EMPHASIS_TYPE_AT"));
				if(rs.getString("EMPHASIS_TYPE")!= null){ 
					vObject.setEmphasisType(rs.getString("EMPHASIS_TYPE"));
				}else{
					vObject.setEmphasisType("");
				}
				vObject.setAlignmentTypeAt(rs.getInt("ALIGNMENT_TYPE_AT"));
				if(rs.getString("ALIGNMENT_TYPE")!= null){ 
					vObject.setAlignmentType(rs.getString("ALIGNMENT_TYPE"));
				}else{
					vObject.setAlignmentType("");
				}
				if(rs.getString("NEW_PAGE")!= null){ 
					vObject.setNewPage(rs.getString("NEW_PAGE"));
				}else{
					vObject.setNewPage("");
				}
				vObject.setLineBreakCount(rs.getInt("LINE_BREAK_COUNT"));
				vObject.setLineSpacing(rs.getInt("LINE_SPACING"));
				vObject.setIndentCount(rs.getInt("INDENT_COUNT"));
				if("TABLE".equalsIgnoreCase(vObject.getTextType())) {
					vObject.setReportId(rs.getString("TABLE_REPORT_ID"));
					vObject.setSessionId(rs.getString("TABLE_SESSION_ID"));
					vObject.setLineSpacing(rs.getInt("CAPTION_COL_CNT"));
				}
				return vObject;
			}
		};
		return mapper;
	}

	public List<ColumnHeadersWordVb> getColumnHeaderForCbWord(PromptTreeVb promptTreeVb) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
		String query = new String(" SELECT REPORT_ID,                           "+
				"          SESSION_ID,                                          "+
				"          LABEL_ROW_NUM,                                       "+
				"          (SELECT MAX (t2.Label_Row_Num)                       "+
				"             FROM COLUMN_HEADERS_STG_WORD t2                        "+
				"            WHERE     t2.REPORT_ID = t1.Report_ID              "+
				"                  AND t2.SESSION_ID = t1.Session_Id            "+
				"                  AND t2.Label_Col_Num = t1.Label_Col_Num)     "+
				"             Max_Row,                                          "+
				"          (SELECT MAX (t2.Label_Col_Num)                       "+
				"             FROM COLUMN_HEADERS_STG_WORD t2                        "+
				"            WHERE     t2.REPORT_ID = t1.Report_ID              "+
				"                  AND t2.SESSION_ID = t1.Session_Id            "+
				"                  AND t2.Label_row_Num = t1.Label_row_Num)     "+
				"             Max_Col,                                          "+				
				"          LABEL_COL_NUM,                                       "+
				"          CAPTION,                                             "+
				"          COLUMN_WIDTH,                                        "+
				"          COL_TYPE,                                            "+
				"          ROW_SPAN,                                            "+
				"          COL_SPAN,                                            "+
				"          NUMERIC_COLUMN_NO,                                   "+
				"          UPPER (DB_COLUMN) DB_COLUMN,                         "+
				"          COLUMN_WIDTH,                                        "+
				"          SUM_FLAG,                                            "+
				"          DRILLDOWN_LABEL_FLAG,                                "+
				"          SCALING,                                             "+
				"          DECIMAL_CNT,                                         "+
				"          GROUPING_FLAG,                                       "+
				"          COLOR_DIFF, FONT_NAME, FONT_SIZE, FONT_COLOUR, TEXT_HIGHLIGHT_COLOUR, EMPHASIS_TYPE_AT, EMPHASIS_TYPE, ALIGNMENT_TYPE_AT, ALIGNMENT_TYPE "+
				"     FROM COLUMN_HEADERS_STG_WORD t1           "+
				"    WHERE REPORT_ID = ? AND SESSION_ID = ? 					"+
				" ORDER BY LABEL_ROW_NUM,LABEL_COL_NUM                         ");
		
		
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTreeVb.getReportId();
		params[1] = promptTreeVb.getSessionId();
		try{
			RowMapper mapper = new RowMapper(){
				public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
					ColumnHeadersWordVb columnHeadersVb = new ColumnHeadersWordVb();
					columnHeadersVb.setReportId(rs.getString("REPORT_ID"));
					columnHeadersVb.setSessionId(rs.getString("SESSION_ID"));
					columnHeadersVb.setLabelRowNum(rs.getInt("LABEL_ROW_NUM"));
					int maxRow = rs.getInt("MAX_ROW");
					int maxCol = rs.getInt("Max_Col");
					columnHeadersVb.setLabelColNum(rs.getInt("LABEL_COL_NUM"));
					columnHeadersVb.setCaption(rs.getString("CAPTION"));
					columnHeadersVb.setColType(rs.getString("COL_TYPE"));
					columnHeadersVb.setRowSpanNum(rs.getInt("ROW_SPAN"));
					columnHeadersVb.setRowspan(rs.getInt("ROW_SPAN"));
					columnHeadersVb.setNumericColumnNo(rs.getInt("NUMERIC_COLUMN_NO"));
					columnHeadersVb.setColSpanNum(rs.getInt("COL_SPAN"));
					columnHeadersVb.setColspan(rs.getInt("COL_SPAN"));
					columnHeadersVb.setDbColumnName(rs.getString("DB_COLUMN"));
					
					if(!ValidationUtil.isValid(columnHeadersVb.getDbColumnName()))
						columnHeadersVb.setDbColumnName(columnHeadersVb.getCaption().toUpperCase());
					if(columnHeadersVb.getLabelRowNum() < maxRow) {
						columnHeadersVb.setDbColumnName("NA");
					}
					columnHeadersVb.setMaxRowNum(maxRow);
					columnHeadersVb.setMaxColNum(maxCol);
					
					columnHeadersVb.setColumnWidth(rs.getString("COLUMN_WIDTH"));
					columnHeadersVb.setSumFlag(rs.getString("SUM_FLAG"));
					String drillDownLabel = rs.getString("DRILLDOWN_LABEL_FLAG");
					if (ValidationUtil.isValid(drillDownLabel) && "Y".equalsIgnoreCase(drillDownLabel)) {
						columnHeadersVb.setDrillDownLabel(true);
					} else {
						columnHeadersVb.setDrillDownLabel(false);
					}
					columnHeadersVb.setScaling(rs.getString("SCALING"));
					columnHeadersVb.setDecimalCnt(rs.getString("DECIMAL_CNT"));
					columnHeadersVb.setGroupingFlag(rs.getString("GROUPING_FLAG"));
					if(ValidationUtil.isValid(rs.getString("COLOR_DIFF")))
						columnHeadersVb.setColorDiff(rs.getString("COLOR_DIFF"));
					
					
					if(rs.getString("FONT_NAME")!= null){ 
						columnHeadersVb.setFontName(rs.getString("FONT_NAME"));
					}else{
						columnHeadersVb.setFontName("Times New Roman");
					}
					columnHeadersVb.setFontSize(rs.getInt("FONT_SIZE"));
					if(rs.getString("FONT_COLOUR")!= null){ 
						columnHeadersVb.setFontColor(rs.getString("FONT_COLOUR"));
					}else{
						columnHeadersVb.setFontColor("");
					}
					if(rs.getString("TEXT_HIGHLIGHT_COLOUR")!= null){ 
						columnHeadersVb.setTextHighlightColour(rs.getString("TEXT_HIGHLIGHT_COLOUR"));
					}else{
						columnHeadersVb.setTextHighlightColour("");
					}
					if(rs.getString("EMPHASIS_TYPE")!= null){ 
						columnHeadersVb.setEmphasisType(rs.getString("EMPHASIS_TYPE"));
					}
					if(rs.getString("ALIGNMENT_TYPE")!= null){ 
						columnHeadersVb.setAlignmentType(rs.getString("ALIGNMENT_TYPE"));
					}else{
						columnHeadersVb.setAlignmentType("LEFT");
					}
					
					/*String groupingFlag = rs.getString("GROUPING_FLAG");
					if (ValidationUtil.isValid(groupingFlag) && "Y".equalsIgnoreCase(groupingFlag)) {
						columnHeadersVb.setGroupingFlag(true);
					} else {
						columnHeadersVb.setGroupingFlag(false);
					}*/
					return columnHeadersVb;
				}
			};
			return getJdbcTemplate().query(query, params, mapper);
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}

	public List<ReportStgVb> getReportsStgForWord(PromptTreeVb promptTree) {
		setServiceDefaults();
		int intKeyFieldsCount = 2;
//		String totalQuery = "SELECT COUNT(1) FROM REPORTS_STG WHERE REPORT_ID = '"+promptTree.getReportId()+"' AND SESSION_ID= '"+promptTree.getSessionId()+"' ORDER BY SORT_FIELD";
//		promptTree.setTotalRows(getJdbcTemplate().queryForObject(totalQuery,Long.class));
		String query = new String("SELECT REPORT_ID, "
				 +" SESSION_ID, "
				 +"  CAPTION_COLUMN_1, " 
				 +" CAPTION_COLUMN_2, " 
				 +" CAPTION_COLUMN_3, " 
				 +" CAPTION_COLUMN_4, "
				 +" CAPTION_COLUMN_5, "   
				 +" trim(DATA_COLUMN_1) DATA_COLUMN_1,"
				 +" trim(DATA_COLUMN_2) DATA_COLUMN_2," 
				 +" trim(DATA_COLUMN_3) DATA_COLUMN_3,"
				 +" trim(DATA_COLUMN_4) DATA_COLUMN_4,"
				 +" trim(DATA_COLUMN_5) DATA_COLUMN_5, "
				 +" trim(DATA_COLUMN_6) DATA_COLUMN_6, "
				 +" trim(DATA_COLUMN_7) DATA_COLUMN_7, "
				 +" trim(DATA_COLUMN_8) DATA_COLUMN_8, "
				 +" trim(DATA_COLUMN_9) DATA_COLUMN_9, "
				 +" trim(DATA_COLUMN_10) DATA_COLUMN_10, " 
				 +" trim(DATA_COLUMN_11) DATA_COLUMN_11, "  
				 +" trim(DATA_COLUMN_12) DATA_COLUMN_12, " 
				 +" trim(DATA_COLUMN_13) DATA_COLUMN_13, " 
				 +" trim(DATA_COLUMN_14) DATA_COLUMN_14, " 
				 +" trim(DATA_COLUMN_15) DATA_COLUMN_15, " 
				 +" trim(DATA_COLUMN_16) DATA_COLUMN_16, " 
				 +" trim(DATA_COLUMN_17) DATA_COLUMN_17, " 
				 +" trim(DATA_COLUMN_18) DATA_COLUMN_18, " 
				 +" trim(DATA_COLUMN_19) DATA_COLUMN_19, "  
				 +" trim(DATA_COLUMN_20) DATA_COLUMN_20, " 
				 +" trim(DATA_COLUMN_21) DATA_COLUMN_21, " 
				 +" trim(DATA_COLUMN_22) DATA_COLUMN_22, " 
				 +" trim(DATA_COLUMN_23) DATA_COLUMN_23, " 
				 +" trim(DATA_COLUMN_24) DATA_COLUMN_24, " 
				 +" trim(DATA_COLUMN_25) DATA_COLUMN_25, " 
				 +" trim(DATA_COLUMN_26) DATA_COLUMN_26, " 
				 +" trim(DATA_COLUMN_27) DATA_COLUMN_27, "  
				 +" trim(DATA_COLUMN_28) DATA_COLUMN_28, " 
				 +" trim(DATA_COLUMN_29) DATA_COLUMN_29, " 
				 +" trim(DATA_COLUMN_30) DATA_COLUMN_30, " 
				 +" trim(DATA_COLUMN_31) DATA_COLUMN_31, " 
				 +" trim(DATA_COLUMN_32) DATA_COLUMN_32, " 
				 +" trim(DATA_COLUMN_33) DATA_COLUMN_33, " 
				 +" trim(DATA_COLUMN_34) DATA_COLUMN_34, " 
				 +" trim(DATA_COLUMN_35) DATA_COLUMN_35, "  
				 +" trim(DATA_COLUMN_36) DATA_COLUMN_36, " 
				 +" trim(DATA_COLUMN_37) DATA_COLUMN_37, " 
				 +" trim(DATA_COLUMN_38) DATA_COLUMN_38, " 
				 +" trim(DATA_COLUMN_39) DATA_COLUMN_39, " 
				 +" trim(DATA_COLUMN_40) DATA_COLUMN_40, "
				 +" FORMAT_TYPE, "
				 +" DD_KEY_ID,   "
				 +" DD_KEY_VALUE, " 
				 +" DD_KEY_LABEL"
//				 + ", FONT_NAME, FONT_SIZE, FONT_COLOUR, TEXT_HIGHLIGHT_COLOUR, EMPHASIS_TYPE_AT, EMPHASIS_TYPE, ALIGNMENT_TYPE_AT, ALIGNMENT_TYPE " 
				 +" FROM REPORTS_STG_WORD "
				 +" WHERE REPORT_ID = ? "
				 +" AND SESSION_ID= ? "
				 +" ORDER BY SORT_FIELD");
		
		Object params[] = new Object[intKeyFieldsCount];
		params[0] = promptTree.getReportId();
		params[1] = promptTree.getSessionId();
		try{
			RowMapper mapper = new RowMapper(){
				public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
					ReportStgVb reportStgVb = new ReportStgVb();
					reportStgVb.setReportId(rs.getString("REPORT_ID"));
					reportStgVb.setSessionId(rs.getString("SESSION_ID"));
					reportStgVb.setCaptionColumn1(rs.getString("CAPTION_COLUMN_1"));
					reportStgVb.setCaptionColumn2(rs.getString("CAPTION_COLUMN_2"));
					reportStgVb.setCaptionColumn3(rs.getString("CAPTION_COLUMN_3"));
					reportStgVb.setCaptionColumn4(rs.getString("CAPTION_COLUMN_4"));
					reportStgVb.setCaptionColumn5(rs.getString("CAPTION_COLUMN_5"));
					reportStgVb.setDataColumn1(rs.getString("DATA_COLUMN_1"));
					reportStgVb.setDataColumn2(rs.getString("DATA_COLUMN_2"));
					reportStgVb.setDataColumn3(rs.getString("DATA_COLUMN_3"));
					reportStgVb.setDataColumn4(rs.getString("DATA_COLUMN_4"));
					reportStgVb.setDataColumn5(rs.getString("DATA_COLUMN_5"));
					reportStgVb.setDataColumn6(rs.getString("DATA_COLUMN_6"));
					reportStgVb.setDataColumn7(rs.getString("DATA_COLUMN_7"));
					reportStgVb.setDataColumn8(rs.getString("DATA_COLUMN_8"));
					reportStgVb.setDataColumn9(rs.getString("DATA_COLUMN_9"));
					reportStgVb.setDataColumn10(rs.getString("DATA_COLUMN_10"));
					reportStgVb.setDataColumn11(rs.getString("DATA_COLUMN_11"));
					reportStgVb.setDataColumn12(rs.getString("DATA_COLUMN_12"));
					reportStgVb.setDataColumn13(rs.getString("DATA_COLUMN_13"));
					reportStgVb.setDataColumn14(rs.getString("DATA_COLUMN_14"));
					reportStgVb.setDataColumn15(rs.getString("DATA_COLUMN_15"));
					reportStgVb.setDataColumn16(rs.getString("DATA_COLUMN_16"));
					reportStgVb.setDataColumn17(rs.getString("DATA_COLUMN_17"));
					reportStgVb.setDataColumn18(rs.getString("DATA_COLUMN_18"));
					reportStgVb.setDataColumn19(rs.getString("DATA_COLUMN_19"));
					reportStgVb.setDataColumn20(rs.getString("DATA_COLUMN_20"));
					reportStgVb.setDataColumn21(rs.getString("DATA_COLUMN_21"));
					reportStgVb.setDataColumn22(rs.getString("DATA_COLUMN_22"));
					reportStgVb.setDataColumn23(rs.getString("DATA_COLUMN_23"));
					reportStgVb.setDataColumn24(rs.getString("DATA_COLUMN_24"));
					reportStgVb.setDataColumn25(rs.getString("DATA_COLUMN_25"));
					reportStgVb.setDataColumn26(rs.getString("DATA_COLUMN_26"));
					reportStgVb.setDataColumn27(rs.getString("DATA_COLUMN_27"));
					reportStgVb.setDataColumn28(rs.getString("DATA_COLUMN_28"));
					reportStgVb.setDataColumn29(rs.getString("DATA_COLUMN_29"));
					reportStgVb.setDataColumn30(rs.getString("DATA_COLUMN_30"));
					reportStgVb.setDataColumn31(rs.getString("DATA_COLUMN_31"));
					reportStgVb.setDataColumn32(rs.getString("DATA_COLUMN_32"));
					reportStgVb.setDataColumn33(rs.getString("DATA_COLUMN_33"));
					reportStgVb.setDataColumn34(rs.getString("DATA_COLUMN_34"));
					reportStgVb.setDataColumn35(rs.getString("DATA_COLUMN_35"));
					reportStgVb.setDataColumn36(rs.getString("DATA_COLUMN_36"));
					reportStgVb.setDataColumn37(rs.getString("DATA_COLUMN_37"));
					reportStgVb.setDataColumn38(rs.getString("DATA_COLUMN_38"));
					reportStgVb.setDataColumn39(rs.getString("DATA_COLUMN_39"));
					reportStgVb.setDataColumn40(rs.getString("DATA_COLUMN_40"));
					reportStgVb.setFormatType(rs.getString("FORMAT_TYPE"));
					if(rs.getString("DD_KEY_ID")!=null)
						reportStgVb.setDdKeyFieldId(rs.getString("DD_KEY_ID"));
					else
						reportStgVb.setDdKeyFieldId("");
					if(rs.getString("DD_KEY_VALUE")!=null)
						reportStgVb.setDdKeyFieldValue(rs.getString("DD_KEY_VALUE"));
					else
						reportStgVb.setDdKeyFieldValue("");
					if(rs.getString("DD_KEY_LABEL")!=null)
						reportStgVb.setDdKeyFieldLabel(rs.getString("DD_KEY_LABEL"));
					else
						reportStgVb.setDdKeyFieldLabel("");

					/*if(rs.getString("FONT_NAME")!= null){ 
						reportStgVb.setFontName(rs.getString("FONT_NAME"));
					}else{
						reportStgVb.setFontName("");
					}
					reportStgVb.setFontSize(rs.getInt("FONT_SIZE"));
					if(rs.getString("FONT_COLOUR")!= null){ 
						reportStgVb.setFontColor(rs.getString("FONT_COLOUR"));
					}else{
						reportStgVb.setFontColor("");
					}
					if(rs.getString("TEXT_HIGHLIGHT_COLOUR")!= null){ 
						reportStgVb.setTextHighlightColour(rs.getString("TEXT_HIGHLIGHT_COLOUR"));
					}else{
						reportStgVb.setTextHighlightColour("");
					}
					if(rs.getString("EMPHASIS_TYPE")!= null){ 
						reportStgVb.setEmphasisType(rs.getString("EMPHASIS_TYPE"));
					}else{
						reportStgVb.setEmphasisType("");
					}
					if(rs.getString("ALIGNMENT_TYPE")!= null){ 
						reportStgVb.setAlignmentType(rs.getString("ALIGNMENT_TYPE"));
					}else{
						reportStgVb.setAlignmentType("");
					}*/
					return reportStgVb;
				}
			};
			return getJdbcTemplate().query(query, params, mapper);
		}catch(Exception ex){
			ex.printStackTrace();
			//logger.error(((query==null)? "query is Null":query));
			return null;
		}
	}
	public ExceptionCode getResultData(ReportsVb vObject,Boolean exportFlag) {
		ExceptionCode exceptionCode = new ExceptionCode();
		int totalRecords = 0;
		List datalst = new ArrayList();
		try {
			if (Constants.GRID.equalsIgnoreCase(vObject.getObjectType())) {
				if(exportFlag) {
					exceptionCode = extractReportData(vObject,exportFlag);
				}else {
					exceptionCode = extractReportData(vObject);
				}
				if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					datalst = (ArrayList) exceptionCode.getResponse();
					vObject.setGridDataSet(datalst);
					if(exceptionCode.getResponse1() != null)
						vObject.setColumnHeaderslst((ArrayList<ColumnHeadersVb>)exceptionCode.getResponse1());
					//Filter the Data which doensnot contains Format Type S
					List datalstNew = new ArrayList<>();
					for (Map<String, Object> dataLstMap : (List<Map<String, Object>>) datalst) {
						if(dataLstMap.containsKey("FORMAT_TYPE")) {
							if(dataLstMap.get("FORMAT_TYPE") == null)
								dataLstMap.put("FORMAT_TYPE", "D");
						}
						datalstNew.add(dataLstMap);
					}
					List<Map<String, Object>> finalDatalst = (List<Map<String, Object>>)datalstNew.stream()
			                .filter(hashmap -> ((HashMap<String, String>) hashmap).containsKey("FORMAT_TYPE"))
			                .filter(hashmap -> !((HashMap<String, String>) hashmap).get("FORMAT_TYPE").equalsIgnoreCase("S"))
			                .collect(Collectors.toList());
					if(finalDatalst != null && !finalDatalst.isEmpty())
						vObject.setGridDataSet(finalDatalst);
					
					totalRecords = (int) exceptionCode.getRequest();
					vObject.setTotalRows(totalRecords);
					if(vObject.getCurrentPage() == 1) {
						List<Map<String, Object>> totallst = (List<Map<String, Object>>)datalst.stream()
					                .filter(hashmap -> ((HashMap<String, String>) hashmap).containsKey("FORMAT_TYPE"))
					                .filter(hashmap -> ((HashMap<String, String>) hashmap).get("FORMAT_TYPE").equalsIgnoreCase("S"))
					                .collect(Collectors.toList());
						vObject.setTotal(totallst);
						if(totallst == null || totallst.isEmpty()) {
							List<ReportsVb> sumStringLst = new ArrayList<>();
							StringJoiner sumString = new StringJoiner(",");
							vObject.getColumnHeaderslst().forEach(colHeadersVb -> {
								if("Y".equalsIgnoreCase(colHeadersVb.getSumFlag())){
									if("N".equalsIgnoreCase(colHeadersVb.getColType()) || "NR".equalsIgnoreCase(colHeadersVb.getColType())){
										String scaling = "";
										int scalingFactor = colHeadersVb.getScalingFactor() > 1 ? colHeadersVb.getScalingFactor(): vObject.getScalingFactor();
										if(scalingFactor > 1 && "N".equalsIgnoreCase(colHeadersVb.getColType())) 
											scaling = "/"+String.valueOf(scalingFactor);
										if("Y".equalsIgnoreCase(colHeadersVb.getShowAbsolute()))
											sumString.add("ABS(SUM("+colHeadersVb.getDbColumnName()+")) "+scaling+" " +colHeadersVb.getDbColumnName());
										else
											sumString.add("SUM("+colHeadersVb.getDbColumnName()+") "+scaling+" " +colHeadersVb.getDbColumnName());
									} 
								}
							});
							ExceptionCode exceptionCode1 = new ExceptionCode();
							String query = null;
							if(sumString.length() > 0) {
								query = "SELECT "+sumString.toString()+",'S' FORMAT_TYPE FROM (" +vObject.getFinalExeQuery() + ") TOT ";
								exceptionCode1 = commonApiDao.getCommonResultDataQuery(query);
								if(exceptionCode1.getResponse() != null) {
									sumStringLst  =  (List<ReportsVb>) exceptionCode1.getResponse();
									vObject.setTotal(sumStringLst);
								}
							}
						}
					}
				}else {
					exceptionCode.setResponse(vObject);
					return exceptionCode;
				}
		} else if (Constants.CHART.equalsIgnoreCase(vObject.getObjectType())) {
			ChartResultVb chartResultVb = new ChartResultVb();
			BeanUtils.copyProperties(vObject, chartResultVb);
			exceptionCode = getChartReportData(chartResultVb,vObject.getFinalExeQuery(),vObject.getColHeaderXml(), vObject.getWidgetTheme(),null);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				chartResultVb = (ChartResultVb) exceptionCode.getResponse();
				vObject.setChartData(chartResultVb.getChartDataSet());
				vObject.setChartList(chartResultVb.getChartList());
			}
		} else if(Constants.SINGLETON.equalsIgnoreCase(vObject.getObjectType()) 
				|| Constants.SINGLETON_CIRCLE.equalsIgnoreCase(vObject.getObjectType()) 
				|| "S".equalsIgnoreCase(vObject.getObjectType())) {
			SingletonResultVb singletonVb = new SingletonResultVb();
			BeanUtils.copyProperties(vObject, singletonVb);
			exceptionCode = getTilesReportData(singletonVb,vObject.getFinalExeQuery(),vObject.getColHeaderXml());
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				SingletonResultVb singletTonResultVb = (SingletonResultVb) exceptionCode.getResponse();
				vObject.setTileData(singletTonResultVb.getSingletonDataSet());
			}
		}
		vObject.setFinalExeQuery("");
		//exceptionCode.setOtherInfo(vObject);
		exceptionCode.setResponse(vObject);
		exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		exceptionCode.setErrorMsg("Success");
		}catch(Exception e) {
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}finally {
			/*if(vObject.getPromptTree() != null) {
				PromptTreeVb promptTreeVb = new PromptTreeVb();
				if(ValidationUtil.isValid(promptTreeVb.getTableName())) {
					if(!"REPORTS_STG".equalsIgnoreCase(promptTreeVb.getTableName()))
						deleteTempTable(promptTreeVb.getTableName());
					else
						deleteReportsStgData(promptTreeVb);
				}
				if(ValidationUtil.isValid(promptTreeVb.getColumnHeaderTable()))
						deleteColumnHeadersData(promptTreeVb);
			}*/
		}
		return exceptionCode;
	}
	public ArrayList<ColumnHeadersVb> getColumnHeaders(String colHeadersXml,ReportsVb vObject,HashVariablesVb hashVariablesVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		ArrayList<ColumnHeadersVb> colHeaders = new ArrayList<ColumnHeadersVb>();
		try {
			HashMap<String,String> precisionMap = new HashMap<String,String>(); 
			if(ValidationUtil.isValid(vObject.getNextLevelColumnPrecision())) {
				String columns[] = vObject.getNextLevelColumnPrecision().split("!@#");
				for(String str : columns) {
					String decPrec[] = str.split("@");
					if(decPrec.length != 2)
						break;
					precisionMap.put(decPrec[0].toUpperCase(), decPrec[1]);
				}
			}
			if (ValidationUtil.isValid(colHeadersXml)) {
				colHeadersXml = ValidationUtil.isValid(colHeadersXml)?colHeadersXml.replaceAll("\n", "").replaceAll("\r", ""): "";
				String colDetXml = CommonUtils.getXmlTagValue(colHeadersXml, "COLUMNS");
				int colCount = 0 ;
				colCount = Integer.parseInt(CommonUtils.getXmlTagValue(colDetXml, "COLUMN_COUNT"));
				colCount = Integer.parseInt(CommonUtils.getXmlTagValue(colDetXml, "COLUMN_COUNT"));
				for (int i = 1; i <= colCount; i++) {
					ColumnHeadersVb colHeadersVb = new ColumnHeadersVb();
					String refXml = CommonUtils.getXmlTagValue(colDetXml, "COLUMN" + i);
					if (!ValidationUtil.isValid(refXml))
						continue;
					String condFormatStr = CommonUtils.getXmlTagValue(refXml, "CONDITION_FORMAT");
					if(ValidationUtil.isValid(condFormatStr))
						refXml = refXml.replace(condFormatStr, "");
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "LABLE_ROW_NUM")))
						colHeadersVb.setLabelRowNum(Integer.parseInt(CommonUtils.getXmlTagValue(refXml, "LABLE_ROW_NUM")));

					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "LABLE_COL_NUM")))
						colHeadersVb.setLabelColNum(Integer.parseInt(CommonUtils.getXmlTagValue(refXml, "LABLE_COL_NUM")));
					
					String caption = CommonUtils.getXmlTagValue(refXml, "CAPTION");
					//#PROMPT_VALUE_1#!@DD-Mon-RRRR!@-0
					
					if(ValidationUtil.isValid(caption)) {
						if (caption.contains("PROMPT_VALUE")) {
							if (caption.contains("!@")) {
								caption = formQueryForCaption(caption, hashVariablesVb);
							} else {
								caption = replacePromptVariables(caption, hashVariablesVb, false);
							}
						}
						if(caption.contains("#")) {
							String cap  = caption.replaceAll("#", "");
							List resultLst = new ArrayList<>();
							resultLst = commonDao.getDateFormatforCaption();
							HashMap<String, String> dateMap = (HashMap<String, String>) resultLst.get(0);
							String val = dateMap.get(cap);
							caption  = caption.replaceAll(caption,val);
							//caption = replaceDate(caption, val);
						}
						
						colHeadersVb.setCaption(caption);
					}
					
					
					//colHeadersVb.setCaption(CommonUtils.getXmlTagValue(refXml, "CAPTION"));
					colHeadersVb.setColType(CommonUtils.getXmlTagValue(refXml, "COL_TYPE"));

					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "ROW_SPAN")))
						colHeadersVb.setRowspan(Integer.parseInt(CommonUtils.getXmlTagValue(refXml, "ROW_SPAN")));

					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "COL_SPAN")))
						colHeadersVb.setColspan(Integer.parseInt(CommonUtils.getXmlTagValue(refXml, "COL_SPAN")));
					String dbColName = CommonUtils.getXmlTagValue(refXml, "SOURCE_COLUMN");
					colHeadersVb.setDbColumnName(ValidationUtil.isValid(dbColName) ? dbColName.toUpperCase() : "");
					String drillDownLabel = CommonUtils.getXmlTagValue(refXml, "DRILLDOWN_LABEL_FLAG");
					if (ValidationUtil.isValid(drillDownLabel) && "Y".equalsIgnoreCase(drillDownLabel)) {
						colHeadersVb.setDrillDownLabel(true);
					} else {
						colHeadersVb.setDrillDownLabel(false);
					}
					String scalingFactor = CommonUtils.getXmlTagValue(refXml, "SCALING");
					colHeadersVb.setScalingFactor(Integer.parseInt(StringUtils.isNotBlank(scalingFactor) ? scalingFactor : "1"));
					colHeadersVb.setColumnWidth(CommonUtils.getXmlTagValue(refXml, "COLUMN_WIDTH"));
					colHeadersVb.setGroupingFlag(CommonUtils.getXmlTagValue(refXml, "GROUPING_FLAG"));
					String sumFlag = CommonUtils.getXmlTagValue(refXml, "SUM_FLAG");
					if (ValidationUtil.isValid(sumFlag)) {
						colHeadersVb.setSumFlag(sumFlag);
					} else {
						colHeadersVb.setSumFlag("N");
					}
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "COLOR_DIFF")))
						colHeadersVb.setColorDiff(CommonUtils.getXmlTagValue(refXml, "COLOR_DIFF"));
					
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "DISPLAY_ORDER")))
						colHeadersVb.setDisplayOrder(CommonUtils.getXmlTagValue(refXml, "DISPLAY_ORDER"));
					
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "FONT_STYLE")))
						colHeadersVb.setFontStyle(CommonUtils.getXmlTagValue(refXml, "FONT_STYLE"));
					
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "BG_COLOR")))
						colHeadersVb.setBgColor(CommonUtils.getXmlTagValue(refXml, "BG_COLOR"));
					
					if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "FONT_COLOR")))
						colHeadersVb.setFontColor(CommonUtils.getXmlTagValue(refXml, "FONT_COLOR"));
					colHeadersVb.setExtraAttrDecimal(CommonUtils.getXmlTagValue(refXml, "EXTRA_ATTR_DECIMAL"));
					
					if(precisionMap != null && precisionMap.size() > 0) {
						String decimal = precisionMap.get(colHeadersVb.getCaption().toUpperCase());
						if(ValidationUtil.isValid(decimal))
							colHeadersVb.setDecimalCnt(decimal);
					}else if (ValidationUtil.isValid(CommonUtils.getXmlTagValue(refXml, "DECIMAL_SRC"))) {
						colHeadersVb.setDecimalSrc(CommonUtils.getXmlTagValue(refXml, "DECIMAL_SRC"));
						colHeadersVb.setDecimalCnt(getDecimalCount(vObject,colHeadersVb.getDecimalSrc()));
					}else {
						colHeadersVb.setDecimalCnt(CommonUtils.getXmlTagValue(refXml, "DECIMALCNT"));
					}
					if(!ValidationUtil.isValid(colHeadersVb.getDecimalCnt()))
						colHeadersVb.setDecimalCnt("2");
					
					colHeadersVb.setExtraAttrDDKey(CommonUtils.getXmlTagValue(refXml, "EXTRA_ATTR_DDKEY"));
					colHeadersVb.setFreezeColumn(CommonUtils.getXmlTagValue(refXml, "FREEZE_COLUMN"));
					colHeadersVb.setFontStyle(CommonUtils.getXmlTagValue(refXml, "FONT_STYLE"));
					colHeadersVb.setFontSize(CommonUtils.getXmlTagValue(refXml, "FONT_SIZE"));
					colHeadersVb.setBgColor(CommonUtils.getXmlTagValue(refXml, "BG_COLOR"));
					colHeadersVb.setFontColor(CommonUtils.getXmlTagValue(refXml, "FONT_COLOR"));
					colHeadersVb.setShowAbsolute(CommonUtils.getXmlTagValue(refXml, "SHOW_ABSOLUTE"));
					colHeadersVb.setPrefix(CommonUtils.getXmlTagValue(refXml, "PREFIX"));
					colHeadersVb.setSuffix(CommonUtils.getXmlTagValue(refXml, "SUFFIX"));
					colHeadersVb.setFormula(CommonUtils.getXmlTagValue(refXml, "FORMULA"));
					colHeadersVb.setFormulaId(CommonUtils.getXmlTagValue(refXml, "FORMULA_ID"));
					
					if (ValidationUtil.isValid(condFormatStr)) {
						exceptionCode = commonApiDao.getConditionalFormatLst(condFormatStr);
						if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
							List<PrdSsbiConditionalFormatVb> condFormatLst = (ArrayList) exceptionCode.getResponse();
							colHeadersVb.setCondFormatLst(condFormatLst);
						}
					}
					
					colHeaders.add(colHeadersVb);
				}
			}
		} catch (Exception e) {
			//e.printStackTrace();
		}
		return colHeaders;
	}
	public String formQueryForCaption(String caption,HashVariablesVb vObject) {
		String sql = "";
		String retStr = "";
		String promptStr = "";
		String[] captionArr = caption.split("!@");
		if (captionArr.length == 3) {
			promptStr = replacePromptVariables(captionArr[0], vObject, false);
			if ("ORACLE".equalsIgnoreCase(databaseType)) {
				if ("dd-Mon-RRRR".equalsIgnoreCase(captionArr[1]) || "DD-Mon-RRRR".equalsIgnoreCase(captionArr[1])) {
					sql = "Select To_Char(To_Date(" + promptStr + ")"+captionArr[2]+",'" + captionArr[1] + "')CAPTION from Dual";
					//Select To_Char(To_Date('10-Mar-2022')-1,'DD-Mon-RRRR') from Dual
				} else if ("Mon-RRRR".equalsIgnoreCase(captionArr[1])) {
					promptStr = promptStr.replaceAll("'", "");
					sql = "Select To_Char(add_months('01-"+promptStr+"',"+captionArr[2]+"),'"+captionArr[1]+"')CAPTION from Dual";
					//Select To_Char(add_months('01-Nov-2022',-2),'Mon-RRRR') from Dual
				}
			}
			ExceptionCode exceptionCode = commonApiDao.getCommonResultDataQuery(sql);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				List result = (ArrayList)exceptionCode.getResponse();
				if(result != null && result.size() > 0) {
					HashMap<String,String> map = (HashMap<String, String>)result.get(0);
					retStr = map.get("CAPTION");
				}
			}
		}
		
		return retStr;
	}
	public String replacePromptVariables(String reportQuery, HashVariablesVb promptsVb,Boolean isProcedure) {
		try {
			if(isProcedure)
				promptsVb = replaceProcedurePrompt(promptsVb);
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_1#", ValidationUtil.isValid(promptsVb.getPromptValue1())?promptsVb.getPromptValue1():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_2#", ValidationUtil.isValid(promptsVb.getPromptValue2())?promptsVb.getPromptValue2():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_3#", ValidationUtil.isValid(promptsVb.getPromptValue3())?promptsVb.getPromptValue3():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_4#", ValidationUtil.isValid(promptsVb.getPromptValue4())?promptsVb.getPromptValue4():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_5#", ValidationUtil.isValid(promptsVb.getPromptValue5())?promptsVb.getPromptValue5():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_6#", ValidationUtil.isValid(promptsVb.getPromptValue6())?promptsVb.getPromptValue6():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_7#", ValidationUtil.isValid(promptsVb.getPromptValue7())?promptsVb.getPromptValue7():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_8#", ValidationUtil.isValid( promptsVb.getPromptValue8())?promptsVb.getPromptValue8():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_9#", ValidationUtil.isValid( promptsVb.getPromptValue9())?promptsVb.getPromptValue9():"''");
			reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_10#", ValidationUtil.isValid(promptsVb.getPromptValue10())?promptsVb.getPromptValue10():"''");
			
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_1#", promptsVb.getPromptValue1().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_2#", promptsVb.getPromptValue2().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_3#", promptsVb.getPromptValue3().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_4#", promptsVb.getPromptValue4().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_5#", promptsVb.getPromptValue5().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_6#", promptsVb.getPromptValue6().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_7#", promptsVb.getPromptValue7().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_8#", promptsVb.getPromptValue8().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_9#", promptsVb.getPromptValue9().replaceAll("'",""));
			reportQuery = reportQuery.replaceAll("#NS_PROMPT_VALUE_10#", promptsVb.getPromptValue10().replaceAll("'",""));
			
			reportQuery = reportQuery.replaceAll("#DDKEY1#", ValidationUtil.isValid(promptsVb.getDrillDownKey1())?promptsVb.getDrillDownKey1():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY2#", ValidationUtil.isValid(promptsVb.getDrillDownKey2())?promptsVb.getDrillDownKey2():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY3#", ValidationUtil.isValid(promptsVb.getDrillDownKey3())?promptsVb.getDrillDownKey3():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY4#", ValidationUtil.isValid(promptsVb.getDrillDownKey4())?promptsVb.getDrillDownKey4():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY5#", ValidationUtil.isValid(promptsVb.getDrillDownKey5())?promptsVb.getDrillDownKey5():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY6#", ValidationUtil.isValid(promptsVb.getDrillDownKey6())?promptsVb.getDrillDownKey6():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY7#", ValidationUtil.isValid(promptsVb.getDrillDownKey7())?promptsVb.getDrillDownKey7():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY8#", ValidationUtil.isValid(promptsVb.getDrillDownKey8())?promptsVb.getDrillDownKey8():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY9#", ValidationUtil.isValid(promptsVb.getDrillDownKey9())?promptsVb.getDrillDownKey9():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY10#",ValidationUtil.isValid(promptsVb.getDrillDownKey10())?promptsVb.getDrillDownKey10():"''");
			reportQuery = reportQuery.replaceAll("#DDKEY0#", ValidationUtil.isValid(promptsVb.getDrillDownKey0())?promptsVb.getDrillDownKey0():"''");
			
			reportQuery = reportQuery.replaceAll("#NS_DDKEY1#", ValidationUtil.isValid(promptsVb.getDrillDownKey1())?promptsVb.getDrillDownKey1().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY2#", ValidationUtil.isValid(promptsVb.getDrillDownKey2())?promptsVb.getDrillDownKey2().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY3#", ValidationUtil.isValid(promptsVb.getDrillDownKey3())?promptsVb.getDrillDownKey3().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY4#", ValidationUtil.isValid(promptsVb.getDrillDownKey4())?promptsVb.getDrillDownKey4().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY5#", ValidationUtil.isValid(promptsVb.getDrillDownKey5())?promptsVb.getDrillDownKey5().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY6#", ValidationUtil.isValid(promptsVb.getDrillDownKey6())?promptsVb.getDrillDownKey6().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY7#", ValidationUtil.isValid(promptsVb.getDrillDownKey7())?promptsVb.getDrillDownKey7().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY8#", ValidationUtil.isValid(promptsVb.getDrillDownKey8())?promptsVb.getDrillDownKey8().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY9#", ValidationUtil.isValid(promptsVb.getDrillDownKey9())?promptsVb.getDrillDownKey9().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY10#",ValidationUtil.isValid(promptsVb.getDrillDownKey10())?promptsVb.getDrillDownKey10().replaceAll("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_DDKEY0#", ValidationUtil.isValid(promptsVb.getDrillDownKey0())?promptsVb.getDrillDownKey0().replaceAll("'",""):"''");
			
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_1#", ValidationUtil.isValid(promptsVb.getDataFilter1())?promptsVb.getDataFilter1():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_2#", ValidationUtil.isValid(promptsVb.getDataFilter2())?promptsVb.getDataFilter2():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_3#", ValidationUtil.isValid(promptsVb.getDataFilter3())?promptsVb.getDataFilter3():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_4#", ValidationUtil.isValid(promptsVb.getDataFilter4())?promptsVb.getDataFilter4():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_5#", ValidationUtil.isValid(promptsVb.getDataFilter5())?promptsVb.getDataFilter5():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_6#", ValidationUtil.isValid(promptsVb.getDataFilter6())?promptsVb.getDataFilter6():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_7#", ValidationUtil.isValid(promptsVb.getDataFilter7())?promptsVb.getDataFilter7():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_8#", ValidationUtil.isValid(promptsVb.getDataFilter8())?promptsVb.getDataFilter8():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_9#", ValidationUtil.isValid(promptsVb.getDataFilter9())?promptsVb.getDataFilter9():"''");
			reportQuery = reportQuery.replaceAll("#LOCAL_FILTER_10#", ValidationUtil.isValid(promptsVb.getDataFilter10())?promptsVb.getDataFilter10():"''");
			
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_1#", ValidationUtil.isValid(promptsVb.getDataFilter1())?promptsVb.getDataFilter1().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_2#", ValidationUtil.isValid(promptsVb.getDataFilter2())?promptsVb.getDataFilter2().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_3#", ValidationUtil.isValid(promptsVb.getDataFilter3())?promptsVb.getDataFilter3().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_4#", ValidationUtil.isValid(promptsVb.getDataFilter4())?promptsVb.getDataFilter4().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_5#", ValidationUtil.isValid(promptsVb.getDataFilter5())?promptsVb.getDataFilter5().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_6#", ValidationUtil.isValid(promptsVb.getDataFilter6())?promptsVb.getDataFilter6().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_7#", ValidationUtil.isValid(promptsVb.getDataFilter7())?promptsVb.getDataFilter7().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_8#", ValidationUtil.isValid(promptsVb.getDataFilter8())?promptsVb.getDataFilter8().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_9#", ValidationUtil.isValid(promptsVb.getDataFilter9())?promptsVb.getDataFilter9().replace("'",""):"''");
			reportQuery = reportQuery.replaceAll("#NS_LOCAL_FILTER_10#", ValidationUtil.isValid(promptsVb.getDataFilter10())?promptsVb.getDataFilter10().replace("'",""):"''");
			
			reportQuery = reportQuery.replaceAll("#FILTER_POSITION#", ValidationUtil.isValid(promptsVb.getFilterPosition())?"'"+promptsVb.getFilterPosition()+"'":"''");
			
			reportQuery = reportQuery.replaceAll("#REPORT_ID#","'" + promptsVb.getReportId()+ "'");
			reportQuery = reportQuery.replaceAll("#SUB_REPORT_ID#","'"+promptsVb.getQueryId()+"'");
			reportQuery = reportQuery.replaceAll("#VISION_ID#", "'"+CustomContextHolder.getContext().getVisionId()+"'");
			reportQuery = reportQuery.replaceAll("#SESSION_ID#","'" + promptsVb.getSessionId()+ "'");
			reportQuery = reportQuery.replaceAll("#SCALING_FACTOR#",""+promptsVb.getScalingFactor());
			
			//Below is used only on MPR Report - MDM for Prime Bank - Deepak
			if(promptsVb.getReportId().contains("MPR") && ValidationUtil.isValid(promptsVb.getPromptValue6())) {
				reportQuery = reportQuery.replaceAll("#PYM#", getDateFormat(promptsVb.getPromptValue6(),"PYM"));
				reportQuery = reportQuery.replaceAll("#NYM#", getDateFormat(promptsVb.getPromptValue6(),"NYM"));
				reportQuery = reportQuery.replaceAll("#PM#", getDateFormat(promptsVb.getPromptValue6(),"PM"));
				reportQuery = reportQuery.replaceAll("#NM#", getDateFormat(promptsVb.getPromptValue6(),"NM"));
				reportQuery = reportQuery.replaceAll("#CM#", getDateFormat(promptsVb.getPromptValue6(),"CM"));
				reportQuery = reportQuery.replaceAll("#CY#", getDateFormat(promptsVb.getPromptValue6(),"CY"));
				reportQuery = reportQuery.replaceAll("#PY#", getDateFormat(promptsVb.getPromptValue6(),"PY"));
			}
			reportQuery = reportQuery.replaceAll("#DV_1#", ValidationUtil.isValid(promptsVb.getPromptValue1())?promptsVb.getPromptValue1():"''");
			reportQuery = reportQuery.replaceAll("#DV_2#", ValidationUtil.isValid(promptsVb.getPromptValue2())?promptsVb.getPromptValue2():"''");
			reportQuery = reportQuery.replaceAll("#DV_3#", ValidationUtil.isValid(promptsVb.getPromptValue3())?promptsVb.getPromptValue3():"''");
			reportQuery = reportQuery.replaceAll("#DV_4#", ValidationUtil.isValid(promptsVb.getPromptValue4())?promptsVb.getPromptValue4():"''");
			reportQuery = reportQuery.replaceAll("#DV_5#", ValidationUtil.isValid(promptsVb.getPromptValue5())?promptsVb.getPromptValue5():"''");
			reportQuery = reportQuery.replaceAll("#DV_6#", ValidationUtil.isValid(promptsVb.getPromptValue6())?promptsVb.getPromptValue6():"''");
			reportQuery = reportQuery.replaceAll("#DV_7#", ValidationUtil.isValid(promptsVb.getPromptValue7())?promptsVb.getPromptValue7():"''");
			reportQuery = reportQuery.replaceAll("#DV_8#", ValidationUtil.isValid( promptsVb.getPromptValue8())?promptsVb.getPromptValue8():"''");
			reportQuery = reportQuery.replaceAll("#DV_9#", ValidationUtil.isValid( promptsVb.getPromptValue9())?promptsVb.getPromptValue9():"''");
			reportQuery = reportQuery.replaceAll("#DV_10#", ValidationUtil.isValid(promptsVb.getPromptValue10())?promptsVb.getPromptValue10():"''");
			
			reportQuery = commonDao.applyUserRestriction(reportQuery);
			reportQuery = applyPrPromptChange(reportQuery,promptsVb);
			reportQuery = applySpecialPrompts(reportQuery,promptsVb);
			reportQuery = applyColumnHashVar(reportQuery,promptsVb);
			
			reportQuery = commonDao.replaceVisionBusDayHashVariables(reportQuery);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return reportQuery;
	}
	public HashVariablesVb replaceProcedurePrompt(HashVariablesVb vObject) {
		vObject.setPromptValue1(ValidationUtil.isValid(vObject.getPromptValue1())?vObject.getPromptValue1().replaceAll("','", "'',''"):vObject.getPromptValue1());
		vObject.setPromptValue2(ValidationUtil.isValid(vObject.getPromptValue2())?vObject.getPromptValue2().replaceAll("','", "'',''"):vObject.getPromptValue2());
		vObject.setPromptValue3(ValidationUtil.isValid(vObject.getPromptValue3())?vObject.getPromptValue3().replaceAll("','", "'',''"):vObject.getPromptValue3());
		vObject.setPromptValue4(ValidationUtil.isValid(vObject.getPromptValue4())?vObject.getPromptValue4().replaceAll("','", "'',''"):vObject.getPromptValue4());
		vObject.setPromptValue5(ValidationUtil.isValid(vObject.getPromptValue5())?vObject.getPromptValue5().replaceAll("','", "'',''"):vObject.getPromptValue5());
		vObject.setPromptValue6(ValidationUtil.isValid(vObject.getPromptValue6())?vObject.getPromptValue6().replaceAll("','", "'',''"):vObject.getPromptValue6());
		vObject.setPromptValue7(ValidationUtil.isValid(vObject.getPromptValue7())?vObject.getPromptValue7().replaceAll("','", "'',''"):vObject.getPromptValue7());
		vObject.setPromptValue8(ValidationUtil.isValid(vObject.getPromptValue8())?vObject.getPromptValue8().replaceAll("','", "'',''"):vObject.getPromptValue8());
		vObject.setPromptValue9(ValidationUtil.isValid(vObject.getPromptValue9())?vObject.getPromptValue9().replaceAll("','", "'',''"):vObject.getPromptValue9());
		vObject.setPromptValue10(ValidationUtil.isValid(vObject.getPromptValue10())?vObject.getPromptValue10().replaceAll("','", "'',''"):vObject.getPromptValue10());
		vObject.setDataFilter1(ValidationUtil.isValid(vObject.getDataFilter1())?vObject.getDataFilter1().replaceAll("','", "'',''"):vObject.getDataFilter1());
		vObject.setDataFilter2(ValidationUtil.isValid(vObject.getDataFilter2())?vObject.getDataFilter2().replaceAll("','", "'',''"):vObject.getDataFilter2());
		vObject.setDataFilter3(ValidationUtil.isValid(vObject.getDataFilter3())?vObject.getDataFilter3().replaceAll("','", "'',''"):vObject.getDataFilter3());
		vObject.setDataFilter4(ValidationUtil.isValid(vObject.getDataFilter4())?vObject.getDataFilter4().replaceAll("','", "'',''"):vObject.getDataFilter4());
		vObject.setDataFilter5(ValidationUtil.isValid(vObject.getDataFilter5())?vObject.getDataFilter5().replaceAll("','", "'',''"):vObject.getDataFilter5());
		vObject.setDataFilter6(ValidationUtil.isValid(vObject.getDataFilter6())?vObject.getDataFilter6().replaceAll("','", "'',''"):vObject.getDataFilter6());
		vObject.setDataFilter7(ValidationUtil.isValid(vObject.getDataFilter7())?vObject.getDataFilter7().replaceAll("','", "'',''"):vObject.getDataFilter7());
		vObject.setDataFilter8(ValidationUtil.isValid(vObject.getDataFilter8())?vObject.getDataFilter8().replaceAll("','", "'',''"):vObject.getDataFilter8());
		vObject.setDataFilter9(ValidationUtil.isValid(vObject.getDataFilter9())?vObject.getDataFilter9().replaceAll("','", "'',''"):vObject.getDataFilter9());
		vObject.setDataFilter10(ValidationUtil.isValid(vObject.getDataFilter10())?vObject.getDataFilter10().replaceAll("','", "'',''"):vObject.getDataFilter10());
		return vObject;
	}
	public String applySpecialPrompts(String sqlQuery,HashVariablesVb promptVb) {
		try {
			String promptArray[][] = new String[10][10];
			if(ValidationUtil.isValid(promptVb.getPromptValue1())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue1(),sqlQuery,promptArray,0);
			}if(ValidationUtil.isValid(promptVb.getPromptValue2())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue2(),sqlQuery,promptArray,1);
			}if(ValidationUtil.isValid(promptVb.getPromptValue3())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue3(),sqlQuery,promptArray,2);
			}if(ValidationUtil.isValid(promptVb.getPromptValue4())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue4(),sqlQuery,promptArray,3);
			}if(ValidationUtil.isValid(promptVb.getPromptValue5())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue5(),sqlQuery,promptArray,4);
			}if(ValidationUtil.isValid(promptVb.getPromptValue6())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue6(),sqlQuery,promptArray,5);
			}if(ValidationUtil.isValid(promptVb.getPromptValue7())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue7(),sqlQuery,promptArray,6);
			}if(ValidationUtil.isValid(promptVb.getPromptValue8())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue8(),sqlQuery,promptArray,7);
			}if(ValidationUtil.isValid(promptVb.getPromptValue9())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue9(),sqlQuery,promptArray,8);
			}if(ValidationUtil.isValid(promptVb.getPromptValue10())) {
				promptArray = commonDao.PromptSplit(promptVb.getPromptValue10(),sqlQuery,promptArray,9);
			}
			for(int i = 1;i < 11;i++) {
				for(int j = 1;j < 11; j++) {
					if(ValidationUtil.isValid(promptArray[i-1][j-1])) {
						if(sqlQuery.contains("#PROMPT_VALUE_"+i+"."+j+"#")) 
							sqlQuery =sqlQuery.replace("#PROMPT_VALUE_"+i+"."+j+"#", promptArray[i-1][j-1]);
						if(sqlQuery.contains("#NS_PROMPT_VALUE_"+i+"."+j+"#"))
							sqlQuery =sqlQuery.replace("#NS_PROMPT_VALUE_"+i+"."+j+"#", promptArray[i-1][j-1].replaceAll("'", ""));
						if(sqlQuery.contains("#PF_PROMPT_VALUE_"+i+"."+j+"#"))
							sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_"+i+"."+j+"(", promptArray[i-1][j-1]);
					}else {
						sqlQuery =sqlQuery.replace("#PROMPT_VALUE_"+i+"."+j+"#", "NULL");
						sqlQuery =sqlQuery.replace("#NS_PROMPT_VALUE_"+i+"."+j+"#", "NULL");
					}
				}	
			}
			
			String promptDrillDwnArray[][] = new String[10][10];
			if(ValidationUtil.isValid(promptVb.getDrillDownKey1())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey1(),sqlQuery,promptDrillDwnArray,0);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey2())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey2(),sqlQuery,promptDrillDwnArray,1);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey3())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey3(),sqlQuery,promptDrillDwnArray,2);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey4())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey4(),sqlQuery,promptDrillDwnArray,3);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey5())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey5(),sqlQuery,promptDrillDwnArray,4);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey6())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey6(),sqlQuery,promptDrillDwnArray,5);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey7())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey7(),sqlQuery,promptDrillDwnArray,6);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey8())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey8(),sqlQuery,promptDrillDwnArray,7);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey9())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey9(),sqlQuery,promptDrillDwnArray,8);
			}if(ValidationUtil.isValid(promptVb.getDrillDownKey10())) {
				promptDrillDwnArray = commonDao.PromptSplit(promptVb.getDrillDownKey10(),sqlQuery,promptDrillDwnArray,9);
			}
			for(int i = 1;i < 11;i++) {
				for(int j = 1;j < 11; j++) {
					if(ValidationUtil.isValid(promptDrillDwnArray[i-1][j-1])) {
						if(sqlQuery.contains("#DDKEY"+i+"."+j+"#"))
							sqlQuery =sqlQuery.replace("#DDKEY"+i+"."+j+"#", promptDrillDwnArray[i-1][j-1]);
						if(sqlQuery.contains("#NS_DDKEY"+i+"."+j+"#")) 
							sqlQuery =sqlQuery.replace("#NS_DDKEY"+i+"."+j+"#", promptDrillDwnArray[i-1][j-1].replaceAll(",", ""));
						if(sqlQuery.contains("#PF_DDKEY"+i+"."+j+"#")) 
							sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY"+i+"."+j+"(", promptDrillDwnArray[i-1][j-1]);
					}else {
						sqlQuery =sqlQuery.replace("#DDKEY"+i+"."+j+"#", "NULL");
						sqlQuery =sqlQuery.replace("#NS_DDKEY"+i+"."+j+"#", "NULL");
					}
				}	
			}
			
			String promptLocalFiltArray[][] = new String[10][10];
			if(ValidationUtil.isValid(promptVb.getDataFilter1())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter1(),sqlQuery,promptLocalFiltArray,0);
			}if(ValidationUtil.isValid(promptVb.getDataFilter2())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter2(),sqlQuery,promptLocalFiltArray,1);
			}if(ValidationUtil.isValid(promptVb.getDataFilter3())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter3(),sqlQuery,promptLocalFiltArray,2);
			}if(ValidationUtil.isValid(promptVb.getDataFilter4())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter4(),sqlQuery,promptLocalFiltArray,3);
			}if(ValidationUtil.isValid(promptVb.getDataFilter5())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter5(),sqlQuery,promptLocalFiltArray,4);
			}if(ValidationUtil.isValid(promptVb.getDataFilter6())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter6(),sqlQuery,promptLocalFiltArray,5);
			}if(ValidationUtil.isValid(promptVb.getDataFilter7())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter7(),sqlQuery,promptLocalFiltArray,6);
			}if(ValidationUtil.isValid(promptVb.getDataFilter8())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter8(),sqlQuery,promptLocalFiltArray,7);
			}if(ValidationUtil.isValid(promptVb.getDataFilter9())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter9(),sqlQuery,promptLocalFiltArray,8);
			}if(ValidationUtil.isValid(promptVb.getDataFilter10())) {
				promptLocalFiltArray = commonDao.PromptSplit(promptVb.getDataFilter10(),sqlQuery,promptLocalFiltArray,9);
			}
			for(int i = 1;i < 11;i++) {
				for(int j = 1;j < 11; j++) {
					if(ValidationUtil.isValid(promptLocalFiltArray[i-1][j-1])) {
//						if(sqlQuery.contains("#LOCAL_FILTER"+i+"."+j+"#"))
							sqlQuery =sqlQuery.replace("#LOCAL_FILTER"+i+"."+j+"#", promptLocalFiltArray[i-1][j-1]);
						if(sqlQuery.contains("#NS_LOCAL_FILTER"+i+"."+j+"#")) 
							sqlQuery =sqlQuery.replace("#NS_LOCAL_FILTER"+i+"."+j+"#", promptLocalFiltArray[i-1][j-1].replaceAll(",", ""));
						if(sqlQuery.contains("#PF_LOCAL_FILTER"+i+"."+j+"#")) 
							sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER"+i+"."+j+"(", promptLocalFiltArray[i-1][j-1]);
					}else {
						sqlQuery =sqlQuery.replace("#LOCAL_FILTER"+i+"."+j+"#", "NULL");
						sqlQuery =sqlQuery.replace("#NS_LOCAL_FILTER"+i+"."+j+"#", "NULL");
					}
				}	
			}
			return sqlQuery;
		}catch(Exception ex) {
			ex.printStackTrace();
			return sqlQuery;
		}
	}
	public String applyPrPromptChange(String sqlQuery,HashVariablesVb promptVb) {
		VisionUsersVb visionUserVb = CustomContextHolder.getContext();
		//VU_CLEB,VU_CLEB_AO,VU_CLEB_LV,VU_SBU,VU_PRODUCT,VU_OUC
		if(sqlQuery.contains("#PF_PROMPT_VALUE_1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_1(", promptVb.getPromptValue1());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_2(", promptVb.getPromptValue2());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_3(", promptVb.getPromptValue3());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_4(", promptVb.getPromptValue4());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_5(", promptVb.getPromptValue5());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_6(", promptVb.getPromptValue6());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_7(", promptVb.getPromptValue7());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_8(", promptVb.getPromptValue8());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_9(", promptVb.getPromptValue9());
		if(sqlQuery.contains("#PF_PROMPT_VALUE_10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_PROMPT_VALUE_10(", promptVb.getPromptValue10());
		
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_1(", promptVb.getPromptValue1().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_2(", promptVb.getPromptValue2().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_3(", promptVb.getPromptValue3().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_4(", promptVb.getPromptValue4().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_5(", promptVb.getPromptValue5().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_6(", promptVb.getPromptValue6().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_7(", promptVb.getPromptValue7().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_8(", promptVb.getPromptValue8().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_9(", promptVb.getPromptValue9().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_PROMPT_VALUE_10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_PROMPT_VALUE_10(", promptVb.getPromptValue10().replaceAll("'", ""));
		
		if(sqlQuery.contains("#PF_DDKEY1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY1(", promptVb.getDrillDownKey1());
		if(sqlQuery.contains("#PF_DDKEY2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY2(", promptVb.getDrillDownKey2());
		if(sqlQuery.contains("#PF_DDKEY3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY3(", promptVb.getDrillDownKey3());
		if(sqlQuery.contains("#PF_DDKEY4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY4(", promptVb.getDrillDownKey4());
		if(sqlQuery.contains("#PF_DDKEY5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY5(", promptVb.getDrillDownKey5());
		if(sqlQuery.contains("#PF_DDKEY6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY6(", promptVb.getDrillDownKey6());
		if(sqlQuery.contains("#PF_DDKEY7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY7(", promptVb.getDrillDownKey7());
		if(sqlQuery.contains("#PF_DDKEY8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY8(", promptVb.getDrillDownKey8());
		if(sqlQuery.contains("#PF_DDKEY9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY9(", promptVb.getDrillDownKey9());
		if(sqlQuery.contains("#PF_DDKEY10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY10(", promptVb.getDrillDownKey10());
		if(sqlQuery.contains("#PF_DDKEY0")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY10(", promptVb.getDrillDownKey0());
		
		if(sqlQuery.contains("#PF_NS_DDKEY1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY1(", promptVb.getDrillDownKey1().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY2(", promptVb.getDrillDownKey2().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY3(", promptVb.getDrillDownKey3().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY4(", promptVb.getDrillDownKey4().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY5(", promptVb.getDrillDownKey5().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY6(", promptVb.getDrillDownKey6().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY7(", promptVb.getDrillDownKey7().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY8(", promptVb.getDrillDownKey8().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY9(", promptVb.getDrillDownKey9().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY10(", promptVb.getDrillDownKey10().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_DDKEY0")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_DDKEY10(", promptVb.getDrillDownKey0().replaceAll("'", ""));
		
		if(sqlQuery.contains("#PF_LOCAL_FILTER_1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_1(", promptVb.getDataFilter1());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_2(", promptVb.getDataFilter2());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_3(", promptVb.getDataFilter3());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_4(", promptVb.getDataFilter4());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_5(", promptVb.getDataFilter5());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_6(", promptVb.getDataFilter6());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_7(", promptVb.getDataFilter7());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_8(", promptVb.getDataFilter8());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_9(", promptVb.getDataFilter9());
		if(sqlQuery.contains("#PF_LOCAL_FILTER_10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_LOCAL_FILTER_10(", promptVb.getDataFilter10());
		
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_1")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_1(", promptVb.getDataFilter1().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_2")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_2(", promptVb.getDataFilter2().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_3")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_3(", promptVb.getDataFilter3().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_4")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_4(", promptVb.getDataFilter4().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_5")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_5(", promptVb.getDataFilter5().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_6")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_6(", promptVb.getDataFilter6().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_7")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_7(", promptVb.getDataFilter7().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_8")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_8(", promptVb.getDataFilter8().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_9")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_9(", promptVb.getDataFilter9().replaceAll("'", ""));
		if(sqlQuery.contains("#PF_NS_LOCAL_FILTER_10")) 
			sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_NS_LOCAL_FILTER_10(", promptVb.getDataFilter10().replaceAll("'", ""));
		
		return sqlQuery;
	}
	public String pfPromptHashReplace(String query,String restrictStr,String restrictVal) {
		try {
			String replaceStr = "";
			String orgSbuStr = StringUtils.substringBetween(query, restrictStr, ")#");
			if (ValidationUtil.isValid(restrictVal) && !"'ALL'".equalsIgnoreCase(restrictVal))
				replaceStr = " AND " + orgSbuStr + " IN (" + restrictVal + ")";
			restrictStr = restrictStr.replace("(", "\\(");
			orgSbuStr = orgSbuStr.replace("|", "\\|");
			query = query.replaceAll(restrictStr + orgSbuStr + "\\)#", replaceStr);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return query;
	}
	public String getMaxTempTableSeq() {
		StringBuffer strBufApprove=new StringBuffer();
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			strBufApprove=new StringBuffer("SELECT PRD_REP_MAX_SEQUENCE.NEXTVAL FROM dual");
		}else if("MSSQL".equalsIgnoreCase(databaseType)) {
			strBufApprove=new StringBuffer("SELECT NEXT VALUE FOR PRD_REP_MAX_SEQUENCE");
		}
		String max = getJdbcTemplate().queryForObject(strBufApprove.toString(), String.class);
		return max;
		}
	public String getReportTitle(String reportId) {
		String reportTitle= "";
		String sql= "SELECT REPORT_TITLE FROM PRD_REPORT_MASTER WHERE REPORT_ID = ? ";
		Object args[] = {reportId};
		reportTitle = getJdbcTemplate().queryForObject(sql, args,String.class);
		return reportTitle;
	}
	public String getColumnXmlWithReportId(String reportId) {
		List<ColumnHeadersVb> collTemp = null;
		try {
			String query = " Select COLUMN_XML from PRD_REPORT_COLUMN WHERE REPORT_ID = ? ";
			Object[] lParams = { reportId };
			return getJdbcTemplate().queryForObject(query, lParams, String.class);
		} catch (Exception ex) {
			// ex.printStackTrace();
			return null;
		}
	}
	public ExceptionCode getReportFilterSourceValue(ReportFilterVb vObject) {
		//LinkedHashMap<String, String> filterSourceVal = new LinkedHashMap<String, String>();
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(!ValidationUtil.isValid(vObject.getDefaultValueId())) {
				vObject.setDefaultValueId(vObject.getFilterSourceId());
			}
			vObject.setDateCreation(String.valueOf(Math.abs(ThreadLocalRandom.current().nextInt())));
			List<PrdQueryConfig> sourceQuerylst = getPrdQueryConfig(vObject.getDefaultValueId());
			if (sourceQuerylst != null && sourceQuerylst.size() > 0) {
				PrdQueryConfig sourceQueryDet = sourceQuerylst.get(0);
				if ("QUERY".equalsIgnoreCase(sourceQueryDet.getDataRefType())) {
					sourceQueryDet.setQueryProc(replaceFilterHashVariables(sourceQueryDet.getQueryProc(), vObject));
					exceptionCode = getReportPromptsFilterValue(sourceQueryDet,null);
				}else if ("PROCEDURE".equalsIgnoreCase(sourceQueryDet.getDataRefType())) {
					if(sourceQueryDet.getQueryProc().contains("#")) {
						sourceQueryDet.setQueryProc(replaceFilterHashVariables(sourceQueryDet.getQueryProc(), vObject));
						exceptionCode = getFilterPromptWithHashVar(vObject,sourceQueryDet,"COMBO");
					}else {
						exceptionCode = getComboPromptData(vObject,sourceQueryDet);	
					}
				}
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public String replaceFilterHashVariables(String query, ReportFilterVb vObject) {
		query = query.replaceAll("#VISION_ID#", "'"+CustomContextHolder.getContext().getVisionId()+"'");
		query = query.replaceAll("#SESSION_ID#", "'"+vObject.getDateCreation()+"'");
		query = query.replaceAll("#PROMPT_ID#", "'"+vObject.getFilterSourceId()+"'");
		
		query = query.replaceAll("#PROMPT_VALUE_1#",
				ValidationUtil.isValid(vObject.getFilter1Val()) ? vObject.getFilter1Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_2#",
				ValidationUtil.isValid(vObject.getFilter2Val()) ? vObject.getFilter2Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_3#",
				ValidationUtil.isValid(vObject.getFilter3Val()) ? vObject.getFilter3Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_4#",
				ValidationUtil.isValid(vObject.getFilter4Val()) ? vObject.getFilter4Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_5#",
				ValidationUtil.isValid(vObject.getFilter5Val()) ? vObject.getFilter5Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_6#",
				ValidationUtil.isValid(vObject.getFilter6Val()) ? vObject.getFilter6Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_7#",
				ValidationUtil.isValid(vObject.getFilter7Val()) ? vObject.getFilter7Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_8#",
				ValidationUtil.isValid(vObject.getFilter8Val()) ? vObject.getFilter8Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_9#",
				ValidationUtil.isValid(vObject.getFilter9Val()) ? vObject.getFilter9Val() : "''");
		query = query.replaceAll("#PROMPT_VALUE_10#",
				ValidationUtil.isValid(vObject.getFilter10Val()) ? vObject.getFilter10Val() : "''");
		
		query = query.replaceAll("#NS_PROMPT_VALUE_1#",
				ValidationUtil.isValid(vObject.getFilter1Val()) ? vObject.getFilter1Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_2#",
				ValidationUtil.isValid(vObject.getFilter2Val()) ? vObject.getFilter2Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_3#",
				ValidationUtil.isValid(vObject.getFilter3Val()) ? vObject.getFilter3Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_4#",
				ValidationUtil.isValid(vObject.getFilter4Val()) ? vObject.getFilter4Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_5#",
				ValidationUtil.isValid(vObject.getFilter5Val()) ? vObject.getFilter5Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_6#",
				ValidationUtil.isValid(vObject.getFilter6Val()) ? vObject.getFilter6Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_7#",
				ValidationUtil.isValid(vObject.getFilter7Val()) ? vObject.getFilter7Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_8#",
				ValidationUtil.isValid(vObject.getFilter8Val()) ? vObject.getFilter8Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_9#",
				ValidationUtil.isValid(vObject.getFilter9Val()) ? vObject.getFilter9Val().replaceAll("'", "") : "''");
		query = query.replaceAll("#NS_PROMPT_VALUE_10#",
				ValidationUtil.isValid(vObject.getFilter10Val()) ? vObject.getFilter10Val().replaceAll("'", "") : "''");
		
		
		HashVariablesVb promptsVb = new HashVariablesVb();
		promptsVb.setPromptValue1(vObject.getFilter1Val());
		promptsVb.setPromptValue2(vObject.getFilter2Val());
		promptsVb.setPromptValue3(vObject.getFilter3Val());
		promptsVb.setPromptValue4(vObject.getFilter4Val());
		promptsVb.setPromptValue5(vObject.getFilter5Val());
		promptsVb.setPromptValue6(vObject.getFilter6Val());
		promptsVb.setPromptValue7(vObject.getFilter7Val());
		promptsVb.setPromptValue8(vObject.getFilter8Val());
		promptsVb.setPromptValue9(vObject.getFilter9Val());
		promptsVb.setPromptValue10(vObject.getFilter10Val());
		BeanUtils.copyProperties(vObject, promptsVb);
		query = commonDao.applyUserRestriction(query);
		query = applyPrPromptChange(query,promptsVb);
		query = applySpecialPrompts(query,promptsVb);
		return query;
	}

	public LinkedHashMap<String, String> getHashVariablesfromColXml(String hashVarXml, ReportsVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		LinkedHashMap<String, String> hashVarMap = new LinkedHashMap<String, String>();
		try {
			if (ValidationUtil.isValid(hashVarXml)) {
				hashVarXml = ValidationUtil.isValid(hashVarXml) ? hashVarXml.replaceAll("\n", "").replaceAll("\r", ""): "";
				String hashVarDetXml = CommonUtils.getXmlTagValue(hashVarXml, "HASHVARIABLES").trim();
				int colCount = 0;
				
				colCount = Integer.parseInt(CommonUtils.getXmlTagValue(hashVarDetXml, "HASHVARIABLE_COUNT"));
				for (int i = 1; i <= colCount; i++) {
					String refXml = CommonUtils.getXmlTagValue(hashVarDetXml, "HASHVARIABLE" + i).trim().toUpperCase();
					if (!ValidationUtil.isValid(refXml))
						continue;
					String variable = CommonUtils.getXmlTagValue(refXml, "VARIABLE");
					String sourceId = CommonUtils.getXmlTagValue(refXml, "SOURCEID");
					if (ValidationUtil.isValid(sourceId)) {
						CommonApiModel commonApiVb = new CommonApiModel();
						commonApiVb.setQueryId(sourceId);
						exceptionCode = commonApiDao.getCommonResultDataFetch(commonApiVb);
						if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
							ArrayList result = new ArrayList();
							result = (ArrayList) exceptionCode.getResponse();
							HashMap<String, String> resultData = (HashMap<String, String>) result.get(0);
			                Entry<String, String> firstEntry = resultData.entrySet().iterator().next();
							String value = firstEntry.getValue();
							hashVarMap.put(variable, value);
						}
					}
				}
			}
		} catch (Exception e) {
			// e.printStackTrace();
		}
		return hashVarMap;
	}
	public String applyColumnHashVar(String sqlQuery,HashVariablesVb promptVb) {
		try {
			if(promptVb.getHashVarXmlMap() != null && promptVb.getHashVarXmlMap().size() > 0) {
				for(Map.Entry<String,String> hashVarmap : promptVb.getHashVarXmlMap().entrySet()) {
					String hashVar = "#"+hashVarmap.getKey()+"#";
					String hashVal = hashVarmap.getValue();
					String promptArray[][] = new String[10][10];
					if(ValidationUtil.isValid(hashVal)) {
						promptArray = commonDao.PromptSplit(hashVal,sqlQuery,promptArray,0);
					}
					hashVal = hashVarmap.getValue().replaceAll(",", "','");
					sqlQuery = sqlQuery.replaceAll(hashVar, "'"+hashVal+"'");
					sqlQuery = sqlQuery.replaceAll("#NS_"+hashVarmap.getKey()+"#", hashVal);
					for(int i = 1;i < 11;i++) {
						for(int j = 1;j < 11; j++) {
							if(ValidationUtil.isValid(promptArray[i-1][j-1])) {
								if(sqlQuery.contains("#"+hashVarmap.getKey()+"_"+i+"."+j+"#")) 
									sqlQuery =sqlQuery.replace("#"+hashVarmap.getKey()+"_"+i+"."+j+"#", promptArray[i-1][j-1]);
								if(sqlQuery.contains("#NS_"+hashVarmap.getKey()+"_"+i+"."+j+"#"))
									sqlQuery =sqlQuery.replace("#NS_"+hashVarmap.getKey()+"_"+i+"."+j+"#", promptArray[i-1][j-1].replaceAll("'", ""));
								if(sqlQuery.contains("#PF_"+hashVarmap.getKey()+"_"+i+"."+j+"#"))
									sqlQuery = pfPromptHashReplace(sqlQuery, "#PF_"+hashVarmap.getKey()+"_"+i+"."+j+"(", promptArray[i-1][j-1]);
							}else {
								sqlQuery =sqlQuery.replace("#"+hashVarmap.getKey()+"_"+i+"."+j+"#", "NULL");
								sqlQuery =sqlQuery.replace("#NS_"+hashVarmap.getKey()+"_"+i+"."+j+"#", "NULL");
							}
						}	
					}
				}
			}
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return sqlQuery;
	}
	public String getDecimalCount(ReportsVb vObject,String queryId) {
		String decimalCount = "";
		try {
			ReportFilterVb reportFilterVb = new ReportFilterVb();
			reportFilterVb.setFilterSourceId(queryId);
			reportFilterVb.setFilter1Val(vObject.getPromptValue1());
			reportFilterVb.setFilter2Val(vObject.getPromptValue2());
			reportFilterVb.setFilter3Val(vObject.getPromptValue3());
			reportFilterVb.setFilter4Val(vObject.getPromptValue4());
			reportFilterVb.setFilter5Val(vObject.getPromptValue5());
			reportFilterVb.setFilter6Val(vObject.getPromptValue6());
			reportFilterVb.setFilter7Val(vObject.getPromptValue7());
			reportFilterVb.setFilter8Val(vObject.getPromptValue8());
			reportFilterVb.setFilter9Val(vObject.getPromptValue9());
			reportFilterVb.setFilter10Val(vObject.getPromptValue10());
			ExceptionCode exceptionCode = getReportFilterSourceValue(reportFilterVb);
			LinkedHashMap<String, String> filterMap = (LinkedHashMap<String, String>)exceptionCode.getResponse();
			Map.Entry<String,String> entryset = filterMap.entrySet().iterator().next();
			decimalCount = entryset.getValue();
		} catch(Exception e) {
			e.printStackTrace();
		}
		return decimalCount;
	}

	private ArrayList<ColumnHeadersVb> formColumnHeaders(String columnName,
			int ctr, String colType, ArrayList<ColumnHeadersVb> colHeadersDetLst) {
		ColumnHeadersVb colHeader = new ColumnHeadersVb();
		boolean isUnusedColumn = Optional.ofNullable(reportUnusedColumns)
				.map(cols -> cols.toUpperCase().contains(columnName.toUpperCase())).orElse(false);

		if (isUnusedColumn)
			ctr--;

		colHeader.setLabelColNum(ctr);
		colHeader.setLabelRowNum(1);
		colHeader.setCaption(columnName); // Directly using columnName
		colHeader.setDbColumnName(columnName);

		String columnType = Optional.ofNullable(reportcolTypes)
				.filter(types -> types.toUpperCase().contains(colType.toUpperCase())).map(types -> "T").orElse("N");
		colHeader.setColType(columnType);

		colHeader.setRowspan(0);
		colHeader.setColspan(0);
		colHeader.setDrillDownLabel(false);
		colHeadersDetLst.add(colHeader);
		return colHeadersDetLst;
	}
	public ExceptionCode getReportsResultData(String query,ReportsVb vObj){
		ExceptionCode exceptionCode = new ExceptionCode();
		ArrayList datalst = new ArrayList(); 
		try
		{	
			ResultSetExtractor mapper = new ResultSetExtractor() {
				public Object extractData(ResultSet rsData)  throws SQLException, DataAccessException {
					ResultSetMetaData metaData = rsData.getMetaData();
					int colCount = metaData.getColumnCount();
					Boolean dataPresent = false;
					int ctr = 0;
					int rowNum = 1;
					Boolean columnHeaderFetch = false;
					ArrayList<String> collst =new ArrayList<>();
					while(rsData.next()){
						ArrayList<ColumnHeadersVb> colHeadersDetLst = new ArrayList<>();
						HashMap<String,String> columns = new HashMap<String,String>();
						dataPresent = true;
						for(int cn = 1;cn <= colCount;cn++) {
							String columnName = metaData.getColumnName(cn).toUpperCase();
							ctr++;
							if("DD_KEY_ID".equalsIgnoreCase(columnName)) {
								columns.put("DDKEYID", rsData.getString(columnName));
							}else if("EXTRA_ATTR".equalsIgnoreCase(columnName)) {
								String extraAttr = rsData.getString(columnName);
								if(ValidationUtil.isValid(extraAttr)) {
									String extraAttrDecArr[] = extraAttr.split(",");
									if(extraAttrDecArr != null && extraAttrDecArr.length > 0) {
										for (String str : extraAttrDecArr) {
											int indexOfColon = str.indexOf(':');
											if(indexOfColon != -1)
												columns.put(str.substring(0, indexOfColon),str.substring(indexOfColon+1, str.length()));
										}
									}
								}
							} else{
								columns.put(columnName, rsData.getString(columnName));
							}
							if(vObj.getColumnHeaderslst()== null || vObj.getColumnHeaderslst().isEmpty() && !columnHeaderFetch) {
								collst.add(columnName);
								colHeadersDetLst = formColumnHeaders(columnName,ctr,metaData.getColumnTypeName(cn),colHeadersDetLst);
							}
						}
						columnHeaderFetch = true;
						if(colHeadersDetLst !=null && colHeadersDetLst.size() > 0)
							exceptionCode.setResponse1(colHeadersDetLst);
						if(ValidationUtil.isValid(vObj.getDdKeyColName())) {
							columns.put("DDKEYID", rsData.getString(vObj.getDdKeyColName()));
						} else if(ValidationUtil.isValid(vObj.getParentKeyColName())) {
							columns.put("DDKEYID", rsData.getString(vObj.getParentKeyColName()));
						}
						if(vObj.getColumnHeaderslst() != null && vObj.getColumnHeaderslst().size() > 0) {
							for (ColumnHeadersVb colHeader : vObj.getColumnHeaderslst()){
								String orgValue = "";
								orgValue = columns.get(colHeader.getDbColumnName().toUpperCase());
								if(StringUtils.isEmpty(orgValue)) continue;
								orgValue = orgValue.trim();
								if(ValidationUtil.isValid(colHeader.getColType())) {
									if("N".equalsIgnoreCase(colHeader.getColType()) || "F".equalsIgnoreCase(colHeader.getColType())) {
										orgValue = orgValue.replaceAll(",", "");
										orgValue = "Y".equalsIgnoreCase(colHeader.getShowAbsolute()) ?
												orgValue.replaceFirst("-", "") : orgValue ;
										BigDecimal dbValue = new BigDecimal(orgValue);
										int scalingFactor = colHeader.getScalingFactor() > 1 ? colHeader.getScalingFactor(): vObj.getScalingFactor();
										if(scalingFactor > 1)
										  dbValue = ValidationUtil.scaleValue(dbValue,scalingFactor); 
										 
										orgValue = String.valueOf(dbValue);
									}
								}
								columns.put(colHeader.getDbColumnName().toUpperCase(), colHeader.getPrefix()+orgValue+colHeader.getSuffix());
							}
						}
						if(!columnHeaderFetch) {
							StringJoiner missingColumns = new StringJoiner(",");
							vObj.getColumnHeaderslst().forEach(colHeadersDataVb -> {
								if(!collst.contains(colHeadersDataVb.getDbColumnName())) {
									missingColumns.add(colHeadersDataVb.getDbColumnName());
								}
							});
							if(ValidationUtil.isValid(missingColumns.toString())) {
								exceptionCode.setErrorMsg(missingColumns+"these Source columns are not maintained  in the Result set");
								exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
								break;
							}
						}
						columns.put("INDEXING",""+rowNum);//This is only for front-end scroll purpose not used anywhere in report.
						datalst.add(columns);
						if(rsData.getRow() == vObj.getMaxRecords())
							break;
						columnHeaderFetch = true;
						rowNum++;
					}
					if(datalst == null && datalst.isEmpty()) {
						exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
					}
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setResponse(datalst);
					return exceptionCode;
				}
			};
			return (ExceptionCode)getJdbcTemplate().query(query, mapper);
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
	}
	public List<PrdSsbiFormulaConfigVb> getFormulaDetails() {
        String sql = "select FORMULA_ID, DESCRIPTION, FORMULA,FORMULA_SCRIPT from PRD_SSBI_FORMULA_CONFIG";
        RowMapper mapper = new RowMapper() {
			@Override
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdSsbiFormulaConfigVb vObject = new PrdSsbiFormulaConfigVb();
				vObject.setFormulaId(rs.getString("FORMULA_ID"));  
				vObject.setFormulaDesc(rs.getString("DESCRIPTION"));
				vObject.setFormula(rs.getString("FORMULA"));
				vObject.setHashVariables(getFormulaHashVariables(vObject.getFormula()));
				vObject.setFormulaScript(rs.getString("FORMULA_SCRIPT"));
				return vObject;
			}
		};
		return getJdbcTemplate().query(sql,mapper);
    }
	public String getFormulaHashVariables(String formula) {
		String result = "";
		try {
	        Pattern pattern = Pattern.compile("#(.*?)#");
	        Matcher matcher = pattern.matcher(formula);
	        Set<String> variables = new TreeSet<>();

	        while (matcher.find()) {
	            variables.add(matcher.group());
	        }
	        result = String.join(",", variables);
		} catch (Exception e) {
			return "";
		}
		return result;
	}
	public LinkedHashMap<String, String> getFormulaDetailsAsMap() {
	    String sql = "select FORMULA_ID, DESCRIPTION, FORMULA from PRD_SSBI_FORMULA_CONFIG";

	    return getJdbcTemplate().query(sql, rs -> {
	    	LinkedHashMap<String, String> formulaMap = new LinkedHashMap<>();
	        while (rs.next()) {
	            formulaMap.put(rs.getString("FORMULA_ID"), rs.getString("FORMULA"));
	        }
	        return formulaMap;
	    });
	}
	public Boolean evaluateFormula(String formula) {
		try {
			// Check for valid characters using regex (allows A-Z, 0-9, operators, parentheses, underscore and spaces )
	        String regex = "^[A-Z0-9+\\-*/()\\s_]+$";
	        if (!Pattern.matches(regex, formula)) {
	            return false;
	        }

	        // Check for balanced parentheses using a counter
	        int balance = 0;
	        for (char ch : formula.toCharArray()) {
	            if (ch == '(') {
	                balance++;
	            } else if (ch == ')') {
	                balance--;
	                if (balance < 0) { // More closing than opening
	                    return false;
	                }
	            }
	        }
	        if (balance != 0) { // Ensure all parentheses are closed
	            return false;
	        }

	        // Check for invalid consecutive operators (e.g., '+++', '**', etc.)
	        if (hasConsecutiveOperators(formula)) {
	            return false;
	        }

	        // Check for operator placement (e.g., no operators before variables/numbers)
	        if (hasInvalidOperatorPlacement(formula)) {
	            return false;
	        }

	        // Check for multiple consecutive parentheses (e.g., '()' or '(())' with unnecessary nesting)
	        if (hasMultipleConsecutiveParentheses(formula)) {
	            return false;
	        }

	        // Check if the formula starts or ends with an operator
	        if (formula.startsWith("+") || formula.startsWith("-") || formula.startsWith("*") || formula.startsWith("/")
	            || formula.endsWith("+") || formula.endsWith("-") || formula.endsWith("*") || formula.endsWith("/")) {
	            return false;
	        }
	       
		} catch (Exception e) {
			return false;
		}
		 return true;
	}

	private static boolean hasConsecutiveOperators(String formula) {
		// Define a regex for consecutive operators (e.g., +++, **, --, etc.)
		String operatorRegex = "[+\\-*/]{2,}";
		return Pattern.compile(operatorRegex).matcher(formula).find();
	}

	private static boolean hasInvalidOperatorPlacement(String formula) {
		// Operators should not appear directly before or after another operator, or at
		// the start of a number/variable
		String regex = "[+\\-*/]{2,}|^[+\\-*/]|[0-9A-Z][+\\-*/]{1,}";
		return Pattern.compile(regex).matcher(formula).find();
	}

	private static boolean hasMultipleConsecutiveParentheses(String formula) {
		// Check for consecutive parentheses like () or nested empty parentheses
		String regex = "\\(\\s*\\)|\\(\\(.*\\)";
		return Pattern.compile(regex).matcher(formula).find();
	}
	private String generateFormulaScript(List<ColumnHeadersVb> colHeaderslst) {
	    List<String> derivedColsList = new ArrayList<>();
	    List<PrdSsbiFormulaConfigVb> formulaLst = getFormulaDetails();
	    Map<String, String> formulaMap = new HashMap<>();
	    if(formulaLst != null && !formulaLst.isEmpty()) {
	    	for (PrdSsbiFormulaConfigVb formula : formulaLst) {
		        formulaMap.put(formula.getFormulaId().toLowerCase(), formula.getFormulaScript());
		    }
	    }
	    for (ColumnHeadersVb colHeader : colHeaderslst) {
	        if (ValidationUtil.isValid(colHeader.getFormulaId())) {
	            String formulaScript = formulaMap.get(colHeader.getFormulaId().toLowerCase());
	            if (formulaScript != null) {
	                String[] formulaArr = colHeader.getFormula().split("!@#");
	                for (String str : formulaArr) {
	                    String[] formulaCols = str.split(":");
	                    if (formulaCols.length == 2) {
	                        formulaScript = formulaScript.replace(formulaCols[0], formulaCols[1]);
	                    }
	                }
	                colHeader.setFormula(formulaScript);
	            }
	        }
	        if(colHeader.getColType().equals(Constants.USER_DEF_FORMULA)) {
	        	if(evaluateFormula(colHeader.getFormula())){
	        		derivedColsList.add("(" + colHeader.getFormula() + ") " + colHeader.getDbColumnName());
	        	}
	        } else {
	        	derivedColsList.add("(" + colHeader.getFormula() + ") " + colHeader.getDbColumnName());
	        }
	    }
	    return derivedColsList.isEmpty() ? "" : "," + String.join(",", derivedColsList);
	}

}