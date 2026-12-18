#!/usr/bin/env bash
# Builds the hand-in folder (Submission/AnimalRescue_Project) and its zip from the repository.
# Run from Git Bash in the repository folder:   bash build_submission.sh
# Safe to run again: it rebuilds the folder from scratch.
set -euo pipefail
cd "$(dirname "$0")"

OUT="Submission/AnimalRescue_Project"
rm -rf Submission
mkdir -p "$OUT/1_Project" "$OUT/2_SQL" "$OUT/3_Diagrams" "$OUT/4_Other"

# 1. Java project (NetBeans / Maven), without build output, local settings or passwords
cp -r AnimalRescueApp "$OUT/1_Project/"
rm -rf "$OUT/1_Project/AnimalRescueApp/target" \
       "$OUT/1_Project/AnimalRescueApp/db.properties" \
       "$OUT/1_Project/AnimalRescueApp/"nbactions*.xml \
       "$OUT/1_Project/AnimalRescueApp/nb-configuration.xml" \
       "$OUT/1_Project/AnimalRescueApp/.idea"

# 2. One SQL file with all DDL and DML
cp database/AnimalRescue.sql "$OUT/2_SQL/"

# 3. Latest diagrams (draw.io sources + images)
cp requirementsAndDiagrams/UML_Diagram.drawio        "$OUT/3_Diagrams/"
cp requirementsAndDiagrams/crowsfootNotation.drawio  "$OUT/3_Diagrams/"
cp mapping/Animal.C/Animal_Rescue_Mapping.drawio     "$OUT/3_Diagrams/"
cp mapping/Animal.C/mapping.png                      "$OUT/3_Diagrams/Mapping.png"
cp "mapping/Animal.C/erd postgresql.png"             "$OUT/3_Diagrams/ERD_pgAdmin.png"

# 4. Other files
cp requirementsAndDiagrams/Requiremnts.txt "$OUT/4_Other/Requirements.txt"
cp database/REQUIREMENTS_CHECK.md "$OUT/4_Other/"
cp database/SUBMISSION_README.txt "$OUT/README.txt"

# Zip for upload
powershell.exe -NoProfile -Command \
  "Compress-Archive -Path 'Submission/AnimalRescue_Project' -DestinationPath 'Submission/AnimalRescue_Project.zip' -Force"

echo "Done:"
du -sh "$OUT" Submission/AnimalRescue_Project.zip
