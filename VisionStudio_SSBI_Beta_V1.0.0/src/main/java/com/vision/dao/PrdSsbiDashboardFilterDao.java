package com.vision.dao;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.DashboardVb;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.ReportFilterVb;
import com.vision.vb.SmartSearchVb;

@Component
public class PrdSsbiDashboardFilterDao extends AbstractDao<ReportFilterVb> {
	@Value("${app.productName}")
	private String productName;
	
	public List getFilterConfigList(ReportFilterVb dObj) {
		Vector<Object> params = new Vector<Object>();
		try {
			StringBuffer query = new StringBuffer("SELECT FILTER_ID,CAPTION,FILTER_SOURCE_ID,FILTER_TYPE,MULTI_SELECT,DEFAULT_SOURCE_ID ,CALENDAR_FORMAT,RECORD_INDICATOR,STATUS FROM PRD_SSBI_FILTER_CONFIG WHERE STATUS = 0");
			String orderBy=" Order By FILTER_ID  ";
			return getJdbcTemplate().query(query.toString()+orderBy, getFilterMapper());
//			return getQueryPopupResults(dObj,null, query, null, orderBy, params,getFilterMapper());
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}
	
	protected RowMapper getFilterMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
				vObject.setFilterId(rs.getString("FILTER_ID"));
				vObject.setCaption(rs.getString("CAPTION"));
				vObject.setFilterSourceId(rs.getString("FILTER_SOURCE_ID"));
				vObject.setFilterType(rs.getString("FILTER_TYPE"));
				vObject.setMultiSelect(rs.getString("MULTI_SELECT"));
				vObject.setDefaultSourceId("DEFAULT_SOURCE_ID");
				vObject.setCalendarFormat(rs.getString("CALENDAR_FORMAT"));
				vObject.setRecordIndicator(rs.getInt("RECORD_INDICATOR"));
				vObject.setDbStatus(rs.getInt("STATUS"));
				return vObject;
			}
		};
		return mapper;
	}
	public List<ReportFilterVb> getGroupedFilters(ReportFilterVb dObj) {
		Vector<Object> params = new Vector<Object>();
		//dObj.setMaxRecords(1000);
		try {
			StringBuffer query = new StringBuffer("SELECT DISTINCT TAppr.FILTER_REF_CODE,TAppr.FILTER_XML,TAppr.FILTER_LIST_DESC,TAppr.DATE_LAST_MODIFIED FROM PRD_REPORT_FILTERS TAppr WHERE STATUS = 0");
			String strWhereNotExists = new String( "  Not Exists (Select 'X' From PRD_REPORT_FILTERS_PEND TPend Where TPend.FILTER_REF_CODE = TAppr.FILTER_REF_CODE)");
			String orderBy=" Order By DATE_LAST_MODIFIED desc  ";
			if (dObj.getSmartSearchOpt() != null && dObj.getSmartSearchOpt().size() > 0) {
				for (SmartSearchVb data: dObj.getSmartSearchOpt()){
					query.append(" AND ( upper(TAppr.FILTER_REF_CODE) LIKE upper('%"+data.getValue()+"%') OR upper(TAPPR.FILTER_LIST_DESC) LIKE upper('%"+data.getValue()+"%') )  ");
				}
			}
			RowMapper mapper = new RowMapper() {
				public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
					ReportFilterVb vObject = new ReportFilterVb();
					vObject.setFilterRefCode(rs.getString("FILTER_REF_CODE"));
					vObject.setFilterRefXml(rs.getString("FILTER_XML"));
					vObject.setFilterListDesc(rs.getString("FILTER_LIST_DESC"));
					return vObject;
				}
			};
			return getQueryPopupResults(dObj,null, query, null, orderBy, params,mapper);
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}
	public int insertFiltersPend(ReportFilterVb vObject) {
		setServiceDefaults();
		String query = " Insert Into  PRD_REPORT_FILTERS_PEND (FILTER_REF_CODE,FILTER_XML,USER_RESTRICTION_XML,USER_RESTRICT_FLAG, "+
						" STATUS_NT,STATUS,RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED, "+
						" DATE_CREATION,FILTER_LIST_DESC)													"
						+ " Values (?,?,?,?,?,?,?,?,?,?,?," + getDbFunction("SYSDATE") + "," + getDbFunction("SYSDATE")+",?)";
		Object[] args = { vObject.getFilterRefCode(), vObject.getFilterRefXml(), vObject.getUserRestrictionXml(),
				vObject.getUserRestrictFlag(),vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(),
				vObject.getRecordIndicator(), intCurrentUserId, intCurrentUserId, vObject.getInternalStatus(),
				vObject.getFilterListDesc()};
		return getJdbcTemplate().update(query, args);
	}
	public int insertFiltersAppr(ReportFilterVb vObject) {
		setServiceDefaults();
		String query = " Insert Into  PRD_REPORT_FILTERS (FILTER_REF_CODE,FILTER_XML,USER_RESTRICTION_XML,USER_RESTRICT_FLAG, "+
						" STATUS_NT,STATUS,RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED, "+
						" DATE_CREATION,FILTER_LIST_DESC)													"
						+ " Values (?,?,?,?,?,?,?,?,?,?,?," + getDbFunction("SYSDATE") + "," + getDbFunction("SYSDATE")+",?)";
		Object[] args = { vObject.getFilterRefCode(), vObject.getFilterRefXml(), vObject.getUserRestrictionXml(),
				vObject.getUserRestrictFlag(),vObject.getStatusNt(), vObject.getDbStatus(), vObject.getRecordIndicatorNt(),
				vObject.getRecordIndicator(), intCurrentUserId, intCurrentUserId, vObject.getInternalStatus(),
				vObject.getFilterListDesc()};
		return getJdbcTemplate().update(query, args);
	}
	public String getMaxFilterRefCodeSeq() {
		StringBuffer strBufApprove=new StringBuffer();
		try {
			if("ORACLE".equalsIgnoreCase(databaseType)) {
				strBufApprove=new StringBuffer("SELECT PRD_SSBI_FILTER_MAX_SEQUENCE.NEXTVAL FROM dual");
			}else if("MSSQL".equalsIgnoreCase(databaseType)) {
				strBufApprove=new StringBuffer("SELECT NEXT VALUE FOR PRD_SSBI_FILTER_MAX_SEQUENCE");
			}
			String max = getJdbcTemplate().queryForObject(strBufApprove.toString(), String.class);
			return max;
		} catch(Exception e) {
			return null;
		}
		
	}
	public int deleteGroupedFilters(String filterRefCode,int status){
		setServiceDefaults();
		try {
			if(status == Constants.WIP)
				tableName = "PRD_REPORT_FILTERS_PEND";
			else
				tableName = "PRD_REPORT_FILTERS";
			
			String query = "DELETE FROM "+tableName+" WHERE FILTER_REF_CODE = ? ";
			Object[] args = {filterRefCode};
			retVal= getJdbcTemplate().update(query,args);
			return retVal;
		}catch(Exception ex){
			ex.printStackTrace();
			logger.error("Exception while deleting from the PRD_REPORT_FILTERS...!!");
			return 0;
		}
	}
	public String generateFilterXml(List<ReportFilterVb> filtersLst) {
		StringWriter writer = new StringWriter();
		try {
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

			Document doc = dBuilder.newDocument();

			Element rootElement = doc.createElement("Prompts");
			doc.appendChild(rootElement);

//			Element filterCntElement = doc.createElement("PromptCount");
//			rootElement.appendChild(filterCntElement);
			createElement(doc, rootElement, "PromptCount", ""+filtersLst.size());
			
			for (int i = 0; i < filtersLst.size(); i++) {
				String filterName = "Prompt" + (i + 1);
				ReportFilterVb filterVb = filtersLst.get(i); // Access the current SingletonTileVb object

				Element filterElement = doc.createElement(filterName);
				rootElement.appendChild(filterElement);

				createElement(doc, filterElement, "Sequence", ""+filterVb.getFilterSeq());
				createElement(doc, filterElement, "Label", filterVb.getFilterLabel());
				createElement(doc, filterElement, "SourceId", filterVb.getFilterSourceId());
				createElement(doc, filterElement, "Type", filterVb.getFilterType());
				if(ValidationUtil.isValid(filterVb.getDefaultValueId()))
					createElement(doc, filterElement, "DefaultValue", filterVb.getDefaultValueId());
				createElement(doc, filterElement, "DefaultValueText", filterVb.getDefaultValueText());
				createElement(doc, filterElement, "DependencyFlag", filterVb.getDependencyFlag());
				createElement(doc, filterElement, "DependentPrompt", filterVb.getDependentPrompt());
				createElement(doc, filterElement, "DateFormat", filterVb.getFilterDateFormat());
				createElement(doc, filterElement, "MultiSelect", filterVb.getMultiSelect());
				createElement(doc, filterElement, "DateRestrict", filterVb.getFilterDateRestrict());
				createElement(doc, filterElement, "Required", filterVb.getIsRequired());
			}

			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
			transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4"); // Set indentation amount
			transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
			DOMSource domSource = new DOMSource(doc);

			StreamResult result = new StreamResult(writer);
			transformer.transform(domSource, result);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return writer.toString();
	}

	private static void createElement(Document doc, Element parent, String tagName, String textContent) {
		try {
			Element element = doc.createElement(tagName);
			element.appendChild(doc.createTextNode(textContent));
			parent.appendChild(element);
		} catch (Exception e) {
			e.printStackTrace();
			return;
		}
	}
	public int chkFilterExistOtherDashboard(DashboardVb vObject) {
		String dashboardIdCol = "";
		Object[] args = {vObject.getFilterRefCode(),vObject.getFilterRefCode()};
		if(ValidationUtil.isValid(vObject.getDashboardId())) {
			dashboardIdCol = " AND DASHBOARD_ID  != ?";
			args = new Object[] {vObject.getFilterRefCode(),vObject.getDashboardId(),vObject.getFilterRefCode(),vObject.getDashboardId()};
		}
		
		String sql = "select COUNT (*) COUNT from (SELECT DASHBOARD_ID FROM PRD_DASHBOARDS WHERE FILTER_REF_CODE = ? "+dashboardIdCol+" "
				+ " UNION ALL "
				+ " SELECT DASHBOARD_ID FROM PRD_DASHBOARDS_PEND WHERE FILTER_REF_CODE = ? "+dashboardIdCol+" ) T1";
		
		return getJdbcTemplate().queryForObject(sql, args,Integer.class);
	}
	public ExceptionCode saveFilterGroup(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			if(vObject.getDashboardFilterlst() != null && !vObject.getDashboardFilterlst().isEmpty() && vObject.getNewFilterFlag()) {
				ReportFilterVb filterVb = new ReportFilterVb();
				String filterPropXml = generateFilterXml(vObject.getDashboardFilterlst());
				filterVb.setFilterRefXml(filterPropXml);
				filterVb.setRecordIndicator(vObject.getRecordIndicator());
				
				if(chkFilterExistOtherDashboard(vObject) > 0) {
					exceptionCode.setErrorCode(Constants.VALIDATION_ERRORS_FOUND);
					exceptionCode.setErrorMsg("Unable Modify the filters!,The Filter is already used in other Dashboards");
					return exceptionCode;
				}
				
				filterVb.setRecordIndicator(vObject.getRecordIndicator());
				filterVb.setUserRestrictFlag("N");
				filterVb.setUserRestrictionXml("NA");
				filterVb.setFilterRefCode(vObject.getFilterRefCode());
				filterVb.setFilterListDesc(vObject.getFilterListDesc());
				deleteGroupedFilters(filterVb.getFilterRefCode(),Constants.STATUS_ZERO);
				int retVal = insertFiltersAppr(filterVb);
				if(retVal != Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error while saving the Filter Group");
					throw buildRuntimeCustomException(exceptionCode);
				} else {
					vObject.setFilterRefCode(filterVb.getFilterRefCode());
					exceptionCode.setResponse(vObject);
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				}
			} else {
				exceptionCode.setResponse(vObject);
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
			throw buildRuntimeCustomException(exceptionCode);
		}
		return exceptionCode;
	}
	public ExceptionCode publishFilter(DashboardVb vObject) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			List<ReportFilterVb> filtersLst = getPrdReportFiltersList(vObject.getFilterRefCode(), Constants.WIP);
			if(filtersLst != null && !filtersLst.isEmpty()) {
				ReportFilterVb filterVb = filtersLst.get(0);
				deleteGroupedFilters(filterVb.getFilterRefCode(),Constants.WIP);
				int retVal = insertFiltersAppr(filterVb);
				if(retVal != Constants.SUCCESSFUL_OPERATION) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Error while publishing the Filters");
					throw buildRuntimeCustomException(exceptionCode);
				} else {
					exceptionCode.setResponse(filterVb.getFilterRefCode());
					exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
				}
			} else {
				exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			}
		} catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public List getPrdReportFiltersList(String filterRefCode,int status) {
		List<ReportFilterVb> collTemp = null;
		try {
			String tableName = "";
			String query = "";
			if(status == Constants.WIP || status == Constants.PUBLISHED_WIP)
				tableName = "PRD_REPORT_FILTERS_PEND";
			else
				tableName = "PRD_REPORT_FILTERS";
			query = "SELECT FILTER_REF_CODE,FILTER_XML, USER_RESTRICTION_XML,USER_RESTRICT_FLAG, "+
						" STATUS_NT,STATUS,RECORD_INDICATOR_NT,RECORD_INDICATOR,MAKER,VERIFIER,INTERNAL_STATUS,DATE_LAST_MODIFIED, "+
						" DATE_CREATION,FILTER_LIST_DESC from "+tableName+" WHERE STATUS = 0 AND FILTER_REF_CODE = ? "+
						" Order By FILTER_REF_CODE";
			Object args[] = {filterRefCode};
			collTemp = getJdbcTemplate().query(query, args,getReportFilterMapper());
			return collTemp;
		} catch (Exception e) {
			e.printStackTrace();
			return new ArrayList<>();
		}
	}
	private RowMapper getReportFilterMapper() {
		RowMapper mapper = new RowMapper() {
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				ReportFilterVb vObject = new ReportFilterVb();
				vObject.setFilterRefCode(rs.getString("FILTER_REF_CODE"));
				vObject.setFilterRefXml(rs.getString("FILTER_XML"));
				vObject.setUserRestrictionXml(rs.getString("USER_RESTRICTION_XML"));
				vObject.setUserRestrictFlag(rs.getString("USER_RESTRICT_FLAG"));
				return vObject;
			}
		};
		return mapper;
	}

}
