package com.vision.wb;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

import com.vision.authentication.CustomContextHolder;
import com.vision.dao.AbstractDao;
import com.vision.dao.CommonDao;
import com.vision.dao.PrdSsbiDesignQueryDao;
import com.vision.dao.PrdSsbiQueryConfigDao;
import com.vision.dao.ReportsDao;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.DeepCopy;
import com.vision.util.ValidationUtil;
import com.vision.vb.CommonVb;
import com.vision.vb.DCManualQueryVb;
import com.vision.vb.HashVariablesVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.ReportsVb;
import com.vision.vb.UserRestrictionVb;
import com.vision.vb.VcConfigMainColumnsVb;
import com.vision.vb.VcConfigMainTreeVb;
import com.vision.vb.VcForQueryReportFieldsVb;
import com.vision.vb.VcForQueryReportFieldsWrapperVb;
import com.vision.vb.VcForQueryReportVb;
import com.vision.vb.VisionUsersVb;

@Controller
public class PrdSsbiDesignQueryConfigWb extends AbstractDynaWorkerBean<PrdQueryConfig> {

	@Autowired
	private PrdSsbiQueryConfigDao prdQueryConfigDao;
	
	@Autowired
	private PrdSsbiDesignQueryDao prdDesignQueryDao;
	
	@Autowired
	private ReportsDao reportsDao;
	
	@Autowired
	CommonDao commonDao;
	
	public static Logger logger = LoggerFactory.getLogger(PrdSsbiDesignQueryConfigWb.class);
	
	@Value("${app.databaseType}")
	 private String databaseType;


	public PrdSsbiQueryConfigDao getPrdQueryConfigDao() {
		return prdQueryConfigDao;
	}

	public void setPrdQueryConfigDao(PrdSsbiQueryConfigDao prdQueryConfigDao) {
		this.prdQueryConfigDao = prdQueryConfigDao;
	}

	@Override
	protected AbstractDao<PrdQueryConfig> getScreenDao() {
		return prdQueryConfigDao;
	}

	@Override
	protected void setAtNtValues(PrdQueryConfig vObject) {
		// set AT NT Values here
	}

