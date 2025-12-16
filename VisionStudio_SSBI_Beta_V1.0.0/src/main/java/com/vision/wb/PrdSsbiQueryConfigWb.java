package com.vision.wb;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;

import com.vision.authentication.CustomContextHolder;
import com.vision.dao.AbstractDao;
import com.vision.dao.PrdSsbiQueryConfigDao;
import com.vision.dao.ReportsDao;
import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.DeepCopy;
import com.vision.util.ValidationUtil;
import com.vision.vb.CommonVb;
import com.vision.vb.NumSubTabVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.ReportsVb;
import com.vision.vb.ReviewResultVb;
import com.vision.vb.VcForQueryReportVb;

@Component
public class PrdSsbiQueryConfigWb extends AbstractDynaWorkerBean<PrdQueryConfig> {

	@Autowired
	private PrdSsbiQueryConfigDao prdQueryConfigDao;
	@Autowired
	PrdSsbiDesignQueryConfigWb prdDesignQueryConfigWb;
	
	@Autowired
	private ReportsDao reportsDao;
	
	public static Logger logger = LoggerFactory.getLogger(PrdSsbiQueryConfigWb.class);
	
	@Value("${app.databaseType}")
	 private String databaseType;

	public ArrayList getPageLoadValues() {
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try {
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8000);//App Id
			arrListLocal.add(collTemp);
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8009);//Data ref Type
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(1);//Status
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(7);//Record Indicator
			arrListLocal.add(collTemp);
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8013);//Design Type
			arrListLocal.add(collTemp);
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8014);//Query Method
			arrListLocal.add(collTemp);
			collTemp = prdQueryConfigDao.getHashVariablesLst();
			arrListLocal.add(collTemp);
			collTemp = getCommonDao().findVerificationRequiredAndStaticDelete("PRD_QUERY_CONFIG");
			arrListLocal.add(collTemp);
			return arrListLocal;
		} catch (Exception ex) {
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}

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
	public ExceptionCode validateQuery(PrdQueryConfig vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if("QUERY".equalsIgnoreCase(vObject.getDataRefType())) {
				boolean validSql = vObject.getQueryProc().trim().toUpperCase().startsWith("SELECT") || vObject.getQueryProc().trim().toUpperCase().startsWith("WITH");
				if(!validSql) {
					exceptionCode.setErrorMsg("The provided sql statement is not Valid select query");
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					return exceptionCode;
				} 
				exceptionCode = validateHashVariables(vObject.getQueryProc());
				if(exceptionCode.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
					return exceptionCode;
				}
				String query = (String) exceptionCode.getResponse();
				//String query = reportsDao.replacePromptVariables(vObject.getQueryProc(), promptsVb, false);
				exceptionCode = prdQueryConfigDao.checkValidQuery(query);
			} else {
				exceptionCode = prdQueryConfigDao.checkValidProcedure(vObject);
			}
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Query Validation Success");
			} else {
				exceptionCode.setErrorMsg("The provided sql statement is not Valid : "+exceptionCode.getErrorMsg());
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	@Override
	protected List<ReviewResultVb> transformToReviewResults(List<PrdQueryConfig> approvedCollection, List<PrdQueryConfig> pendingCollection) {
		ArrayList collTemp = getPageLoadValues();
		ResourceBundle rsb = CommonUtils.getResourceManger();
		if(pendingCollection != null)
			getScreenDao().fetchMakerVerifierNames(pendingCollection.get(0));
		if(approvedCollection != null)
			getScreenDao().fetchMakerVerifierNames(approvedCollection.get(0));
		ArrayList<ReviewResultVb> lResult = new ArrayList<ReviewResultVb>();

		ReviewResultVb lDataRefId = new ReviewResultVb(rsb.getString("dataRefId"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDataRefId(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDataRefId(),(!pendingCollection.get(0).getDataRefId().equals(approvedCollection.get(0).getDataRefId())));
		lResult.add(lDataRefId);

		ReviewResultVb lDescription = new ReviewResultVb(rsb.getString("description"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDescription(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDescription(),(!pendingCollection.get(0).getDescription().equals(approvedCollection.get(0).getDescription())));
		lResult.add(lDescription);

		ReviewResultVb lQuery = new ReviewResultVb(rsb.getString("query"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getQueryProc(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getQueryProc(),(!pendingCollection.get(0).getQueryProc().equals(approvedCollection.get(0).getQueryProc())));
		lResult.add(lQuery);

		ReviewResultVb lDataRefType = new ReviewResultVb(rsb.getString("dataRefType"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDataRefTypeDesc(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDataRefTypeDesc(),(!pendingCollection.get(0).getDataRefType().equals(approvedCollection.get(0).getDataRefType())));
		lResult.add(lDataRefType);

		ReviewResultVb lVariableStatus = new ReviewResultVb(rsb.getString("status"),(pendingCollection == null || pendingCollection.isEmpty())?"":getNtDescription((List<NumSubTabVb>) collTemp.get(2), pendingCollection.get(0).getDbStatus()),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDbStatus() == -1?"":getNtDescription((List<NumSubTabVb>) collTemp.get(2), approvedCollection.get(0).getDbStatus()), !(approvedCollection.get(0).getDbStatus() == pendingCollection.get(0).getDbStatus()));
		lResult.add(lVariableStatus);
		ReviewResultVb lRecordIndicator = new ReviewResultVb(rsb.getString("recordIndicator"),(pendingCollection == null || pendingCollection.isEmpty())?"":getNtDescription((List<NumSubTabVb>) collTemp.get(3), pendingCollection.get(0).getRecordIndicator()),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getRecordIndicator() == -1?"":getNtDescription((List<NumSubTabVb>) collTemp.get(3), approvedCollection.get(0).getRecordIndicator()), !(approvedCollection.get(0).getRecordIndicator() == pendingCollection.get(0).getRecordIndicator()));
		lResult.add(lRecordIndicator);
		ReviewResultVb lMaker = new ReviewResultVb(rsb.getString("maker"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getMaker() == 0?"":pendingCollection.get(0).getMakerName(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getMaker() == 0?"":approvedCollection.get(0).getMakerName(), !(approvedCollection.get(0).getMaker() == pendingCollection.get(0).getMaker()));
		lResult.add(lMaker);
		ReviewResultVb lVerifier = new ReviewResultVb(rsb.getString("verifier"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getVerifier() == 0?"":pendingCollection.get(0).getVerifierName(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getVerifier() == 0?"":approvedCollection.get(0).getVerifierName(), !(approvedCollection.get(0).getVerifier() == pendingCollection.get(0).getVerifier()));
		lResult.add(lVerifier);
		ReviewResultVb lDateLastModified = new ReviewResultVb(rsb.getString("dateLastModified"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDateLastModified(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDateLastModified(), !(approvedCollection.get(0).getDateLastModified().equals(pendingCollection.get(0).getDateLastModified())));
		lResult.add(lDateLastModified);
		ReviewResultVb lDateCreation = new ReviewResultVb(rsb.getString("dateCreation"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDateCreation(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDateCreation(), !(approvedCollection.get(0).getDateCreation().equals(pendingCollection.get(0).getDateCreation())));
		lResult.add(lDateCreation);
		return lResult; 
				

	}
	public ExceptionCode doValidate(PrdQueryConfig vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		String operation = vObject.getActionType();
		String srtRestrion = getCommonDao().getRestrictionsByUsers("40", operation);
		if(!"Y".equalsIgnoreCase(srtRestrion)) {
			exceptionCode = new ExceptionCode();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(operation +" "+Constants.userRestrictionMsg);
			return exceptionCode;
		}
		return exceptionCode;
	}
	public ExceptionCode getQueryResults(PrdQueryConfig vObject){
		int intStatus = 1;
		setVerifReqDeleteType(vObject);
		List<PrdQueryConfig> collTemp = getScreenDao().getQueryResults(vObject,intStatus);
		if (collTemp.size() == 0){
			intStatus = 0;
			collTemp = getScreenDao().getQueryResults(vObject,intStatus);
		}
		if(collTemp.size() == 0){
			ExceptionCode exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 16, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}else{
			doSetDesctiptionsAfterQuery(collTemp);
			doSetDesctiptionsAfterQuery(vObject);
			ExceptionCode exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 1, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			if("D".equalsIgnoreCase(vObject.getDesignType())) {
				VcForQueryReportVb vObjectMain = new VcForQueryReportVb();
				vObjectMain.setCatalogId(vObject.getCatalogId());
				vObjectMain.setMaker(vObject.getMaker());
				vObjectMain.setReportId(vObject.getDataRefId());
				exceptionCode = prdDesignQueryConfigWb.getReportDetailFromReportDefs(vObjectMain);
				if(exceptionCode.getErrorCode() ==  Constants.SUCCESSFUL_OPERATION)
					exceptionCode.setRequest(exceptionCode.getResponse());
			}
			exceptionCode.setResponse(collTemp);
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}
	}
	public ExceptionCode validateHashVariables(String sql) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<?> hashVarLst = prdQueryConfigDao.getHashVariablesLst();
			if (hashVarLst != null && !hashVarLst.isEmpty()) {
				for (Object obj : hashVarLst) {
					@SuppressWarnings("unchecked")
					LinkedHashMap<String, String> resultData = (LinkedHashMap<String, String>) obj;
					String hashVariable = resultData.get("VARIABLE");
					sql = sql.replaceAll(hashVariable, "''");
				}
			}
			if(sql.contains("#")) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Invalid Hash Variable Found");
				return exceptionCode;
			}
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setResponse(sql);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode modifyRecord(PrdQueryConfig vObject){
		ExceptionCode exceptionCode  = new ExceptionCode();
		DeepCopy<PrdQueryConfig> deepCopy = new DeepCopy<PrdQueryConfig>();
		PrdQueryConfig clonedObject = null;
		try{
			setAtNtValues(vObject);
			setVerifReqDeleteType(vObject);
			clonedObject = deepCopy.copy(vObject);
			doFormateData(vObject);
			exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			int intCurrentUserId = CustomContextHolder.getContext().getVisionId();
			if(vObject.getMaker() != intCurrentUserId) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Unable to Modify this record , as it was created by another user");
				return exceptionCode;
			}
			if(!vObject.isVerificationRequired()){
				exceptionCode = getScreenDao().doUpdateApprRecord(vObject);
			}else{
				exceptionCode = getScreenDao().doUpdateRecord(vObject);
			}
			getScreenDao().fetchMakerVerifierNames(vObject);
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}catch(RuntimeCustomException rex){
			logger.error("Modify Exception " + rex.getCode().getErrorMsg());
			logger.error( ((vObject==null)? "vObject is Null":vObject.toString()));
			exceptionCode = rex.getCode();
			exceptionCode.setOtherInfo(clonedObject);
			return exceptionCode;
		}
	}
	public ExceptionCode bulkReject(List<PrdQueryConfig> vObjects,PrdQueryConfig queryPopObj){
		ExceptionCode exceptionCode  = new ExceptionCode();
		DeepCopy<PrdQueryConfig> deepCopy = new DeepCopy<PrdQueryConfig>();
		List<PrdQueryConfig> clonedObjects = null;
		try{
			exceptionCode = doValidate(vObjects.get(0));
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			int intCurrentUserId = CustomContextHolder.getContext().getVisionId();
			if(queryPopObj.getMaker() != intCurrentUserId) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Unable to Reject this record , as it was created by another user");
				return exceptionCode;
			}
			setVerifReqDeleteType(queryPopObj);
			clonedObjects = deepCopy.copyCollection(vObjects);
			exceptionCode =  getScreenDao().doBulkReject(vObjects);
			ArrayList<PrdQueryConfig> tmpResult = (ArrayList<PrdQueryConfig>) getScreenDao().getQueryResults(queryPopObj,1);
			exceptionCode.setResponse(tmpResult);
			exceptionCode.setOtherInfo(queryPopObj);
			return exceptionCode;
		}catch(RuntimeCustomException rex){
			logger.error("Bulk Reject Exception " + rex.getCode().getErrorMsg());
			exceptionCode = rex.getCode();
			exceptionCode.setOtherInfo(queryPopObj);
			exceptionCode.setResponse(clonedObjects);
			return exceptionCode;
		}
	}
	public ExceptionCode deleteRecord(PrdQueryConfig vObject){
		ExceptionCode exceptionCode  = null;
		DeepCopy<PrdQueryConfig> deepCopy = new DeepCopy<PrdQueryConfig>();
		PrdQueryConfig clonedObject = null;
		try{
			setAtNtValues(vObject);
			setVerifReqDeleteType(vObject);
			clonedObject = deepCopy.copy(vObject);
			doFormateData(vObject);
			exceptionCode = doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				return exceptionCode;
			}
			int intCurrentUserId = CustomContextHolder.getContext().getVisionId();
			if(vObject.getMaker() != intCurrentUserId) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Unable to Delete this record , as it was created by another user");
				return exceptionCode;
			}
			if(!vObject.isVerificationRequired()){
				exceptionCode = getScreenDao().doDeleteApprRecord(vObject);
			}else{
				exceptionCode = getScreenDao().doDeleteRecord(vObject);
			}
			getScreenDao().fetchMakerVerifierNames(vObject);
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}catch(RuntimeCustomException rex){
			logger.error("Delete Exception " + rex.getCode().getErrorMsg());
			logger.error( ((vObject==null)? "vObject is Null":vObject.toString()));
			exceptionCode = rex.getCode();
			exceptionCode.setOtherInfo(clonedObject);
			return exceptionCode;
		}
	}
}