package com.vision.vb;

public class LevelOfDisplayUserVb {
	
	public LevelOfDisplayUserVb() {}
	
	public LevelOfDisplayUserVb(int visionId, String userName, String userLoginID, String userGroup,
			String userProfile,String userGrpProfile,String writeFlag,String userShared) {
		super();
		this.visionId = visionId;
		this.userName = userName;
		this.userLoginID = userLoginID;
		String[] userGrpPrf = userGrpProfile.split("-");
		this.userGroup = userGrpPrf[0];
		this.userProfile = userGrpPrf[1];
		this.userGrpProfile = userGrpProfile;
		this.writeFlag = writeFlag;
		this.userShared = userShared;
	}
	
	public LevelOfDisplayUserVb(int visionId, String userName, String userLoginID, String userGroup,
			String userProfile,String userGrpProfile,String writeFlag) {
		super();
		this.visionId = visionId;
		this.userName = userName;
		this.userLoginID = userLoginID;
		String[] userGrpPrf = userGrpProfile.split("-");
		this.userGroup = userGrpPrf[0];
		this.userProfile = userGrpPrf[1];
		this.userGrpProfile = userGrpProfile;
		this.writeFlag = writeFlag;
	}
	
	public LevelOfDisplayUserVb(int visionId) {
		super();
		this.visionId = visionId;
	}
	
	private int visionId = 0;
	private String userName = "";
	private String userLoginID = "";
	private String userGroup = "";
	private String userProfile = "";
	private String writeFlag="";
	private String privateFlag="S";
	private String userGrpProfile = "";
	private String userShared = "N";
	private String queryId = "";
	
	public int getVisionId() {
		return visionId;
	}
	public void setVisionId(int visionId) {
		this.visionId = visionId;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getUserLoginID() {
		return userLoginID;
	}
	public void setUserLoginID(String userLoginID) {
		this.userLoginID = userLoginID;
	}
	public String getUserGroup() {
		return userGroup;
	}
	public void setUserGroup(String userGroup) {
		this.userGroup = userGroup;
	}
	public String getUserProfile() {
		return userProfile;
	}
	public void setUserProfile(String userProfile) {
		this.userProfile = userProfile;
	}

	public String getWriteFlag() {
		return writeFlag;
	}

	public void setWriteFlag(String writeFlag) {
		this.writeFlag = writeFlag;
	}

	public String getPrivateFlag() {
		return privateFlag;
	}

	public void setPrivateFlag(String privateFlag) {
		this.privateFlag = privateFlag;
	}

	public String getUserGrpProfile() {
		return userGrpProfile;
	}

	public void setUserGrpProfile(String userGrpProfile) {
		this.userGrpProfile = userGrpProfile;
	}

	public String getUserShared() {
		return userShared;
	}

	public void setUserShared(String userShared) {
		this.userShared = userShared;
	}

	public String getQueryId() {
		return queryId;
	}

	public void setQueryId(String queryId) {
		this.queryId = queryId;
	}
}
