package examples;
public class ReplaceNewLine {
	    public static void main(String[] args) {
	        String input = "This is line 1\nThis is line 2\nThis is line 3";
	        System.out.println("Original String:");
	        System.out.println(input);

	        // Replace '\n' with a placeholder (e.g., a unique token)
	        String replaced = input.replace("\n", "{NEWLINE}");
	        System.out.println("\nReplaced String:");
	        System.out.println(replaced);

	        // Retrieve the original string by reversing the replacement
	        String restored = replaced.replace("{NEWLINE}", "\n");
	        System.out.println("\nRestored String:");
	        System.out.println(restored);
	    }
}
