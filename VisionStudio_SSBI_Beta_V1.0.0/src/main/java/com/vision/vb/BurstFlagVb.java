package com.vision.vb;

import java.util.List;

public class BurstFlagVb extends CommonVb{

	private static final long serialVersionUID = -7135158174947618107L;
	
	private String country = "";
	private String leBook = "";	
	private String reportId ="";
	private String reportdescription ="";
	private String burstId="";  
	private String sequence="";
	private String promptvalue1 ="";
	private String promptvalue2 ="";
	private String promptvalue3 ="";
	private String promptvalue4 ="";
	private String promptvalue5 ="";
	private String promptvalue6 ="";
	private String promptvalue7 ="";
	private String promptvalue8 ="";
	private String promptvalue9 ="";
	private String promptvalue10 ="";
	private String promptdesc1 ="";
	private String promptdesc2 ="";
	private String promptdesc3 ="";
	private String promptdesc4 ="";
	private String promptdesc5 ="";
	private String promptdesc6 ="";
	private String promptdesc7 ="";
	private String promptdesc8 ="";
	private String promptdesc9 ="";
	private String promptdesc10 ="";
	private String emailto ="";
	private int rsbstatusNt = 1;
	private int rsbStatus = 0;
	private String rsbStatusDesc = "";
	private String emailstatus="";
	private String emailsubject="";
	private String emailbody="";
	private String burstIdDesc="";
	private int emailstatusAt = 1203;
	List<SmartSearchVb> smartSearchOpt = null;
	
	public String getReportId() {
		return reportId;
	}
	public void setReportId(String reportId) {
		this.reportId = reportId;
	}
	public String getPromptvalue1() {
		return promptvalue1;
	}
	public void setPromptvalue1(String promptvalue1) {
		this.promptvalue1 = promptvalue1;
	}
	public String getPromptvalue2() {
		return promptvalue2;
	}
	public void setPromptvalue2(String promptvalue2) {
		this.promptvalue2 = promptvalue2;
	}
	public String getPromptvalue3() {
		return promptvalue3;
	}
	public void setPromptvalue3(String promptvalue3) {
		this.promptvalue3 = promptvalue3;
	}
	public String getPromptvalue4() {
		return promptvalue4;
	}
	public void setPromptvalue4(String promptvalue4) {
		this.promptvalue4 = promptvalue4;
	}
	public String getPromptvalue5() {
		return promptvalue5;
	}
	public void setPromptvalue5(String promptvalue5) {
		this.promptvalue5 = promptvalue5;
	}
	public String getPromptvalue6() {
		return promptvalue6;
	}
	public void setPromptvalue6(String promptvalue6) {
		this.promptvalue6 = promptvalue6;
	}
	public String getPromptvalue7() {
		return promptvalue7;
	}
	public void setPromptvalue7(String promptvalue7) {
		this.promptvalue7 = promptvalue7;
	}
	public String getPromptvalue8() {
		return promptvalue8;
	}
	public void setPromptvalue8(String promptvalue8) {
		this.promptvalue8 = promptvalue8;
	}
	public String getPromptdesc1() {
		return promptdesc1;
	}
	public void setPromptdesc1(String promptdesc1) {
		this.promptdesc1 = promptdesc1;
	}
	public String getPromptdesc2() {
		return promptdesc2;
	}
	public void setPromptdesc2(String promptdesc2) {
		this.promptdesc2 = promptdesc2;
	}
	public String getPromptdesc3() {
		return promptdesc3;
	}
	public void setPromptdesc3(String promptdesc3) {
		this.promptdesc3 = promptdesc3;
	}
	public String getPromptdesc4() {
		return promptdesc4;
	}
	public void setPromptdesc4(String promptdesc4) {
		this.promptdesc4 = promptdesc4;
	}
	public String getPromptdesc5() {
		return promptdesc5;
	}
	public void setPromptdesc5(String promptdesc5) {
		this.promptdesc5 = promptdesc5;
	}
	public String getPromptdesc6() {
		return promptdesc6;
	}
	public void setPromptdesc6(String promptdesc6) {
		this.promptdesc6 = promptdesc6;
	}
	public String getPromptdesc7() {
		return promptdesc7;
	}
	public void setPromptdesc7(String promptdesc7) {
		this.promptdesc7 = promptdesc7;
	}
	public String getPromptdesc8() {
		return promptdesc8;
	}
	public void setPromptdesc8(String promptdesc8) {
		this.promptdesc8 = promptdesc8;
	}
	public String getEmailto() {
		return emailto;
	}
	public void setEmailto(String emailto) {
		this.emailto = emailto;
	}
	public int getRsbstatusNt() {
		return rsbstatusNt;
	}
	public void setRsbstatusNt(int rsbstatusNt) {
		this.rsbstatusNt = rsbstatusNt;
	}
	public int getRsbStatus() {
		return rsbStatus;
	}
	public void setRsbStatus(int rsbStatus) {
		this.rsbStatus = rsbStatus;
	}
	public String getEmailstatus() {
		return emailstatus;
	}
	public void setEmailstatus(String emailstatus) {
		this.emailstatus = emailstatus;
	}
	public String getEmailsubject() {
		return emailsubject;
	}
	public void setEmailsubject(String emailsubject) {
		this.emailsubject = emailsubject;
	}
	public String getEmailbody() {
		return emailbody;
	}
	public void setEmailbody(String emailbody) {
		this.emailbody = emailbody;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getLeBook() {
		return leBook;
	}
	public void setLeBook(String leBook) {
		this.leBook = leBook;
	}
	public String getBurstId() {
		return burstId;
	}
	public void setBurstId(String burstId) {
		this.burstId = burstId;
	}
	public String getBurstIdDesc() {
		return burstIdDesc;
	}
	public void setBurstIdDesc(String burstIdDesc) {
		this.burstIdDesc = burstIdDesc;
	}
	public int getEmailstatusAt() {
		return emailstatusAt;
	}
	public void setEmailstatusAt(int emailstatusAt) {
		this.emailstatusAt = emailstatusAt;
	}
	public List<SmartSearchVb> getSmartSearchOpt() {
		return smartSearchOpt;
	}
	public void setSmartSearchOpt(List<SmartSearchVb> smartSearchOpt) {
		this.smartSearchOpt = smartSearchOpt;
	}
	public String getReportdescription() {
		return reportdescription;
	}
	public void setReportdescription(String reportdescription) {
		this.reportdescription = reportdescription;
	}
	public String getPromptvalue9() {
		return promptvalue9;
	}
	public void setPromptvalue9(String promptvalue9) {
		this.promptvalue9 = promptvalue9;
	}
	public String getPromptvalue10() {
		return promptvalue10;
	}
	public void setPromptvalue10(String promptvalue10) {
		this.promptvalue10 = promptvalue10;
	}
	public String getPromptdesc9() {
		return promptdesc9;
	}
	public void setPromptdesc9(String promptdesc9) {
		this.promptdesc9 = promptdesc9;
	}
	public String getPromptdesc10() {
		return promptdesc10;
	}
	public void setPromptdesc10(String promptdesc10) {
		this.promptdesc10 = promptdesc10;
	}
	public String getRsbStatusDesc() {
		return rsbStatusDesc;
	}
	public void setRsbStatusDesc(String rsbStatusDesc) {
		this.rsbStatusDesc = rsbStatusDesc;
	}
	public String getSequence() {
		return sequence;
	}
	public void setSequence(String sequence) {
		this.sequence = sequence;
	}
	
	
}
