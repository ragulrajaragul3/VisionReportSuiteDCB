package com.vision.wb;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ResourceBundle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import com.vision.dao.AbstractDao;
import com.vision.dao.PrdSsbiDashboardFilterDao;
import com.vision.dao.PrdSsbiFilterConfigDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.CommonVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.NumSubTabVb;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.ReportFilterVb;
import com.vision.vb.ReviewResultVb;
@Controller
public class PrdSsbiFilterConfigWb extends AbstractDynaWorkerBean<PrdSsbiFilterConfigVb>{
	
	@Autowired 
	private PrdSsbiFilterConfigDao PrdFilterConfigDao;
	@Autowired
	PrdSsbiDashboardFilterDao dashboardFilterDao;
	@Autowired
	ReportsWb reportsWb;
	//public static Logger logger = LoggerFactory.getLogger(PrdFilterConfigWb.class);
	
	public ArrayList getPageLoadValues(){
		List collTemp = null;
		ArrayList<Object> arrListLocal = new ArrayList<Object>();
		try{
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8011);
			arrListLocal.add(collTemp);
			collTemp = getAlphaSubTabDao().findActiveAlphaSubTabsByAlphaTab(8012);
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(1);
			arrListLocal.add(collTemp);
			collTemp = getNumSubTabDao().findActiveNumSubTabsByNumTab(7);
			arrListLocal.add(collTemp);
			collTemp = getCommonDao().findVerificationRequiredAndStaticDelete("PRD_SSBI_FILTER_CONFIG");
			arrListLocal.add(collTemp);
			return arrListLocal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception in getting the Page load values.", ex);
			return null;
		}
	}

	@Override
	protected List<ReviewResultVb> transformToReviewResults(List<PrdSsbiFilterConfigVb> approvedCollection, List<PrdSsbiFilterConfigVb> pendingCollection) {
		ArrayList collTemp = getPageLoadValues();
		ResourceBundle rsb = CommonUtils.getResourceManger();
		if(pendingCollection != null)
			getScreenDao().fetchMakerVerifierNames(pendingCollection.get(0));
		if(approvedCollection != null)
			getScreenDao().fetchMakerVerifierNames(approvedCollection.get(0));
		ArrayList<ReviewResultVb> lResult = new ArrayList<ReviewResultVb>();

		ReviewResultVb lFilterId = new ReviewResultVb(rsb.getString("filterId"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getFilterId(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getFilterId(),(!pendingCollection.get(0).getFilterId().equals(approvedCollection.get(0).getFilterId())));
		lResult.add(lFilterId);

		ReviewResultVb lCaption = new ReviewResultVb(rsb.getString("caption"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getCaption(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getCaption(),(!pendingCollection.get(0).getCaption().equals(approvedCollection.get(0).getCaption())));
		lResult.add(lCaption);

		ReviewResultVb lFilterSourceId = new ReviewResultVb(rsb.getString("filterSourceId"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getFilterSourceId(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getFilterSourceId(),(!pendingCollection.get(0).getFilterSourceId().equals(approvedCollection.get(0).getFilterSourceId())));
		lResult.add(lFilterSourceId);

		ReviewResultVb lDefaultSourceId = new ReviewResultVb(rsb.getString("defaultSourceId"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getDefaultSourceId(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getDefaultSourceId(),
						(!((ValidationUtil.isValid(pendingCollection.get(0).getDefaultSourceId()))? pendingCollection.get(0).getDefaultSourceId() : "").equals((ValidationUtil.isValid(approvedCollection.get(0).getDefaultSourceId()))? approvedCollection.get(0).getDefaultSourceId() : "")));
		lResult.add(lDefaultSourceId);

		ReviewResultVb lFilterType = new ReviewResultVb(rsb.getString("filterType"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getFilterTypeDesc(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getFilterTypeDesc(),(!pendingCollection.get(0).getFilterType().equals(approvedCollection.get(0).getFilterType())));
		lResult.add(lFilterType);

		ReviewResultVb lMultiSelect = new ReviewResultVb(rsb.getString("multiSelect"),
			(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getMultiSelect(),
			(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getMultiSelect(),(!pendingCollection.get(0).getMultiSelect().equals(approvedCollection.get(0).getMultiSelect())));
		lResult.add(lMultiSelect);

		ReviewResultVb lCalendarFormat = new ReviewResultVb(rsb.getString("calendarFormat"),(pendingCollection == null || pendingCollection.isEmpty())?"":pendingCollection.get(0).getCalendarFormatDesc(),
				(approvedCollection == null || approvedCollection.isEmpty())?"":approvedCollection.get(0).getCalendarFormatDesc(),
						(!((ValidationUtil.isValid(pendingCollection.get(0).getCalendarFormatDesc()))? pendingCollection.get(0).getCalendarFormatDesc() : "").equals((ValidationUtil.isValid(approvedCollection.get(0).getCalendarFormatDesc()))? approvedCollection.get(0).getCalendarFormatDesc() : "")));
		lResult.add(lCalendarFormat);
		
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

	public PrdSsbiFilterConfigDao getPrdFilterConfigDao() {
		return PrdFilterConfigDao;
	}
	
	public void setPrdFilterConfigDao(PrdSsbiFilterConfigDao PrdFilterConfigDao) {
		this.PrdFilterConfigDao = PrdFilterConfigDao;
	}
	@Override
	protected AbstractDao<PrdSsbiFilterConfigVb> getScreenDao() {
		return PrdFilterConfigDao;
	}
	@Override
	protected void setAtNtValues(PrdSsbiFilterConfigVb vObject) {
		//set AT NT Values here
	}
	@Override
	protected void setVerifReqDeleteType(PrdSsbiFilterConfigVb vObject) {
		ArrayList<CommonVb> lCommVbList =(ArrayList<CommonVb>) getCommonDao().findVerificationRequiredAndStaticDelete("PRD_SSBI_FILTER_CONFIG");
		vObject.setStaticDelete(lCommVbList.get(0).isStaticDelete());
		vObject.setVerificationRequired(lCommVbList.get(0).isVerificationRequired());
	}

	public ExceptionCode saveFilters(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if (ValidationUtil.isValid(vObject.getFilterFlag()) && "Y".equalsIgnoreCase(vObject.getFilterFlag())) {
				exceptionCode = dashboardFilterDao.saveFilterGroup(vObject);
				/*
				 * if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				 * exceptionCode.setErrorMsg("Error while Saving the Filters"); return
				 * exceptionCode; }
				 */
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode getGroupedFilters(ReportFilterVb dObj) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			LinkedHashMap<String, List<ReportFilterVb>> filterDetMap = new LinkedHashMap<String, List<ReportFilterVb>>();
			List<ReportFilterVb> filterList = dashboardFilterDao.getGroupedFilters(dObj);
			if (filterList != null && filterList.size() > 0) {
				for (ReportFilterVb filterVb : filterList) {
					exceptionCode = reportsWb.reportFilterProcess(filterVb.getFilterRefCode(),filterVb.getFilterRefXml());
					if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
						List<ReportFilterVb> filterDetaillst = (List<ReportFilterVb>) exceptionCode.getResponse();
						if (filterDetaillst != null && filterDetaillst.size() > 0)
							filterDetMap.put(filterVb.getFilterRefCode() + " - " + filterVb.getFilterListDesc(),filterDetaillst);
					}
				}
			}
			exceptionCode.setOtherInfo(dObj);
			if(filterDetMap != null && filterDetMap.size() > 0) {
				exceptionCode.setResponse(filterDetMap);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode getIndividualFilters(PrdSsbiFilterConfigVb dObj) {
		List <PrdSsbiFilterConfigVb> prdFilterConfiglst = new ArrayList<PrdSsbiFilterConfigVb>();
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			dObj.setNewRecord(true);
			prdFilterConfiglst = PrdFilterConfigDao.getQueryPopupResults(dObj);
			if (prdFilterConfiglst != null && prdFilterConfiglst.size() > 0) {
				exceptionCode.setResponse(prdFilterConfiglst);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				return exceptionCode;
			}
		} catch (Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg("Exception in getting the Filters");
			e.printStackTrace();
		}
		return exceptionCode;
	}

	public ExceptionCode generateFilterRefCode() {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			String filterRefCode = dashboardFilterDao.getMaxFilterRefCodeSeq();
			if(ValidationUtil.isValid(filterRefCode)) {
				filterRefCode = "FDSSBI"+filterRefCode;
				exceptionCode.setResponse(filterRefCode);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg("Error While Generating Filter Ref Code");
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}

	public ExceptionCode deleteGroupedFilters(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(dashboardFilterDao.chkFilterExistOtherDashboard(vObject) > 0) {
				exceptionCode.setErrorMsg("This filter cannot be deleted as it is used in another dashboard. Please contact admin!!");
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			} else {
				int delCnt = dashboardFilterDao.deleteGroupedFilters(vObject.getFilterRefCode(),Constants.STATUS_ZERO);
				if(delCnt > 0) {
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
					exceptionCode.setErrorMsg("Filters Deleted Successfully");
				} else {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Erro while deleting the Filters");
				}
			}
			
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
}