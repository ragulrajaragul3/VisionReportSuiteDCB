package com.vision.util;

import java.awt.Color;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.BuiltinFormats;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.DataFormatter;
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
import org.apache.poi.ss.util.SheetUtil;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.IndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import com.itextpdf.text.Image;
import com.vision.authentication.CustomContextHolder;
import com.vision.exception.ExceptionCode;
import com.vision.vb.ColumnHeadersVb;
import com.vision.vb.ReportStgVb;
import com.vision.vb.ReportsVb;
import com.vision.vb.SingletonTileVb;
import com.vision.vb.VcForQueryReportFieldsWrapperVb;
import com.vision.vb.VisionUsersVb;

import javax.xml.bind.DatatypeConverter;

@Component
public class ExcelExportUtil {
	public static int MAX_FETCH_RECORDS = 3000;
	public static int CELL_STYLE_HEADER_CAP_COL = 0; //csHeaderCaptionCol
	public static int CELL_STYLE_MID_HEADER_CAP_COL = 1; //csMidHeaderCaptionCol
	public static int CELL_STYLE_HEADER_DATA_COL = 2; //csHeaderDataCol
	public static int CELL_STYLE_DETAILS_CAP_COL = 3; //csDataAlt1 - White back ground
	public static int CELL_STYLE_DETAILS_CAP_COL_ALT = 4; //csDataAlt2 -Cream back Ground
	public static int CELL_STYLE_DETAILS_DATA_COL = 5; //csDataAlt1Data - White back ground - For Numeric Fields
	public static int CELL_STYLE_DETAILS_DATA_COL_ALT = 6; //csDataAlt2Data -Cream back Ground - For Numeric Fields
	public static int CELL_STYLE_SUMMERY_CAP_COL = 7; //csSumary 
	public static int CELL_STYLE_SUMMERY_DATA_COL = 8; //csSumaryData - For Numeric Fields
	public static int CELL_STYLE_SUMMERY_CAP_COL_ALT = 9; //csSumaryAlt2 - Cream back Ground 
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT = 10; //csSumaryData - Cream back Ground  - For Numeric Fields
	public static int CELL_STYLE_TITLE_CAP = 11; // csTitleCaption - require for Scheduler
	public static int CELL_STYLE_PROMPTS = 12; // csPrompt - require for Scheduler
	public static int CELL_STYLE_HEADER_CAP_COL_TOP = 13; //csHeaderCaptionColTop
	
	public static int CELL_STYLE_SINGLETON_CAP_COL_TOP = 22;
	

	public static int CELL_STYLE_DETAILS_DATA_COL_COUNT = 14; //csDataAlt1Data - White back ground - For Numeric Fields (Non Decimals)
	public static int CELL_STYLE_DETAILS_DATA_COL_COUNT_ALT = 15; //csDataAlt2Data -Cream back Ground - For Numeric Fields (Non Decimals)
	public static int CELL_STYLE_SUMMERY_DATA_COL_COUNT = 16; //csSumaryData - For Numeric Fields (Non Decimals)
	public static int CELL_STYLE_SUMMERY_DATA_COL_COUNT_ALT = 17; //csSumaryData - Cream back Ground  - For Numeric Fields  (Non Decimals)
	public static int CELL_STYLE_TITLES = 18; //csSumaryData 
	public static int CELL_STYLE_REPORT_PROMPTS =19;
	public static int CELL_STYLE_REPORT_PROMPTS_CAP = 20;
	public static int  CELL_STYLE__END_CAPTION  = 21;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS = 22; //csDataAlt1Data - White back ground - For Positive Numeric Fields
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG = 23;
	
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC3 = 24;
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC4 = 25;
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC5 = 26;
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC6 = 27;
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC7 = 28;
	public static int CELL_STYLE_DETAILS_DATA_COL_DEC8 = 29;
	
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC3 = 30;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC4 = 31;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC5 = 32;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC6 = 33;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC7 = 34;
	public static int CELL_STYLE_DETAILS_DATA_COL_POS_DEC8 = 35;
	
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC3 = 36;
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC4 = 37;
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC5 = 38;
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC6 = 39;
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC7 = 40;
	public static int CELL_STYLE_DETAILS_DATA_COL_NEG_DEC8 = 41;
	
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC3 = 42;
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC4 = 43;
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC5 = 44;
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC6 = 45;
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC7 = 46;
	public static int CELL_STYLE_SUMMERY_DATA_COL_DEC8 = 47;
	
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC3 = 48;
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC4 = 49;
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC5 = 50;
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC6 = 51;
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC7 = 52;
	public static int CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC8 = 53;

	public static final String CAP_COL = "captionColumn";
	public static final String DATA_COL = "dataColumn";
	
	@Autowired
	static
    ResourceLoader resourceLoader;
	
	private static XSSFCellStyle createStyle(Workbook workBook, XSSFColor color, HorizontalAlignment allign, Font font, 
			String formatString, BorderStyle borderBottom, XSSFColor borderBottomColor){
		XSSFCellStyle style = (XSSFCellStyle)workBook.createCellStyle();
		style.setFillForegroundColor(color);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	    style.setAlignment(allign);
	    style.setFont(font);
	    if(formatString != null){
	    	DataFormat format = workBook.createDataFormat();
            //style.setDataFormat(format.getFormat("#,##0.0000"));
	    	style.setDataFormat((short)BuiltinFormats.getBuiltinFormat(formatString));
	    	
	    }
	    if(borderBottom != BorderStyle.NONE){
	    	style.setBorderBottom(borderBottom);
	    	style.setBorderRight(borderBottom);
	    	style.setBottomBorderColor(borderBottomColor);
	    	style.setRightBorderColor(borderBottomColor);
	    }
	    return style;
	}
	private static XSSFCellStyle createStyle(Workbook workBook, XSSFColor color, VerticalAlignment allign, Font font, 
			String formatString, BorderStyle borderBottom, XSSFColor borderBottomColor){
		XSSFCellStyle style = (XSSFCellStyle)workBook.createCellStyle();
		style.setFillForegroundColor(color);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	    style.setVerticalAlignment(allign);
	    style.setFont(font);
	    if(formatString != null){
	    	DataFormat format = workBook.createDataFormat();
            //style.setDataFormat(format.getFormat("#,##0.0000"));
	    	style.setDataFormat((short)BuiltinFormats.getBuiltinFormat(formatString));
	    	
	    }
	    if(borderBottom != BorderStyle.NONE){
	    	style.setBorderBottom(borderBottom);
	    	style.setBorderRight(borderBottom);
	    	style.setBottomBorderColor(borderBottomColor);
	    	style.setRightBorderColor(borderBottomColor);
	    }
	    return style;
	}
	private static XSSFCellStyle createStyleForDecimal(Workbook workBook, XSSFColor color, HorizontalAlignment allign, Font font, 
			String formatString, BorderStyle borderBottom, XSSFColor borderBottomColor){
		XSSFCellStyle style = (XSSFCellStyle)workBook.createCellStyle();
		style.setFillForegroundColor(color);
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	    style.setAlignment(allign);
	    style.setFont(font);
	    style.setDataFormat(workBook.createDataFormat().getFormat(formatString));
	    if(borderBottom != BorderStyle.NONE){
	    	style.setBorderBottom(borderBottom);
	    	style.setBorderRight(borderBottom);
	    	style.setBottomBorderColor(borderBottomColor);
	    	style.setRightBorderColor(borderBottomColor);
	    }
	    return style;
	}
	private static Font createFont(Workbook workBook, short colorIdx, Boolean fontWeight, String fontName, int heightInPoints){
		Font font = workBook.createFont();
		font.setColor(colorIdx);
		font.setBold(fontWeight);
		font.setFontName(fontName);
		font.setFontHeightInPoints((short)heightInPoints);
		return font;
	}
	private static Font createNewFont(Workbook workBook, Boolean fontWeight, String fontName, int heightInPoints){
		Font font = workBook.createFont();
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		XSSFColor rowClr = new XSSFColor(new Color(177, 24, 124), colorMap); //green
		font.setColor(rowClr.getIndexed());
		font.setBold(fontWeight);
		font.setFontName(fontName);
		font.setFontHeightInPoints((short)heightInPoints);
		return font;
	}
	public static Map<Integer, XSSFCellStyle> createStyles(Workbook workBook,String applicationTheme){
        Map<Integer, XSSFCellStyle> styles = new HashMap<Integer, XSSFCellStyle>();
		Font fontHeader = createFont(workBook, IndexedColors.WHITE.index, true, "Calibri", 10);
		Font fontData  = createFont(workBook, IndexedColors.BLACK.index, false, "Calibri", 10);
		Font fontSummary = createFont(workBook, IndexedColors.BLACK.index, true, "Calibri", 10);
		Font fontHeaderTitle = createFont(workBook, IndexedColors.GREEN.index, true, "Calibri", 10);
		Font fontDetails  = createFont(workBook, IndexedColors.WHITE.index, true, "Calibri", 10);
		Font fontPrompts  = createFont(workBook, IndexedColors.BLUE.index, true, "Calibri", 10);
		
		Font fontTotal  = createFont(workBook, IndexedColors.BLUE.index, true, "Calibri", 10);
		
		Font fontDataPositive  = createFont(workBook, IndexedColors.GREEN.index, false, "Calibri", 10);
		Font fontDataNegative  = createFont(workBook, IndexedColors.RED.index, false, "Calibri", 10);
		
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		/*byte[] greenClr = {(byte) 79, (byte) 98, (byte) 40};*/
	//	byte[] greenClr = {(byte) 3, (byte) 80, (byte) 122};
		XSSFColor greenXClor = new XSSFColor(new Color(0, 92, 140), colorMap);
		XSSFColor pinkXClor = new XSSFColor(new Color(230, 184, 183), colorMap);
		XSSFColor whiteClr = new XSSFColor();
	    whiteClr.setIndexed(IndexedColors.WHITE.index);
		XSSFColor creemXClor = new XSSFColor(new Color(205, 226, 236), colorMap);
		//Dark pink for Summary 
		XSSFColor blackClr = new XSSFColor(new Color(177, 19, 27), colorMap);
		
		XSSFColor DgreenXClor = new XSSFColor(new Color(54, 67, 27), colorMap);
		Color sunoidaPinkClr =  getRGB(applicationTheme,false); //{(byte) 177, (byte) 24, (byte) 124};
		//byte[] sunoidaPinkClr = {(byte) 177, (byte) 24, (byte) 124};
		XSSFColor sunoidaPinkXClr = new XSSFColor(sunoidaPinkClr, colorMap);
		//grey color
		XSSFColor lightGreyXColor = new XSSFColor(new Color(242, 244, 242), colorMap);
		
		XSSFColor blackcolor = new XSSFColor();
		blackcolor.setIndexed(IndexedColors.BLACK.index);
		XSSFColor greyXColor = new XSSFColor(new Color(214, 220, 214), colorMap);
		XSSFCellStyle csSingletonCaptionColTop = createStyle(workBook, sunoidaPinkXClr, HorizontalAlignment.LEFT, fontHeader, null,  BorderStyle.THIN, whiteClr); //For Multi headers reports
		
		XSSFCellStyle csHeaderCaptionColTop = createStyle(workBook, sunoidaPinkXClr, HorizontalAlignment.CENTER_SELECTION, fontHeader, null, BorderStyle.THIN , whiteClr); //For Multi headers reports
		XSSFCellStyle csHeaderCaptionCol =  createStyle(workBook, greenXClor, HorizontalAlignment.LEFT, fontHeader, null, BorderStyle.NONE, null);// For header
		XSSFCellStyle csMidHeaderCaptionCol =  createStyle(workBook, DgreenXClor, HorizontalAlignment.LEFT, fontHeader, null, BorderStyle.NONE , null);// For Mid header
	    XSSFCellStyle csDataAlt1 = createStyle(workBook, whiteClr, HorizontalAlignment.GENERAL,fontData, BuiltinFormats.getBuiltinFormat(0), BorderStyle.THIN, pinkXClor); //For Caption With background
	    XSSFCellStyle csDataAlt1Data =  createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor); //For Data With background
	    XSSFCellStyle csDataAlt2 =  createStyle(workBook, creemXClor, HorizontalAlignment.GENERAL, fontData, BuiltinFormats.getBuiltinFormat(0), BorderStyle.THIN, pinkXClor);//For Caption With out background
	    XSSFCellStyle csDataAlt2Data =  createStyle(workBook, creemXClor, HorizontalAlignment.RIGHT, fontData, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor);//For Data With out background
		XSSFCellStyle csHeaderDataCol = createStyle(workBook, greenXClor, HorizontalAlignment.RIGHT, fontHeader, null, BorderStyle.NONE , null);// For header Right Align
		XSSFCellStyle csReportTitle =  createStyle(workBook, whiteClr, HorizontalAlignment.CENTER_SELECTION, fontHeaderTitle, null, BorderStyle.NONE , greenXClor); //For Headings
		
