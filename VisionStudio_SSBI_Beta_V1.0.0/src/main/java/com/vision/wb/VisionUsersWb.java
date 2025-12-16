package com.vision.wb;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.vision.dao.AbstractDao;
import com.vision.dao.CommonDao;
import com.vision.dao.NumSubTabDao;
import com.vision.dao.VisionUsersDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.CommonVb;
import com.vision.vb.VisionUsersVb;
@Component
public class VisionUsersWb extends AbstractWorkerBean<VisionUsersVb>{

	@Autowired
	private VisionUsersDao visionUsersDao;
	@Autowired
	private NumSubTabDao numSubTabDao;
	@Autowired
	private CommonDao commonDao;
	
	public static Logger logger = LoggerFactory.getLogger(VisionUsersWb.class);
	
	public ArrayList getPageLoadValues(){
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try{
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(1);
			arrListLocal.add(collTemp);
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(7);
			arrListLocal.add(collTemp);
			String value = commonDao.findVisionVariableValue("EMAIL_DOMAIN");
			if(!ValidationUtil.isValid(value)){
				value = "@sunoida.com";
			}else{
				if(value.indexOf('@') < 0){
					value = "@"+value;
				}
			}
			arrListLocal.add(value);
			collTemp = commonDao.findVerificationRequiredAndStaticDelete("VISION_USERS");
			arrListLocal.add(collTemp);
			return arrListLocal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}
	public ExceptionCode getQueryResults(VisionUsersVb vObject){
		int intStatus = 1;
		VisionUsersVb visionUsersVb = new VisionUsersVb();
		ExceptionCode exceptionCode = new ExceptionCode();
		setVerifReqDeleteType(vObject);
		Boolean pendFlag = true;
		List<VisionUsersVb> collTemp = visionUsersDao.getQueryResults(vObject,intStatus);
		if (collTemp.size() == 0){
			intStatus = 0;
			collTemp = visionUsersDao.getQueryResults(vObject,intStatus);
			pendFlag = false;
		}
		if(collTemp.size() == 0){
			exceptionCode = CommonUtils.getResultObject(visionUsersDao.getServiceDesc(), 16, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("No records found");
			return exceptionCode;
		}else{
			visionUsersVb = ((ArrayList<VisionUsersVb>)collTemp).get(0);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setResponse(visionUsersVb);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setErrorMsg("Successful operation");
			return exceptionCode;
		}
	}
	@Override
	protected void setVerifReqDeleteType(VisionUsersVb vObject) {
		ArrayList<CommonVb> lCommVbList =(ArrayList<CommonVb>) commonDao.findVerificationRequiredAndStaticDelete("VISION_USERS");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}

	@Override
	protected AbstractDao<VisionUsersVb> getScreenDao() {
		return visionUsersDao;
	}

	@Override
	protected void setAtNtValues(VisionUsersVb vObject) {
		// TODO Auto-generated method stub
		
	}
	public ExceptionCode unlockUser(VisionUsersVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			int retVal = visionUsersDao.doUnlockUserAppr(vObject);
			if(retVal == Constants.SUCCESSFUL_OPERATION){
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("User Unlocked Successfully");
				exceptionCode.setErrorSevr("S");
			}else{
				exceptionCode.setOtherInfo(vObject);
				exceptionCode.setErrorMsg("User is not unlocked");
				exceptionCode.setErrorSevr("F");
			}
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}catch(Exception e){
			e.printStackTrace();
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorSevr("F");
			return exceptionCode;
		}
	}
	public ExceptionCode uploadFile(MultipartFile file,String visionId) throws IOException{
		ExceptionCode exceptionCode = new ExceptionCode();
    	InputStream in = null;
		ByteArrayOutputStream out =null;
		OutputStream outputStream = null;
		try{
			String fileName = visionId+".png";
			String filePath = commonDao.findVisionVariableValue("RA_IMAGE_PATH");
			//String filePath = "E:\\RA_Image\\";
			if(!ValidationUtil.isValid(filePath)) {
				logger.error("Image Folder path not configured!!!");
				filePath = System.getProperty("java.io.tmpdir"); 
			}
			in = (InputStream) file.getInputStream();
		    out = new ByteArrayOutputStream();  
		    long currentTime = System.currentTimeMillis();
		    File lfile = new File(filePath+File.separator+fileName);
		    if(lfile.exists()) {
		    	lfile.delete();
		    }
		    outputStream = new FileOutputStream(filePath+File.separator+fileName); 
		    int length = (int) file.getOriginalFilename().length();  
		    int bufferSize = 1024;  
		    byte[] buffer = new byte[bufferSize];  
		    while ((length = in.read(buffer)) != -1) {  
		        out.write(buffer, 0, length);
		    }
		    out.writeTo(outputStream);
		    outputStream.flush();
		    outputStream.close();
		    out.flush();
		    out.close();
		    in.close();
		    exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		    return exceptionCode;
		}catch(Exception ex){
			logger.error("witeTofile Errror : "+ex.getMessage());
			 outputStream.flush();
		    out.flush();
		    out.close();
		    in.close();			
		    exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		    return exceptionCode;
		}
	}
	public ExceptionCode downloadFile(String downloadFileName) throws IOException{
		ExceptionCode exceptionCode = new ExceptionCode();
		ByteArrayOutputStream out =null;
		OutputStream outputStream = null;
		try {
			String filePath = commonDao.findVisionVariableValue("RA_IMAGE_PATH");
			String tmpFilePath = System.getProperty("java.io.tmpdir"); 
		    File my_file = new File(filePath+File.separator+downloadFileName);
		    out = new ByteArrayOutputStream();
	        FileInputStream in = new FileInputStream(my_file);
	        out = new ByteArrayOutputStream();  
		    File lfile = new File(tmpFilePath+File.separator+downloadFileName);
		    if(lfile.exists()) {
		    	lfile.delete();
		    }
		    outputStream = new FileOutputStream(tmpFilePath+File.separator+downloadFileName);
		    int length = (int) downloadFileName.length();  
		    int bufferSize = 1024;  
		    byte[] buffer = new byte[bufferSize];  
		    while ((length = in.read(buffer)) != -1) {  
		        out.write(buffer, 0, length);
		    }
		    out.writeTo(outputStream);
		    outputStream.flush();
		    outputStream.close();
		    out.flush();
		    out.close();
		    in.close();
	        
	        exceptionCode.setResponse(tmpFilePath);
	        exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
	        exceptionCode.setErrorMsg("File Downloaded");
		    return exceptionCode;
		}catch(Exception ex){
			logger.error("Download Errror : "+ex.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		    return exceptionCode;
		}
	}
	/*public ExceptionCode passwordChange(VisionUsersVb vObject){
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			int retVal = visionUsersDao.doUserPasswordChange(vObject);
			if(retVal == Constants.SUCCESSFUL_OPERATION){
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				exceptionCode.setErrorMsg("Password Changes Successfully");
				exceptionCode.setErrorSevr("S");
			}else{
				exceptionCode.setOtherInfo(vObject);
				exceptionCode.setErrorMsg("Failed to change User Password");
				exceptionCode.setErrorSevr("F");
			}
			exceptionCode.setOtherInfo(vObject);
			return exceptionCode;
		}catch(Exception e){
			e.printStackTrace();
			exceptionCode.setErrorMsg(e.getMessage());
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorSevr("F");
			return exceptionCode;
		}
	}*/
}
