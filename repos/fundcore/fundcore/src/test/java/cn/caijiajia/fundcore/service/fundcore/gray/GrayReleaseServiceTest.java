package cn.caijiajia.fundcore.service.fundcore.gray;

import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


/**
 * GrayReleaseService 单元测试
 *
 * <p>覆盖灰度发布服务的各个功能，包括：</p>
 * <ul>
 *   <li>灰度阶段0/1/2的执行逻辑</li>
 *   <li>新旧API数据比对逻辑（包含value差异）</li>
 *   <li>嵌套对象、数组、字段新增/删除等复杂场景</li>
 * </ul>
 *
 * @author 黄士民
 * @date 2025/11/5 20:51
 */
@RunWith(MockitoJUnitRunner.class)
public class GrayReleaseServiceTest {

    // 测试常量
    private static final String UID = "test_uid_123";
    private static final String BANK = "ICBC";
    private static final String ASSET_ID = "asset_456";
    private static final String BIZ_IDENTIFIER = "test_biz";
    private static final String OLD_API_RESULT = "old_api_result";
    private static final String NEW_API_RESULT = "new_api_result";

    // 模拟依赖组件
    @Mock
    private StandardGrayChecker standardGrayChecker;
    @Mock
    private ThreadPoolTaskExecutor grayCompareExecutor;

    // 被测试服务（手动注入私有依赖）
    private GrayReleaseService grayReleaseService = new GrayReleaseService();

    // ==================== 测试数据：模拟POJO ====================

    /**
     * 简单测试结果对象
     */
    static class TestResult {
        private String name;
        private Integer age;

        public TestResult(String name, Integer age) {
            this.name = name;
            this.age = age;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Integer getAge() { return age; }
        public void setAge(Integer age) { this.age = age; }
    }

    /**
     * 嵌套对象测试
     */
    static class NestedResult {
        private String id;
        private TestResult user;
        private Address address;

        public NestedResult(String id, TestResult user, Address address) {
            this.id = id;
            this.user = user;
            this.address = address;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public TestResult getUser() { return user; }
        public void setUser(TestResult user) { this.user = user; }
        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }
    }

    /**
     * 地址对象
     */
    static class Address {
        private String city;
        private String street;

        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
    }

    /**
     * 包含数组的对象
     */
    static class ArrayResult {
        private String name;
        private List<String> tags;
        private List<TestResult> users;

        public ArrayResult(String name, List<String> tags, List<TestResult> users) {
            this.name = name;
            this.tags = tags;
            this.users = users;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
        public List<TestResult> getUsers() { return users; }
        public void setUsers(List<TestResult> users) { this.users = users; }
    }


    @Before
    public void setUp() throws Exception {
        // 1. 反射注入私有属性：standardGrayChecker
        setPrivateField(GrayReleaseService.class, grayReleaseService,
                "standardGrayChecker", standardGrayChecker);
        // 2. 反射注入私有属性：grayCompareExecutor
        setPrivateField(GrayReleaseService.class, grayReleaseService,
                "grayCompareExecutor", grayCompareExecutor);
    }


    // ========================== 反射工具方法 ==========================

    private void setPrivateField(Class<?> clazz, Object instance, String fieldName, Object value) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(instance, value);
    }

    private Object invokePrivateMethod(Class<?> clazz, Object instance, String methodName,
                                       Class<?>[] parameterTypes, Object[] args) throws Exception {
        Method method = clazz.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method.invoke(instance, args);
    }


    // ========================== 灰度阶段测试 ==========================

    @Test
    public void testExecute_GrayStage0_UseOldApi() {
        when(standardGrayChecker.support(
                eq(StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_COMP.name()),
                anyString(), anyString(), anyString()
        )).thenReturn(false);
        when(standardGrayChecker.support(
                eq(StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_SWITCH.name()),
                anyString(), anyString(), anyString()
        )).thenReturn(false);

        Supplier<String> oldApi = () -> OLD_API_RESULT;
        @SuppressWarnings("unchecked")
        Supplier<String> newApi = mock(Supplier.class);
        when(newApi.get()).thenThrow(new RuntimeException("新API不应执行"));

        String result = grayReleaseService.execute(UID, BANK, ASSET_ID, oldApi, newApi, BIZ_IDENTIFIER);

        assertEquals(OLD_API_RESULT, result);
        verify(newApi, never()).get();
    }

