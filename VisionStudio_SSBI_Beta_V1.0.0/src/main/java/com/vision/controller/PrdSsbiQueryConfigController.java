package com.vision.controller;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.xml.sax.SAXException;

import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.exception.JSONExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.MenuVb;
import com.vision.vb.PrdQueryConfig;
import com.vision.vb.VcForQueryReportFieldsVb;
import com.vision.vb.VcForQueryReportFieldsWrapperVb;
import com.vision.vb.VcForQueryReportVb;
import com.vision.wb.PrdSsbiDesignQueryConfigWb;
import com.vision.wb.PrdSsbiQueryConfigWb;

@RestController
@RequestMapping("prdQueryConfig")
//@Api(value = "prdQueryConfig", description = "Prd Query Config")
public class PrdSsbiQueryConfigController{
	@Autowired
	PrdSsbiQueryConfigWb prdQueryConfigWb;
	
	@Autowired
	PrdSsbiDesignQueryConfigWb prdDesignQueryWb;
	/*-------------------------------------Prd Query Config SCREEN PAGE LOAD------------------------------------------*/
	@GetMapping("/pageLoadValues")
	//@ApiOperation(value = "Page Load Values", notes = "Load AT/NT Values on screen load", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> pageLoadValues() {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			MenuVb menuVb = new MenuVb();
			menuVb.setActionType("Clear");

			ArrayList arrayList = prdQueryConfigWb.getPageLoadValues();

			jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION, "Page Load Values", arrayList);
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}

	/*------------------------------------Prd Query Config - FETCH HEADER RECORDS-------------------------------*/
	@PostMapping("/getAllQueryResults")
	//@ApiOperation(value = "Get All Records ",notes = "Fetch all the existing records from the table",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> getAllQueryResults(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			vObject.setActionType("Query");
			//System.out.println("Query Start : "+(new Date()).toString());
			ExceptionCode exceptionCode = prdQueryConfigWb.getAllQueryPopupResult(vObject);
			//System.out.println("Query End : "+(new Date()).toString());
			jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION, "Query Results", exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}	
	}
	/*------------------------------------Prd Query Config - Get Query Details-------------------------------*/
	@PostMapping("/getQueryDetails")
	//@ApiOperation(value = "Get Query Details",notes = "Get Query Details",response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> queryDetails(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode  = null;
		try{
			vObject.setActionType("Query");
			ExceptionCode  exceptionCode= prdQueryConfigWb.getQueryResults(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(), exceptionCode.getResponse(),exceptionCode.getOtherInfo(),exceptionCode.getRequest());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}catch(RuntimeCustomException rex){
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}	
	}
	/*-------------------------------------ADD Prd Query Config------------------------------------------*/
	@PostMapping("/addPrdQueryConfig")
	//@ApiOperation(value = "Add Prd Query Config", notes = "Add Prd Query Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> add(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Add");
			exceptionCode = prdQueryConfigWb.insertRecord(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	/*-------------------------------------MODIFY Prd Query Config------------------------------------------*/
	@PostMapping("/modifyPrdQueryConfig")
	//@ApiOperation(value = "Modify Prd Query Config", notes = "Modify Prd Query Config Values", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> modify(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Modify");
			exceptionCode = prdQueryConfigWb.modifyRecord(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}

	/*-------------------------------------DELETE Prd Query Config------------------------------------------*/
	@PostMapping("/deletePrdQueryConfig")
	//@ApiOperation(value = "Delete Prd Query Config", notes = "Delete existing Prd Query Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> delete(@RequestBody List<PrdQueryConfig> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdQueryConfig vObject = new PrdQueryConfig();
			vObject.setActionType("Delete");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdQueryConfigWb.deleteRecord(exceptionCode,vObjects);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	
	/*-------------------------------------Bulk Approve Prd Query Config------------------------------------------*/
	@PostMapping("/bulkApprovePrdQueryConfig")
	//@ApiOperation(value = "Approve Prd Query Config", notes = "Approve existing Prd Query Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> bulkApprove(@RequestBody List<PrdQueryConfig> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdQueryConfig vObject = new PrdQueryConfig();
			vObject.setActionType("Approve");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdQueryConfigWb.bulkApprove(vObjects, vObject);
			String errorMessage= exceptionCode.getErrorMsg().replaceAll("- Approve -", "- Bulk Approve -");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMessage,
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	/*-------------------------------------Bulk Reject Prd Query Config------------------------------------------*/
	@PostMapping("/bulkRejectPrdQueryConfig")
	//@ApiOperation(value = "Reject Prd Query Config", notes = "Reject Prd Query Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> bulkReject(@RequestBody List<PrdQueryConfig> vObjects) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			PrdQueryConfig vObject = new PrdQueryConfig();
			vObject.setActionType("Reject");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdQueryConfigWb.bulkReject(vObjects, vObject);
			String errorMessage= exceptionCode.getErrorMsg().replaceAll("- Reject -", "- Bulk Reject -");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMessage,
					exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}	
	
	@PostMapping("/reviewPrdQueryConfig")
	//@ApiOperation(value = "Review Query Config", notes = "Review Query Config", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> review(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		try {
			vObject.setActionType("Query");
			ExceptionCode exceptionCode = prdQueryConfigWb.reviewRecordNew(vObject);
			String errorMesss = exceptionCode.getErrorMsg().replaceAll("Query ", "Review");
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), errorMesss,
					exceptionCode.getResponse(), exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	@PostMapping("/validateQuery")
	//@ApiOperation(value = "Validate Query", notes = "Validate Query", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> validateQuery(@RequestBody PrdQueryConfig vObject) {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			vObject.setActionType("Query");
			exceptionCode.setOtherInfo(vObject);
			exceptionCode = prdQueryConfigWb.validateQuery(vObject);
			jsonExceptionCode = new JSONExceptionCode(exceptionCode.getErrorCode(), exceptionCode.getErrorMsg(),exceptionCode.getResponse(),exceptionCode.getOtherInfo());
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	/*-------------------------------------SAVE REPORT SERVICE-------------------------------------------*/
	@PostMapping(path = "/saveDesignQuery")
	//@ApiOperation(value = "Adding/Saving designed query", notes = "Save the Design Query ", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> saveReport(@RequestBody VcForQueryReportFieldsWrapperVb vObjectMain) throws DataAccessException, SAXException {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode=new ExceptionCode();
		try {
			PrdQueryConfig prdQueryConfig = new PrdQueryConfig();
			prdQueryConfig.setActionType("Add");
			VcForQueryReportVb dObj = vObjectMain.getMainModel();
			if(ValidationUtil.isValid(dObj.getReportId()) || !dObj.isNewRecord()){
				prdQueryConfig.setActionType("Modify");
			}
			prdQueryConfig = vObjectMain.getPrdQueryConfigDet();
			int intCurrentUserId = CustomContextHolder.getContext().getVisionId();
			if("MODIFY".equalsIgnoreCase(prdQueryConfig.getActionType())) {
				if(prdQueryConfig.getMaker() != intCurrentUserId) {
					exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
					exceptionCode.setErrorMsg("Unable to Modify this record , as it was created by another user");
					jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg(),exceptionCode.getOtherInfo(),vObjectMain);
					return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
				}
			}
			//Pavithra
			/*
			 * exceptionCode = prdQueryConfigWb.doValidate(prdQueryConfig);
			 * if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){ jsonExceptionCode
			 * = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION,
			 * exceptionCode.getErrorMsg(),exceptionCode.getOtherInfo(),vObjectMain); return
			 * new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK); }
			 */
			Set<String> uniqueTableIdSet = new HashSet<String>();
			
			for(VcForQueryReportFieldsVb rCReportFieldsVb: vObjectMain.getReportFields()) {
				if(ValidationUtil.isValid(rCReportFieldsVb.getTabelId())) {
					uniqueTableIdSet.add(rCReportFieldsVb.getTabelId());
				}
			}
			String str = vObjectMain.getMainModel().getSelect();
			str = str.replaceAll(String.valueOf((char) 160), " ");
			vObjectMain.getMainModel().setSelect(str);
			vObjectMain.getMainModel().setBaseTableId(prdDesignQueryWb.returnBaseTableId(vObjectMain.getMainModel().getCatalogId()));
			/*if(!ValidationUtil.isValid(vObjectMain.getMainModel().getTableName()))
			exceptionCode = prdDesignQueryWb.executeCatalogQuery(vObjectMain, uniqueTableIdSet.stream().collect(Collectors.toList()), false, true,false);
			else {
				exceptionCode.setErrorCode(1);
			}*/
			exceptionCode.setErrorCode(1);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				String hashArray[] = vObjectMain.getHashArray();
				if(hashArray!=null && hashArray.length>0) {
					String hashValueArray[] = vObjectMain.getHashValueArray();
					
					StringBuffer hashScript = new StringBuffer();
					int index = 0;
					for (String hashVar : hashArray) {
						hashScript.append("{"+hashVar+":#CONSTANT$@!"+hashValueArray[index]+"#}");
						index++;
					}
					vObjectMain.getMainModel().setHashVariableScript(String.valueOf(hashScript));
				}
				//check pavithra
				//String query = exceptionCode.getResponse1().toString();
				//prdQueryConfig.setQueryProc(query);
				exceptionCode = prdDesignQueryWb.saveReport(vObjectMain,prdQueryConfig);
				if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
					jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg(),exceptionCode.getOtherInfo(),vObjectMain);
				} else {
					jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION,"Query Config Saved Successfully" ,exceptionCode,vObjectMain);
				}
			} else {
				jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg(),exceptionCode.getOtherInfo(),vObjectMain);
			}
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
	/*-------------------------------------EXECUTE REPORT SERVICE-------------------------------------------*/
	@PostMapping("/execute")
	//@ApiOperation(value = "Execute designed Query Report", notes = "Load Design Query ", response = ResponseEntity.class)
	public ResponseEntity<JSONExceptionCode> executeReport(@RequestBody VcForQueryReportFieldsWrapperVb vObjectMain) throws DataAccessException, SAXException {
		JSONExceptionCode jsonExceptionCode = null;
		ExceptionCode exceptionCode=null;
		String str ="";
		try {
			Set<String> uniqueTableIdSet = new HashSet<String>();
			
			/*vObjectMain.getMainModel().setQueryType("M");
			vObjectMain.getMainModel().setSelect("SELECT DISTINCT RA_Product_Transactions.Country AS Country , RA_Product_Transactions.LE_Book AS LE_Book , "
					+ "RA_Product_Transactions.Contract_Balance_Lcy AS Contract_Balance_Lcy FROM RA_Product_Transactions RA_Product_Transactions");
			*/
			 str = vObjectMain.getMainModel().getSelect();
			 str = str.replaceAll(String.valueOf((char) 160), " ");
 //.replace("``", " ");//.replaceAll("[^a-zA-Z0-9]", " ");  
			/* str = str.replace("\\", "");//.replaceAll("[^a-zA-Z0-9]", " ");  
			str= str.replace(" ", "  ");//.replaceAll("[^a-zA-Z0-9]", " ");  
			String str1=str;*/
			vObjectMain.getMainModel().setSelect(str);
			
			if(!"M".equalsIgnoreCase(vObjectMain.getMainModel().getQueryType())) {
				for(VcForQueryReportFieldsVb rCReportFieldsVb: vObjectMain.getReportFields()) {
					if(ValidationUtil.isValid(rCReportFieldsVb.getTabelId())){
						uniqueTableIdSet.add(rCReportFieldsVb.getTabelId());
					}
				}
				for(VcForQueryReportFieldsVb Obj : vObjectMain.getReportFields()) {
					Obj.setAlias(Obj.getAlias().replaceAll(" ", "_"));
				}
				vObjectMain.getMainModel().setBaseTableId(prdDesignQueryWb.returnBaseTableId(vObjectMain.getMainModel().getCatalogId()));
			}
			exceptionCode = prdDesignQueryWb.executeCatalogQuery(vObjectMain, uniqueTableIdSet.stream().collect(Collectors.toList()), true, false,false);
			
			if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
				jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg(),exceptionCode.getResponse(),vObjectMain);
			} else {
				jsonExceptionCode = new JSONExceptionCode(Constants.SUCCESSFUL_OPERATION,"Table Executed Successfully" ,exceptionCode,vObjectMain);//.getResponse()
			}
		
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		} catch (RuntimeCustomException rex) {
			jsonExceptionCode = new JSONExceptionCode(Constants.ERRONEOUS_OPERATION, rex.getMessage(), "");
			return new ResponseEntity<JSONExceptionCode>(jsonExceptionCode, HttpStatus.OK);
		}
	}
}
