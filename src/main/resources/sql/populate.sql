INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (1, 'Chardonnay Reserve', 2019, 'Chardonnay', 45.00, 'Sunset Winery', 1, 0, 'A rich and buttery Chardonnay with notes of oak.', 1);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (2, 'Cabernet Sauvignon Grand', 2017, 'Cabernet Sauvignon', 60.00, 'Mountain Peak Vineyards', 0, 1, 'A robust Cabernet with hints of black currant and spice.', 2);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (3, 'Pinot Noir Elegance', 2021, 'Pinot Noir', 55.00, 'Red Hills Estate', 1, 1, 'A delicate Pinot Noir with flavors of cherry and earth.', 3);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (4, 'Syrah Bold', 2018, 'Syrah', 50.00, 'Bold Vineyards', 0, 0, 'A full-bodied Syrah with notes of blackberry and pepper.', 1);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (5, 'Sauvignon Blanc Fresh', 2020, 'Sauvignon Blanc', 40.00, 'Fresh Start Wines', 1, 1, 'A crisp Sauvignon Blanc with vibrant citrus flavors.', 2);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (6, 'Merlot Classic', 2016, 'Merlot', 35.00, 'Classic Cellars', 0, 1, 'A smooth Merlot with plum and chocolate undertones.', 3);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (7, 'Zinfandel Rich', 2019, 'Zinfandel', 65.00, 'Rich Vineyards', 1, 0, 'A bold Zinfandel with complex notes of dark fruit.', 1);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (8, 'Riesling Sweet', 2022, 'Riesling', 30.00, 'Sweet Hills Winery', 1, 1, 'A sweet Riesling with floral and honey notes.', 2);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (9, 'Malbec Reserve', 2018, 'Malbec', 70.00, 'Reserve Estates', 0, 0, 'A robust Malbec with notes of blackberry and oak.', 3);
--SPLIT
INSERT INTO "WineTable" ("ID", "Name", "Vintage", "Variety", "Price", "Winery", "Wishlisted", "Favourited", "Description", "LocID")
VALUES (10, 'Grenache Blend', 2020, 'Grenache', 55.00, 'Blend Winery', 1, 1, 'A well-balanced Grenache with red fruit and spice.', 1);
--SPLIT

INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (1, 90, 1);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (2, 85, 2);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (3, 92, 3);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (4, 80, 1);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (5, 88, 2);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (6, 86, 3);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (7, 84, 1);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (8, 91, 2);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (9, 83, 3);
--SPLIT
INSERT INTO "JudgedBy" ("WineID", "Score", "Taster_ID")
VALUES (10, 89, 1);
--SPLIT

INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (1, 'Notes of oak and vanilla.', 1);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (2, 'Hints of black currant and pepper.', 2);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (3, 'Cherry and earthy flavors.', 3);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (4, 'Blackberry and spice with a full body.', 4);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (5, 'Vibrant citrus with a crisp finish.', 5);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (6, 'Plum and chocolate undertones.', 6);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (7, 'Dark fruit complexity.', 7);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (8, 'Floral and honey notes.', 8);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (9, 'Blackberry and oak flavors.', 9);
--SPLIT
INSERT INTO "TastingNote" ("Tasting_Note_ID", "Note", "Wine_ID")
VALUES (10, 'Red fruit and spice balance.', 10);
--SPLIT

INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (1, 'Best Chardonnay 2021');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (2, 'Top Cabernet Sauvignon 2020');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (3, 'Best Pinot Noir 2022');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (4, 'Top Syrah 2019');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (5, 'Best Sauvignon Blanc 2022');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (6, 'Top Merlot 2017');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (7, 'Best Zinfandel 2020');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (8, 'Top Riesling 2023');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (9, 'Best Malbec 2021');
--SPLIT
INSERT INTO "WineAwards" ("Wine_ID", "Award")
VALUES (10, 'Top Grenache Blend 2021');
