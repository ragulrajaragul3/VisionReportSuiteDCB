package com.vision.dao;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerFactoryConfigurationError;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.SheetUtil;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.IndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.vision.exception.ExceptionCode;
import com.vision.util.Constants;
import com.vision.util.ValidationUtil;
import com.vision.vb.WidgetDesignVb;

@Component
public class DesignAnalysisExportDao extends AbstractDao<WidgetDesignVb>{
	
	@SuppressWarnings("unchecked")
	public String formXMLDataForGidWithQuery(String query,ArrayList colTypes, int columnCount) {
		return getJdbcTemplate().query(String.valueOf(query), new ResultSetExtractor<String>() {
			@Override
			public String extractData(ResultSet rs) throws SQLException, DataAccessException {
				StringBuffer resultStrBuf = new StringBuffer();
				resultStrBuf.append("<tableData>");
				while(rs.next()) {
					resultStrBuf.append("<tableRow>");
					for(int colIndex = 0;colIndex<=(columnCount-1);colIndex++) {  
						String value = rs.getString(colIndex+1);
						if(value == null) value="";
						value =value.replaceAll("\\\\","@-@");
						//value =value.replaceAll("`",""); 
						value = value.replace("!","");
						value = value.replace("!!","");
						value = value.replace("~","");
						value = StringEscapeUtils.escapeXml(value);
						resultStrBuf.append("<c"+colIndex+">"+value+"</c"+colIndex+">");
					}
					resultStrBuf.append("</tableRow>");
				}
				resultStrBuf.append("</tableData>");
				String str2 = resultStrBuf.toString().replaceAll("@-@","/");
				StringBuffer str3 = new StringBuffer(str2);
				return StringEscapeUtils.unescapeJava(str3.toString());
			}
		});
	}
	public String writeDataToCSV(String xmlData, PrintWriter out, String csvSeparator, String lineSeparator, ArrayList colTypes ){
		try {
	
			xmlData = xmlData.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			NumberFormat fromat = new DecimalFormat("0000000000000000.000000");
			// Using factory get an instance of document builder
			DocumentBuilder db = dbf.newDocumentBuilder();
			// InputStream is = new ByteArrayInputStream(xmlData.getBytes());
			InputStream is = new ByteArrayInputStream(xmlData.getBytes("UTF-8"));
			// parse using builder to get DOM representation of the XML file
			Document dom = db.parse(is);
			Element docEle = dom.getDocumentElement();
			NodeList nl = docEle.getElementsByTagName("tableRow");
			//System.out.println(docEle.getElementsByTagName("tableRow"));
			if (nl != null && nl.getLength() > 0) {
				for (int i = 0; i < nl.getLength(); i++) {
					Element el = (Element) nl.item(i);
					NodeList ncl = el.getChildNodes();
					for (int loopCount = 0; loopCount < ncl.getLength(); loopCount++) {
						Element el1 = (Element) ncl.item(loopCount);
						if ("formatType".equalsIgnoreCase(el1.getNodeName())) {
							continue;
						}

						if (!"N".equalsIgnoreCase((String) ((java.util.List) colTypes).get(loopCount))) {
							String value = "";
							if (ValidationUtil.isValid(el1.getFirstChild())) {
								if(ValidationUtil.isValid(el1.getFirstChild().getNodeValue())) {
									value = el1.getFirstChild().getNodeValue().toString();
									
									if (value.contains(",")) {
										//System.out.println(el1.getFirstChild().getNodeValue() + "firstchild");
										out.print("\"" + value + "\"");
									} else {
										if (ValidationUtil.isValid(out)) {
											out.print(value);
										}
									}
									if (ncl.getLength() != (loopCount + 1))
										out.print(csvSeparator);
								}
								
							} else {
								out.print("");
								if (ncl.getLength() != (loopCount + 1))
									out.print(csvSeparator);
							}
						} else {
							String value = "";
							if (el1.getFirstChild() != null) {
								value = el1.getFirstChild().getNodeValue();
								value = value.replaceAll(",", "");
								if (value != "") {
									
									try {
										Double value1 = Double.parseDouble(value);
										out.print((fromat.format(value1)));
									}catch (Exception e) {
										//System.out.println("Issue Value ---> ("+value+") ---> Loop count ---> ("+loopCount+")" );
										e.printStackTrace();
									}
								        	
									if (ncl.getLength() != (loopCount + 1))
										out.print(csvSeparator);
								}
							} else {
								out.print("");
								if (ncl.getLength() != (loopCount + 1))
									out.print(csvSeparator);
							}
						}
					}
					out.print(lineSeparator);
				}
			}
		} catch (TransformerFactoryConfigurationError e) {
			System.out.println("catch - TransformerFactoryConfigurationError  : "+e);
			e.printStackTrace();
		}catch(ParserConfigurationException pce) {
			System.out.println("catch - ParserConfigurationException  : "+pce);
			pce.printStackTrace();
		}catch(SAXException se) {
			System.out.println("catch - SAXException  : "+se);
			se.printStackTrace();
		}catch(IOException ioe) {
			System.out.println("catch - IOException  : "+ioe);
			ioe.printStackTrace();
		}
		return lineSeparator;
	}
	
