package com.ecommerce;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProductDataInit {

    private static final String URL = "jdbc:mysql://localhost:3306/b2c_mall?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return;
        }
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            conn.setAutoCommit(false);
            try {
                insertSpuData(conn);
                insertSkuData(conn);
                insertSpecData(conn);
                conn.commit();
                System.out.println("商品测试数据初始化完成!");
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void insertSpuData(Connection conn) throws SQLException {
        String sql = "INSERT INTO pms_product_spu (name, subtitle, category_id, main_image, sub_images, detail, description, price, original_price, stock, sort, brand, status, sale_count, view_count) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "iPhone 15 Pro Max");
            stmt.setString(2, "Apple旗舰手机，钛金属设计");
            stmt.setLong(3, 2);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20smartphone%20product%20photo%20white%20background&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20back%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20side%20view&image_size=square");
            stmt.setString(6, "iPhone 15 Pro Max采用钛金属设计，搭载A17 Pro芯片，支持USB-C接口。");
            stmt.setString(7, "iPhone 15 Pro Max详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("9999.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("10999.00"));
            stmt.setInt(10, 500);
            stmt.setInt(11, 1);
            stmt.setString(12, "Apple");
            stmt.setInt(13, 1);
            stmt.setInt(14, 12580);
            stmt.setInt(15, 89650);
            stmt.executeUpdate();

            stmt.setString(1, "华为Mate 60 Pro");
            stmt.setString(2, "华为旗舰手机，麒麟芯片");
            stmt.setLong(3, 2);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20smartphone%20product%20photo%20white%20background&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20back%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20side%20view&image_size=square");
            stmt.setString(6, "华为Mate 60 Pro搭载麒麟9000S芯片，支持卫星通话。");
            stmt.setString(7, "华为Mate 60 Pro详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("6999.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("7499.00"));
            stmt.setInt(10, 800);
            stmt.setInt(11, 2);
            stmt.setString(12, "华为");
            stmt.setInt(13, 1);
            stmt.setInt(14, 25680);
            stmt.setInt(15, 156320);
            stmt.executeUpdate();

            stmt.setString(1, "小米14 Ultra");
            stmt.setString(2, "小米旗舰手机，徕卡影像");
            stmt.setLong(3, 2);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20smartphone%20product%20photo%20white%20background&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20back%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20side%20view&image_size=square");
            stmt.setString(6, "小米14 Ultra采用徕卡光学镜头，搭载骁龙8 Gen3处理器。");
            stmt.setString(7, "小米14 Ultra详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("6499.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("6999.00"));
            stmt.setInt(10, 600);
            stmt.setInt(11, 3);
            stmt.setString(12, "小米");
            stmt.setInt(13, 1);
            stmt.setInt(14, 18960);
            stmt.setInt(15, 112580);
            stmt.executeUpdate();

            stmt.setString(1, "MacBook Pro 14英寸");
            stmt.setString(2, "Apple专业级笔记本电脑");
            stmt.setLong(3, 3);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20laptop%20product%20photo%20silver&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20open%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20inch%20side%20view&image_size=square");
            stmt.setString(6, "MacBook Pro 14英寸搭载M3 Pro芯片，配备Liquid Retina XDR显示屏。");
            stmt.setString(7, "MacBook Pro 14英寸详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("14999.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("16999.00"));
            stmt.setInt(10, 300);
            stmt.setInt(11, 4);
            stmt.setString(12, "Apple");
            stmt.setInt(13, 1);
            stmt.setInt(14, 8960);
            stmt.setInt(15, 65320);
            stmt.executeUpdate();

            stmt.setString(1, "联想ThinkPad X1 Carbon");
            stmt.setString(2, "商务旗舰笔记本");
            stmt.setLong(3, 3);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Lenovo%20ThinkPad%20X1%20Carbon%20laptop%20business%20black&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ThinkPad%20X1%20Carbon%20open%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=ThinkPad%20X1%20Carbon%20side%20view&image_size=square");
            stmt.setString(6, "ThinkPad X1 Carbon搭载Intel i7处理器，14英寸2.8K OLED屏幕。");
            stmt.setString(7, "ThinkPad X1 Carbon详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("12999.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("14999.00"));
            stmt.setInt(10, 250);
            stmt.setInt(11, 5);
            stmt.setString(12, "联想");
            stmt.setInt(13, 1);
            stmt.setInt(14, 6580);
            stmt.setInt(15, 45230);
            stmt.executeUpdate();

            stmt.setString(1, "AirPods Pro 2");
            stmt.setString(2, "Apple主动降噪无线耳机");
            stmt.setLong(3, 4);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Apple%20AirPods%20Pro%202%20wireless%20earbuds%20white%20case&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20earbuds%20closeup&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20case%20open&image_size=square");
            stmt.setString(6, "AirPods Pro 2搭载H2芯片，支持自适应降噪，单次充电续航6小时。");
            stmt.setString(7, "AirPods Pro 2详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("1899.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("1999.00"));
            stmt.setInt(10, 1000);
            stmt.setInt(11, 6);
            stmt.setString(12, "Apple");
            stmt.setInt(13, 1);
            stmt.setInt(14, 35680);
            stmt.setInt(15, 189650);
            stmt.executeUpdate();

            stmt.setString(1, "索尼WH-1000XM5");
            stmt.setString(2, "旗舰降噪耳机");
            stmt.setLong(3, 4);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20wireless%20headphones%20black&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20side%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20folded&image_size=square");
            stmt.setString(6, "索尼WH-1000XM5搭载8颗麦克风，支持多点连接，续航30小时。");
            stmt.setString(7, "索尼WH-1000XM5详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("2499.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("2999.00"));
            stmt.setInt(10, 400);
            stmt.setInt(11, 7);
            stmt.setString(12, "索尼");
            stmt.setInt(13, 1);
            stmt.setInt(14, 12350);
            stmt.setInt(15, 89650);
            stmt.executeUpdate();

            stmt.setString(1, "iPad Pro 12.9英寸");
            stmt.setString(2, "Apple专业平板");
            stmt.setLong(3, 5);
            stmt.setString(4, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%2012.9%20inch%20tablet%20silver%20with%20pencil&image_size=square");
            stmt.setString(5, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%2012.9%20inch%20front%20view&image_size=square,https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPad%20Pro%2012.9%20inch%20side%20view&image_size=square");
            stmt.setString(6, "iPad Pro 12.9英寸搭载M2芯片，配备Liquid Retina XDR显示屏。");
            stmt.setString(7, "iPad Pro 12.9英寸详细描述");
            stmt.setBigDecimal(8, new java.math.BigDecimal("9299.00"));
            stmt.setBigDecimal(9, new java.math.BigDecimal("9999.00"));
            stmt.setInt(10, 350);
            stmt.setInt(11, 8);
            stmt.setString(12, "Apple");
            stmt.setInt(13, 1);
            stmt.setInt(14, 9860);
            stmt.setInt(15, 65320);
            stmt.executeUpdate();
        }
    }

    private static void insertSkuData(Connection conn) throws SQLException {
        String sql = "INSERT INTO pms_product_sku (spu_id, sku_name, spec_values, price, original_price, stock, image, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, 1);
            stmt.setString(2, "iPhone 15 Pro Max 256GB 原色钛金属");
            stmt.setString(3, "256GB,原色钛金属");
            stmt.setBigDecimal(4, new java.math.BigDecimal("9999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("10999.00"));
            stmt.setInt(6, 200);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20256GB%20titanium&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "iPhone 15 Pro Max 512GB 原色钛金属");
            stmt.setString(3, "512GB,原色钛金属");
            stmt.setBigDecimal(4, new java.math.BigDecimal("11999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("12999.00"));
            stmt.setInt(6, 150);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%20512GB%20titanium&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "iPhone 15 Pro Max 1TB 原色钛金属");
            stmt.setString(3, "1TB,原色钛金属");
            stmt.setBigDecimal(4, new java.math.BigDecimal("13999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("14999.00"));
            stmt.setInt(6, 100);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=iPhone%2015%20Pro%20Max%201TB%20titanium&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "华为Mate 60 Pro 256GB 雅丹黑");
            stmt.setString(3, "256GB,雅丹黑");
            stmt.setBigDecimal(4, new java.math.BigDecimal("6999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("7499.00"));
            stmt.setInt(6, 300);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20black%20256GB&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "华为Mate 60 Pro 512GB 雅丹黑");
            stmt.setString(3, "512GB,雅丹黑");
            stmt.setBigDecimal(4, new java.math.BigDecimal("7999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("8499.00"));
            stmt.setInt(6, 250);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huawei%20Mate%2060%20Pro%20black%20512GB&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 3);
            stmt.setString(2, "小米14 Ultra 16+512GB 黑色");
            stmt.setString(3, "16GB+512GB,黑色");
            stmt.setBigDecimal(4, new java.math.BigDecimal("6499.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("6999.00"));
            stmt.setInt(6, 200);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20black%20512GB&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 3);
            stmt.setString(2, "小米14 Ultra 16+1TB 黑色");
            stmt.setString(3, "16GB+1TB,黑色");
            stmt.setBigDecimal(4, new java.math.BigDecimal("7299.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("7799.00"));
            stmt.setInt(6, 150);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xiaomi%2014%20Ultra%20black%201TB&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 4);
            stmt.setString(2, "MacBook Pro 14英寸 M3 Pro 18GB 512GB");
            stmt.setString(3, "M3 Pro,18GB,512GB");
            stmt.setBigDecimal(4, new java.math.BigDecimal("14999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("16999.00"));
            stmt.setInt(6, 100);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20M3%20Pro%20laptop&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 4);
            stmt.setString(2, "MacBook Pro 14英寸 M3 Pro 36GB 1TB");
            stmt.setString(3, "M3 Pro,36GB,1TB");
            stmt.setBigDecimal(4, new java.math.BigDecimal("19999.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("21999.00"));
            stmt.setInt(6, 80);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MacBook%20Pro%2014%20M3%20Pro%20max%20spec&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 6);
            stmt.setString(2, "AirPods Pro 2 USB-C版");
            stmt.setString(3, "USB-C版本");
            stmt.setBigDecimal(4, new java.math.BigDecimal("1899.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("1999.00"));
            stmt.setInt(6, 500);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=AirPods%20Pro%202%20USB-C%20white&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 7);
            stmt.setString(2, "索尼WH-1000XM5 黑色");
            stmt.setString(3, "黑色");
            stmt.setBigDecimal(4, new java.math.BigDecimal("2499.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("2999.00"));
            stmt.setInt(6, 200);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20black%20headphones&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();

            stmt.setLong(1, 7);
            stmt.setString(2, "索尼WH-1000XM5 银色");
            stmt.setString(3, "银色");
            stmt.setBigDecimal(4, new java.math.BigDecimal("2499.00"));
            stmt.setBigDecimal(5, new java.math.BigDecimal("2999.00"));
            stmt.setInt(6, 150);
            stmt.setString(7, "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sony%20WH-1000XM5%20silver%20headphones&image_size=square");
            stmt.setInt(8, 1);
            stmt.executeUpdate();
        }
    }

    private static void insertSpecData(Connection conn) throws SQLException {
        String sql = "INSERT INTO pms_product_spec (spu_id, spec_name, spec_values) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, 1);
            stmt.setString(2, "品牌");
            stmt.setString(3, "Apple");
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "型号");
            stmt.setString(3, "iPhone 15 Pro Max");
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "处理器");
            stmt.setString(3, "A17 Pro");
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "屏幕尺寸");
            stmt.setString(3, "6.7英寸");
            stmt.executeUpdate();

            stmt.setLong(1, 1);
            stmt.setString(2, "摄像头");
            stmt.setString(3, "4800万像素");
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "品牌");
            stmt.setString(3, "华为");
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "型号");
            stmt.setString(3, "Mate 60 Pro");
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "处理器");
            stmt.setString(3, "麒麟9000S");
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "屏幕尺寸");
            stmt.setString(3, "6.82英寸");
            stmt.executeUpdate();

            stmt.setLong(1, 2);
            stmt.setString(2, "电池容量");
            stmt.setString(3, "5000mAh");
            stmt.executeUpdate();
        }
    }
}