	@Override
	protected void setVerifReqDeleteType(PrdQueryConfig vObject) {
		ArrayList<CommonVb> lCommVbList = (ArrayList<CommonVb>) getCommonDao().findVerificationRequiredAndStaticDelete("PRD_QUERY_CONFIG");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}
	public ExceptionCode doValidate(PrdQueryConfig vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		String operation = vObject.getActionType();
		String srtRestrion = getCommonDao().getRestrictionsByUsers("queryConfig", operation);
		if(!"Y".equalsIgnoreCase(srtRestrion)) {
			exceptionCode = new ExceptionCode();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(operation +" "+Constants.userRestrictionMsg);
			return exceptionCode;
		}
		return exceptionCode;
	}
	public ExceptionCode executeCatalogQuery(VcForQueryReportFieldsWrapperVb vcForQueryReportFieldsWrapperVb, List<String> uniqueTableIdArray, boolean isJsonResponceRequired, boolean isTableDropRequired,boolean isManualDownload){
			
			DeepCopy<VcForQueryReportVb> deepCopy = new DeepCopy<VcForQueryReportVb>();
			VcForQueryReportVb clonedObject = deepCopy.copy(vcForQueryReportFieldsWrapperVb.getMainModel());
			ExceptionCode exceptionCode = new ExceptionCode();
			prdDesignQueryDao.setServiceDefaults();
			List<String> tablesToDrop = new ArrayList<String>();
			
			String hashArray[] = vcForQueryReportFieldsWrapperVb.getHashArray();
			String hashValueArray[] = vcForQueryReportFieldsWrapperVb.getHashValueArray();
			StringBuffer restrictionCondition = new StringBuffer();
			VisionUsersVb userVbFromSession = CustomContextHolder.getContext();
			
			String responceTableName = "";
			String insertQuery="";
			StringBuffer executionSql = new StringBuffer();
			int recordCount = 0;
			try{
				
				if(!"M".equalsIgnoreCase(vcForQueryReportFieldsWrapperVb.getMainModel().getQueryType())){
					Integer joinType = prdDesignQueryDao.getJoinTypeInCatalog(clonedObject.getCatalogId());
					ArrayList getDataAL = prdDesignQueryDao.getData(clonedObject.getCatalogId(),joinType);
					
					HashMap<String,VcConfigMainTreeVb> tableDetailsHM = (HashMap<String,VcConfigMainTreeVb>) getDataAL.get(2);
					parseQueryWithActualAliasName(clonedObject, uniqueTableIdArray, tableDetailsHM);
		//			vcForQueryReportFieldsWrapperVb.getMainModel().setGroupBy1(clonedObject.getGroupBy1());
					if(isJsonResponceRequired && ValidationUtil.isValid(vcForQueryReportFieldsWrapperVb.getMainModel().getTableName())) {
						exceptionCode = updateWidgetCreationStagingTable(vcForQueryReportFieldsWrapperVb.getMainModel().getTableName());
						if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
							return prdDesignQueryDao.formResponceJsonForExecute(vcForQueryReportFieldsWrapperVb,vcForQueryReportFieldsWrapperVb.getMainModel().getTableName());
						}
					}
					String joinFromStr = "";
					String joinWhereStr = "";
					HashMap<String, Object> joinResponseMap = new HashMap<String, Object>();
					exceptionCode = returnJoinCondition(clonedObject, uniqueTableIdArray, joinType, getDataAL);
					if(exceptionCode.getErrorCode()!=Constants.SUCCESSFUL_OPERATION) {
						return exceptionCode;
					}
					
					joinResponseMap = (HashMap<String, Object>) exceptionCode.getResponse();
					joinFromStr = String.valueOf(joinResponseMap.get("FROM"));
					joinWhereStr = String.valueOf(joinResponseMap.get("WHERE"));
					HashSet<String> tableSet = (HashSet<String>) joinResponseMap.get("TABLES");
					List<String> usedTablesList = new ArrayList<String>();
					
					if (tableSet != null)
						tableSet.stream().forEach(tabId -> usedTablesList.add(tabId));
					
					List<String> tablesUsed = (usedTablesList != null && usedTablesList.size() > 0) ? usedTablesList
							: uniqueTableIdArray;
					String restrictionXml = commonDao.getLoginUserXml();
					for(String tableId : tablesUsed) {
						VcConfigMainTreeVb treeVb = (VcConfigMainTreeVb)tableDetailsHM.get(tableId);
						List<UserRestrictionVb> accessControlScriptParsed = treeVb.getAccessControlScriptParsed();
						List<UserRestrictionVb> restrictedDataList = userVbFromSession.getRestrictionList();
						if(ValidationUtil.isValid(accessControlScriptParsed) && ValidationUtil.isValid(restrictedDataList)) {
							for(UserRestrictionVb restrictionVb : accessControlScriptParsed) {
								UserRestrictionVb filteredDataVb = restrictedDataList.stream().filter(vb -> restrictionVb.getMacrovarName().equalsIgnoreCase(vb.getMacrovarName())).findAny().orElse(null);
								if(filteredDataVb!=null) {
									StringBuffer columnNameStr = new StringBuffer();
									//String columnValueStr = filteredDataVb.getRestrictedValue();
									String columnValueStr = CommonUtils.getXmlTagValue(restrictionXml,filteredDataVb.getMacrovarName());
									if(ValidationUtil.isValid(columnValueStr)) {
										for(UserRestrictionVb columnNameVb : restrictionVb.getChildren()) {
											columnNameStr.append(treeVb.getAliasName()+"."+columnNameVb.getTagValue()+"||'-'||");
										}
										columnNameStr = new StringBuffer(columnNameStr.substring(0, columnNameStr.length()-7));
									}
									if(ValidationUtil.isValid(columnValueStr)) {
										if (restrictionCondition.length() > 0)
											restrictionCondition.append(" AND ");
										restrictionCondition.append(columnNameStr + " in (" + columnValueStr + ")");
									}
								}
							}
						}
					}
					
					if(restrictionCondition.length()>0) {
						if(ValidationUtil.isValid(joinWhereStr)) {
							joinWhereStr = joinWhereStr +" AND "+restrictionCondition;
						} else {
							joinWhereStr = String.valueOf(restrictionCondition);
						}
					}
					
					exceptionCode = parseFromStringWithActualTableName(tableDetailsHM, joinFromStr, hashArray, hashValueArray);
					tablesToDrop = (List<String>) exceptionCode.getOtherInfo();
					if(exceptionCode.getErrorCode()!=Constants.SUCCESSFUL_OPERATION) {
						return exceptionCode;
					}
					joinFromStr = String.valueOf(exceptionCode.getResponse());
					
					//StringBuffer executionSql = new StringBuffer();
					StringBuffer whereClause = new StringBuffer();
					StringBuffer havingClause = new StringBuffer();
					int whereColumnIndex = 0;
					int havingColumnIndex = 0;
					String orderByCol = "";
					for (VcForQueryReportFieldsVb reportsObj : vcForQueryReportFieldsWrapperVb.getReportFields()) {
						orderByCol = reportsObj.getTabelAliasName()+"."+reportsObj.getColName();
		//				Form WHERE Clause Condition
						if (ValidationUtil.isValid(reportsObj.getOperator()) && !CommonUtils.isAggrigateFunction(reportsObj.getOperator())) {
								
							if((!ValidationUtil.isValid(reportsObj.getValue1()) && !ValidationUtil.isValid(reportsObj.getValue2())) && (!reportsObj.getOperator().equalsIgnoreCase("is null") && !reportsObj.getOperator().equalsIgnoreCase("is not null"))&&(ValidationUtil.isValid(reportsObj.getDynamicStartFlag()) && !reportsObj.getDynamicStartFlag().equalsIgnoreCase("y") ) )
								continue;
								
							if (whereColumnIndex > 0) {
								whereClause.append(" "+reportsObj.getJoinCondition()+" ");
							}
							
							/*String localDateConvertSyntax = localDateConversionMap.get(reportsObj.getFormatType());
							String localDateFormatSyntax = localDdateFormatMap.get(reportsObj.getFormatType());*/
							
							String columnName = reportsObj.getTabelAliasName()+"."+reportsObj.getColName();
							if(reportsObj.getColDisplayType().equalsIgnoreCase("d")) {
		//						columnName = "  CONVERT(date, "+columnName+" ,'"+reportsObj.getDynamicDateFormat()+"')";
								columnName = reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", columnName);
							}
							if(reportsObj.getOperator().equalsIgnoreCase("between")) {
								String value1= ("y".equalsIgnoreCase(reportsObj.getDynamicStartFlag()))?generateDynamicDate(reportsObj.getDynamicStartDate(),reportsObj.getDynamicStartOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getValue1();
								String value2= ("y".equalsIgnoreCase(reportsObj.getDynamicEndFlag()))?generateDynamicDate(reportsObj.getDynamicEndDate(),reportsObj.getDynamicEndOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getValue2();
								if("D".equalsIgnoreCase(reportsObj.getColDisplayType())){
		//							whereClause.append(columnName+" "+reportsObj.getOperator()+"  CONVERT(date, '"+value1+"' ,'"+reportsObj.getDynamicDateFormat()+"')  AND   CONVERT(date, '"+value2+"' ,'"+reportsObj.getDynamicDateFormat()+ "')");
									whereClause.append(columnName+" "+reportsObj.getOperator()+" "+reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value1+"'")+" AND "+  reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value2+"'"));
								} else if("N".equalsIgnoreCase(reportsObj.getColDisplayType()) || "C".equalsIgnoreCase(reportsObj.getColDisplayType())){
									whereClause.append(columnName+" "+reportsObj.getOperator()+" '"+value1+"' AND '"+value2+"' ");
								} else {
									whereClause.append(" "+columnName+" "+reportsObj.getOperator()+"  '"+value1+"' AND '"+value2+"' ");
					     		}
						    } else {
								String value1= ("y".equalsIgnoreCase(reportsObj.getDynamicStartFlag()))?generateDynamicDate(reportsObj.getDynamicStartDate(),reportsObj.getDynamicStartOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getValue1();
								if (reportsObj.getOperator().equalsIgnoreCase("in") || reportsObj.getOperator().equalsIgnoreCase("not in")){
									whereClause.append(" "+columnName + " "+ reportsObj.getOperator() +" "+ getInOperatorValues(value1,reportsObj.getColDisplayType(), reportsObj.getDateConversionSyntax()));
								}else if(reportsObj.getOperator().equalsIgnoreCase("is null") || reportsObj.getOperator().equalsIgnoreCase("is not null") ) {
									whereClause.append(columnName + " "+ reportsObj.getOperator()+" ");
								} else if (reportsObj.getColDisplayType().equalsIgnoreCase("d")) {
		//							whereClause.append(columnName + " "+ reportsObj.getOperator() + " CONVERT(date, '" + value1 + "' ,'"+ reportsObj.getDynamicDateFormat() + "') ");
									if(value1.contains("#"))
										whereClause.append(columnName + " "+ reportsObj.getOperator() + " "+reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", value1));
									else
										whereClause.append(columnName + " "+ reportsObj.getOperator() + " "+reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value1+"'"));
								} else{
									if(value1.contains("#"))
										whereClause.append(" "+columnName + " "+ reportsObj.getOperator() + " " + value1 + " ");
									else
										whereClause.append(" "+columnName + " "+ reportsObj.getOperator() + " '" + value1 + "' ");
								}
							}
							whereColumnIndex++;
						} 
		//				Form HAVING Clause Condition
						if(ValidationUtil.isValid(reportsObj.getAggFunction()) && CommonUtils.isAggrigateFunction(reportsObj.getAggFunction()) && ValidationUtil.isValid(reportsObj.getSummaryCriteria())) {
							if((!ValidationUtil.isValid(reportsObj.getSummaryValue1()) && !ValidationUtil.isValid(reportsObj.getSummaryValue2())) && (!reportsObj.getSummaryCriteria().equalsIgnoreCase("is null") && !reportsObj.getSummaryCriteria().equalsIgnoreCase("is not null"))&&(ValidationUtil.isValid(reportsObj.getSummaryDynamicStartFlag()) && !reportsObj.getSummaryDynamicStartFlag().equalsIgnoreCase("y") ) )
								continue;
								
							if (havingColumnIndex > 0) {
								havingClause.append(" AND ");
							}
							
							String columnName = reportsObj.getTabelAliasName()+"."+reportsObj.getColName();
							if(reportsObj.getColDisplayType().equalsIgnoreCase("d")) {
								if("COUNT(DISTINCT)".equalsIgnoreCase(reportsObj.getAggFunction()))
									columnName = reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "COUNT (DISTINCT "+columnName+")");
								else
									columnName = reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", reportsObj.getAggFunction() + " (" +columnName+ ")");
							} else if(ValidationUtil.isValid(reportsObj.getAggFunction())) {
								if("COUNT(DISTINCT)".equalsIgnoreCase(reportsObj.getAggFunction()))
									columnName = "COUNT (DISTINCT "+columnName+")";
								else
									columnName = reportsObj.getAggFunction() + " (" +columnName+ ")";
							}
							
							if(reportsObj.getSummaryCriteria().equalsIgnoreCase("between")) {
								String value1= ("y".equalsIgnoreCase(reportsObj.getSummaryDynamicStartFlag()))?generateDynamicDate(reportsObj.getSummaryDynamicStartDate(),reportsObj.getSummaryDynamicStartOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getSummaryValue1();
								String value2= ("y".equalsIgnoreCase(reportsObj.getSummaryDynamicEndFlag()))?generateDynamicDate(reportsObj.getSummaryDynamicEndDate(),reportsObj.getSummaryDynamicEndOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getSummaryValue2();
								if("D".equalsIgnoreCase(reportsObj.getColDisplayType())) {
									havingClause.append(columnName+" "+reportsObj.getSummaryCriteria()+" "+reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value1+"'")+" AND "+  reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value2+"'"));
								} else if("N".equalsIgnoreCase(reportsObj.getColDisplayType()) || "C".equalsIgnoreCase(reportsObj.getColDisplayType())) {
									havingClause.append(columnName+" "+reportsObj.getSummaryCriteria()+" '"+value1+"' AND '"+value2+"' ");
								} else {
									havingClause.append(columnName+" "+reportsObj.getSummaryCriteria()+" '"+value1+"' AND '"+value2+"' ");
					     		}
						    } else {
								String value1= ("y".equalsIgnoreCase(reportsObj.getSummaryDynamicStartFlag()))?generateDynamicDate(reportsObj.getSummaryDynamicStartDate(),reportsObj.getSummaryDynamicStartOperator(),reportsObj.getDynamicDateFormat(),reportsObj.getJavaFormatDesc()):reportsObj.getSummaryValue1();
								if (reportsObj.getSummaryCriteria().equalsIgnoreCase("in") || reportsObj.getSummaryCriteria().equalsIgnoreCase("not in")) {
									havingClause.append("UPPER("+columnName + ") "+ reportsObj.getSummaryCriteria() +" "+ getInOperatorValues(value1,reportsObj.getColDisplayType(), reportsObj.getDateConversionSyntax()));
								} else if(reportsObj.getSummaryCriteria().equalsIgnoreCase("is null") || reportsObj.getSummaryCriteria().equalsIgnoreCase("is not null") ) {
									havingClause.append(columnName + " "+ reportsObj.getSummaryCriteria()+" ");
								} else if (reportsObj.getColDisplayType().equalsIgnoreCase("d")) {
									havingClause.append(columnName + " "+ reportsObj.getSummaryCriteria() + " "+reportsObj.getDateConversionSyntax().replaceAll("#VALUE#", "'"+value1+"'"));
								} else {
									havingClause.append(columnName + " "+ reportsObj.getSummaryCriteria() + " '" + value1 + "'");
								}
							}
							havingColumnIndex++;
						}
					}
					executionSql.append(clonedObject.getSelect());
					executionSql.append(" FROM "+joinFromStr);
					
					if (ValidationUtil.isValid(whereClause.toString()) || ValidationUtil.isValid(joinWhereStr)) {
					    executionSql.append(" WHERE ");
					    if (ValidationUtil.isValid(joinWhereStr)) {
					        executionSql.append(joinWhereStr);
					        if (ValidationUtil.isValid(whereClause.toString())) {
					            executionSql.append(" AND ").append(whereClause);
					        }
					    } else {
					        executionSql.append(whereClause);
					    }
					}
					
					/*//System.out.println("clonedObject.getWhere()......"+clonedObject.getWhere());
					//System.out.println("whereClause.................."+whereClause);*/
		
					if(ValidationUtil.isValid(clonedObject.getGroupBy())) {
						executionSql.append(" GROUP BY "+clonedObject.getGroupBy());
					}
					if(havingColumnIndex>0) {
						executionSql.append(" HAVING "+havingClause);
					}
					//Pavithra
					//if ("ORACLE".equalsIgnoreCase(databaseType)) {
						if (ValidationUtil.isValid(clonedObject.getOrderBy())) {
							executionSql.append(" ORDER BY " + clonedObject.getOrderBy());
						}
					//}
					executionSql = new StringBuffer(prdDesignQueryDao.returnParsedStagingQuery(String.valueOf(executionSql), "sample", hashArray, hashValueArray));
					String query = reportsDao.replacePromptVariables(executionSql.toString(), new HashVariablesVb(), false);
					executionSql = new StringBuffer(query.replaceAll("\n", " "));
					recordCount =  prdDesignQueryDao.fetchTotalRecordCount(executionSql.toString());
							
				ExceptionCode viewExceptionCode = generateTableWithStaggingTableLog(0);

				if (viewExceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
					responceTableName = String.valueOf(viewExceptionCode.getResponse());
				} else {
					viewExceptionCode.setErrorMsg("Problem in creating and logging Data Lake");
					return viewExceptionCode;
				}

				//tablesToDrop.add(tempTableName); 
				exceptionCode = formTableScriptWithAliasName(vcForQueryReportFieldsWrapperVb, tableDetailsHM, responceTableName,
						String.valueOf(executionSql));
				if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					return exceptionCode;
				}

				Map<String, String> tableScriptAndInsertionString = (Map<String, String>) exceptionCode.getResponse();

				exceptionCode = prdDesignQueryDao.executeSqlString(tableScriptAndInsertionString.get("createString")); // Create
																														// table
				if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					return exceptionCode;
				}
				// logger.info("INSERT ["+insertQuery+"] "); 
				insertQuery = tableScriptAndInsertionString.get("insertStringWithDirectSelect");
				exceptionCode = prdDesignQueryDao.executeSqlString(insertQuery); // execute insert query
				if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					return exceptionCode;
				}
				 
				}else {
	//				if(!isManualDownload) { 				commented prakashika on Dec-5 2022
					// Edit query -to insert directly (Manual)
					insertQuery=vcForQueryReportFieldsWrapperVb.getMainModel().getSelect();
					insertQuery = insertQuery.replaceAll(String.valueOf((char) 160), " ");
					vcForQueryReportFieldsWrapperVb.getMainModel().setSelect(insertQuery);
					executionSql = new StringBuffer(prdDesignQueryDao.returnParsedStagingQuery(String.valueOf(insertQuery), "sample", hashArray, hashValueArray));
					
					//insertQuery = CommonUtils.replaceHashTag(insertQuery, hashArray, hashValueArray)
					//exceptionCode =  prdDesignQueryDao.executeSqlString(insertQuery); 
	//				}										commented prakashika on Dec-5 2022
					
				}
				//Pavithra
				/*
				 * exceptionCode = prdDesignQueryDao.executeSqlString(executionSql.toString());
				 * // Insert Records into table if(exceptionCode.getErrorCode() !=
				 * Constants.SUCCESSFUL_OPERATION) { return exceptionCode; }
				 */
				
				//Duplicate lines of code - check to do
				/*if("M".equalsIgnoreCase(vcForQueryReportFieldsWrapperVb.getMainModel().getQueryType())) {
					responceTableName = prdDesignQueryDao.createRandomTableName();
					String createScript = "";
					if ("ORACLE".equalsIgnoreCase(databaseType)) {
						insertQuery = insertQuery.toUpperCase();
						if (insertQuery.contains("ORDER BY")) {
							insertQuery = insertQuery.substring(0, insertQuery.lastIndexOf("ORDER BY"));
						}
						createScript = "CREATE TABLE " + responceTableName + " AS (" + insertQuery + ")";
					}else if("MSSQL".equalsIgnoreCase(databaseType)) {
						createScript = "Select * into "+responceTableName+" FROM ("+insertQuery+") A";
						if(createScript.toUpperCase().contains("ORDER BY")) {
							String find=") A"; 
							int idxU = createScript.toUpperCase().lastIndexOf(find.toUpperCase ());
							if (createScript.toUpperCase().contains("OFFSET")) {
								if (idxU != -1) 
									createScript = "Select * into " + responceTableName + " FROM ("+ insertQuery.replace(";", "") + ") A";
							} else {
								if(idxU !=-1) 
									createScript = "Select * into "+responceTableName+" FROM ("+insertQuery+" OFFSET 0 ROWS) A";
							}
						}
					}
					//Pavithra
					
					  exceptionCode = prdDesignQueryDao.executeSqlString(createScript); // Create table 
					  if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					  return exceptionCode; }
					 
				}	*/
				if (isJsonResponceRequired) {
					String orderBy = "";
					if("M".equalsIgnoreCase(vcForQueryReportFieldsWrapperVb.getMainModel().getQueryType())) {
						responceTableName = prdDesignQueryDao.createRandomTableName();
						String createScript = "";
						if("ORACLE".equalsIgnoreCase(databaseType)) {
							insertQuery = insertQuery.toUpperCase();
							String keyWord = "ORDER BY";
							if (insertQuery.contains(keyWord)) {
								orderBy = insertQuery.substring(insertQuery.lastIndexOf(keyWord), insertQuery.length());
								int index = insertQuery.toUpperCase().lastIndexOf(keyWord);
						        if (index != -1) {
						            orderBy = insertQuery.substring(index + keyWord.length()).trim();
						        } 
								insertQuery = insertQuery.substring(0, insertQuery.lastIndexOf("ORDER BY"));
								vcForQueryReportFieldsWrapperVb.getMainModel().setOrderBy(orderBy);
							}
							createScript = "CREATE TABLE "+responceTableName+" AS ("+insertQuery+")" ;
						}else if("MSSQL".equalsIgnoreCase(databaseType)) {
							createScript = "Select * into "+responceTableName+" FROM ("+insertQuery+") A";
							if(createScript.toUpperCase().contains("ORDER BY")) {
								String find=") A"; 
								int idxU = createScript.toUpperCase().lastIndexOf(find.toUpperCase ());
								if(idxU !=-1) {
									createScript = "Select * into "+responceTableName+" FROM ("+insertQuery+" OFFSET 0 ROWS) A";
								}
							}
							
						}
						createScript = reportsDao.replacePromptVariables(createScript, new HashVariablesVb(), false);
						exceptionCode = prdDesignQueryDao.executeSqlString(createScript); // Create table
						if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
							return exceptionCode;
						}
						 
						List<VcForQueryReportFieldsVb> fieldslst =  prdDesignQueryDao.getTempTableColInfo(responceTableName);
						vcForQueryReportFieldsWrapperVb.setReportFields(fieldslst);
					}
					vcForQueryReportFieldsWrapperVb.getMainModel().setTableName(responceTableName);
					return prdDesignQueryDao.formResponceJsonForExecute(vcForQueryReportFieldsWrapperVb, responceTableName);
				}
				exceptionCode.setResponse(responceTableName);
				exceptionCode.setResponse1(executionSql);
			} catch (Exception e) {
				e.printStackTrace();
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(e.getMessage());
				
			} finally {
				
				if (isTableDropRequired && ValidationUtil.isValid(responceTableName))
					prdDesignQueryDao.dropTable(responceTableName);
				
				tablesToDrop.forEach(tableName -> prdDesignQueryDao.dropTable(tableName));
			}
			exceptionCode.setOtherInfo(recordCount);
			return exceptionCode;
		}
	private ExceptionCode parseFromStringWithActualTableName(HashMap<String,VcConfigMainTreeVb> tableDetailsHM, String fromString, String hashArray[], String hashValueArray[]) {
		ExceptionCode exceptionCode = new ExceptionCode();
		List<String> tablesToDrop = new ArrayList<String>();
		try {
			
			Map<String, String> tableIdMapWithReplacePattern = new HashMap<String, String>();
			tableIdMapWithReplacePattern = identifyDynamicTableId(fromString, "F");
			if(tableIdMapWithReplacePattern.size()>0) {
				exceptionCode = findAndReplaceFileToDynamicTableInFromString(tableDetailsHM, fromString, tableIdMapWithReplacePattern);
				tablesToDrop.addAll((List<String>) exceptionCode.getOtherInfo());
				if(exceptionCode.getErrorCode()!=Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setOtherInfo(tablesToDrop);
					return exceptionCode;
				} else {
					fromString = (String) exceptionCode.getResponse();
				}
			}
			
			tableIdMapWithReplacePattern = identifyDynamicTableId(fromString, "DB");
			if(tableIdMapWithReplacePattern.size()>0) {
				exceptionCode = findAndReplaceCreatedTempTableInFromString(tableDetailsHM, fromString, tableIdMapWithReplacePattern);
				tablesToDrop.addAll((List<String>) exceptionCode.getOtherInfo());
				if(exceptionCode.getErrorCode()!=Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setOtherInfo(tablesToDrop);
					return exceptionCode;
				} else {
					fromString = (String) exceptionCode.getResponse();
				}
			}
			
			tableIdMapWithReplacePattern = identifyDynamicTableId(fromString, "MQ");
			if(tableIdMapWithReplacePattern.size()>0) {
				exceptionCode = findAndReplaceCreatedTempTableInFromStringForManualQuery(tableDetailsHM, fromString, tableIdMapWithReplacePattern, hashArray, hashValueArray);
				tablesToDrop.addAll((List<String>) exceptionCode.getOtherInfo());
				if(exceptionCode.getErrorCode()!=Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setOtherInfo(tablesToDrop);
					return exceptionCode;
				} else {
					fromString = (String) exceptionCode.getResponse();
				}
			}
			
			exceptionCode.setResponse(fromString);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		exceptionCode.setOtherInfo(tablesToDrop);
		return exceptionCode;
	}
	private void parseQueryWithActualAliasName(VcForQueryReportVb vObj, List<String> uniqueTableIdArray, HashMap<String,VcConfigMainTreeVb> tableDetailsHM) {
		
		HashMap<String,String> replaceMap = new HashMap<String,String>();
		
		uniqueTableIdArray.forEach(tableId -> replaceMap.put("\\$\\{#TABLE_ALIAS_"+tableId+"#\\}", tableDetailsHM.get(tableId).getAliasName()));
		
		for (Map.Entry<String, String> entry : replaceMap.entrySet()) {
			vObj.setSelect(ValidationUtil.isValid(vObj.getSelect())?vObj.getSelect().replaceAll(entry.getKey(), entry.getValue()):"");
			vObj.setWhere(ValidationUtil.isValid(vObj.getWhere())?vObj.getWhere().replaceAll(entry.getKey(), entry.getValue()):"");
			vObj.setGroupBy(ValidationUtil.isValid(vObj.getGroupBy())?vObj.getGroupBy().replaceAll(entry.getKey(), entry.getValue()):"");
			vObj.setOrderBy(ValidationUtil.isValid(vObj.getOrderBy())?vObj.getOrderBy().replaceAll(entry.getKey(), entry.getValue()):"");
		}
	}
	@SuppressWarnings("rawtypes")
	public ExceptionCode returnJoinCondition(VcForQueryReportVb vObj, List<String> uniqueTableIdArray, Integer joinType, ArrayList getDataAL) {
		ExceptionCode exceptionCode = new ExceptionCode();
		prdDesignQueryDao.setServiceDefaults();
		try {
			List<Integer> intTblIdList = uniqueTableIdArray.stream().mapToInt(e -> Integer.parseInt(e)).boxed().collect(Collectors.toList());
			Collections.sort(intTblIdList);
			uniqueTableIdArray = intTblIdList.stream().map(v -> String.valueOf(v)).collect(Collectors.toList());
			//exceptionCode.setResponse(DynamicJoinNew.formDynamicJoinString(vObj.getCatalogId(), joinType, uniqueTableIdArray, getDataAL, vObj.getBaseTableId()));
			/*HashMap<String, Object> joinStr = DynamicJoinNew.formDynamicJoinString(vObj.getCatalogId(), joinType, uniqueTableIdArray, getDataAL, vObj.getBaseTableId());
			if(joinStr.isEmpty() || (joinStr.size()>0 && joinStr.containsKey("ERROR") && ValidationUtil.isValid(joinStr.get("ERROR").toString()))) {
				exceptionCode = CommonUtils.getResultObject(prdDesignQueryDao.getServiceName(), Constants.WE_HAVE_ERROR_DESCRIPTION, "", "Exception in getting dynamic join string "+ joinStr.get("ERROR").toString());
                return exceptionCode;
			}
			exceptionCode.setResponse(joinStr);*/
			exceptionCode.setResponse(DynamicJoinNew.formDynamicJoinString(vObj.getCatalogId(), joinType, uniqueTableIdArray, getDataAL, vObj.getBaseTableId()));
			
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			return exceptionCode;
		} catch (Exception e) {
			return CommonUtils.getResultObject(prdDesignQueryDao.getServiceName(), Constants.WE_HAVE_ERROR_DESCRIPTION, "", ValidationUtil.isValid(e.getMessage())?e.getMessage():"Exception in getting dynamic join string. Unknown reason");
		}
	}
	public String generateDynamicDate(String dynamicDate, Integer dynamicOperator,String dateFormat,String javaFormat) {
		SimpleDateFormat df = new SimpleDateFormat(javaFormat);
		Calendar cal = Calendar.getInstance();
		//System.out.println(df.format(cal.getTime()));

		switch (dynamicDate.toLowerCase()) {
		case ("d"): {
			cal.add(Calendar.DATE, dynamicOperator);
			break;
		}
		case ("m"): {
			cal.add(Calendar.MONTH, dynamicOperator);
			break;
		}
		case ("y"): {
			cal.add(Calendar.YEAR, dynamicOperator);
			break;
		  }
		}
		return df.format(cal.getTime());
	}
	public String getInOperatorValues(String value, String datatype, String dateConversionSyntax) {
		value = value.toUpperCase(); //To avoid enable insensitivity - DD
		String[] valueArray = value.split(",");
		StringBuffer invalues = new StringBuffer("(");
		for (int i = 0; i < valueArray.length; i++) {
			if (datatype.equalsIgnoreCase("d")) {
//				invalues.append("TO_DATE('" + valueArray[i].trim() + "' ,'" + format + "'), ");
				invalues.append(dateConversionSyntax.replaceAll("#VALUE#", "'"+valueArray[i].trim()+"'") + ", ");
			} else {
				invalues.append(valueArray[i] + ", ");
			}

		}
		return invalues.substring(0, invalues.length() - 2) + ")";
	}
	private ExceptionCode generateTableWithStaggingTableLog(int attemptIndex) {
		ExceptionCode exceptionCode = new ExceptionCode();
		String tableName = prdDesignQueryDao.createRandomTableName();
		try {
			if(attemptIndex<20) {
				int result = prdDesignQueryDao.insertRecordIntoStaggingTableLog(tableName);
				if(result == Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setResponse(tableName);
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					return exceptionCode;
				} else {
					return generateTableWithStaggingTableLog(++attemptIndex);
				}
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				return exceptionCode;
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			return exceptionCode;
		}
	}
	public ExceptionCode formTableScriptWithAliasName(VcForQueryReportFieldsWrapperVb mainWrapperVb, HashMap<String,VcConfigMainTreeVb> tableDetailsHM, String targetTableName, String executionSql) {
		String level = "Forming table creation scripts";
		ExceptionCode exceptionCode = new ExceptionCode();
		StringBuffer createStr = new StringBuffer("CREATE TABLE "+targetTableName+" ( ");
		StringBuffer insertStr = new StringBuffer("INSERT INTO "+targetTableName+" ( ");
		StringBuffer selectStrForDirectInsert = new StringBuffer("SELECT ");
		final String COMMA = ",";
		final String SPACE = " ";
		
//		final String CHAR_STRING = " CHAR"; Commented bcz of fixed length - DD
		
		
		
		
		final String NUMBER_MAX_LENGTH = "38";
		
		String DECIMAL_MAX_LENGTH = "38,10";
		final String CHAR_MAX_LENGTH = "2000";
		final String openBraket = "(";
		final String closeBraket = ")";
		String NUMBER_STRING = "";
		String DATE_STRING = "";
		String VARCHAR_MAX_LENGTH = "";
		String BYTE_STRING = "";
		String VARCHAR_STRING = "";
		String CHAR_STRING = "";
		String DECIMAL_STRING = "";
		if("ORACLE".equalsIgnoreCase(databaseType)) {
			NUMBER_STRING = " NUMBER";
			DATE_STRING = " DATE ";
			BYTE_STRING = " BYTE";
			VARCHAR_MAX_LENGTH = "4000";
			VARCHAR_STRING = " VARCHAR2";
			DECIMAL_STRING = " NUMBER";
			CHAR_STRING = " VARCHAR2";
		} else if ("MSSQL".equalsIgnoreCase(databaseType)) {
			NUMBER_STRING = " NUMERIC";
			CHAR_STRING = " VARCHAR";
			DECIMAL_STRING = " NUMERIC";
			VARCHAR_STRING = " VARCHAR";
			DATE_STRING = " DATETIME2 ";
			VARCHAR_MAX_LENGTH = "8000";
			DECIMAL_MAX_LENGTH = "38,5";
		}
			
		try {
			int countIndex = 1;
			for(VcForQueryReportFieldsVb reportFieldVb : mainWrapperVb.getReportFields()) {
				
				if("Y".equalsIgnoreCase(reportFieldVb.getDisplayFlag())) {
					VcConfigMainTreeVb treeVb = tableDetailsHM.get(reportFieldVb.getTabelId());
					VcConfigMainColumnsVb columnVb = treeVb.getChildren().stream().filter(columnsVb -> reportFieldVb.getColId().equalsIgnoreCase(columnsVb.getColId())).findFirst().get();
					String length = columnVb.getColLength();
					createStr.append(reportFieldVb.getAlias()+SPACE);
					if("C".equalsIgnoreCase(columnVb.getColDisplayType())) {
						createStr.append(NUMBER_STRING+openBraket+(ValidationUtil.isValid(length)?length:NUMBER_MAX_LENGTH)+closeBraket);
					} else if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
						createStr.append(DATE_STRING);
					} else if("N".equalsIgnoreCase(columnVb.getColDisplayType())) {
						createStr.append(DECIMAL_STRING+openBraket+(ValidationUtil.isValid(length)?length:DECIMAL_MAX_LENGTH)+closeBraket);
					} else if("T".equalsIgnoreCase(columnVb.getColDisplayType())) {
						createStr.append(CHAR_STRING+openBraket+(ValidationUtil.isValid(length)?length:CHAR_MAX_LENGTH)+SPACE+BYTE_STRING+closeBraket);
					} else if("Y".equalsIgnoreCase(columnVb.getColDisplayType())) {
						createStr.append(VARCHAR_STRING+openBraket+(ValidationUtil.isValid(length)?length:VARCHAR_MAX_LENGTH)+SPACE+BYTE_STRING+closeBraket);
					} else {
						throw new RuntimeCustomException("No proper data-type maintained for the column ["+columnVb.getAliasName()+"] of table ["+treeVb.getAliasName()+"] from catalog ["+treeVb.getCatalogId()+"]");
					}
					if("ORACLE".equalsIgnoreCase(databaseType)) {
						if("T".equalsIgnoreCase(columnVb.getColType())) {
						if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
							selectStrForDirectInsert.append("TO_DATE(" + reportFieldVb.getAlias() + ", '"
									+ columnVb.getFormatTypeDesc() + "')" + SPACE + reportFieldVb.getAlias());
						} else {
							selectStrForDirectInsert.append(reportFieldVb.getAlias());
						}
					} else {
						/*if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
							selectStrForDirectInsert.append("TO_DATE("+openBraket+columnVb.getExperssionText()+closeBraket+", '"+columnVb.getFormatTypeDesc()+"')"+SPACE+reportFieldVb.getAlias());
						} else {
							selectStrForDirectInsert.append(openBraket + columnVb.getExperssionText() + closeBraket + SPACE + reportFieldVb.getAlias());
						}*/
						if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
							selectStrForDirectInsert.append("TO_DATE(" + reportFieldVb.getAlias() + ", '"
									+ columnVb.getFormatTypeDesc() + "')" + SPACE + reportFieldVb.getAlias());
						} else {
							selectStrForDirectInsert.append(reportFieldVb.getAlias());
						}
					}
					} else if ("MSSQL".equalsIgnoreCase(databaseType)) {
						if("T".equalsIgnoreCase(columnVb.getColType())) {
							if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
		//							selectStrForDirectInsert.append("CONVERT(date, "+reportFieldVb.getAlias()+", '"+columnVb.getFormatTypeDesc()+"')"+SPACE+reportFieldVb.getAlias());
								selectStrForDirectInsert.append(columnVb.getDateConversionSyntax().replaceAll("#VALUE#", reportFieldVb.getAlias())+SPACE+reportFieldVb.getAlias());
							} else {
								selectStrForDirectInsert.append(reportFieldVb.getAlias());
							}
					} else {
						/*if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
							selectStrForDirectInsert.append("TO_DATE("+openBraket+columnVb.getExperssionText()+closeBraket+", '"+columnVb.getFormatTypeDesc()+"')"+SPACE+reportFieldVb.getAlias());
						} else {
							selectStrForDirectInsert.append(openBraket + columnVb.getExperssionText() + closeBraket + SPACE + reportFieldVb.getAlias());
						}*/
						if("D".equalsIgnoreCase(columnVb.getColDisplayType())) {
//							selectStrForDirectInsert.append("CONVERT(date, "+reportFieldVb.getAlias()+", '"+columnVb.getFormatTypeDesc()+"')"+SPACE+reportFieldVb.getAlias());
							selectStrForDirectInsert.append(columnVb.getDateConversionSyntax().replaceAll("#VALUE#", reportFieldVb.getAlias())+SPACE+reportFieldVb.getAlias());
						} else {
							selectStrForDirectInsert.append(reportFieldVb.getAlias());
						}
					}

					}
					
					insertStr.append(reportFieldVb.getAlias());
					
					createStr.append(COMMA+SPACE);
					selectStrForDirectInsert.append(COMMA+SPACE);
					insertStr.append(COMMA+SPACE);
				}
				
				if(countIndex == mainWrapperVb.getReportFields().size()) {
					createStr = new StringBuffer(createStr.substring(0, createStr.lastIndexOf(",")));
					createStr.append(closeBraket);
					selectStrForDirectInsert = new StringBuffer(selectStrForDirectInsert.substring(0, selectStrForDirectInsert.lastIndexOf(",")));
					selectStrForDirectInsert.append(SPACE+"FROM"+SPACE+openBraket+executionSql+closeBraket);
					insertStr = new StringBuffer(insertStr.substring(0, insertStr.lastIndexOf(",")));
					insertStr.append(closeBraket);
				} 
				countIndex++;
			}
			
			Map<String, String> returnMap = new HashMap<String, String>(); 
			returnMap.put("createString", String.valueOf(createStr));
			returnMap.put("selectStrForDirectInsert", String.valueOf(selectStrForDirectInsert));
			returnMap.put("insertColumnString", String.valueOf(insertStr));
			if("ORACLE".equalsIgnoreCase(databaseType))
				returnMap.put("insertStringWithDirectSelect", String.valueOf(insertStr+SPACE+selectStrForDirectInsert));
			else if("MSSQL".equalsIgnoreCase(databaseType))
				returnMap.put("insertStringWithDirectSelect", String.valueOf(insertStr+SPACE+selectStrForDirectInsert+ " TEMP"));

			exceptionCode.setResponse(returnMap);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("Exception during "+level+". Cause ["+e.getMessage()+"].");
		}
		exceptionCode.setOtherInfo(targetTableName);
		return exceptionCode;
	}
	private Map<String, String> identifyDynamicTableId(String fromString, String switchCase) {
//		switchCase = "F" for file
//		switchCase = "DB" for other database connection
//		switchCase = "MQ" for manual query
		Map<String, String> tableIdMap = new HashMap<String, String>();
		Pattern patternObj = Pattern.compile("\\{\\{"+switchCase+"_\\((.*?)\\)\\}\\}", Pattern.DOTALL);
		Matcher matchObj = patternObj.matcher(fromString);
		while(matchObj.find()) {
			tableIdMap.put(matchObj.group(1).substring(matchObj.group(1).lastIndexOf("_")+1, matchObj.group(1).length()), "\\{\\{"+switchCase+"_\\("+matchObj.group(1)+"\\)\\}\\}") ;
		}
		return tableIdMap;
	}
	private ExceptionCode findAndReplaceFileToDynamicTableInFromString(HashMap<String,VcConfigMainTreeVb> tableDetailsHM, String fromString, Map<String, String> tableIdMapWithReplacePattern) {
		ExceptionCode exceptionCode = new ExceptionCode();
		List<String> tablesToDrop = new ArrayList<String>();
		for(Map.Entry<String, String> entry : tableIdMapWithReplacePattern.entrySet()) {
			VcConfigMainTreeVb treeVb = tableDetailsHM.get(entry.getKey());
			
			String tempTableName = prdDesignQueryDao.createRandomTableName();
			tablesToDrop.add(tempTableName);
			
			String dynamicTableName = prdDesignQueryDao.fetchRecordFromConnectorFileUploadMapper(treeVb.getDatabaseConnectivityDetails(), treeVb.getTableName());
			
			exceptionCode = prdDesignQueryDao.createTempTableForFile(treeVb, dynamicTableName, tempTableName);
			
			if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			
			fromString = fromString.replaceAll(entry.getValue(), tempTableName);
		}
		exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		exceptionCode.setResponse(fromString);
		exceptionCode.setOtherInfo(tablesToDrop);
		return exceptionCode;
	}
	private ExceptionCode findAndReplaceCreatedTempTableInFromStringForManualQuery(
			HashMap<String, VcConfigMainTreeVb> tableDetailsHM, String fromString,
			Map<String, String> tableIdMapWithReplacePattern, String[] hashArray, String[] hashValueArray) {
		ExceptionCode exceptionCode = new ExceptionCode();
		List<String> tablesToDrop = new ArrayList<String>();
		for(Map.Entry<String, String> entry : tableIdMapWithReplacePattern.entrySet()) {
			
			VcConfigMainTreeVb treeVb = tableDetailsHM.get(entry.getKey());
			
			DCManualQueryVb mQueryVb = prdDesignQueryDao.fetchManualQueryDetailFromVcQueries(treeVb.getQueryId());
			if(mQueryVb == null) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("No Record found in VC_QUERIES for Query ID ["+treeVb.getQueryId()+"]");
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			
			String tempTableName = prdDesignQueryDao.createRandomTableName();
			tablesToDrop.add(tempTableName);
			
			String connectionScript = prdDesignQueryDao.fetchConnectionScriptFromVisionDynamicHashVariable(mQueryVb.getDatabaseConnectivityDetails());
			if(!ValidationUtil.isValid(connectionScript)) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			exceptionCode = prdDesignQueryDao.createTempTableWithConnectionScriptForManualQuery(mQueryVb, connectionScript, treeVb, tempTableName, hashArray, hashValueArray);
			tablesToDrop.addAll((List<String>) exceptionCode.getOtherInfo());
			if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			fromString = fromString.replaceAll(entry.getValue(), String.valueOf(exceptionCode.getResponse()));
			exceptionCode.setResponse(fromString);
		}
		exceptionCode.setOtherInfo(tablesToDrop);
		return exceptionCode;
	}
	private ExceptionCode findAndReplaceCreatedTempTableInFromString(HashMap<String,VcConfigMainTreeVb> tableDetailsHM, String fromString, Map<String, String> tableIdMapWithReplacePattern) {
		ExceptionCode exceptionCode = new ExceptionCode();
		List<String> tablesToDrop = new ArrayList<String>();
		for(Map.Entry<String, String> entry : tableIdMapWithReplacePattern.entrySet()) {
			
			VcConfigMainTreeVb treeVb = tableDetailsHM.get(entry.getKey());
			
			String tempTableName = prdDesignQueryDao.createRandomTableName();
			tablesToDrop.add(tempTableName);
			
			String connectionScript = prdDesignQueryDao.fetchConnectionScriptFromVisionDynamicHashVariable(treeVb.getDatabaseConnectivityDetails());
			if(!ValidationUtil.isValid(connectionScript)) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			
			exceptionCode = prdDesignQueryDao.createTempTableWithConnectionScript(connectionScript, treeVb, tempTableName);
			if(exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setOtherInfo(tablesToDrop);
				return exceptionCode;
			}
			fromString = fromString.replaceAll(entry.getValue(), tempTableName);
			exceptionCode.setResponse(fromString);
		}
		exceptionCode.setOtherInfo(tablesToDrop);
		return exceptionCode;
	}
	public Integer returnBaseTableId(String CatalogId) {
		try {
			Integer returnBaseTableId = prdDesignQueryDao.returnBaseTableId(CatalogId);
			return returnBaseTableId;
		} catch (Exception ex) {
			ex.printStackTrace();
			return null;
		}
	}
	public ExceptionCode saveReport(VcForQueryReportFieldsWrapperVb vObjMain,PrdQueryConfig prdQueryConfig){
		VcForQueryReportVb vcForQueryReportVb = vObjMain.getMainModel();
		vcForQueryReportVb.setReportFields(vObjMain.getReportFields());
		ExceptionCode exceptionCode = null;
		try{
			exceptionCode = prdDesignQueryDao.saveOrUpdate(vcForQueryReportVb,prdQueryConfig);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				prdQueryConfig.setNewRecord(vcForQueryReportVb.isNewRecord());
				exceptionCode = prdQueryConfigDao.saveQueryConfig(prdQueryConfig);
			}
			return exceptionCode;
		}catch(RuntimeCustomException rex){
			logger.error("Insert Exception " + rex.getCode().getErrorMsg());
			exceptionCode = rex.getCode();
			exceptionCode.setOtherInfo(vcForQueryReportVb);
			return exceptionCode;
		}
	}
	
	public ExceptionCode getReportDetailFromReportDefs(VcForQueryReportVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		VcForQueryReportFieldsWrapperVb wrapperVb = new VcForQueryReportFieldsWrapperVb();
		try {
			List<VcForQueryReportVb> reportDetailList = prdDesignQueryDao.getReportDetailListingFromReportDefs(vObject);
			if(ValidationUtil.isValidList(reportDetailList)) {
				VcForQueryReportVb reportMainVb = reportDetailList.get(0);
				wrapperVb.setMainModel(reportMainVb);
				
				List<String> hashVar = new ArrayList<String>();
				List<String> hashValueVar = new ArrayList<String>();
				if(ValidationUtil.isValid(reportMainVb.getHashVariableScript())) {
					Matcher regexMatcher = Pattern.compile("\\{(.*?):#(.*?)\\$@!(.*?)\\#}", Pattern.DOTALL).matcher(reportMainVb.getHashVariableScript());
					while (regexMatcher.find()) {
						hashVar.add(regexMatcher.group(1));
						hashValueVar.add(regexMatcher.group(3));
					}
				}
				
				if(ValidationUtil.isValidList(hashVar)) {
					String[] hashArr = new String[hashVar.size()];
					hashVar.toArray(hashArr);
					
					String[] hashValArr = new String[hashValueVar.size()];
					hashValueVar.toArray(hashValArr);
					
					wrapperVb.setHashArray(hashArr);
					wrapperVb.setHashValueArray(hashValArr);
				}
				List<VcForQueryReportFieldsVb> reportFieldsList = prdDesignQueryDao.getReportFieldsDetailFromReportFieldsForUser(vObject);
				if(reportFieldsList == null || reportFieldsList.size() == 0) {
					vObject.setMaker(Long.valueOf(prdDesignQueryDao.getMaker(vObject.getReportId())));
					reportFieldsList = prdDesignQueryDao.getReportFieldsDetailFromReportFields(vObject);
				}
				if (ValidationUtil.isValidList(reportFieldsList) && !"M".equalsIgnoreCase(vObject.getQueryType())) {
					wrapperVb.setReportFields(reportFieldsList);
				} else if ("M".equalsIgnoreCase(vObject.getQueryType())) {
					wrapperVb.setReportFields(new ArrayList<>());
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("No fields found for Report ID [" + vObject.getReportId() + "]");
				}
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("No records found for Report ID ["+vObject.getReportId()+"]");
			}
		} catch(Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		}
		exceptionCode.setResponse(wrapperVb);
		return exceptionCode;
	}
	public ExceptionCode deleteDesignQuery(PrdQueryConfig prdQueryConfig) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			VcForQueryReportVb vObject = new VcForQueryReportVb();
			prdDesignQueryDao.doDeleteReportByUserIdReportIdCatalogId(vObject);
			prdDesignQueryDao.doDeleteReportFieldsByUserIdReportIdCatalogId(vObject);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
		
	}
}