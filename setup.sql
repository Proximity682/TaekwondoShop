IF DB_ID(N'taekwondoshop') IS NULL
    CREATE DATABASE taekwondoshop;
GO

USE taekwondoshop;
GO

IF OBJECT_ID(N'dbo.equipment', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.equipment (
        id INT PRIMARY KEY,
        name VARCHAR(100),
        brand VARCHAR(100),
        price DECIMAL(10,2),
        qty INT
    );

    INSERT INTO dbo.equipment (id, name, brand, price, qty) VALUES
    (1, 'Dobok', 'Adidas', 89.90, 15),
    (2, 'Head Guard', 'Daedo', 65.00, 8),
    (3, 'Gloves', 'Mooto', 35.90, 20),
    (4, 'Chest Guard', 'Daedo', 110.00, 6),
    (5, 'Kick Pad', 'Adidas', 45.00, 12);
END;
GO

SELECT * FROM dbo.equipment;
