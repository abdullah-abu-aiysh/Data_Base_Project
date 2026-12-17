Animal Rescue Organization - Database Project
=============================================

Folder contents
---------------
1_Project/AnimalRescueApp   Java Swing application (NetBeans, Maven project)
2_SQL/AnimalRescue.sql      All DDL and DML statements (PostgreSQL)
3_Diagrams/                 UML class diagram, Crow's Foot ERD, relational mapping (draw.io)
                            + images of the mapping and of the ERD from pgAdmin
4_Other/Requirements.txt    The requirements (problem description)
4_Other/REQUIREMENTS_CHECK.md  Each requirement and where it is in the database and the program

How to run
----------
1. PostgreSQL: create a database named animal_rescue, open the Query Tool
   on it and run 2_SQL/AnimalRescue.sql.
2. In 1_Project/AnimalRescueApp, copy db.properties.example to db.properties
   and write your PostgreSQL user and password in it.
3. NetBeans: File > Open Project > AnimalRescueApp, then Run Project (F6).
   Maven downloads the PostgreSQL JDBC driver and JasperReports automatically
   (internet needed the first time).
4. Log in with:  admin / admin123

Without db.properties the program still opens, on temporary sample data
(shown in the status bar at the bottom of the main window).

Main features: one screen per table (incl. employee care for animals), dates
picked from a calendar, animal status updated automatically by adoptions and
foster placements, and three JasperReports reports (viewer + PDF) in "التقارير".

طريقة التشغيل باختصار
---------------------
1. أنشئ قاعدة بيانات باسم animal_rescue في pgAdmin وشغّل الملف 2_SQL/AnimalRescue.sql
2. انسخ db.properties.example باسم db.properties واكتب فيه اسم المستخدم وكلمة مرور PostgreSQL
3. افتح المشروع في NetBeans وشغّله (F6)
4. اسم المستخدم: admin   كلمة المرور: admin123