    @Test
    public void testExecute_GrayStage1_ShadowTraffic() {
        when(standardGrayChecker.support(
                eq(StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_COMP.name()),
                eq(BANK), eq(UID), eq(ASSET_ID)
        )).thenReturn(true);

        TestResult oldResult = new TestResult("test", 20);
        TestResult newResult = new TestResult("test", 20);
        Supplier<TestResult> oldApi = () -> oldResult;
        Supplier<TestResult> newApi = () -> newResult;

        TestResult result = grayReleaseService.execute(UID, BANK, ASSET_ID, oldApi, newApi, BIZ_IDENTIFIER);

        assertEquals(oldResult, result);
    }

    @Test
    public void testExecute_GrayStage2_NewApiException() {
        when(standardGrayChecker.support(
                eq(StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_SWITCH.name()),
                eq(BANK), eq(UID), eq(ASSET_ID)
        )).thenReturn(true);

        Supplier<String> newApi = () -> {
            throw new RuntimeException("新API失败");
        };

        String result = grayReleaseService.execute(UID, BANK, ASSET_ID, () -> OLD_API_RESULT, newApi, BIZ_IDENTIFIER);

        assertNull("新API异常应返回null", result);
    }

    @Test
    public void testExecute_BankNull_UseThreadLocal() {
        DbKeyThreadlocalStore.setBankThreadLocal("THREADLOCAL_BANK");

        when(standardGrayChecker.support(
                eq(StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_SWITCH.name()),
                eq("THREADLOCAL_BANK"), eq(UID), eq(ASSET_ID)
        )).thenReturn(true);

        Supplier<String> newApi = () -> NEW_API_RESULT;

        String result = grayReleaseService.execute(UID, null, ASSET_ID, () -> OLD_API_RESULT, newApi, BIZ_IDENTIFIER);

        assertEquals(NEW_API_RESULT, result);
        DbKeyThreadlocalStore.clearBankThreadLocal();
    }


    // ========================== compareResults 基础测试 ==========================

    @Test
    public void testCompareResults_BothNull() throws Exception {
        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{null, null, BIZ_IDENTIFIER, "uid=123"}
        );
        // 无异常即表示逻辑正常
    }

