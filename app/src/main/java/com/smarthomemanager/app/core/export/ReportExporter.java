package com.smarthomemanager.app.core.export;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import com.smarthomemanager.app.core.util.CurrencyFormatter;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.HomeExpense;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ReportExporter {

    private ReportExporter() {
    }

    public static File exportAssetsCsv(Context context, List<Asset> assets) throws IOException {
        File dir = new File(context.getCacheDir(), "exports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "home_assets_inventory.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("Asset ID,Name,Category,Brand,Model,Serial Number,Condition,Status,Purchase Price\n");
        for (Asset a : assets) {
            sb.append(csv(a.getAssetId())).append(',')
              .append(csv(a.getAssetName())).append(',')
              .append(csv(a.getCategory().getLabel())).append(',')
              .append(csv(a.getBrand())).append(',')
              .append(csv(a.getModelNumber())).append(',')
              .append(csv(a.getSerialNumber())).append(',')
              .append(csv(a.getCondition().getLabel())).append(',')
              .append(csv(a.getStatus().getLabel())).append(',')
              .append(csv(CurrencyFormatter.formatPaise(a.getPurchasePricePaise()))).append("\n");
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    public static File exportExpensesCsv(Context context, List<HomeExpense> expenses) throws IOException {
        File dir = new File(context.getCacheDir(), "exports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "home_expenses_report.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("Expense ID,Category,Description,Amount,Payment Method,Status\n");
        for (HomeExpense e : expenses) {
            sb.append(csv(e.getExpenseId())).append(',')
              .append(csv(e.getCategory())).append(',')
              .append(csv(e.getDescription())).append(',')
              .append(csv(CurrencyFormatter.formatPaise(e.getAmountPaise()))).append(',')
              .append(csv(e.getPaymentMethod())).append(',')
              .append(csv(e.getPaymentStatus())).append("\n");
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    public static File exportSummaryPdf(Context context, String title, List<String> lines, String fileName) throws IOException {
        File dir = new File(context.getCacheDir(), "exports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, fileName);

        PdfDocument pdf = new PdfDocument();
        Paint titlePaint = new Paint();
        titlePaint.setTextSize(16f);
        titlePaint.setFakeBoldText(true);
        Paint bodyPaint = new Paint();
        bodyPaint.setTextSize(11f);

        int pageNum = 1;
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, pageNum).create();
        PdfDocument.Page page = pdf.startPage(info);
        Canvas canvas = page.getCanvas();
        int y = 50;
        canvas.drawText(title, 40, y, titlePaint);
        y += 30;

        for (String line : lines) {
            if (y > 790) {
                pdf.finishPage(page);
                pageNum++;
                info = new PdfDocument.PageInfo.Builder(595, 842, pageNum).create();
                page = pdf.startPage(info);
                canvas = page.getCanvas();
                y = 50;
            }
            canvas.drawText(line, 40, y, bodyPaint);
            y += 18;
        }
        pdf.finishPage(page);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            pdf.writeTo(fos);
        } finally {
            pdf.close();
        }
        return file;
    }

    private static String csv(String s) {
        if (s == null) return "";
        return """ + s.replace(""", """") + """;
    }
}
