package com.vision.wb;

import java.awt.Color;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.IndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.context.ServletContextAware;

import com.vision.dao.CommonDao;
import com.vision.dao.DesignAnalysisExportDao;
import com.vision.exception.ExceptionCode;
import com.vision.util.CommonUtils;
import com.vision.util.Constants;
import com.vision.util.ExcelExportUtil;
import com.vision.util.ValidationUtil;
import com.vision.vb.VcForQueryReportFieldsVb;
import com.vision.vb.VcForQueryReportFieldsWrapperVb;
import com.vision.vb.XmlJsonUploadVb;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class DesignAnalysisExportWb implements ServletContextAware {

	@Autowired
    ResourceLoader resourceLoader;
	
	@Autowired
	DesignAnalysisWb designAnalysisWb;
	
	@Autowired
	DesignAnalysisExportDao designAnalysisExportDao;
	
	@Autowired
	CommonDao commonDao;
	
	private ServletContext servletContext;
	
	public static Logger logger = LoggerFactory.getLogger(ReportsWb.class);
	
	@Override
	public void setServletContext(ServletContext arg0) {
		servletContext = arg0;
	}
	@Value("${app.databaseType}")
	 private String databaseType;
	
	@Value("${app.serverType}")
	 private String serverType;
	/*@Autowired
	ExcelExportUtil excelExportUtil;*/
	
	//private final String EXCEL_FILE_PATH = commonDao.findVisionVariableValue("SSBI_EXPORT_EXCEL_PATH");
	private static final String IMG_PATH = System.getenv("SSBI_EXPORT_IMAGE_PATH");
	
	public ExceptionCode generateExcel(VcForQueryReportFieldsWrapperVb vObject) throws FileNotFoundException, IOException {
		ExceptionCode exceptionCode = new ExceptionCode();
		BufferedInputStream in= null;
		FileOutputStream fos = null;
		try {
			String title = ValidationUtil.isValid(vObject.getMainModel().getReportDescription())?vObject.getMainModel().getReportDescription().trim():"Exported Data";
			String dataViewName; //temporary table name that contains data to write into the excel
			String dataSheetName = ValidationUtil.isValid(vObject.getMainModel().getReportId())?vObject.getMainModel().getReportId():"Data";
			
			XSSFWorkbook wb = new XSSFWorkbook();
			Sheet indexSheet = wb.createSheet("Summary");
			Sheet dataSheet = wb.createSheet("Report");
			/*InputStream is = null;
			Resource resource = resourceLoader
					.getResource("classpath:" + File.separator + "images" + File.separator + "Product_Logo.png");
			is = resource.getInputStream();
			InputStream is1 = null;
			resource = resourceLoader
					.getResource("classpath:" + File.separator + "images" + File.separator + "Bank_logo.PNG");
			is1 = resource.getInputStream();*/
//			String assetFolderUrl = servletContext.getRealPath("/WEB-INF/classes/images");
			String assetFolderUrl = commonDao.getAssetFolderUrl(servletContext);
			ExcelExportUtil.createCatalogIndex(vObject, indexSheet, wb,assetFolderUrl);

			Set<String> uniqueTableIdSet = new HashSet<String>();
			
			for(VcForQueryReportFieldsVb rCReportFieldsVb: vObject.getReportFields()) {
				if(ValidationUtil.isValid(rCReportFieldsVb.getTabelId())){
					uniqueTableIdSet.add(rCReportFieldsVb.getTabelId());
				}
			}
			
			vObject.getMainModel().setBaseTableId(designAnalysisWb.returnBaseTableId(vObject.getMainModel().getCatalogId()));
			exceptionCode = designAnalysisWb.executeCatalogQuery(vObject, uniqueTableIdSet.stream().collect(Collectors.toList()), false, false,true);
			if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				dataViewName = String.valueOf(exceptionCode.getResponse());
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(exceptionCode.getErrorMsg());
				return exceptionCode;
			}
//			Get a Table with data to write into sheet - End
			if (ValidationUtil.isValid(dataViewName)) {
				if ("M".equalsIgnoreCase(vObject.getMainModel().getQueryType())) {
					List<VcForQueryReportFieldsVb> fieldslst = designAnalysisWb.designAnalysisDao.getTempTableColInfo(dataViewName);
					vObject.setReportFields(fieldslst);
				}
			}
			
//			Get query with display format included (Scaling, Number Format, Date Format...) & Header row with scaling labels - Start
			exceptionCode = formQueryToExecute(vObject, dataViewName);
			List returnList = (List) exceptionCode.getResponse();
			List<XmlJsonUploadVb> headerNameList = (List<XmlJsonUploadVb>) returnList.get(0);
			List<XmlJsonUploadVb> columnNameList = (List<XmlJsonUploadVb>) returnList.get(1);
			String executableQuery = (String) returnList.get(2);
			String orderByStr = (String) returnList.get(3);
			String selectvar = (String) returnList.get(4).toString();
			String fromTable = (String) returnList.get(5);
			
//			Get query with display format included (Scaling, Number Format, Date Format...) & Header row with scaling labels - End
			/* 
			 * Column autowidth is done at Column header loop 
			 * So data must be set before the header loop
			 * */
			ArrayList colTypes = new ArrayList();
			
			for(VcForQueryReportFieldsVb obj : vObject.getReportFields()) {
				if (ValidationUtil.isValid(obj.getDisplayFlag()) && "Y".equalsIgnoreCase(obj.getDisplayFlag())) {
                    colTypes.add(obj.getColDisplayType());
                }
			}
			String orderBy = ValidationUtil.isValid(orderByStr)?" ORDER BY "+orderByStr:"";
			String query = executableQuery;
			int columnCount = headerNameList.size();
			Map<Integer,Integer> columnWidths = new HashMap<Integer,Integer>(columnCount);
			for(int loopCnt= 0; loopCnt < columnCount; loopCnt++){
				columnWidths.put(Integer.valueOf(loopCnt), Integer.valueOf(-1));
			}
			String tmpTable = String.valueOf("TMP"+System.currentTimeMillis());
			ExceptionCode excepCreateTable = designAnalysisExportDao.createTempTable(tmpTable,query);
			if(excepCreateTable.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(excepCreateTable.getErrorMsg());
				return exceptionCode;
			}
			int recordCount = (int)excepCreateTable.getResponse();
			
			String maxRecord = commonDao.findVisionVariableValue("PRD_CATALOG_EXPORT_MAXROW");
			int maxdowload = ValidationUtil.isValid(maxRecord)?Integer.parseInt(maxRecord):100000;
			
			if (recordCount >= maxdowload) {
			    exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			    exceptionCode.setErrorMsg("More than "+maxRecord+" rows present, Use CSV to export.");
			    designAnalysisExportDao.deleteTempTable(tmpTable);
			    return exceptionCode;
			}
			
			int batchSize = 5000;
			int batchCount = (recordCount/batchSize)+1;
			Boolean applyStyle = true;
			if(batchCount > 10) {
				applyStyle = false;
			}
			StringBuffer paginationSQL = new StringBuffer();
			
			for (int batchIndex = 1; batchIndex <= batchCount; batchIndex++) {
				int startIndex = (batchIndex == 1) ? 0 : ((batchIndex - 1) * batchSize);// 0//1000
				int lastIndex = startIndex + batchSize;// 1000//2000
				String sortColStr = "";
				if (ValidationUtil.isValid(orderByStr))
					sortColStr = orderByStr.trim();
				else {
					if ("ORACLE".equalsIgnoreCase(databaseType)) {
						sortColStr = "( NULL )";
					} else if ("MSSQL".equalsIgnoreCase(databaseType)) {
						sortColStr = "(SELECT NULL)";
					}
				}
				paginationSQL = new StringBuffer("SELECT * FROM ( " + "SELECT * FROM ( "
						+ "SELECT rowtemp.*, ROW_NUMBER() OVER(ORDER BY " + sortColStr + ") AS num "
						+ "FROM (SELECT * FROM " + tmpTable + ") rowtemp " + ") TEMP " + "WHERE num <= "
						+ lastIndex + ") T1 " + "WHERE num > " + startIndex + " ORDER BY NUM");
				String xmlData = designAnalysisExportDao.formXMLDataForGidWithQuery(String.valueOf(paginationSQL),
						colTypes, columnCount);
				designAnalysisExportDao.wrideDataForGidWithQuery(dataSheet, wb, xmlData, colTypes, columnCount,
						startIndex, columnWidths, applyStyle);
			}
			Row row = dataSheet.createRow(0);
			int colCount = 0;
			int ctr=0;
			//System.out.println(new Date()+"Form Headers.. ");
			for(XmlJsonUploadVb headerVb:headerNameList) {
				Cell cell = row.createCell(colCount);
				String colHeader = ValidationUtil.isValid(columnNameList.get(ctr).getData())?columnNameList.get(ctr).getData().replaceAll("\\_", " "):headerVb.getData();
				cell.setCellStyle(setHeaderCellStyle(wb,vObject.getApplicationTheme()));
				if(headerVb.getProperty()!=null &&  headerVb.getProperty().get("colScaleFormatLabel")!=null) {
					String colScaleFormatLabel = String.valueOf(headerVb.getProperty().get("colScaleFormatLabel"));
					if(ValidationUtil.isValid(colScaleFormatLabel)) {
						cell.setCellValue(colHeader+" "+colScaleFormatLabel);
					} else {
						cell.setCellValue(colHeader);
					}
				} else {
					cell.setCellValue(colHeader);
				}
				columnWidths.put(ctr,(int)designAnalysisExportDao.getColumnWidth(cell, null, true, columnWidths.get(ctr)));
				ctr++;
				//dataSheet.autoSizeColumn(colCount);
				
				colCount++;
			}
			//System.out.println(new Date()+"Form Headers Completed.. ");
			dataSheet.createFreezePane(0, 1);
			int noOfSheets = wb.getNumberOfSheets();
			for(int a =1 ;a < noOfSheets;a++) {
				dataSheet = (XSSFSheet) wb.getSheetAt(a);
				int loopCount = 0;
				for(loopCount=0; loopCount < columnCount;loopCount++){
					dataSheet.setColumnWidth(loopCount, columnWidths.get(loopCount));
				}
			}
			//System.out.println(new Date()+"Column Widths set completion.. ");
			
			designAnalysisExportDao.deleteTempTable(tmpTable);
			String EXCEL_FILE_PATH = "";
			//System.out.println(new Date()+"Temp Table Deleted. ");
			if ("JBOSS".equalsIgnoreCase(serverType))
				EXCEL_FILE_PATH = commonDao.getFilePath("PRD_TMP_PATH", true);
				//commonDao.findVisionVariableValue("PRD_TMP_PATH");
			else
				EXCEL_FILE_PATH = commonDao.getFilePath("java.io.tmpdir", false);
//				System.getProperty("java.io.tmpdir");
			//Write the Excel file
			String fileName = EXCEL_FILE_PATH+title+".xlsx";
			File lFile = new File(fileName);
			if(lFile.exists()){
				lFile.delete();
			}
			lFile.createNewFile();
			//System.out.println(new Date()+"Creating File in directory. ");
			FileOutputStream fileOut = null;
			fileOut = new FileOutputStream(lFile);
			//System.out.println(new Date()+"Write to the File. ");
			wb.write(fileOut);
			fileOut.close();
			//System.out.println(new Date()+"Write completed ");
			exceptionCode.setResponse(EXCEL_FILE_PATH + title+".xlsx");
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch(IOException ioex){
			ioex.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(ioex.getMessage());
		} catch(Exception e){
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	
	
	// Common Method Start
	
	private void drawImageToSheet(XSSFWorkbook workbook, Sheet sheet, String imageName, int startCol, int endCol, int startRow, int endRow, boolean applicationImage) throws IOException {
		InputStream imageInputStream = null;
//		applicationImage =false;
		if (applicationImage) {
			Resource resource = resourceLoader
					.getResource("classpath:" + File.separator + "images" + File.separator + imageName);
			imageInputStream = resource.getInputStream();
		} else {
			imageInputStream = new FileInputStream(IMG_PATH + imageName);
		}
		byte[] logoBytes = IOUtils.toByteArray(imageInputStream);
		int logoPictureIdx = workbook.addPicture(logoBytes, Workbook.PICTURE_TYPE_PNG);
		imageInputStream.close();
		CreationHelper logoHelper = workbook.getCreationHelper();
		Drawing logoDrawing = sheet.createDrawingPatriarch();
		ClientAnchor logoAnchor = logoHelper.createClientAnchor();
		logoAnchor.setCol1(startCol);
		logoAnchor.setRow1(startRow);
		logoAnchor.setCol2(endCol);
		logoAnchor.setRow2(endRow);
		Picture logoPict = logoDrawing.createPicture(logoAnchor, logoPictureIdx);
	}
	
	private void applyRegionBorder(CellRangeAddress cellRangeAddress, XSSFWorkbook workbook, Sheet sheet) {
		RegionUtil.setBorderTop(BorderStyle.THIN, cellRangeAddress, sheet);
		RegionUtil.setBorderLeft(BorderStyle.THIN, cellRangeAddress, sheet);
		RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress, sheet);
		RegionUtil.setBorderBottom(BorderStyle.THIN, cellRangeAddress, sheet);
	}
	
	private CellStyle setTitleCellStyle(XSSFWorkbook workbook) {
		/* create font */
		XSSFFont font = workbook.createFont();
		font.setFontHeightInPoints((short) 15);
		font.setFontName("Calibri");
		font.setColor(IndexedColors.DARK_BLUE.getIndex());
		font.setBold(true);
		font.setItalic(false);
		/* Create cell style */
		CellStyle style = workbook.createCellStyle();
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		/* Setting font to style */
		style.setFont(font);
		style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		return style;
	}
	
	private static CellStyle setHeaderCellStyle(Workbook workbook,String appTheme) {
		/* create font */
		Font font = workbook.createFont();
		font.setColor(IndexedColors.WHITE.index);
		font.setBold(true);
		font.setFontName("Calibri");
		font.setFontHeightInPoints((short)10);
		font.setItalic(false);
		/*byte[] pinkClr = { (byte) 230, (byte) 184, (byte) 183 };
		XSSFColor pinkXClor = new XSSFColor(pinkClr);*/
		
		/* Create cell style */
		XSSFCellStyle style = (XSSFCellStyle)workbook.createCellStyle();
		style.setAlignment(HorizontalAlignment.CENTER);
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		/* Setting font to style */
		style.setFont(font);
		// style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		//Cell Border Color for Data Cell
		byte[] pinkClr = { (byte) 230, (byte) 184, (byte) 183 };
		XSSFColor pinkXClor = new XSSFColor(new Color(230,184,183), colorMap);

		//Header Color
		Color sunoidaPinkClr= ExcelExportUtil.getRGBForCatalog(appTheme);
		//byte[] sunoidaPinkClr = { (byte) 177, (byte) 24, (byte) 124 };
		XSSFColor sunoidaPinkXClr = new XSSFColor(sunoidaPinkClr, colorMap);
		//XSSFColor sunoidaPinkXClr = new XSSFColor(sunoidaPinkClr);   
		style.setFillForegroundColor(sunoidaPinkXClr);
		style.setBorderBottom(BorderStyle.THIN);
	    style.setBorderRight(BorderStyle.THIN);
	    style.setBottomBorderColor(IndexedColors.WHITE.index);
	    style.setRightBorderColor(IndexedColors.WHITE.index);
		return style;
	}
	// Common Method End
	
	// Form a query to extract data from temporary "dataview" with number format, scaling format and date format conditions to write into the file
	// Also return the headers with scaling labels to write to the file ("headerNameList")
	public ExceptionCode formQueryToExecute(VcForQueryReportFieldsWrapperVb vcForQueryReportFieldsWrapperVb, String dataViewName) {

		ExceptionCode exceptionCode = new ExceptionCode();
		List<XmlJsonUploadVb> columnNameList = new ArrayList<XmlJsonUploadVb>();
		List<XmlJsonUploadVb> headerNameList = new ArrayList<XmlJsonUploadVb>();
		try {

			StringBuffer selectStr = new StringBuffer(" ");
			for(VcForQueryReportFieldsVb reportsObj : vcForQueryReportFieldsWrapperVb.getReportFields()) {
			
				if(ValidationUtil.isValid(reportsObj.getDisplayFlag()) && reportsObj.getDisplayFlag().equals("N")) {
					continue;
				}

				String colDisplayType = reportsObj.getColDisplayType();
				String scalingFlag = reportsObj.getScalingFlag();
				String scalingFormat = String.valueOf(reportsObj.getScalingFormat());
				String numberFormat = reportsObj.getNumberFormat();
				String decimalFlag = reportsObj.getDecimalFlag();
				String decimalCount = String.valueOf(reportsObj.getDecimalCount());
				
				String columnAlias = reportsObj.getAlias();
								
				Map<String, Object> propertyMap = new HashMap<String, Object>();
				propertyMap.put("colDisplayType",(colDisplayType.equalsIgnoreCase("C") || colDisplayType.equalsIgnoreCase("N"))?"M":"D");
				String colScaleFormatLabel = "";
				if(("N".equalsIgnoreCase(colDisplayType) || "C".equalsIgnoreCase(colDisplayType)) && "y".equalsIgnoreCase(scalingFlag) && ValidationUtil.isValid(scalingFormat)) {
					switch(scalingFormat) {
						case "1000":
							colScaleFormatLabel = "(Thousands)";
							break;
						case "1000000":
							colScaleFormatLabel = "(Millions)";
							break;
						case "1000000000":
							colScaleFormatLabel = "(Billions)";
							break;
						case "1000000000000":
							colScaleFormatLabel = "(Trillions)";
							break;
					}
				}
				propertyMap.put("colScaleFormatLabel",colScaleFormatLabel);
				propertyMap.put("colDisplayType",colDisplayType);
				columnNameList.add(new XmlJsonUploadVb(columnAlias, propertyMap));
				headerNameList.add(new XmlJsonUploadVb(reportsObj.getColName(), propertyMap));
				
				if(ValidationUtil.isValid(reportsObj.getOperator()) && !"null".equalsIgnoreCase(reportsObj.getOperator())
						&& ("sum".equalsIgnoreCase(reportsObj.getOperator()) || "max".equalsIgnoreCase(reportsObj.getOperator())
		                || "min".equalsIgnoreCase(reportsObj.getOperator()) || "avg".equalsIgnoreCase(reportsObj.getOperator()) 
		                || "count".equalsIgnoreCase(reportsObj.getOperator())) ) {
							
							/* Aggrigation already applied in the temp table. So, no configured aggrigation needs to be included here*/
							
//							selectStr.append("TO_CHAR("+aggFunction+"("+columnAlias+") /"+scalingFormat+", '999,999,999,999.90') "+columnAlias+", ");
							String tempColumn = "("+"T"+"."+columnAlias+")";
							if ("y".equalsIgnoreCase(scalingFlag)) {
								tempColumn = tempColumn+"/"+scalingFormat;
							}
							if("y".equalsIgnoreCase(numberFormat)) {
								if("y".equalsIgnoreCase(decimalFlag)) {
									String decimalFormat = CommonUtils.returnDecimalFormat(decimalCount);
									if("ORACLE".equalsIgnoreCase(databaseType))
										tempColumn = "trim(TO_CHAR("+tempColumn+", '999,999,999,999,999,999,990."+decimalFormat+"'))";
									else if("MSSQL".equalsIgnoreCase(databaseType))
										tempColumn = "LTRIM(RTRIM(FORMAT("+tempColumn+", 'N"+decimalCount+"')))";

								} else {
									if("ORACLE".equalsIgnoreCase(databaseType))
										tempColumn = "trim(TO_CHAR("+tempColumn+", '999,999,999,999,999,999,990'))";
									else if("MSSQL".equalsIgnoreCase(databaseType))
										tempColumn = "LTRIM(RTRIM(FORMAT("+tempColumn+", '###,###,###,###')))";
								}
							}
							selectStr.append(tempColumn+" "+columnAlias+", ");
		/*					isGroupByEnabled = true;
		*/				} else {
								String tempColumn = "T"+"."+columnAlias;
								if ("y".equalsIgnoreCase(scalingFlag)) {
									tempColumn = tempColumn+"/"+scalingFormat;
								}
								if("y".equalsIgnoreCase(numberFormat)) {
									if("y".equalsIgnoreCase(decimalFlag)) {
										String decimalFormat = CommonUtils.returnDecimalFormat(decimalCount);
										if("ORACLE".equalsIgnoreCase(databaseType))
											tempColumn = "trim(TO_CHAR("+tempColumn+", '999,999,999,999,999,999,990."+decimalFormat+"'))";
										else if("MSSQL".equalsIgnoreCase(databaseType))
											tempColumn = "LTRIM(RTRIM(FORMAT("+tempColumn+", 'N"+decimalCount+"')))";

									} else {
										if("ORACLE".equalsIgnoreCase(databaseType))
											tempColumn = "trim(TO_CHAR("+tempColumn+", '999,999,999,999,999,999,990'))";
										else if("MSSQL".equalsIgnoreCase(databaseType))
											tempColumn = "LTRIM(RTRIM(FORMAT("+tempColumn+", '###,###,###,###')))";
									}
								}
								if((ValidationUtil.isValid(reportsObj.getColDisplayType()) && ( "d".equalsIgnoreCase(reportsObj.getColDisplayType())) )){
									//TO_DATE("+filterVb.getColumnName()+",'DD-MON-RRRR')
//									selectStr.append("FORMAT("+tempColumn+",'"+reportsObj.getDynamicDateFormat()+"')" +columnAlias+", ");
									selectStr.append(reportsObj.getDateFormattingSyntax().replaceAll("#VALUE#", tempColumn)+" "+columnAlias+", ");
								}
								else {	
								selectStr.append(tempColumn+" "+columnAlias+", ");
						     }
		              }
			}
			String selectvar = selectStr.substring(0, (selectStr.length()-2));
			

			String orderBy = vcForQueryReportFieldsWrapperVb.getMainModel().getOrderBy();
			
			String executableQuery = "SELECT "+selectvar+" FROM  "+dataViewName+" T";
			
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
			List returnList = new ArrayList();
			returnList.add(headerNameList);
			returnList.add(columnNameList);
			returnList.add(String.valueOf(executableQuery));
			returnList.add(String.valueOf((ValidationUtil.isValid(orderBy) && orderBy.length()>0)?orderBy:""));
			returnList.add(selectStr);
			returnList.add(dataViewName);
			exceptionCode.setResponse(returnList);
		} catch(Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public ExceptionCode generateCsv(VcForQueryReportFieldsWrapperVb vObject)
			throws FileNotFoundException, IOException {
		ExceptionCode exceptionCode = new ExceptionCode();
		String csvSeparator = ",";
		String lineSeparator = "\n";
		FileWriter fw = null;
		PrintWriter out = null;
		try {
			String title = ValidationUtil.isValid(vObject.getMainModel().getReportDescription())
					? vObject.getMainModel().getReportDescription().trim()
					: "Exported Data";
			String dataViewName; // temporary table name that contains data to write into the csv
			Set<String> uniqueTableIdSet = new HashSet<String>();
			for (VcForQueryReportFieldsVb rCReportFieldsVb : vObject.getReportFields()) {
				if (ValidationUtil.isValid(rCReportFieldsVb.getTabelId())) {
					uniqueTableIdSet.add(rCReportFieldsVb.getTabelId());
				}
			}
			vObject.getMainModel().setBaseTableId(designAnalysisWb.returnBaseTableId(vObject.getMainModel().getCatalogId()));
			exceptionCode = designAnalysisWb.executeCatalogQuery(vObject, uniqueTableIdSet.stream().collect(Collectors.toList()), false, false,true);
			//vObject.getMainModel()
					//.setBaseTableId(designAnalysisWb.returnBaseTableId(vObject.getMainModel().getCatalogId()));
			//exceptionCode = designAnalysisWb.executeCatalogQuery(vObject,    
					//uniqueTableIdSet.stream().collect(Collectors.toList()), false, false, true); 
			if (exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
				dataViewName = String.valueOf(exceptionCode.getResponse());
			} else {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(exceptionCode.getErrorMsg());
				return exceptionCode;
			}
			if (ValidationUtil.isValid(dataViewName)) {
				if ("M".equalsIgnoreCase(vObject.getMainModel().getQueryType())) {
					List<VcForQueryReportFieldsVb> fieldslst = designAnalysisWb.designAnalysisDao.getTempTableColInfo(dataViewName);
					vObject.setReportFields(fieldslst);
				}
			}
			exceptionCode = formQueryToExecute(vObject, dataViewName);
			List returnList = (List) exceptionCode.getResponse();
			List<XmlJsonUploadVb> headerNameList = (List<XmlJsonUploadVb>) returnList.get(0);
			List<XmlJsonUploadVb> columnNameList = (List<XmlJsonUploadVb>) returnList.get(1);
			String executableQuery = (String) returnList.get(2);
			String orderByStr = (String) returnList.get(3);
			ArrayList colTypes = new ArrayList();
			for (VcForQueryReportFieldsVb obj : vObject.getReportFields()) {
				/* out.print(csvSeparator); */
				if (ValidationUtil.isValid(obj.getDisplayFlag()) && "Y".equalsIgnoreCase(obj.getDisplayFlag())) {
                    colTypes.add(obj.getColDisplayType());
                }
			}
			String orderBy = ValidationUtil.isValid(orderByStr) ? " ORDER BY " + orderByStr : "";
			String query = executableQuery;
			int columnCount = headerNameList.size();
			
			String tmpTable = String.valueOf("TMP" + System.currentTimeMillis());
			if (!ValidationUtil.isValid(tmpTable)) {
				tmpTable = ("Vision_Catalog_Report");
			}
			
			ExceptionCode excepCreateTable = designAnalysisExportDao.createTempTable(tmpTable,query);
			if(excepCreateTable.getErrorCode() == Constants.ERRONEOUS_OPERATION) {
				exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
				exceptionCode.setErrorMsg(excepCreateTable.getErrorMsg());
				return exceptionCode;
			}
			int recordCount = (int)excepCreateTable.getResponse();
			int batchSize = 10000;
			int batchCount = (recordCount / batchSize) + 1;
			
			//System.out.println("Record Count[" + recordCount + "] Total Batch Size[" + batchSize+ "] Total Batch Count[" + batchCount + "]");
			StringBuffer paginationSQL = new StringBuffer();

			
			String CSV_FILE_PATH = "";
			//System.out.println(new Date() + "Temp Table Deleted. ");
			if ("JBOSS".equalsIgnoreCase(serverType))
				CSV_FILE_PATH = commonDao.getFilePath("PRD_TMP_PATH", true);
				//commonDao.findVisionVariableValue("PRD_TMP_PATH");
			else
				CSV_FILE_PATH = commonDao.getFilePath("java.io.tmpdir", false);
//				System.getProperty("java.io.tmpdir");
			// Write the Csv file
			String fileName = CSV_FILE_PATH + title + ".csv";  //existing
		//	String fileName = CSV_FILE_PATH + title + ".xlsx";//changed
			fw = new FileWriter(fileName);
			out = new PrintWriter(fw);
			int ctr = 0;
			//System.out.println(new Date() + "Form Headers.. ");
			for (XmlJsonUploadVb headerVb : headerNameList) {
				String colHeader = ValidationUtil.isValid(columnNameList.get(ctr).getData())
						? columnNameList.get(ctr).getData().replaceAll("\\_", " ")
						: headerVb.getData();
				if (headerVb.getProperty() != null && headerVb.getProperty().get("colScaleFormatLabel") != null) {
					String colScaleFormatLabel = String.valueOf(headerVb.getProperty().get("colScaleFormatLabel"));
					if (ValidationUtil.isValid(colScaleFormatLabel)) {
						out.print(colHeader + " " + colScaleFormatLabel);
						if ( (ctr+1) < headerNameList.size()) {
							out.print(csvSeparator);
						}
					} else {
						out.print(colHeader);
						if ( (ctr+1) < headerNameList.size()) {
							out.print(csvSeparator);
						}
						
					}
				} else {
					out.print(colHeader);
				}
				ctr++;
			}
			//System.out.println(new Date() + "Form Headers Completed.. ");
			out.print(lineSeparator); 
			
			for (int batchIndex = 1; batchIndex <= batchCount; batchIndex++) {
				int startIndex = (batchIndex == 1) ? 0 : ((batchIndex - 1) * batchSize);// 0//1000
				int lastIndex = startIndex + batchSize;// 1000//2000

				if ("ORACLE".equalsIgnoreCase(databaseType)) {
					paginationSQL = new StringBuffer("SELECT * FROM (");
					paginationSQL.append("SELECT temp.*, ROWNUM num FROM (");
					paginationSQL.append(tmpTable);
					paginationSQL.append(") temp where ROWNUM <= " + (lastIndex));
					paginationSQL.append(orderBy);
					paginationSQL.append(") WHERE num > " + startIndex);
				} else {
					paginationSQL = new StringBuffer(
							"SELECT * FROM (SELECT * FROM (select  rowtemp.*,ROW_NUMBER() OVER( ORDER BY "
									+ (ValidationUtil.isValid(orderByStr) ? orderByStr.trim() : "(SELECT NULL)")
									+ "  ) num from(" + " SELECT * FROM " + tmpTable + ") rowtemp) TEMP WHERE NUM <="
									+ (lastIndex) + ") T1 WHERE NUM>" + startIndex + " ORDER BY NUM");
				}
				//System.out.println(new Date() + "Start Index[" + startIndex + "] Last Index [" + lastIndex+ "] Forming Design Query ");
				String xmlData = designAnalysisExportDao.formXMLDataForGidWithQuery(String.valueOf(paginationSQL),
						colTypes, columnCount);
				//System.out.println(new Date() + "Start Index[" + startIndex + "] Last Index [" + lastIndex + "] Write Data  ");
				designAnalysisExportDao.writeDataToCSV(xmlData, out, csvSeparator, lineSeparator, colTypes);
				//System.out.println(new Date() + "Start Index[" + startIndex + "] Last Index [" + lastIndex + "] END------  ");
			}

			designAnalysisExportDao.deleteTempTable(tmpTable);

			out.close();
			//System.out.println(new Date() + "Write completed ");
			exceptionCode.setResponse(CSV_FILE_PATH + title + ".csv");
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		} catch (Exception e) {
			e.printStackTrace();
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public HttpServletResponse setFileResponse(ExceptionCode exceptionCode, String fileName, HttpServletResponse response) throws IOException {
		if(exceptionCode.getErrorCode() == Constants.SUCCESSFUL_OPERATION) {
			String excelPath = (String) exceptionCode.getResponse();
			File file = new File(excelPath);
			if (file.exists()) {
				/*	Identify file type with name
				 * 
				 * String mimeType = URLConnection.guessContentTypeFromName(file.getName());
				if (mimeType == null) {
					mimeType = "application/octet-stream";
				}*/
				String mimeType = "application/octet-stream";
				response.setContentType(mimeType);
				response.setHeader("Content-Disposition", String.format("inline; filename=\"" + fileName + "\""));
				response.setContentLength((int) file.length());
				InputStream inputStream = new BufferedInputStream(new FileInputStream(file));
				OutputStream outputStream = response.getOutputStream();
				FileCopyUtils.copy(inputStream, outputStream);
				
				outputStream.flush();
				outputStream.close();
				inputStream.close();
				file.delete();
				//System.out.println("DD100: controller success End");
			} else {
				response.sendError(Constants.ERRONEOUS_OPERATION, "File Not Found");
				//response.setStatus(Constants.ERRONEOUS_OPERATION, "File Not Found");
				//System.out.println("DD100: controller error End1");
			}
		} else {
			response.sendError(Constants.ERRONEOUS_OPERATION, "File Not Found");
			//response.setStatus(Constants.ERRONEOUS_OPERATION, "File Not Found");
			//System.out.println("DD100: controller error End2");
		}
		return response;
	}
	
	
}