    @Test
    public void testCompareResults_OldNull_NewHasData() throws Exception {
        TestResult newResult = new TestResult("new", 25);
        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{null, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：旧API返回null，新API有数据
    }

    @Test
    public void testCompareResults_OldHasData_NewNull() throws Exception {
        TestResult oldResult = new TestResult("old", 20);
        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, null, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：新API返回null，旧API有数据
    }

    @Test
    public void testCompareResults_DataConsistent() throws Exception {
        TestResult oldResult = new TestResult("same", 30);
        TestResult newResult = new TestResult("same", 30);
        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：数据一致
    }


    // ========================== 值差异比对测试（新增功能覆盖） ==========================

    @Test
    public void testCompareResults_SimpleValueDiff() throws Exception {
        // 测试简单字段值不同
        TestResult oldResult = new TestResult("张三", 25);
        TestResult newResult = new TestResult("李四", 30);

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：差异详情=[name: 张三 → 李四, age: 25 → 30]
    }

    @Test
    public void testCompareResults_NestedObjectDiff() throws Exception {
        // 测试嵌套对象差异
        NestedResult oldResult = new NestedResult(
                "id001",
                new TestResult("张三", 25),
                new Address("北京", "长安街")
        );
        NestedResult newResult = new NestedResult(
                "id001",
                new TestResult("张三", 26), // age不同
                new Address("上海", "南京路") // city和street都不同
        );

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出嵌套路径：user.age: 25 → 26, address.city: 北京 → 上海, address.street: 长安街 → 南京路
    }

    @Test
    public void testCompareResults_ArrayValueDiff() throws Exception {
        // 测试数组元素值不同
        ArrayResult oldResult = new ArrayResult(
                "test",
                Arrays.asList("tag1", "tag2", "tag3"),
                Arrays.asList(new TestResult("user1", 20), new TestResult("user2", 25))
        );
        ArrayResult newResult = new ArrayResult(
                "test",
                Arrays.asList("tag1", "tagX", "tag3"), // tag2变为tagX
                Arrays.asList(new TestResult("user1", 20), new TestResult("user2", 30)) // user2的age变为30
        );

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：tags[1]: tag2 → tagX, users[1].age: 25 → 30
    }

    @Test
    public void testCompareResults_ArrayLengthDiff() throws Exception {
        // 测试数组长度不同
        ArrayResult oldResult = new ArrayResult(
                "test",
                Arrays.asList("tag1", "tag2"),
                new ArrayList<>()
        );
        ArrayResult newResult = new ArrayResult(
                "test",
                Arrays.asList("tag1", "tag2", "tag3", "tag4"), // 长度增加
                new ArrayList<>()
        );

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：tags(数组长度): 2 → 4
    }

    @Test
    public void testCompareResults_FieldAddedAndRemoved() throws Exception {
        // 测试字段新增和删除（通过不同的对象结构模拟）
        // 使用Map来模拟动态字段
        java.util.Map<String, Object> oldMap = new java.util.HashMap<>();
        oldMap.put("name", "张三");
        oldMap.put("age", 25);
        oldMap.put("oldField", "will be removed");

        java.util.Map<String, Object> newMap = new java.util.HashMap<>();
        newMap.put("name", "张三");
        newMap.put("age", 25);
        newMap.put("newField", "newly added");

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldMap, newMap, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：oldField(删除): will be removed → null, newField(新增): null → newly added
    }

    @Test
    public void testCompareResults_NullFieldValue() throws Exception {
        // 测试字段值为null的情况
        TestResult oldResult = new TestResult("张三", null);
        TestResult newResult = new TestResult("张三", 25);

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出：age: null → 25
    }

    @Test
    public void testCompareResults_LongValueTruncation() throws Exception {
        // 测试长值截断（超过100字符）
        StringBuilder longValue = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            longValue.append("A");
        }

        TestResult oldResult = new TestResult(longValue.toString(), 25);
        TestResult newResult = new TestResult("short", 25);

        invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "compareResults",
                new Class[]{Object.class, Object.class, String.class, String.class},
                new Object[]{oldResult, newResult, BIZ_IDENTIFIER, "uid=123"}
        );
        // 日志应输出截断后的值：name: AAA...(长度:150) → short
    }


    // ========================== findDifferentFields 直接测试 ==========================

    @Test
    public void testFindDifferentFields_EmptyDiff() throws Exception {
        String oldJson = "{\"name\":\"test\",\"age\":20}";
        String newJson = "{\"name\":\"test\",\"age\":20}";

        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "findDifferentFields",
                new Class[]{String.class, String.class},
                new Object[]{oldJson, newJson}
        );

        assertTrue("相同数据应该返回空差异列表", result.isEmpty());
    }

    @Test
    public void testFindDifferentFields_WithDiff() throws Exception {
        String oldJson = "{\"name\":\"old\",\"age\":20}";
        String newJson = "{\"name\":\"new\",\"age\":25}";

        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "findDifferentFields",
                new Class[]{String.class, String.class},
                new Object[]{oldJson, newJson}
        );

        assertEquals("应该有2个差异字段", 2, result.size());
    }

    @Test
    public void testFindDifferentFields_NestedDiff() throws Exception {
        String oldJson = "{\"user\":{\"name\":\"old\",\"age\":20}}";
        String newJson = "{\"user\":{\"name\":\"new\",\"age\":20}}";

        @SuppressWarnings("unchecked")
        List<Object> result = (List<Object>) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "findDifferentFields",
                new Class[]{String.class, String.class},
                new Object[]{oldJson, newJson}
        );

        assertEquals("应该有1个差异字段", 1, result.size());
    }


    // ========================== formatFieldDiffs 测试 ==========================

    @Test
    public void testFormatFieldDiffs_EmptyList() throws Exception {
        List<Object> emptyList = new ArrayList<>();

        String result = (String) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "formatFieldDiffs",
                new Class[]{List.class},
                new Object[]{emptyList}
        );

        assertEquals("空列表应返回'无差异'", "无差异", result);
    }


    // ========================== formatValue 测试 ==========================

    @Test
    public void testFormatValue_NullValue() throws Exception {
        String result = (String) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "formatValue",
                new Class[]{Object.class},
                new Object[]{null}
        );

        assertEquals("null值应返回'null'字符串", "null", result);
    }

    @Test
    public void testFormatValue_ShortValue() throws Exception {
        String result = (String) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "formatValue",
                new Class[]{Object.class},
                new Object[]{"短字符串"}
        );

        assertEquals("短字符串应原样返回", "短字符串", result);
    }

    @Test
    public void testFormatValue_LongValue() throws Exception {
        StringBuilder longValue = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            longValue.append("X");
        }

        String result = (String) invokePrivateMethod(
                GrayReleaseService.class,
                grayReleaseService,
                "formatValue",
                new Class[]{Object.class},
                new Object[]{longValue.toString()}
        );

        assertTrue("长字符串应被截断", result.contains("..."));
        assertTrue("应包含长度信息", result.contains("长度:150"));
        assertTrue("截断后长度应小于原始长度", result.length() < 150);
    }
}
