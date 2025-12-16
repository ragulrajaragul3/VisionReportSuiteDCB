package com.vision.controller;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.vision.exception.ExceptionCode;
import com.vision.exception.RuntimeCustomException;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.DesignAnalysisVb;
import com.vision.vb.VcForQueryReportFieldsWrapperVb;
import com.vision.vb.VcForQueryReportVb;
import com.vision.wb.DesignAnalysisExportWb;
import com.vision.wb.DesignAnalysisWb;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/designAnalysisExport")
public class DesignAnalysisExportController {

	@Autowired
	DesignAnalysisWb designAnalysisWb;
	
	@Autowired
	DesignAnalysisExportWb designAnalysisExportWb;
	
	@SuppressWarnings("deprecation")
	@RequestMapping(value = "/download/{fileName:.+}", method = RequestMethod.POST)
	public HttpServletResponse downloadExcelExportResourc(HttpServletRequest request, HttpServletResponse response, @RequestBody VcForQueryReportFieldsWrapperVb vObjectMain, 
			@PathVariable("fileName") String fileName) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			DesignAnalysisVb vObject = new DesignAnalysisVb();
			vObject.setActionType("Download");
			exceptionCode = designAnalysisWb.doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				response.sendError(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg());
				//response.setStatus(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg());
				return response;
			}
			SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
			Date now = new Date();
			//System.out.println("Generate Excel Start : "+sdf.format(now.getTime()));
			fileName = ValidationUtil.isValid(vObjectMain.getMainModel().getReportDescription())?vObjectMain.getMainModel().getReportDescription().trim():"Exported Data";
			exceptionCode = designAnalysisExportWb.generateExcel(vObjectMain);
			//System.out.println("Generate Excel End : "+sdf.format(new Date().getTime()));
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				response = designAnalysisExportWb.setFileResponse(exceptionCode, fileName, response);
				response.setStatus(HttpServletResponse.SC_OK);
			}else{
				response.setStatus(404);
			}
			response.getWriter().write(exceptionCode.getErrorMsg());
			response.getWriter().flush();
			response.getWriter().close();
		}catch(RuntimeCustomException re){
			response.setStatus(404);
			try {
				response.getWriter().write((String)exceptionCode.getRequest());
				response.getWriter().flush();
				response.getWriter().close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}catch (Exception e) {
			return response;
		}
		return response;
	}
	
	@RequestMapping(value = "/downloadSavedReport/{fileName:.+}", method = RequestMethod.POST)
	public HttpServletResponse downloadSavedReportExcelExportResourc(HttpServletRequest request, HttpServletResponse response, @RequestBody VcForQueryReportFieldsWrapperVb vObjectMain, 
			@PathVariable("fileName") String fileName) throws IOException {
		
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			DesignAnalysisVb vObject = new DesignAnalysisVb();
			vObject.setActionType("Download");
			exceptionCode = designAnalysisWb.doValidate(vObject);
			if(exceptionCode!=null && exceptionCode.getErrorMsg()!=""){
				response.sendError(Constants.ERRONEOUS_OPERATION, exceptionCode.getErrorMsg());
				return response;
			}
			VcForQueryReportVb reportVb = vObjectMain.getMainModel();
			String applicationTheme = vObjectMain.getApplicationTheme();
			exceptionCode = designAnalysisWb.getReportDetailFromReportDefs(reportVb);
			VcForQueryReportFieldsWrapperVb wrapperVb = (VcForQueryReportFieldsWrapperVb) exceptionCode.getResponse();
			if(exceptionCode.getErrorCode()==Constants.SUCCESSFUL_OPERATION) {
				wrapperVb.setHashArray(vObjectMain.getHashArray());
				wrapperVb.setHashValueArray(vObjectMain.getHashValueArray());
				wrapperVb.getMainModel().setStartIndex(vObjectMain.getMainModel().getStartIndex());
				wrapperVb.getMainModel().setLastIndex(vObjectMain.getMainModel().getLastIndex());
			}
			wrapperVb.getMainModel().setTableName(vObjectMain.getMainModel().getTableName());
			String title = ValidationUtil.isValid(wrapperVb.getMainModel().getReportDescription())?wrapperVb.getMainModel().getReportDescription().trim():"Exported Data";
			wrapperVb.setApplicationTheme(applicationTheme);
			exceptionCode = designAnalysisExportWb.generateExcel(wrapperVb);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				response = designAnalysisExportWb.setFileResponse(exceptionCode, title, response);
			}else if(exceptionCode.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				response.setStatus(404);
				response.getWriter().write(exceptionCode.getErrorMsg());
				response.getWriter().flush();
				response.getWriter().close();
			} else {
				response.sendError(Constants.ERRONEOUS_OPERATION, "File Not Found");
			}
		} catch (IOException e) {
			e.printStackTrace();
			response.sendError(Constants.ERRONEOUS_OPERATION, e.getMessage());
		}
		return response;
	}
	@RequestMapping(value = "/downloadSavedCsv/{fileName:.+}", method = RequestMethod.POST)
	public HttpServletResponse downloadCsvExportResourc(HttpServletRequest request, HttpServletResponse response,
			@RequestBody VcForQueryReportFieldsWrapperVb vObjectMain, @PathVariable("fileName") String fileName) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			VcForQueryReportVb reportVb = vObjectMain.getMainModel();
			String applicationTheme = vObjectMain.getApplicationTheme();
			exceptionCode = designAnalysisWb.getReportDetailFromReportDefs(reportVb);
			VcForQueryReportFieldsWrapperVb WrapperVb = (VcForQueryReportFieldsWrapperVb) exceptionCode.getResponse();
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				WrapperVb.setHashArray(vObjectMain.getHashArray());
				WrapperVb.setHashValueArray(vObjectMain.getHashValueArray());
				WrapperVb.getMainModel().setStartIndex(vObjectMain.getMainModel().getStartIndex());
				WrapperVb.getMainModel().setLastIndex(vObjectMain.getMainModel().getLastIndex());
			}
			WrapperVb.getMainModel().setTableName(vObjectMain.getMainModel().getTableName());
			String title = ValidationUtil.isValid(WrapperVb.getMainModel().getReportDescription())
					? WrapperVb.getMainModel().getReportDescription().trim()
					: "Exported Data";
			WrapperVb.setApplicationTheme(applicationTheme);
			exceptionCode = designAnalysisExportWb.generateCsv(WrapperVb);
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				response = designAnalysisExportWb.setFileResponse(exceptionCode, title, response);
			} else {
				response.sendError(Constants.ERRONEOUS_OPERATION, "File Not Found");
			}
		} catch (IOException e) {
			e.printStackTrace();
			try {
				response.sendError(Constants.ERRONEOUS_OPERATION, e.getMessage());
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}
		return response;

	}
	@SuppressWarnings("deprecation")
	@RequestMapping(value = "/downloadCsv/{fileName:.+}", method = RequestMethod.POST)
	public HttpServletResponse downloadCsv(HttpServletRequest request, HttpServletResponse response, @RequestBody VcForQueryReportFieldsWrapperVb vObjectMain, 
			@PathVariable("fileName") String fileName) {
		//System.out.println("DD1: controller Start");
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
			Date now = new Date();
			//System.out.println("Generate Csv Start : "+sdf.format(now.getTime()));
			fileName = ValidationUtil.isValid(vObjectMain.getMainModel().getReportDescription())?vObjectMain.getMainModel().getReportDescription().trim():"Exported Data";
			exceptionCode = designAnalysisExportWb.generateCsv(vObjectMain);
			//System.out.println("Generate Csv End : "+sdf.format(new Date().getTime()));
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				response = designAnalysisExportWb.setFileResponse(exceptionCode, fileName, response);
				response.setStatus(HttpServletResponse.SC_OK);
			}else{
				response.setStatus(404);
			}
			response.getWriter().write(exceptionCode.getErrorMsg());
			response.getWriter().flush();
			response.getWriter().close();
		}catch(RuntimeCustomException re){
			response.setStatus(404);
			try {
				response.getWriter().write((String)exceptionCode.getRequest());
				response.getWriter().flush();
				response.getWriter().close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}catch (Exception e) {
			return response;
		}
		return response;
	}
	
}
