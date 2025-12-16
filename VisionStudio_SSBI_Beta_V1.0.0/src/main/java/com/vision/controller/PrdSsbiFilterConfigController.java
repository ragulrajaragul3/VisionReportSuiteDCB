package com.vision.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.vision.exception.ExceptionCode;
import com.vision.exception.JSONExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.Constants;
import com.vision.vb.DashboardVb;
import com.vision.vb.MenuVb;
import com.vision.vb.PrdSsbiFilterConfigVb;
import com.vision.vb.ReportFilterVb;
import com.vision.wb.PrdSsbiFilterConfigWb;

@RestController
@RequestMapping("prdFilterConfig")
//@Api(value = "prdFilterConfig", description = "Prd Ssbi Filter Config")
public class PrdSsbiFilterConfigController{
	@Autowired
	PrdSsbiFilterConfigWb prdFilterConfigWb;
	
	
	/*-------------------------------------Prd Ssbi Filter Config SCREEN PAGE LOAD------------------------------------------*/
	@GetMapping("/pageLoadValues")
	//@ApiOperation(value = "Page Load Values", notes = "Page Load Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> pageOnLoad() {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			MenuVb menuVb = new MenuVb();
			menuVb.setActionType(Constants.CLEAR);
			ArrayList arrayList = prdFilterConfigWb.getPageLoadValues();
			jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION, "Page Load Values", arrayList);
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}

	/*------------------------------------Prd Ssbi Filter Config - FETCH HEADER RECORDS-------------------------------*/
	@RequestMapping(path = "/getAllQueryResults", method = RequestMethod.POST)
	//@ApiOperation(value = "Get All Query Results",notes = "Fetch all the existing records from the table",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getAllQueryResults(@RequestBody PrdSsbiFilterConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			
			vObject.setActionType(Constants.QUERY);
			ExceptionCode exceptionCode = prdFilterConfigWb.getAllQueryPopupResult(vObject);
			//System.out.println("Query End : "+(new Date()).toString());
			jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION, "Query Results", exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}	
	}
	@PostMapping("/getQueryDetails")
	//@ApiOperation(value = "Get Query Details",notes = "Get Query Details",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> queryDetails(@RequestBody PrdSsbiFilterConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			vObject.setActionType(Constants.QUERY);
			ExceptionCode  exceptionCode= prdFilterConfigWb.getQueryResults(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(), exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}	
	}
	
	/*-------------------------------------MODIFY Prd Ssbi Filter Config------------------------------------------*/
	@RequestMapping(path = "/savePrdFilterConfig", method = RequestMethod.POST)
	//@ApiOperation(value = "Save Prd Ssbi Filter Config", notes = "Save Prd Ssbi Filter Config Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> modify(@RequestBody List<PrdSsbiFilterConfigVb> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
			vObject.setActionType(Constants.ADD);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdFilterConfigWb.modifyRecord(exceptionCode, vObjects);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}

	/*-------------------------------------DELETE Prd Ssbi Filter Config------------------------------------------*/
	@PostMapping("/deletePrdFilterConfig")
	//@ApiOperation(value = "Delete Prd Ssbi Filter Config", notes = "Delete existing Prd Ssbi Filter Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> delete(@RequestBody List<PrdSsbiFilterConfigVb> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
			vObject.setActionType(Constants.DELETE);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdFilterConfigWb.deleteRecord(exceptionCode, vObjects);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	
	@PostMapping("/approvePrdFilterConfig")
	//@ApiOperation(value = "Approve Prd Ssbi Filter Config", notes = "Approve existing Prd Ssbi Filter Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> bulkApprove(@RequestBody List<PrdSsbiFilterConfigVb> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
			vObject.setActionType(Constants.APPROVE);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdFilterConfigWb.bulkApprove(vObjects, vObject);
			String errorMessage= exceptionCode.getErrorMsg().replaceAll("- Approve -", "- Bulk Approve -");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMessage,
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	@RequestMapping(path = "/rejectPrdFilterConfig", method = RequestMethod.POST)
	//@ApiOperation(value = "Reject Prd Ssbi Filter Config", notes = "Reject existing Prd Ssbi Filter Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> bulkReject(@RequestBody List<PrdSsbiFilterConfigVb> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdSsbiFilterConfigVb vObject = new PrdSsbiFilterConfigVb();
			vObject.setActionType("Reject");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdFilterConfigWb.bulkReject(vObjects, vObject);
			String errorMessage= exceptionCode.getErrorMsg().replaceAll("- Reject -", "- Bulk Reject -");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMessage,
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}	
	
	@PostMapping("/reviewPrdFilterConfig")
	//@ApiOperation(value = "Review Filter Config", notes = "Review Filter Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> review(@RequestBody PrdSsbiFilterConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			vObject.setActionType("Query");
			ExceptionCode exceptionCode = prdFilterConfigWb.reviewRecordNew(vObject);
			String errorMesss = exceptionCode.getErrorMsg().replaceAll("Query ", "Review");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMesss,
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}	
	/*-------------------------------------Save Group Filters------------------------------------------*/
	@PostMapping("/saveGroupedFilters")
	//@ApiOperation(value = "Save Grouped Filters", notes = "Save Grouped Filters", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> saveFilters(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Add");
			exceptionCode = prdFilterConfigWb.saveFilters(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*------------------------------------- Get Grouped Filter List------------------------------------------*/
	@PostMapping("/getGroupedFilterList")
	//@ApiOperation(value = "Get Grouped Filters List", notes = "Get Grouped Filters List", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getGroupedFilterList(@RequestBody ReportFilterVb dObj) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			ExceptionCode exceptionCode = prdFilterConfigWb.getGroupedFilters(dObj);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------get Individual Filters------------------------------------------*/
	@PostMapping("/getIndividualFilterConfig")
	//@ApiOperation(value = "GET FILTERS", notes = "get Exisiting Filters", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getExistingFilters(@RequestBody PrdSsbiFilterConfigVb dObj) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			ExceptionCode exceptionCode = prdFilterConfigWb.getIndividualFilters(dObj);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------Prd Query Config SCREEN PAGE LOAD------------------------------------------*/
	@GetMapping("/generateFilterRefCode")
	//@ApiOperation(value = "Generate Filter Ref Code", notes = "Generate Filter Ref Code", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> generateFilterRefCode() {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			MenuVb menuVb = new MenuVb();
			menuVb.setActionType("query");
			ExceptionCode exceptionCode = prdFilterConfigWb.generateFilterRefCode();
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------DELETE Prd Filters------------------------------------------*/
	@PostMapping("/deleteGroupedFilters")
	//@ApiOperation(value = "Delete Prd Grouped Filter ", notes = "Delete existing Prd Ssbi Filter Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> deleteGroupedFilters(@RequestBody DashboardVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Delete");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdFilterConfigWb.deleteGroupedFilters(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
}
