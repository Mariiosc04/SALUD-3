package com.miapp.calorias;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.*;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class Excel {

    private static final String EXCEL_FILE = "registro_calorias.xlsx";
    private static final String PDF_FILE = "registro_graficos.pdf";

    public static void exportToExcel(List<String[]> registros) throws IOException {
        
        File archivo = new File(EXCEL_FILE);
        if (archivo.exists()) archivo.delete();

        XSSFWorkbook wb = new XSSFWorkbook();
        XSSFSheet hoja = wb.createSheet("Calorías");

        
        String[] columnas = {"Fecha", "Tipo", "Comida", "Calorías", "Objetivo kcal"};
        Row header = hoja.createRow(0);
        CellStyle estilo = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setBold(true);
        estilo.setFont(font);

        for (int i = 0; i < columnas.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columnas[i]);
            cell.setCellStyle(estilo);
            hoja.setColumnWidth(i, 5000);
        }

        
        int fila = 1;
        DefaultCategoryDataset datasetBarras = new DefaultCategoryDataset();
        DefaultPieDataset datasetPie = new DefaultPieDataset();
        XYSeries serieLineas = new XYSeries("Calorías");

        int index = 1;
        for (String[] r : registros) {
            Row row = hoja.createRow(fila++);
            for (int i = 0; i < r.length; i++) {
                row.createCell(i).setCellValue(r[i]);
            }

            String comida = r[2];
            double calorias = Double.parseDouble(r[3]);
            datasetBarras.addValue(calorias, "Calorías", comida);
            datasetPie.setValue(comida, calorias);
            serieLineas.add(index++, calorias);
        }

        
        JFreeChart chartBarras = ChartFactory.createBarChart(
                "Calorías por Comida", "Comida", "Calorías (kcal)",
                datasetBarras, PlotOrientation.VERTICAL,
                false, true, false);
        chartBarras.setBackgroundPaint(Color.WHITE);

        
        JFreeChart chartPie = ChartFactory.createPieChart(
                "Distribución de Calorías",
                datasetPie, true, true, false);
        chartPie.setBackgroundPaint(Color.WHITE);

        
        XYSeriesCollection datasetLineas = new XYSeriesCollection(serieLineas);
        JFreeChart chartLineas = ChartFactory.createXYLineChart(
                "Evolución de Calorías", "Registro", "Calorías (kcal)",
                datasetLineas, PlotOrientation.VERTICAL,
                false, true, false);

        XYPlot plot = chartLineas.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        plot.setDomainGridlinePaint(Color.GRAY);

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, new Color(79, 129, 189));
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setSeriesShape(0, new Ellipse2D.Double(-3, -3, 6, 6));
        plot.setRenderer(renderer);

       
        File imgBarras = new File("grafico_barras.png");
        File imgPie = new File("grafico_pie.png");
        File imgLineas = new File("grafico_lineas.png");

        
        ChartUtils.saveChartAsPNG(imgBarras, chartBarras, 400, 240);
        ChartUtils.saveChartAsPNG(imgPie, chartPie, 350, 220);
        ChartUtils.saveChartAsPNG(imgLineas, chartLineas, 400, 240);

        
        insertarImagenEnExcel(wb, hoja, imgBarras, 2, 6, 0.8);
        insertarImagenEnExcel(wb, hoja, imgPie, 16, 6, 0.8);
        insertarImagenEnExcel(wb, hoja, imgLineas, 30, 6, 0.8);

        try (FileOutputStream out = new FileOutputStream(EXCEL_FILE)) {
            wb.write(out);
        }

        wb.close();
        System.out.println(" Excel creado correctamente con gráficos ajustados.");
        crearPDFConGraficos(imgBarras, imgPie, imgLineas);
    }

   
    private static void insertarImagenEnExcel(XSSFWorkbook wb, XSSFSheet hoja, File imagen, int fila, int columna, double escala) {
        try (InputStream is = new FileInputStream(imagen)) {
            byte[] bytes = IOUtils.toByteArray(is);
            int pictureIdx = wb.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
            CreationHelper helper = wb.getCreationHelper();
            Drawing<?> drawing = hoja.createDrawingPatriarch();

            ClientAnchor anchor = helper.createClientAnchor();
            anchor.setCol1(columna);
            anchor.setRow1(fila);

            Picture pict = drawing.createPicture(anchor, pictureIdx);
            pict.resize(escala); 
        } catch (Exception e) {
            System.out.println(" Error insertando imagen: " + e.getMessage());
        }
    }

    private static void crearPDFConGraficos(File barras, File pie, File lineas) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDPageContentStream content = new PDPageContentStream(doc, page);

            PDImageXObject imgBarras = PDImageXObject.createFromFile(barras.getPath(), doc);
            PDImageXObject imgPie = PDImageXObject.createFromFile(pie.getPath(), doc);
            PDImageXObject imgLineas = PDImageXObject.createFromFile(lineas.getPath(), doc);

            
            content.drawImage(imgBarras, 50, 520, 480, 150);
            content.drawImage(imgLineas, 50, 330, 480, 150);
            content.drawImage(imgPie, 140, 130, 320, 180);

            content.close();
            doc.save(PDF_FILE);
            System.out.println(" PDF creado correctamente: " + PDF_FILE);
        } catch (IOException e) {
            System.out.println(" Error al crear PDF: " + e.getMessage());
        }
    }
}
