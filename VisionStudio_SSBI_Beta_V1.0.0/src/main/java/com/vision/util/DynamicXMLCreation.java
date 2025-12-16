package com.vision.util;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.vision.vb.SingletonTileVb;

public class DynamicXMLCreation {

    public static void main(String[] args) {
        // Define the number of placeholders
        int numPlaceholders = 5;
        List<SingletonTileVb> singletonLst = new ArrayList<>();
    	SingletonTileVb singletonTileVb = new SingletonTileVb();
    	singletonTileVb.setSourceCol("VALUE1");
    	singletonTileVb.setDataType("T");
    	singletonLst.add(singletonTileVb);
    	singletonTileVb.setSourceCol("VALUE2");
    	singletonTileVb.setDataType("T");
        
        String content;
        content = "<SOURCECOL></SOURCECOL>\n" +
                "<DATA_TYPE></DATA_TYPE>\n" +
                "<PREFIX></PREFIX>\n" +
                "<SUFFIX></SUFFIX>\n" +
                "<NUMBERFORMAT></NUMBERFORMAT>\n" +
                "<SCALING></SCALING>\n" +
                "<PRECAPTION></PRECAPTION>\n" +
                "<POSTCAPTION></POSTCAPTION>\n" +
                "<ColorCode></ColorCode>\n" +
                "<COLOR_DIFF></COLOR_DIFF>\n";
        // Construct XML string
        String xml = IntStream.rangeClosed(1, numPlaceholders)
                .mapToObj(i -> generatePlaceholder(i,content))
                .collect(Collectors.joining("\n", "<PLACEHOLDERS>\n", "\n</PLACEHOLDERS>"));

        // Output the XML string
        System.out.println(xml);
    }
    
    // Generates XML for a single placeholder based on its index
    private static String generatePlaceholder(int index,String content) {
    	
        
        
    	String placeholderName = "PLACEHOLDER" + index;
        
        return String.format("<%s>\n%s</%s>", placeholderName, content, placeholderName);
    }
}
