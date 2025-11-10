package com.example.util;

import java.io.*;
import java.awt.Desktop;
// NOTE: This class requires iText/OpenPDF library (com.lowagie.text) which is not included
// This file is not currently used in the project - PDF generation is handled in FacturaService
// If you want to use this, add the dependency: implementation 'com.github.librepdf:openpdf:1.3.30'
/*
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
*/

// Simple PDF exporter for Factura objects.
// You will need to adapt Factura, Cliente and DetalleFactura references to match your project's package and class names.
// DISABLED: Requires external library. Use FacturaService.exportInvoiceToPdf() instead.
@Deprecated
public class PdfFacturaExporter {

    // Replace or adapt these model classes with your actual model classes.
    public static class Factura {
        public String numero;
        public String fecha;
        public Cliente cliente;
        public java.util.List<DetalleFactura> detalles;
        public double total;
        public String getNumero() { return numero; }
        public String getFecha() { return fecha; }
        public Cliente getCliente() { return cliente; }
        public java.util.List<DetalleFactura> getDetalles() { return detalles; }
        public double getTotal() { return total; }
    }

    public static class Cliente {
        public String nombre;
        public String getNombre() { return nombre; }
        public String toString() { return nombre; }
    }

    public static class DetalleFactura {
        public String descripcion;
        public int cantidad;
        public double precioUnitario;
        public double getSubtotal() { return cantidad * precioUnitario; }
        public String getDescripcion() { return descripcion; }
        public int getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }
    }

    // DISABLED: Requires com.lowagie.text library
    public static File generarPdfFactura(Factura factura) throws Exception {
        throw new UnsupportedOperationException("This method requires iText/OpenPDF library. Use FacturaService.exportInvoiceToPdf() instead.");
        /*
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, baos);
        document.open();

        // Encabezado
        document.add(new Paragraph("Factura Nº: " + factura.getNumero()));
        document.add(new Paragraph("Fecha: " + factura.getFecha()));
        if (factura.getCliente() != null) {
            document.add(new Paragraph("Cliente: " + factura.getCliente().getNombre()));
        }
        document.add(Chunk.NEWLINE);

        // Tabla simples
        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidths(new float[]{4, 1, 1, 1});
        tabla.addCell("Descripción");
        tabla.addCell("Cant.");
        tabla.addCell("P. Unit");
        tabla.addCell("Total");

        if (factura.getDetalles() != null) {
            for (DetalleFactura d : factura.getDetalles()) {
                tabla.addCell(d.getDescripcion());
                tabla.addCell(String.valueOf(d.getCantidad()));
                tabla.addCell(String.format("%.2f", d.getPrecioUnitario()));
                tabla.addCell(String.format("%.2f", d.getSubtotal()));
            }
        }

        document.add(tabla);
        document.add(Chunk.NEWLINE);
        document.add(new Paragraph("Total: " + String.format("%.2f", factura.getTotal())));

        document.close();

        Path temp = Files.createTempFile("factura-" + (factura.getNumero()==null?"null":factura.getNumero()) + "-", ".pdf");
        Files.write(temp, baos.toByteArray(), StandardOpenOption.WRITE);
        File pdfFile = temp.toFile();
        pdfFile.deleteOnExit();
        return pdfFile;
        */
    }

    public static void abrirPdf(File pdf) throws IOException {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(pdf);
        } else {
            throw new UnsupportedOperationException("No se puede abrir el PDF automáticamente en este sistema.");
        }
    }
}
