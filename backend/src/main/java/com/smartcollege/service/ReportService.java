package com.smartcollege.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;

    public ReportService(AttendanceRecordRepository attendanceRecordRepository,
                         StudentProfileRepository studentProfileRepository,
                         SubjectRepository subjectRepository,
                         SectionRepository sectionRepository) {
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.subjectRepository = subjectRepository;
        this.sectionRepository = sectionRepository;
    }

    public List<AttendanceRecord> queryReportRecords(String type, String filterValue, LocalDate startDate, LocalDate endDate) {
        List<AttendanceRecord> allRecords = attendanceRecordRepository.findAll();
        List<AttendanceRecord> filtered = new ArrayList<>();

        for (AttendanceRecord record : allRecords) {
            LocalDate date = record.getAttendance().getDate();
            boolean dateMatch = true;

            if (startDate != null && date.isBefore(startDate)) dateMatch = false;
            if (endDate != null && date.isAfter(endDate)) dateMatch = false;

            if (!dateMatch) continue;

            switch (type.toLowerCase()) {
                case "daily":
                    if (startDate != null && date.equals(startDate)) {
                        filtered.add(record);
                    }
                    break;
                case "weekly":
                case "monthly":
                    filtered.add(record);
                    break;
                case "subject":
                    if (filterValue != null && record.getAttendance().getSubject().getId().equals(Long.parseLong(filterValue))) {
                        filtered.add(record);
                    }
                    break;
                case "student":
                    if (filterValue != null && record.getStudent().getId().equals(Long.parseLong(filterValue))) {
                        filtered.add(record);
                    }
                    break;
                case "section":
                    if (filterValue != null && record.getAttendance().getSection().getId().equals(Long.parseLong(filterValue))) {
                        filtered.add(record);
                    }
                    break;
                default:
                    filtered.add(record);
            }
        }
        return filtered;
    }

    public byte[] generatePdfReport(String type, String filterValue, LocalDate startDate, LocalDate endDate) {
        List<AttendanceRecord> records = queryReportRecords(type, filterValue, startDate, endDate);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Document Header
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.RED);
            Paragraph title = new Paragraph("SMART COLLEGE ERP - ATTENDANCE REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            String rangeText = "Report Type: " + type.toUpperCase();
            if (startDate != null) rangeText += " | Start Date: " + startDate.format(DateTimeFormatter.ISO_DATE);
            if (endDate != null) rangeText += " | End Date: " + endDate.format(DateTimeFormatter.ISO_DATE);
            
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Paragraph range = new Paragraph(rangeText, subFont);
            range.setAlignment(Element.ALIGN_CENTER);
            range.setSpacingAfter(20);
            document.add(range);

            // Table setup
            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 4f, 4f, 4f, 2f, 2f, 4f, 2f});

            // Styling Table headers
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            String[] headers = {"USN", "Student Name", "Subject", "Section", "Sem", "Date", "Faculty", "Status"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(239, 68, 68)); // Red header
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                table.addCell(cell);
            }

            // Populate Table
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
            for (AttendanceRecord record : records) {
                StudentProfile studentProfile = studentProfileRepository.findByUserId(record.getStudent().getId()).orElse(null);
                
                table.addCell(new PdfPCell(new Phrase(studentProfile != null ? studentProfile.getUsn() : "N/A", cellFont)));
                table.addCell(new PdfPCell(new Phrase(record.getStudent().getName(), cellFont)));
                table.addCell(new PdfPCell(new Phrase(record.getAttendance().getSubject().getCode() + " - " + record.getAttendance().getSubject().getName(), cellFont)));
                table.addCell(new PdfPCell(new Phrase(record.getAttendance().getSection().getName(), cellFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(record.getAttendance().getSubject().getSemester().getNumber()), cellFont)));
                table.addCell(new PdfPCell(new Phrase(record.getAttendance().getDate().format(DateTimeFormatter.ISO_DATE), cellFont)));
                table.addCell(new PdfPCell(new Phrase(record.getAttendance().getFaculty().getName(), cellFont)));
                
                PdfPCell statusCell = new PdfPCell(new Phrase(record.getStatus(), cellFont));
                if ("PRESENT".equalsIgnoreCase(record.getStatus())) {
                    statusCell.setBackgroundColor(new Color(220, 252, 231)); // light green
                } else {
                    statusCell.setBackgroundColor(new Color(254, 226, 226)); // light red
                }
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(statusCell);
            }

            document.add(table);
            document.close();
        } catch (DocumentException e) {
            throw new RuntimeException("Error occurred while creating PDF report", e);
        }

        return out.toByteArray();
    }

    public byte[] generateExcelReport(String type, String filterValue, LocalDate startDate, LocalDate endDate) {
        List<AttendanceRecord> records = queryReportRecords(type, filterValue, startDate, endDate);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attendance Records");

            // Header Font & Style
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Create Headers
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"USN", "Student Name", "Subject Code", "Subject Name", "Section", "Semester", "Date", "Faculty Name", "Status"};
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill rows
            int rowIdx = 1;
            CellStyle presentStyle = workbook.createCellStyle();
            presentStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            presentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            CellStyle absentStyle = workbook.createCellStyle();
            absentStyle.setFillForegroundColor(IndexedColors.ROSE.getIndex());
            absentStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (AttendanceRecord record : records) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);
                StudentProfile studentProfile = studentProfileRepository.findByUserId(record.getStudent().getId()).orElse(null);

                row.createCell(0).setCellValue(studentProfile != null ? studentProfile.getUsn() : "N/A");
                row.createCell(1).setCellValue(record.getStudent().getName());
                row.createCell(2).setCellValue(record.getAttendance().getSubject().getCode());
                row.createCell(3).setCellValue(record.getAttendance().getSubject().getName());
                row.createCell(4).setCellValue(record.getAttendance().getSection().getName());
                row.createCell(5).setCellValue(record.getAttendance().getSubject().getSemester().getNumber());
                row.createCell(6).setCellValue(record.getAttendance().getDate().format(DateTimeFormatter.ISO_DATE));
                row.createCell(7).setCellValue(record.getAttendance().getFaculty().getName());
                
                org.apache.poi.ss.usermodel.Cell statusCell = row.createCell(8);
                statusCell.setCellValue(record.getStatus());
                if ("PRESENT".equalsIgnoreCase(record.getStatus())) {
                    statusCell.setCellStyle(presentStyle);
                } else {
                    statusCell.setCellStyle(absentStyle);
                }
            }

            // Resize columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel sheet", e);
        }

        return out.toByteArray();
    }
}
