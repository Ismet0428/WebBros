-- Datenbank für den User- und Rollenservice
CREATE DATABASE user_db;

-- Datenbank für den Studiengangservice
CREATE DATABASE studiengang_db;

-- Datenbank für den Studentenservice
CREATE DATABASE studenten_db;

-- Datenbank für den Notenservice
CREATE DATABASE noten_db;

-- Der Berechnungsservice braucht streng genommen keine eigene relationale DB, 
-- da er die Daten on-the-fly aggregiert. Wir lassen ihn hier also erstmal weg.