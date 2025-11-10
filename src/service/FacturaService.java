package service;

import model.Factura;
import repository.FacturaRepository;

import java.io.File;
import java.util.List;

public class FacturaService {
    private final FacturaRepository repo;

    public FacturaService(File storage) { this.repo = new FacturaRepository(storage); }

    public void guardar(Factura f) { repo.add(f); }
    public List<Factura> listar() { return repo.findAll(); }


public void exportAllToCsv(java.io.File outFile) {
    java.util.List<model.Factura> all = listar();
    try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.OutputStreamWriter(new java.io.FileOutputStream(outFile), java.nio.charset.StandardCharsets.UTF_8))) {
        pw.println("numero;fecha;cliente;iva;total");
        for (model.Factura f : all) {
            pw.println(f.getNumero()+";"+f.getFecha()+";"+f.getClienteDni()+";"+f.getIvaPercent()+";"+f.getTotal());
        }
    } catch (Exception e) { e.printStackTrace(); }
}

public void exportInvoiceToPdf(model.Factura factura, java.io.File outFile) {
    // Generate PDF using manual PDF generation (no external library required)
    try {
        writeSimplePdf(factura, null, outFile);
    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Error exportando PDF: " + e.getMessage(), e);
    }
}

public void exportInvoiceToPdf(model.Factura factura, model.Cliente cliente, java.io.File outFile) {
    // Generate PDF using manual PDF generation (no external library required)
    try {
        writeSimplePdf(factura, cliente, outFile);
    } catch (Exception e) {
        e.printStackTrace();
        throw new RuntimeException("Error exportando PDF: " + e.getMessage(), e);
    }
}

