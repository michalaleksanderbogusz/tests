# TestInterviewProject

This Java project fetches data from BitMEX and generates a weekly summary for the 10 most liquid instruments.

## Requirements

- Java 21
- Maven 3.x

## Project Structure


TestsInterviewProject/
├─ pom.xml
└─ src/
└─ main/
└─ java/
└─ example/
└─ BitmexWeeklySummary.java


## How to Run

1. Open a terminal in the project root directory (where `pom.xml` is located).

2. Compile the project:

mvn clean compile

3. Rum the project

mvn exec:java

If everything is configured correctly, the console will display a weekly summary for the 10 most liquid instruments.


