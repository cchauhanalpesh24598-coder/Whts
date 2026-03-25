# Excel Table App - Complete Guide

## App Ki Khas Baat:
✅ Pure Java + XML (No AndroidX, No external libraries)
✅ AIDE IDE me directly run hoga
✅ 10 rows ka Excel-style table with 8 columns
✅ Auto-parsing WhatsApp text se Bank Name, Applicant Name, Reason of CNV
✅ Auto-parsing OCR text se Longitude (coordinates)
✅ Row select karke copy karo aur Excel app me paste karo

## AIDE me Kaise Setup Karen:

### Step 1: AIDE me Project Import
1. AIDE app kholo
2. "Open Project" ya "Import" option select karo
3. Is folder ko select karo

### Step 2: Folder Structure Check
```
ExcelTableApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── example/
│   │       │           └── exceltable/
│   │       │               └── MainActivity.java
│   │       ├── res/
│   │       │   └── layout/
│   │       │       └── activity_main.xml
│   │       └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

### Step 3: Build & Run
1. AIDE me "Build" button dabao
2. Build successful hone par "Run" button dabao
3. App emulator ya real device me open hoga

## App Kaise Use Kare:

### Method 1: WhatsApp Text Parse Karna
1. Table me koi bhi row select karo (row blue highlight ho jayegi)
2. Text Box 1 me WhatsApp text paste karo:
   ```
   B.v(Fedbank)
   
   1)Applicant:Arvindbhai keshubhai Talsaniya 
   2)malnar:-self
   3)bisnness:- lasan veche chhe
   ```
3. "Parse & Fill" button dabao
4. Selected row me automatically fill ho jayega:
   - Bank Name: Fedbank
   - Applicant Name: Arvindbhai keshubhai Talsaniya
   - Reason of CNV: B.v

### Method 2: WhatsApp + OCR Text Dono Parse Karna
1. Row select karo
2. Text Box 1 me WhatsApp text paste karo
3. Text Box 2 me OCR text paste karo:
   ```
   Feb08, 2026 05:42pm 22.1704N71.6677E ROAD
   Sherthali PANJARAPOL Gujarat
   ```
4. "Parse & Fill" button dabao
5. Row me fill hoga:
   - Bank Name, Applicant Name, Reason of CNV (Text Box 1 se)
   - Longitude: 22.1704,71.6677 (Text Box 2 se)

### Method 3: Data Copy Karke Excel Me Paste
1. Jis row ka data chahiye, us row ko click karo
2. Automatic clipboard me copy ho jayega (Toast message dikhega)
3. Apni Excel app kholo
4. Desired row me paste karo (Tab-separated format me data paste hoga)

## Columns Ka Order:
1. Bank Name - Text Box 1 se auto-fill
2. Applicant Name - Text Box 1 se auto-fill
3. Status - Blank (manually bharna padega)
4. Reason of CNV - Text Box 1 se auto-fill
5. Latitude - Blank (manually bharna padega)
6. Longitude - Text Box 2 se auto-fill
7. Area - Blank (manually bharna padega)
8. KM - Blank (manually bharna padega)

## Parsing Logic:

### Text Box 1 (WhatsApp Text):
- **Bank Name**: Brackets () ke andar ka text extract hota hai
  - Input: "B.v(Fedbank)" → Output: "Fedbank"
  - Input: "F.v(ICICI Bank)" → Output: "ICICI Bank"

- **Reason of CNV**: Brackets se pehle ka text extract hota hai
  - Input: "B.v(Fedbank)" → Output: "B.v"
  - Input: "F.v(SBI)" → Output: "F.v"

- **Applicant Name**: "Applicant:" ya "Applicant Name:" ke baad ka naam extract hota hai
  - Input: "Applicant:Ramesh Kumar" → Output: "Ramesh Kumar"
  - Input: "Applicant Name: Priya Patel" → Output: "Priya Patel"

### Text Box 2 (OCR Text):
- **Longitude**: Coordinate format "22.1704N71.6677E" ko "22.1704,71.6677" me convert hota hai
  - Input: "22.1704N71.6677E" → Output: "22.1704,71.6677"
  - Input: "23.0225N72.5714E" → Output: "23.0225,72.5714"

## Important Notes:

1. **Text Box 1 Mandatory Hai**: Bina text paste kiye "Parse & Fill" kaam nahi karega
2. **Text Box 2 Optional Hai**: Agar coordinate nahi chahiye to khali chhod sakte ho
3. **Row Selection**: Data fill karne se pehle row select karna zaroori hai
4. **Clear Inputs**: "Clear Inputs" button se dono text boxes saaf ho jayenge
5. **Sample Data**: App me pehle se 10 rows me sample data hai testing ke liye
6. **Flexible Parsing**: App future me aane wale similar format ke text ko bhi parse kar sakta hai

## Troubleshooting:

### Agar app run nahi ho raha:
- Check karo ki AIDE me Java 8 support enabled hai
- Build clean karo aur phir se build karo
- Device/Emulator restart karo

### Agar parsing sahi nahi ho rahi:
- Check karo ki text format example jaise hi hai
- Bank name brackets me hona chahiye
- "Applicant:" keyword text me hona chahiye
- Coordinates "N" aur "E" ke saath hone chahiye

### Agar copy nahi ho raha:
- Row ko click/touch karo
- Toast message "Row copied!" dikhna chahiye
- Excel app me paste karne se pehle cursor sahi jagah rakho

## Future Enhancements (Optional):
- Manual edit functionality
- Save/Load table data
- Export to CSV
- More parsing patterns

---
**Developer Note**: Ye app AIDE IDE ke liye specially design kiya gaya hai. Koi external dependency nahi hai, sab kuch pure Java + XML me hai.
