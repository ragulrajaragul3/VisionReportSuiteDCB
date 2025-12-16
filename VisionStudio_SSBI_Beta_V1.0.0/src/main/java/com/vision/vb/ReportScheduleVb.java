package com.vision.vb;

import java.util.List;

public class ReportScheduleVb extends CommonVb{
	
	private String reportId = "";
	private String reportDescription = "";
	private int visionId = 0;
	private String scheduleSequenceNo = "";
	private String burstId = "";
	private String burstFlag = "";
	private String blankReportFlag = "N";
	private String scheduleOption = "E";
	private String nextScheduleDate = "";
	private String scheduleType = "";
	private String scheduleStartDate = "";
	private String scheduleEndDate = "";
	private String formatType = "";
	private String rssFrequency = "";
	private String rssFrequencyDesc = "";
	private int rsScheduleStatusNt = 4504;
	private int rsScheduleStatus = -1;
	private String rssStatusDesc = "";
	private int rssFrequencyAt = 2040;
	private String attachXlFlag = "N";
	private String attachHtmlFlag = "N";
	private String attachPdfFlag = "N";
	private String emailFileFlag = "N";
	private String ftpFileFlag = "N";
	private String ftpConnectivityDetails = "";
	private int xlExportTypeAt = 4505;
	private String xlExportType = "";
	private String days = "";
	private String hours = "";
	private String minutes = "";
	private String dayOfMonth = "";
	private String dbConnectivityDetails = "";
	private int readinessScriptsTypeAt = 1083;
	private String readinessScriptsType = "";
	private String readinessScripts = "";
	private int schIterationMins = 0;
	private int schMaxIterationCounts = 0;
	private int rssNextSchTypeAt = 2037;
	private String rssNextSchType = "NEAREST";
	private String prevScheduleDate = "";
	private int burstScriptsTypeAt = 1083;
	private String burstScriptsType = "";
	private String burstScripts = "";
	private String attachFileName = "";
	private int priority = 5;
	private String timeZoneCountryCode = "";
	private int scheduleGroupAt = 2034;
	private String scheduleGroup = "";
	private int scheduleSubGroupAt = 2035;
	private String scheduleSubGroup = "";
	private String userName = "";
	private String dateLastUpdated = "";
	private String emailTo = "";
	private String emailCc = "";
	private String emailBcc = "";
	private String emailFcc = "";
	private String daysOfWeek = "";
	private String monthOfYear = "";
	private String emailSubject = "";
	private String emailHeader = "";
	private String emailFooter = "";
	private String scalingFactorValue = "";
	private String startTime= "";
	private String endTime= "";
	
	private int connectivityTypeAt = 1081;
	private String connectivityType = "";
	private String serverConnectivityDetails = "";
	private int databaseTypeAt = 1082;
	private String databaseType = "";
	private String databaseConnectivityDetails = "";
	private String emailToStatus = "";
	private String emailCcStatus = "";
	private String emailBccStatus = "";
	private String emailFccStatus = "";
	private int emailTypeAT = 454;
	private String emailType = "";
	
	private String promptvalue1 ="";
	private String promptvalue2 ="";
	private String promptvalue3 ="";
	private String promptvalue4 ="";
	private String promptvalue5 ="";
	private String promptvalue6 ="";
	private String promptvalue7 ="";
	private String promptvalue8 ="";
	private String promptvalue9 ="";
	private String promptvalue10 ="";
	private String promptdesc1 ="";
	private String promptdesc2 ="";
	private String promptdesc3 ="";
	private String promptdesc4 ="";
	private String promptdesc5 ="";
	private String promptdesc6 ="";
	private String promptdesc7 ="";
	private String promptdesc8 ="";
	private String promptdesc9 ="";
	private String promptdesc10 ="";

	private String promptLabel1 = "";
	private String promptLabel2 = "";
	private String promptLabel3 = "";
	private String promptLabel4 = "";
	private String promptLabel5 = "";
	private String promptLabel6 = "";
	private String promptLabel7 = "";
	private String promptLabel8 = "";
	private String promptLabel9 = "";
	private String promptLabel10 = "";

