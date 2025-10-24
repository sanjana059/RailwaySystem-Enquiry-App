
Simple Railway App (SIMPLE version)
==================================

What is this?
- A small Java Swing desktop program that lets you add trains, book tickets, and view bookings.
- This is the SIMPLE version (basic features).

Files in this package:
- com/railway/app/RailwayApp.java   -> The Java source file
- run.bat                          -> Windows batch to compile & run
- README.txt                       -> This file

How to run (Command Prompt)
---------------------------
1. Open Command Prompt.
2. Navigate to the folder where you extracted the ZIP.
   Example:
     cd C:\Users\YourName\Downloads\RailwayApp_simple
3. Compile:
     javac -d . com\railway\app\RailwayApp.java
4. Run:
     java com.railway.app.RailwayApp

How to run (Double-click on Windows)
------------------------------------
- Double-click run.bat. It will compile and run automatically.
- If UAC or antivirus blocks, run cmd and follow the manual steps above.

Notes
-----
- Make sure you have Java JDK installed and 'java' and 'javac' available in PATH.
- Tested on JDK 11+.
