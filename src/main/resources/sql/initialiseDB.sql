-- Drop tables if they already exist
DROP TABLE IF EXISTS "JudgedBy";
DROP TABLE IF EXISTS "Location";
DROP TABLE IF EXISTS "Taster";
DROP TABLE IF EXISTS "TastingNote";
DROP TABLE IF EXISTS "WineAwards";
DROP TABLE IF EXISTS "WineTable";

-- Create tables if they do not already exist
CREATE TABLE IF NOT EXISTS "JudgedBy" (
                                          "WineID" INTEGER,
                                          "Score" INTEGER,
                                          "Taster_ID" INTEGER,
                                          FOREIGN KEY("WineID") REFERENCES "WineTable"("ID"),
    FOREIGN KEY("Taster_ID") REFERENCES "Taster"("ID")
    );

CREATE TABLE IF NOT EXISTS "Location" (
                                          "LocID" INTEGER,
                                          "Country" TEXT NOT NULL,
                                          "Region" TEXT NOT NULL,
                                          PRIMARY KEY("LocID")
    );

CREATE TABLE IF NOT EXISTS "Taster" (
                                        "ID" INTEGER,
                                        "TasterName" TEXT,
                                        PRIMARY KEY("ID")
    );

CREATE TABLE IF NOT EXISTS "TastingNote" (
                                             "Tasting_Note_ID" INTEGER,
                                             "Note" TEXT,
                                             "Wine_ID" INTEGER,
                                             FOREIGN KEY("Wine_ID") REFERENCES "WineTable"("ID"),
    PRIMARY KEY("Tasting_Note_ID")
    );

CREATE TABLE IF NOT EXISTS "WineAwards" (
                                            "Wine_ID" INTEGER,
                                            "Award" TEXT,
                                            PRIMARY KEY("Wine_ID", "Award")
    );

CREATE TABLE IF NOT EXISTS "WineTable" (
                                           "ID" INTEGER NOT NULL,
                                           "Name" TEXT NOT NULL,
                                           "Vintage" INTEGER NOT NULL,
                                           "Variety" TEXT NOT NULL,
                                           "Price" REAL,
                                           "Winery" TEXT NOT NULL,
                                           "Wishlisted" INTEGER,
                                           "Favourited" INTEGER,
                                           "Description" TEXT,
                                           "LocID" INTEGER NOT NULL,
                                           PRIMARY KEY("ID")
    );