	private String newFlag ="N";
	
	//private String dbConnectivityType = "";
	/*private String dbUser  = "";
	private String dbPwd = "";
	private String dbIp = "";
	private String dbPort = "";
	private String dbName = "";
	private String serviceName = "";
	private String serviceId = "";
	private String dbInstance = "";*/
	private String dbUrl = "";
	
	private String tagValue = "";
	private String tagName = "";
	private String encryption = "";
	private Object[] tagList;
	//private String sourceScriptType = "";
	private String variableName = "";
	private boolean isAuditDbPop = false;
	private String newDbDetailsFlag = "";
	private String connectivityOption = "";
	private String conType = "";
	private String conDetails = "";
	private String databaseConDet = "";
	private String connectionScript = "";
	
	private String macroName = "";
	private String macroType ="";
	private String displayName ="";
	private String masked ="";
	private String ftpVariableName = "";
	private String ftpConnectivityType = "";
	private String ftpServerIp = "";
	private String ftpServerHostName = "";
	private String ftpServerPort = "";
	private String ftpServerUserName = "";
	private String ftpServerPwd = "";
	private String ftpServerType = "";
	private String ftp = "";
	private String ftpPath = "";
	private String newConFlag = "";
	private String connectionType = "";
	List<SmartSearchVb> smartSearchOpt = null;
	private String reportType = "";
	private String reportTypeDesc = "";
	private String allowOperation = "";
	private String catalogId = "";
	
