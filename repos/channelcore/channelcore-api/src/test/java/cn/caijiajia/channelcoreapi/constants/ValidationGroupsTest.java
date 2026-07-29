package cn.caijiajia.channelcoreapi.constants;

import org.junit.jupiter.api.Test;

import javax.validation.groups.Default;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ValidationGroups 单元测试
 *
 * @author YR
 * @date 2025-11-17
 */
class ValidationGroupsTest {

    /**
     * TC01: getAllGroupClasses 返回所有校验组
     */
    @Test
    void testGetAllGroupClasses_ReturnsAllGroups() {
        Class<?>[] groups = ValidationGroups.getAllGroupClasses();

        assertNotNull(groups);
        assertEquals(3, groups.length);
        assertTrue(Arrays.asList(groups).contains(Default.class));
        assertTrue(Arrays.asList(groups).contains(ValidationGroups.Email.class));
        assertTrue(Arrays.asList(groups).contains(ValidationGroups.ContactMobile.class));
    }

    /**
     * TC02: getGroupClassByName 传入 null 返回所有校验组
     */
    @Test
    void testGetGroupClassByName_NullInput_ReturnsAllGroups() {
        Class<?>[] groups = ValidationGroups.getGroupClassByName(null);

        assertNotNull(groups);
        assertEquals(3, groups.length);
        assertArrayEquals(ValidationGroups.getAllGroupClasses(), groups);
    }

    /**
     * TC03: getGroupClassByName 传入空列表返回所有校验组
     */
    @Test
    void testGetGroupClassByName_EmptyList_ReturnsAllGroups() {
        Class<?>[] groups = ValidationGroups.getGroupClassByName(Collections.emptyList());

        assertNotNull(groups);
        assertEquals(3, groups.length);
        assertArrayEquals(ValidationGroups.getAllGroupClasses(), groups);
    }

    /**
     * TC04: getGroupClassByName 传入 ["DEFAULT"] 只返回 Default 组
     */
    @Test
    void testGetGroupClassByName_DefaultOnly_ReturnsDefaultGroup() {
        List<String> names = Collections.singletonList("DEFAULT");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(1, groups.length);
        assertEquals(Default.class, groups[0]);
    }

    /**
     * TC05: getGroupClassByName 传入 ["EMAIL"] 只返回 Email 组
     */
    @Test
    void testGetGroupClassByName_EmailOnly_ReturnsEmailGroup() {
        List<String> names = Collections.singletonList("EMAIL");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(1, groups.length);
        assertEquals(ValidationGroups.Email.class, groups[0]);
    }

    /**
     * TC06: getGroupClassByName 传入 ["CONTACT_MOBILE"] 只返回 ContactMobile 组
     */
    @Test
    void testGetGroupClassByName_ContactMobileOnly_ReturnsContactMobileGroup() {
        List<String> names = Collections.singletonList("CONTACT_MOBILE");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(1, groups.length);
        assertEquals(ValidationGroups.ContactMobile.class, groups[0]);
    }

    /**
     * TC07: getGroupClassByName 传入多个有效名称返回对应的校验组
     */
    @Test
    void testGetGroupClassByName_MultipleValidNames_ReturnsCorrespondingGroups() {
        List<String> names = Arrays.asList("DEFAULT", "EMAIL");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(2, groups.length);
        List<Class<?>> groupList = Arrays.asList(groups);
        assertTrue(groupList.contains(Default.class));
        assertTrue(groupList.contains(ValidationGroups.Email.class));
    }

    /**
     * TC08: getGroupClassByName 传入所有有效名称返回所有校验组
     */
    @Test
    void testGetGroupClassByName_AllValidNames_ReturnsAllGroups() {
        List<String> names = Arrays.asList("DEFAULT", "EMAIL", "CONTACT_MOBILE");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(3, groups.length);
        List<Class<?>> groupList = Arrays.asList(groups);
        assertTrue(groupList.contains(Default.class));
        assertTrue(groupList.contains(ValidationGroups.Email.class));
        assertTrue(groupList.contains(ValidationGroups.ContactMobile.class));
    }

    /**
     * TC09: getGroupClassByName 传入无效名称被忽略，返回所有校验组（因为有效结果为空）
     */
    @Test
    void testGetGroupClassByName_InvalidNameOnly_ReturnsAllGroups() {
        List<String> names = Collections.singletonList("INVALID_GROUP");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        // 无效名称被忽略，结果为空数组，因此返回所有校验组
        assertEquals(3, groups.length);
        assertArrayEquals(ValidationGroups.getAllGroupClasses(), groups);
    }

    /**
     * TC10: getGroupClassByName 传入有效和无效名称混合，只返回有效的校验组
     */
    @Test
    void testGetGroupClassByName_MixedValidAndInvalidNames_ReturnsValidGroupsOnly() {
        List<String> names = Arrays.asList("DEFAULT", "INVALID_GROUP", "EMAIL");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(names);

        assertNotNull(groups);
        assertEquals(2, groups.length);
        List<Class<?>> groupList = Arrays.asList(groups);
        assertTrue(groupList.contains(Default.class));
        assertTrue(groupList.contains(ValidationGroups.Email.class));
        assertFalse(groupList.contains(ValidationGroups.ContactMobile.class));
    }

    /**
     * TC11: 枚举值的 groupClass 属性正确
     */
    @Test
    void testEnumValues_GroupClassesAreCorrect() {
        assertEquals(Default.class, ValidationGroups.DEFAULT.getGroupClass());
        assertEquals(ValidationGroups.Email.class, ValidationGroups.EMAIL.getGroupClass());
        assertEquals(ValidationGroups.ContactMobile.class, ValidationGroups.CONTACT_MOBILE.getGroupClass());
    }

    /**
     * TC12: SHHB 渠道场景 - 只使用 DEFAULT 组跳过邮箱和手机号校验
     */
    @Test
    void testSHHBChannelScenario_DefaultGroupOnly_SkipsEmailAndMobileValidation() {
        // SHHB 渠道配置：只使用 DEFAULT 组
        List<String> shhbConfig = Collections.singletonList("DEFAULT");
        Class<?>[] groups = ValidationGroups.getGroupClassByName(shhbConfig);

        assertNotNull(groups);
        assertEquals(1, groups.length);
        assertEquals(Default.class, groups[0]);
        // 验证不包含 EMAIL 和 CONTACT_MOBILE 组
        List<Class<?>> groupList = Arrays.asList(groups);
        assertFalse(groupList.contains(ValidationGroups.Email.class));
        assertFalse(groupList.contains(ValidationGroups.ContactMobile.class));
    }

    /**
     * TC13: 其他渠道场景 - 未配置时使用所有校验组
     */
    @Test
    void testOtherChannelScenario_NoConfig_UsesAllGroups() {
        // 其他渠道未配置，传入 null
        Class<?>[] groups = ValidationGroups.getGroupClassByName(null);

        assertNotNull(groups);
        assertEquals(3, groups.length);
        // 验证包含所有校验组
        List<Class<?>> groupList = Arrays.asList(groups);
        assertTrue(groupList.contains(Default.class));
        assertTrue(groupList.contains(ValidationGroups.Email.class));
        assertTrue(groupList.contains(ValidationGroups.ContactMobile.class));
    }
}