# Google Drive PDF Reader

A command-line tool to read and extract text from PDF files stored in Google Drive using a Service Account.

---

## Prerequisites

- Java 11 or higher installed
- A Google account with access to Google Drive
- The PDF file shared with the service account (see setup below)

---

## Google Cloud Setup

### 1. Create a Google Cloud Project

1. Go to [https://console.cloud.google.com](https://console.cloud.google.com)
2. Click **Select a project** → **New Project**
3. Give it a name and click **Create**

### 2. Enable the Google Drive API

1. In your project, go to **APIs & Services** → **Library**
2. Search for **Google Drive API**
3. Click it and press **Enable**

### 3. Create a Service Account

1. Go to **APIs & Services** → **Credentials**
2. Click **+ Create Credentials** → **Service Account**
3. Fill in a name (e.g. `drive-reader`) and click **Create and Continue**
4. Skip the optional role/user steps and click **Done**

### 4. Download the credentials.json

1. On the **Credentials** page, click your newly created service account
2. Go to the **Keys** tab
3. Click **Add Key** → **Create new key** → choose **JSON**
4. The file downloads automatically — this is your `credentials.json`

### 5. Share the Google Drive File with the Service Account

The service account has its own email address (visible in the credentials page or inside `credentials.json` as `client_email`). You must share any file you want to read with this email.

1. Open the PDF in Google Drive
2. Click **Share** (top right)
3. Paste the service account email (e.g. `my-reader@my-project.iam.gserviceaccount.com`)
4. Set permission to **Viewer**
5. Click **Send**

> **Note:** If you want to read all files in a folder, share the folder instead of individual files.

---

## Getting the File ID

From a Google Drive file URL:
```
https://drive.google.com/file/d/19rqeUlWWNFYf068pP6MbxBkk0n4qL1UC/view
```
The file ID is the part between `/d/` and `/view`:
```
19rqeUlWWNFYf068pP6MbxBkk0n4qL1UC
```

---

## Building the Jar

**Prerequisites:** Java 11+ and [Maven](https://maven.apache.org/install.html) installed.

```bash
mvn package
```

This produces `target/drive-reader.jar` — a self-contained jar with all dependencies bundled. Copy it anywhere and run with just Java.

---

## Running the Tool

```bash
java -jar drive-reader.jar <credentials.json> <fileId1,fileId2,...> [output-name]
```

| Argument | Required | Description |
|----------|----------|-------------|
| `credentials.json` | Yes | Path to your service account JSON key |
| `fileId(s)` | Yes | One or more Drive file IDs, comma-separated (no spaces) |
| `output-name` | No | Base name for saved files. If omitted, text is printed to stdout |

**Single file — print to terminal:**
```bash
java -jar drive-reader.jar credentials.json 19rqeUlWWNFYf068pP6MbxBkk0n4qL1UC
```

**Single file — save PDF and text:**
```bash
java -jar drive-reader.jar credentials.json 19rqeUlWWNFYf068pP6MbxBkk0n4qL1UC report
```
Saves `report.pdf` and `report.txt` in the current directory.

**Multiple files — save PDF and text for each:**
```bash
java -jar drive-reader.jar credentials.json fileId1,fileId2,fileId3 report
```
Saves `report_1.pdf`, `report_1.txt`, `report_2.pdf`, `report_2.txt`, etc.

---

## Troubleshooting

| Error | Cause | Fix |
|-------|-------|-----|
| `404 Not Found` | Service account doesn't have access to the file | Share the file with the service account email |
| `403 Forbidden` | Google Drive API not enabled | Enable the Drive API in Google Cloud Console |
| `FileNotFoundException: credentials.json` | Wrong path to credentials file | Provide the correct path to your downloaded JSON key |
| `Invalid JWT` | Credentials file is corrupted or wrong type | Re-download the JSON key from Google Cloud Console |