	public String getReportId() {
		return reportId;
	}
	public void setReportId(String reportId) {
		this.reportId = reportId;
	}
	public String getScheduleType() {
		return scheduleType;
	}
	public void setScheduleType(String scheduleType) {
		this.scheduleType = scheduleType;
	}
	public String getScheduleStartDate() {
		return scheduleStartDate;
	}
	public void setScheduleStartDate(String scheduleStartDate) {
		this.scheduleStartDate = scheduleStartDate;
	}
	public String getScheduleEndDate() {
		return scheduleEndDate;
	}
	public void setScheduleEndDate(String scheduleEndDate) {
		this.scheduleEndDate = scheduleEndDate;
	}
	public String getFormatType() {
		return formatType;
	}
	public void setFormatType(String formatType) {
		this.formatType = formatType;
	}
	public String getNextScheduleDate() {
		return nextScheduleDate;
	}
	public void setNextScheduleDate(String nextScheduleDate) {
		this.nextScheduleDate = nextScheduleDate;
	}
	public String getBurstFlag() {
		return burstFlag;
	}
	public void setBurstFlag(String burstFlag) {
		this.burstFlag = burstFlag;
	}
	public String getScheduleSequenceNo() {
		return scheduleSequenceNo;
	}
	public void setScheduleSequenceNo(String scheduleSequenceNo) {
		this.scheduleSequenceNo = scheduleSequenceNo;
	}
	public String getBlankReportFlag() {
		return blankReportFlag;
	}
	public void setBlankReportFlag(String blankReportFlag) {
		this.blankReportFlag = blankReportFlag;
	}
	public String getPromptLabel1() {
		return promptLabel1;
	}
	public void setPromptLabel1(String promptLabel1) {
		this.promptLabel1 = promptLabel1;
	}
	public String getPromptLabel2() {
		return promptLabel2;
	}
	public void setPromptLabel2(String promptLabel2) {
		this.promptLabel2 = promptLabel2;
	}
	public String getPromptLabel3() {
		return promptLabel3;
	}
	public void setPromptLabel3(String promptLabel3) {
		this.promptLabel3 = promptLabel3;
	}
	public String getPromptLabel4() {
		return promptLabel4;
	}
	public void setPromptLabel4(String promptLabel4) {
		this.promptLabel4 = promptLabel4;
	}
	public String getPromptLabel5() {
		return promptLabel5;
	}
	public void setPromptLabel5(String promptLabel5) {
		this.promptLabel5 = promptLabel5;
	}
	public String getPromptLabel6() {
		return promptLabel6;
	}
	public void setPromptLabel6(String promptLabel6) {
		this.promptLabel6 = promptLabel6;
	}
	public String getBurstId() {
		return burstId;
	}
	public void setBurstId(String burstId) {
		this.burstId = burstId;
	}
	public String getScheduleOption() {
		return scheduleOption;
	}
	public void setScheduleOption(String scheduleOption) {
		this.scheduleOption = scheduleOption;
	}
	public String getPromptLabel7() {
		return promptLabel7;
	}
	public void setPromptLabel7(String promptLabel7) {
		this.promptLabel7 = promptLabel7;
	}
	public String getPromptLabel8() {
		return promptLabel8;
	}
	public void setPromptLabel8(String promptLabel8) {
		this.promptLabel8 = promptLabel8;
	}
	public String getPromptLabel9() {
		return promptLabel9;
	}
	public void setPromptLabel9(String promptLabel9) {
		this.promptLabel9 = promptLabel9;
	}
	public String getPromptLabel10() {
		return promptLabel10;
	}
	public void setPromptLabel10(String promptLabel10) {
		this.promptLabel10 = promptLabel10;
	}
	public String getRssFrequency() {
		return rssFrequency;
	}
	public void setRssFrequency(String rssFrequency) {
		this.rssFrequency = rssFrequency;
	}
	public String getRssFrequencyDesc() {
		return rssFrequencyDesc;
	}
	public void setRssFrequencyDesc(String rssFrequencyDesc) {
		this.rssFrequencyDesc = rssFrequencyDesc;
	}
	public int getRssFrequencyAt() {
		return rssFrequencyAt;
	}
	public void setRssFrequencyAt(int rssFrequencyAt) {
		this.rssFrequencyAt = rssFrequencyAt;
	}
	public String getAttachXlFlag() {
		return attachXlFlag;
	}
	public void setAttachXlFlag(String attachXlFlag) {
		this.attachXlFlag = attachXlFlag;
	}
	public String getAttachHtmlFlag() {
		return attachHtmlFlag;
	}
	public void setAttachHtmlFlag(String attachHtmlFlag) {
		this.attachHtmlFlag = attachHtmlFlag;
	}
	public String getAttachPdfFlag() {
		return attachPdfFlag;
	}
	public void setAttachPdfFlag(String attachPdfFlag) {
		this.attachPdfFlag = attachPdfFlag;
	}
	public String getEmailFileFlag() {
		return emailFileFlag;
	}
	public void setEmailFileFlag(String emailFileFlag) {
		this.emailFileFlag = emailFileFlag;
	}
	public String getFtpFileFlag() {
		return ftpFileFlag;
	}
	public void setFtpFileFlag(String ftpFileFlag) {
		this.ftpFileFlag = ftpFileFlag;
	}
	public String getFtpConnectivityDetails() {
		return ftpConnectivityDetails;
	}
	public void setFtpConnectivityDetails(String ftpConnectivityDetails) {
		this.ftpConnectivityDetails = ftpConnectivityDetails;
	}
	public int getXlExportTypeAt() {
		return xlExportTypeAt;
	}
	public void setXlExportTypeAt(int xlExportTypeAt) {
		this.xlExportTypeAt = xlExportTypeAt;
	}
	public String getXlExportType() {
		return xlExportType;
	}
	public void setXlExportType(String xlExportType) {
		this.xlExportType = xlExportType;
	}
	public String getDayOfMonth() {
		return dayOfMonth;
	}
	public void setDayOfMonth(String dayOfMonth) {
		this.dayOfMonth = dayOfMonth;
	}
	public String getDbConnectivityDetails() {
		return dbConnectivityDetails;
	}
	public void setDbConnectivityDetails(String dbConnectivityDetails) {
		this.dbConnectivityDetails = dbConnectivityDetails;
	}
	public int getReadinessScriptsTypeAt() {
		return readinessScriptsTypeAt;
	}
	public void setReadinessScriptsTypeAt(int readinessScriptsTypeAt) {
		this.readinessScriptsTypeAt = readinessScriptsTypeAt;
	}
	public String getReadinessScriptsType() {
		return readinessScriptsType;
	}
	public void setReadinessScriptsType(String readinessScriptsType) {
		this.readinessScriptsType = readinessScriptsType;
	}
	public String getReadinessScripts() {
		return readinessScripts;
	}
	public void setReadinessScripts(String readinessScripts) {
		this.readinessScripts = readinessScripts;
	}
	public int getSchIterationMins() {
		return schIterationMins;
	}
	public void setSchIterationMins(int schIterationMins) {
		this.schIterationMins = schIterationMins;
	}
	public int getSchMaxIterationCounts() {
		return schMaxIterationCounts;
	}
	public void setSchMaxIterationCounts(int schMaxIterationCounts) {
		this.schMaxIterationCounts = schMaxIterationCounts;
	}
	public int getRssNextSchTypeAt() {
		return rssNextSchTypeAt;
	}
	public void setRssNextSchTypeAt(int rssNextSchTypeAt) {
		this.rssNextSchTypeAt = rssNextSchTypeAt;
	}
	public String getRssNextSchType() {
		return rssNextSchType;
	}
	public void setRssNextSchType(String rssNextSchType) {
		this.rssNextSchType = rssNextSchType;
	}
	public String getPrevScheduleDate() {
		return prevScheduleDate;
	}
	public void setPrevScheduleDate(String prevScheduleDate) {
		this.prevScheduleDate = prevScheduleDate;
	}
	public int getBurstScriptsTypeAt() {
		return burstScriptsTypeAt;
	}
	public void setBurstScriptsTypeAt(int burstScriptsTypeAt) {
		this.burstScriptsTypeAt = burstScriptsTypeAt;
	}
	public String getBurstScriptsType() {
		return burstScriptsType;
	}
	public void setBurstScriptsType(String burstScriptsType) {
		this.burstScriptsType = burstScriptsType;
	}
	public String getBurstScripts() {
		return burstScripts;
	}
	public void setBurstScripts(String burstScripts) {
		this.burstScripts = burstScripts;
	}
	public String getAttachFileName() {
		return attachFileName;
	}
	public void setAttachFileName(String attachFileName) {
		this.attachFileName = attachFileName;
	}
	public int getPriority() {
		return priority;
	}
	public void setPriority(int priority) {
		this.priority = priority;
	}
	public String getTimeZoneCountryCode() {
		return timeZoneCountryCode;
	}
	public void setTimeZoneCountryCode(String timeZoneCountryCode) {
		this.timeZoneCountryCode = timeZoneCountryCode;
	}
	public int getScheduleGroupAt() {
		return scheduleGroupAt;
	}
	public void setScheduleGroupAt(int scheduleGroupAt) {
		this.scheduleGroupAt = scheduleGroupAt;
	}
	public String getScheduleGroup() {
		return scheduleGroup;
	}
	public void setScheduleGroup(String scheduleGroup) {
		this.scheduleGroup = scheduleGroup;
	}
	public int getScheduleSubGroupAt() {
		return scheduleSubGroupAt;
	}
	public void setScheduleSubGroupAt(int scheduleSubGroupAt) {
		this.scheduleSubGroupAt = scheduleSubGroupAt;
	}
	public String getScheduleSubGroup() {
		return scheduleSubGroup;
	}
	public void setScheduleSubGroup(String scheduleSubGroup) {
		this.scheduleSubGroup = scheduleSubGroup;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getReportDescription() {
		return reportDescription;
	}
	public void setReportDescription(String reportDescription) {
		this.reportDescription = reportDescription;
	}
	public int getVisionId() {
		return visionId;
	}
	public void setVisionId(int visionId) {
		this.visionId = visionId;
	}
	public String getDaysOfWeek() {
		return daysOfWeek;
	}
	public void setDaysOfWeek(String daysOfWeek) {
		this.daysOfWeek = daysOfWeek;
	}
	public String getMonthOfYear() {
		return monthOfYear;
	}
	public void setMonthOfYear(String monthOfYear) {
		this.monthOfYear = monthOfYear;
	}
	public int getRsScheduleStatusNt() {
		return rsScheduleStatusNt;
	}
	public void setRsScheduleStatusNt(int rsScheduleStatusNt) {
		this.rsScheduleStatusNt = rsScheduleStatusNt;
	}
	public int getRsScheduleStatus() {
		return rsScheduleStatus;
	}
	public void setRsScheduleStatus(int rsScheduleStatus) {
		this.rsScheduleStatus = rsScheduleStatus;
	}
	public String getRssStatusDesc() {
		return rssStatusDesc;
	}
	public void setRssStatusDesc(String rssStatusDesc) {
		this.rssStatusDesc = rssStatusDesc;
	}
	public String getDateLastUpdated() {
		return dateLastUpdated;
	}
	public void setDateLastUpdated(String dateLastUpdated) {
		this.dateLastUpdated = dateLastUpdated;
	}
	public String getEmailTo() {
		return emailTo;
	}
	public void setEmailTo(String emailTo) {
		this.emailTo = emailTo;
	}
	public String getEmailCc() {
		return emailCc;
	}
	public void setEmailCc(String emailCc) {
		this.emailCc = emailCc;
	}
	public String getEmailBcc() {
		return emailBcc;
	}
	public void setEmailBcc(String emailBcc) {
		this.emailBcc = emailBcc;
	}
	public String getEmailFcc() {
		return emailFcc;
	}
	public void setEmailFcc(String emailFcc) {
		this.emailFcc = emailFcc;
	}
	public String getEmailSubject() {
		return emailSubject;
	}
	public void setEmailSubject(String emailSubject) {
		this.emailSubject = emailSubject;
	}
	public String getEmailHeader() {
		return emailHeader;
	}
	public void setEmailHeader(String emailHeader) {
		this.emailHeader = emailHeader;
	}
	public String getEmailFooter() {
		return emailFooter;
	}
	public void setEmailFooter(String emailFooter) {
		this.emailFooter = emailFooter;
	}
	public String getScalingFactorValue() {
		return scalingFactorValue;
	}
	public void setScalingFactorValue(String scalingFactorValue) {
		this.scalingFactorValue = scalingFactorValue;
	}
	public int getConnectivityTypeAt() {
		return connectivityTypeAt;
	}
	public void setConnectivityTypeAt(int connectivityTypeAt) {
		this.connectivityTypeAt = connectivityTypeAt;
	}
	public String getConnectivityType() {
		return connectivityType;
	}
	public void setConnectivityType(String connectivityType) {
		this.connectivityType = connectivityType;
	}
	/*public String getConnectivityDetails() {
		return connectivityDetails;
	}
	public void setConnectivityDetails(String connectivityDetails) {
		this.connectivityDetails = connectivityDetails;
	}*/
	public int getDatabaseTypeAt() {
		return databaseTypeAt;
	}
	public void setDatabaseTypeAt(int databaseTypeAt) {
		this.databaseTypeAt = databaseTypeAt;
	}
	public String getDatabaseType() {
		return databaseType;
	}
	public void setDatabaseType(String databaseType) {
		this.databaseType = databaseType;
	}
	public String getDatabaseConnectivityDetails() {
		return databaseConnectivityDetails;
	}
	public void setDatabaseConnectivityDetails(String databaseConnectivityDetails) {
		this.databaseConnectivityDetails = databaseConnectivityDetails;
	}
	public String getEmailToStatus() {
		return emailToStatus;
	}
	public void setEmailToStatus(String emailToStatus) {
		this.emailToStatus = emailToStatus;
	}
	public String getEmailCcStatus() {
		return emailCcStatus;
	}
	public void setEmailCcStatus(String emailCcStatus) {
		this.emailCcStatus = emailCcStatus;
	}
	public String getEmailBccStatus() {
		return emailBccStatus;
	}
	public void setEmailBccStatus(String emailBccStatus) {
		this.emailBccStatus = emailBccStatus;
	}
	public String getEmailFccStatus() {
		return emailFccStatus;
	}
	public void setEmailFccStatus(String emailFccStatus) {
		this.emailFccStatus = emailFccStatus;
	}
	public int getEmailTypeAT() {
		return emailTypeAT;
	}
	public void setEmailTypeAT(int emailTypeAT) {
		this.emailTypeAT = emailTypeAT;
	}
	public String getEmailType() {
		return emailType;
	}
	public void setEmailType(String emailType) {
		this.emailType = emailType;
	}
	public String getNewFlag() {
		return newFlag;
	}
	public void setNewFlag(String newFlag) {
		this.newFlag = newFlag;
	}
	/*public String getDbUser() {
		return dbUser;
	}
	public void setDbUser(String dbUser) {
		this.dbUser = dbUser;
	}
	public String getDbPwd() {
		return dbPwd;
	}
	public void setDbPwd(String dbPwd) {
		this.dbPwd = dbPwd;
	}
	public String getDbIp() {
		return dbIp;
	}
	public void setDbIp(String dbIp) {
		this.dbIp = dbIp;
	}
	public String getDbPort() {
		return dbPort;
	}
	public void setDbPort(String dbPort) {
		this.dbPort = dbPort;
	}
	public String getServiceId() {
		return serviceId;
	}
	public void setServiceId(String serviceId) {
		this.serviceId = serviceId;
	}
	public String getDbInstance() {
		return dbInstance;
	}
	public void setDbInstance(String dbInstance) {
		this.dbInstance = dbInstance;
	}
	public String getDbName() {
		return dbName;
	}
	public void setDbName(String dbName) {
		this.dbName = dbName;
	}
	public String getServiceName() {
		return serviceName;
	}
	public void setServiceName(String serviceName) {
		this.serviceName = serviceName;
	}*/
	public String getDbUrl() {
		return dbUrl;
	}
	public void setDbUrl(String dbUrl) {
		this.dbUrl = dbUrl;
	}
	public String getTagValue() {
		return tagValue;
	}
	public void setTagValue(String tagValue) {
		this.tagValue = tagValue;
	}
	public String getTagName() {
		return tagName;
	}
	public void setTagName(String tagName) {
		this.tagName = tagName;
	}
	public String getEncryption() {
		return encryption;
	}
	public void setEncryption(String encryption) {
		this.encryption = encryption;
	}
	public Object[] getTagList() {
		return tagList;
	}
	public void setTagList(Object[] tagList) {
		this.tagList = tagList;
	}
	public boolean isAuditDbPop() {
		return isAuditDbPop;
	}
	public void setAuditDbPop(boolean isAuditDbPop) {
		this.isAuditDbPop = isAuditDbPop;
	}
	public String getNewDbDetailsFlag() {
		return newDbDetailsFlag;
	}
	public void setNewDbDetailsFlag(String newDbDetailsFlag) {
		this.newDbDetailsFlag = newDbDetailsFlag;
	}
	public String getConnectivityOption() {
		return connectivityOption;
	}
	public void setConnectivityOption(String connectivityOption) {
		this.connectivityOption = connectivityOption;
	}
	public String getConType() {
		return conType;
	}
	public void setConType(String conType) {
		this.conType = conType;
	}
	public String getDatabaseConDet() {
		return databaseConDet;
	}
	public void setDatabaseConDet(String databaseConDet) {
		this.databaseConDet = databaseConDet;
	}
	public String getMacroName() {
		return macroName;
	}
	public void setMacroName(String macroName) {
		this.macroName = macroName;
	}
	public String getMacroType() {
		return macroType;
	}
	public void setMacroType(String macroType) {
		this.macroType = macroType;
	}
	public String getDisplayName() {
		return displayName;
	}
	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}
	public String getMasked() {
		return masked;
	}
	public void setMasked(String masked) {
		this.masked = masked;
	}
	public String getConnectionScript() {
		return connectionScript;
	}
	public void setConnectionScript(String connectionScript) {
		this.connectionScript = connectionScript;
	}
	public String getFtpVariableName() {
		return ftpVariableName;
	}
	public void setFtpVariableName(String ftpVariableName) {
		this.ftpVariableName = ftpVariableName;
	}
	public String getFtpConnectivityType() {
		return ftpConnectivityType;
	}
	public void setFtpConnectivityType(String ftpConnectivityType) {
		this.ftpConnectivityType = ftpConnectivityType;
	}
	public String getFtpServerIp() {
		return ftpServerIp;
	}
	public void setFtpServerIp(String ftpServerIp) {
		this.ftpServerIp = ftpServerIp;
	}
	public String getFtpServerHostName() {
		return ftpServerHostName;
	}
	public void setFtpServerHostName(String ftpServerHostName) {
		this.ftpServerHostName = ftpServerHostName;
	}
	public String getFtpServerPort() {
		return ftpServerPort;
	}
	public void setFtpServerPort(String ftpServerPort) {
		this.ftpServerPort = ftpServerPort;
	}
	public String getFtpServerUserName() {
		return ftpServerUserName;
	}
	public void setFtpServerUserName(String ftpServerUserName) {
		this.ftpServerUserName = ftpServerUserName;
	}
	public String getFtpServerPwd() {
		return ftpServerPwd;
	}
	public void setFtpServerPwd(String ftpServerPwd) {
		this.ftpServerPwd = ftpServerPwd;
	}
	public String getFtpServerType() {
		return ftpServerType;
	}
	public void setFtpServerType(String ftpServerType) {
		this.ftpServerType = ftpServerType;
	}
	public String getFtp() {
		return ftp;
	}
	public void setFtp(String ftp) {
		this.ftp = ftp;
	}
	public String getFtpPath() {
		return ftpPath;
	}
	public void setFtpPath(String ftpPath) {
		this.ftpPath = ftpPath;
	}
	public String getConnectionType() {
		return connectionType;
	}
	public void setConnectionType(String connectionType) {
		this.connectionType = connectionType;
	}
	public String getVariableName() {
		return variableName;
	}
	public void setVariableName(String variableName) {
		this.variableName = variableName;
	}
	public String getNewConFlag() {
		return newConFlag;
	}
	public void setNewConFlag(String newConFlag) {
		this.newConFlag = newConFlag;
	}
	public String getConDetails() {
		return conDetails;
	}
	public void setConDetails(String conDetails) {
		this.conDetails = conDetails;
	}
	public String getPromptvalue1() {
		return promptvalue1;
	}
	public void setPromptvalue1(String promptvalue1) {
		this.promptvalue1 = promptvalue1;
	}
	public String getPromptvalue2() {
		return promptvalue2;
	}
	public void setPromptvalue2(String promptvalue2) {
		this.promptvalue2 = promptvalue2;
	}
	public String getPromptvalue3() {
		return promptvalue3;
	}
	public void setPromptvalue3(String promptvalue3) {
		this.promptvalue3 = promptvalue3;
	}
	public String getPromptvalue4() {
		return promptvalue4;
	}
	public void setPromptvalue4(String promptvalue4) {
		this.promptvalue4 = promptvalue4;
	}
	public String getPromptvalue5() {
		return promptvalue5;
	}
	public void setPromptvalue5(String promptvalue5) {
		this.promptvalue5 = promptvalue5;
	}
	public String getPromptvalue6() {
		return promptvalue6;
	}
	public void setPromptvalue6(String promptvalue6) {
		this.promptvalue6 = promptvalue6;
	}
	public String getPromptvalue7() {
		return promptvalue7;
	}
	public void setPromptvalue7(String promptvalue7) {
		this.promptvalue7 = promptvalue7;
	}
	public String getPromptvalue8() {
		return promptvalue8;
	}
	public void setPromptvalue8(String promptvalue8) {
		this.promptvalue8 = promptvalue8;
	}
	public String getPromptvalue9() {
		return promptvalue9;
	}
	public void setPromptvalue9(String promptvalue9) {
		this.promptvalue9 = promptvalue9;
	}
	public String getPromptvalue10() {
		return promptvalue10;
	}
	public void setPromptvalue10(String promptvalue10) {
		this.promptvalue10 = promptvalue10;
	}
	public String getPromptdesc1() {
		return promptdesc1;
	}
	public void setPromptdesc1(String promptdesc1) {
		this.promptdesc1 = promptdesc1;
	}
	public String getPromptdesc2() {
		return promptdesc2;
	}
	public void setPromptdesc2(String promptdesc2) {
		this.promptdesc2 = promptdesc2;
	}
	public String getPromptdesc3() {
		return promptdesc3;
	}
	public void setPromptdesc3(String promptdesc3) {
		this.promptdesc3 = promptdesc3;
	}
	public String getPromptdesc4() {
		return promptdesc4;
	}
	public void setPromptdesc4(String promptdesc4) {
		this.promptdesc4 = promptdesc4;
	}
	public String getPromptdesc5() {
		return promptdesc5;
	}
	public void setPromptdesc5(String promptdesc5) {
		this.promptdesc5 = promptdesc5;
	}
	public String getPromptdesc6() {
		return promptdesc6;
	}
	public void setPromptdesc6(String promptdesc6) {
		this.promptdesc6 = promptdesc6;
	}
	public String getPromptdesc7() {
		return promptdesc7;
	}
	public void setPromptdesc7(String promptdesc7) {
		this.promptdesc7 = promptdesc7;
	}
	public String getPromptdesc8() {
		return promptdesc8;
	}
	public void setPromptdesc8(String promptdesc8) {
		this.promptdesc8 = promptdesc8;
	}
	public String getPromptdesc9() {
		return promptdesc9;
	}
	public void setPromptdesc9(String promptdesc9) {
		this.promptdesc9 = promptdesc9;
	}
	public String getPromptdesc10() {
		return promptdesc10;
	}
	public void setPromptdesc10(String promptdesc10) {
		this.promptdesc10 = promptdesc10;
	}
	public String getServerConnectivityDetails() {
		return serverConnectivityDetails;
	}
	public void setServerConnectivityDetails(String serverConnectivityDetails) {
		this.serverConnectivityDetails = serverConnectivityDetails;
	}
	public List<SmartSearchVb> getSmartSearchOpt() {
		return smartSearchOpt;
	}
	public void setSmartSearchOpt(List<SmartSearchVb> smartSearchOpt) {
		this.smartSearchOpt = smartSearchOpt;
	}
	public String getReportType() {
		return reportType;
	}
	public void setReportType(String reportType) {
		this.reportType = reportType;
	}
	public String getAllowOperation() {
		return allowOperation;
	}
	public void setAllowOperation(String allowOperation) {
		this.allowOperation = allowOperation;
	}
	public String getReportTypeDesc() {
		return reportTypeDesc;
	}
	public void setReportTypeDesc(String reportTypeDesc) {
		this.reportTypeDesc = reportTypeDesc;
	}
	public String getCatalogId() {
		return catalogId;
	}
	public void setCatalogId(String catalogId) {
		this.catalogId = catalogId;
	}
	public String getDays() {
		return days;
	}
	public void setDays(String days) {
		this.days = days;
	}
	public String getHours() {
		return hours;
	}
	public void setHours(String hours) {
		this.hours = hours;
	}
	public String getStartTime() {
		return startTime;
	}
	public void setStartTime(String startTime) {
		this.startTime = startTime;
	}
	public String getEndTime() {
		return endTime;
	}
	public void setEndTime(String endTime) {
		this.endTime = endTime;
	}
	public String getMinutes() {
		return minutes;
	}
	public void setMinutes(String minutes) {
		this.minutes = minutes;
	}
	
}