		XSSFCellStyle csSumary = createStyle(workBook, greyXColor, HorizontalAlignment.GENERAL, fontSummary, null, BorderStyle.THIN, pinkXClor);
		csSumary.setBorderTop(BorderStyle.THIN);
		csSumary.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryData = createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor); //For Data Summary
		csSumaryData.setBorderTop(BorderStyle.THIN);
		csSumaryData.setTopBorderColor(pinkXClor);
		
		/*XSSFCellStyle csSumaryAlt2 = createStyle(workBook, creemXClor, HorizontalAlignment.GENERAL, fontSummary, null,BorderStyle.THIN, pinkXClor);
		csSumaryAlt2.setBorderTop(BorderStyle.THIN);
		csSumaryAlt2.setTopBorderColor(pinkXClor);*/
		
		XSSFCellStyle csSumaryAlt2 = createStyle(workBook, lightGreyXColor, HorizontalAlignment.GENERAL, fontPrompts, null,BorderStyle.THIN, pinkXClor);
		csSumaryAlt2.setBorderTop(BorderStyle.THIN);
		csSumaryAlt2.setTopBorderColor(pinkXClor);
	
		XSSFCellStyle csSumaryDataAlt2 = createStyle(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csPromptsCaption = createStyle(workBook, sunoidaPinkXClr, VerticalAlignment.CENTER, fontDetails, null, BorderStyle.THIN, whiteClr);
		csPromptsCaption.setBorderBottom(BorderStyle.THIN);
		//csSumary.setBorderRight(CellStyle.BORDER_THICK);
		
		XSSFCellStyle csReportPrompt = createStyle(workBook, lightGreyXColor, VerticalAlignment.CENTER, fontPrompts, null, BorderStyle.THIN, blackcolor);
		csReportPrompt.setBorderBottom(BorderStyle.THIN);
		
		XSSFCellStyle csDataAlt1DataForCount =  createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, BuiltinFormats.getBuiltinFormat(3), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt2DataForCount =  createStyle(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontPrompts, BuiltinFormats.getBuiltinFormat(3), BorderStyle.MEDIUM, pinkXClor);//For Data With out background
		XSSFCellStyle csSumaryDataForCount = createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, BuiltinFormats.getBuiltinFormat(3), BorderStyle.THIN, pinkXClor); //For Data Summary
		csSumaryDataForCount.setBorderTop(BorderStyle.THIN);
		csSumaryDataForCount.setTopBorderColor(pinkXClor);
		XSSFCellStyle csSumaryDataAlt2ForCount = createStyle(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, BuiltinFormats.getBuiltinFormat(3), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2ForCount.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2ForCount.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csDataAlt1DataPositive =  createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegative =  createStyle(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, BuiltinFormats.getBuiltinFormat(4), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec3 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec4 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.0000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec5 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.00000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec6 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec7 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.0000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataPositiveDec8 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataPositive, new StringBuilder("#,##0.00000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		
		XSSFCellStyle csDataAlt1DataNegativeDec3 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegativeDec4 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.0000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegativeDec5 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.00000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegativeDec6 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegativeDec7 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.0000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataNegativeDec8 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontDataNegative, new StringBuilder("#,##0.00000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		
		XSSFCellStyle csDataAlt1DataDecimal3 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataDecimal4 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.0000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataDecimal5 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.00000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataDecimal6 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataDecimal7 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.0000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		XSSFCellStyle csDataAlt1DataDecimal8 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontData, new StringBuilder("#,##0.00000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background

		XSSFCellStyle csSumaryDataDecimal3 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal3.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal3.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataDecimal4 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.0000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal4.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal4.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataDecimal5 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.00000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal5.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal5.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataDecimal6 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal6.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal6.setTopBorderColor(pinkXClor);

		XSSFCellStyle csSumaryDataDecimal7 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.0000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal7.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal7.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataDecimal8 =  createStyleForDecimal(workBook, whiteClr, HorizontalAlignment.RIGHT, fontSummary, new StringBuilder("#,##0.00000000").toString(), BorderStyle.THIN, pinkXClor); //For Data With background
		csSumaryDataDecimal8.setBorderTop(BorderStyle.THIN);
		csSumaryDataDecimal8.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal3 = createStyleForDecimal(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal3.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal3.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal4 = createStyleForDecimal(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.0000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal4.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal4.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal5 = createStyleForDecimal(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.00000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal5.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal5.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal6 = createStyleForDecimal(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.000000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal6.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal6.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal7 = createStyle(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.0000000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal7.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal7.setTopBorderColor(pinkXClor);
		
		XSSFCellStyle csSumaryDataAlt2Decimal8 = createStyle(workBook, lightGreyXColor, HorizontalAlignment.RIGHT, fontTotal, new StringBuilder("#,##0.00000000").toString(), BorderStyle.THIN, pinkXClor); //For Data Summary with Alt clr
		csSumaryDataAlt2Decimal8.setBorderTop(BorderStyle.THIN);
		csSumaryDataAlt2Decimal8.setTopBorderColor(pinkXClor);
		
		styles.put(CELL_STYLE_SINGLETON_CAP_COL_TOP, csSingletonCaptionColTop);
		
		styles.put(CELL_STYLE_HEADER_CAP_COL_TOP, csHeaderCaptionColTop);
		styles.put(CELL_STYLE_HEADER_CAP_COL,csHeaderCaptionCol);
		styles.put(CELL_STYLE_MID_HEADER_CAP_COL,csMidHeaderCaptionCol);
		styles.put(CELL_STYLE_HEADER_DATA_COL, csHeaderDataCol);
		styles.put(CELL_STYLE_DETAILS_CAP_COL,csDataAlt1);
		styles.put(CELL_STYLE_DETAILS_CAP_COL_ALT,csDataAlt2);
		styles.put(CELL_STYLE_DETAILS_DATA_COL,csDataAlt1Data);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_ALT,csDataAlt2Data);
		styles.put(CELL_STYLE_SUMMERY_CAP_COL,csSumary);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL,csSumaryData);
		styles.put(CELL_STYLE_SUMMERY_CAP_COL_ALT,csSumaryAlt2);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT,csSumaryDataAlt2);
		
		styles.put(CELL_STYLE_DETAILS_DATA_COL_COUNT,csDataAlt1DataForCount);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_COUNT_ALT,csDataAlt2DataForCount);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_COUNT,csSumaryDataForCount);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_COUNT_ALT,csSumaryDataAlt2ForCount);
		styles.put(CELL_STYLE_TITLES,csReportTitle);
		styles.put(CELL_STYLE_REPORT_PROMPTS_CAP,csPromptsCaption);
		styles.put(CELL_STYLE_REPORT_PROMPTS,csReportPrompt);
		
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS,csDataAlt1DataPositive);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG,csDataAlt1DataNegative);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC3,csDataAlt1DataPositiveDec3);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC3,csDataAlt1DataNegativeDec3);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC4,csDataAlt1DataPositiveDec4);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC4,csDataAlt1DataNegativeDec4);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC5,csDataAlt1DataPositiveDec5);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC5,csDataAlt1DataNegativeDec5);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC6,csDataAlt1DataPositiveDec6);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC6,csDataAlt1DataNegativeDec6);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC7,csDataAlt1DataPositiveDec7);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC7,csDataAlt1DataNegativeDec7);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_POS_DEC8,csDataAlt1DataPositiveDec8);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC8,csDataAlt1DataNegativeDec8);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC3,csDataAlt1DataDecimal3);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC4,csDataAlt1DataDecimal4);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC5,csDataAlt1DataDecimal5);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC6,csDataAlt1DataDecimal6);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC7,csDataAlt1DataDecimal7);
		styles.put(CELL_STYLE_DETAILS_DATA_COL_DEC8,csDataAlt1DataDecimal8);
		
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC3,csSumaryDataDecimal3);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC4,csSumaryDataDecimal4);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC5,csSumaryDataDecimal5);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC6,csSumaryDataDecimal6);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC7,csSumaryDataDecimal7);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_DEC8,csSumaryDataDecimal8);
		
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC3,csSumaryDataAlt2Decimal3);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC4,csSumaryDataAlt2Decimal4);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC5,csSumaryDataAlt2Decimal5);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC6,csSumaryDataAlt2Decimal6);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC7,csSumaryDataAlt2Decimal7);
		styles.put(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC8,csSumaryDataAlt2Decimal8);
		
        return styles;
	}

	public static void createTemplateFile(File lFile){
		FileOutputStream  fileOS = null;
		try{
			if(lFile.exists()){
				lFile.delete();
			}
			lFile.createNewFile();
			//Create a template file and save it on to disk
			XSSFWorkbook workBook = new XSSFWorkbook();
			workBook.createSheet();
			fileOS = new FileOutputStream(lFile);
			workBook.write(fileOS);
			fileOS.flush();
			fileOS.close();
			fileOS = null;
			workBook = null;
		}catch(Exception e){
			if(fileOS != null){
				try{fileOS.close();}catch(Exception ex){}
			}
		}
	}
	private static double getColumnWidth(Cell cell, boolean useMergedCells, double width){
        DataFormatter formatter = new DataFormatter();
        int defaultCharWidth = 5 ;//(int)layout.getAdvance();
       /* double cellWidth = SheetUtil.getCellWidth(cell, defaultCharWidth, formatter, useMergedCells);
        if (cellWidth != -1) {
        	cellWidth *= 256;
		    int maxColumnWidth = 255*256; // The maximum column width for an individual cell is 255 characters
		    if (cellWidth > maxColumnWidth) {
		    	cellWidth = maxColumnWidth;
		    }
		    width = Math.max(width, cellWidth);
		}*/
        return width;
    }
	private static double getColumnWidth(Cell cell, Font font, boolean useMergedCells, double width){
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
	private static int getColumnNoForWidth(Sheet sheet, int headerCnt) {
		float width = 0;
		for(int loopCnt =0 ; loopCnt<headerCnt; loopCnt++){
			width += sheet.getColumnWidth(loopCnt);
			if(width >=32000){
				return loopCnt;
			}
		}
		return headerCnt;
	}
	private static void createStylesForPrompts(Workbook workBook,  Map<Integer, XSSFCellStyle> styles){
		
		XSSFCellStyle csTitleCaption = (XSSFCellStyle)  workBook.createCellStyle();
		XSSFCellStyle csPrompt = (XSSFCellStyle)  workBook.createCellStyle();
		XSSFCellStyle csReportPrompt2 = (XSSFCellStyle)  workBook.createCellStyle();
		
		Font fontHeader1 = workBook.createFont();
		fontHeader1.setColor(IndexedColors.ROSE.index);
		fontHeader1.setBold(true);
		fontHeader1.setFontName("Calibri");
		fontHeader1.setFontHeightInPoints((short)8);
		
		Font fontHeader = workBook.createFont();
		fontHeader.setColor(IndexedColors.BLACK.index);
		fontHeader.setFontName("Calibri");
		fontHeader.setFontHeightInPoints((short)8);
		
/*		XSSFColor creemXClor = new XSSFColor();
		creemXClor.setIndexed(IndexedColors.WHITE.index);*/
		//byte[] creemClr = {(byte) 235, (byte) 241, (byte) 222};	
		/*byte[] creemClr = {(byte) 205, (byte) 226, (byte) 236};
		XSSFColor creemXClor = new XSSFColor(creemClr);*/
		IndexedColorMap colorMap = new DefaultIndexedColorMap();
		XSSFColor lightGreyXColor = new XSSFColor(new Color(242,244,242), colorMap);

	    csTitleCaption.setFillForegroundColor(lightGreyXColor);
	    csTitleCaption.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	    csTitleCaption.setAlignment(HorizontalAlignment.CENTER);
	    csTitleCaption.setFont(fontHeader1);
	    
	    
	    csPrompt.setFillForegroundColor(lightGreyXColor);
	    csPrompt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	    csPrompt.setAlignment(HorizontalAlignment.CENTER);
	    csPrompt.setFont(fontHeader);
	    
	    /*byte[] lightGrey = {(byte) 224, (byte) 244, (byte) 242};	
		XSSFColor lightGreyXColor = new XSSFColor(lightGrey);		
		csReportPrompt2.setFillForegroundColor(lightGreyXColor);
		csReportPrompt2.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		csReportPrompt2.setAlignment(HorizontalAlignment.LEFT);
		csReportPrompt2.setFont(fontHeader1);*/
	    
	    styles.put(CELL_STYLE_TITLE_CAP, csTitleCaption);
	    styles.put(CELL_STYLE_PROMPTS, csPrompt);
	   //styles.put(CELL_STYLE__END_CAPTION, csReportPrompt2);
	    
	}
	public static void setBorderForCell(Cell cell, CellRangeAddress cellRangeAddress, Sheet sheet, Workbook workbook){
		try{
			RegionUtil.setBorderTop(cell.getCellStyle().getBorderTop(), cellRangeAddress, sheet);
			RegionUtil.setBorderLeft(cell.getCellStyle().getBorderLeft(), cellRangeAddress, sheet);
			RegionUtil.setBorderRight(cell.getCellStyle().getBorderRight(), cellRangeAddress, sheet);
			RegionUtil.setBorderBottom(cell.getCellStyle().getBorderBottom(), cellRangeAddress, sheet);
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	public static int writeHeadersRA(ReportsVb reportsVb, List<ColumnHeadersVb> columnHeaders,
			int rowNum, SXSSFSheet sheet, Map<Integer, XSSFCellStyle>  styls, List<String> colTypes,
			Map<Integer,Integer> columnWidths){
		Row row = null;
		Row row1 = null;
		Row row2 = null;
		Row row3 = null;
		Row row4 = null;
		Row row5 = null;
		Row row6 = null;
		Row row7 = null;
		Cell cell = null;
		Row rowH = sheet.createRow(rowNum);
		Cell cellH = rowH.createCell(0);
		Cell cellH1 = rowH.createCell(1);
		Cell cellH2 = rowH.createCell(2);
		//cellH.setCellValue(reportStgVb.getDataColumn3()+" : "+reportStgVb.getDataColumn1()+" - "+reportStgVb.getDataColumn2());
		cellH.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
		cellH1.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
		cellH2.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
		
		if(ValidationUtil.isValid(reportsVb.getScreenName())) {
		   row = sheet.createRow(rowNum);
	       cell = row.createCell(0);
	       cell.setCellValue(reportsVb.getScreenName());
	      /* if(reportsVb.isChecked()) 
	    	   cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL_ALT));
			else */
				cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
			
	       
	       ArrayList<ColumnHeadersVb> columnHeadersFinallst = new ArrayList<ColumnHeadersVb>();
	       columnHeaders.forEach(colHeadersVb -> {
				if(colHeadersVb.getColspan() <= 1) {
					columnHeadersFinallst.add(colHeadersVb);
				}
			});
	       //cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL_ALT));
	       //sheet.setColumnWidth(5 + 1, 6000);
	       int colSize = columnHeadersFinallst.size();
	       if(columnHeadersFinallst.size() == 0)
	    	   colSize = 6;
	      // sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, (colTypes.size()-1)));
	       rowNum++;
	       reportsVb.setScreenName("");
		}
		int firstHeaderRowno = rowNum;
		int maxHeaderRow = columnHeaders.stream()
							.mapToInt(ColumnHeadersVb::getLabelRowNum)
							.max()
							.orElse(0);
		int maxHeaderCol = columnHeaders.stream()
				.mapToInt(ColumnHeadersVb::getLabelColNum)
				.max()
				.orElse(0);
		
		for(int rowIndex = 1; rowIndex <= maxHeaderRow; rowIndex++){
			if(rowIndex == 1){
				row1 = sheet.createRow(rowNum);
			}else if(rowIndex == 2){
				row2 = sheet.createRow(rowNum);
			}else if(rowIndex == 3){
				row3 = sheet.createRow(rowNum);
			}else if(rowIndex == 4){
				row4 = sheet.createRow(rowNum);
			}else if(rowIndex == 5){
				row5 = sheet.createRow(rowNum);
			}else if(rowIndex == 6){
				row6 = sheet.createRow(rowNum);
			}else if(rowIndex == 7){
				row7 = sheet.createRow(rowNum);
			}			
			for(int colIndex = 0; colIndex < maxHeaderCol; colIndex++){
				if(rowIndex == 1){
					cell = row1.createCell(colIndex);
				}else if(rowIndex == 2){
					cell = row2.createCell(colIndex);
				}else if(rowIndex == 3){
					cell = row3.createCell(colIndex);
				}else if(rowIndex == 4){
					cell = row4.createCell(colIndex);
				}else if(rowIndex == 5){
					cell = row5.createCell(colIndex);
				}else if(rowIndex == 6){
					cell = row6.createCell(colIndex);
				}else if(rowIndex == 7){
					cell = row7.createCell(colIndex);
				}
				cell.setCellStyle(styls.get(CELL_STYLE_HEADER_CAP_COL_TOP));
			}
			rowNum++;
		}
		int colNum=0;
		for(ColumnHeadersVb columnHeadersVb:columnHeaders){
			int rowStart = firstHeaderRowno+columnHeadersVb.getLabelRowNum()-1;
			int rowEnd = 0;
			if(columnHeadersVb.getRowspan() != 0 && columnHeadersVb.getRowspan() != 1) {
				rowEnd = rowStart+(columnHeadersVb.getRowspan()-1);
			} else {
				rowEnd = rowStart+0;
				/*if(columnHeadersVb.getRowspan() == 0) {
					
				}else if(columnHeadersVb.getRowspan() == 1){
					rowEnd = rowStart+1;
				}*/
			}
			//int rowEnd = rowStart+((columnHeadersVb.getRowspan() != 0 || columnHeadersVb.getRowspan() != 1) ? columnHeadersVb.getRowspan()-1:if(columnHeadersVb.getRowspan() == 0)? ));
			int columnStart = columnHeadersVb.getLabelColNum()-1;
			int columnEnd = 0;
			if(columnHeadersVb.getColspan() != 0 && columnHeadersVb.getColspan() != 1) {
				columnEnd = columnHeadersVb.getColspan()-1;
			} else {
				columnEnd = 0;
				/*if(columnHeadersVb.getColspan() == 0) {
					columnEnd = 0;
				}else if(columnHeadersVb.getColspan() == 1){
					columnEnd = 1;
				}*/
			}
			//int columnEnd = ((columnHeadersVb.getColspan() != 0 || columnHeadersVb.getColspan() != 1) ?columnHeadersVb.getColspan()-1:0);
			//int columnEnd = (columnHeadersVb.getColSpanNum() == 0 ? columnHeadersVb.getLabelColNum() : columnHeadersVb.getColSpanNum())-1;
			if(columnHeadersVb.getLabelRowNum() == 1){
				row = row1;
			}else if(columnHeadersVb.getLabelRowNum() == 2){
				row = row2;
			}else if(columnHeadersVb.getLabelRowNum() == 3){
				row = row3;
			}else if(columnHeadersVb.getLabelRowNum() == 4){
				row = row4;
			}else if(columnHeadersVb.getLabelRowNum() == 5){
				row = row5;
			}else if(columnHeadersVb.getLabelRowNum() == 6){
				row = row6;
			}else if(columnHeadersVb.getLabelRowNum() == 7){
				row = row7;
			}			
			cell = row.getCell(columnStart);
			if((columnHeadersVb.getColspan() != 0 && columnHeadersVb.getColspan() != 1) || (columnHeadersVb.getRowspan() != 0 && columnHeadersVb.getRowspan() != 1)){
				int end = columnStart+columnEnd;
				sheet.addMergedRegion(new CellRangeAddress(rowStart, rowEnd, columnStart, end));
			}
			cell.setCellStyle(styls.get(CELL_STYLE_HEADER_CAP_COL_TOP));
			cell.setCellValue(columnHeadersVb.getCaption());
			if(columnHeadersVb.getCaption().contains("<br/>")){
				columnHeadersVb.setCaption(columnHeadersVb.getCaption().replaceAll("<br/>","\n"));
				cell.setCellValue(columnHeadersVb.getCaption().replaceAll("_", " "));
		        cell.getCellStyle().setWrapText(true);
			}
			columnWidths.put(colNum,(int)getColumnWidth(cell, (styls.get(CELL_STYLE_HEADER_CAP_COL)).getFont(), true, columnWidths.get(colNum)));
			colNum++;
		}
		return rowNum;
	}
	
	public static int writeReportDataRA(Workbook workBook,ReportsVb reportVb,List<ColumnHeadersVb> colHeaderslst,List<HashMap<String, String>> dataLst,SXSSFSheet sheet,
			int rowNum,Map<Integer, XSSFCellStyle>  styls, List<String> columnTypes, Map<Integer,Integer> columnWidths,Boolean totalRow,String assetFolderUrl){
		Row row = null;
		Cell cell = null;
		String[] capGrpCols = null; 
		ArrayList<String> groupingCols = new ArrayList<String>();
		String screenSortColumn = reportVb.getScreenSortColumn();
		ArrayList<ColumnHeadersVb> columnHeadersFinallst = new ArrayList<ColumnHeadersVb>();
		int maxHeaderRow = colHeaderslst.stream().mapToInt(ColumnHeadersVb::getLabelRowNum).max().orElse(0);
		
			colHeaderslst.forEach(colHeadersVb -> {
				int lrNum =0;
				if (colHeadersVb.getRowspan() == 1)
					colHeadersVb.setRowspan(0);
				if(colHeadersVb.getLabelRowNum() < maxHeaderRow )
					lrNum = colHeadersVb.getLabelRowNum() - 1;
				else 
					lrNum = colHeadersVb.getLabelRowNum();
				int labelRowNum = lrNum + colHeadersVb.getRowspan();
				if (labelRowNum == maxHeaderRow && colHeadersVb.getNumericColumnNo() != 99) {
					columnHeadersFinallst.add(colHeadersVb);
				}
			});
		if(ValidationUtil.isValid(reportVb.getScreenGroupColumn())) {
			reportVb.setPdfGroupColumn(reportVb.getScreenGroupColumn());
		}
		if(ValidationUtil.isValid(reportVb.getPdfGroupColumn()))
			capGrpCols = reportVb.getPdfGroupColumn().split("!@#");
		
		if(reportVb.getTotalRows() <= reportVb.getMaxRecords() && !totalRow && capGrpCols != null && capGrpCols.length > 0) {
			for(String grpStr : capGrpCols) {
				for(ColumnHeadersVb colHeader : columnHeadersFinallst) {
					if(grpStr.equalsIgnoreCase(colHeader.getCaption().toUpperCase())) {
						groupingCols.add(colHeader.getDbColumnName());
						break;
					}
				}
			}
		}
		final String[] grpColNames =  capGrpCols;
		Map<String, List < HashMap<String, String> >> groupingMap = new HashMap<String, List < HashMap<String, String> >>();
		
		if(reportVb.getTotalRows() <= reportVb.getMaxRecords() && !totalRow 
				&& (groupingCols != null && groupingCols.size() > 0)) {
			switch(groupingCols.size()) {
				case 1:
					groupingMap = dataLst.stream().collect(
							Collectors.groupingBy(
							m -> (m.get(groupingCols.get(0))) == null ? 
									"" :grpColNames[0]+": " + m.get(groupingCols.get(0))
							));
					break;
				case 2:
					groupingMap = dataLst.stream().collect(
							Collectors.groupingBy(
							m -> (m.get(groupingCols.get(0))
									+" >> "+m.get(groupingCols.get(1))) == null ? 
									"" :grpColNames[0]+": " + m.get(groupingCols.get(0))
									+" >> "+grpColNames[1]+": " +m.get(groupingCols.get(1))
							));
					break;
				case 3:
					groupingMap = dataLst.stream().collect(
							Collectors.groupingBy(
							m -> (m.get(groupingCols.get(0))
									+" >> "+m.get(groupingCols.get(1))
									+" >> "+m.get(groupingCols.get(2))) == null ? 
									"" :grpColNames[0]+": " + m.get(groupingCols.get(0))
									+" >> "+grpColNames[1]+": " +m.get(groupingCols.get(1))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(2))
							));
					break;
				case 4:
					groupingMap = dataLst.stream().collect(
							Collectors.groupingBy(
							m -> (m.get(groupingCols.get(0))
									+" >> "+m.get(groupingCols.get(1))
									+" >> "+m.get(groupingCols.get(2))
									+" >> "+m.get(groupingCols.get(3))) == null ? 
									"" :grpColNames[0]+": " + m.get(groupingCols.get(0))
									+" >> "+grpColNames[1]+": " +m.get(groupingCols.get(1))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(2))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(3))
							));
					break;
				case 5:
					groupingMap = dataLst.stream().collect(
							Collectors.groupingBy(
							m -> (m.get(groupingCols.get(0))
									+" >> "+m.get(groupingCols.get(1))
									+" >> "+m.get(groupingCols.get(2))
									+" >> "+m.get(groupingCols.get(3))
									+" >> "+m.get(groupingCols.get(4))) == null ? 
									"" :grpColNames[0]+": " + m.get(groupingCols.get(0))
									+" >> "+grpColNames[1]+": " +m.get(groupingCols.get(1))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(2))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(3))
									+" >> "+grpColNames[2]+": " +m.get(groupingCols.get(4))
							));
					break;
			}
			Map<String, List < HashMap<String, String> >> sortedMap = new TreeMap<String, List < HashMap<String, String> >>();
			if (ValidationUtil.isValid(screenSortColumn)) {
				if (screenSortColumn.contains(groupingCols.get(0))) {
					String value = screenSortColumn.substring(9, screenSortColumn.length()).toUpperCase();
					String[] col = value.split(",");
					for (int i = 0; i < col.length; i++) {
						if (col[i].contains(groupingCols.get(0))) {
							String val = col[i];
							if (val.contains("DESC")) {
								sortedMap = new TreeMap<String, List<HashMap<String, String>>>(Collections.reverseOrder());
								sortedMap.putAll(groupingMap);
							} else {
								sortedMap = new TreeMap<String, List<HashMap<String, String>>>(groupingMap);
							}
						}
					}
				} else {
					sortedMap = new TreeMap<String, List<HashMap<String, String>>>(groupingMap);
				}
			} else {
				sortedMap = new TreeMap<String, List<HashMap<String, String>>>(groupingMap);
			}
			//Map<String, List < HashMap<String, String> >> sortedMap = new TreeMap<String, List < HashMap<String, String> >>(groupingMap);
			Set entrySet = sortedMap.entrySet();
			Iterator it = entrySet.iterator();
			while(it.hasNext()){
		       Map.Entry dataVal = (Map.Entry)it.next();
		       List<HashMap<String, String>> grpDataLst= (List)dataVal.getValue();
		       String key = (String) dataVal.getKey();
		       if(key.isEmpty())
		    	   continue;
		       row = sheet.createRow(rowNum);
		       cell = row.createCell(0);
		       cell.setCellValue(dataVal.getKey().toString());
		       cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL_ALT));
		       sheet.addMergedRegion(new CellRangeAddress(rowNum, rowNum, 0, columnHeadersFinallst.size()-1));
		       rowNum++;
		       rowNum = writeDatatoExcel (workBook,reportVb, colHeaderslst, grpDataLst, sheet, rowNum, styls, columnTypes, columnWidths,columnHeadersFinallst,row,cell,true,assetFolderUrl);
			}
		}else {
			rowNum = writeDatatoExcel (workBook,reportVb, colHeaderslst, dataLst, sheet, rowNum, styls, columnTypes, columnWidths,columnHeadersFinallst,row,cell,false,assetFolderUrl);
		}
		return rowNum;
	}
	private static int writeDatatoExcel(Workbook workBook,ReportsVb reportVb,List<ColumnHeadersVb> colHeaderslst,List<HashMap<String, String>> dataLst,SXSSFSheet sheet,
			int rowNum,Map<Integer, XSSFCellStyle>  styls, List<String> columnTypes, Map<Integer,Integer> columnWidths,
			ArrayList<ColumnHeadersVb> columnHeadersFinallst,Row row,Cell cell,Boolean calculateTotal,String assetFolderUrl) {
		
		String formatType = "D";
		HashMap<String,String> sumMap = new HashMap<String,String>();
		List<HashMap<String, String>> summationLst = new ArrayList();
		Double sumVal = 0.0;
		String firstColHeaderName =  columnHeadersFinallst.get(0).getDbColumnName();
		int imgCol = 0;
	//	Boolean hideColumn = false;
		if(dataLst != null) {
			for(HashMap dataMap:dataLst){
				if(dataMap.containsKey("FORMAT_TYPE"))
					formatType = dataMap.get("FORMAT_TYPE").toString();
				row = sheet.createRow(rowNum);
				for(int loopCount =0; loopCount < columnHeadersFinallst.size(); loopCount++){
					
					ColumnHeadersVb colHeadersVb = columnHeadersFinallst.get(loopCount);
					if(colHeadersVb.getColspan() > 1 || colHeadersVb.getNumericColumnNo() == 99)
						continue;
					Boolean calcSubTotal = calculateTotal;
					String cellValue = "";
					cell = row.createCell(loopCount);
					String colType= colHeadersVb.getColType();
					String type = "";
					if("T".equalsIgnoreCase(colHeadersVb.getColType())) {
						type = CAP_COL;
					} else if ("P".equalsIgnoreCase(colHeadersVb.getColType())) {
						type = "GROWTH_IMG";
					} else {
						type = DATA_COL;
					}
					if(CAP_COL.equalsIgnoreCase(type)){
						String orgValue = "";
						if(dataMap.containsKey(colHeadersVb.getDbColumnName())) {
							orgValue = ((dataMap.get(colHeadersVb.getDbColumnName())) != null ||  dataMap.get(colHeadersVb.getDbColumnName()) == "") ? dataMap.get(colHeadersVb.getDbColumnName()).toString() : "";
						}
						
						if("S".equalsIgnoreCase(formatType)) {
							cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL_ALT));
							if(ValidationUtil.isValid(reportVb.getGrandTotalCaption()) && loopCount == 0) {
								orgValue= reportVb.getGrandTotalCaption();
							}
						}else if("ST".equalsIgnoreCase(formatType) || "FT".equalsIgnoreCase(formatType)){
							cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
						}else {
							cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_CAP_COL));
						}
						/*XSSFRichTextString string = new XSSFRichTextString(orgValue);
						if (string != null && string.getString() != null) {
						System.out.println(loopCount+" &&&&&  "+orgValue);
						cellValue = string.toString();
						cell.setCellValue(orgValue);
						}*/
						cell.setCellValue(orgValue);
						columnWidths.put(loopCount,(int)getColumnWidth(cell, null, true, columnWidths.get(loopCount)));
					}else if("GROWTH_IMG".equalsIgnoreCase(type)) {
						String orgValue = "";
						if(dataMap.containsKey(colHeadersVb.getDbColumnName())) {
							orgValue = ((dataMap.get(colHeadersVb.getDbColumnName())) != null ||  dataMap.get(colHeadersVb.getDbColumnName()) == "") ? dataMap.get(colHeadersVb.getDbColumnName()).toString() : "";
						}
						imgCol = loopCount;
						String imageName = "";
						if("GREEN1".equalsIgnoreCase(orgValue)) 
							imageName = "GreenArrow.png";
						else
							imageName = "RedArrow.png";
						FileInputStream is;
						try {
							is = new FileInputStream(assetFolderUrl+"\\"+imageName);
							//byte[] bytes = IOUtils.toByteArray(is);
							byte[] bytes =  is.readAllBytes();
							int pictureIdx = workBook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
							is.close();
							Drawing drawing = sheet.createDrawingPatriarch();
							XSSFClientAnchor anchor = new XSSFClientAnchor(0,0,0,0,(short)imgCol, rowNum, (short)imgCol, (short)rowNum);
							anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_DONT_RESIZE);
							anchor.setCol1(imgCol);
							anchor.setRow1(rowNum);
					
							Picture pict = drawing.createPicture(anchor, pictureIdx);
							pict.resize(1);
						} catch (FileNotFoundException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						} catch (IOException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						
						
						
						//hideColumn = true;
					}else{
						String orgValue = "";
						int unitPrecision = 2;
						StringBuilder strPattern = new StringBuilder("#,##0.00");
						
						if(dataMap.containsKey(colHeadersVb.getDbColumnName())) 
							orgValue = ((dataMap.get(colHeadersVb.getDbColumnName())) != null ||  dataMap.get(colHeadersVb.getDbColumnName()) == "") ? dataMap.get(colHeadersVb.getDbColumnName()).toString() : "";
						
						if(!"I".equalsIgnoreCase(colType)) {
							unitPrecision = (dataMap.get(colHeadersVb.getExtraAttrDecimal())) != null ? 
									Integer.parseInt((String) dataMap.get(colHeadersVb.getExtraAttrDecimal())) : Integer.parseInt(colHeadersVb.getDecimalCnt());
								
							strPattern = new StringBuilder("#,##0.");
							for (int i = 0; i < unitPrecision; i++) {
								strPattern.append("0");
							}	
						}
						if(ValidationUtil.isValid(colHeadersVb.getColorDiff()) && "Y".equalsIgnoreCase(colHeadersVb.getColorDiff())) {
							if(ValidationUtil.isValid(orgValue) && orgValue.contains("-")) {
								if(unitPrecision == 3) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC3));
								}else if(unitPrecision == 4) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC4));
								}else if(unitPrecision == 5) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC5));
								}else if(unitPrecision == 6) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC6));
								}else if(unitPrecision == 7) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC7));
								}else if(unitPrecision == 8) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG_DEC8));
								}else {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_NEG));
								}
							} else {
								if(unitPrecision == 3) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC3));
								}else if(unitPrecision == 4) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC4));
								}else if(unitPrecision == 5) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC5));
								}else if(unitPrecision == 6) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC6));
								}else if(unitPrecision == 7) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC7));
								}else if(unitPrecision == 8) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS_DEC8));
								}else {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_POS));
								}
							}
						}else {
							if("S".equalsIgnoreCase(formatType)) {
								if("I".equalsIgnoreCase(colType) || "S".equalsIgnoreCase(colType)) {
									cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_COUNT_ALT));
								}else {
									if(unitPrecision == 3) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC3));
									}else if(unitPrecision == 4) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC4));
									}else if(unitPrecision == 5) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC5));
									}else if(unitPrecision == 6) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC6));
									}else if(unitPrecision == 7) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC7));
									}else if(unitPrecision == 8) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT_DEC8));
									}else {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_ALT));
									}
								}
							}else if("ST".equalsIgnoreCase(formatType) || "FT".equalsIgnoreCase(formatType)) {
								if("I".equalsIgnoreCase(colType) || "S".equalsIgnoreCase(colType)) {
									cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_COUNT));
								}else {
									if(unitPrecision == 3) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC3));
									}else if(unitPrecision == 4) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC4));
									}else if(unitPrecision == 5) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC5));
									}else if(unitPrecision == 6) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC6));
									}else if(unitPrecision == 7) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC7));
									}else if(unitPrecision == 8) {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL_DEC8));
									}else {
										cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_DATA_COL));
									}
								}
							}else {
								if("I".equalsIgnoreCase(colType) || "S".equalsIgnoreCase(colType) || "NR".equalsIgnoreCase(colType)) {
									cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_COUNT));
								}else {
									if(unitPrecision == 3) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC3));
									}else if(unitPrecision == 4) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC4));
									}else if(unitPrecision == 5) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC5));
									}else if(unitPrecision == 6) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC6));
									}else if(unitPrecision == 7) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC7));
									}else if(unitPrecision == 8) {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL_DEC8));
									}else {
										cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_DATA_COL));
									}
								}
							}
						}
						
						if (ValidationUtil.isValid(orgValue)) {
							if ("NR".equalsIgnoreCase(colType) || "TR".equalsIgnoreCase(colType)) {
								cellValue = orgValue;
								cell.setCellValue(cellValue);
							} else {
								cellValue = ValidationUtil.replaceComma(orgValue.trim());
								if (ValidationUtil.isNumericDecimal(cellValue)) {
									//CHECK
									//cell.setCellType(Cell.CELL_TYPE_NUMERIC);
									cell.setCellValue(Double.valueOf(cellValue));
								} else {
									if (!"NR".equalsIgnoreCase(colType) && !"TR".equalsIgnoreCase(colType)) {
										Double val = Double.parseDouble(cellValue);
										DecimalFormat formatValue = new DecimalFormat("0.00");
										cell.setCellValue(formatValue.format(val));
									} else {
										cell.setCellValue(cellValue);
									}
								}
							}
						}else {
							cell.setCellValue(cellValue);
						}
						columnWidths.put(loopCount,(int)getColumnWidth(cell, null, true, columnWidths.get(loopCount)));
						if("NR".equalsIgnoreCase(colType) || "TR".equalsIgnoreCase(colType))
							continue;
						if(!"Y".equalsIgnoreCase(colHeadersVb.getSumFlag()))
							calcSubTotal = false;
						
						if(calcSubTotal) {
							String prevValstr = sumMap.containsKey(colHeadersVb.getDbColumnName())?sumMap.get(colHeadersVb.getDbColumnName()):"0";
							if(!ValidationUtil.isValid(prevValstr))
								prevValstr = "0";
							if(!ValidationUtil.isValid(cellValue))
								cellValue = "0";
							Double strVal = Double.parseDouble(prevValstr);
							sumVal = strVal+Double.parseDouble(cellValue.replaceAll(",", ""));
							DecimalFormat formatter = new DecimalFormat("####.00");
							String cellText = formatter.format(sumVal);
							sumMap.put(colHeadersVb.getDbColumnName(), cellText);
						}
					}
				}
				rowNum++;
			}
		}else {
			row = sheet.createRow(rowNum);
			cell = row.createCell(0);
			cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_CAP_COL));
			cell.setCellValue("No Data Found");
			rowNum++;
		}
		// This is calculate the Groupwise total only when total row < max record
		if(calculateTotal) {
			if(!sumMap.isEmpty()) {
				sumMap.put("FORMAT_TYPE", "ST");
				sumMap.put(firstColHeaderName, "Sub Total");
				summationLst.add(sumMap);
				rowNum = writeDatatoExcel (workBook,reportVb, colHeaderslst, summationLst, sheet, rowNum, styls, columnTypes, columnWidths,columnHeadersFinallst,row,cell,false,assetFolderUrl);
			}
		}
		/*if(hideColumn)
			sheet.setColumnHidden(imgCol, true);*/
		return rowNum;
	}
	protected static int getStyle(ReportsVb reportStgVb, int rowNum, String colType){
		if((rowNum %2) == 0 && ("S".equalsIgnoreCase(reportStgVb.getFormatType()) || "G".equalsIgnoreCase(reportStgVb.getFormatType()))){
			if("C".equalsIgnoreCase(colType))return 5;
			return 1; //Summary with Background 
		}else if((rowNum %2) == 0){
			if("C".equalsIgnoreCase(colType))return 6;
			return 2; //Non Summary with background.
		}else if("S".equalsIgnoreCase(reportStgVb.getFormatType()) || "G".equalsIgnoreCase(reportStgVb.getFormatType())){
			if("C".equalsIgnoreCase(colType))return 7;
			return 3;//Summary with out Background
		}else{
			if("C".equalsIgnoreCase(colType))return 8;
			return 4;//Non Summary With out background
		}
	}
	public static int createPromptsPage(ReportsVb reportsVb, Sheet sheet,
			Workbook workBook, String assetFolderUrl, Map<Integer, XSSFCellStyle> styles, int headerCnt) {
		int intRow = 0;
		Row row = null;
		Cell cell = null;
		createStylesForPrompts(workBook, styles);
		Color tClr= getRGB(reportsVb.getApplicationTheme(),true);
		try {
			IndexedColorMap colorMap = new DefaultIndexedColorMap();
			XSSFColor sPinkclr = new XSSFColor();
			//byte[] tClr = {(byte) 177, (byte) 24, (byte) 124};
			sPinkclr = new XSSFColor(tClr, colorMap);
			
			XSSFColor greyClr = new XSSFColor();
			greyClr = new XSSFColor(new Color(242, 244, 242), colorMap);

			String promptLabel[] = null;
			if(ValidationUtil.isValid(reportsVb.getPromptLabel())) {
				promptLabel = reportsVb.getPromptLabel().split("!@#");
			}
			int intCol = 0;
			float rowheight = 19.5f;
			int loopCount = 2;
			row = sheet.createRow(intRow);
			for(int i=0; i<=loopCount; i++) {
				cell = row.createCell(i);
				cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
			}
			
			intCol++;

			sheet.setDisplayGridlines(false);
			Row row1 = sheet.createRow(0);
			drawImageToSheet(workBook, sheet, "Product_Logo.png", 0, 1, 0, 2, true,assetFolderUrl);
			drawImageToSheet(workBook, sheet, "Bank_Logo.png", 2, 3, 0, 2, true,assetFolderUrl);
			
			int cnt = 1;
			intRow = 4;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Report Title");
			styles.get(CELL_STYLE_REPORT_PROMPTS_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			cell.setCellValue(reportsVb.getReportTitle());
			styles.get(CELL_STYLE_REPORT_PROMPTS_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			intRow++;
			if(promptLabel != null && promptLabel.length>0) {
				Set<String> processedPrompts = new HashSet<>();
				for(int i=0; i<promptLabel.length; i++) {
					String[] promptArr = null;
					String[] val = null;
				    if (!ValidationUtil.isValid(promptLabel[i])) {
				        continue; 
				    }
				    promptArr = promptLabel[i].split(" : ");
				    if (promptArr == null || promptArr.length < 1) {
				        continue; 
				    }
				    String promptKey = promptArr[0];
				    if (processedPrompts.contains(promptKey)) {
				        continue; 
				    }
				    processedPrompts.add(promptKey);
					row = sheet.createRow(intRow);
					row.setHeightInPoints(rowheight);
					cell = row.createCell(0);
					if (promptArr != null && promptArr.length > 1) {
						val = promptArr[1].split(",");
						if(val.length>2) {
							promptArr[1] = val[0]+","+val[1]+" (+) "+(val.length-2);
						}else if(val.length == 2){
							promptArr[1] = val[0]+","+val[1];
						}
					} else {
						promptArr = new String[] { promptArr[0], "" };
					}
					cell.setCellValue(promptArr[0]);
					cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
					cell = row.createCell(1);
					cell.setCellValue(promptArr[1]);
					styles.get(CELL_STYLE_REPORT_PROMPTS).getFont().setColor(sPinkclr);
					styles.get(CELL_STYLE_REPORT_PROMPTS).setVerticalAlignment(VerticalAlignment.CENTER);
					cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
					intRow++;
				}
			}
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Generated on");
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy - hh:mm:ss a");
			cell.setCellValue(dateFormat.format(new Date()));
			styles.get(CELL_STYLE_REPORT_PROMPTS).getFont().setColor(sPinkclr);
			styles.get(CELL_STYLE_REPORT_PROMPTS).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
			intRow++;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Generated By");
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			cell.setCellValue(reportsVb.getMakerName());
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
			intRow = intRow+2;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			for(int i=0; i<=loopCount; i++) {
				cell = row.createCell(i);
				if(i==1) {
					cell.setCellValue("Powered by Sunoida");
				}
				styles.get(CELL_STYLE_TITLE_CAP).getFont().setColor(sPinkclr);
				styles.get(CELL_STYLE_TITLE_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
			    cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
			    styles.get(CELL_STYLE_TITLE_CAP).setBorderBottom(BorderStyle.THIN);
			    styles.get(CELL_STYLE_TITLE_CAP).setBorderRight(BorderStyle.NONE);
			    if(i==loopCount) {
			   	//styles.get(CELL_STYLE_TITLE_CAP).setBorderRight(HSSFBorderStyle.THIN);
			    	cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
			    	XSSFCellStyle style = (XSSFCellStyle) workBook.createCellStyle();
		            style.setBorderRight(BorderStyle.THIN);
		            style.setBorderBottom(BorderStyle.THIN);
		            style.setFillForegroundColor(greyClr);
		            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		            cell.setCellStyle(style);
				}
			}
			CellRangeAddress cellRangeAddress1 = new CellRangeAddress(0, 2, 0, loopCount);
			sheet.addMergedRegion(cellRangeAddress1);
			RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress1, sheet);
			
			CellRangeAddress cellRangeAddress2 = new CellRangeAddress(3, intRow-1, loopCount, loopCount);
			sheet.addMergedRegion(cellRangeAddress2);
			RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress2, sheet);
			
			
			CellRangeAddress cellRangeAddress3 = new CellRangeAddress(3, 3, 0, loopCount-1);
			sheet.addMergedRegion(cellRangeAddress3);
			RegionUtil.setBorderBottom(BorderStyle.NONE, cellRangeAddress3, sheet);

			CellRangeAddress cellRangeAddress9 = new CellRangeAddress(intRow-1, intRow-1, 0, 1);
			sheet.addMergedRegion(cellRangeAddress9);
			RegionUtil.setBorderBottom(BorderStyle.NONE, cellRangeAddress9, sheet);

			sheet.setColumnWidth(0, 20 * 256);
			sheet.setColumnWidth(1, 56 * 256);
			sheet.setColumnWidth(2, 20 * 256);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return intRow;
	}
	public static int createCatalogIndex(VcForQueryReportFieldsWrapperVb vObject, Sheet sheet, XSSFWorkbook workBook,String assetFolderUrl) {
		int intRow = 0;
		Row row = null;
		Cell cell = null;
		Map<Integer, XSSFCellStyle> styles = ExcelExportUtil.createStyles(workBook,"");
		createStylesForPrompts(workBook, styles);
		Color tClr= getRGBForCatalog(vObject.getApplicationTheme());
		try {
			IndexedColorMap colorMap = new DefaultIndexedColorMap();
			XSSFColor sPinkclr = new XSSFColor();
			//byte[] tClr = { (byte) 177, (byte) 24, (byte) 124 };
			sPinkclr = new XSSFColor(tClr, colorMap);
			XSSFColor greyClr = new XSSFColor();
			greyClr = new XSSFColor(new Color(242, 244, 242), colorMap);

			int intCol = 0;
			float rowheight = 19.5f;
			int loopCount = 2;
			row = sheet.createRow(intRow);
			for (int i = 0; i <= loopCount; i++) {
				cell = row.createCell(i);
				cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
			}
			intCol++;
			sheet.setDisplayGridlines(false);
			Row row1 = sheet.createRow(0);
			drawImageToSheet(workBook, sheet, "Product_Logo.png", 0, 1, 0, 2, true,assetFolderUrl);
			drawImageToSheet(workBook, sheet, "Bank_Logo.png", 2, 3, 0, 2, true,assetFolderUrl);
		
			int cnt = 1;
			intRow = 4;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Report Title");
			styles.get(CELL_STYLE_REPORT_PROMPTS_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			cell.setCellValue(ValidationUtil.isValid(vObject.getMainModel().getReportDescription())?vObject.getMainModel().getReportDescription():" Catalog : "+vObject.getMainModel().getCatalogId());
			styles.get(CELL_STYLE_REPORT_PROMPTS_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			intRow++;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Generated on");
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy - hh:mm:ss a");
			cell.setCellValue(dateFormat.format(new Date()));
			styles.get(CELL_STYLE_REPORT_PROMPTS).getFont().setColor(sPinkclr);
			styles.get(CELL_STYLE_REPORT_PROMPTS).setVerticalAlignment(VerticalAlignment.CENTER);
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
			intRow++;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			cell = row.createCell(0);
			cell.setCellValue("Generated By");
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS_CAP));
			cell = row.createCell(1);
			VisionUsersVb visionUsersVb = CustomContextHolder.getContext();
			cell.setCellValue(visionUsersVb.getUserName());
			cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
			intRow = intRow + 2;
			row = sheet.createRow(intRow);
			row.setHeightInPoints(rowheight);
			for (int i = 0; i <= loopCount; i++) {
				cell = row.createCell(i);
				if (i == 1) {
					cell.setCellValue("Powered by Sunoida");
					// cell.setCellStyle(styles.get(CELL_STYLE_REPORT_PROMPTS));
				}
				styles.get(CELL_STYLE_TITLE_CAP).getFont().setColor(sPinkclr);
				styles.get(CELL_STYLE_TITLE_CAP).setVerticalAlignment(VerticalAlignment.CENTER);
				cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
				styles.get(CELL_STYLE_TITLE_CAP).setBorderBottom(BorderStyle.THIN);
				styles.get(CELL_STYLE_TITLE_CAP).setBorderRight(BorderStyle.NONE);
				if (i == loopCount) {
					// styles.get(CELL_STYLE_TITLE_CAP).setBorderRight(HSSFBorderStyle.THIN);
					cell.setCellStyle(styles.get(CELL_STYLE_TITLE_CAP));
					XSSFCellStyle style = workBook.createCellStyle();
					style.setBorderRight(BorderStyle.THIN);
					style.setBorderBottom(BorderStyle.THIN);
					style.setFillForegroundColor(greyClr);
					style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
					cell.setCellStyle(style);
				}
			}
			CellRangeAddress cellRangeAddress1 = new CellRangeAddress(0, 2, 0, loopCount);
			sheet.addMergedRegion(cellRangeAddress1);
			RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress1, sheet);

			CellRangeAddress cellRangeAddress2 = new CellRangeAddress(3, intRow - 1, loopCount, loopCount);
			sheet.addMergedRegion(cellRangeAddress2);
			RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress2, sheet);

			CellRangeAddress cellRangeAddress3 = new CellRangeAddress(3, 3, 0, loopCount - 1);
			sheet.addMergedRegion(cellRangeAddress3);
			RegionUtil.setBorderBottom(BorderStyle.NONE, cellRangeAddress3, sheet);

			CellRangeAddress cellRangeAddress9 = new CellRangeAddress(intRow - 1, intRow - 1, 0, 1);
			sheet.addMergedRegion(cellRangeAddress9);
			RegionUtil.setBorderBottom(BorderStyle.NONE, cellRangeAddress9, sheet);

			sheet.setColumnWidth(0, 20 * 256);
			sheet.setColumnWidth(1, 56 * 256);
			sheet.setColumnWidth(2, 20 * 256);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return intRow;
	}
	public static void drawImageToSheet(Workbook workbook, Sheet sheet, String imageName, int startCol, int endCol, int startRow, int endRow, boolean applicationImage,String assetFolderUrl) throws IOException {
		InputStream imageInputStream = null;
//		applicationImage =false;
		
		imageInputStream = new FileInputStream(assetFolderUrl+File.separator+ imageName);
		
		//byte[] logoBytes = IOUtils.toByteArray(imageInputStream);
		byte[] logoBytes =  imageInputStream.readAllBytes();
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

//	public static byte[] getRGB(final String rgb,Boolean  promptPage) {
//		byte[] sunoidaClr = null;
//		if(!promptPage)
//			sunoidaClr = new byte[] { (byte) 66, (byte) 133, (byte) 244 };
//		
//		if (!ValidationUtil.isValid(rgb)) {
//			sunoidaClr = new byte[] { (byte) 66, (byte) 133, (byte) 244 };
//		} else {
//			final int[] ret = new int[3];
//			for (int i = 0; i < 3; i++) {
//				ret[i] = Integer.parseInt(rgb.substring(i * 2, i * 2 + 2), 16);
//			}
//			sunoidaClr = new byte[] { (byte) ret[0], (byte) ret[1], (byte) ret[2] };
//		}
//		return sunoidaClr;
//	}
	
	public static java.awt.Color getRGB(final String rgb,Boolean  promptPage) {
		Color sunoidaClr = null;
		if(!promptPage)
			sunoidaClr = new java.awt.Color(66,133,244);
		
		if (!ValidationUtil.isValid(rgb)) {
			sunoidaClr = new java.awt.Color(66,133,244);
		} else {
			final int[] ret = new int[3];
			for (int i = 0; i < 3; i++) {
				ret[i] = Integer.parseInt(rgb.substring(i * 2, i * 2 + 2), 16);
			}
			sunoidaClr =new java.awt.Color( ret[0],ret[1],ret[2]); 
		}
		return sunoidaClr ;
	}
	/*public static java.awt.Color getRGBForCatalog(final String rgb) {
		Color sunoidaClr = null;
		
		if (!ValidationUtil.isValid(rgb)) {
			sunoidaClr = new java.awt.Color(66,133,244);
		} else {
			final int[] ret = new int[3];
			for (int i = 0; i < 3; i++) {
				ret[i] = Integer.parseInt(rgb.substring(i * 2, i * 2 + 2), 16);
			}

			sunoidaClr =new java.awt.Color( ret[0],ret[1],ret[2]); 
		}
		return sunoidaClr ;
	}*/
	public static Color getRGBForCatalog(final String rgb) {
		Color sunoidaClr = null;
		
		if (!ValidationUtil.isValid(rgb)) {
			sunoidaClr = new Color(66,133,244);
		} else {
			final int[] ret = new int[3];
			for (int i = 0; i < 3; i++) {
				ret[i] = Integer.parseInt(rgb.substring(i * 2, i * 2 + 2), 16);
			}
			sunoidaClr =new Color( ret[0],ret[1],ret[2]); 
		}
		return sunoidaClr ;
	}
	public static String findValue(ReportStgVb reportsStgs, String type, int index){
		if(CAP_COL.equalsIgnoreCase(type)){
			switch(index){
				case 1: return reportsStgs.getCaptionColumn1() == null ? "" : reportsStgs.getCaptionColumn1();
				case 2: return reportsStgs.getCaptionColumn2() == null ? "" : reportsStgs.getCaptionColumn2();
				case 3: return reportsStgs.getCaptionColumn3() == null ? "" : reportsStgs.getCaptionColumn3();
				case 4: return reportsStgs.getCaptionColumn4() == null ? "" : reportsStgs.getCaptionColumn4();
				case 5: return reportsStgs.getCaptionColumn5() == null ? "" : reportsStgs.getCaptionColumn5();
			}
		}else if (DATA_COL.equalsIgnoreCase(type)){
			switch(index){
				case 1 : return reportsStgs.getDataColumn1()  == null? "": reportsStgs.getDataColumn1() ;
				case 2 : return reportsStgs.getDataColumn2()  == null? "": reportsStgs.getDataColumn2() ;
				case 3 : return reportsStgs.getDataColumn3()  == null? "": reportsStgs.getDataColumn3() ;
				case 4 : return reportsStgs.getDataColumn4()  == null? "": reportsStgs.getDataColumn4() ;
				case 5 : return reportsStgs.getDataColumn5()  == null? "": reportsStgs.getDataColumn5() ;
				case 6 : return reportsStgs.getDataColumn6()  == null? "": reportsStgs.getDataColumn6() ;
				case 7 : return reportsStgs.getDataColumn7()  == null? "": reportsStgs.getDataColumn7() ;
				case 8 : return reportsStgs.getDataColumn8()  == null? "": reportsStgs.getDataColumn8() ;
				case 9 : return reportsStgs.getDataColumn9()  == null? "": reportsStgs.getDataColumn9() ;
				case 10: return reportsStgs.getDataColumn10() == null? "": reportsStgs.getDataColumn10(); 
				case 11: return reportsStgs.getDataColumn11() == null? "": reportsStgs.getDataColumn11(); 
				case 12: return reportsStgs.getDataColumn12() == null? "": reportsStgs.getDataColumn12(); 
				case 13: return reportsStgs.getDataColumn13() == null? "": reportsStgs.getDataColumn13(); 
				case 14: return reportsStgs.getDataColumn14() == null? "": reportsStgs.getDataColumn14(); 
				case 15: return reportsStgs.getDataColumn15() == null? "": reportsStgs.getDataColumn15(); 
				case 16: return reportsStgs.getDataColumn16() == null? "": reportsStgs.getDataColumn16(); 
				case 17: return reportsStgs.getDataColumn17() == null? "": reportsStgs.getDataColumn17(); 
				case 18: return reportsStgs.getDataColumn18() == null? "": reportsStgs.getDataColumn18(); 
				case 19: return reportsStgs.getDataColumn19() == null? "": reportsStgs.getDataColumn19(); 
				case 20: return reportsStgs.getDataColumn20() == null? "": reportsStgs.getDataColumn20(); 
				case 21: return reportsStgs.getDataColumn21() == null? "": reportsStgs.getDataColumn21(); 
				case 22: return reportsStgs.getDataColumn22() == null? "": reportsStgs.getDataColumn22(); 
				case 23: return reportsStgs.getDataColumn23() == null? "": reportsStgs.getDataColumn23(); 
				case 24: return reportsStgs.getDataColumn24() == null? "": reportsStgs.getDataColumn24(); 
				case 25: return reportsStgs.getDataColumn25() == null? "": reportsStgs.getDataColumn25(); 
				case 26: return reportsStgs.getDataColumn26() == null? "": reportsStgs.getDataColumn26(); 
				case 27: return reportsStgs.getDataColumn27() == null? "": reportsStgs.getDataColumn27(); 
				case 28: return reportsStgs.getDataColumn28() == null? "": reportsStgs.getDataColumn28(); 
				case 29: return reportsStgs.getDataColumn29() == null? "": reportsStgs.getDataColumn29(); 
				case 30: return reportsStgs.getDataColumn30() == null? "": reportsStgs.getDataColumn30(); 
				case 31: return reportsStgs.getDataColumn31() == null? "": reportsStgs.getDataColumn31(); 
				case 32: return reportsStgs.getDataColumn32() == null? "": reportsStgs.getDataColumn32(); 
				case 33: return reportsStgs.getDataColumn33() == null? "": reportsStgs.getDataColumn33(); 
				case 34: return reportsStgs.getDataColumn34() == null? "": reportsStgs.getDataColumn34(); 
				case 35: return reportsStgs.getDataColumn35() == null? "": reportsStgs.getDataColumn35(); 
				case 36: return reportsStgs.getDataColumn36() == null? "": reportsStgs.getDataColumn36(); 
				case 37: return reportsStgs.getDataColumn37() == null? "": reportsStgs.getDataColumn37(); 
				case 38: return reportsStgs.getDataColumn38() == null? "": reportsStgs.getDataColumn38(); 
				case 39: return reportsStgs.getDataColumn39() == null? "": reportsStgs.getDataColumn39(); 
				case 40: return reportsStgs.getDataColumn40() == null? "": reportsStgs.getDataColumn40();
			}
		}
		return "";
	}
	public ExceptionCode writeSingleTonData(List<SingletonTileVb> singletonlst,String tileCaption,int rowNum,SXSSFSheet sheet, Map<Integer, XSSFCellStyle>  styls) {
		ExceptionCode exceptionCode = new ExceptionCode();
		try {
			//Row rowT = sheet.createRow(rowNum);
			Row rowH = null;
			Cell cellT = null;
			Cell cellH = null;
			Cell cellHData = null;
			String[] headerNames = {tileCaption,"Data Point 1","Data Point 2","Data Point 3","Data Point 4","Data Point 5"};
			String[] subHeaderNames = {"Pre-Caption","Value","Post-Caption","Detail"};
			
			/*
			 * cellT = rowT.createCell(0); cellT.setCellValue(tileCaption);
			 * cellT.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL_ALT));
			 */
			
			int ctr = 1;
			while(ctr <= 5) {
				//rowNum = rowNum+1;
				rowH = sheet.createRow(rowNum);
				for(int ctrCell = 0;ctrCell < 6;ctrCell++) {
					if(ctr == 1) {
						cellH = rowH.createCell(ctrCell);
						cellH.setCellStyle(styls.get(CELL_STYLE_HEADER_CAP_COL_TOP));
						cellH.setCellValue(headerNames[ctrCell]);	
					}else {
						if(ctrCell == 0) {
							cellH = rowH.createCell(ctrCell);
							cellH.setCellStyle(styls.get(CELL_STYLE_SINGLETON_CAP_COL_TOP));
							cellH.setCellValue(subHeaderNames[ctr-2]);	
						}else {
							cellHData = rowH.createCell(ctrCell);
							cellHData.setCellStyle(styls.get(CELL_STYLE_DETAILS_CAP_COL));
							int cellNum = ctrCell-1;
							if (cellNum < singletonlst.size()) {
								String preCaption = ValidationUtil.isValid(singletonlst.get(cellNum).getPreCaption()) ? singletonlst.get(cellNum).getPreCaption() :"";
								String postCaption = ValidationUtil.isValid(singletonlst.get(cellNum).getPostCaption()) ? singletonlst.get(cellNum).getPostCaption() :"";
								String toolTip = ValidationUtil.isValid(singletonlst.get(cellNum).getToolTip()) ? singletonlst.get(cellNum).getToolTip() :"";
								String prefix = ValidationUtil.isValid(singletonlst.get(cellNum).getPrefix()) ? singletonlst.get(cellNum).getPrefix() :"";
								String suffix = ValidationUtil.isValid(singletonlst.get(cellNum).getSuffix()) ? singletonlst.get(cellNum).getSuffix() :"";
								String sourceCol = ValidationUtil.isValid(singletonlst.get(cellNum).getSourceCol()) ? singletonlst.get(cellNum).getSourceCol() :"";
								switch (ctr) {
								case 2:
									cellHData.setCellValue(preCaption);
									break;
								case 3:
									cellHData.setCellValue(prefix + sourceCol + suffix);
									break;
								case 4:
									cellHData.setCellValue(postCaption);
									break;
								case 5:
									cellHData.setCellValue(toolTip);
									break;
								}
							}
						}
					}
				}
				ctr++;
				rowNum = rowNum+1;
			}
			exceptionCode.setResponse(rowNum);
			exceptionCode.setErrorCode(Constants.SUCCESSFUL_OPERATION);
		}catch(Exception e) {
			exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
			exceptionCode.setErrorMsg(e.getMessage());
		}
		return exceptionCode;
	}
	public static void createImagesinBase64(SXSSFSheet sheet,String screenCapturedImgPath,String exportImage) {
		try {
			
			String capturedImage =screenCapturedImgPath+"IMG.png";
			sheet.setDisplayGridlines(false);
			Row row1 = sheet.createRow(0);
			String base64ImageString = exportImage.replace("data:image/png;base64,", "");
			byte[] data = DatatypeConverter.parseBase64Binary(base64ImageString);
			File fileImg = new File(capturedImage);
			if(fileImg.exists())
				fileImg.delete();
			fileImg.createNewFile();
			OutputStream outputStream = new BufferedOutputStream(new FileOutputStream(fileImg));
			outputStream.write(data);
			outputStream.close();
			
			Image image = Image.getInstance(capturedImage);
			image.setScaleToFitLineWhenOverflow(true);
		}catch(Exception e) {
			e.printStackTrace();
		}
	}
	public int writeTileCaption(String tileCaption,int rowNum,SXSSFSheet sheet, Map<Integer, XSSFCellStyle>  styls) {
		try {
			//rowNum = rowNum+1;
			Cell cellT = null;
			Row rowCaption = sheet.createRow(rowNum);
			cellT = rowCaption.createCell(0);
			cellT.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
			cellT.setCellValue(tileCaption);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return rowNum;
	}
	public static void deleteExportImage(String capturedImage) {
		try {
			File fileImg = new File(capturedImage);
			if(fileImg.exists())
				fileImg.delete();
		}catch(Exception e) {
			e.printStackTrace();
		}
	}
	public static int writeErrorToExcel(Workbook workBook,SXSSFSheet sheet,Map<Integer, XSSFCellStyle>  styls,String errorMsg,int rowNum,String tileCaption) {
		rowNum = rowNum+1;
		Row row = sheet.createRow(rowNum);
		Cell cell = row.createCell(0);
		cell.setCellValue(tileCaption);
		cell.setCellStyle(styls.get(CELL_STYLE_SUMMERY_CAP_COL));
		rowNum = rowNum+1;
		row = sheet.createRow(rowNum);
		cell = row.createCell(0);
		cell.setCellValue(errorMsg);
		cell.setCellStyle(styls.get(CELL_STYLE_DETAILS_CAP_COL));
		return rowNum;
	}
}