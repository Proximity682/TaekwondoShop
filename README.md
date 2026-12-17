# Taekwondo Equipment Shop

Курсов проект по Основи на програмирането

Автор: Огнян Начев, факултетен номер 24180076.

Програмата представлява система за управление на наличности в магазин за таекуондо екипировка.

## Функционалности
- Преглед на продукти в таблица от база данни.
- Добавяне, редактиране и изтриване на продукти.
- Обновяване на таблицата.
- Проверка на въведените данни и потвърждение при изтриване.

## Технологии
- JDK 21 (64-bit)
- Java Swing
- Microsoft SQL Server Express (MSSQL)
- Microsoft JDBC Driver for SQL Server 13.6.3
- Windows Authentication

## Настройка
1. Инсталирайте JDK 21, SQL Server Express и SQL Server Management Studio.
2. В SSMS изпълнете скрипта `setup.sql`. Ако таблицата вече съществува, скриптът не я изтрива и не добавя повторно примерните записи.
3. В SQL Server Configuration Manager активирайте TCP/IP за SQLEXPRESS, ако е изключен, и рестартирайте услугата.
4. В SSMS изпълнете `SELECT * FROM sys.dm_tcp_listener_states;` и проверете TCP порта за TSQL.
5. Изтеглете драйвера от [Microsoft](https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server). Създайте подпапка `lib` в проекта. Поставете в нея JAR файла за jre11 и съответстващия x64 DLL файл за Windows Authentication от една и съща версия на драйвера. Тези зависимости не се съхраняват в Git.
6. Windows потребителят трябва да има достъп до базата данни taekwondoshop и права за SELECT, INSERT, UPDATE и DELETE.

## Стартиране (Windows)

Отворете терминал в главната папка на проекта и изпълнете:

```powershell
.\run.bat
```

По подразбиране програмата използва локален SQL Server на порт 61247. Ако портът е различен (например 1433), задайте действителния порт:

```powershell
.\run.bat 1433
```

Използва се Windows Authentication, затова не се въвеждат потребителско име и парола в Java кода. За локалния учебен проект е включена настройката trustServerCertificate=true.

## Файлове

- `src/TaekwondoShop.java` — основно приложение.
- `src/TestConnection.java` — първоначален тест на връзката с базата (с локалния порт от разработката).
- `setup.sql` — създаване на база данни и примерни продукти.
- `run.bat` — компилиране и стартиране на програмата.
