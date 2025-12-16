package com.vision.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vision.exception.ExceptionCode;
import com.vision.exception.JSONExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.Constants;
import com.vision.vb.DashboardTabVb;
import com.vision.vb.DashboardVb;
import com.vision.vb.LevelOfDisplayUserVb;
import com.vision.vb.MenuVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.wb.PrdSsbiDashboardConfigWb;




@RestController
@RequestMapping("dashboardConfig")
//@Api(value = "dashboardConfig", description = "Dashboard Config")
public class PrdSsbiDashboardConfigController {
	@Autowired
	PrdSsbiDashboardConfigWb dashboardConfigWb;
	
	/*-------------------------------------SSBI Dashboard Config Page Load Values------------------------------------------*/
	@GetMapping("/pageLoadValues")
	//@ApiOperation(value = "Page Load Values", notes = "Load AT/NT Values on screen load", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> pageOnLoad() {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			MenuVb menuVb = new MenuVb();
			menuVb.setActionType("Clear");
			ArrayList arrayList = dashboardConfigWb.getPageLoadValues();
			jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION, "Page Load Values", arrayList);
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*-------------------------------------Save Dashboards------------------------------------------*/
	@PostMapping("/saveDashboard")
	//@ApiOperation(value = "Save Dashboard", notes = "Save Dashboards", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> add(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode(); 
		try {
			//vObject.setActionType("Add");
			exceptionCode = dashboardConfigWb.saveDashboard(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}


	/*-------------------------------------get Columns from the MetaData------------------------------------------*/
	@PostMapping("/getColumnsForQueryId")
	//@ApiOperation(value = "get Columns from the Query Id", notes = "get Columns from the Query Id", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getExistingFilters(@RequestBody PrdQueryConfig dObj) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			ExceptionCode exceptionCode = dashboardConfigWb.getColumnsList(dObj);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo(),exceptionCode.getRequest());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*------------------------------------Prd Query Config - FETCH HEADER RECORDS-------------------------------*/
	@PostMapping("/getQueryConfigList")
	//@ApiOperation(value = "Get All query Config List",notes = "Fetch all the existing records from the table",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getAllQueryResults(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			vObject.setActionType("Query");
			ExceptionCode exceptionCode = dashboardConfigWb.getAllQueryConfigList(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(), exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}	
	}
	/*------------------------------------Fetch All SSBI Dashboards List-------------------------------*/
	@PostMapping("/getAllSsbiDashboardsList")
	//@ApiOperation(value = "Get All Ssbi Dashboards List", notes = "Fetch all the existing records from the table", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getAllQueryResults(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			vObject.setActionType("Query");
			ExceptionCode exceptionCode = dashboardConfigWb.getAllQueryPopupResult(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*------------------------------------- get Dashboard Details------------------------------------------*/
	@PostMapping("/getDashboardDetails")
	//@ApiOperation(value = "Load Dashboard Detail", notes = "Dashboard Detail and Tab detail", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getDashboardDetail(@RequestBody DashboardVb dObj) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			dObj.setActionType("Clear");
			exceptionCode = dashboardConfigWb.getDashboardDetail(dObj);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*------------------------------------- Publish Dashboard------------------------------------------*/
	@PostMapping("/publishDashboard")
	//@ApiOperation(value = "Publish Dashboard", notes = "Publish Dashboard", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> PublishDashboard(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Add");
			exceptionCode = dashboardConfigWb.publishDashboard(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*------------------------------------- Reject Dashboard Config------------------------------------------*/
	@PostMapping("/rejectSsbiDashboardConfig")
	//@ApiOperation(value = "Reject Dashboard", notes = "Reject Dashboard Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> reject(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Reject");
			exceptionCode = dashboardConfigWb.rejectDashboardConfig(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*------------------------------------- Delete Dashboard Config------------------------------------------*/
	@PostMapping("/deleteSsbiDashboardConfig")
	//@ApiOperation(value = "Delete Dashboard", notes = "Delete Dashboard Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> delete(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("delete");
			exceptionCode = dashboardConfigWb.deleteDashboardConfig(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*-------------------------------------Get List of Available Charts------------------------------------------*/
	@GetMapping("/getChartList")
	//@ApiOperation(value = "Get List of Available Charts", notes = "Get List of Available Charts", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getChartList() {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = dashboardConfigWb.getChartList();
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}

	/*------------------------------------- Get Chart Attributes------------------------------------------*/
	@GetMapping("/getChartAttributes")
	//@ApiOperation(value = "Get Chart Attributes", notes = "Get Chart Attributes", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getChartAttributes() {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = dashboardConfigWb.getChartAttributes();
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------GET DASHBOARD FOLDERS------------------------------------------*/
	@GetMapping("/getDashboardFoldersList")
	//@ApiOperation(value = "Get Dasshboard Folders List",notes = "Get List of Dashboard Folders",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getDashboardList(){
		JSONExceptionCode jsonExceptionCode  = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			exceptionCode = dashboardConfigWb.getDashboardFoldersList();
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(),exceptionCode.getErrorMsg(), exceptionCode.getResponse(),exceptionCode.getOtherInfo(),exceptionCode.getRequest());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}	
	}
	/*-------------------------------------Save Dashboard Tab Themes------------------------------------------*/
	@PostMapping("/saveDashboardTabTheme")
	//@ApiOperation(value = "save User Def Theme for Dashboard",notes = "save User Def Theme for Dashboard",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> saveThemesForDashboard(@RequestBody DashboardTabVb vObject){
		JSONExceptionCode jsonExceptionCode  = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try{
			vObject.setActionType("Add");
			exceptionCode = dashboardConfigWb.saveDashboardTheme(vObject) ;
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(),exceptionCode.getErrorMsg(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}	
	}
	@PostMapping("/getUserGroupProfile")
	//@ApiOperation(value = "User Group Profile Listing", notes = "Returns list of user group, profile and users List from profile privileges", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getUserGroupProfile(@RequestParam("dashboardId") String dashboardId) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = dashboardConfigWb.getUserGroupProfile(dashboardId);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(),exceptionCode.getErrorMsg(),exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-----------------------------------------Share Dashboard------------------------------------------------------------------------------------*/
	@PostMapping("/shareDashboard")
	//@ApiOperation(value = "share Dashboard", notes = "share Dashboard", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> shareDashboard(@RequestBody List<LevelOfDisplayUserVb> usersVbList) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = dashboardConfigWb.shareDashboardConfigs(usersVbList);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(),exceptionCode.getErrorMsg(),exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
}
