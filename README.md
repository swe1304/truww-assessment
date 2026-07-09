# Google Sheets Reader

A small Java program that connects to the Google Sheets API using a service
account, reads data from a spreadsheet, and prints the rows to the console.

## Prerequisites

- Java 17+ (JDK)
- Maven 3.6+
- A Google Cloud service account JSON key that has been granted at least
  **Viewer** access to the target spreadsheet (share the sheet with the
  service account's `client_email`).

## Install dependencies

Dependencies are managed by Maven and declared in `pom.xml`. To download them
and compile the project:

```bash
mvn clean package
```

This produces a self-contained runnable jar at
`target/truww-assessment.jar` (all dependencies are bundled via the Maven
Shade plugin).

## Required environment variables

| Variable                        | Required | Description                                                                 |
|----------------------------------|----------|-------------------------------------------------------------------------------|
| `GOOGLE_APPLICATION_CREDENTIALS` | Yes      | Absolute path to the service account JSON key file.                          |
| `SPREADSHEET_ID`                 | Yes      | The spreadsheet ID (the long ID between `/d/` and `/edit` in the sheet URL).  |
| `SHEET_RANGE`                    | No       | Sheet/tab name or A1 range to read. Defaults to `Class Data`.                |

Place your service account key file wherever you like (it must **not** be
committed to version control). This repo's `.gitignore` already excludes a
local `credentials/` folder, so a convenient option is to drop the key at
`credentials/service-account.json`.

## Run the script

Using the packaged jar:

```bash
export GOOGLE_APPLICATION_CREDENTIALS="$(pwd)/credentials/service-account.json"
export SPREADSHEET_ID="1ohb09wXcnq7edjCP5WhUKj8qAgcxX3d9_YjfjBmm3V8"
# optional, defaults to "Class Data"
export SHEET_RANGE="Class Data"

java -jar target/truww-assessment.jar
```

Or directly with Maven (no packaging step required):

```bash
mvn -q compile exec:java -Dexec.mainClass=GoogleSheetsReader
```

### Running from IntelliJ IDEA

The `GoogleSheetsReader` run configuration under **Run > Edit Configurations…** already has
`GOOGLE_APPLICATION_CREDENTIALS`, `SPREADSHEET_ID`, and `SHEET_RANGE` set as
environment variables pointing at `credentials/service-account.json`. Just
click Run.

## Example output

```
[Student Name, Gender, Class Level, Home State, Major, Extracurricular Activity]
[Alexandra, Female, 4. Senior, CA, English, Drama Club]
[Andrew, Male, 1. Freshman, SD, Math, Lacrosse]
...
```

## How it works

`src/main/java/GoogleSheetsReader.java`:

1. Reads the credentials path and target spreadsheet from environment
   variables.
2. Builds an authenticated `Sheets` API client using
   `GoogleCredentials` scoped to `SheetsScopes.SPREADSHEETS_READONLY`.
3. Calls `spreadsheets().values().get(spreadsheetId, range)` to fetch the
   raw row data.
4. Prints each row to stdout.
