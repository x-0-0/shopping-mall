package com.ecommerce;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderDataInit {

    private static final String URL = "jdbc:mysql://localhost:3306/b2c_mall?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "123456";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
                insertOrderData(conn);
                conn.commit();
                System.out.println("订单测试数据初始化完成!");
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void insertOrderData(Connection conn) throws SQLException {
        String orderSql = "INSERT INTO oms_order (order_no, user_id, total_amount, pay_amount, freight_amount, discount_amount, pay_type, status, receiver_name, receiver_phone, receiver_address, remark, pay_time, delivery_time, delivery_company, delivery_no, receive_time, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO oms_order_item (order_id, order_no, spu_id, sku_id, product_name, product_image, spec_values, price, quantity, total_amount) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, PreparedStatement.RETURN_GENERATED_KEYS);
             PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {

            int orderId = 1;

            orderStmt.setString(1, "20260703000001");
            orderStmt.setLong(2, 1);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("9999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("9999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 0);
            orderStmt.setString(9, "张三");
            orderStmt.setString(10, "13900139001");
            orderStmt.setString(11, "浙江省杭州市西湖区文三路100号某某小区1栋101室");
            orderStmt.setString(12, "尽快发货");
            orderStmt.setTimestamp(13, null);
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000001", 1, 1, "iPhone 15 Pro Max 256GB 原色钛金属", "https://example.com/iphone15-1.jpg", "{\"颜色\":\"原色钛金属\",\"存储容量\":\"256GB\"}", 9999.00, 1);

            orderStmt.setString(1, "20260703000002");
            orderStmt.setLong(2, 1);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("15998.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("15998.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 2);
            orderStmt.setInt(8, 1);
            orderStmt.setString(9, "张三");
            orderStmt.setString(10, "13900139001");
            orderStmt.setString(11, "浙江省杭州市滨江区网商路200号某某大厦A座");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000002", 2, 5, "华为Mate 60 Pro 12GB+256GB 雅丹黑", "https://example.com/mate60-1.jpg", "{\"颜色\":\"雅丹黑\",\"存储容量\":\"256GB\"}", 6999.00, 2);

            orderStmt.setString(1, "20260703000003");
            orderStmt.setLong(2, 2);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("5999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("5999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 1);
            orderStmt.setString(9, "李四");
            orderStmt.setString(10, "13900139002");
            orderStmt.setString(11, "北京市北京市朝阳区建国路88号某某中心B座2001");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000003", 3, 9, "小米14 Ultra 16GB+256GB 黑色", "https://example.com/mi14-1.jpg", "{\"颜色\":\"黑色\",\"存储容量\":\"256GB\"}", 5999.00, 1);

            orderStmt.setString(1, "20260703000004");
            orderStmt.setLong(2, 2);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("16999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("16999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 2);
            orderStmt.setInt(8, 2);
            orderStmt.setString(9, "李四");
            orderStmt.setString(10, "13900139002");
            orderStmt.setString(11, "北京市北京市朝阳区建国路88号某某中心B座2001");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(5)));
            orderStmt.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now().minusDays(4)));
            orderStmt.setString(15, "顺丰速运");
            orderStmt.setString(16, "SF1234567890");
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(5)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000004", 4, 13, "MacBook Pro 14英寸 M3 Pro 18GB+512GB 深空灰", "https://example.com/macbook-1.jpg", "{\"颜色\":\"深空灰\",\"存储容量\":\"512GB\"}", 16999.00, 1);

            orderStmt.setString(1, "20260703000005");
            orderStmt.setLong(2, 3);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("11999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("11999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 3);
            orderStmt.setInt(8, 2);
            orderStmt.setString(9, "王五");
            orderStmt.setString(10, "13900139003");
            orderStmt.setString(11, "上海市上海市浦东新区陆家嘴环路1000号");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(3)));
            orderStmt.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.setString(15, "圆通速递");
            orderStmt.setString(16, "YT9876543210");
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(3)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000005", 5, 16, "ThinkPad X1 Carbon Gen 11 i7/16G/512G", "https://example.com/thinkpad-1.jpg", "{\"颜色\":\"黑色\",\"存储容量\":\"512GB\"}", 11999.00, 1);

            orderStmt.setString(1, "20260703000006");
            orderStmt.setLong(2, 1);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("3999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("3999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 3);
            orderStmt.setString(9, "张三");
            orderStmt.setString(10, "13900139001");
            orderStmt.setString(11, "浙江省杭州市西湖区文三路100号某某小区1栋101室");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(10)));
            orderStmt.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now().minusDays(9)));
            orderStmt.setString(15, "中通快递");
            orderStmt.setString(16, "ZT1112223334");
            orderStmt.setTimestamp(17, Timestamp.valueOf(LocalDateTime.now().minusDays(7)));
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(10)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000006", 6, 17, "海尔对开门冰箱 520升 银色", "https://example.com/fridge-1.jpg", "{\"颜色\":\"银色\",\"容量\":\"520升\"}", 3999.00, 1);

            orderStmt.setString(1, "20260703000007");
            orderStmt.setLong(2, 2);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("2999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("2999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 2);
            orderStmt.setInt(8, 3);
            orderStmt.setString(9, "李四");
            orderStmt.setString(10, "13900139002");
            orderStmt.setString(11, "北京市北京市朝阳区建国路88号某某中心B座2001");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(15)));
            orderStmt.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now().minusDays(14)));
            orderStmt.setString(15, "京东物流");
            orderStmt.setString(16, "JD5556667778");
            orderStmt.setTimestamp(17, Timestamp.valueOf(LocalDateTime.now().minusDays(12)));
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(15)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000007", 7, 18, "格力空调 1.5匹 白色", "https://example.com/ac-1.jpg", "{\"颜色\":\"白色\",\"匹数\":\"1.5匹\"}", 2999.00, 1);

            orderStmt.setString(1, "20260703000008");
            orderStmt.setLong(2, 3);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("799.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("799.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 4);
            orderStmt.setString(9, "王五");
            orderStmt.setString(10, "13900139003");
            orderStmt.setString(11, "上海市上海市浦东新区陆家嘴环路1000号");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, null);
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000008", 8, 19, "Nike Air Force 1 低帮 白色 42码", "https://example.com/nike-1.jpg", "{\"颜色\":\"白色\",\"尺码\":\"42\"}", 799.00, 1);

            orderStmt.setString(1, "20260703000009");
            orderStmt.setLong(2, 1);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("19998.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("19998.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 1);
            orderStmt.setString(9, "张三");
            orderStmt.setString(10, "13900139001");
            orderStmt.setString(11, "浙江省杭州市西湖区文三路100号某某小区1栋101室");
            orderStmt.setString(12, "加急发货");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusHours(6)));
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusHours(6)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000009", 1, 2, "iPhone 15 Pro Max 512GB 原色钛金属", "https://example.com/iphone15-1.jpg", "{\"颜色\":\"原色钛金属\",\"存储容量\":\"512GB\"}", 11999.00, 1);
            addOrderItems(itemStmt, orderId, "20260703000009", 1, 3, "iPhone 15 Pro Max 256GB 蓝色钛金属", "https://example.com/iphone15-2.jpg", "{\"颜色\":\"蓝色钛金属\",\"存储容量\":\"256GB\"}", 9999.00, 1);

            orderStmt.setString(1, "20260703000010");
            orderStmt.setLong(2, 2);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("14997.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("14997.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 2);
            orderStmt.setInt(8, 1);
            orderStmt.setString(9, "李四");
            orderStmt.setString(10, "13900139002");
            orderStmt.setString(11, "北京市北京市朝阳区建国路88号某某中心B座2001");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusHours(3)));
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusHours(3)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000010", 2, 6, "华为Mate 60 Pro 12GB+512GB 雅丹黑", "https://example.com/mate60-1.jpg", "{\"颜色\":\"雅丹黑\",\"存储容量\":\"512GB\"}", 7999.00, 1);
            addOrderItems(itemStmt, orderId, "20260703000010", 3, 10, "小米14 Ultra 16GB+512GB 黑色", "https://example.com/mi14-1.jpg", "{\"颜色\":\"黑色\",\"存储容量\":\"512GB\"}", 6999.00, 1);

            orderStmt.setString(1, "20260703000011");
            orderStmt.setLong(2, 3);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("2999.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("2999.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 3);
            orderStmt.setInt(8, 2);
            orderStmt.setString(9, "王五");
            orderStmt.setString(10, "13900139003");
            orderStmt.setString(11, "上海市上海市浦东新区陆家嘴环路1000号");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.setTimestamp(14, Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
            orderStmt.setString(15, "韵达快递");
            orderStmt.setString(16, "YD2223334445");
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusDays(2)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId++, "20260703000011", 5, 16, "ThinkPad X1 Carbon Gen 11 i7/16G/512G", "https://example.com/thinkpad-1.jpg", "{\"颜色\":\"黑色\",\"存储容量\":\"512GB\"}", 2999.00, 1);

            orderStmt.setString(1, "20260703000012");
            orderStmt.setLong(2, 1);
            orderStmt.setBigDecimal(3, new java.math.BigDecimal("1599.00"));
            orderStmt.setBigDecimal(4, new java.math.BigDecimal("1599.00"));
            orderStmt.setBigDecimal(5, new java.math.BigDecimal("0.00"));
            orderStmt.setBigDecimal(6, new java.math.BigDecimal("0.00"));
            orderStmt.setInt(7, 1);
            orderStmt.setInt(8, 0);
            orderStmt.setString(9, "张三");
            orderStmt.setString(10, "13900139001");
            orderStmt.setString(11, "浙江省杭州市西湖区文三路100号某某小区1栋101室");
            orderStmt.setString(12, "");
            orderStmt.setTimestamp(13, null);
            orderStmt.setTimestamp(14, null);
            orderStmt.setString(15, null);
            orderStmt.setString(16, null);
            orderStmt.setTimestamp(17, null);
            orderStmt.setTimestamp(18, Timestamp.valueOf(LocalDateTime.now().minusHours(1)));
            orderStmt.executeUpdate();
            addOrderItems(itemStmt, orderId, "20260703000012", 8, 20, "Nike Air Force 1 低帮 白色 43码", "https://example.com/nike-1.jpg", "{\"颜色\":\"白色\",\"尺码\":\"43\"}", 799.00, 2);

            System.out.println("已插入12条订单数据");
        }
    }

    private static void addOrderItems(PreparedStatement itemStmt, long orderId, String orderNo, long spuId, long skuId,
                                      String productName, String productImage, String specValues, double price, int quantity) throws SQLException {
        itemStmt.setLong(1, orderId);
        itemStmt.setString(2, orderNo);
        itemStmt.setLong(3, spuId);
        itemStmt.setLong(4, skuId);
        itemStmt.setString(5, productName);
        itemStmt.setString(6, productImage);
        itemStmt.setString(7, specValues);
        itemStmt.setBigDecimal(8, new java.math.BigDecimal(String.valueOf(price)));
        itemStmt.setInt(9, quantity);
        itemStmt.setBigDecimal(10, new java.math.BigDecimal(String.valueOf(price * quantity)));
        itemStmt.executeUpdate();
    }
}