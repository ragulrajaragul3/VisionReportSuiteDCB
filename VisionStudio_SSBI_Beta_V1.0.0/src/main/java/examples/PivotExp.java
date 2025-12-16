package examples;

	import java.util.*;
	import java.util.stream.Collectors;

	class Sale {
	    String region;
	    String product;
	    double amount;

	    public Sale(String region, String product, double amount) {
	        this.region = region;
	        this.product = product;
	        this.amount = amount;
	    }

	    public String getRegion() {
	        return region;
	    }

	    public String getProduct() {
	        return product;
	    }

	    public double getAmount() {
	        return amount;
	    }
	}

	public class PivotExp {
	    public static void main(String[] args) {
	        List<Sale> sales = Arrays.asList(
	            new Sale("North", "Apple", 1200),
	            new Sale("North", "Banana", 900),
	            new Sale("South", "Apple", 1500),
	            new Sale("South", "Banana", 700),
	            new Sale("North", "Apple", 800),
	            new Sale("South", "Apple", 600)
	        );

	        // Pivot Table: Summing up sales amount grouped by region and product
	        Map<String, Map<String, Double>> pivotTable = sales.stream()
	            .collect(Collectors.groupingBy(
	                Sale::getRegion,
	                Collectors.groupingBy(
	                    Sale::getProduct,
	                    Collectors.summingDouble(Sale::getAmount)
	                )
	            ));

	        // Print the pivot table
	        pivotTable.forEach((region, productMap) -> {
	            System.out.println("Region: " + region);
	            productMap.forEach((product, totalAmount) -> 
	                System.out.println("  " + product + ": " + totalAmount)
	            );
	        });
	    }
	}

