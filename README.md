# Credit Card Parser

A Java program to extract **Date, Description, Amount, and Transaction Type** from multiple bank statement PDFs (HDFC, ICICI, Axis, Kotak Mahindra, SBI) and save the data into a **CSV file**.

## Features
- Parses bank statements using **Apache PDFBox**.
- Handles multiple banks and different formats.
- Outputs a consolidated **output.csv** with all transactions.
- Easy to extend for additional banks or PDF formats.

## Usage
1. Place your PDF bank statements in the project folder.
2. Update the `pdfFiles` array in `CreditCardParser.java` with your PDF filenames.
3. Compile and run the program:

```bash
javac -cp ".;pdfbox-app-2.0.35.jar" CreditCardParser.java
java -cp ".;pdfbox-app-2.0.35.jar;." CreditCardParser
