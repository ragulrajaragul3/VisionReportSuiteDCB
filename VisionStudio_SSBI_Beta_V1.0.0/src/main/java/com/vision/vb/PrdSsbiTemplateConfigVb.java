package com.vision.vb;

import java.util.List;

import org.json.JSONObject;

public class PrdSsbiTemplateConfigVb extends CommonVb{

	private String templateId = "";
	private String templateName = "";
	private String templateDetails = null;
	private String dashboardId = "";
	
	public String getTemplateId() {
		return templateId;
	}
	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}
	public String getTemplateName() {
		return templateName;
	}
	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}
	public String getTemplateDetails() {
		return templateDetails;
	}
	public void setTemplateDetails(String templateDetails) {
		this.templateDetails = templateDetails;
	}
	public String getDashboardId() {
		return dashboardId;
	}
	public void setDashboardId(String dashboardId) {
		this.dashboardId = dashboardId;
	}
	
	
}