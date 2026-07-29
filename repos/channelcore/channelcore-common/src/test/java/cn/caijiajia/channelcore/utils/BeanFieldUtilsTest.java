package cn.caijiajia.channelcore.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * BeanFieldUtils 工具类测试
 *
 * @author sampan
 * @date 2025-11-25
 */
public class BeanFieldUtilsTest {

    /**
     * 测试数据对象
     */
    private static class TestBean {
        private String name;
        private String address;
        private Integer age;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }
    }

    @Test
    public void testSupplementFieldIfBlank_WhenTargetIsBlank_ShouldSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setName(null); // 目标字段为空
        String sourceValue = "张三";

        // When
        BeanFieldUtils.supplementFieldIfBlank(bean::getName, bean::setName, sourceValue);

        // Then
        assertEquals("张三", bean.getName());
    }

    @Test
    public void testSupplementFieldIfBlank_WhenTargetIsNotBlank_ShouldNotSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setName("李四"); // 目标字段已���值
        String sourceValue = "张三";

        // When
        BeanFieldUtils.supplementFieldIfBlank(bean::getName, bean::setName, sourceValue);

        // Then
        assertEquals("李四", bean.getName()); // 不应该被覆盖
    }

    @Test
    public void testSupplementFieldIfBlank_WhenSourceIsBlank_ShouldNotSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setName(null);
        String sourceValue = ""; // 源值为空

        // When
        BeanFieldUtils.supplementFieldIfBlank(bean::getName, bean::setName, sourceValue);

        // Then
        assertNull(bean.getName()); // 不应该被设置
    }

    @Test
    public void testSupplementFieldIfBlank_WhenSourceIsNull_ShouldNotSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setName(null);
        String sourceValue = null; // 源值为null

        // When
        BeanFieldUtils.supplementFieldIfBlank(bean::getName, bean::setName, sourceValue);

        // Then
        assertNull(bean.getName()); // 不应该被设置
    }

    @Test
    public void testSupplementFieldIfNull_WhenTargetIsNull_ShouldSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setAge(null); // 目标字段为null
        Integer sourceValue = 25;

        // When
        BeanFieldUtils.supplementFieldIfNull(bean::getAge, bean::setAge, sourceValue);

        // Then
        assertEquals(Integer.valueOf(25), bean.getAge());
    }

    @Test
    public void testSupplementFieldIfNull_WhenTargetIsNotNull_ShouldNotSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setAge(30); // 目标字段已有值
        Integer sourceValue = 25;

        // When
        BeanFieldUtils.supplementFieldIfNull(bean::getAge, bean::setAge, sourceValue);

        // Then
        assertEquals(Integer.valueOf(30), bean.getAge()); // 不应该被覆盖
    }

    @Test
    public void testSupplementFieldIfNull_WhenSourceIsNull_ShouldNotSupplement() {
        // Given
        TestBean bean = new TestBean();
        bean.setAge(null);
        Integer sourceValue = null; // 源值为null

        // When
        BeanFieldUtils.supplementFieldIfNull(bean::getAge, bean::setAge, sourceValue);

        // Then
        assertNull(bean.getAge()); // 不应该被设置
    }

    @Test
    public void testSupplementFieldsIfBlank_WithMultipleFields() {
        // Given
        TestBean bean = new TestBean();
        bean.setName(null); // 空字段
        bean.setAddress("北京"); // 已有值的字段

        // When
        BeanFieldUtils.supplementFieldsIfBlank(
                BeanFieldUtils.FieldOperation.of(bean::getName, bean::setName, "张三"),
                BeanFieldUtils.FieldOperation.of(bean::getAddress, bean::setAddress, "上海")
        );

        // Then
        assertEquals("张三", bean.getName()); // 应该被补充
        assertEquals("北京", bean.getAddress()); // 不应该被覆盖
    }

    @Test
    public void testSupplementFieldsIfBlank_WithNullOperations() {
        // Given
        TestBean bean = new TestBean();

        // When - 传入null不应该抛异常
        BeanFieldUtils.supplementFieldsIfBlank(null);

        // Then - 不��异常即为成功
        assertNull(bean.getName());
    }

    @Test
    public void testSupplementFieldsIfBlank_WithEmptyOperations() {
        // Given
        TestBean bean = new TestBean();

        // When - 传入空数组不应该抛异常
        BeanFieldUtils.supplementFieldsIfBlank();

        // Then - 不抛异常即为成功
        assertNull(bean.getName());
    }
}