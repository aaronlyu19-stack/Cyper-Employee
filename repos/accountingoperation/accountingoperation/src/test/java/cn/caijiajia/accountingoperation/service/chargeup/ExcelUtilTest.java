package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * ExcelUtil单元测试类
 * 主要测试getTransDate方法的日期验证优化
 */
@RunWith(MockitoJUnitRunner.class)
public class ExcelUtilTest {

    private ExcelUtil excelUtil;

    @Before
    public void setUp() {
        excelUtil = new ExcelUtil();
    }

    // ==================== getTransDate 方法单测 ====================

    /**
     * 测试场景：转账日期为今天
     * 预期：成功返回解析后的日期，errorMsg为空
     */
    @Test
    public void testGetTransDate_TodayDate_ShouldReturnDate() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        String transDateObj = dateFormatter.format(new Date());  // 今天的日期
        String transTimeObj = "120000";  // 12:00:00
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNotNull("今天的日期应该返回非null", result);
        Assert.assertEquals("错误信息应该为空", "", errorMsg.toString());

        // 验证返回的日期格式正确
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE_TIME);
        String expectedDateTime = transDateObj + " " + transTimeObj;
        Assert.assertEquals(expectedDateTime, dateTimeFormatter.format(result));
    }

    /**
     * 测试场景：转账日期为过去的日期
     * 预期：成功返回解析后的日期，errorMsg为空
     */
    @Test
    public void testGetTransDate_PastDate_ShouldReturnDate() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1);  // 昨天
        String transDateObj = dateFormatter.format(calendar.getTime());
        String transTimeObj = "093000";  // 09:30:00
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNotNull("过去的日期应该返回非null", result);
        Assert.assertEquals("错误信息应该为空", "", errorMsg.toString());
    }

    /**
     * 测试场景：转账日期为未来的日期（bug修复后的行为）
     * 预期：返回解析后的日期（不再返回null），但errorMsg包含错误提示
     */
    @Test
    public void testGetTransDate_FutureDate_ShouldReturnDateWithError() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);  // 明天
        String transDateObj = dateFormatter.format(calendar.getTime());
        String transTimeObj = "143000";  // 14:30:00
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果 - 修复后应该返回日期对象，而不是null
        Assert.assertNotNull("未来日期应该返回Date对象（修复后的行为）", result);

        // 验证errorMsg包含错误信息
        Assert.assertTrue("错误信息应该包含日期验证提示",
                errorMsg.toString().contains("转账日期不可晚于当日，请核对转账日期"));

        // 验证返回的日期格式正确
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE_TIME);
        String expectedDateTime = transDateObj + " " + transTimeObj;
        Assert.assertEquals(expectedDateTime, dateTimeFormatter.format(result));
    }

    /**
     * 测试场景：转账日期为空
     * 预期：返回null，errorMsg包含错误提示
     */
    @Test
    public void testGetTransDate_EmptyDate_ShouldReturnNull() throws Exception {
        // 准备测试数据
        String transDateObj = "";
        String transTimeObj = "120000";
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNull("空日期应该返回null", result);
        Assert.assertTrue("错误信息应该包含空日期提示",
                errorMsg.toString().contains("转账日期不能为空"));
    }

    /**
     * 测试场景：转账日期为null
     * 预期：返回null，errorMsg包含错误提示
     */
    @Test
    public void testGetTransDate_NullDate_ShouldReturnNull() throws Exception {
        // 准备测试数据
        String transDateObj = null;
        String transTimeObj = "120000";
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNull("null日期应该返回null", result);
        Assert.assertTrue("错误信息应该包含空日期提示",
                errorMsg.toString().contains("转账日期不能为空"));
    }

    /**
     * 测试场景：转账日期格式错误
     * 预期：返回null，errorMsg包含格式错误提示
     */
    @Test
    public void testGetTransDate_InvalidFormat_ShouldReturnNull() throws Exception {
        // 准备测试数据
        String transDateObj = "2024-13-45";  // 无效的日期
        String transTimeObj = "120000";
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNull("格式错误的日期应该返回null", result);
        Assert.assertTrue("错误信息应该包含格式错误提示",
                errorMsg.toString().contains("转账时间格式错误"));
    }

    /**
     * 测试场景：转账时间为空（应该使用默认值000000）
     * 预期：成功返回解析后的日期，时间部分为00:00:00
     */
    @Test
    public void testGetTransDate_EmptyTime_ShouldUseDefaultTime() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        String transDateObj = dateFormatter.format(new Date());
        String transTimeObj = "";  // 空时间
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNotNull("空时间应该使用默认值", result);
        Assert.assertEquals("错误信息应该为空", "", errorMsg.toString());

        // 验证时间部分为000000
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE_TIME);
        String expectedDateTime = transDateObj + " 000000";
        Assert.assertEquals(expectedDateTime, dateTimeFormatter.format(result));
    }

    /**
     * 测试场景：转账时间为null（应该使用默认值000000）
     * 预期：成功返回解析后的日期，时间部分为00:00:00
     */
    @Test
    public void testGetTransDate_NullTime_ShouldUseDefaultTime() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        String transDateObj = dateFormatter.format(new Date());
        String transTimeObj = null;  // null时间
        StringBuilder errorMsg = new StringBuilder();

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNotNull("null时间应该使用默认值", result);
        Assert.assertEquals("错误信息应该为空", "", errorMsg.toString());

        // 验证时间部分为000000
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE_TIME);
        String expectedDateTime = transDateObj + " 000000";
        Assert.assertEquals(expectedDateTime, dateTimeFormatter.format(result));
    }

    /**
     * 测试场景：未来日期且已有其他错误信息
     * 预期：返回日期对象，并在现有错误信息后追加日期错误
     */
    @Test
    public void testGetTransDate_FutureDateWithExistingError_ShouldAppendError() throws Exception {
        // 准备测试数据
        SimpleDateFormat dateFormatter = new SimpleDateFormat(ChargeUpConstants.FORMAT_DATE);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 2);  // 后天
        String transDateObj = dateFormatter.format(calendar.getTime());
        String transTimeObj = "100000";
        StringBuilder errorMsg = new StringBuilder("已存在的错误信息");

        // 通过反射调用私有方法
        Method method = ExcelUtil.class.getDeclaredMethod("getTransDate",
                String.class, String.class, StringBuilder.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(excelUtil, transDateObj, transTimeObj, errorMsg);

        // 验证结果
        Assert.assertNotNull("未来日期应该返回Date对象", result);

        // 验证errorMsg包含原有错误和新错误
        String errorString = errorMsg.toString();
        Assert.assertTrue("应该包含原有错误", errorString.contains("已存在的错误信息"));
        Assert.assertTrue("应该追加新的日期错误",
                errorString.contains("转账日期不可晚于当日，请核对转账日期"));
    }

    // ==================== 原有测试用例 ====================

    @Test
    @Ignore
    public void testUUid() {
        System.out.println("getUuid() = " + getUuid());
        System.out.println("getUuid().length() = " + getUuid().length());
        String str = "1000.123";
        System.out.println("String.valueOf(100.12*100) = " + String.valueOf(Integer.valueOf(str) * 100));
    }

    public String getUuid() {
        String uuid = UUID.randomUUID().toString();
        //去掉"-"符号
        return uuid.replaceAll("-", "");

    }

    @Test
    @Ignore
    public void testNullTime() {

        String dateStr1 = "2018021";
        String dateStr2 = "20180201 010111";

        DateTimeFormatter format1 = DateTimeFormat.forPattern("yyyyMMdd");
        DateTime dateTime1 = DateTime.parse(dateStr1, format1);
        System.out.println(dateTime1);

        DateTimeFormatter format2 = DateTimeFormat.forPattern("yyyyMMdd HHmmss");
        DateTime dateTime2 = DateTime.parse(dateStr2, format2);
        System.out.println(dateTime2);

//        dateTime.plusHours().plusMinutes().plusSeconds();

//        SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd HHmmss");
//        System.out.println("format2.parse(dateTime1.trim()) = " + format2.parse(dateTime1+"000000".trim()));
//        System.out.println("format = " + format1.parse(dateTime1.trim()));
//        System.out.println("format = " + format1.parse(format1.format(format2.parse(dateTime2.trim()))));
    }

    @Test
    @Ignore
    public void testBig() {
        String str = "0";
        String string = new BigDecimal(str).multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
        BigDecimal bigDecimal = new BigDecimal(str).multiply(BigDecimal.valueOf(100)).stripTrailingZeros();
        System.out.println("String.valueOf(null).trim() = " + String.valueOf(null).trim());

        System.out.println("bigDecimal = " + string);
    }
}