	@SuppressWarnings("unchecked")
	public void wrideDataForGidWithQuery(Sheet sheet, XSSFWorkbook wb, String xmlData,ArrayList colTypes, int columnCount, 
			int rowStartIndex,Map<Integer,Integer> columnWidths,Boolean applyStyle) throws SAXException, IOException, ParserConfigurationException {
		Map<String, CellStyle> styleMap = null;
		int rowIndex = rowStartIndex+1;
		if(applyStyle) {
			styleMap = getStyleMapBasedOnCeelType(wb);
		}
		xmlData = xmlData.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		/* xmlData = xmlData.replaceAll("&amp;","&").replaceAll("&","&amp;");*/ 
		/*xmlData = xmlData.replaceAll("&amp;", "&");
		xmlData = xmlData.replaceAll("&", "&#38;");
		xmlData = xmlData.replaceAll("'", "&#39;");*/
		xmlData = removeNonAscii(xmlData);
		xmlData = removeNonPrintable(xmlData);
		xmlData = removeSomeControlChar(xmlData);
		xmlData = removeFullControlChar(xmlData);
		/* xmlData=escapeXmlCharacters(xmlData); */
		InputStream is = new ByteArrayInputStream(xmlData.getBytes(Charset.forName("UTF-8")));
		Document dom = db.parse(is);
		Element docEle = dom.getDocumentElement();
		NodeList nl = docEle.getElementsByTagName("tableRow");
		if(nl != null && nl.getLength() > 0) {
			//System.out.println(new Date()+"-"+new Date().getTime()+"nodeList ");
			for(int loopCnt = 0 ; loopCnt < nl.getLength();loopCnt++) {
				Row row = sheet.createRow(rowIndex);
				Element el = (Element)nl.item(loopCnt);
				NodeList ncl  = el.getChildNodes();
				for(int loopCount=0;loopCount<ncl.getLength();loopCount++){
					String cellType = colTypes.get(loopCount).toString();
					Element el1= (Element)ncl.item(loopCount);
					String cellValue = el1 != null && el1.getFirstChild() != null? el1.getFirstChild().getNodeValue().trim():"";//ValidationUtil.replaceComma(el1.getFirstChild().getNodeValue().trim()):"";
					cellValue = StringEscapeUtils.unescapeXml(cellValue);
					Cell cell = row.createCell(loopCount);
					if(cellType.equalsIgnoreCase("N")) {
						cell.setCellType(CellType.NUMERIC);
					    if(applyStyle)
					    	cell.setCellStyle(styleMap.get("N"));
					    if(!ValidationUtil.isValid(cellValue))cellValue="0";
					    cellValue = cellValue.replaceAll(",", "");
				        cell.setCellValue(Double.parseDouble(cellValue));
//						cell.setCellValue(cellValue);
					}else if(cellType.equalsIgnoreCase("C")){
						cell.setCellType(CellType.NUMERIC);
					    if(applyStyle)
					    	cell.setCellStyle(styleMap.get("C"));
					    if(!ValidationUtil.isValid(cellValue))cellValue="0";
					    cellValue = cellValue.replaceAll(",", "");
						cell.setCellValue(Integer.parseInt(cellValue));
					}else {
						 if(applyStyle)
							 cell.setCellStyle(styleMap.get("O"));
					    cell.setCellValue(cellValue);
					}
					if(applyStyle)
						columnWidths.put(loopCount,(int)getColumnWidth(cell, null, true, columnWidths.get(loopCount)));
				}
				rowIndex++;
			}
		}
	}
	private static CellStyle setDataCellStyle(Workbook workbook,String colType) {
		/* create font */
		Font font = workbook.createFont();
		font.setColor(IndexedColors.BLACK.index);
		font.setBold(false);
		font.setFontName("Calibri");
		font.setFontHeightInPoints((short)10);
		font.setItalic(false);
		/*byte[] pinkClr = { (byte) 230, (byte) 184, (byte) 183 };
		XSSFColor pinkXClor = new XSSFColor(pinkClr);*/
		
		/* Create cell style */
		XSSFCellStyle style = (XSSFCellStyle)workbook.createCellStyle();
		if("N".equalsIgnoreCase(colType) || "C".equalsIgnoreCase(colType)) {
			style.setAlignment(HorizontalAlignment.RIGHT);
		}else {
			style.setAlignment(HorizontalAlignment.LEFT);
		}
		
		style.setVerticalAlignment(VerticalAlignment.CENTER);
		/* Setting font to style */
		style.setFont(font);
		// style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		//Cell Border Color for Data Cell
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		XSSFColor pinkXClor = new XSSFColor(new Color(230, 184, 183), colorMap);

		//Header Color
		byte[] sunoidaPinkClr = { (byte) 177, (byte) 24, (byte) 124 };
		XSSFColor sunoidaPinkXClr = new XSSFColor(new Color(177, 24, 124), colorMap);

		style.setFillForegroundColor(IndexedColors.WHITE.index);
		style.setBorderBottom(BorderStyle.THIN);
	    style.setBorderRight(BorderStyle.THIN);
	    style.setBottomBorderColor(pinkXClor);
	    style.setRightBorderColor(pinkXClor);
		return style;
	}
	
private static Map<String, CellStyle> getStyleMapBasedOnCeelType(Workbook workbook) {
		
		Map<String, CellStyle> styleMap = new HashMap<String, CellStyle>();
		
		/* create font */
		Font font = workbook.createFont();
		font.setColor(IndexedColors.BLACK.index);
		font.setBold(false);
		font.setFontName("Calibri");
		font.setFontHeightInPoints((short)10);
		font.setItalic(false);
		
		//	Cell Border Color for Data Cell
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		XSSFColor pinkXClor = new XSSFColor(new Color(230,184,183), colorMap);
		//	Header Color
		byte[] sunoidaPinkClr = { (byte) 177, (byte) 24, (byte) 124 };
		XSSFColor sunoidaPinkXClr = new XSSFColor(new Color(177,24,124), colorMap);
		
		
		/* Cell style for Number */
		XSSFCellStyle numberStyle = (XSSFCellStyle)workbook.createCellStyle();
		numberStyle.setAlignment(HorizontalAlignment.CENTER);
		numberStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		/* Setting font to style */
		numberStyle.setFont(font);
		numberStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		numberStyle.setFillForegroundColor(IndexedColors.WHITE.index);
		numberStyle.setBorderBottom(BorderStyle.THIN);
	    numberStyle.setBorderRight(BorderStyle.THIN);
	    numberStyle.setBottomBorderColor(pinkXClor);
	    numberStyle.setRightBorderColor(pinkXClor);
	    numberStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat(BuiltinFormats.getBuiltinFormat(4)));
	    styleMap.put("N", numberStyle);
	    
