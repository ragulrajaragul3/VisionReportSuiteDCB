package com.vision.wb;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.vision.dao.AbstractDao;
import com.vision.dao.PrdSsbiTemplateConfigDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.CommonVb;
import com.vision.vb.PrdSsbiTemplateConfigVb;
@Controller
public class PrdSsbiTemplateConfigWb extends AbstractDynaWorkerBean<PrdSsbiTemplateConfigVb>{
	
	@Autowired 
	private PrdSsbiTemplateConfigDao prdTemplateConfigDao;
	
	@Override
	protected AbstractDao<PrdSsbiTemplateConfigVb> getScreenDao() {
		return prdTemplateConfigDao;
	}
	@Override
	protected void setAtNtValues(PrdSsbiTemplateConfigVb vObject) {
		//set AT NT Values here
	}
	@Override
	protected void setVerifReqDeleteType(PrdSsbiTemplateConfigVb vObject) {
		ArrayList<CommonVb> lCommVbList =(ArrayList<CommonVb>) getCommonDao().findVerificationRequiredAndStaticDelete("PRD_SSBI_FILTER_CONFIG");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}

	public ExceptionCode getAllTemplatesList(PrdSsbiTemplateConfigVb tempalteConfigVb) {
	    ExceptionCode exceptionCode = new ExceptionCode();
	    try {
	        List<PrdSsbiTemplateConfigVb> resultList = prdTemplateConfigDao.getAllTemplatesList(tempalteConfigVb);
	        if(resultList != null && !resultList.isEmpty()) {
	        	exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        	exceptionCode.setResponse(resultList);
	        } else {
	        	exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	        	exceptionCode.setErrorMsg("No Records Found");
	        }
	        exceptionCode.setOtherInfo(tempalteConfigVb);
	    } catch (Exception ex) {
	    	ex.printStackTrace();
	    	exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
	    }
	    return exceptionCode;
	}

	public ExceptionCode addTemplateConfig(PrdSsbiTemplateConfigVb templateConfigVb){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			if(prdTemplateConfigDao.getTemplateExistCount(templateConfigVb) > 0) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Template Already Exists");
				return exceptionCode;
			}
			int retVal = prdTemplateConfigDao.insertTemplateDetails(templateConfigVb);
			if(retVal == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Template Config Add Successful");
			}
			exceptionCode.setOtherInfo(templateConfigVb);
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in Save Template config.", ex);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode modifyTemplateConfig(PrdSsbiTemplateConfigVb templateConfigVb){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			if(prdTemplateConfigDao.getTemplateExistCount(templateConfigVb) < 0) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Attempt to modify a non-existent Template");
				return exceptionCode;
			}
			if(prdTemplateConfigDao.checkTempUsedinOtherDashboard(templateConfigVb.getTemplateId(),templateConfigVb.getDashboardId()) > 0) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Template cannot be modified as it is in use in another dashboard. Please contact the System Admin.");
				return exceptionCode;
			}
			int retVal = prdTemplateConfigDao.updateTemplateDetails(templateConfigVb);
			if(retVal == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Template Config Modify Successful");
			}
			exceptionCode.setOtherInfo(templateConfigVb);
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in Modify Template config.", ex);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode deleteTemplateConfig(PrdSsbiTemplateConfigVb templateConfigVb){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			if(prdTemplateConfigDao.getTemplateExistCount(templateConfigVb) < 0) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Attempt to delete a non-existent Template");
				return exceptionCode;
			}
			if(prdTemplateConfigDao.checkTempUsedinOtherDashboard(templateConfigVb.getTemplateId(),templateConfigVb.getDashboardId()) > 0) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Template cannot be deleted as it is in use in another dashboard. Please contact the System Admin.");
				return exceptionCode;
			}
			int retVal = prdTemplateConfigDao.deleteTemplateDetails(templateConfigVb);
			if(retVal == Constants.SUCCESSFUL_OPERATION) {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Template Config Delete Successful");
			}
			exceptionCode.setOtherInfo(templateConfigVb);
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in Modify Template config.", ex);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ex.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode generateTemplateId() {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String currentMaxTemplateId = prdTemplateConfigDao.getMaxTemplateId();
			if(ValidationUtil.isValid(currentMaxTemplateId)) {
				exceptionCode.setResponse("T"+String.format("%05d", Integer.parseInt(currentMaxTemplateId.substring(1)) + 1));
				exceptionCode.setErrorMsg("Success");
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Generating Template Id");
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode getTemplateDetails(PrdSsbiTemplateConfigVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<PrdSsbiTemplateConfigVb> templatesLst = prdTemplateConfigDao.getTemplateDetail(vObject);
			 if(templatesLst != null && !templatesLst.isEmpty()) {
				 PrdSsbiTemplateConfigVb templateConfigVb = templatesLst.get(0);
				 if(templateConfigVb == null) {
		        		exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		        		exceptionCode.setErrorMsg("Template Details not Found");
		        	} else {
		        		exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			        	exceptionCode.setResponse(templateConfigVb);
		        	}
			 }
		     exceptionCode.setOtherInfo(vObject);
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
}