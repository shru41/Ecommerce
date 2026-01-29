# 📦 How to Create ZIP File of the Project

## Method 1: Using Windows File Explorer (Easiest)

1. Navigate to: `C:\Users\Dell`
2. Right-click on `product-order-system` folder
3. Select **"Send to"** → **"Compressed (zipped) folder"**
4. Wait for the ZIP file to be created
5. The file will be named `product-order-system.zip`

## Method 2: Using PowerShell

Open PowerShell and run:
```powershell
cd C:\Users\Dell
Compress-Archive -Path product-order-system -DestinationPath product-order-system.zip -Force
```

## Method 3: Using Command Prompt

```cmd
cd C:\Users\Dell
powershell Compress-Archive -Path product-order-system -DestinationPath product-order-system.zip -Force
```

## Method 4: Using 7-Zip (if installed)

```cmd
cd C:\Users\Dell
"C:\Program Files\7-Zip\7z.exe" a -tzip product-order-system.zip product-order-system\
```

## Method 5: Using WinRAR (if installed)

1. Right-click `product-order-system` folder
2. Select **"Add to archive..."**
3. Choose ZIP format
4. Click OK

---

## ZIP File Location

After creating, the ZIP file will be at:
**`C:\Users\Dell\product-order-system.zip`**

---

## File Size Estimate

The ZIP file should be approximately:
- **Without node_modules**: ~5-10 MB
- **With node_modules**: ~100-200 MB (if included)

**Note:** The `.gitignore` file excludes `node_modules` and `target` folders, so the ZIP should be smaller.

---

## What's Included in the ZIP

✅ All source code (Java + React)
✅ Configuration files
✅ Docker files
✅ Documentation
✅ Database scripts
✅ Maven POM files
✅ Package.json

---

## After Creating ZIP

1. **Share it:** Email, cloud storage, USB drive
2. **Extract it:** Right-click → Extract All
3. **Use it:** Follow SETUP_GUIDE.md after extraction

---

## Quick Extract Instructions

After receiving/extracting the ZIP:

1. Extract to desired location
2. Open terminal in extracted folder
3. Run: `docker compose up -d`
4. Run: `cd frontend-client && npm install && npm run dev`
5. Access: http://localhost:3000
