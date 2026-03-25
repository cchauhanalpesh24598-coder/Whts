package com.example.exceltable;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.graphics.Color;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class MainActivity extends Activity {
    
    private TableLayout tableLayout;
    private EditText textBox1, textBox2;
    private Button btnParse, btnClear, btnCopyAll, btnToggleFloating;
    private ArrayList<TableRow> dataRows;
    private int selectedRowIndex = -1;
    private int currentAutoFillRow = 0;
    private DataManager dataManager;
    private boolean floatingButtonEnabled = false;
    private String[] columnHeaders = {
        "Bank Name", "Applicant Name", "Status", "Reason of CNV", 
        "Latitude", "Longitude", "Area", "KM"
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize DataManager
        dataManager = DataManager.getInstance(this);
        
        // Initialize views
        tableLayout = (TableLayout) findViewById(R.id.tableLayout);
        textBox1 = (EditText) findViewById(R.id.textBox1);
        textBox2 = (EditText) findViewById(R.id.textBox2);
        btnParse = (Button) findViewById(R.id.btnParse);
        btnClear = (Button) findViewById(R.id.btnClear);
        btnCopyAll = (Button) findViewById(R.id.btnCopyAll);
        btnToggleFloating = (Button) findViewById(R.id.btnToggleFloating);
        
        dataRows = new ArrayList<TableRow>();
        
        // Create table
        createTable();
        
        // Load data from DataManager
        loadTableFromDataManager();
        
        // Set button listeners
        btnParse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                parseAndFillData();
            }
        });
        
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearInputs();
            }
        });
        
        btnCopyAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyAllFilledRows();
            }
        });
        
        btnToggleFloating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleFloatingButton();
            }
        });
    }
    
    private void createTable() {
        // Create header row
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(Color.parseColor("#4CAF50"));
        headerRow.setPadding(5, 5, 5, 5);
        
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView tv;
            
            // Column 0: Bank Name - 180px (SAME AS BEFORE - NO CHANGE)
            // YE WIDTH KAM/ZYADA KARNE SE BANK NAME COLUMN KA SIZE CHANGE HOGA
            if (i == 0) {
                tv = createTextViewWithCustomWidth(columnHeaders[i], true, 180);
            }
            // Column 1: Applicant Name - 350px (BADA KIYA - FOR LONG NAMES)
            // YE WIDTH KAM/ZYADA KARNE SE APPLICANT NAME COLUMN KA SIZE CHANGE HOGA
            else if (i == 1) {
                tv = createTextViewWithCustomWidth(columnHeaders[i], true, 350);
            }
            // Column 5: Longitude - 250px (BADA KIYA - FOR COORDINATES)
            // YE WIDTH KAM/ZYADA KARNE SE LONGITUDE COLUMN KA SIZE CHANGE HOGA
            else if (i == 5) {
                tv = createTextViewWithCustomWidth(columnHeaders[i], true, 250);
            }
            // Baaki sab columns - 150px (CHHOTA - Status, Reason, Latitude, Area, KM)
            // YE WIDTH KAM/ZYADA KARNE SE BAAKI COLUMNS KA SIZE CHANGE HOGA
            else {
                tv = createTextView(columnHeaders[i], true);
            }
            
            headerRow.addView(tv);
        }
        tableLayout.addView(headerRow);
        
        // Create 10 EMPTY data rows (no sample data)
        String[] emptyRow = {"", "", "", "", "", "", "", ""};
        
        for (int i = 0; i < 10; i++) {
            TableRow dataRow = createDataRow(i, emptyRow);
            dataRows.add(dataRow);
            tableLayout.addView(dataRow);
        }
    }
    
    private TableRow createDataRow(final int rowIndex, String[] data) {
        TableRow row = new TableRow(this);
        row.setBackgroundColor(Color.WHITE);
        row.setPadding(2, 2, 2, 2);
        
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView tv;
            
            // Column 0: Bank Name - 180px (SAME AS BEFORE - NO CHANGE)
            // YE WIDTH KAM/ZYADA KARNE SE BANK NAME COLUMN KA SIZE CHANGE HOGA
            if (i == 0) {
                tv = createTextViewWithCustomWidth(data[i], false, 180);
            }
            // Column 1: Applicant Name - 350px (BADA KIYA - FOR LONG NAMES)
            // YE WIDTH KAM/ZYADA KARNE SE APPLICANT NAME COLUMN KA SIZE CHANGE HOGA
            else if (i == 1) {
                tv = createTextViewWithCustomWidth(data[i], false, 350);
            }
            // Column 5: Longitude - 250px (BADA KIYA - FOR COORDINATES)
            // YE WIDTH KAM/ZYADA KARNE SE LONGITUDE COLUMN KA SIZE CHANGE HOGA
            else if (i == 5) {
                tv = createTextViewWithCustomWidth(data[i], false, 250);
            }
            // Baaki sab columns - 150px (CHHOTA - Status, Reason, Latitude, Area, KM)
            // YE WIDTH KAM/ZYADA KARNE SE BAAKI COLUMNS KA SIZE CHANGE HOGA
            else {
                tv = createTextView(data[i], false);
            }
            
            tv.setTag("col_" + i);
            
            // Add light gray border around cells
            android.graphics.drawable.GradientDrawable border = new android.graphics.drawable.GradientDrawable();
            border.setColor(Color.WHITE);
            border.setStroke(1, Color.parseColor("#CCCCCC"));
            tv.setBackgroundDrawable(border);
            
            row.addView(tv);
        }
        
        // Make row clickable for selection and copy
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectRow(rowIndex);
                copyRowToClipboard(rowIndex);
            }
        });
        
        // Long press for row operations (Edit, Delete, Move)
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showRowOptionsDialog(rowIndex);
                return true;
            }
        });
        
        return row;
    }
    
    private TextView createTextView(String text, boolean isHeader) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(15, 15, 15, 15);
        tv.setTextSize(isHeader ? 14 : 13);
        tv.setTextColor(isHeader ? Color.WHITE : Color.BLACK);
        
        if (isHeader) {
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        
        // Default width for normal columns
        // YE WIDTH KAM/ZYADA KARNE SE CHHOTE COLUMNS KA SIZE CHANGE HOGA
        // (Status, Reason of CNV, Latitude, Area, KM)
        tv.setWidth(150);
        tv.setMinWidth(150);
        tv.setMaxLines(3);
        tv.setSingleLine(false);
        
        // Add border effect
        if (!isHeader) {
            tv.setBackgroundColor(Color.WHITE);
        }
        
        return tv;
    }
    
    private TextView createTextViewWithCustomWidth(String text, boolean isHeader, int customWidth) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(15, 15, 15, 15);
        tv.setTextSize(isHeader ? 14 : 13);
        tv.setTextColor(isHeader ? Color.WHITE : Color.BLACK);
        
        if (isHeader) {
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        
        // Custom width for specific columns
        // YE WIDTH KAM/ZYADA KARNE SE US SPECIFIC COLUMN KA SIZE CHANGE HOGA
        tv.setWidth(customWidth);
        tv.setMinWidth(customWidth);
        tv.setMaxLines(3);
        tv.setSingleLine(false);
        
        // Add border effect
        if (!isHeader) {
            tv.setBackgroundColor(Color.WHITE);
        }
        
        return tv;
    }
    
    private void selectRow(int rowIndex) {
        // Deselect previous row
        if (selectedRowIndex != -1 && selectedRowIndex < dataRows.size()) {
            dataRows.get(selectedRowIndex).setBackgroundColor(Color.WHITE);
        }
        
        // Select new row
        selectedRowIndex = rowIndex;
        dataRows.get(rowIndex).setBackgroundColor(Color.parseColor("#E3F2FD"));
    }
    
    private void parseAndFillData() {
        String text1 = textBox1.getText().toString().trim();
        
        if (text1.isEmpty()) {
            Toast.makeText(this, "Text Box 1 is mandatory!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // AUTO-SELECT NEXT EMPTY ROW (no manual selection needed)
        int targetRow = findNextEmptyRow();
        if (targetRow == -1) {
            Toast.makeText(this, "All rows are filled! Delete a row to add more.", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Parse Text Box 1
        String bankName = extractBankName(text1);
        String reasonOfCNV = extractReasonOfCNV(text1);
        String applicantName = extractApplicantName(text1);
        
        // Parse Text Box 2 (optional)
        String longitude = "";
        String text2 = textBox2.getText().toString().trim();
        if (!text2.isEmpty()) {
            longitude = extractLongitude(text2);
        }
        
        // Fill the auto-selected row
        fillRow(targetRow, bankName, applicantName, reasonOfCNV, longitude);
        selectRow(targetRow);
        currentAutoFillRow = targetRow + 1; // Move to next row for next entry
        
        Toast.makeText(this, "Data filled in Row " + (targetRow + 1), Toast.LENGTH_SHORT).show();
    }
    
    // HELPER: Find next empty row automatically
    private int findNextEmptyRow() {
        for (int i = 0; i < dataRows.size(); i++) {
            if (isRowEmpty(i)) {
                return i;
            }
        }
        return -1; // All rows filled
    }
    
    // HELPER: Check if row is empty
    private boolean isRowEmpty(int rowIndex) {
        TableRow row = dataRows.get(rowIndex);
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView tv = (TextView) row.findViewWithTag("col_" + i);
            if (tv != null && !tv.getText().toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    private String extractBankName(String text) {
        // Extract text inside brackets - e.g., "B.v(Fedbank)" -> "Fedbank"
        Pattern pattern = Pattern.compile("\\(([^)]+)\\)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }
    
    private String extractReasonOfCNV(String text) {
        // Extract text before brackets - e.g., "B.v(Fedbank)" -> "B.v"
        Pattern pattern = Pattern.compile("([^(]+)\\(");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }
    
    private String extractApplicantName(String text) {
        // FLEXIBLE PATTERN to handle variations:
        // "Applicant:", "Applicant Name:", "Applicat:", "ApplicantName:", etc.
        // Matches any word starting with "Applic" (handles typos/variations)
        // Pattern: Applic[a-z]* followed by optional spaces, optional "Name", optional colon/space
        
        Pattern pattern = Pattern.compile(
            "(?i)Applic[a-z]*\\s*(?:Name)?\\s*:?\\s*([^\\n\\d]+?)(?=\\n|\\d+\\)|$)",
            Pattern.CASE_INSENSITIVE
        );
        
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String name = matcher.group(1).trim();
            // Clean up: remove any trailing punctuation or extra spaces
            name = name.replaceAll("[:\\-]+$", "").trim();
            // Remove any number patterns at end (like "1)" or "2:")
            name = name.replaceAll("\\s*\\d+[:\\)].*", "").trim();
            return name;
        }
        
        return "";
    }
    
    private String extractLongitude(String text) {
        // Extract coordinates like "22.1704N71.6667E" and convert to "22.1704,71.6667"
        Pattern pattern = Pattern.compile("(\\d+\\.\\d+)N(\\d+\\.\\d+)E");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String lat = matcher.group(1);
            String lon = matcher.group(2);
            return lat + "," + lon;
        }
        return "";
    }
    
    private void fillRow(int rowIndex, String bankName, String applicantName, 
                         String reasonOfCNV, String longitude) {
        TableRow row = dataRows.get(rowIndex);
        
        // Fill Bank Name (column 0)
        TextView tvBankName = (TextView) row.findViewWithTag("col_0");
        if (tvBankName != null) {
            tvBankName.setText(bankName);
        }
        
        // Fill Applicant Name (column 1)
        TextView tvApplicantName = (TextView) row.findViewWithTag("col_1");
        if (tvApplicantName != null) {
            tvApplicantName.setText(applicantName);
        }
        
        // Column 2 (Status) - ALWAYS REMAINS BLANK (no auto-fill)
        
        // Fill Reason of CNV (column 3)
        TextView tvReason = (TextView) row.findViewWithTag("col_3");
        if (tvReason != null) {
            tvReason.setText(reasonOfCNV);
        }
        
        // Column 4 (Latitude) - ALWAYS REMAINS BLANK (no auto-fill)
        
        // Fill Longitude (column 5) - IMPORTANT: This was the bug!
        TextView tvLongitude = (TextView) row.findViewWithTag("col_5");
        if (tvLongitude != null) {
            tvLongitude.setText(longitude);
        }
        
        // Column 6 (Area) - ALWAYS REMAINS BLANK (no auto-fill)
        // Column 7 (KM) - ALWAYS REMAINS BLANK (no auto-fill)
    }
    
    private void copyRowToClipboard(int rowIndex) {
        TableRow row = dataRows.get(rowIndex);
        StringBuilder rowData = new StringBuilder();
        
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView tv = (TextView) row.findViewWithTag("col_" + i);
            if (tv != null) {
                rowData.append(tv.getText().toString());
                if (i < columnHeaders.length - 1) {
                    rowData.append("\t"); // Tab separated for Excel compatibility
                }
            }
        }
        
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Row Data", rowData.toString());
        clipboard.setPrimaryClip(clip);
        
        Toast.makeText(this, "Row copied! Paste in Excel app", Toast.LENGTH_SHORT).show();
    }
    
    private void clearInputs() {
        textBox1.setText("");
        textBox2.setText("");
        Toast.makeText(this, "Inputs cleared", Toast.LENGTH_SHORT).show();
    }
    
    // LOAD TABLE DATA FROM DataManager
    private void loadTableFromDataManager() {
        ArrayList<DataManager.RowData> savedRows = dataManager.getAllRows();
        
        for (int i = 0; i < savedRows.size() && i < dataRows.size(); i++) {
            DataManager.RowData rowData = savedRows.get(i);
            TableRow tableRow = dataRows.get(i);
            
            // Fill table row with saved data
            setTableCell(tableRow, 0, rowData.bankName);
            setTableCell(tableRow, 1, rowData.applicantName);
            setTableCell(tableRow, 2, rowData.status);
            setTableCell(tableRow, 3, rowData.reasonOfCNV);
            setTableCell(tableRow, 4, rowData.latitude);
            setTableCell(tableRow, 5, rowData.longitude);
            setTableCell(tableRow, 6, rowData.area);
            setTableCell(tableRow, 7, rowData.km);
        }
    }
    
    // Helper: Set table cell value
    private void setTableCell(TableRow row, int colIndex, String value) {
        TextView tv = (TextView) row.findViewWithTag("col_" + colIndex);
        if (tv != null) {
            tv.setText(value);
        }
    }
    
    // TOGGLE FLOATING BUTTON
    private void toggleFloatingButton() {
        if (floatingButtonEnabled) {
            // Stop floating button service
            stopService(new android.content.Intent(this, FloatingButtonService.class));
            floatingButtonEnabled = false;
            btnToggleFloating.setText("Enable Floating Button");
            btnToggleFloating.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"));
            Toast.makeText(this, "Floating button disabled", Toast.LENGTH_SHORT).show();
        } else {
            // Check for overlay permission
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                if (!android.provider.Settings.canDrawOverlays(this)) {
                    // Request overlay permission
                    android.content.Intent intent = new android.content.Intent(
                        android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:" + getPackageName())
                    );
                    startActivityForResult(intent, 1234);
                    return;
                }
            }
            
            // Start floating button service
            startService(new android.content.Intent(this, FloatingButtonService.class));
            floatingButtonEnabled = true;
            btnToggleFloating.setText("Disable Floating Button");
            btnToggleFloating.setBackgroundColor(android.graphics.Color.parseColor("#FF5722"));
            Toast.makeText(this, "Floating button enabled! Minimize app to see it.", Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload table data when returning from QuickEntryActivity
        loadTableFromDataManager();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1234) {
            // Check permission again after user returns from settings
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                if (android.provider.Settings.canDrawOverlays(this)) {
                    toggleFloatingButton();
                } else {
                    Toast.makeText(this, "Permission denied! Cannot show floating button.", 
                                 Toast.LENGTH_LONG).show();
                }
            }
        }
    }
    
    // COPY ALL FILLED ROWS to clipboard
    private void copyAllFilledRows() {
        StringBuilder allData = new StringBuilder();
        int filledCount = 0;
        
        for (int i = 0; i < dataRows.size(); i++) {
            if (!isRowEmpty(i)) {
                TableRow row = dataRows.get(i);
                for (int j = 0; j < columnHeaders.length; j++) {
                    TextView tv = (TextView) row.findViewWithTag("col_" + j);
                    if (tv != null) {
                        allData.append(tv.getText().toString());
                        if (j < columnHeaders.length - 1) {
                            allData.append("\t"); // Tab separated
                        }
                    }
                }
                allData.append("\n"); // New line after each row
                filledCount++;
            }
        }
        
        if (filledCount == 0) {
            Toast.makeText(this, "No data to copy!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("All Rows Data", allData.toString());
        clipboard.setPrimaryClip(clip);
        
        Toast.makeText(this, filledCount + " rows copied! Paste in Excel", Toast.LENGTH_LONG).show();
    }
    
    // SHOW ROW OPTIONS DIALOG (Edit, Delete, Move Up, Move Down)
    private void showRowOptionsDialog(final int rowIndex) {
        final CharSequence[] options = {"Edit Row", "Delete Row", "Move Up", "Move Down"};
        
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Row " + (rowIndex + 1) + " Options");
        builder.setItems(options, new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                switch (which) {
                    case 0: // Edit Row
                        editRow(rowIndex);
                        break;
                    case 1: // Delete Row
                        deleteRow(rowIndex);
                        break;
                    case 2: // Move Up
                        moveRow(rowIndex, rowIndex - 1);
                        break;
                    case 3: // Move Down
                        moveRow(rowIndex, rowIndex + 1);
                        break;
                }
            }
        });
        builder.show();
    }
    
    // EDIT ROW - Show dialog to edit each cell
    private void editRow(final int rowIndex) {
        final TableRow row = dataRows.get(rowIndex);
        final String[] currentValues = new String[columnHeaders.length];
        
        // Get current values
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView tv = (TextView) row.findViewWithTag("col_" + i);
            currentValues[i] = tv != null ? tv.getText().toString() : "";
        }
        
        // Create edit dialog with all fields
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(20, 20, 20, 20);
        
        final EditText[] editTexts = new EditText[columnHeaders.length];
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView label = new TextView(this);
            label.setText(columnHeaders[i] + ":");
            label.setTextSize(12);
            layout.addView(label);
            
            editTexts[i] = new EditText(this);
            editTexts[i].setText(currentValues[i]);
            editTexts[i].setTextSize(12);
            layout.addView(editTexts[i]);
        }
        
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Row " + (rowIndex + 1));
        builder.setView(layout);
        builder.setPositiveButton("Save", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                // Update row with edited values
                for (int i = 0; i < columnHeaders.length; i++) {
                    TextView tv = (TextView) row.findViewWithTag("col_" + i);
                    if (tv != null) {
                        tv.setText(editTexts[i].getText().toString());
                    }
                }
                Toast.makeText(MainActivity.this, "Row updated!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    // DELETE ROW - Clear all cell values
    private void deleteRow(final int rowIndex) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Delete Row?");
        builder.setMessage("Are you sure you want to delete Row " + (rowIndex + 1) + "?");
        builder.setPositiveButton("Delete", new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                TableRow row = dataRows.get(rowIndex);
                // Clear all cells in the row
                for (int i = 0; i < columnHeaders.length; i++) {
                    TextView tv = (TextView) row.findViewWithTag("col_" + i);
                    if (tv != null) {
                        tv.setText("");
                    }
                }
                Toast.makeText(MainActivity.this, "Row deleted!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    // MOVE ROW - Swap data with another row
    private void moveRow(int fromIndex, int toIndex) {
        if (toIndex < 0 || toIndex >= dataRows.size()) {
            Toast.makeText(this, "Cannot move row outside table!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        TableRow fromRow = dataRows.get(fromIndex);
        TableRow toRow = dataRows.get(toIndex);
        
        // Swap all cell values
        for (int i = 0; i < columnHeaders.length; i++) {
            TextView fromTv = (TextView) fromRow.findViewWithTag("col_" + i);
            TextView toTv = (TextView) toRow.findViewWithTag("col_" + i);
            
            if (fromTv != null && toTv != null) {
                String temp = fromTv.getText().toString();
                fromTv.setText(toTv.getText().toString());
                toTv.setText(temp);
            }
        }
        
        Toast.makeText(this, "Row moved!", Toast.LENGTH_SHORT).show();
    }
}
