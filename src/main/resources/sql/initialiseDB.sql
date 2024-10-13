DROP TABLE IF EXISTS "Taster";
CREATE TABLE IF NOT EXISTS "Taster" (
                                        "Taster_ID"	INTEGER,
                                        "TName"	TEXT,
                                        PRIMARY KEY("Taster_ID")
    );
DROP TABLE IF EXISTS "TastingNote";
CREATE TABLE IF NOT EXISTS "TastingNote" (
                                             "Tasting_Note_ID"	INTEGER,
                                             "Note"	TEXT,
                                             "Wine_ID"	INTEGER,
                                             PRIMARY KEY("Tasting_Note_ID"),
    FOREIGN KEY("Wine_ID") REFERENCES "WineTable"("ID") ON DELETE CASCADE
    );
DROP TABLE IF EXISTS "WineAwards";
CREATE TABLE IF NOT EXISTS "WineAwards" (
                                            "Wine_ID"	INTEGER,
                                            "Award"	TEXT,
                                            PRIMARY KEY("Wine_ID","Award")
    );
DROP TABLE IF EXISTS "WineTable";
CREATE TABLE IF NOT EXISTS "WineTable" (
                                           "ID"	INTEGER NOT NULL,
                                           "Name"	TEXT NOT NULL,
                                           "Vintage"	INTEGER NOT NULL,
                                           "Variety"	TEXT NOT NULL,
                                           "Price"	REAL,
                                           "Winery"	TEXT NOT NULL,
                                           "Wishlisted"	INTEGER,
                                           "Favourited"	INTEGER,
                                           "Description"	TEXT,
                                           "LocID"	INTEGER NOT NULL,
                                           PRIMARY KEY("ID")
    );
DROP TABLE IF EXISTS "Location";
CREATE TABLE IF NOT EXISTS "Location" (
                                          "LocID"	INTEGER,
                                          "Country"	TEXT NOT NULL,
                                          "Region"	TEXT NOT NULL,
                                          PRIMARY KEY("LocID")
    );
DROP TABLE IF EXISTS "JudgedBy";
CREATE TABLE IF NOT EXISTS "JudgedBy" (
                                          "WineID"	INTEGER,
                                          "Score"	INTEGER,
                                          "Taster_ID"	INTEGER,
                                          FOREIGN KEY("Taster_ID") REFERENCES "Taster"("Taster_ID"),
    FOREIGN KEY("WineID") REFERENCES "WineTable"("ID") ON DELETE CASCADE
    );

DROP TABLE IF EXISTS "Wineries";
CREATE TABLE IF NOT EXISTS "Wineries" (
                                          "Name"	TEXT NOT NULL,
                                          "Country"	TEXT NOT NULL,
                                          "Latitude"	FLOAT NOT NULL,
                                          "Longitude"	FLOAT NOT NULL,
                                          PRIMARY KEY ("Name")
);

DROP TABLE IF EXISTS "WineType";
CREATE TABLE IF NOT EXISTS "WineType" (
                                          "WineTypeID"	INTEGER,
                                          "WTName"	TEXT,
                                          "Pronunciation"	TEXT,
                                          "Description"	TEXT,
                                          "TryWith"	TEXT,
                                          "Colour"	TEXT,
                                          PRIMARY KEY("WineTypeID")
);

DROP TABLE IF EXISTS "WineCharacteristic";
CREATE TABLE IF NOT EXISTS "WineCharacteristic" (
                                         "CharacteristicID"	INTEGER,
                                         "WCName"	TEXT,
                                         "Definition"	TEXT,
                                         "SecondaryInfo"	TEXT,
                                         "Examples"	TEXT,
                                         PRIMARY KEY("CharacteristicID")
);