package com.vision.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.vision.exception.ExceptionCode;
import com.vision.exception.JSONExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.Constants;
import com.vision.vb.PrdSsbiTemplateConfigVb;
import com.vision.wb.PrdSsbiTemplateConfigWb;

@RestController
@RequestMapping("prdTemplateConfig")
//@Api(value = "prdTemplateConfig", description = "Prd Ssbi Template Config")
public class PrdSsbiTemplateConfigController{
	@Autowired
	PrdSsbiTemplateConfigWb prdTemplateConfigWb;

	/*------------------------------------Template Config List-------------------------------*/
	@GetMapping("/getAllTemplates")
	//@ApiOperation(value = "Get All Templates List",notes = "Fetch all the existing records from the table",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getAllQueryResults() {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			PrdSsbiTemplateConfigVb vObject = new PrdSsbiTemplateConfigVb();
			vObject.setActionType(Constants.QUERY);
			ExceptionCode exceptionCode = prdTemplateConfigWb.getAllTemplatesList(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}	
	}
	/*-------------------------------------Add Template Config------------------------------------------*/
	@RequestMapping(path = "/addPrdTemplateConfig", method = RequestMethod.POST)
	//@ApiOperation(value = "Add Prd Ssbi Template Config", notes = "Save Prd Ssbi Template Config Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> add(@RequestBody PrdSsbiTemplateConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType(Constants.ADD);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdTemplateConfigWb.addTemplateConfig(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------Modify Template Config------------------------------------------*/
	@PostMapping("/modifyPrdTemplateConfig")
	//@ApiOperation(value = "Modify Prd Ssbi Template Config", notes = "Modify Prd Ssbi Template Config Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> modify(@RequestBody PrdSsbiTemplateConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType(Constants.MODIFY);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdTemplateConfigWb.modifyTemplateConfig(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------Delete Template Config------------------------------------------*/
	@PostMapping("/deletePrdTemplateConfig")
	//@ApiOperation(value = "Delete Prd Ssbi Template Config", notes = "Delete Prd Ssbi Template Config Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> delete(@RequestBody PrdSsbiTemplateConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType(Constants.DELETE);
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdTemplateConfigWb.deleteTemplateConfig(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------Generate Template Id------------------------------------------*/
	@GetMapping("/getTemplateId")
	//@ApiOperation(value = "Generate the Template Id", notes = "Generate the Max Template Id based on the Template Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getTemplateId() {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = prdTemplateConfigWb.generateTemplateId();
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
	/*-------------------------------------Generate Template Id------------------------------------------*/
	@PostMapping("/getTemplateDetails")
	//@ApiOperation(value = "Generate the Template Id", notes = "Generate the Max Template Id based on the Template Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getTemplateDetails(@RequestBody PrdSsbiTemplateConfigVb vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			exceptionCode = prdTemplateConfigWb.getTemplateDetails(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.EXPECTATION_FAILED);
		}
	}
}
