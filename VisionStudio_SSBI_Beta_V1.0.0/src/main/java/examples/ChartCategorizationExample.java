package examples;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.vision.vb.PrdSsbiChartMasterVb;

public class ChartCategorizationExample {

    public static void main(String[] args) {
        String chartName = "COL2D";

        List<PrdSsbiChartMasterVb> chartList = new ArrayList<>();

        PrdSsbiChartMasterVb chart1 = new PrdSsbiChartMasterVb();
        chart1.setChartId("AREA2D");
        chart1.setChartName("Area 2D");
        chart1.setDimension("2D");

        PrdSsbiChartMasterVb chart2 = new PrdSsbiChartMasterVb();
        chart2.setChartId("MSCOL2D");
        chart2.setChartName("Multi series Column 2D");
        chart2.setDimension("3D");

        PrdSsbiChartMasterVb chart3 = new PrdSsbiChartMasterVb();
        chart3.setChartId("COL2D");
        chart3.setChartName("Column 2D");
        chart3.setDimension("2D");

        PrdSsbiChartMasterVb chart4 = new PrdSsbiChartMasterVb();
        chart4.setChartId("BUBBLE");
        chart4.setChartName("Bubble");
        chart4.setDimension("OTHER");

        PrdSsbiChartMasterVb chart5 = new PrdSsbiChartMasterVb();
        chart5.setChartId("BAR2D");
        chart5.setChartName("Bar 2D");
        chart5.setDimension("2D");

        chartList.add(chart1);
        chartList.add(chart2);
        chartList.add(chart3);
        chartList.add(chart4);
        chartList.add(chart5);

        // Find the dimension of the specified chartName
        String targetDimension = chartList.stream()
                .filter(chart -> chart.getChartId().equals(chartName))
                .map(PrdSsbiChartMasterVb::getDimension)
                .findFirst()
                .orElse(null);

        if (targetDimension != null) {
            // Categorize charts based on the target dimension
            List<PrdSsbiChartMasterVb> categorizedCharts = chartList.stream()
                    .filter(chart -> chart.getDimension().equals(targetDimension))
                    .collect(Collectors.toList());

            System.out.println("Charts categorized under dimension: " + targetDimension);
            categorizedCharts.forEach(chart ->
                    System.out.println(" - Chart ID: " + chart.getChartId() + ", Chart Name: " + chart.getChartName()));
        } else {
            System.out.println("No charts found with the specified chartName: " + chartName);
        }
    }
}
