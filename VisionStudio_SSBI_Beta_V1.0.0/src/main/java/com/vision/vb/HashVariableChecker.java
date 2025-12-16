package com.vision.vb;
import java.util.LinkedHashMap;
import java.util.Map;

public class HashVariableChecker {
    public static void main(String[] args) {
    	//String regex = "#DV\\w*#";
		/*
		 * String regex = "(?i)#dv\\w*#"; String query =
		 * "select * from dual where column1 = #dv_10# AND column2 = #dv_2# AND column3 = #dv_3# AND column4 = #dv_4# AND column5 = #PROMPT_VALUE_1#"
		 * ; Pattern pattern = Pattern.compile(regex); Matcher matcher =
		 * pattern.matcher(query); ArrayList<String> hashVariables = new ArrayList<>();
		 * 
		 * while (matcher.find()) { hashVariables.add(matcher.group()); }
		 * 
		 * // Print the results
		 * System.out.println("Hash variables starting with #DV found in the query:");
		 * hashVariables.forEach(System.out::println);
		 */
    	//
    	
    	 LinkedHashMap<String, String> map = new LinkedHashMap<>();
         map.put("#DV_10#", "first");
         map.put("#DV_2#", "second");
         map.put("#DV_3#", "third");

         StringBuilder xmlOutput = new StringBuilder();

         for (Map.Entry<String, String> entry : map.entrySet()) {
             String key = entry.getKey();
             String filterName = entry.getValue();

             // Extract the number from the key
             String number = key.replaceAll("[^0-9]", "");

             // Append the XML structure
             xmlOutput.append("<#DV_").append(number).append("#>\n")
                      .append("    <FILTER_NAME>").append(filterName).append("</FILTER_NAME>\n")
                      .append("    <FILTER_VALUE>#PROMPT_VALUE_").append(number).append("#</FILTER_VALUE>\n")
                      .append("</#DV_").append(number).append("#>\n");
             
             
             
         }

         // Print the generated XML-like structure
         System.out.println(xmlOutput);
    }
}