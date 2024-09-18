# VineKeeper: SENG202 Project Overview
Welcome to VineKeeper, a desktop-based wine database manager. This application is tested specifically for Linux systems, but is also designed and tested for systems running Windows and MacOS.

VineKeeper allows you to expand your wine knowledge and tastes. Filter wines by country, region, price or vintage to find results relevant to you, and search our extensive database by keywords. Curate your own list of favourite wines, and add wines you'd like to try one day to your wishlist. Write tasting notes for wines you've tried to keep track of your personal wine journey.

Customise your database by adding, editing and deleting wine entries stress-free; the database can be reset within IntelliJ.

## Authors
- Hannah Grace
- Tannin Heeley
- Ben Irvine
- Alex McLaughlan
- Fergus Ord
- Nathan Smith
- SENG202 Teaching team

## About the Database
The SQL wine database included within our application, which contains data for over 115,000 wines, is included within the .jar file and should populate when the app is executed for the first time. If you find that the database only contains 50 entries, or would like to reset the database, open IntelliJ and delete DBwTestData.db (located in src->main->resources->DBwTestData.db), then select 'DO REFACTOR'. Launch your application; the database will populate itself.

## Prerequisites
- JDK >= 21 [click here to get the latest stable OpenJDK release (as of writing this README)](https://jdk.java.net/18/)
- Gradle [Download](https://gradle.org/releases/) and [Install](https://gradle.org/install/)


## Importing Project (Using IntelliJ)
IntelliJ has built-in support for Gradle. To import the project:

- Launch IntelliJ and choose `Open` from the start-up window.
- Select the project and click open
- At this point in the bottom right notifications you may be prompted to 'load gradle scripts', If so, click load

**Note:** *If you run into dependency issues when running the app or the Gradle pop up doesn't appear then open the Gradle sidebar and click the Refresh icon.*

