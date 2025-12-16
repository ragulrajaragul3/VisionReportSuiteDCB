package examples;

import com.vision.util.ValidationUtil;

public class Test {
public static void main(String[] args) {
	////System.out.println(Pattern.matches("[a-z]", "pavithra"));//true
	
	String fileName = ValidationUtil.encode("Financials/ Daily - Income Statement [Month-To-Date]_9999");
	//System.out.println(fileName);
	/*String newName = "";
	String[] strArr = {"[","]","/","\\","?","*",":"};
	for(String str : strArr) {
		if(fileName.contains(str)) {
			fileName = fileName.replaceAll("\\"+str, " ");
			//System.out.println("fileName : "+fileName);
		}
	}*/

}
public void findSpecialChars(String fileName) {
	
}
}
