# VineKeeper: SENG202 Project Overview
VineKeeper is a powerful tool designed to help you manage, explore, and expand your knowledge of wine. Built specifically for Linux systems, VineKeeper offers a comprehensive range of features aimed at both casual enthusiasts and dedicated collectors.


## Running the App
To run the application navigate to the directory where the file is stored via the terminal. The app can be launched with the command "java -jar seng202_2024_team4_phase3.jar". This will launch the app with the data we provide 
which includes around 126,000 wines for you to view. A file called appData will be generated containing the wine data from the application. A second artifact generated is the logs directory. You don’t need to concern 
yourself with either of these and to ensure the smooth running of the application we ask that you not alter these.

## Running the Tests
To run the JUnit tests, the command "./gradlew test" can be used in the terminal. This will run the tests and display whether the build was successful. The test coverage report can be accessed following the path team-4 -> build -> reports -> tests -> coverage -> index.html

## How to reset the database
To reset the database to the default wine entries, the database can be deleted, under the name "appData.db". Any time the app is run, the build will automatically regenerate the default database, so deleting this will allow it to be reset in the next build.

## Prerequisites
- JDK >= 21 [click here to get the latest stable OpenJDK release (as of writing this README)](https://jdk.java.net/18/)
- Gradle [Download](https://gradle.org/releases/) and [Install](https://gradle.org/install/)

## Authors
- Hannah Grace
- Tannin Heeley
- Ben Irvine
- Alex McLauchlan
- Fergus Ord
- Nathan Smith
- SENG202 Teaching team


