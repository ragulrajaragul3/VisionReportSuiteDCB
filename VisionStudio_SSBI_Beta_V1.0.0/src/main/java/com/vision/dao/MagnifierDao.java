package com.vision.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.HashVariablesVb;
import com.vision.vb.MagnifierResultVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.ReportsVb;
import com.vision.vb.SmartSearchVb;
import com.vision.vb.VisionUsersVb;
@Component
public class MagnifierDao extends AbstractDao<MagnifierResultVb> {
	@Autowired
	CommonDao commonDao;
	@Autowired
	ReportsDao reportsDao;
	public RowMapper getTwoColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnOne(rs.getString(1));
				magnifierResultVb.setColumnThree(rs.getString(2));
				return magnifierResultVb;
			}
		};
		return mapper;
	}
	public RowMapper getThreeColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnOne(rs.getString(1));
				magnifierResultVb.setColumnTwo(rs.getString(2));
				magnifierResultVb.setColumnThree(rs.getString(3));
				return magnifierResultVb;
			}
		};
		return mapper;
	}
	public RowMapper getLevel1ColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnOne(rs.getString(1));
				magnifierResultVb.setColumnTwo(rs.getString(2));
				magnifierResultVb.setColumnThree(rs.getString(3));
				magnifierResultVb.setColumnFour(rs.getString(4));
				magnifierResultVb.setColumnFive(rs.getString(5));
				magnifierResultVb.setColumnSix(rs.getString(6));
				magnifierResultVb.setColumnSeven(rs.getString(7));
				magnifierResultVb.setColumnEight(rs.getString(8));
				magnifierResultVb.setColumnNine(rs.getString(9));
				magnifierResultVb.setColumnTen(rs.getString(10));
				
				return magnifierResultVb;
			}
		};
		return mapper;
	}
	public RowMapper getLevelADFColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnOne(rs.getString(1));
				magnifierResultVb.setColumnTwo(rs.getString(2));
				magnifierResultVb.setColumnThree(rs.getString(3));
				magnifierResultVb.setColumnFour(rs.getString(4));
				magnifierResultVb.setColumnFive(rs.getString(5));
				magnifierResultVb.setColumnSix(rs.getString(6));
				magnifierResultVb.setColumnSeven(rs.getString(7));
				magnifierResultVb.setColumnEight(rs.getString(8));
				magnifierResultVb.setColumnNine(rs.getString(9));
				magnifierResultVb.setColumnTen(rs.getString(10));
				magnifierResultVb.setColumnEleven(rs.getString(11));
				magnifierResultVb.setColumnTwelve(rs.getString(12));
				magnifierResultVb.setColumnThirteen(rs.getString(13));
				magnifierResultVb.setColumnFourteen(rs.getString(14));
				return magnifierResultVb;
			}
		};
		return mapper;
	}
	public RowMapper getLevel2ColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnThree(rs.getString(1));
				magnifierResultVb.setColumnFour(rs.getString(2));
				magnifierResultVb.setColumnFive(rs.getString(3));
				magnifierResultVb.setColumnSix(rs.getString(4));
				magnifierResultVb.setColumnSeven(rs.getString(5));
				magnifierResultVb.setColumnEight(rs.getString(6));
				magnifierResultVb.setColumnNine(rs.getString(7));
				magnifierResultVb.setColumnTen(rs.getString(8));
				return magnifierResultVb;
			}
		};
		return mapper;
	}	
	public RowMapper getLevel3ColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnFive(rs.getString(1));
				magnifierResultVb.setColumnSix(rs.getString(2));
				magnifierResultVb.setColumnSeven(rs.getString(3));
				magnifierResultVb.setColumnEight(rs.getString(4));
				magnifierResultVb.setColumnNine(rs.getString(5));
				magnifierResultVb.setColumnTen(rs.getString(6));
				return magnifierResultVb;
			}
		};
		return mapper;
	}	
	public RowMapper getLevel4ColMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnSeven(rs.getString(1));
				magnifierResultVb.setColumnEight(rs.getString(2));
				magnifierResultVb.setColumnNine(rs.getString(3));
				magnifierResultVb.setColumnTen(rs.getString(4));
				return magnifierResultVb;
			}
		};
		return mapper;
	}	
	public RowMapper getTwoColumnMagnifierMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb magnifierResultVb = new MagnifierResultVb();
				magnifierResultVb.setColumnNine(rs.getString(2));
				magnifierResultVb.setColumnTen(rs.getString(3));
				magnifierResultVb.setMagnifierResult(magnifierResultVb.getColumnNine()+","+magnifierResultVb.getColumnTen());
				return magnifierResultVb;
			}
		};
		return mapper;
	}
	public ExceptionCode getQueryPopupMagnifierResults(MagnifierResultVb dObj){
		ExceptionCode exceptionCode = new ExceptionCode();
		List<MagnifierResultVb> magnifierResLst = new ArrayList<>();
		StringBuffer strBufApprove = null;
		Vector<Object> params = new Vector<>();
		String query = "";
		String orderBy = "";
		int totalRows = 0;
		try {
			String tmpTableOrg = String.valueOf("TMP"+System.currentTimeMillis())+dObj.getQuery();
			List<PrdQueryConfig> prdQueryConfiglst = reportsDao.getPrdQueryConfig(dObj.getQuery());
			MagnifierResultVb vObject = new MagnifierResultVb();
			if (prdQueryConfiglst == null || prdQueryConfiglst.isEmpty()) {
				vObject = getMagnifierQuery(dObj).stream().findFirst().orElse(new MagnifierResultVb());
				query = vObject.getTargetField12();
				orderBy = " ORDER BY "+vObject.getOrderByCond();
			} else {
			    query = prdQueryConfiglst.stream()
			            .findFirst()
			            .map(PrdQueryConfig::getQueryProc)
			            .orElse(null);
			    if(ValidationUtil.isValid(query) && query.toUpperCase().contains("ORDER BY")) {
			    	orderBy = query.substring(query.toUpperCase().lastIndexOf("ORDER BY"), query.length());
				    query = query.toUpperCase().substring(0, query.toUpperCase().lastIndexOf("ORDER BY"));
			    }
			    if(!ValidationUtil.isValid(orderBy)) {
			    	exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			    	exceptionCode.setErrorMsg("Order is Mandatory in Query");
			    }
			}

			if(ValidationUtil.isValid(query)) {
				HashVariablesVb hashVariablesVb = new HashVariablesVb();
				BeanUtils.copyProperties(dObj, hashVariablesVb);
				query = reportsDao.replacePromptVariables(query,hashVariablesVb,false);
				totalRows = createTemporaryTable(tmpTableOrg, query);
				if(totalRows == 0) {
					exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
					exceptionCode.setErrorMsg("No Records Found");
					return exceptionCode;
				}
				query = "SELECT * FROM "+tmpTableOrg+" ";
				String[] columnNames = getColumnsfromtheQuery(query);
				query = query+" where 1=1 " ;
				if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
					SmartSearchVb data = dObj.getSmartSearchOpt().get(0);
					query = query+" AND ( ";
					for(int len = 0; len < columnNames.length; len++) {
						if(len == 0) {
							query = query + " UPPER("+columnNames[len] +") LIKE UPPER('%"+data.getValue()+"%')";	
						}else {
							query = query + " OR UPPER("+columnNames[len] +") LIKE UPPER('%"+data.getValue()+"%')";
						}
					}
					query = query+" ) ";
					data.getValue();
				}
				if(ValidationUtil.isValid(dObj.getSpecialFilterValue()) && ValidationUtil.isValid(dObj.getSpecialFilter())) {
					query=query+" AND UPPER("+dObj.getSpecialFilter()+") = UPPER('"+dObj.getSpecialFilterValue()+"') ";
				}
				VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
				if(("Y".equalsIgnoreCase(visionUsersVb.getUpdateRestriction()))){
					if(ValidationUtil.isValid(visionUsersVb.getCountry()) && "Y".equalsIgnoreCase(vObject.getRestrictionCountry())){
						query = query + " and Country IN ('"+visionUsersVb.getCountry()+ "') ";
					}
					if(ValidationUtil.isValid(visionUsersVb.getLeBook()) && "Y".equalsIgnoreCase(vObject.getRestrictionLeBook())){
						query = query + " and LE_BOOK IN ('"+visionUsersVb.getLeBook()+ "') ";
					}
					if(ValidationUtil.isValid(visionUsersVb.getAccountOfficer()) && "Y".equalsIgnoreCase(vObject.getRestrictionAo())){
						query = query + " and account_Officer IN ('"+visionUsersVb.getAccountOfficer()+ "') ";
					}
					if(ValidationUtil.isValid(visionUsersVb.getOucAttribute()) && "Y".equalsIgnoreCase(vObject.getRestrictionOuc())){
						query = query + " and Vision_ouc IN ('"+visionUsersVb.getOucAttribute()+ "') ";
					}
					if(ValidationUtil.isValid(visionUsersVb.getSbuCode()) && "Y".equalsIgnoreCase(vObject.getRestrictionSbu())){
						query = query + " and Vision_Sbu IN ('"+visionUsersVb.getSbuCode()+ "') ";
					}
				}
				if(ValidationUtil.isValid(dObj.getPrompt1()) && !"'ALL'".equalsIgnoreCase(dObj.getPrompt1())) {
					query = query+" and Vision_ouc= "+dObj.getPrompt1()+" ";
				}
				if(ValidationUtil.isValid(dObj.getPrompt2()) && !"'ALL'".equalsIgnoreCase(dObj.getPrompt2())) {
					String visionSbu = commonDao.getVisionSbu(dObj.getPrompt2());
					query = query+" and Vision_Sbu= "+visionSbu+" ";
				}
				if(ValidationUtil.isValid(dObj.getPrompt3()) && !"'ALL'".equalsIgnoreCase(dObj.getPrompt3())) {
					query = query+" and account_Officer= "+dObj.getPrompt3()+" ";
				}
				strBufApprove = new StringBuffer(query);
				magnifierResLst =  getQueryPopupResults(dObj, new StringBuffer(), strBufApprove, "", orderBy, params, getTwoColumnMagnifierMapper());
				if(magnifierResLst != null && !magnifierResLst.isEmpty()) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setResponse(magnifierResLst);
				} else {
					exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
					exceptionCode.setErrorMsg("No Records Found");
				}
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	protected RowMapper magnifierQueryMapper(){
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				MagnifierResultVb vObject = new MagnifierResultVb();
				vObject.setTargetField11(rs.getString("Query_ID"));
				vObject.setTargetField12(rs.getString("Query_Description"));
				vObject.setTargetField13(rs.getString("Column_Count"));
				vObject.setTargetField14(rs.getString("Mag_Column"));
				vObject.setRestrictionCountry(rs.getString("Country_Flag"));
				vObject.setRestrictionLeBook(rs.getString("LE_Book_Flag"));
				vObject.setRestrictionAo(rs.getString("AO_Flag"));
				vObject.setRestrictionOuc(rs.getString("OUC_Flag"));
				vObject.setRestrictionSbu(rs.getString("SBU_Flag"));
				vObject.setSpecialFilter(rs.getString("SPECIAL_FILTER_COL"));
				vObject.setOrderByCond(rs.getString("ORDER_BY"));
				return vObject;
			}
		};
		return mapper;
	}
	public List<MagnifierResultVb> getMagnifierQuery(MagnifierResultVb dObj){
		List<MagnifierResultVb> collTemp = null;
		final int intKeyFieldsCount = 1;
		setServiceDefaults();
		StringBuffer strBufApprove = new StringBuffer(" Select Query_ID,Query_Description,Column_Count,Mag_Column,Country_Flag,"+
				" LE_Book_Flag,AO_Flag,OUC_Flag,SBU_Flag,SPECIAL_FILTER_COL,ORDER_BY "+
				" from PRD_MAGNIFIER_QUERIES where Query_ID = ? ");
		
		Object objParams[] = new Object[intKeyFieldsCount];
		objParams[0] = new String(dObj.getQuery());
		
		try
		{
			collTemp = getJdbcTemplate().query(strBufApprove.toString(),objParams,magnifierQueryMapper());
			return collTemp;
		}catch(Exception ex){
			/*logger.error(((strBufApprove == null) ? "Error while getting Magnifier Query is Null" : strBufApprove.toString()));
			if (objParams != null)
				for(int i=0 ; i< objParams.length; i++)
					logger.error("objParams[" + i + "]" + objParams[i].toString());*/
			return null;
		}
	} 
	public String replaceHashTag(String str,String[] hashArr, String[] hashValArr){
		if(hashArr!=null && hashValArr!=null && hashArr.length==hashValArr.length){
			Pattern pattern = Pattern.compile("#(.*?)#",Pattern.DOTALL);
			Matcher matcher = pattern.matcher(str);
			while(matcher.find()){
				int hashIndex = 0;
				String matchedStr = matcher.group(1);
				matchedStr = matchedStr.toUpperCase().replaceAll("\\s", "\\_");
				String useStr = matcher.group(1);
				useStr =CommonUtils.escapeMetaCharacters(useStr);
				for(String hashVar:hashArr){
					if(matchedStr.equalsIgnoreCase(hashVar))
						str = str.replaceAll("#"+useStr+"#", "'"+hashValArr[hashIndex]+"'");
					hashIndex++;
				}
			}
		}
		return str;
	}
	public String getValue(String source, String key){
		try {
			Matcher regexMatcher = Pattern.compile("\\{"+key+":#(.*?)\\$@!(.*?)\\#}").matcher(source);
			return regexMatcher.find()? regexMatcher.group(2) :null;
		}catch(Exception e){
			return null;
		}
	}
	public String replaceMagnifierHash(String reportQuery,MagnifierResultVb promptsVb) {
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_1#", promptsVb.getPromptValue1());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_2#", promptsVb.getPromptValue2());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_3#", promptsVb.getPromptValue3());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_4#", promptsVb.getPromptValue4());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_5#", promptsVb.getPromptValue5());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_6#", promptsVb.getPromptValue6());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_7#", promptsVb.getPromptValue7());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_8#", promptsVb.getPromptValue8());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_9#", promptsVb.getPromptValue9());
		reportQuery = reportQuery.replaceAll("#PROMPT_VALUE_10#", promptsVb.getPromptValue10());
		reportQuery = reportQuery.replaceAll("#VISION_ID#", ""+CustomContextHolder.getContext().getVisionId());
		return reportQuery;
	}
	public String[] getColumnsfromtheQuery(String query) {
	    return jdbcTemplate.query(query, new ResultSetExtractor<String[]>() {
	        @Override
	        public String[] extractData(ResultSet rs) throws SQLException {
	            ResultSetMetaData metaData = rs.getMetaData();
	            int colCount = metaData.getColumnCount();
	            String[] columns = new String[colCount];

	            if (rs.next()) {
	                for (int cn = 1; cn <= colCount; cn++) {
	                    String columnName = metaData.getColumnName(cn);
	                    columns[cn - 1] = columnName;
	                }
	            }

	            return columns;
	        }
	    });
	}
}