// Professional PDF writer - creates a clean, well-formatted invoice
private void writeSimplePdf(model.Factura factura, model.Cliente cliente, java.io.File outFile) throws Exception {
    // Calculate totals
    double subtotal = 0.0;
    for (model.LineaFactura lf : factura.getLineas()) {
        subtotal += lf.getSubtotal();
    }
    double ivaAmount = subtotal * (factura.getIvaPercent() / 100.0);
    double total = factura.getTotal();

    // PDF construction with improved layout
    java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
    java.util.List<Long> xref = new java.util.ArrayList<>();
    java.nio.charset.Charset ascii = java.nio.charset.StandardCharsets.US_ASCII;

    buffer.write("%PDF-1.4\n".getBytes(ascii));

    // 1. Catalog
    xref.add((long) buffer.size());
    String catalog = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
    buffer.write(catalog.getBytes(ascii));

    // 2. Pages
    xref.add((long) buffer.size());
    String pages = "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n";
    buffer.write(pages.getBytes(ascii));

    // 3. Page (A4: 595 x 842 points)
    xref.add((long) buffer.size());
    String page = "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> >>\nendobj\n";
    buffer.write(page.getBytes(ascii));

    // 4. Contents - Professional layout
    StringBuilder content = new StringBuilder();
    
    int pageWidth = 595;
    int pageHeight = 842;
    int margin = 50;
    int leftX = margin;
    int rightX = pageWidth - margin;
    
    // Work directly with Y coordinates from bottom (PDF native system)
    // Start near top of page: pageHeight - margin = high Y value
    int[] currentY = {pageHeight - margin - 20};
    int lineHeight = 18;
    int sectionSpacing = 10;
    
    // Helper function to add text at current Y position (Y from bottom)
    java.util.function.BiConsumer<String, Integer> addText = (text, fontSize) -> {
        if (currentY[0] < margin + 20) return; // Prevent drawing too low
        content.append("BT\n");
        content.append("/F1 ").append(fontSize).append(" Tf\n");
        content.append("0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", leftX, currentY[0], escapePdfText(text)));
        content.append("ET\n");
    };
    
    java.util.function.BiConsumer<String, Integer> addTextBold = (text, fontSize) -> {
        if (currentY[0] < margin + 20) return;
        content.append("BT\n");
        content.append("/F2 ").append(fontSize).append(" Tf\n");
        content.append("0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", leftX, currentY[0], escapePdfText(text)));
        content.append("ET\n");
    };
    
    java.util.function.BiConsumer<String, Integer> addTextRight = (text, fontSize) -> {
        if (currentY[0] < margin + 20) return;
        // Calculate approximate text width
        double textWidth = text.length() * fontSize * 0.6;
        int xPos = (int)(rightX - textWidth);
        content.append("BT\n");
        content.append("/F1 ").append(fontSize).append(" Tf\n");
        content.append("0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", xPos, currentY[0], escapePdfText(text)));
        content.append("ET\n");
    };
    
    // Helper to draw a horizontal line at current Y
    java.util.function.Consumer<Integer> drawLine = (y) -> {
        if (y < margin + 20) return;
        content.append("q\n");
        content.append("0.7 0.7 0.7 RG\n");
        content.append("1 w\n");
        content.append(String.format("%d %d m\n", leftX, y));
        content.append(String.format("%d %d l\n", rightX, y));
        content.append("S\n");
        content.append("Q\n");
    };
    
    // HEADER SECTION - Start from top
    addTextBold.accept("FACTURA", 24);
    currentY[0] -= (lineHeight + 5);
    addText.accept("Numero: " + factura.getNumero(), 11);
    currentY[0] -= lineHeight;
    addText.accept("Fecha: " + factura.getFecha().toString(), 11);
    currentY[0] -= (sectionSpacing * 2);
    drawLine.accept(currentY[0]);
    currentY[0] -= (sectionSpacing + 5);
    
    // CLIENT INFORMATION SECTION
    addTextBold.accept("DATOS DEL CLIENTE", 12);
    currentY[0] -= (lineHeight + 5);
    
    if (cliente != null) {
        addText.accept("Nombre: " + cliente.getNombre(), 10);
        currentY[0] -= lineHeight;
        addText.accept("DNI: " + cliente.getDni(), 10);
        currentY[0] -= lineHeight;
        if (cliente.getDireccion() != null && !cliente.getDireccion().trim().isEmpty()) {
            addText.accept("Direccion: " + cliente.getDireccion(), 10);
            currentY[0] -= lineHeight;
        }
        String localidad = cliente.getPoblacion();
        if (cliente.getCp() != null && !cliente.getCp().trim().isEmpty()) {
            localidad += " (" + cliente.getCp() + ")";
        }
        if (cliente.getProvincia() != null && !cliente.getProvincia().trim().isEmpty()) {
            localidad += ", " + cliente.getProvincia();
        }
        if (!localidad.trim().isEmpty()) {
            addText.accept("Localidad: " + localidad, 10);
            currentY[0] -= lineHeight;
        }
        if (cliente.getTelefono() != null && !cliente.getTelefono().trim().isEmpty()) {
            addText.accept("Telefono: " + cliente.getTelefono(), 10);
            currentY[0] -= lineHeight;
        }
    } else {
        addText.accept("DNI: " + factura.getClienteDni(), 10);
        currentY[0] -= lineHeight;
    }
    
    currentY[0] -= (sectionSpacing * 2);
    drawLine.accept(currentY[0]);
    currentY[0] -= (sectionSpacing + 5);
    
    // ARTICLES TABLE HEADER
    addTextBold.accept("DETALLE DE ARTICULOS", 12);
    currentY[0] -= (lineHeight + 10);
    
    // Table header with better spacing
    int col1X = leftX;
    int col3X = leftX + 320; // Price
    int col4X = leftX + 380; // Quantity
    int col5X = rightX - 80; // Subtotal
    
    // Header row
    addTextBold.accept("Codigo - Descripcion", 10);
    content.append("BT\n/F2 10 Tf\n0 0 0 rg\n");
    content.append(String.format("[1 0 0 1 %d %d] Tm (Precio) Tj\n", col3X, currentY[0]));
    content.append("ET\n");
    content.append("BT\n/F2 10 Tf\n0 0 0 rg\n");
    content.append(String.format("[1 0 0 1 %d %d] Tm (Cant.) Tj\n", col4X, currentY[0]));
    content.append("ET\n");
    content.append("BT\n/F2 10 Tf\n0 0 0 rg\n");
    content.append(String.format("[1 0 0 1 %d %d] Tm (Subtotal) Tj\n", col5X, currentY[0]));
    content.append("ET\n");
    currentY[0] -= lineHeight;
    drawLine.accept(currentY[0]);
    currentY[0] -= 5;
    
    // ARTICLES ROWS
    for (model.LineaFactura lf : factura.getLineas()) {
        if (currentY[0] < margin + 50) break; // Prevent overflow
        String desc = lf.getArticulo().getDescripcion();
        String codigo = lf.getArticulo().getCodigo();
        String descCompleta = codigo + " - " + desc;
        if (descCompleta.length() > 30) {
            descCompleta = descCompleta.substring(0, 27) + "...";
        }
        
        // Description
        content.append("BT\n/F1 9 Tf\n0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", col1X, currentY[0], escapePdfText(descCompleta)));
        content.append("ET\n");
        
        // Price
        String precioStr = String.format("%.2f", lf.getArticulo().getPrecio());
        content.append("BT\n/F1 9 Tf\n0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", col3X, currentY[0], escapePdfText(precioStr)));
        content.append("ET\n");
        
        // Quantity
        content.append("BT\n/F1 9 Tf\n0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%d) Tj\n", col4X, currentY[0], lf.getCantidad()));
        content.append("ET\n");
        
        // Subtotal
        String subtotalStr = String.format("%.2f", lf.getSubtotal());
        content.append("BT\n/F1 9 Tf\n0 0 0 rg\n");
        content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", col5X, currentY[0], escapePdfText(subtotalStr)));
        content.append("ET\n");
        
        currentY[0] -= lineHeight;
    }
    
    currentY[0] -= sectionSpacing;
    drawLine.accept(currentY[0]);
    currentY[0] -= (sectionSpacing + 5);
    
    // TOTALS SECTION
    String subtotalStr = String.format("%.2f EUR", subtotal);
    addText.accept("Subtotal (sin IVA):", 10);
    addTextRight.accept(subtotalStr, 10);
    currentY[0] -= lineHeight;
    
    String ivaStr = String.format("%.2f EUR", ivaAmount);
    addText.accept("IVA (" + String.format("%.2f", factura.getIvaPercent()) + "%):", 10);
    addTextRight.accept(ivaStr, 10);
    currentY[0] -= (lineHeight + 5);
    
    drawLine.accept(currentY[0]);
    currentY[0] -= (sectionSpacing + 5);
    
    // TOTAL
    String totalStr = String.format("%.2f EUR", total);
    addTextBold.accept("TOTAL A PAGAR:", 14);
    content.append("BT\n/F2 14 Tf\n0 0 0 rg\n");
    double totalTextWidth = totalStr.length() * 14 * 0.6;
    int totalX = (int)(rightX - totalTextWidth);
    content.append(String.format("[1 0 0 1 %d %d] Tm (%s) Tj\n", totalX, currentY[0], escapePdfText(totalStr)));
    content.append("ET\n");
    
    currentY[0] -= (lineHeight + 10);
    drawLine.accept(currentY[0]);
    currentY[0] -= (sectionSpacing * 2);
    
    // FOOTER
    addText.accept("Gracias por su compra", 10);
    
    // Write content stream
    byte[] contentBytes = content.toString().getBytes(ascii);
    // Calculate offset before writing the object
    xref.add((long) buffer.size());
    String contentObj = String.format("4 0 obj\n<< /Length %d >>\nstream\n", contentBytes.length);
    buffer.write(contentObj.getBytes(ascii));
    buffer.write(contentBytes);
    buffer.write("\nendstream\nendobj\n".getBytes(ascii));

    // 5. Font 1 - Helvetica (Regular)
    xref.add((long) buffer.size());
    String font1 = "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n";
    buffer.write(font1.getBytes(ascii));

    // 6. Font 2 - Helvetica-Bold
    xref.add((long) buffer.size());
    String font2 = "6 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n";
    buffer.write(font2.getBytes(ascii));

    // xref table
    long xrefStart = buffer.size();
    buffer.write("xref\n".getBytes(ascii));
    buffer.write(String.format("0 %d\n", xref.size() + 1).getBytes(ascii));
    buffer.write(String.format("%010d %05d f \n", 0, 65535).getBytes(ascii));
    for (long offset : xref) {
        buffer.write(String.format("%010d %05d n \n", offset, 0).getBytes(ascii));
    }

    // trailer
    buffer.write("trailer\n".getBytes(ascii));
    buffer.write(String.format("<< /Size %d /Root 1 0 R >>\n", xref.size() + 1).getBytes(ascii));
    buffer.write("startxref\n".getBytes(ascii));
    buffer.write(String.valueOf(xrefStart).getBytes(ascii));
    buffer.write("\n%%EOF".getBytes(ascii));

    // Ensure parent directory exists
    java.io.File parentDir = outFile.getParentFile();
    if (parentDir != null && !parentDir.exists()) {
        parentDir.mkdirs();
    }
    
    // Write to file
    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outFile)) {
        buffer.writeTo(fos);
        fos.flush();
    }
}

private String escapePdfText(String s) {
    if (s == null) return "";
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        // Escape special PDF characters
        if (c == '\\') {
            sb.append("\\\\");
        } else if (c == '(') {
            sb.append("\\(");
        } else if (c == ')') {
            sb.append("\\)");
        } else if (c >= 32 && c <= 126) {
            // Printable ASCII characters
            sb.append(c);
        } else if (c == '\n' || c == '\r') {
            // Replace newlines with space
            sb.append(' ');
        } else if (c == '€') {
            // Replace Euro symbol with EUR
            sb.append("EUR");
        } else if (c == 'á' || c == 'Á') {
            sb.append('a');
        } else if (c == 'é' || c == 'É') {
            sb.append('e');
        } else if (c == 'í' || c == 'Í') {
            sb.append('i');
        } else if (c == 'ó' || c == 'Ó') {
            sb.append('o');
        } else if (c == 'ú' || c == 'Ú') {
            sb.append('u');
        } else if (c == 'ñ' || c == 'Ñ') {
            sb.append('n');
        } else {
            // Replace other characters with space to avoid encoding issues
            sb.append(' ');
        }
    }
    return sb.toString();
}
}