	    numberStyle.setDataFormat((short)BuiltinFormats.getBuiltinFormat(BuiltinFormats.getBuiltinFormat(3)));
	    styleMap.put("C", numberStyle);
	    
	    /* Cell style for Text */
	    XSSFCellStyle textStyle = (XSSFCellStyle)workbook.createCellStyle();
		textStyle.setAlignment(HorizontalAlignment.LEFT);
		textStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		/* Setting font to style */
		textStyle.setFont(font);
		textStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		textStyle.setFillForegroundColor(IndexedColors.WHITE.index);
		textStyle.setBorderBottom(BorderStyle.THIN);
	    textStyle.setBorderRight(BorderStyle.THIN);
	    textStyle.setBottomBorderColor(pinkXClor);
	    textStyle.setRightBorderColor(pinkXClor);
	    
	    styleMap.put("O", textStyle);
	    
		return styleMap;
	}
	
	public void deleteTempTable(String tableName) {
		String sql = "";
		try {
			if("ORACLE".equalsIgnoreCase(databaseType))
				sql = "DROP TABLE "+tableName+" PURGE ";
			else if("MSSQL".equalsIgnoreCase(databaseType))
				sql = "DROP TABLE "+tableName;
			getJdbcTemplate().update(sql);
		}catch(Exception e) {
			e.printStackTrace();
		}
	}
	public static double getColumnWidth(Cell cell, Font font, boolean useMergedCells, double width){
        DataFormatter formatter = new DataFormatter();
        int defaultCharWidth = 5 ;//(int)layout.getAdvance();
        double cellWidth = SheetUtil.getCellWidth(cell, defaultCharWidth, formatter, useMergedCells);
        if (cellWidth != -1) {
        	cellWidth *= 256;
		    int maxColumnWidth = 255*256; // The maximum column width for an individual cell is 255 characters
		    if (cellWidth > maxColumnWidth) {
		    	cellWidth = maxColumnWidth;
		    }
		    width = Math.max(width, cellWidth);
		}
        return width;
    }
	public static String removeNonAscii(String str)
	{
	    return str.replaceAll("[^\\x00-\\x7F]", "");
	}

	public static String removeNonPrintable(String str) // All Control Char
	{
	    return str.replaceAll("[\\p{C}]", "");
	}

	public static String removeSomeControlChar(String str) // Some Control Char
	{
	    return str.replaceAll("[\\p{Cntrl}\\p{Cc}\\p{Cf}\\p{Co}\\p{Cn}]", "");
	}

	public static String removeFullControlChar(String str)
	{
	    return removeNonPrintable(str).replaceAll("[\\r\\n\\t]", "");
	} 
}
