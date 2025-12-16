package com.vision.dao;

import java.io.IOException;
import java.net.SocketException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.CommonVb;
import com.vision.vb.LevelOfDisplayVb;
import com.vision.vb.MenuVb;
import com.vision.vb.ProfileData;
import com.vision.vb.VisionUsersVb;

import jakarta.servlet.ServletContext;

@Component
public class CommonDao {
	
	@Autowired
	JdbcTemplate jdbcTemplate;
	@Value("${app.databaseType}")
	private String databaseType;
	
	@Value("${app.productName}")
	private String productName;
	
	@Value("${app.client}")
	private String clientType;
	
	@Value("${app.client}")
	private String client;
	
	@Autowired
	LoginUserDao loginUserDao;
	
	public JdbcTemplate getJdbcTemplate() {
		return jdbcTemplate;
	}

	public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}
	@Autowired
	CommonApiDao commonApiDao;

	public List<CommonVb> findVerificationRequiredAndStaticDelete(String pTableName) throws DataAccessException {
		
		String sql = "select DELETE_TYPE,VERIFICATION_REQD FROM VISION_TABLES where UPPER(TABLE_NAME) = UPPER(?)";
		Object[] lParams = new Object[1];
		lParams[0] = pTableName;
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				CommonVb commonVb = new CommonVb();
				commonVb.setStaticDelete(rs.getString("DELETE_TYPE") == null || rs.getString("DELETE_TYPE").equalsIgnoreCase("S") ? true : false);
				commonVb.setVerificationRequired(rs.getString("VERIFICATION_REQD") == null || rs.getString("VERIFICATION_REQD").equalsIgnoreCase("Y") ? true : false);
				return commonVb;
			}
		};
		List<CommonVb> commonVbs = getJdbcTemplate().query(sql, lParams, mapper);
		if(commonVbs == null || commonVbs.isEmpty()){
			commonVbs = new ArrayList<CommonVb>();
			CommonVb commonVb = new CommonVb();
			commonVb.setStaticDelete(true);
			commonVb.setVerificationRequired(true);
			commonVbs.add(commonVb);
		}
		return commonVbs;
	}

	public List<ProfileData> getTopLevelMenu(int visionId) throws DataAccessException{
		String sql = "SELECT distinct NST.NUM_SUBTAB_DESCRIPTION, PP.MENU_GROUP,PP.MENU_ICON ,"+
 					 "PP.P_ADD, PP.P_MODIFY, PP.P_DELETE, PP.P_INQUIRY, PP.P_VERIFICATION , PP.P_EXCEL_UPLOAD "+
 					 "FROM PRD_PROFILE_PRIVILEGES_NEW PP, VISION_USERS MU, NUM_SUB_TAB NST "+ 
 					 "where PP.USER_GROUP = MU.USER_GROUP and PP.USER_PROFILE = MU.USER_PROFILE "+
 					 "and  NST.NUM_SUB_TAB = PP.MENU_GROUP and MU.VISION_ID = ? AND PP.PROFILE_STATUS = 0 AND NST.NUM_SUBTAB_STATUS=0 "+
 					 "and num_tab = 176 and pp.Application_Access Like '%"+productName+"%' order by PP.MENU_GROUP";
		Object[] lParams = new Object[1];
		lParams[0] = visionId;
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ProfileData profileData = new ProfileData();
				profileData.setMenuItem(rs.getString("NUM_SUBTAB_DESCRIPTION"));
				profileData.setMenuGroup(rs.getInt("MENU_GROUP"));
				profileData.setProfileAdd(rs.getString("P_ADD"));
				profileData.setProfileModify(rs.getString("P_MODIFY"));
				profileData.setProfileDelete(rs.getString("P_DELETE"));
				profileData.setProfileInquiry(rs.getString("P_INQUIRY"));
				profileData.setProfileVerification(rs.getString("P_VERIFICATION"));
				profileData.setProfileUpload(rs.getString("P_EXCEL_UPLOAD"));
				profileData.setMenuIcon(rs.getString("MENU_ICON"));
				return profileData;
			}
		};
		List<ProfileData> profileData = getJdbcTemplate().query(sql, lParams, mapper);
		return profileData;
	}
	public List<ProfileData> getTopLevelMenu(VisionUsersVb visionUsersVb) throws DataAccessException {
		String sql = "";
		/*String userGrpProf = "";
		int cnt = 1;
		String[] userGrpProfileArr = visionUsersVb.getUserGrpProfile().split(",");
		for(int i=0; i<userGrpProfileArr.length; i++) {
			userGrpProf = userGrpProf+"'"+userGrpProfileArr[i]+"'";
			if(cnt != userGrpProfileArr.length)
				userGrpProf = userGrpProf+",";
			cnt++;
		}
		visionUsersVb.setUserGrpProfile(userGrpProf)*/;
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql = "Select Distinct MENU_GROUP_SEQ,MENU_GROUP_NAME,MENU_GROUP_ICON,MENU_PROGRAM, "+
					" T2.P_ADD,T2.P_MODIFY,P_DELETE,P_INQUIRY,P_VERIFICATION,P_EXCEL_UPLOAD,P_DOWNLOAD,Menu_Display_Order "+
					" from PRD_MENU_GROUP T1,PRD_PROFILE_PRIVILEGES_NEW T2 "+
					" where T1.MENU_GROUP_Status = 0 "+
					" and T1.Application_Access = ? "+
					" AND T2.USER_GROUP||'-'||T2.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+") "+
					" AND T1.Application_Access = T2.Application_Access "+
					" AND T1.MENU_GROUP_SEQ = T2.MENU_GROUP "+
					" ORDER BY Menu_Display_Order ";	
		}else {
			sql = "Select Distinct MENU_GROUP_SEQ,MENU_GROUP_NAME,MENU_GROUP_ICON,MENU_PROGRAM, "+
					" T2.P_ADD,T2.P_MODIFY,P_DELETE,P_INQUIRY,P_VERIFICATION,P_EXCEL_UPLOAD,P_DOWNLOAD,Menu_Display_Order "+
					" from PRD_MENU_GROUP T1,PRD_PROFILE_PRIVILEGES_NEW T2 "+
					" where T1.MENU_GROUP_Status = 0 "+
					" and T1.Application_Access = ? "+
					" AND T2.USER_GROUP+'-'+T2.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+") "+
					" AND T1.Application_Access = T2.Application_Access "+
					" AND T1.MENU_GROUP_SEQ = T2.MENU_GROUP "+
					" ORDER BY Menu_Display_Order ";
		}
		
		Object[] lParams = new Object[1];
		lParams[0] = productName;
		//lParams[1] = visionUsersVb.getUserGrpProfile();
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ProfileData profileData = new ProfileData();
				profileData.setMenuItem(rs.getString("MENU_GROUP_NAME"));
				profileData.setMenuGroup(rs.getInt("MENU_GROUP_SEQ"));
				profileData.setMenuIcon(rs.getString("MENU_GROUP_ICON"));
				profileData.setMenuProgram(rs.getString("MENU_PROGRAM"));
				profileData.setProfileAdd(rs.getString("P_ADD"));
				profileData.setProfileModify(rs.getString("P_MODIFY"));
				profileData.setProfileDelete(rs.getString("P_DELETE"));
				profileData.setProfileView(rs.getString("P_INQUIRY"));
				profileData.setProfileVerification(rs.getString("P_VERIFICATION"));
				profileData.setProfileUpload(rs.getString("P_EXCEL_UPLOAD"));
				profileData.setProfileDownload(rs.getString("P_DOWNLOAD"));
				return profileData;
			}
		};
		List<ProfileData> profileData = getJdbcTemplate().query(sql,lParams, mapper);
		return profileData;
	}
	public ArrayList<MenuVb> getSubMenuItemsForMenuGroup(int menuGroup) throws DataAccessException {

		String sql = "SELECT * FROM PRD_VISION_MENU WHERE MENU_GROUP = ? AND MENU_STATUS = 0 "
				+ " AND APPLICATION_ACCESS = ? AND MENU_SEQUENCE = PARENT_SEQUENCE ORDER BY PARENT_SEQUENCE, MENU_SEQUENCE";
		Object[] lParams = new Object[2];
		lParams[0] = menuGroup;
		lParams[1] = productName;
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MenuVb menuVb = new MenuVb();
				menuVb.setMenuProgram(rs.getString("MENU_PROGRAM"));
				menuVb.setMenuName(rs.getString("MENU_NAME"));
				menuVb.setMenuSequence(rs.getInt("MENU_SEQUENCE"));
				menuVb.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				menuVb.setSeparator(rs.getString("SEPARATOR"));
				menuVb.setMenuGroup(rs.getInt("MENU_GROUP"));
				menuVb.setMenuStatus(rs.getInt("MENU_STATUS"));
				return menuVb;
			}
		};
		ArrayList<MenuVb> menuList = (ArrayList<MenuVb>) getJdbcTemplate().query(sql, lParams, mapper);
		return menuList;
	}

	public ArrayList<MenuVb> getSubMenuItemsForSubMenuGroup(int menuGroup, int parentSequence, VisionUsersVb visionUsersVb)
			throws DataAccessException {
		String sql = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql = " SELECT * FROM PRD_VISION_MENU t1,PRD_PROFILE_PRIVILEGES_NEW T2 "+
					" WHERE "+ 
					" T1.MENU_GROUP = ? "+ 
					" AND PARENT_SEQUENCE = ? "+
					" AND MENU_STATUS = 0  "+
					" AND SEPARATOR = 'N' "+
					" AND T1.APPLICATION_ACCESS = ? "+ 
					" AND T1.MENU_GROUP = T2.MENU_GROUP "+
					" AND T1.APPLICATION_ACCESS = T2.APPLICATION_ACCESS "+
					" AND T2.USER_GROUP||'-'||T2.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+") "+
					" ORDER BY MENU_SEQUENCE ";	
		}else {
			sql = " SELECT * FROM PRD_VISION_MENU t1,PRD_PROFILE_PRIVILEGES_NEW T2 "+
					" WHERE "+ 
					" T1.MENU_GROUP = ? "+ 
					" AND PARENT_SEQUENCE = ? "+
					" AND MENU_STATUS = 0  "+
					" AND SEPARATOR = 'N' "+
					" AND T1.APPLICATION_ACCESS = ? "+ 
					" AND T1.MENU_GROUP = T2.MENU_GROUP "+
					" AND T1.APPLICATION_ACCESS = T2.APPLICATION_ACCESS "+
					" AND T2.USER_GROUP+'-'+T2.USER_PROFILE IN ("+visionUsersVb.getUserGrpProfile()+")  "+
					" ORDER BY MENU_SEQUENCE ";
		}
		
			
		Object[] lParams = new Object[3];
		lParams[0] = menuGroup;
		lParams[1] = parentSequence;
		lParams[2] = productName;
		//lParams[3] = visionUsersVb.getUserGrpProfile();
		
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MenuVb menuVb = new MenuVb();
				menuVb.setMenuProgram(rs.getString("MENU_PROGRAM"));
				menuVb.setMenuName(rs.getString("MENU_NAME"));
				menuVb.setMenuSequence(rs.getInt("MENU_SEQUENCE"));
				menuVb.setParentSequence(rs.getInt("PARENT_SEQUENCE"));
				menuVb.setSeparator(rs.getString("SEPARATOR"));
				menuVb.setMenuGroup(rs.getInt("MENU_GROUP"));
				menuVb.setMenuStatus(rs.getInt("MENU_STATUS"));
				menuVb.setProfileAdd(rs.getString("P_ADD"));
				menuVb.setProfileModify(rs.getString("P_MODIFY"));
				menuVb.setProfileDelete(rs.getString("P_DELETE"));
				menuVb.setProfileView(rs.getString("P_INQUIRY"));
				menuVb.setProfileVerification(rs.getString("P_VERIFICATION"));
				menuVb.setProfileUpload(rs.getString("P_EXCEL_UPLOAD"));
				menuVb.setProfileDownload(rs.getString("P_DOWNLOAD"));
				return menuVb;
			}
		};
		ArrayList<MenuVb> menuList = (ArrayList<MenuVb>) getJdbcTemplate().query(sql, lParams, mapper);
		return menuList;
	}

	public String findVisionVariableValue(String pVariableName) throws DataAccessException {
		if(!ValidationUtil.isValid(pVariableName)){
			return null;
		}
		String sql = "select VALUE FROM VISION_VARIABLES where UPPER(VARIABLE) = UPPER(?)";
		Object[] lParams = new Object[1];
		lParams[0] = pVariableName;
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				CommonVb commonVb = new CommonVb();
				commonVb.setMakerName(rs.getString("VALUE"));
				return commonVb;
			}
		};
		List<CommonVb> commonVbs = getJdbcTemplate().query(sql, lParams, mapper);
		if(commonVbs != null && !commonVbs.isEmpty()){
			return commonVbs.get(0).getMakerName();
		}
		return null;
	}
	public void findDefaultHomeScreen(VisionUsersVb vObject) throws DataAccessException {
		int count = 0;
		String sql = "SELECT COUNT(1) FROM PWT_REPORT_SUITE WHERE VISION_ID = "+vObject.getVisionId();
		count = getJdbcTemplate().queryForObject(sql, Integer.class);
		/*if(count>0){
			vObject.setDefaultHomeScreen(true);
		}*/
	}
	public int getMaxOfId(){
		String sql = "select max(vision_id) from (Select max(vision_id) vision_id from vision_users UNION ALL select Max(vision_id) from vision_users_pend)";
		int i = getJdbcTemplate().queryForObject(sql, Integer.class);
		return i;
	}
	public String getVisionBusinessDayForExpAnalysis(String countryLeBook){
		Object args[] = {countryLeBook};
		return getJdbcTemplate().queryForObject("select TO_CHAR(BUSINESS_DATE,'Mon-RRRR') BUSINESS_DATE  from Vision_Business_Day  WHERE COUNTRY ||'-'|| LE_BOOK=?",
				args,String.class);
	}
	
	public String getyearMonthForTop10Deals(String countryLeBook){
			Object args[] = {countryLeBook};
			return getJdbcTemplate().queryForObject("select TO_CHAR(BUSINESS_DATE,'RRRRMM') BUSINESS_DATE  from Vision_Business_Day  WHERE COUNTRY ||'-'|| LE_BOOK=?",
					args,String.class);
	}
	public String getVisionBusinessDate(String countryLeBook){
		Object args[] = {countryLeBook};
		return getJdbcTemplate().queryForObject("select TO_CHAR(BUSINESS_DATE,'DD-Mon-RRRR') BUSINESS_DATE  from Vision_Business_Day  WHERE COUNTRY ||'-'|| LE_BOOK=?",
				args,String.class);
	}
	
	public String getVisionCurrentYearMonth(){
		return getJdbcTemplate().queryForObject("select to_char(to_date(CURRENT_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') CURRENT_YEAR_MONTH  from V_Curr_Year_Month",
				String.class);
	}
	public int getUploadCount(){
		  String sql = "Select count(1) from Vision_Upload where Upload_Status = 1 AND FILE_NAME LIKE '%XLSX'";
		  int i = getJdbcTemplate().queryForObject(sql, Integer.class);
		  return i;
	}
	public int doPasswordResetInsertion(VisionUsersVb vObject){
    	Date oldDate = new Date(); 
        SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy hh:mm:ss") ;
        String resetValidity= df.format(oldDate);
    	if(ValidationUtil.isValid(vObject.getPwdResetTime())){
    	    Date newDate = DateUtils.addHours(oldDate, Integer.parseInt(vObject.getPwdResetTime()));
            resetValidity= df.format(newDate);
	    }
		String query = "Insert Into FORGOT_PASSWORD ( VISION_ID, RESET_DATE, RESET_VALIDITY, RS_STATUS_NT, RS_STATUS)" +
			"Values (?, SysDate, To_Date(?, 'DD-MM-YYYY HH24:MI:SS'), ?, ?)";
		Object[] args = {vObject.getVisionId(), resetValidity, vObject.getUserStatusNt(), vObject.getUserStatus()};  
		return getJdbcTemplate().update(query,args);
	}
	
	public List<LevelOfDisplayVb> getQueryUserGroupProfile(Boolean menuGrpFlag) throws DataAccessException{
		String menuGroup = "";
		Object[] args = null;
		if(menuGrpFlag) {
			menuGroup = " WHERE MENU_GROUP = ? ";
			args = new Object[] {"9999"};
		}	
		String sql  = " SELECT DISTINCT USER_GROUP, USER_PROFILE , USER_GROUP||' - '|| USER_PROFILE USER_GRP_PRF FROM PRD_PROFILE_PRIVILEGES_NEW "+menuGroup+" "
				+ " GROUP BY USER_GROUP, USER_PROFILE ORDER BY USER_GROUP,USER_PROFILE ";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				LevelOfDisplayVb lodVb = new LevelOfDisplayVb();
				lodVb.setUserGroup(rs.getString("USER_GROUP"));
				lodVb.setUserProfile(rs.getString("USER_PROFILE"));
				lodVb.setUserGrpPrf(rs.getString("USER_GRP_PRF"));
				return lodVb;
			}
		};
		List<LevelOfDisplayVb> lodVbList = getJdbcTemplate().query(sql, args,mapper);
		return lodVbList;
	}
	
	public List<ProfileData> getQueryUserGroup() throws DataAccessException{
		String sql  = "SELECT DISTINCT USER_GROUP FROM PRD_PROFILE_PRIVILEGES_NEW ORDER BY USER_GROUP";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ProfileData profileData = new ProfileData();
				profileData.setUserGroup(rs.getString("USER_GROUP"));
				return profileData;
			}
		};
		List<ProfileData> profileData = getJdbcTemplate().query(sql, mapper);
		return profileData;
	}
	
	public List<ProfileData> getQueryUserGroupBasedProfile(String userGroup) throws DataAccessException{
		String sql  = "SELECT DISTINCT USER_PROFILE,USER_GROUP FROM PRD_PROFILE_PRIVILEGES_NEW where USER_GROUP ='"+userGroup+"' ORDER BY USER_GROUP";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ProfileData profileData = new ProfileData();
				profileData.setUserGroup(rs.getString("USER_GROUP"));
				profileData.setUserProfile(rs.getString("USER_PROFILE"));
				return profileData;
			}
		};
		List<ProfileData> profileData = getJdbcTemplate().query(sql, mapper);
		return profileData;
	}
	
	public String getSystemDate() {
		String sql ="";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			sql= "SELECT To_Char(SysDate, 'DD-MM-YYYY HH24:MI:SS') AS SYSDATE1 FROM DUAL";
		}
		else if("MSSQL".equalsIgnoreCase(databaseType)) {
			 sql = "SELECT "+AbstractCommonDao.getDbFunction("DATEFUNC")+"("+AbstractCommonDao.getDbFunction("SYSDATE")+", 'dd-MM-yyyy "+AbstractCommonDao.getDbFunction("TIME")+"') SYSDATE1";
		}
		
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				return (rs.getString("SYSDATE1"));
			}
		};
		return (String) getJdbcTemplate().queryForObject(sql, null, mapper);
	}
	public String getSystemDate12Hr() {
		String sql="";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
		 sql = "SELECT To_Char(SysDate, 'DD-MM-YYYY HH:MI:SS') AS SYSDATE1 FROM DUAL";
		}
		else if("MSSQL".equalsIgnoreCase(databaseType)) {
			 sql = "SELECT "+AbstractCommonDao.getDbFunction("DATEFUNC")+"("+AbstractCommonDao.getDbFunction("SYSDATE")+", 'dd-MM-yyyy "+AbstractCommonDao.getDbFunction("TIME")+"') SYSDATE1";
		} 
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				return (rs.getString("SYSDATE1"));
			}
		};
		return (String) getJdbcTemplate().queryForObject(sql, null, mapper);
	}

	public String getScriptValue(String pVariableName) throws DataAccessException, Exception {
		String returnValue = "";
		try {
			Object params[] = { pVariableName };
			returnValue = getJdbcTemplate().queryForObject(
					"select VARIABLE_SCRIPT from VISION_DYNAMIC_HASH_VAR WHERE VARIABLE_TYPE = 2 AND SCRIPT_TYPE='MACROVAR' AND UPPER(VARIABLE_NAME)=UPPER(?) ",
					params, String.class);
			return returnValue;
		} catch (Exception e) {
			return null;
		}
	}
	public List<AlphaSubTabVb> getAvailableNodesLst() throws DataAccessException{
		String sql = "SELECT NODE_NAME,NODE_DESCRIPTION FROM VISION_NODE_CREDENTIALS WHERE NODE_STATUS = 0 ORDER BY NODE_DESCRIPTION";
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObj = new AlphaSubTabVb();
				vObj.setAlphaSubTab(rs.getString("NODE_NAME"));
				vObj.setDescription(rs.getString("NODE_DESCRIPTION"));
				return vObj;
			}
		};
		List<AlphaSubTabVb> nodeAvailablelst = getJdbcTemplate().query(sql, mapper);
		return nodeAvailablelst;
	}
	//Deepak maintained seperately.Already avialble on AbstractCommonDao
	public String parseErrorMsgCommon(UncategorizedSQLException ecxception) {
		String strErrorDesc = ecxception.getSQLException() != null ? ecxception.getSQLException().getMessage()
				: ecxception.getMessage();
		String sqlErrorCodes[] = { "ORA-00928:", "ORA-00942:", "ORA-00998:", "ORA-01400:", "ORA-01722:", "ORA-04098:",
				"ORA-01810:", "ORA-01840:", "ORA-01843:", "ORA-20001:", "ORA-20002:", "ORA-20003:", "ORA-20004:",
				"ORA-20005:", "ORA-20006:", "ORA-20007:", "ORA-20008:", "ORA-20009:", "ORA-200010:", "ORA-20011:",
				"ORA-20012:", "ORA-20013:", "ORA-20014:", "ORA-20015:", "ORA-20016:", "ORA-20017:", "ORA-20018:",
				"ORA-20019:", "ORA-20020:", "ORA-20021:", "ORA-20022:", "ORA-20023:", "ORA-20024:", "ORA-20025:",
				"ORA-20102:", "ORA-20105:", "ORA-01422:", "ORA-06502:", "ORA-20082:", "ORA-20030:", "ORA-20010:",
				"ORA-20034:", "ORA-20043:", "ORA-20111:", "ORA-06512:", "ORA-04088:", "ORA-06552:", "ORA-00001:" };
		for (String sqlErrorCode : sqlErrorCodes) {
			if (ValidationUtil.isValid(strErrorDesc) && strErrorDesc.lastIndexOf(sqlErrorCode) >= 0) {
				strErrorDesc = strErrorDesc.substring(
						strErrorDesc.lastIndexOf(sqlErrorCode) + sqlErrorCode.length() + 1, strErrorDesc.length());
				if (strErrorDesc.indexOf("ORA-06512:") >= 0) {
					strErrorDesc = strErrorDesc.substring(0, strErrorDesc.indexOf("ORA-06512:"));
				}
			}
		}
		return strErrorDesc;
	}
	
	public String getUserHomeDashboard(String userGrpProfile) {
		String homeDashboard = "NA";
		String query = "";
		try {
			query = " Select "+AbstractCommonDao.getDbFunction("NVL")+"(Home_dashboard,'NA') from PRD_PROFILE_DASHBOARDS where "
					+ "User_group "+AbstractCommonDao.getDbFunction("PIPELINE")+"'-'"+AbstractCommonDao.getDbFunction("PIPELINE")+"User_Profile = ? and Application_access = ? ";

			Object[] lParams = new Object[2];
			lParams[0] = userGrpProfile;
			lParams[1] = productName;
			homeDashboard = getJdbcTemplate().queryForObject(query, lParams, String.class);
			if (!ValidationUtil.isValid(homeDashboard)) {
				homeDashboard = "NA";
			}
		} catch (Exception e) {
		}
		return homeDashboard;
	}
	//This Function is Hard Coded for SBU Logic for Fidelity
	public String getVisionSbu(String parentVal) {
		String sbu="";
		try {
			sbu = getJdbcTemplate().queryForObject(" SELECT DISTINCT "+
					" ''''|| LISTAGG (VISION_SBU, ''',''') WITHIN GROUP (ORDER BY VISION_SBU)|| '''' "+
					" Sbu FROM (SELECT DISTINCT VISION_SBU FROM VISION_SBU_MDM "+
					" WHERE    VISION_SBU IN ("+parentVal+") OR PARENT_SBU IN ("+parentVal+") OR DIVISON IN ("+parentVal+") "+
					" OR BANK_GROUP IN ("+parentVal+") ) ",null,String.class);
			
			//System.out.println("Sbu Query:"+sbu);
		}catch(Exception e) {
			//System.out.println("Error while getting SBU:"+e.getMessage());
			e.printStackTrace();
			sbu = "";
		}
		return sbu;
	}
	public static String getMacAddress(String ip) throws IOException {
		String address = null;
		String str = "";
		String macAddress = "";
		try {

			String cmd = "arp -a " + ip;
			Scanner s = new Scanner(Runtime.getRuntime().exec(cmd).getInputStream());
			Pattern pattern = Pattern
					.compile("(([0-9A-Fa-f]{2}[-:]){5}[0-9A-Fa-f]{2})|(([0-9A-Fa-f]{4}\\.){2}[0-9A-Fa-f]{4})");
			try {
				while (s.hasNext()) {
					str = s.next();
					Matcher matcher = pattern.matcher(str);
					if (matcher.matches()) {
						break;
					} else {
						str = null;
					}
				}
			} finally {
				s.close();
			}
			if (!ValidationUtil.isValid(str)) {
				return ip;
			}
			return (str != null) ? str.toUpperCase() : null;
		} catch (SocketException ex) {
			ex.printStackTrace();
			return ip;
		}
	}
	public List getAllBusinessDate(){
		try
		{	
			String query = "";
			if ("MSSQL".equalsIgnoreCase(databaseType)) {
				query = " SELECT COUNTRY+'-'+LE_BOOK as COUNTRY, "+  
					    " FORMAT(BUSINESS_DATE,'dd-MMM-yyyy') VBD, "+ 
						" FORMAT(CONVERT(DATE,CONCAT(BUSINESS_YEAR_MONTH,'01')),'MMM-yyyy') VBM , "+
						" FORMAT(BUSINESS_WEEK_DATE,'dd-MMM-yyyy') VBW, "+  
						" FORMAT(CONVERT(DATE,CONCAT(BUSINESS_QTR_YEAR_MONTH,'01')),'MMM-yyyy') VBQ, "+
						" FORMAT(REPORT_BUSINESS_DATE,'dd-MMM-yyyy') VRD "+
						" FROM VW_Business_day ";
			}else if ("ORACLE".equalsIgnoreCase(databaseType)) {
				query = " SELECT COUNTRY||'-'||LE_BOOK COUNTRY, "+
					    " TO_CHAR(BUSINESS_DATE,'DD-Mon-RRRR') VBD, "+
						" TO_CHAR(TO_DATE(BUSINESS_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') VBM, "+
						" TO_CHAR(BUSINESS_WEEK_DATE,'DD-Mon-RRRR') VBW, "+
						" TO_CHAR(TO_DATE(BUSINESS_QTR_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') VBQ, "+
						" TO_CHAR(REPORT_BUSINESS_DATE,'DD-Mon-RRRR') VRD "+
						" FROM VW_Business_day";
			}
			ExceptionCode exceptionCode = commonApiDao.getCommonResultDataQuery(query);
			List resultlst = (List)exceptionCode.getResponse();
			return resultlst;
		}catch(Exception e) {
			return null;
		}
	}
	public ExceptionCode getReqdConnection(Connection conExt,String connectionName) {
		ExceptionCode exceptionCodeCon = new ExceptionCode();
		try {
			if (!ValidationUtil.isValid(connectionName)
					|| "DEFAULT".equalsIgnoreCase(connectionName)) {
				conExt = commonApiDao.getConnection();
				exceptionCodeCon.setResponse(conExt);
			} else {
				String dbScript = getScriptValue(connectionName);
				if(!ValidationUtil.isValid(dbScript)) {
					exceptionCodeCon.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCodeCon.setErrorMsg("DB Connection Name is Invalid");
					return exceptionCodeCon;
				}
				exceptionCodeCon = CommonUtils.getConnection(dbScript);
			}
			exceptionCodeCon.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e) {
			exceptionCodeCon.setErrorMsg(e.getMessage());
			exceptionCodeCon.setErrorCode(Constants.ERRONEOUS_OPERATION);
		}
		return exceptionCodeCon;
	}
	public int updateWidgetCreationStagingTable(String tableName) {
		String sql = "UPDATE VWC_STAGGING_TABLE_LOGGING SET PROCESSED = 'Y' , DATE_LAST_MODIFIED = sysdate WHERE TABLE_NAME = '"
				+ tableName + "'";
		return getJdbcTemplate().update(sql);
	}
	public String getCurrentDateInfo(String option,String ctryLeBook) {
		String val ="";
		String sql = "";
		try {
			switch(option) {
				case "CYM":
					if("ORACLE".equalsIgnoreCase(databaseType)) {
						sql = "SELECT TO_CHAR(To_Date(BUSINESS_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') FROM VISION_BUSINESS_DAY "+
                        " WHERE COUNTRY||'-'||LE_BOOK = ? ";
					}else if("MSSQL".equalsIgnoreCase(databaseType)) {
						sql  = "SELECT FORMAT(CONVERT(DATETIME,CONCAT(BUSINESS_YEAR_MONTH,'01')),'MMM-yyyy')   FROM VISION_BUSINESS_DAY  WHERE COUNTRY+'-'+LE_BOOK = ? ";
					}
				break;
				case "CY":
					if("ORACLE".equalsIgnoreCase(databaseType)) {
						sql = "SELECT TO_CHAR(To_Date(BUSINESS_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') FROM VISION_BUSINESS_DAY "+
	                        " WHERE COUNTRY||'-'||LE_BOOK = ? ";
					}else if("MSSQL".equalsIgnoreCase(databaseType)) {
						sql  = "SELECT FORMAT(CONVERT(DATETIME,CONCAT(BUSINESS_YEAR_MONTH, '01')), 'yyyy')   FROM VISION_BUSINESS_DAY  WHERE COUNTRY+'-'+LE_BOOK = ? ";
					}
				break;
				default:
					if("ORACLE".equalsIgnoreCase(databaseType)) {
						sql = "SELECT TO_CHAR(To_Date(BUSINESS_DATE),'DD-Mon-RRRR') FROM VISION_BUSINESS_DAY "+
		                    " WHERE COUNTRY||'-'||LE_BOOK = ? ";
					}else if("MSSQL".equalsIgnoreCase(databaseType)) {
						sql = "SELECT FORMAT(BUSINESS_DATE,'dd-MMM-yyyy')  BUSINESS_DATE FROM VISION_BUSINESS_DAY WHERE COUNTRY+'-'+LE_BOOK = ?";  
					}
				break;	
			}
			String args[] = {ctryLeBook};
			
			return val = getJdbcTemplate().queryForObject(sql, args,String.class);
		}catch(Exception e) {
			e.printStackTrace();
			return "";
		}
		
	}
	/*public String getDbFunction(String reqFunction) {
		String functionName = "";
		if("MSSQL".equalsIgnoreCase(databaseType)) {
			switch(reqFunction) {
			case "DATEFUNC":
				functionName = "FORMAT";
				break;
			case "SYSDATE":
				functionName = "GetDate()";
				break;
			case "NVL":
				functionName = "ISNULL";
				break;
			case "TIME":
				functionName = "HH:mm:ss";
				break;
			case "DATEFORMAT":
				functionName = "dd-MMM-yyyy";
				break;
			case "CONVERT":
				functionName = "CONVERT";
				break;
			case "TYPE":
				functionName = "varchar,";
				break;
			case "TIMEFORMAT":
				functionName = "108";
				break;
			case "PIPELINE":
				functionName = "+";	
				break;
			}
		}else if("ORACLE".equalsIgnoreCase(databaseType)) {
			switch(reqFunction) {
			case "DATEFUNC":
				functionName = "TO_CHAR";
				break;
			case "SYSDATE":
				functionName = "SYSDATE";
				break;
			case "NVL":
				functionName = "NVL";
				break;
			case "TIME":
				functionName = "HH24:MI:SS";
				break;
			case "DATEFORMAT":
				functionName = "DD-Mon-RRRR";
				break;
			case "CONVERT":
				functionName = "TO_CHAR";
				break;
			case "TYPE":
				functionName = "";
				break;
			case "TIMEFORMAT":
				functionName = "'HH:MM:SS'";
				break;
			case "PIPELINE":
				functionName = "||";		
			}
		}
		
		return functionName;
	}*/
	public List getDateFormatforCaption(){
		try
		{	
			String query = "";
			VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
			if ("MSSQL".equalsIgnoreCase(databaseType)) {
				query = " SELECT COUNTRY+'-'+LE_BOOK as COUNTRY, "+  
					    " FORMAT(BUSINESS_DATE,'dd-MMM-yyyy') VBD, "+ 
						" FORMAT(CONVERT(DATE,CONCAT(BUSINESS_YEAR_MONTH,'01')),'MMM-yyyy') VBM , "+
						" FORMAT(BUSINESS_WEEK_DATE,'dd-MMM-yyyy') VBW, "+ 
						" FORMAT(CONVERT(DATE,CONCAT(BUSINESS_QTR_YEAR_MONTH,'01')),'MMM-yyyy') VBQ "+
						" FORMAT(BUSINESS_DATE,'yyyy') CY, "+
						" (select value from vision_variables where variable = 'CURRENT_MONTH') CM "+
						" FROM VISION_BUSINESS_DAY "+
						"  WHERE COUNTRY = '"+visionUsersVb.getCountry()+"' AND LE_BOOK = '"+visionUsersVb.getLeBook()+"'";;
			}else if ("ORACLE".equalsIgnoreCase(databaseType)) {
				query = " SELECT COUNTRY||'-'||LE_BOOK COUNTRY, "+
                        "  TO_CHAR(BUSINESS_DATE,'DD-Mon-RRRR') VBD, "+
                        "  TO_CHAR(TO_DATE(BUSINESS_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') VBM, "+
                        "  TO_CHAR(BUSINESS_WEEK_DATE,'DD-Mon-RRRR') VBW, "+
                        "  TO_CHAR(TO_DATE(BUSINESS_QTR_YEAR_MONTH,'RRRRMM'),'Mon-RRRR') VBQ, "+
                        "  TO_CHAR(BUSINESS_DATE,'RRRR') CY, "+
                        "  (select value from vision_variables where variable = 'CURRENT_MONTH') CM, "+
                        "  (SELECT TO_CHAR(CURRENT_TIMESTAMP, 'HH24:MI:SS') FROM dual) SYSTIME, "+
                        "  (SELECT SYSDATE FROM DUAL) SYSTEMDATE, "+
                        "  TO_CHAR(PREV_BUSINESS_DATE,'DD-Mon-RRRR') PVBD, "+ //#VBD-1#
                        "   TO_CHAR(ADD_MONTHS(BUSINESS_DATE,-1),'DD-Mon-RRRR') PMVBD , "+
                        "   TO_CHAR(ADD_MONTHS(BUSINESS_DATE,-12),'DD-Mon-RRRR') PYVBD, "+ 
                        "   TO_CHAR(ADD_MONTHS(BUSINESS_DATE,-1)-1,'DD-Mon-RRRR') PMPVBD "+ //#PMVBD-1#
                        "  FROM VISION_BUSINESS_DAY "+
                        "  WHERE COUNTRY = '"+visionUsersVb.getCountry()+"' AND LE_BOOK = '"+visionUsersVb.getLeBook()+"'";
			}
			ExceptionCode exceptionCode = commonApiDao.getCommonResultDataQuery(query);
			List resultlst = (List)exceptionCode.getResponse();
			return resultlst;
		}catch(Exception e) {
			return null;
		}
	}
	public String replacehashPrompt(String query,String restrictStr,String restrictVal,String updateRestriction) {
		try {
			String replaceStr = "";
			String orgSbuStr = StringUtils.substringBetween(query, restrictStr, ")#");
			if (ValidationUtil.isValid(orgSbuStr)) {
				if (orgSbuStr.contains("OR") && "Y".equalsIgnoreCase(updateRestriction) && ValidationUtil.isValid(restrictVal)) {
					if (orgSbuStr.contains("OR") && "Y".equalsIgnoreCase(updateRestriction)) {
						StringJoiner conditionjoiner = new StringJoiner(" OR ");
						String[] arrsplit = orgSbuStr.split("OR");
						for (String str : arrsplit) {
							String st = str + " IN (" + restrictVal + ")";
							conditionjoiner.add(st);
						}
						replaceStr = " AND (" + conditionjoiner + ")";
					}
				}else if ("Y".equalsIgnoreCase(updateRestriction) && ValidationUtil.isValid(restrictVal)) {
					replaceStr = " AND " + orgSbuStr + " IN (" + restrictVal + ")";
				}
				restrictStr = restrictStr.replace("(", "\\(");
				orgSbuStr = orgSbuStr.replace("|", "\\|");
				orgSbuStr = orgSbuStr.replace("+", "\\+");
				query = query.replaceAll(restrictStr + orgSbuStr + "\\)#", replaceStr);
			}
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		return query;
	}
	public String applyUserRestriction(String sqlQuery) {
		VisionUsersVb visionUserVb = CustomContextHolder.getContext();
		visionUserVb = getRestrictionInfo(visionUserVb);
		//VU_CLEB,VU_CLEB_AO,VU_CLEB_LV,VU_SBU,VU_PRODUCT,VU_OUC
		if(sqlQuery.contains("#VU_CLEB")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB(", visionUserVb.getCountry(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_CLEB_AO")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_AO(", visionUserVb.getAccountOfficer(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_CLEB_LV")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_LV(", visionUserVb.getLegalVehicle(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_LV_CLEB"))
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_LV_CLEB(", visionUserVb.getLegalVehicleCleb(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_SBU")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_SBU(", visionUserVb.getSbuCode(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_PRODUCT")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_PRODUCT(", visionUserVb.getProductAttribute(),visionUserVb.getUpdateRestriction());
		if(sqlQuery.contains("#VU_OUC")) 
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_OUC(", visionUserVb.getOucAttribute(),visionUserVb.getUpdateRestriction());	
		if (sqlQuery.contains("#VU_CLEB_SOC_TL"))
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_SOC_TL(", visionUserVb.getClebTransline(),
					visionUserVb.getUpdateRestriction());
		if (sqlQuery.contains("#VU_CLEB_SOC_BL"))
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_SOC_BL(", visionUserVb.getClebBusinessline(),
					visionUserVb.getUpdateRestriction());
		if (sqlQuery.contains("#VU_CLEB_SOC")) {
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_SOC(", visionUserVb.getClebTrasnBusline(),
					visionUserVb.getUpdateRestriction());
		}
		if (sqlQuery.contains("#VU_CLEB_AOAS"))
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_CLEB_AOAS(", visionUserVb.getAccountOfficer(),
					visionUserVb.getUpdateRestriction());
		if (sqlQuery.contains("#VU_OTHERS"))
			sqlQuery = replacehashPrompt(sqlQuery, "#VU_OTHERS(", visionUserVb.getOtherAttr(),
					visionUserVb.getUpdateRestriction());
		return sqlQuery;
	}
	public String[][] PromptSplit(String promptValue,String query,String twoD_arr[][],int ctr1){
		String promptArrComma[] = promptValue.split(",");
		HashMap<String,String> prompt1Map = new HashMap<>();
		int ctr = 1;
		for(String str : promptArrComma) {
			prompt1Map.put(""+ctr, str);
			ctr++;
		}
		if(prompt1Map.size() > 0) {
			for (Map.Entry<String, String> set :prompt1Map.entrySet()) {
				String totalSplit[] = set.getValue().split("-");
				int ctr2 = 0;
				for(String str : totalSplit) {
					str = str.replaceAll("'", "");
					if(ValidationUtil.isValid(twoD_arr[ctr1][ctr2])) {
						twoD_arr[ctr1][ctr2] = twoD_arr[ctr1][ctr2]+","+"'"+str+"'";	
					}else {
						twoD_arr[ctr1][ctr2] = "'"+str+"'";
					}
					ctr2++;
				}
			}
		}
		return twoD_arr;
	}
	
	public RowMapper getPageLoadValuesMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				AlphaSubTabVb vObject = new AlphaSubTabVb();
				vObject.setAlphaSubTab(rs.getString("ID"));
				vObject.setDescription(rs.getString("DESCRIPTION"));
				return vObject;
			}
		};
		return mapper;
	}
	public List<AlphaSubTabVb> findActiveAlphaSubTabsByAlphaTab(int pAlphaTab) throws DataAccessException {
		try {
			String sql = "SELECT distinct ALPHA_SUB_TAB ID,ALPHA_SUB_TAB||' - '|| ALPHA_SUBTAB_DESCRIPTION DESCRIPTION FROM ALPHA_SUB_TAB WHERE ALPHA_SUBTAB_STATUS = 0 AND ALPHA_TAB = ?  AND ALPHA_SUB_TAB !='Z' ORDER BY ALPHA_SUB_TAB";
			Object[] lParams = new Object[1];
			lParams[0] = pAlphaTab;
			List<AlphaSubTabVb> alphaTabLst = getJdbcTemplate().query(sql,lParams, getPageLoadValuesMapper());
			return alphaTabLst;
		}catch(Exception e) {
			return new ArrayList<AlphaSubTabVb>();
		}
	}
	public static String getReferenceNumforAudit(){
		try
		{
			String strDay   = "";
			String strMonth = "";
			String strYear  = "";
			String strHour  = "";
			String strMin   = "";
			String strSec   = "";
			String strMSec  = "";
			String strAMPM  = "";

			Calendar c = Calendar.getInstance();
			strMonth = c.get(Calendar.MONTH) + 1 + "";
			strDay   = c.get(Calendar.DATE) + "";
			strYear  = c.get(Calendar.YEAR) + "";
			strAMPM  = c.get(Calendar.AM_PM) + "";
			strMin  = c.get(Calendar.MINUTE) + "";
			strSec  = c.get(Calendar.SECOND) + "";
			strMSec  = c.get(Calendar.MILLISECOND) + "";

			if (strAMPM.equals("1"))
				strHour  = (c.get(Calendar.HOUR) + 12 )+ "";
			else
				strHour  = c.get(Calendar.HOUR) + "";

			if (strHour.length() == 1)
				strHour = "0" + strHour;

			if (strMin.length() == 1)
				strMin = "0" + strMin;

			if (strSec.length() == 1)
				strSec = "0" + strSec;

			if (strMSec.length() == 1)
				strMSec = "00" + strMSec;
			else if (strMSec.length() == 2)
				strMSec = "0" + strMSec;

			if (strMonth.length() == 1)
				strMonth = "0" + strMonth;

			if (strDay.length() == 1)
				strDay = "0" + strDay;

			return strYear + strMonth + strDay + strHour + strMin + strSec  + strMSec;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return "";
		}
	}
	public List<ProfileData> getTopLevelMenu() throws DataAccessException {
		String sql = " Select MENU_GROUP_SEQ,MENU_GROUP_NAME,MENU_GROUP_ICON from PRD_MENU_GROUP where MENU_GROUP_Status = 0 and Application_Access = '"
				+ productName + "' ";
		Object[] lParams = new Object[1];
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ProfileData profileData = new ProfileData();
				profileData.setMenuItem(rs.getString("MENU_GROUP_NAME"));
				profileData.setMenuGroup(rs.getInt("MENU_GROUP_SEQ"));
				profileData.setMenuIcon(rs.getString("MENU_GROUP_ICON"));
				return profileData;
			}
		};
		List<ProfileData> profileData = getJdbcTemplate().query(sql, mapper);
		return profileData;
	}
	private VisionUsersVb getRestrictionInfo(VisionUsersVb vObject) {
		try {
			String restrictionXml = getLoginUserXml();
			vObject.setCountry(CommonUtils.getValueForXmlTag(restrictionXml,"COUNTRY-LE_BOOK"));
			vObject.setAccountOfficer(CommonUtils.getValueForXmlTag(restrictionXml,"COUNTRY-LE_BOOK-ACCOUNT_OFFICER"));
			vObject.setLegalVehicle(CommonUtils.getValueForXmlTag(restrictionXml,"LEGAL_VEHICLE"));
			vObject.setLegalVehicleCleb(CommonUtils.getValueForXmlTag(restrictionXml,"LEGAL_VEHICLE-COUNTRY-LE_BOOK"));
			vObject.setOucAttribute(CommonUtils.getValueForXmlTag(restrictionXml,"OUC"));
			vObject.setProductAttribute(CommonUtils.getValueForXmlTag(restrictionXml,"PRODUCT"));
			vObject.setSbuCode(CommonUtils.getValueForXmlTag(restrictionXml,"SBU"));
			vObject.setClebTransline(CommonUtils.getValueForXmlTag(restrictionXml,"COUNTRY-LE_BOOK-TRANSLINE"));
			vObject.setClebTrasnBusline(CommonUtils.getValueForXmlTag(restrictionXml,"COUNTRY-LE_BOOK-TRANBUSLINE"));
			vObject.setClebBusinessline(CommonUtils.getValueForXmlTag(restrictionXml,"COUNTRY-LE_BOOK-BUSINESSLINE"));
			vObject.setOtherAttr(CommonUtils.getValueForXmlTag(restrictionXml,"OTHERS"));
		}catch(Exception e) {
			e.printStackTrace();
		}
		return vObject;
	}
	public String getRestrictionsByUsers(String screenName, String operation) throws DataAccessException {
		if (!ValidationUtil.isValid(screenName)) {
			return null;
		}
		VisionUsersVb usersVb = CustomContextHolder.getContext();
		String column = "P_ADD";
		if("MODIFY".equalsIgnoreCase(operation.toUpperCase()))
			column = "P_MODIFY";
		if("DELETE".equalsIgnoreCase(operation.toUpperCase()))
			column = "P_DELETE";		
		if("APPROVE".equalsIgnoreCase(operation.toUpperCase()) || "REJECT".equalsIgnoreCase(operation.toUpperCase()))
			column = "P_VERIFICATION";	
		if("DOWNLOAD".equalsIgnoreCase(operation.toUpperCase()))
			column = "P_DOWNLOAD";	
		if("UPLOAD".equalsIgnoreCase(operation.toUpperCase()))
			column = "P_EXCEL_UPLOAD";
		String sql = "SELECT "+column+" USER_RESTRINCTION FROM PRD_PROFILE_PRIVILEGES_NEW "
				+ "WHERE APPLICATION_ACCESS = ? "
				+ " AND MENU_GROUP = ? "
				+ " AND USER_GROUP = ? "
				+ " AND USER_PROFILE = ? ";
		Object[] lParams = new Object[4];
		lParams[0] = productName;
		lParams[1] = screenName;
		lParams[2] = usersVb.getUserGroup();
		lParams[3] = usersVb.getUserProfile();
		RowMapper mapper = new RowMapper() {
			@Override
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				CommonVb commonVb = new CommonVb();
				commonVb.setMakerName(rs.getString("USER_RESTRINCTION"));
				return commonVb;
			}
		};
		List<CommonVb> commonVbs = getJdbcTemplate().query(sql, lParams, mapper);
		if (commonVbs != null && !commonVbs.isEmpty()) {
			return commonVbs.get(0).getMakerName();
		}
		return null;
	}
	public HashMap<String, String> getPalleteColors() {
		//List palletteColors = new ArrayList<>();
		Map<String, String> palletteColors = new HashMap<String, String>();
		String sql = "select COLOR_PALETTE_ID,PALETTE_COLORS from PRD_SSBI_COLOR_PALETTE";
		return (HashMap<String, String>) getJdbcTemplate().query(sql, new ResultSetExtractor<Map<String, String>>(){
			@Override
			public Map<String, String> extractData(ResultSet rs) throws SQLException, DataAccessException {
				while(rs.next()) {
					palletteColors.put(rs.getString("COLOR_PALETTE_ID"), rs.getString("PALETTE_COLORS"));
				}
				return palletteColors;
			}
		});
	}
	public String getColors(String themeColors) {
		HashMap<String, String> colorThemesMap = getPalleteColors();
		return Optional.ofNullable(colorThemesMap)
                   .filter(map -> !map.isEmpty())
                   .map(map -> map.get(themeColors))
                   .orElse(null);
	}
	public LinkedHashMap<String,String> getVisionDynamicHashVariableMap() {
		LinkedHashMap<String, String> dynamicHashVarMap = new LinkedHashMap<>();
		String query = "select VARIABLE_NAME,VARIABLE_SCRIPT from vision_dynamic_hash_var where VARIABLE_DESCRIPTION = ? ";
		Object args[] = {"REPORTS_HASH"};
		try {
			 return getJdbcTemplate().query(query, args,rs -> {
			        while (rs.next()) {
			        	dynamicHashVarMap.put(rs.getString("VARIABLE_NAME"), rs.getString("VARIABLE_SCRIPT"));
			        }
			        return dynamicHashVarMap;
			    });
		}catch(Exception e) {
			e.printStackTrace();
		}
		return dynamicHashVarMap;
	}
	public String replaceVisionBusDayHashVariables(String reportQuery) {
		try {
			LinkedHashMap<String, String> dynamicHashVarMap = getVisionDynamicHashVariableMap();
			VisionUsersVb visionUsers = CustomContextHolder.getContext();
			String country = "";
			String leBook = "";
			country = ValidationUtil.isValid(visionUsers.getCountry()) ? visionUsers.getCountry() : findVisionVariableValue("DEFAULT_COUNTRY") ;
			leBook = ValidationUtil.isValid(visionUsers.getLeBook()) ? visionUsers.getLeBook() : findVisionVariableValue("DEFAULT_LE_BOOK");
			
			if(dynamicHashVarMap != null && !dynamicHashVarMap.isEmpty()) {
				for(Map.Entry<String, String> entrySet : dynamicHashVarMap.entrySet()) {
					String sql = entrySet.getValue();
					if(reportQuery.contains("#"+entrySet.getKey()+"#")) {
						Object[] args = {country+"-"+leBook};
						String value = getJdbcTemplate().queryForObject(sql,args,String.class);
						reportQuery = reportQuery.replaceAll("#"+entrySet.getKey()+"#", ValidationUtil.isValid(value) ? "'"+value+"'" : "''");
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return reportQuery;
	}
	public  String getAssetFolderUrl(ServletContext servletContext) {
        String baseDir = servletContext.getRealPath("/WEB-INF/classes/images");
        Path assetFolderPath = Paths.get(baseDir).normalize();
        Path webInfPath = Paths.get(servletContext.getRealPath("/WEB-INF/classes")).normalize();
        if (!assetFolderPath.startsWith(webInfPath)) {
            throw new SecurityException("Attempt to access unauthorized path");
        }
        return assetFolderPath.toString();
    }
	public  String getFilePath( String variable,boolean flag) {
        String baseDir;
        if (flag) {
            baseDir = findVisionVariableValue(variable);
        } else {
            baseDir = System.getProperty(variable);
        }
        Path filePath = Paths.get(baseDir).normalize();
        return filePath.toString();
    }
	public String getLoginUserXml() {
		String xml = "";
		try {
			String sql =" Select USER_RESTRICTION_XML from VISION_USER_RESTRICTION where Vision_ID = ? ";
			Object args[] = {CustomContextHolder.getContext().getVisionId()};
			xml = getJdbcTemplate().queryForObject(sql,args,String.class);	
		}catch(Exception e) {
		}
		return xml;
	}
}

