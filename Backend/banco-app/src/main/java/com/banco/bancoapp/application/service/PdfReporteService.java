package com.banco.bancoapp.application.service;

import com.banco.bancoapp.domain.port.in.PdfReporteUseCase;
import com.banco.bancoapp.infrastructure.dto.response.EstadoCuentaResponse;
import com.banco.bancoapp.infrastructure.dto.response.ReporteResponse;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class PdfReporteService implements PdfReporteUseCase {
    private static final Font FONT_TITLE  = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD, new BaseColor(26, 26, 46));
    private static final Font FONT_HEADER = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
    private static final Font FONT_BODY   = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, new BaseColor(60, 60, 60));
    private static final Font FONT_LABEL  = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, new BaseColor(100, 100, 100));

    private static final BaseColor COLOR_HEADER  = new BaseColor(26, 26, 46);
    private static final BaseColor COLOR_CREDITO = new BaseColor(26, 138, 69);
    private static final BaseColor COLOR_DEBITO  = new BaseColor(231, 76, 60);
    private static final BaseColor COLOR_STRIPE  = new BaseColor(248, 249, 250);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] generarPdf(EstadoCuentaResponse reporte) {
        try {
            Document doc = new Document(PageSize.A4.rotate(), 30, 30, 40, 30);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(doc, out);

            doc.open();

            Paragraph titulo = new Paragraph("BANCO — Estado de Cuenta", FONT_TITLE);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(4);
            doc.add(titulo);

            Font fontSub = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, new BaseColor(120, 120, 120));
            Paragraph sub = new Paragraph("Cliente: " + reporte.getClienteNombre() + "  |  ID: " + reporte.getClienteId(), fontSub);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(16);
            doc.add(sub);

            doc.add(sectionTitle("Resumen por Cuenta"));

            PdfPTable resumenTable = new PdfPTable(new float[]{2f, 1.5f, 1.5f, 1.5f, 1.5f, 1.5f, 1f});
            resumenTable.setWidthPercentage(100);
            resumenTable.setSpacingAfter(16);

            addHeaderCell(resumenTable, "N° Cuenta");
            addHeaderCell(resumenTable, "Tipo");
            addHeaderCell(resumenTable, "Saldo Inicial");
            addHeaderCell(resumenTable, "Saldo Disp.");
            addHeaderCell(resumenTable, "Total Créditos");
            addHeaderCell(resumenTable, "Total Débitos");
            addHeaderCell(resumenTable, "Estado");

            boolean stripe = false;
            for (EstadoCuentaResponse.ResumenCuenta rc : reporte.getResumenCuentas()) {
                BaseColor bg = stripe ? COLOR_STRIPE : BaseColor.WHITE;
                addBodyCell(resumenTable, rc.getNumeroCuenta(), bg, Element.ALIGN_LEFT);
                addBodyCell(resumenTable, rc.getTipoCuenta(), bg, Element.ALIGN_CENTER);
                addBodyCell(resumenTable, "$" + rc.getSaldoInicial().toPlainString(), bg, Element.ALIGN_RIGHT);
                addBodyCell(resumenTable, "$" + rc.getSaldoDisponible().toPlainString(), bg, Element.ALIGN_RIGHT);
                addColorCell(resumenTable, "$" + rc.getTotalCreditos().toPlainString(), COLOR_CREDITO, bg);
                addColorCell(resumenTable, "$" + rc.getTotalDebitos().toPlainString(), COLOR_DEBITO, bg);
                addBodyCell(resumenTable, rc.getEstado() ? "Activa" : "Inactiva", bg, Element.ALIGN_CENTER);
                stripe = !stripe;
            }
            doc.add(resumenTable);

            doc.add(sectionTitle("Detalle de Movimientos"));

            PdfPTable detTable = new PdfPTable(new float[]{2f, 2f, 1.5f, 1f, 1.5f, 1f, 1.5f, 1.5f});
            detTable.setWidthPercentage(100);

            addHeaderCell(detTable, "Fecha");
            addHeaderCell(detTable, "Cliente");
            addHeaderCell(detTable, "N° Cuenta");
            addHeaderCell(detTable, "Tipo");
            addHeaderCell(detTable, "Saldo Inicial");
            addHeaderCell(detTable, "Estado");
            addHeaderCell(detTable, "Movimiento");
            addHeaderCell(detTable, "Saldo Disp.");

            stripe = false;
            for (ReporteResponse r : reporte.getMovimientos()) {
                BaseColor bg = stripe ? COLOR_STRIPE : BaseColor.WHITE;
                boolean esCredito = r.getMovimiento().signum() > 0;

                addBodyCell(detTable, r.getFecha().format(FMT), bg, Element.ALIGN_LEFT);
                addBodyCell(detTable, r.getCliente(), bg, Element.ALIGN_LEFT);
                addBodyCell(detTable, r.getNumeroCuenta(), bg, Element.ALIGN_CENTER);
                addBodyCell(detTable, r.getTipoCuenta(), bg, Element.ALIGN_CENTER);
                addBodyCell(detTable, "$" + r.getSaldoInicial().toPlainString(), bg, Element.ALIGN_RIGHT);
                addBodyCell(detTable, r.getEstado() ? "Activa" : "Inactiva", bg, Element.ALIGN_CENTER);
                addColorCell(detTable, "$" + r.getMovimiento().toPlainString(), esCredito ? COLOR_CREDITO : COLOR_DEBITO, bg);
                addBodyCell(detTable, "$" + r.getSaldoDisponible().toPlainString(), bg, Element.ALIGN_RIGHT);
                stripe = !stripe;
            }
            doc.add(detTable);

            doc.add(Chunk.NEWLINE);
            PdfPTable totales = new PdfPTable(new float[]{3f, 1.5f, 1.5f});
            totales.setWidthPercentage(60);
            totales.setHorizontalAlignment(Element.ALIGN_RIGHT);

            addBodyCell(totales, "", BaseColor.WHITE, Element.ALIGN_LEFT);
            addHeaderCell(totales, "Total Créditos");
            addHeaderCell(totales, "Total Débitos");

            addBodyCell(totales, "TOTALES", COLOR_STRIPE, Element.ALIGN_RIGHT);
            addColorCell(totales, "$" + reporte.getTotalCreditos().toPlainString(), COLOR_CREDITO, COLOR_STRIPE);
            addColorCell(totales, "$" + reporte.getTotalDebitos().toPlainString(), COLOR_DEBITO, COLOR_STRIPE);

            doc.add(totales);
            doc.close();

            return out.toByteArray();
        } catch (Exception e) {
            log.error("Error generando PDF: {}", e.getMessage(), e);
            throw new RuntimeException("Error al generar el PDF", e);
        }
    }

    private Paragraph sectionTitle(String text) {
        Font f = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, new BaseColor(26, 26, 46));
        Paragraph p = new Paragraph(text, f);
        p.setSpacingBefore(8);
        p.setSpacingAfter(6);
        return p;
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_HEADER));
        cell.setBackgroundColor(COLOR_HEADER);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text,
                             BaseColor bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_BODY));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(new BaseColor(230, 230, 230));
        table.addCell(cell);
    }

    private void addColorCell(PdfPTable table, String text,
                              BaseColor textColor, BaseColor bg) {
        Font f = new Font(Font.FontFamily.HELVETICA, 8, Font.BOLD, textColor);
        PdfPCell cell = new PdfPCell(new Phrase(text, f));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(new BaseColor(230, 230, 230));
        table.addCell(cell);
    }
}
