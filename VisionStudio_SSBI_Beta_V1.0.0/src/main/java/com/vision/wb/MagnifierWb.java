package com.vision.wb;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.vision.dao.AbstractDao;
import com.vision.dao.MagnifierDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.Constants;
import com.vision.vb.MagnifierResultVb;

@Component
public class MagnifierWb extends AbstractWorkerBean<MagnifierResultVb>{
	@Autowired
	private MagnifierDao magnifierDao;
	
	@Override
	protected AbstractDao<MagnifierResultVb> getScreenDao() {
		return magnifierDao;
	}
	@Override 
	protected void setAtNtValues(MagnifierResultVb object) {
	}

	@Override
	protected void setVerifReqDeleteType(MagnifierResultVb object) {
	}
	
	public ExceptionCode getMagnifierResult(MagnifierResultVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = magnifierDao.getQueryPopupMagnifierResults(vObject);
			exceptionCode.setOtherInfo(vObject);
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;

	}
}