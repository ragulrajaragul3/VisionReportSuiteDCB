package com.vision.wb;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.vision.dao.AbstractDao;
import com.vision.dao.AlphaSubTabDao;
import com.vision.dao.CommonDao;
import com.vision.dao.NumSubTabDao;
import com.vision.dao.ReportScheduleDao;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.DeepCopy;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.CommonVb;
import com.vision.vb.RaProfileVb;
import com.vision.vb.ReportScheduleVb;
@Component
public class ReportScheduleWb extends AbstractDynaWorkerBean<ReportScheduleVb>{
	@Autowired
	ReportScheduleDao reportScheduleDao;
	@Autowired
	NumSubTabDao numSubTabDao;
	@Autowired
	AlphaSubTabDao alphaSubTabDao;
	@Autowired
	CommonDao commonDao;
	
	String strCurrentOperation ="";
	String strApproveOperation ="";
	String strErrorDesc = "";
	String serviceDesc = "";//
	public static Logger logger = LoggerFactory.getLogger(ReportScheduleWb.class);
	
	public ArrayList getPageLoadValues(){
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try{
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(7);
			arrListLocal.add(collTemp);
			ArrayList<AlphaSubTabVb> scheduledReportIdLst = (ArrayList<AlphaSubTabVb>)reportScheduleDao.getScheduledReportIdLst();
			arrListLocal.add(scheduledReportIdLst);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(2040);//Frequency
			arrListLocal.add(collTemp);
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(4504);//Schedule Status
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(2037);//Next Schedule Type
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(1083);//Burst Script Type|Readiness Script type
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(2034);//Schedule Group
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(2035);//Schedule Sub Group
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findAlphaSubTabsByAlphaSubTabs(1081,"MACROVAR");//Connectivity Type
			arrListLocal.add(collTemp);
			collTemp =  alphaSubTabDao.findAlphaSubTabsByAlphaSubTabs(1082,"MACROVAR");//Database Type
			arrListLocal.add(collTemp);
			ArrayList<AlphaSubTabVb> masterReportIdLst = (ArrayList<AlphaSubTabVb>)reportScheduleDao.getMasterReportIdLst();
			arrListLocal.add(masterReportIdLst);
			collTemp = reportScheduleDao.getTimeZoneCountryCode();
			arrListLocal.add(collTemp);
			collTemp = alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(4505);//xl export type
			arrListLocal.add(collTemp);
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(63);//Schedule Email Status
			arrListLocal.add(collTemp);
			collTemp = alphaSubTabDao.findAlphaSubTabsByAlphaTab(1081,new String[]{"MACROVAR"},"ALPHA_SUB_TAB");//connectivity type
			arrListLocal.add(collTemp);
			collTemp = alphaSubTabDao.findAlphaSubTabsByAlphaTab(1082,new String[]{"MACROVAR"},"ALPHA_SUB_TAB");//Database type
			arrListLocal.add(collTemp);
			String defTimeZone  = commonDao.findVisionVariableValue("PRD_DEFAULT_TIMEZONE");
			arrListLocal.add(defTimeZone);
			collTemp =  alphaSubTabDao.findActiveAlphaSubTabsByAlphaTab(7070);//Report Type
			arrListLocal.add(collTemp);
			ArrayList<AlphaSubTabVb> catalogIdLst = (ArrayList<AlphaSubTabVb>)reportScheduleDao.getCatalogIdLst();
			arrListLocal.add(catalogIdLst);
			collTemp = commonDao.findVerificationRequiredAndStaticDelete("RS_SCHEDULE");
			arrListLocal.add(collTemp);
			return arrListLocal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}
	 public ExceptionCode getScheduleListResults(ReportScheduleVb vObject){
    	ExceptionCode exceptionCode = new ExceptionCode();
		int intStatus = 1;
		setVerifReqDeleteType(vObject);
		List<ReportScheduleVb> queryResultLst = new ArrayList<>();
		List<ReportScheduleVb> collTemp = reportScheduleDao.getQueryResults(vObject,intStatus);
		if(collTemp.size() == 0){
			exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 16, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("No records found");
			return exceptionCode;
		}else{
			StringJoiner formatType = new StringJoiner(",");
			StringJoiner scheduleOption = new StringJoiner(",");
			for (ReportScheduleVb tempVb : collTemp) {
				if ("Y".equalsIgnoreCase(tempVb.getAttachXlFlag()))
					formatType.add("Excel");
				if ("Y".equalsIgnoreCase(tempVb.getAttachHtmlFlag()))
					formatType.add("Html");
				if ("Y".equalsIgnoreCase(tempVb.getAttachHtmlFlag()))
					formatType.add("Pdf");
				if ("Y".equalsIgnoreCase(tempVb.getEmailFileFlag()))
					scheduleOption.add("Email");
				if ("Y".equalsIgnoreCase(tempVb.getFtpFileFlag()))
					scheduleOption.add("Ftp");
				tempVb.setFormatType(formatType.toString());
				tempVb.setScheduleOption(scheduleOption.toString());
				queryResultLst.add(tempVb);
			}
			exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 1, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setResponse(queryResultLst);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			return exceptionCode;
		}
	}
	@Transactional(rollbackForClassName={"com.vision.exception.RuntimeCustomException"})
	public ExceptionCode doInsertSchedule(ReportScheduleVb vObject) throws RuntimeCustomException {
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			List<ReportScheduleVb> collTemp = null;
			strCurrentOperation = Constants.ADD;
			strApproveOperation =Constants.ADD;
			ReportScheduleVb vObjTemp = new ReportScheduleVb();
			vObject.setMaker(reportScheduleDao.getIntCurrentUserId());
			DeepCopy<ReportScheduleVb> deepCopy = new DeepCopy<ReportScheduleVb>();
			vObjTemp = deepCopy.copy(vObject);
			// Try inserting the record
			vObject.setRecordIndicator(Constants.STATUS_ZERO);
			vObject.setVerifier(reportScheduleDao.getIntCurrentUserId());
			if (ValidationUtil.isValid(vObject.getFormatType())) {
				String[] formatTypes = vObject.getFormatType().split(",");
				for (int i = 0; i < formatTypes.length; i++) {
					if ("Excel".equalsIgnoreCase(formatTypes[i]))
						vObject.setAttachXlFlag("Y");
					if ("Html".equalsIgnoreCase(formatTypes[i]))
						vObject.setAttachHtmlFlag("Y");
					if ("Pdf".equalsIgnoreCase(formatTypes[i]))
						vObject.setAttachPdfFlag("Y");
				}
			}
			if (ValidationUtil.isValid(vObject.getScheduleOption())) {
				String[] scheduleOptions = vObject.getScheduleOption().split(",");
				for (int i = 0; i < scheduleOptions.length; i++) {
					if ("Email".equalsIgnoreCase(scheduleOptions[i]))
						vObject.setEmailFileFlag("Y");
					else
						vObject.setEmailFileFlag("N");
					if ("Ftp".equalsIgnoreCase(scheduleOptions[i]))
						vObject.setFtpFileFlag("Y");
					else
						vObject.setFtpFileFlag("N");
				}
			}
			exceptionCode = reportScheduleDao.doInsertionRsSchedule(vObject);
			if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION){
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
				//throw buildRuntimeCustomException(exceptionCode);
			}
			if ("Y".equalsIgnoreCase(vObject.getEmailFileFlag())) {
				int retVal = 0;
				int existCount = reportScheduleDao.countRsScheduleEmail(vObject);
				if (existCount > 0) {
					retVal = reportScheduleDao.doDeleteRsScheduleEmail(vObject);
				}
				String emailToIds[] = null;
				String emailStatus[] = null;
				int ctr = 0;
				if (ValidationUtil.isValid(vObject.getEmailTo())) {
					vObject.setEmailType("TO");
					emailToIds = vObject.getEmailTo().split(";");
					emailStatus = vObject.getEmailToStatus().split(";");
					for (ctr = 0; ctr < emailToIds.length; ctr++) {
						retVal = reportScheduleDao.doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);

					}
					if (retVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = getResultObject(retVal);
						return exceptionCode;
						//throw buildRuntimeCustomException(exceptionCode);
					}
				}
				if (ValidationUtil.isValid(vObject.getEmailCc())) {
					vObject.setEmailType("CC");
					emailToIds = null;
					emailStatus = null;
					emailToIds = vObject.getEmailCc().split(";");
					emailStatus = vObject.getEmailCcStatus().split(";");
					for (ctr = 0; ctr < emailToIds.length; ctr++) {
						retVal = reportScheduleDao.doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);
					}
					if (retVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = getResultObject(retVal);
						return exceptionCode;
						// throw buildRuntimeCustomException(exceptionCode);
					}
				}
				if (ValidationUtil.isValid(vObject.getEmailBcc())) {
					vObject.setEmailType("BCC");
					emailToIds = null;
					emailStatus = null;
					emailToIds = vObject.getEmailBcc().split(";");
					emailStatus = vObject.getEmailBccStatus().split(";");
					for (ctr = 0; ctr < emailToIds.length; ctr++) {
						retVal = reportScheduleDao.doRsScheduleEmailInsert(vObject, emailToIds[ctr], emailStatus[ctr]);
					}
					if (retVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = getResultObject(retVal);
						return exceptionCode;
						// throw buildRuntimeCustomException(exceptionCode);
					}
				}
				if (ValidationUtil.isValid(vObject.getEmailFcc())) {
					vObject.setEmailType("FCC");
					emailToIds = null;
					emailStatus = null;
					emailToIds = vObject.getEmailFcc().split(";");
					emailStatus = vObject.getEmailFccStatus().split(";");
					for (ctr = 0; ctr < emailToIds.length; ctr++) {
						retVal = reportScheduleDao.doRsScheduleEmailInsert(vObject, emailToIds[ctr].replaceAll(";", ""),
								emailStatus[ctr].replaceAll(";", ""));
					}
					if (retVal != Constants.SUCCESSFUL_OPERATION) {
						exceptionCode = getResultObject(retVal);
						return exceptionCode;
						// throw buildRuntimeCustomException(exceptionCode);
					}
				}
			}
			
			exceptionCode.setErrorMsg("Report scheduled Successfully");
			String systemDate =reportScheduleDao.getSystemDate();
			vObject.setDateLastModified(systemDate);
			vObject.setDateCreation(systemDate);
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}catch (RuntimeCustomException rcException) {
			throw rcException;
		}catch (UncategorizedSQLException uSQLEcxception) {
			/*strErrorDesc = uSQLEcxception.getMessage();
			exceptionCode = getResultObject(Constants.WE_HAVE_ERROR_DESCRIPTION);
			throw buildRuntimeCustomException(exceptionCode);*/
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(uSQLEcxception.getMessage());
			return exceptionCode;
		}catch(Exception ex){
			logger.error("Error in Add.",ex);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
			return exceptionCode;
		}
	}
	public ExceptionCode modifyRecordRsSchedule(ReportScheduleVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			exceptionCode = reportScheduleDao.doUpdateRecordRsSchedule(vObject);
		} catch (RuntimeCustomException rex) {
			logger.error("Modify Exception " + rex.getCode().getErrorMsg());
			logger.error( ((vObject==null)? "vObject is Null":vObject.toString()));
			exceptionCode = rex.getCode();
			exceptionCode.setOtherInfo(vObject);
		}
		return exceptionCode;
	}
	public ExceptionCode dbConTest(String variableScript) {
		ExceptionCode exceptionCode = new ExceptionCode();
		String dbIP = "";
		String jdbcURL = CommonUtils.getValue(variableScript, "DB_URL");
		String serviceName = CommonUtils.getValue(variableScript, "SERVICE_NAME");
		String dbOracleSid = CommonUtils.getValue(variableScript, "SID");
		String user = CommonUtils.getValue(variableScript, "USER");
		if(!ValidationUtil.isValid(user))
			user = CommonUtils.getValue(variableScript, "DB_USER");
		String pwd = CommonUtils.getValue(variableScript, "PWD");
		if(!ValidationUtil.isValid(pwd))
			pwd = CommonUtils.getValue(variableScript, "DB_PWD");
		String dbPort = CommonUtils.getValue(variableScript, "DB_PORT");
		String dbName = CommonUtils.getValue(variableScript, "DB_NAME");
		String dataBaseType = CommonUtils.getValue(variableScript, "DATABASE_TYPE");
		String dbinstance = CommonUtils.getValue(variableScript, "DB_INSTANCE");
		String dbIp = CommonUtils.getValue(variableScript, "DB_IP");		
		String serverName = CommonUtils.getValue(variableScript, "SERVER_NAME");
		String version = CommonUtils.getValue(variableScript, "JAR_VERSION");
		
		if ("ORACLE".equalsIgnoreCase(dataBaseType)) {
			//System.out.println("-------- Oracle JDBC Connection Testing ------");
			Connection connection = null;
			try {
				if (!ValidationUtil.isValid(jdbcURL)) {
					Class.forName("oracle.jdbc.driver.OracleDriver");
					jdbcURL = "jdbc:oracle:thin:@" + dbIp + ":" + dbPort + ":" + serviceName;
					connection = DriverManager.getConnection(jdbcURL, user, pwd);
				}else if(ValidationUtil.isValid(jdbcURL)){
					connection = DriverManager.getConnection(jdbcURL);
				}
			} catch (Exception e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			} finally {
				if (connection != null) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("Oracle DB connected");
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		} else if ("MSSQL".equalsIgnoreCase(dataBaseType)) {
			//System.out.println("-------- MsSQL JDBC Connection Testing ------");
			Connection connection = null;
			try {
				if(!ValidationUtil.isValid(jdbcURL)){
					Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
				if ((ValidationUtil.isValid(dbinstance)) && (ValidationUtil.isValid(dbName))) {
					jdbcURL = "jdbc:sqlserver://" + dbIp + ":" + dbPort + ";instanceName=" + dbinstance + ";databaseName="
							+ dbName + ";user=" + user + ";password=" + pwd;
				} else if ((ValidationUtil.isValid(dbinstance)) && (!ValidationUtil.isValid(dbName))) {
					jdbcURL = "jdbc:sqlserver://" + dbIp + ":" + dbPort + ";instanceName=" + dbinstance + ";user=" + user
							+ ";password=" + pwd;
				} else if ((!ValidationUtil.isValid(dbinstance)) && (ValidationUtil.isValid(dbName))) {
					jdbcURL = "jdbc:sqlserver://" + dbIp + ":" + dbPort + ";databaseName=" + dbName + ";user=" + user
							+ ";password=" + pwd;
				} else {
					jdbcURL = "jdbc:sqlserver://" + dbIp + ":" + dbPort + ";databaseName=" + dbName + ";user=" + user
							+ ";password=" + pwd;
				}
				connection = DriverManager.getConnection(jdbcURL, user, pwd);
				}else if(ValidationUtil.isValid(jdbcURL)){
					connection = DriverManager.getConnection(jdbcURL);
				}
				
			} catch (Exception e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			}finally {
				if (connection != null) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("MSSQL DB connected");
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		} else if ("MYSQL".equalsIgnoreCase(dataBaseType)) {
			//System.out.println("-------- MySQL JDBC Connection Testing ------");
			Connection connection = null;
			try {
				if(!ValidationUtil.isValid(jdbcURL)){
					Class.forName("com.mysql.jdbc.Driver");
					jdbcURL="jdbc:mysql://"+dbIp+":"+dbPort+"/"+dbName+"?"+"user"+"="+user+"@-:@"+"password"+"="+pwd;
					connection = DriverManager.getConnection(jdbcURL, user, pwd);
				}else if(ValidationUtil.isValid(jdbcURL)){
					connection = DriverManager.getConnection(jdbcURL);
				}
				
			} catch (Exception e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			}finally {
				if (connection != null) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("MySql DB connected");
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		} else if ("POSTGRESQL".equalsIgnoreCase(dataBaseType)) {
			//System.out.println("-------- POSTGRESQL JDBC Connection Testing ------");
			Connection connection = null;
			try {
				if(!ValidationUtil.isValid(jdbcURL)){
					Class.forName("org.postgresql.Driver");
					jdbcURL="jdbc:postgresql://"+dbIp+":"+dbPort+"/"+dbName+"?"+"user"+"="+user+"&"+"password"+"="+pwd;
					connection = DriverManager.getConnection(jdbcURL, user, pwd);
				}else if(ValidationUtil.isValid(jdbcURL)){
					connection = DriverManager.getConnection(jdbcURL);
				}
			} catch (Exception e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			}finally {
				if (connection != null) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("Postgresql DB connected");
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}	
		} else if ("SYBASE".equalsIgnoreCase(dataBaseType)) {
			//System.out.println("-------- SYBASE JDBC Connection Testing ------");
			Connection connection = null;
			try {
				if(!ValidationUtil.isValid(jdbcURL)){
					Class.forName("com.sybase.jdbc4.jdbc.SybDataSource");
					jdbcURL = "jdbc:sybase:Tds:" + dbIp + ":" + dbPort + "?ServiceName=" + serviceName;
				}else if(ValidationUtil.isValid(jdbcURL)){
					connection = DriverManager.getConnection(jdbcURL);
				}
			} catch (Exception e) {
				exceptionCode.setErrorMsg(e.getMessage());
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			}finally {
				if (connection != null) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("Sybase DB connected");
					try {
						connection.close();
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		}
	exceptionCode.setResponse(jdbcURL);
	exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	exceptionCode.setErrorMsg("Test connection Successful");
	return exceptionCode;
 }
	public String fixJSONObject(JSONObject obj) {
		String jsonString = obj.toString();
		for (int i = 0; i < obj.names().length(); i++) {
			try {
				jsonString = jsonString.replace(obj.names().getString(i), obj.names().getString(i).toUpperCase());
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return jsonString;
	}
	public ExceptionCode addConnectionDetails(ReportScheduleVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			String varScript = dynamicScriptCreation(vObject);
			vObject.setConnectionScript(varScript);
			exceptionCode = doDbInsertUpdateToDynVarTable(vObject);
			if(exceptionCode.getErrorCode() != Constants.ERRONEOUS_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Connection Saved Successfully");
			}
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode doDbInsertUpdateToDynVarTable(ReportScheduleVb vObject){
			ExceptionCode exceptionCode  = null;
			DeepCopy<ReportScheduleVb> deepCopy = new DeepCopy<ReportScheduleVb>();
			ReportScheduleVb clonedObject = null;
			try
			{
				clonedObject = deepCopy.copy(vObject);
				exceptionCode = reportScheduleDao.doInsertUpdateRecordForDbpopup(vObject);
				getScreenDao().fetchMakerVerifierNames(vObject);
				exceptionCode.setOtherInfo(vObject);
				return exceptionCode;
			}catch(RuntimeCustomException rex){
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(rex.getMessage());
				exceptionCode.setOtherInfo(clonedObject);
				return exceptionCode;
			}
		}
	
	public ExceptionCode getConnectivityDetails(ReportScheduleVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		String connectionDetails = "";
		String paramConnectivityType = "";
		String newRec="true";
		String checkExist="";
		String dbUrl = "";
		Boolean flag = true;
		try {
			if("SCRIPT".equalsIgnoreCase(vObject.getConnectionType()))
				flag = false;
			//if(!vObject.getConDetails().equalsIgnoreCase("")&&!vObject.getConDetails().equalsIgnoreCase(null)){
			if(ValidationUtil.isValid(vObject.getConDetails())){
				connectionDetails = reportScheduleDao.getScriptValue(vObject.getConDetails(),flag);
				if("DB".equalsIgnoreCase(vObject.getConnectionType())) {
					paramConnectivityType = reportScheduleDao.getValue(connectionDetails, "DATABASE_TYPE");
					vObject.setConnectivityOption(paramConnectivityType);
				}else if("FTP".equalsIgnoreCase(vObject.getConnectionType()) || "SERVER".equalsIgnoreCase(vObject.getConnectionType()) ) {
					paramConnectivityType = reportScheduleDao.getValue(connectionDetails, "CONNECTIVITY_TYPE");
					vObject.setConnectivityOption(paramConnectivityType);
				}
				if(!"SCRIPT".equalsIgnoreCase(vObject.getConnectionType()))
					checkExist=reportScheduleDao.checkExist(vObject.getConDetails());
			}
			if("SCRIPT".equalsIgnoreCase(vObject.getConnectionType()) ) {
				if(ValidationUtil.isValid(connectionDetails))
					exceptionCode.setResponse(connectionDetails);
			} else {
				if (checkExist.equalsIgnoreCase("") || checkExist.equalsIgnoreCase(null)) {
					newRec = "true";
				} else {
					newRec = "false";
				}

				if ("DB".equalsIgnoreCase(vObject.getConnectionType()) && newRec.equalsIgnoreCase("false")) {
					dbUrl = reportScheduleDao.getValue(connectionDetails, "DB_URL");
					exceptionCode.setOtherInfo(dbUrl);
				}
				vObject.setConnectionScript(connectionDetails);
				List<ReportScheduleVb> dataLst = new ArrayList<>();
				dataLst = reportScheduleDao.getDataQuery(vObject);
				exceptionCode.setResponse(dataLst);
				/*
				 * for(ReportScheduleVb data :DbData){
				 * if("YES".equalsIgnoreCase(data.getEncryption()) &&
				 * ValidationUtil.isValid(data.getTagValue())){ String constCheck
				 * =CommonUtils.getConstant(dbDetails,data.getTagName().toUpperCase());
				 * if(constCheck.equalsIgnoreCase("ENCRYPT")){ String decryptedString =
				 * Crypto.decrypt(data.getTagValue(), data.getTagName().toUpperCase());
				 * data.setTagValue(decryptedString); } } }
				 */
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setErrorMsg("Connection Details Saved Successfully");
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	@Override
	protected AbstractDao<ReportScheduleVb> getScreenDao() {
		return reportScheduleDao;
	}

	@Override
	protected void setAtNtValues(ReportScheduleVb vObject) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected void setVerifReqDeleteType(ReportScheduleVb vObject) {
		ArrayList<CommonVb> lCommVbList = (ArrayList<CommonVb>) commonDao.findVerificationRequiredAndStaticDelete("RS_SCHEDULE");
		vObject.setStaticDelete(false);
		vObject.setVerificationRequired(false);
	}

	public ExceptionCode getResultObject(int intErrorId) {
		if (intErrorId == Constants.WE_HAVE_ERROR_DESCRIPTION)
			return CommonUtils.getResultObject(serviceDesc, intErrorId, strCurrentOperation, strErrorDesc);
		else
			return CommonUtils.getResultObject(serviceDesc, intErrorId, strCurrentOperation, "");
	}

	public RuntimeCustomException buildRuntimeCustomException(ExceptionCode rObject) {
		RuntimeCustomException lException = new RuntimeCustomException(rObject);
		return lException;
	}
	public ExceptionCode scheduleNow(ReportScheduleVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			/*exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}*/
			int retVal = reportScheduleDao.doRsScheduleNow(vObject);
			if (retVal != Constants.SUCCESSFUL_OPERATION){
				exceptionCode.setErrorSevr("F");
				exceptionCode = getResultObject(retVal);
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
				//throw buildRuntimeCustomException(exceptionCode);
			}else{
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorSevr("S");
				exceptionCode.setErrorMsg("Report scheduled Successfully");
			}
			return exceptionCode;	
		}catch(Exception e){
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			return exceptionCode;
		}
	}
	public ExceptionCode getUserEmailList(){
		ExceptionCode exceptionCode =new ExceptionCode();
		try{
			ArrayList<String> userEmailLst = (ArrayList<String>)reportScheduleDao.getUserEmailList();
			exceptionCode.setResponse(userEmailLst);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e){
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}

	public String dynamicScriptCreation(ReportScheduleVb vObject) {
		JSONObject extractVbData = new JSONObject(vObject);
		JSONArray tagListArr = (JSONArray) extractVbData.getJSONArray("tagList");
		StringBuilder scriptFormation = new StringBuilder();
		if ("DB".equalsIgnoreCase(vObject.getConnectionType())) {
			scriptFormation.append("{DATABASE_TYPE:#CONSTANT$@!" + vObject.getConnectivityOption() + "#}");
			//scriptFormation.append("{DB_URL:#CONSTANT$@!" + vObject.getDbUrl() + "#}");
		} else if ("FTP".equalsIgnoreCase(vObject.getConnectionType()) || "SERVER".equalsIgnoreCase(vObject.getConnectionType())) {
			scriptFormation.append("{CONNECTIVITY_TYPE:#CONSTANT$@!" + vObject.getConnectivityOption() + "#}");
		}
		if (tagListArr != null && tagListArr.length() > 0) {
			for (int i = 0; i < tagListArr.length(); i++) {
				JSONObject jsonObj = tagListArr.getJSONObject(i);
				String ch = fixJSONObject(jsonObj);
				JSONObject jsonData = new JSONObject(ch);
				String tagName = jsonData.getString("TAG");
				String encryption = jsonData.getString("ENCRYPTION");
				String value = jsonData.getString("VALUE");
				if ("yes".equalsIgnoreCase(encryption)) {
					scriptFormation.append("{" + tagName + ":#ENCRYPT$@!" + value + "#}");
				} else {
					scriptFormation.append("{" + tagName + ":#CONSTANT$@!" + value + "#}");
				}
			}
			return String.valueOf(scriptFormation);
		} else {
			return "";
		}
	}
	protected ExceptionCode doValidate(ReportScheduleVb vObject){
		ExceptionCode exceptionCode = null;
		String operation = vObject.getActionType();
		String srtRestrion = commonDao.getRestrictionsByUsers("35", operation);
		if(!"Y".equalsIgnoreCase(srtRestrion)) {
			exceptionCode = new ExceptionCode();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(operation +" "+Constants.userRestrictionMsg);
			return exceptionCode;
		}
		return exceptionCode;
	}
}
