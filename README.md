# VineKeeper: SENG202 Project Overview
VineKeeper is a powerful tool designed to help you manage, explore, and expand your knowledge of wine. Built specifically for Linux systems, VineKeeper offers a comprehensive range of features aimed at both casual enthusiasts and dedicated collectors.
## Key Features

### 1. **Advanced Wine Filtering and Search**
- **Filter Wines**: Find the perfect wine by filtering based on country, region, price, or vintage.
- **Keyword Search**: Quickly access wines from our extensive database using keyword-based search.

### 2. **Personalized Wine Lists**
- **Favorites List**: Curate your own collection of favorite wines to keep track of the ones you love.
- **Wishlist**: Save wines you'd like to try in the future to your wishlist, helping you track of wines you'd love to try.

### 3. **Tasting Notes**
- **Wine Journey Tracking**: Document and manage your wine tasting experiences by writing personalized tasting notes for the wines you've tried. This feature helps you record details like flavors, aromas, and your overall impressions of each wine.

### 4. **Wine Database Management**
- **Custom Wine Entries**: Seamlessly add, edit, and delete wine entries to keep your database tailored to your personal needs.

### 5. **Data Visualisation**
- **Custom Graphs**: Visualize your data by creating custom graphs based on wine attributes, allowing you to better understand trends and preferences in your collection.
- **Winery Mapping**: Plot wineries on an integrated map, making it easy to locate and explore wine-producing regions and vineyards.

### 6. **CSV Data Import**
- **Data Expansion**: If you need additional data, VineKeeper allows you to import wine information from external CSV files, ensuring your database stays up to date with the latest trends.


## Running the App
To run the application navigate to the directory where the file is stored via the terminal. The app can be launched with the command "java -jar VineKeeper.jar". This will launch the app with the data we provide 
which includes around 126,000 wines for you to view. A file called appData will be generated containing the wine data from the application. A second artifact generated is the logs directory. You don’t need to concern 
yourself with either of these and to ensure the smooth running of the application we ask that you not alter these.

## Running the Tests
To run the JUnit tests, the command "./gradlew test" can be used in the terminal. This will run the tests and display whether the build was successful. The test coverage report can be accessed following the path team-4 -> build -> reports -> tests -> coverage -> index.html

## How to reset the database
To reset the database to the default wine entries, the database can be deleted, under the name "DBwTestData.db". Any time the app is run, the build will automatically regenerate the default database, so deleting this will allow it to be reset in the next build.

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


