package com.vision.dao;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.SmartSearchVb;
import com.vision.vb.VcForQueryReportVb;

@Component
public class PrdSsbiQueryConfigDao extends AbstractDao<PrdQueryConfig> {
	
	@Autowired
	PrdSsbiDesignQueryDao prdDesignQueryDao;
	
	@Autowired
	CommonApiDao commonApiDao;
	
	@Autowired
	CommonDao commonDao;

/*******Mapper Start**********/

	String ApplicationIdAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8000 AND ALPHA_SUB_TAB = TAPPR.APPLICATION_ID) APPLICATION_ID_DESC, ";
	String ApplicationIdAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8000 AND ALPHA_SUB_TAB = TPEND.APPLICATION_ID) APPLICATION_ID_DESC, ";

	String DataRefTypeAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8009 AND ALPHA_SUB_TAB = TAPPR.DATA_REF_TYPE) DATA_REF_TYPE_DESC, ";
	String DataRefTypeAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8009 AND ALPHA_SUB_TAB = TPEND.DATA_REF_TYPE) DATA_REF_TYPE_DESC, ";
	
	String queryMethodAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8014 AND ALPHA_SUB_TAB = TAPPR.QUERY_METHOD) QUERY_METHOD_DESC, ";
	String queryMethodAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8014 AND ALPHA_SUB_TAB = TPEND.QUERY_METHOD) QUERY_METHOD_DESC, ";
	
	String DesignTypeAtApprDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8013 AND ALPHA_SUB_TAB = TAPPR.DESIGN_TYPE) DESIGN_TYPE_DESC, ";
	String DesignTypeAtPendDesc = "(SELECT ALPHA_SUBTAB_DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_TAB= 8013 AND ALPHA_SUB_TAB = TPEND.DESIGN_TYPE) DESIGN_TYPE_DESC, ";
	
	String StatusNtApprDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 1 AND NUM_SUB_TAB = TAPPR.STATUS) STATUS_DESC, ";
	String StatusNtPendDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 1 AND NUM_SUB_TAB = TPEND.STATUS) STATUS_DESC, ";

	String RecordIndicatorNtApprDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 7 AND NUM_SUB_TAB = TAPPR.RECORD_INDICATOR) RECORD_INDICATOR_DESC, ";
	String RecordIndicatorNtPendDesc = "(SELECT NUM_SUBTAB_DESCRIPTION FROM NUM_SUB_TAB WHERE NUM_TAB= 7 AND NUM_SUB_TAB = TPEND.RECORD_INDICATOR) RECORD_INDICATOR_DESC, ";
	
	@Override
	protected RowMapper getMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdQueryConfig vObject = new PrdQueryConfig();
				vObject.setApplicationIdAt(rs.getString("APPLICATION_ID_AT"));
				vObject.setApplicationId(rs.getString("APPLICATION_ID"));
				vObject.setApplicationIdDesc(rs.getString("APPLICATION_ID_DESC"));
				vObject.setDataRefId(rs.getString("DATA_REF_ID"));
				vObject.setDescription(rs.getString("DESCRIPTION"));
				vObject.setDataRefTypeAt(rs.getInt("DATA_REF_TYPE_AT"));
				vObject.setDataRefType(rs.getString("DATA_REF_TYPE"));
				vObject.setDataRefTypeDesc(rs.getString("DATA_REF_TYPE_DESC"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getInt("MAKER"));
				vObject.setVerifier(rs.getInt("VERIFIER"));
				vObject.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				vObject.setStatusDesc(rs.getString("STATUS_DESC"));
				vObject.setMakerName(rs.getString("MAKER_NAME"));
				vObject.setVerifierName(rs.getString("VERIFIER_NAME"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDbConnectionName(rs.getString("DB_CONNECTION_NAME"));
				vObject.setDesignType(rs.getString("DESIGN_TYPE"));
				vObject.setCatalogId(rs.getString("CATALOG_ID"));
				vObject.setDesignTypeDesc(rs.getString("DESIGN_TYPE_DESC"));
				return vObject;
			}
		};
		return mapper;
	}
	protected RowMapper getQueryResultsMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdQueryConfig vObject = new PrdQueryConfig();
				vObject.setApplicationIdAt(rs.getString("APPLICATION_ID_AT"));
				vObject.setApplicationId(rs.getString("APPLICATION_ID"));
				vObject.setApplicationIdDesc(rs.getString("APPLICATION_ID_DESC"));
				vObject.setDataRefId(rs.getString("DATA_REF_ID"));
				vObject.setDescription(rs.getString("DESCRIPTION"));
				vObject.setQueryProc(rs.getString("QUERY"));
				vObject.setDataRefTypeAt(rs.getInt("DATA_REF_TYPE_AT"));
				vObject.setDataRefType(rs.getString("DATA_REF_TYPE"));
				vObject.setDataRefTypeDesc(rs.getString("DATA_REF_TYPE_DESC"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				vObject.setRecordIndicatorNt(rs.getInt("RECORD_INDICATOR_NT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setMaker(rs.getInt("MAKER"));
				vObject.setVerifier(rs.getInt("VERIFIER"));
				vObject.setRecordIndicatorDesc(rs.getString("RECORD_INDICATOR_DESC"));
				vObject.setStatusDesc(rs.getString("STATUS_DESC"));
				vObject.setMakerName(rs.getString("MAKER_NAME"));
				vObject.setVerifierName(rs.getString("VERIFIER_NAME"));
				vObject.setInternalStatus(rs.getInt("INTERNAL_STATUS"));
				vObject.setDateLastModified(rs.getString("DATE_LAST_MODIFIED"));
				vObject.setDateCreation(rs.getString("DATE_CREATION"));
				vObject.setDbConnectionName(rs.getString("DB_CONNECTION_NAME"));
				vObject.setDesignType(rs.getString("DESIGN_TYPE"));
				vObject.setCatalogId(rs.getString("CATALOG_ID"));
				vObject.setQueryMethod(rs.getString("QUERY_METHOD"));
				vObject.setQueryMethodDesc(rs.getString("QUERY_METHOD_DESC"));
				return vObject;
			}
		};
		return mapper;
	}

/*******Mapper End**********/
	public List<PrdQueryConfig> getQueryPopupResults(PrdQueryConfig dObj){

		Vector<Object> params = new Vector<Object>();
		
		StringBuffer strBufApprove = new StringBuffer("SELECT * FROM (Select TAppr.APPLICATION_ID_AT"
			+ ",TAppr.APPLICATION_ID,"+ApplicationIdAtApprDesc+""
			+ " TAppr.DATA_REF_ID"
			+ ",TAppr.DESCRIPTION"
			+ ",TAppr.DATA_REF_TYPE_AT,"+DataRefTypeAtApprDesc+""
			+ " TAppr.DATA_REF_TYPE"
			+ ",TAppr.STATUS_NT,"+StatusNtApprDesc+""
			+ " TAppr.STATUS"
			+ ",TAppr.RECORD_INDICATOR_NT,"+RecordIndicatorNtApprDesc+""
			+ " TAppr.RECORD_INDICATOR"
			+ ",TAppr.MAKER"
			+ ",TAppr.VERIFIER"
			+ ",TAppr.DESIGN_TYPE, TAppr.CATALOG_ID,"+DesignTypeAtApprDesc+""
			+ " 	(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME,"
			+ "  (SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME "
			+ ",TAppr.INTERNAL_STATUS,"
			+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TAPPR.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "
			+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
			+ ",TAppr.DB_CONNECTION_NAME"
			+ " from PRD_QUERY_CONFIG TAppr ) TAppr ");
		
		/*String strWhereNotExists = new String( " Not Exists (Select 'X' From PRD_QUERY_CONFIG_PEND TPend Where TPend.DATA_REF_ID = TAppr.DATA_REF_ID)");
		
		StringBuffer strBufPending = new StringBuffer("SELECT * FROM ( Select TPend.APPLICATION_ID_AT"
				+ ",TPend.APPLICATION_ID,"+ApplicationIdAtPendDesc+""
				+ " TPend.DATA_REF_ID"
				+ ",TPend.DESCRIPTION"
				//+ ",TPend.QUERY"
				+ ",TPend.DATA_REF_TYPE_AT,"+DataRefTypeAtPendDesc+""
				+ " TPend.DATA_REF_TYPE"
				+ ",TPend.STATUS_NT,"+StatusNtPendDesc+""
				+ " TPend.STATUS"
				+ ",TPend.RECORD_INDICATOR_NT,"+RecordIndicatorNtPendDesc+""
				+ " TPend.RECORD_INDICATOR"
				+ ",TPend.MAKER"
				+ ",TPend.VERIFIER"
				+ ",TPend.DESIGN_TYPE, TPend.CATALOG_ID"
				+ " ,	(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.MAKER,0) ) MAKER_NAME,"
				+ "  (SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.VERIFIER,0) ) VERIFIER_NAME "
				+ ",TPend.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TPend.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TPend.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "
				+ "	"+dbFunctionFormats("TPend.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ ",TPend.DB_CONNECTION_NAME"
				+ " from PRD_QUERY_CONFIG_PEND TPend ) TPend");*/
		try
			{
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
							case "dataRefId":
								CommonUtils.addToQuerySearch(" upper(TAppr.DATA_REF_ID) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "description":
								CommonUtils.addToQuerySearch(" upper(TAppr.DESCRIPTION) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "dataRefTypeDesc":
								CommonUtils.addToQuerySearch(" upper(TAppr.DATA_REF_TYPE_DESC) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "designTypeDesc":
								CommonUtils.addToQuerySearch(" upper(TAppr.DESIGN_TYPE_DESC) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "dbConnectionName":
								CommonUtils.addToQuerySearch(" upper(TAppr.DB_CONNECTION_NAME) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "statusDesc":
								CommonUtils.addToQuerySearch(" upper(TAppr.STATUS_DESC) "+ val, strBufApprove, data.getJoinType());
								break;
		
							case "recordIndicatorDesc":
								CommonUtils.addToQuerySearch(" upper(TAppr.RECORD_INDICATOR_DESC) "+ val, strBufApprove, data.getJoinType());
								break;

							default:
						}
						count++;
					}
				}
			String orderBy=" Order By DATE_LAST_MODIFIED_1 DESC ";
			return getQueryPopupResults(dObj,null, strBufApprove, null, orderBy, params);

			}catch(Exception ex){
				ex.printStackTrace();
				logger.error(((strBufApprove==null)? "strBufApprove is Null":strBufApprove.toString()));
				logger.error("UNION");

				if (params != null)
					for(int i=0 ; i< params.size(); i++)
						logger.error("objParams[" + i + "]" + params.get(i).toString());
			return null;

			}
	}
	public List<PrdQueryConfig> getQueryResults(PrdQueryConfig dObj, int intStatus){
		setServiceDefaults();
		List<PrdQueryConfig> collTemp = null;
		final int intKeyFieldsCount = 1;
		String strQueryAppr = new String("Select TAppr.APPLICATION_ID_AT"
				+ ",TAppr.APPLICATION_ID,"+ApplicationIdAtApprDesc+""
				+ " TAppr.DATA_REF_ID"
				+ ",TAppr.DESCRIPTION"
				+ ",TAppr.QUERY"
				+ ",TAppr.DATA_REF_TYPE_AT,"+DataRefTypeAtApprDesc+""
				+ " TAppr.DATA_REF_TYPE"
				+ ",TAppr.STATUS_NT,"+StatusNtApprDesc+""
				+ " TAppr.STATUS"
				+ ",TAppr.RECORD_INDICATOR_NT,"+RecordIndicatorNtApprDesc+""
				+ " TAppr.RECORD_INDICATOR"
				+ ",TAppr.MAKER"
				+ ",TAppr.VERIFIER"
				+ ",TAppr.DESIGN_TYPE, TAppr.CATALOG_ID,TAppr.QUERY_METHOD,"+queryMethodAtApprDesc+" "
				+ " 	(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME,"
				+ "  (SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME "
				+ ",TAppr.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
				+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ ",TAppr.DB_CONNECTION_NAME"
				+ " From PRD_QUERY_CONFIG TAppr WHERE DATA_REF_ID = ?  ");
		
		String strQueryPend = new String("Select TPend.APPLICATION_ID_AT"
				+ ",TPend.APPLICATION_ID,"+ApplicationIdAtPendDesc+""
				+ " TPend.DATA_REF_ID"
				+ ",TPend.DESCRIPTION"
				+ ",TPend.QUERY"
				+ ",TPend.DATA_REF_TYPE_AT,"+DataRefTypeAtPendDesc+""
				+ " TPend.DATA_REF_TYPE"
				+ ",TPend.STATUS_NT,"+StatusNtPendDesc+""
				+ " TPend.STATUS"
				+ ",TPend.RECORD_INDICATOR_NT,"+RecordIndicatorNtPendDesc+""
				+ " TPend.RECORD_INDICATOR"
				+ ",TPend.MAKER"
				+ ",TPend.VERIFIER"
				+ ",TPend.DESIGN_TYPE, TPend.CATALOG_ID,TPend.QUERY_METHOD,"+queryMethodAtPendDesc+" "
				+ " 	(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.MAKER,0) ) MAKER_NAME,"
				+ "  (SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TPend.VERIFIER,0) ) VERIFIER_NAME "
				+ ",TPend.INTERNAL_STATUS,"
				+ "	"+dbFunctionFormats("TPend.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED, "
				+ "	"+dbFunctionFormats("TPend.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
				+ ",TPend.DB_CONNECTION_NAME"
				+ " From PRD_QUERY_CONFIG_PEND TPend WHERE DATA_REF_ID = ?  ");

		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = dObj.getDataRefId();

		try{
			if(!dObj.isVerificationRequired()){intStatus =0;}
			if(intStatus == 0)
			{
				logger.info("Executing approved query");
				collTemp = getJdbcTemplate().query(strQueryAppr.toString(),objParams,getQueryResultsMapper());
			}else{
				logger.info("Executing pending query");
				collTemp = getJdbcTemplate().query(strQueryPend.toString(),objParams,getQueryResultsMapper());
			}
			return collTemp;
		}catch(Exception ex){
				ex.printStackTrace();
				logger.error("Error: getQueryResults Exception :   ");
				if(intStatus == 0)
					logger.error(((strQueryAppr == null) ? "strQueryAppr is Null" : strQueryAppr.toString()));

				if (objParams != null)
				for(int i=0 ; i< objParams.length; i++)
					logger.error("objParams[" + i + "]" + objParams[i].toString());
				return null;
				}
	}
	@Override
	protected List<PrdQueryConfig> selectApprovedRecord(PrdQueryConfig vObject){
		return getQueryResults(vObject, Constants.STATUS_ZERO);
	}


	@Override
	protected List<PrdQueryConfig> doSelectPendingRecord(PrdQueryConfig vObject){
		return getQueryResults(vObject, Constants.STATUS_PENDING);
	}


	@Override
	protected int getStatus(PrdQueryConfig records){return records.getDbStatus();}


	@Override
	protected void setStatus(PrdQueryConfig vObject,int status){vObject.setDbStatus(status);}


	@Override
	public int doInsertionAppr(PrdQueryConfig vObject){
		setServiceDefaults();
		String query =	"Insert Into PRD_QUERY_CONFIG (APPLICATION_ID_AT, APPLICATION_ID, DATA_REF_ID, DESCRIPTION, "
				+ "QUERY, DATA_REF_TYPE_AT, DATA_REF_TYPE, STATUS_NT, STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, "
				+ "MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION, DB_CONNECTION_NAME,DESIGN_TYPE,"
				+ "CATALOG_ID,QUERY_METHOD,COLUMNS_METADATA)"+ 
		 " Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+", ?, ?, ?, ?,?)"; 
		Object[] args = {vObject.getApplicationIdAt(), vObject.getApplicationId(), vObject.getDataRefId(), 
				vObject.getDescription(), vObject.getQueryProc(), vObject.getDataRefTypeAt(), vObject.getDataRefType(),
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), 
				vObject.getMaker(), vObject.getVerifier(), vObject.getInternalStatus() , vObject.getDbConnectionName(),
				vObject.getDesignType(),vObject.getCatalogId(),vObject.getQueryMethod(),vObject.getColumnMetaData()};

		 return getJdbcTemplate().update(query,args);
	}
	@Override
	public int doInsertionPend(PrdQueryConfig vObject){
		String query =	"Insert Into PRD_QUERY_CONFIG_PEND (APPLICATION_ID_AT, APPLICATION_ID, DATA_REF_ID, DESCRIPTION, "
				+ "QUERY, DATA_REF_TYPE_AT, DATA_REF_TYPE, STATUS_NT, STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, "
				+ "MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION, DB_CONNECTION_NAME,DESIGN_TYPE,"
				+ "CATALOG_ID,QUERY_METHOD,COLUMNS_METADATA)"+ 
		 " Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+", "+getDbFunction("SYSDATE")+", ?, ?, ?, ?,?)"; 
		Object[] args = {vObject.getApplicationIdAt(), vObject.getApplicationId(), vObject.getDataRefId(), 
				vObject.getDescription(), vObject.getQueryProc().replaceAll("\n", " "), vObject.getDataRefTypeAt(), vObject.getDataRefType(),
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), 
				vObject.getMaker(), vObject.getVerifier(), vObject.getInternalStatus() , vObject.getDbConnectionName(),
				vObject.getDesignType(),vObject.getCatalogId(),vObject.getQueryMethod(),vObject.getColumnMetaData()};

		 return getJdbcTemplate().update(query,args);
	}


	@Override
	protected int doInsertionPendWithDc(PrdQueryConfig vObject){
		String query =	"Insert Into PRD_QUERY_CONFIG_PEND (APPLICATION_ID_AT, APPLICATION_ID, DATA_REF_ID, DESCRIPTION, "
				+ "QUERY, DATA_REF_TYPE_AT, DATA_REF_TYPE, STATUS_NT, STATUS, RECORD_INDICATOR_NT, RECORD_INDICATOR, "
				+ "MAKER, VERIFIER, INTERNAL_STATUS, DATE_LAST_MODIFIED, DATE_CREATION, DB_CONNECTION_NAME,DESIGN_TYPE,"
				+ "CATALOG_ID,QUERY_METHOD,COLUMNS_METADATA)"+ 
		 " Values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "+getDbFunction("SYSDATE")+","+getDbFunction("DATE_CREATION")+" , ?, ?, ?, ?,?)"; 
		Object[] args = {vObject.getApplicationIdAt(), vObject.getApplicationId(), vObject.getDataRefId(), 
				vObject.getDescription(), vObject.getQueryProc(), vObject.getDataRefTypeAt(), vObject.getDataRefType(),
				vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(), vObject.getRecordIndicator(), 
				vObject.getMaker(), vObject.getVerifier(), vObject.getInternalStatus() ,vObject.getDateCreation(), 
				vObject.getDbConnectionName(),vObject.getDesignType(),vObject.getCatalogId(),vObject.getQueryMethod(),vObject.getColumnMetaData()};

		 return getJdbcTemplate().update(query,args);
	}
	@Override
	protected int doUpdateAppr(PrdQueryConfig vObject){
	String query = "Update PRD_QUERY_CONFIG Set APPLICATION_ID_AT = ?, APPLICATION_ID = ?, DESCRIPTION = ?, QUERY = ?, "
			+ " DATA_REF_TYPE_AT = ?, DATA_REF_TYPE = ?, STATUS_NT = ?, STATUS = ?, RECORD_INDICATOR_NT = ?, "
			+ " RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ?, INTERNAL_STATUS = ?, DESIGN_TYPE = ?, CATALOG_ID = ?,"
			+ " QUERY_METHOD = ?,COLUMNS_METADATA = ?,  "
			+ " DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+", DB_CONNECTION_NAME = ? WHERE DATA_REF_ID = ? ";
	
		Object[] args = {vObject.getApplicationIdAt() , vObject.getApplicationId() , vObject.getDescription() , vObject.getQueryProc().replaceAll("\n", " ") , 
				vObject.getDataRefTypeAt() , vObject.getDataRefType() , vObject.getStatusNt() , vObject.getDbStatus() , 
				vObject.getRecordIndicatorNt() , vObject.getRecordIndicator() , vObject.getMaker() , vObject.getVerifier() , 
				vObject.getInternalStatus() , vObject.getDesignType(), vObject.getCatalogId(),vObject.getQueryMethod(),
				vObject.getColumnMetaData(),vObject.getDbConnectionName(), vObject.getDataRefId()};
		return getJdbcTemplate().update(query,args);
	}

	@Override
	protected int doUpdatePend(PrdQueryConfig vObject){
		String query = "Update PRD_QUERY_CONFIG_PEND Set APPLICATION_ID_AT = ?, APPLICATION_ID = ?, DESCRIPTION = ?, QUERY = ?, "
				+ " DATA_REF_TYPE_AT = ?, DATA_REF_TYPE = ?, STATUS_NT = ?, STATUS = ?, RECORD_INDICATOR_NT = ?, "
				+ " RECORD_INDICATOR = ?, MAKER = ?, VERIFIER = ?, INTERNAL_STATUS = ?,DESIGN_TYPE = ?, CATALOG_ID = ?,"
				+ " QUERY_METHOD = ? ,COLUMNS_METADATA = ?,"
				+ " DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+", DB_CONNECTION_NAME = ? WHERE DATA_REF_ID = ? ";
		
			Object[] args = {vObject.getApplicationIdAt() , vObject.getApplicationId() , vObject.getDescription() , vObject.getQueryProc().replaceAll("\n", " ") , 
					vObject.getDataRefTypeAt() , vObject.getDataRefType() , vObject.getStatusNt() , vObject.getDbStatus() , 
					vObject.getRecordIndicatorNt() , vObject.getRecordIndicator() , vObject.getMaker() , vObject.getVerifier() , 
					vObject.getInternalStatus() ,  vObject.getDesignType(), vObject.getCatalogId(),vObject.getQueryMethod(),
					vObject.getColumnMetaData(),vObject.getDbConnectionName(), vObject.getDataRefId()};
			return getJdbcTemplate().update(query,args);
	}
	
	@Override
	protected int doDeleteAppr(PrdQueryConfig vObject){
		String query = "Delete From PRD_QUERY_CONFIG Where DATA_REF_ID = ?  ";
		Object[] args = { vObject.getDataRefId() };
		return getJdbcTemplate().update(query,args);
	}
	@Override
	protected int deletePendingRecord(PrdQueryConfig vObject){
		String query = "Delete From PRD_QUERY_CONFIG_PEND Where DATA_REF_ID = ?  ";
		Object[] args = { vObject.getDataRefId() };
		return getJdbcTemplate().update(query,args);
	}
	@Override
	protected String getAuditString(PrdQueryConfig vObject){
		final String auditDelimiter = vObject.getAuditDelimiter();
		final String auditDelimiterColVal = vObject.getAuditDelimiterColVal();
		StringBuffer strAudit = new StringBuffer("");
			if(ValidationUtil.isValid(vObject.getApplicationIdAt()))
				strAudit.append("APPLICATION_ID_AT"+auditDelimiterColVal+vObject.getApplicationIdAt().trim());
			else
				strAudit.append("APPLICATION_ID_AT"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getApplicationId()))
				strAudit.append("APPLICATION_ID"+auditDelimiterColVal+vObject.getApplicationId().trim());
			else
				strAudit.append("APPLICATION_ID"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDataRefId()))
				strAudit.append("DATA_REF_ID"+auditDelimiterColVal+vObject.getDataRefId().trim());
			else
				strAudit.append("DATA_REF_ID"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDescription()))
				strAudit.append("DESCRIPTION"+auditDelimiterColVal+vObject.getDescription().trim());
			else
				strAudit.append("DESCRIPTION"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getQueryProc()))
				strAudit.append("QUERY"+auditDelimiterColVal+vObject.getQueryProc().trim());
			else
				strAudit.append("QUERY"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

				strAudit.append("DATA_REF_TYPE_AT"+auditDelimiterColVal+vObject.getDataRefTypeAt());
			strAudit.append(auditDelimiter);

			if(ValidationUtil.isValid(vObject.getDataRefType()))
				strAudit.append("DATA_REF_TYPE"+auditDelimiterColVal+vObject.getDataRefType().trim());
			else
				strAudit.append("DATA_REF_TYPE"+auditDelimiterColVal+"NULL");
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

			if(ValidationUtil.isValid(vObject.getDbConnectionName()))
				strAudit.append("DB_CONNECTION_NAME"+auditDelimiterColVal+vObject.getDbConnectionName().trim());
			else
				strAudit.append("DB_CONNECTION_NAME"+auditDelimiterColVal+"NULL");
			strAudit.append(auditDelimiter);

		return strAudit.toString();
		}

	@Override
	protected void setServiceDefaults(){
		serviceName = "PrdQueryConfig";
		serviceDesc = "Query Config";
		tableName = "PRD_QUERY_CONFIG";
		childTableName = "PRD_QUERY_CONFIG";
		intCurrentUserId = CustomContextHolder.getContext().getVisionId();
		
	}
	public ExceptionCode checkValidQuery(String sql) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        // Use StringWriter for StAX to avoid memory overhead from large XML strings
	        StringWriter stringWriter = new StringWriter();
	        XMLOutputFactory xmlOutputFactory = XMLOutputFactory.newInstance();
	        XMLStreamWriter xmlWriter = xmlOutputFactory.createXMLStreamWriter(stringWriter);

	        // Start writing XML
	        xmlWriter.writeStartElement("Columns");

	        // Execute query
	        getJdbcTemplate().query(sql, rs -> {
	            ResultSetMetaData metaData = rs.getMetaData();
	            int columnCount = metaData.getColumnCount();
	            try {
	            	// For each column, write its name and type
		            for (int i = 1; i <= columnCount; i++) {
		            	
		                xmlWriter.writeStartElement("COLUMN");

		                xmlWriter.writeStartElement("NAME");
		                xmlWriter.writeCharacters(metaData.getColumnName(i));
		                xmlWriter.writeEndElement(); // Close NAME tag

		                xmlWriter.writeStartElement("TYPE");
		                xmlWriter.writeCharacters(convertColumnType(metaData.getColumnType(i)));
		                xmlWriter.writeEndElement(); // Close TYPE tag

		                xmlWriter.writeEndElement(); // Close COLUMN tag
		            }
            	} catch (XMLStreamException e) {
        	        String errMsg = parseErrorMsg(e);
        	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
        	        exceptionCode.setErrorMsg(errMsg);
        	    }
	            

	            return null; // No need to return anything
	        });

	        // End XML document
	        xmlWriter.writeEndElement(); // Close Columns tag
	        xmlWriter.flush(); // Ensure all data is written to the StringWriter

	        // Set the response in the exceptionCode
	        exceptionCode.setResponse(stringWriter.toString());
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        
	    }  catch (Exception e) {
	        String errMsg = parseErrorMsg(e);
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(errMsg);
	    }

	    return exceptionCode;
	}
	public ExceptionCode checkValidQueryOld(String sql) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	    	String xml = getJdbcTemplate().query(sql, rs -> {
	    		 StringBuilder xmlBuilder = new StringBuilder("<Columns>");
	                ResultSetMetaData metaData = rs.getMetaData();
	                int columnCount = metaData.getColumnCount();

	                for (int i = 1; i <= columnCount; i++) {
	                    xmlBuilder.append("<COLUMN>")
	                              .append("<NAME>").append(metaData.getColumnName(i)).append("</NAME>")
	                              .append("<TYPE>").append(convertColumnType(metaData.getColumnType(i))).append("</TYPE>")
	                              .append("</COLUMN>");
	                }

	                xmlBuilder.append("</Columns>"); // Close the XML tag
	                return xmlBuilder.toString();
		    });
	       /* String xml = jdbcTemplate.query(sql, new ResultSetExtractor<String>() {
	            @Override
	            public String extractData(ResultSet rs) throws SQLException, DataAccessException {
	                StringBuilder xmlBuilder = new StringBuilder("<Columns>");
	                ResultSetMetaData metaData = rs.getMetaData();
	                int columnCount = metaData.getColumnCount();

	                for (int i = 1; i <= columnCount; i++) {
	                    xmlBuilder.append("<COLUMN>")
	                              .append("<NAME>").append(metaData.getColumnName(i)).append("</NAME>")
	                              .append("<TYPE>").append(convertColumnType(metaData.getColumnType(i))).append("</TYPE>")
	                              .append("</COLUMN>");
	                }

	                xmlBuilder.append("</Columns>"); // Close the XML tag
	                return xmlBuilder.toString(); // Return the generated XML
	            }
	        });*/

	        exceptionCode.setResponse(xml);
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);

	    } catch (Exception e) {
	    	String errMsg = parseErrorMsg(e);
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg(errMsg);
	    }

	    return exceptionCode;
	}
	public ExceptionCode checkValidProcedure(PrdQueryConfig vObject) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        int index = vObject.getQueryProc().indexOf("(");
	        if (index != -1) {
	            vObject.setQueryProc(vObject.getQueryProc().substring(0, index));
	        }
	        
	        String sql = "";
	        if ("ORACLE".equalsIgnoreCase(databaseType)) {
	            sql = "SELECT OBJECT_NAME AS PROC_NAME FROM USER_OBJECTS WHERE OBJECT_NAME = ? AND OBJECT_TYPE = 'PROCEDURE'";
	        } else if ("MSSQL".equalsIgnoreCase(databaseType)) {
	            sql = "SELECT NAME AS PROC_NAME FROM SYS.PROCEDURES WHERE NAME = ?";
	        }
	        
	        String procName = jdbcTemplate.queryForObject(sql, new Object[]{vObject.getQueryProc()}, String.class);
	        
	        if (ValidationUtil.isValid(procName)) {
	            exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        } else {
	            exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	            exceptionCode.setErrorMsg("Procedure not found: " + vObject.getQueryProc());
	        }
	    } catch (EmptyResultDataAccessException e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg("Procedure not found: " + vObject.getQueryProc());
	    } catch (DataAccessException e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg("Error checking procedure: " + e.getMessage());
	    } catch (Exception e) {
	        exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
	        exceptionCode.setErrorMsg("Unexpected error: " + e.getMessage());
	    }
	    return exceptionCode;
	}

	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode doDeleteApprRecord(List<PrdQueryConfig> vObjects, PrdQueryConfig vObjectParam) throws RuntimeCustomException {
		ExceptionCode exceptionCode =null;
		strApproveOperation = Constants.DELETE;
		strErrorDesc  = "";
		setServiceDefaults();
		strCurrentOperation = Constants.DELETE;
		try {
			for(PrdQueryConfig vObject : vObjects){
				if(vObject.isChecked()){
					vObject.setStaticDelete(vObjectParam.isStaticDelete());
					vObject.setVerificationRequired(vObjectParam.isVerificationRequired());
					exceptionCode = doDeleteApprRecordForNonTrans(vObject);
					if(exceptionCode == null || exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION ){
						throw buildRuntimeCustomException(exceptionCode);
					}
					if("D".equalsIgnoreCase(vObject.getDesignType())) {
						VcForQueryReportVb vcForQueryReportVb = new VcForQueryReportVb();
						vcForQueryReportVb.setCatalogId(vObject.getCatalogId());
						vcForQueryReportVb.setReportId(vObject.getDataRefId());
						if(vObject.isStaticDelete()){
							vcForQueryReportVb.setMaker(getIntCurrentUserId());
							vcForQueryReportVb.setVerifier(getIntCurrentUserId());
							vcForQueryReportVb.setRecordIndicator(Constants.STATUS_ZERO);
//							setStatus(vObject, Constants.PASSIVATE);
							vcForQueryReportVb.setVrdStatus(Constants.PASSIVATE);
							vcForQueryReportVb.setVerifier(getIntCurrentUserId());
							vcForQueryReportVb.setRecordIndicator(Constants.STATUS_ZERO);
							retVal = prdDesignQueryDao.doUpdateReportDefs(vcForQueryReportVb);
							if (retVal == Constants.ERRONEOUS_OPERATION){
								exceptionCode = getResultObject(retVal);
								throw buildRuntimeCustomException(exceptionCode);
							}
							retVal = prdDesignQueryDao.doUpdateReportFields(vcForQueryReportVb);
							if (retVal == Constants.ERRONEOUS_OPERATION){
								exceptionCode = getResultObject(retVal);
								throw buildRuntimeCustomException(exceptionCode);
							}
							String systemDate = getSystemDate();
							vObject.setDateLastModified(systemDate);
						}else{
							retVal = prdDesignQueryDao.doDeleteReportByUserIdReportIdCatalogId(vcForQueryReportVb);
							if (retVal == Constants.ERRONEOUS_OPERATION){
								exceptionCode = getResultObject(retVal);
								throw buildRuntimeCustomException(exceptionCode);
							}
							retVal = prdDesignQueryDao.doDeleteReportFieldsByUserIdReportIdCatalogId(vcForQueryReportVb);
							if (retVal == Constants.ERRONEOUS_OPERATION){
								exceptionCode = getResultObject(retVal);
								throw buildRuntimeCustomException(exceptionCode);
							}
						}
					}
				}
			}
			return getResultObject(Constants.SUCCESSFUL_OPERATION);
		}catch (RuntimeCustomException rcException) {
			throw rcException;
		}catch (UncategorizedSQLException uSQLEcxception) {
			strErrorDesc = parseErrorMsg(uSQLEcxception);
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}catch(Exception ex){
			logger.error("Error in Delete.",ex);
			strErrorDesc = ex.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);
		}
	}
	public ExceptionCode saveQueryConfig(PrdQueryConfig prdQueryConfig) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			prdQueryConfig.setRecordIndicator(Constants.STATUS_ZERO);
			prdQueryConfig.setMaker(getIntCurrentUserId());
			prdQueryConfig.setVerifier(getIntCurrentUserId());
			prdQueryConfig.setRecordIndicatorNt(7);
			prdQueryConfig.setStatusNt(1);
			prdQueryConfig.setDbStatus(0);
			
			if(prdQueryConfig.isNewRecord())
				exceptionCode = doInsertApprRecordForNonTrans(prdQueryConfig);
			else
				exceptionCode = doUpdateApprRecordForNonTrans(prdQueryConfig);
			if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION){
				exceptionCode = getResultObject(exceptionCode.getErrorCode());
				throw buildRuntimeCustomException(exceptionCode);
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public List getHashVariablesLst() {
		ArrayList result = new ArrayList(); 
		try {
			String sql = "SELECT VARIABLE,DESCRIPTION,SAMPLE_VALUE FROM PRD_SSBI_HASH_VARIABLES WHERE STATUS = 0 "
					+ " ORDER BY SEQUENCE ";
			ExceptionCode exceptionCode = commonApiDao.getCommonResultDataQuery(sql);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				result = (ArrayList) exceptionCode.getResponse();
			}
		} catch (Exception e) {
			return new ArrayList();
		}
		return result;
	}
	private static String convertColumnType(int sqlType) {
	    switch (sqlType) {
	        case Types.INTEGER:    
	        case Types.BIGINT:     
	        case Types.DECIMAL:    
	        case Types.DOUBLE:     
	        case Types.FLOAT:     
	        case Types.NUMERIC:    
	        case Types.SMALLINT:   
	        return "N"; // Represents numeric types
	        // String types
	        case Types.VARCHAR:    
	        case Types.CHAR:       
	        case Types.LONGVARCHAR:
	        case Types.NVARCHAR:   
	        return "T"; // Represents string types
	        
	        default:
	            return "T"; // Unknown type
	    }
	}
	public int updateColMetaData(PrdQueryConfig vObject){
	String query = "Update PRD_QUERY_CONFIG Set COLUMNS_METADATA = ? , "
			+ " DATE_LAST_MODIFIED = "+getDbFunction("SYSDATE")+" WHERE DATA_REF_ID = ? ";
		Object[] args = {vObject.getColumnMetaData(), vObject.getDataRefId()};
		return getJdbcTemplate().update(query,args);
	}
	public List<PrdQueryConfig> getQueryConfigLst(PrdQueryConfig dObj){
		Vector<Object> params = new Vector<Object>();
		
		StringBuffer strBufApprove = new StringBuffer("SELECT * FROM (Select TAppr.APPLICATION_ID_AT"
			+ ",TAppr.APPLICATION_ID,"+ApplicationIdAtApprDesc+""
			+ " TAppr.DATA_REF_ID"
			+ ",TAppr.DESCRIPTION"
			+ ",TAppr.DATA_REF_TYPE_AT,"+DataRefTypeAtApprDesc+""
			+ " TAppr.DATA_REF_TYPE"
			+ ",TAppr.STATUS_NT,"+StatusNtApprDesc+""
			+ " TAppr.STATUS"
			+ ",TAppr.RECORD_INDICATOR_NT,"+RecordIndicatorNtApprDesc+""
			+ " TAppr.RECORD_INDICATOR"
			+ ",TAppr.MAKER"
			+ ",TAppr.VERIFIER"
			+ ",TAppr.DESIGN_TYPE, TAppr.CATALOG_ID,"+DesignTypeAtApprDesc+""
			+ " 	(SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.MAKER,0) ) MAKER_NAME,"
			+ "  (SELECT MIN(USER_NAME) FROM VISION_USERS WHERE VISION_ID = "+getDbFunction("NVL")+"(TAppr.VERIFIER,0) ) VERIFIER_NAME "
			+ ",TAppr.INTERNAL_STATUS,"
			+ "	"+dbFunctionFormats("TAPPR.DATE_LAST_MODIFIED","DATETIME_FORMAT", null)+" DATE_LAST_MODIFIED,TAPPR.DATE_LAST_MODIFIED DATE_LAST_MODIFIED_1, "
			+ "	"+dbFunctionFormats("TAPPR.DATE_CREATION","DATETIME_FORMAT", null)+" DATE_CREATION "
			+ ",TAppr.DB_CONNECTION_NAME"
			+ " from PRD_QUERY_CONFIG TAppr where TAppr.STATUS = ? ) TAppr ");
		try {
			if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
				for (SmartSearchVb data: dObj.getSmartSearchOpt()){
					strBufApprove.append(" where ( upper(TAppr.DATA_REF_ID) LIKE upper('%"+data.getValue()+"%') OR upper(TAPPR.DESCRIPTION) LIKE upper('%"+data.getValue()+"%') )  ");
				}
			}
			params.addElement(0);
			String orderBy = " Order By DATE_LAST_MODIFIED_1 DESC ";
			dObj.setVerificationRequired(false);
			return getQueryPopupResults(dObj, null, strBufApprove, null, orderBy, params);
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}
}
