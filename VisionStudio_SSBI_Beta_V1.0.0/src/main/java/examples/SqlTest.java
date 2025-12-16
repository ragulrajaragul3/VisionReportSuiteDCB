package examples;

import java.time.YearMonth;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class SqlTest {

	public static void main(String[] args) {
		YearMonth yearMonthObject = YearMonth.of(2023, 01);
		int daysInMonth = yearMonthObject.lengthOfMonth();
		//System.out.println(" daysInMonth : "+daysInMonth);
		String yearMonth = "202312";
		int month = Integer.parseInt(yearMonth.substring(4,yearMonth.length()));
		int year = Integer.parseInt(yearMonth.substring(0,4));
		//System.out.println(" month : "+month);
		//System.out.println(" year : "+year);
		Calendar mycal = new GregorianCalendar(year, month, 1);
		int t = mycal.getActualMaximum(Calendar.DAY_OF_MONTH);
		//System.out.println(" t : "+t);
	}

}
