package examples;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.vision.util.CommonUtils;

public class XMLToHashMapConverter {

    public static void main(String[] args) {
        String xml = "<columns><column><name>ERROR_CODE</name><type>D</type></column>" +
                     "<column><name>ERROR_DESCRIPTION</name><type>D</type></column>" +
                     "<column><name>ERROR_TYPE_NT</name><type>M</type></column></columns>";

        List<HashMap<String, String>> columnsList = convertToHashMapList(xml);

        // Print the list of HashMaps
        for (HashMap<String, String> map : columnsList) {
            System.out.println(map);
        }
    }

    private static List<HashMap<String, String>> convertToHashMapList(String xml) {
        List<HashMap<String, String>> columnsList = new ArrayList<>();
        String columns = CommonUtils.getXmlTagValue(xml.toUpperCase(), "COLUMNS");
        String[] columnEntries = columns.split("</COLUMN>");
		for (String columnEntry : columnEntries) {
			HashMap<String, String> columnDetails = new HashMap<>();
			columnDetails.put("COLUMN_NAME", CommonUtils.getXmlTagValue(columnEntry.toUpperCase(), "NAME"));
			columnDetails.put("COLUMN_TYPE", CommonUtils.getXmlTagValue(columnEntry.toUpperCase(), "TYPE"));
			columnsList.add(columnDetails);
		}

        return columnsList;
    }
}