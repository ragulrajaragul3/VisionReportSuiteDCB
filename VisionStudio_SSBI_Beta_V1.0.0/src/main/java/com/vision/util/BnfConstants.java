package com.vision.util;

public class BnfConstants {
	public static final int PROCESS_INCONFIG = 0;
	public static final int PROCESS_ACTIVE = 1;
	public static final int PROCESS_INACTIVE = 2;
	public static final int PROCESS_CLOSED = 3;
	public static final int PROCESS_REOPEN = 4;
	
	public static final int PLANNING_STATUS_NS = 10;
	public static final int PLANNING_STATUS_WIP = 20;
	public static final int PLANNING_STATUS_CMP = 30;
	
	public static final int ASSESS_STATUS_NS = 10;
	public static final int ASSESS_STATUS_WIP = 15;
	public static final int ASSESS_STATUS_VERF = 20;
	public static final int ASSESS_STATUS_REJECT = 22;
	public static final int ASSESS_STATUS_PARTVER = 24;
	public static final int ASSESS_STATUS_LOCKED = 25;
	public static final int ASSESS_STATUS_VALIDATED = 5;
	public static final int ASSESS_STATUS_VALERRORS = 7;
	public static final int ASSESS_STATUS_APPLYCHANGES = 23;
	public static final int ASSESS_STATUS_NOT_VALIDATED = 2;
	
	public static final String STR_ASSESS_STATUS_VERF = "Verified";
	public static final String STR_ASSESS_STATUS_REJECT = "Rejected";
	public static final String STR_ASSESS_STATUS_PARTVER = "Partially Verified";
	public static final String STR_ASSESS_STATUS_LOCKED = "Approved & Locked";
	
	public static final String MAIL_STATUS_PENDING = "P";
	public static final String MAIL_STATUS_INPROGRESS = "I";
	public static final String MAIL_STATUS_SUCCESS = "S";
	public static final String MAIL_STATUS_ERRROR = "E";
}