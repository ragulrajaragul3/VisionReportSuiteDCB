package com.vision.wb;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.vision.dao.AbstractDao;
import com.vision.dao.BurstFlagDao;
import com.vision.dao.CommonDao;
import com.vision.dao.NumSubTabDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.AlphaSubTabVb;
import com.vision.vb.BurstFlagVb;
import com.vision.vb.CommonVb;
import com.vision.vb.RaProfileVb;
import com.vision.vb.ReviewResultVb;
@Component
public class BurstFlagWb extends AbstractDynaWorkerBean<BurstFlagVb>{
	@Autowired
	BurstFlagDao burstFlagDao;
	@Autowired
	CommonDao commonDao;
	@Autowired
	NumSubTabDao numSubTabDao; 

	public static Logger logger = LoggerFactory.getLogger(BurstFlagWb.class);
	
	public ArrayList getPageLoadValues(){
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try{
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(1);
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(7);
			arrListLocal.add(collTemp);
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(1203);
			arrListLocal.add(collTemp);
			ArrayList<AlphaSubTabVb> burstReportIdLst = (ArrayList<AlphaSubTabVb>)burstFlagDao.getBurstReportIdLst();
			ArrayList burstIdLst = new ArrayList();
			for(AlphaSubTabVb vObject : burstReportIdLst) {
				ArrayList burstList = (ArrayList<AlphaSubTabVb>)burstFlagDao.getBurstIdLst(vObject.getAlphaSubTab());
				vObject.setChildren(burstList);
				burstIdLst.add(vObject);
			}
			arrListLocal.add(burstIdLst);
			ArrayList<AlphaSubTabVb> masterReportIdLst = (ArrayList<AlphaSubTabVb>)burstFlagDao.getMasterReportIdLst();
			arrListLocal.add(masterReportIdLst);
			collTemp = numSubTabDao.findActiveNumSubTabsByNumTab(63);//Schedule Email Status
			arrListLocal.add(collTemp);
			collTemp = commonDao.findVerificationRequiredAndStaticDelete("RS_BURST_ID");
			arrListLocal.add(collTemp);
			return arrListLocal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}

	@Override
	protected AbstractDao<BurstFlagVb> getScreenDao() {
		return burstFlagDao;
	}

	@Override
	protected void setAtNtValues(BurstFlagVb vObject) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected void setVerifReqDeleteType(BurstFlagVb vObject) {
		ArrayList<CommonVb> lCommVbList =(ArrayList<CommonVb>) commonDao.findVerificationRequiredAndStaticDelete("RS_BURST_ID");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}
	public ExceptionCode generateSeqNo(BurstFlagVb burstFlagVb) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			int seqNo = burstFlagDao.generateSeqNo(burstFlagVb);
			String burstDesc = burstFlagDao.getBurstDescription(burstFlagVb);
			exceptionCode.setResponse(seqNo);
			exceptionCode.setOtherInfo(burstDesc);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	@Override
	protected List<ReviewResultVb> transformToReviewResults(List<BurstFlagVb> approvedCollection,
			List<BurstFlagVb> pendingCollection) {
		ArrayList<ReviewResultVb> lResult = new ArrayList<ReviewResultVb>();
		try {
			ReviewResultVb lreportId = new ReviewResultVb("Report Id",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getReportId(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getReportId());
			if(ValidationUtil.isValid(approvedCollection.get(0).getReportId()) && ValidationUtil.isValid(pendingCollection.get(0).getReportId())) {
				if(!(approvedCollection.get(0).getReportId()).equals(pendingCollection.get(0).getReportId()))
					lreportId.setDataDiffer(true);
			}
			lResult.add(lreportId);
			ReviewResultVb lreportDesc = new ReviewResultVb("Report Decription",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getReportdescription(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getReportdescription());
			if(ValidationUtil.isValid(approvedCollection.get(0).getReportdescription()) && ValidationUtil.isValid(pendingCollection.get(0).getReportdescription())) {
				if(!(approvedCollection.get(0).getReportdescription()).equals(pendingCollection.get(0).getReportdescription()))
					lreportDesc.setDataDiffer(true);
			}
			
			lResult.add(lreportDesc);
			ReviewResultVb lBurstId = new ReviewResultVb("Burst Id",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getBurstId(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getBurstId());
			if(ValidationUtil.isValid(approvedCollection.get(0).getBurstId()) && ValidationUtil.isValid(pendingCollection.get(0).getBurstId())) {
				if(!(approvedCollection.get(0).getBurstId()).equals(pendingCollection.get(0).getBurstId()))
					lBurstId.setDataDiffer(true);
			}
			lResult.add(lBurstId);
			ReviewResultVb lBurstDesc = new ReviewResultVb("Burst Description",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getBurstIdDesc(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getBurstIdDesc());
			if(ValidationUtil.isValid(approvedCollection.get(0).getBurstIdDesc()) && ValidationUtil.isValid(pendingCollection.get(0).getBurstIdDesc())) {
				if(!(approvedCollection.get(0).getBurstIdDesc()).equals(pendingCollection.get(0).getBurstIdDesc()))
					lBurstDesc.setDataDiffer(true);
			}
			lResult.add(lBurstDesc);
			ReviewResultVb lSeqNo = new ReviewResultVb("Sequence No",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getSequence(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getSequence());
			if(ValidationUtil.isValid(approvedCollection.get(0).getSequence()) && ValidationUtil.isValid(pendingCollection.get(0).getSequence())) {
				if(!(approvedCollection.get(0).getSequence()).equals(pendingCollection.get(0).getSequence()))
					lSeqNo.setDataDiffer(true);
			}
			lResult.add(lSeqNo);
			ReviewResultVb lEmailTo = new ReviewResultVb("Email To",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getEmailto(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getEmailto());
			if(ValidationUtil.isValid(approvedCollection.get(0).getEmailto()) && ValidationUtil.isValid(pendingCollection.get(0).getEmailto())) {
				if(!(approvedCollection.get(0).getEmailto()).equals(pendingCollection.get(0).getEmailto()))
					lEmailTo.setDataDiffer(true);
			}
			lResult.add(lEmailTo);
			ReviewResultVb lEmailSubject = new ReviewResultVb("Email Subject",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getEmailsubject(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getEmailsubject());
			if(ValidationUtil.isValid(approvedCollection.get(0).getEmailsubject()) && ValidationUtil.isValid(pendingCollection.get(0).getEmailsubject())) {
				if(!(approvedCollection.get(0).getEmailsubject()).equals(pendingCollection.get(0).getEmailsubject()))
					lEmailSubject.setDataDiffer(true);
			}
			lResult.add(lEmailSubject);
			ReviewResultVb lEmailBody = new ReviewResultVb("Email Body",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getEmailbody(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getEmailbody());
			if(ValidationUtil.isValid(approvedCollection.get(0).getEmailbody()) && ValidationUtil.isValid(pendingCollection.get(0).getEmailbody())) {
				if(!(approvedCollection.get(0).getEmailbody()).equals(pendingCollection.get(0).getEmailbody()))
					lEmailBody.setDataDiffer(true);
			}
			lResult.add(lEmailBody);
			ReviewResultVb lEmailStatus = new ReviewResultVb("Email Status",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getEmailstatus(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getEmailstatus());
			if(ValidationUtil.isValid(approvedCollection.get(0).getEmailstatus()) && ValidationUtil.isValid(pendingCollection.get(0).getEmailstatus())) {
				if(!(approvedCollection.get(0).getEmailstatus()).equals(pendingCollection.get(0).getEmailstatus()))
					lEmailStatus.setDataDiffer(true);
			}
			lResult.add(lEmailStatus);
			ReviewResultVb lPromptValue1 = new ReviewResultVb("Prompt Value 1",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue1(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue1());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue1()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue1())) {
				if(!(approvedCollection.get(0).getPromptvalue1()).equals(pendingCollection.get(0).getPromptvalue1()))
					lPromptValue1.setDataDiffer(true);
			}
			lResult.add(lPromptValue1);
			ReviewResultVb lPromptValue2 = new ReviewResultVb("Prompt Value 2",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue2(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue2());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue2()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue2())) {
				if(!(approvedCollection.get(0).getPromptvalue2()).equals(pendingCollection.get(0).getPromptvalue2()))
					lPromptValue2.setDataDiffer(true);
			}
			lResult.add(lPromptValue2);
			ReviewResultVb lPromptValue3 = new ReviewResultVb("Prompt Value 3",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue3(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue3());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue3()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue3())) {
				if(!(approvedCollection.get(0).getPromptvalue3()).equals(pendingCollection.get(0).getPromptvalue3()))
					lPromptValue3.setDataDiffer(true);
			}
			lResult.add(lPromptValue3);
			ReviewResultVb lPromptValue4 = new ReviewResultVb("Prompt Value 4",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue4(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue4());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue4()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue4())) {
				if(!(approvedCollection.get(0).getPromptvalue4()).equals(pendingCollection.get(0).getPromptvalue4()))
					lPromptValue4.setDataDiffer(true);
			}
			lResult.add(lPromptValue4);
			ReviewResultVb lPromptValue5 = new ReviewResultVb("Prompt Value 5",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue5(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue5());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue5()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue5())) {
				if(!(approvedCollection.get(0).getPromptvalue5()).equals(pendingCollection.get(0).getPromptvalue5()))
					lPromptValue5.setDataDiffer(true);
			}
			lResult.add(lPromptValue5);
			ReviewResultVb lPromptValue6 = new ReviewResultVb("Prompt Value 6",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue6(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue6());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue6()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue6())) {
				if(!(approvedCollection.get(0).getPromptvalue6()).equals(pendingCollection.get(0).getPromptvalue6()))
					lPromptValue6.setDataDiffer(true);
			}
			lResult.add(lPromptValue6);
			ReviewResultVb lPromptValue7 = new ReviewResultVb("Prompt Value 7",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue7(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue7());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue7()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue7())) {
				if(!(approvedCollection.get(0).getPromptvalue7()).equals(pendingCollection.get(0).getPromptvalue7()))
					lPromptValue7.setDataDiffer(true);
			}
			lResult.add(lPromptValue7);
			ReviewResultVb lPromptValue8 = new ReviewResultVb("Prompt Value 8",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue8(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue8());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue8()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue8())) {
				if(!(approvedCollection.get(0).getPromptvalue8()).equals(pendingCollection.get(0).getPromptvalue8()))
					lPromptValue8.setDataDiffer(true);
			}
			lResult.add(lPromptValue8);
			ReviewResultVb lPromptValue9 = new ReviewResultVb("Prompt Value 9",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue9(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue9());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue9()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue9())) {
				if(!(approvedCollection.get(0).getPromptvalue9()).equals(pendingCollection.get(0).getPromptvalue9()))
					lPromptValue9.setDataDiffer(true);
			}
			lResult.add(lPromptValue9);
			ReviewResultVb lPromptValue10 = new ReviewResultVb("Prompt Value 10",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptvalue10(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptvalue10());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptvalue10()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptvalue10())) {
				if(!(approvedCollection.get(0).getPromptvalue10()).equals(pendingCollection.get(0).getPromptvalue10()))
					lPromptValue10.setDataDiffer(true);
			}
			lResult.add(lPromptValue10);
			ReviewResultVb lPromptdesc1 = new ReviewResultVb("Prompt Desc 1",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc1(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc1());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc1()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc1())) {
				if(!(approvedCollection.get(0).getPromptdesc1()).equals(pendingCollection.get(0).getPromptdesc1()))
					lPromptdesc1.setDataDiffer(true);
			}
			lResult.add(lPromptdesc1);
			ReviewResultVb lPromptdesc2 = new ReviewResultVb("Prompt Desc 2",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc2(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc2());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc2()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc2())) {
				if(!(approvedCollection.get(0).getPromptdesc2()).equals(pendingCollection.get(0).getPromptdesc2()))
					lPromptdesc2.setDataDiffer(true);
			}
			lResult.add(lPromptdesc2);
			ReviewResultVb lPromptdesc3 = new ReviewResultVb("Prompt Desc 3",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc3(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc3());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc3()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc3())) {
				if(!(approvedCollection.get(0).getPromptdesc3()).equals(pendingCollection.get(0).getPromptdesc3()))
					lPromptdesc3.setDataDiffer(true);
			}
			lResult.add(lPromptdesc3);
			ReviewResultVb lPromptdesc4 = new ReviewResultVb("Prompt Desc 4",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc4(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc4());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc4()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc4())) {
				if(!(approvedCollection.get(0).getPromptdesc4()).equals(pendingCollection.get(0).getPromptdesc4()))
					lPromptdesc4.setDataDiffer(true);
			}
			lResult.add(lPromptdesc4);
			ReviewResultVb lPromptdesc5 = new ReviewResultVb("Prompt Desc 5",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc5(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc5());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc5()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc5())) {
				if(!(approvedCollection.get(0).getPromptdesc5()).equals(pendingCollection.get(0).getPromptdesc5()))
					lPromptdesc5.setDataDiffer(true);
			}
			lResult.add(lPromptdesc5);
			ReviewResultVb lPromptdesc6 = new ReviewResultVb("Prompt Desc 6",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc6(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc6());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc6()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc6())) {
				if(!(approvedCollection.get(0).getPromptdesc6()).equals(pendingCollection.get(0).getPromptdesc6()))
					lPromptdesc6.setDataDiffer(true);
			}
			lResult.add(lPromptdesc6);
			ReviewResultVb lPromptdesc7 = new ReviewResultVb("Prompt Desc 7",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc7(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc7());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc7()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc7())) {
				if(!(approvedCollection.get(0).getPromptdesc7()).equals(pendingCollection.get(0).getPromptdesc7()))
					lPromptdesc7.setDataDiffer(true);
			}
			lResult.add(lPromptdesc7);
			ReviewResultVb lPromptdesc8 = new ReviewResultVb("Prompt Desc 8",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc8(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc8());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc8()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc8())) {
				if(!(approvedCollection.get(0).getPromptdesc8()).equals(pendingCollection.get(0).getPromptdesc8()))
					lPromptdesc8.setDataDiffer(true);
			}
			lResult.add(lPromptdesc8);
			ReviewResultVb lPromptdesc9 = new ReviewResultVb("Prompt Desc 9",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc9(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc9());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc9()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc9())) {
				if(!(approvedCollection.get(0).getPromptdesc9()).equals(pendingCollection.get(0).getPromptdesc9()))
					lPromptdesc9.setDataDiffer(true);
			}
			lResult.add(lPromptdesc9);
			ReviewResultVb lPromptdesc10 = new ReviewResultVb("Prompt Desc 10",
				(pendingCollection == null || pendingCollection.isEmpty()) ? "" : pendingCollection.get(0).getPromptdesc10(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getPromptdesc10());
			if(ValidationUtil.isValid(approvedCollection.get(0).getPromptdesc10()) && ValidationUtil.isValid(pendingCollection.get(0).getPromptdesc10())) {
				if(!(approvedCollection.get(0).getPromptdesc10()).equals(pendingCollection.get(0).getPromptdesc10()))
					lPromptdesc10.setDataDiffer(true);
			}
			lResult.add(lPromptdesc10);
			ReviewResultVb lStauts = new ReviewResultVb("Status",
				(pendingCollection == null || pendingCollection.isEmpty()) ? ""
						: pendingCollection.get(0).getRsbStatusDesc(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getRsbStatusDesc());
			if(!pendingCollection.get(0).getRsbStatusDesc().equals(approvedCollection.get(0).getRsbStatusDesc()))
				lStauts.setDataDiffer(true);
			lResult.add(lStauts);
			
			ReviewResultVb lRecordIndicator = new ReviewResultVb("Record Indicator",
				(pendingCollection == null || pendingCollection.isEmpty()) ? ""
						: pendingCollection.get(0).getRecordIndicatorDesc(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getRecordIndicatorDesc());
			if(!pendingCollection.get(0).getRecordIndicatorDesc().equals(approvedCollection.get(0).getRecordIndicatorDesc()))
				lRecordIndicator.setDataDiffer(true);
			lResult.add(lRecordIndicator);
			ReviewResultVb lMaker = new ReviewResultVb("Maker",
				(pendingCollection == null || pendingCollection.isEmpty()) ? ""
						: pendingCollection.get(0).getMaker() == 0 ? "" : pendingCollection.get(0).getMakerName(),
				(approvedCollection == null || approvedCollection.isEmpty()) ? ""
						: approvedCollection.get(0).getMaker() == 0 ? "" : approvedCollection.get(0).getMakerName());
			if(pendingCollection.get(0).getMaker() != approvedCollection.get(0).getMaker())
				lMaker.setDataDiffer(true);
			lResult.add(lMaker);
			ReviewResultVb lVerifier = new ReviewResultVb("Verifier",(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getVerifier() == 0?"":pendingCollection.get(0).getVerifierName(),
					(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getVerifier() == 0?"":approvedCollection.get(0).getVerifierName());
			if(pendingCollection.get(0).getVerifier() != approvedCollection.get(0).getVerifier())
				lVerifier.setDataDiffer(true);
			lResult.add(lVerifier);
			ReviewResultVb lDateLastModified = new ReviewResultVb("Date Last Modified",(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDateLastModified(),
					(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDateLastModified());
			if(!pendingCollection.get(0).getDateLastModified().equals(approvedCollection.get(0).getDateLastModified()))
				lDateLastModified.setDataDiffer(true);
			lResult.add(lDateLastModified);
			ReviewResultVb lDateCreation = new ReviewResultVb("Date Creation",(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDateCreation(),
					(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDateCreation());
			if(!pendingCollection.get(0).getDateCreation().equals(approvedCollection.get(0).getDateCreation()))
				lDateCreation.setDataDiffer(true);
			lResult.add(lDateCreation);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return lResult;
	}
    public ExceptionCode getQueryResults(BurstFlagVb vObject){
    	ExceptionCode exceptionCode = new ExceptionCode();
		int intStatus = 1;
		setVerifReqDeleteType(vObject);
		List<BurstFlagVb> collTemp = burstFlagDao.getQueryResults(vObject,intStatus);
		if (collTemp.size() == 0){
			intStatus = 0;
			collTemp = getScreenDao().getQueryResults(vObject,intStatus);
		}
		if(collTemp.size() == 0){
			exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 16, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("No records found");
			return exceptionCode;
		}else{
			exceptionCode = CommonUtils.getResultObject(getScreenDao().getServiceDesc(), 1, "Query", "");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode.setResponse(collTemp);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			return exceptionCode;
		}
	}
    protected ExceptionCode doValidate(BurstFlagVb vObject){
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
