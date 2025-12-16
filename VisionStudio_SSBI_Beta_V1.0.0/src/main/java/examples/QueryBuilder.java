package examples;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.util.*;

public class QueryBuilder {
    public static void main(String[] args) {
    	String xmlInput = "<root> "
                + " <DV_10> "
                + "     <FILTER_NAME>first</FILTER_NAME> "
                + "     <FILTER_VALUE>#PROMPT_VALUE_1#</FILTER_VALUE> "
                + " </DV_10> "
                + " <DV_2> "
                + "     <FILTER_NAME>second</FILTER_NAME> "
                + "     <FILTER_VALUE>#PROMPT_VALUE_4#</FILTER_VALUE> "
                + " </DV_2> "
                + " <DV_3> "
                + "     <FILTER_NAME>third</FILTER_NAME> "
                + "     <FILTER_VALUE>#PROMPT_VALUE_3#</FILTER_VALUE> "
                + " </DV_3> "
                + " <DV_4> "
                + "     <FILTER_NAME>fourth</FILTER_NAME> "
                + "     <FILTER_VALUE>#PROMPT_VALUE_2#</FILTER_VALUE> "
                + " </DV_4> "
             + " </root>";

        // Step 1: Parse XML and store values in a Map
        Map<String, String> filterValues = new HashMap<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xmlInput.getBytes()));

            NodeList dvList = document.getElementsByTagName("*");
            for (int i = 0; i < dvList.getLength(); i++) {
                Element element = (Element) dvList.item(i);
                if ("FILTER_VALUE".equals(element.getTagName())) {
                    String dvTag = element.getParentNode().getNodeName();
                    filterValues.put("#" + dvTag + "#", element.getTextContent());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Step 2: Create the SQL query and replace placeholders
        String query = "select * from dual where column1 = #DV_10# AND column2 = #DV_2# AND column3 = #DV_3# AND column4 = #DV_4# AND column5 = #PROMPT_VALUE_1#";

        // Replace placeholders in the query
        for (Map.Entry<String, String> entry : filterValues.entrySet()) {
            query = query.replace(entry.getKey(), entry.getValue());
        }

        System.out.println("Final SQL Query:");
        System.out.println(query);
    }
}
