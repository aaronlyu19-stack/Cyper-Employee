package cn.sunline.cls.base.facility;

import cn.sunline.cls.base.facility.config.GroupQueryConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 查询分组配置测试
 *
 * @author zfl
 * @date 2025/4/25 14:47
 */


@RunWith(MockitoJUnitRunner.class)
public class GroupQueryConfigTest {

    private GroupQueryConfig config;

    @Before
    public void setUp() {
        config = new GroupQueryConfig();
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnFalseWhenSplitSizeIsNull() {
        config.setSplitSize(null);
        assertFalse(config.isGray("123", 10));
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnFalseWhenSizeLessThanOrEqualToSplitSize() {
        config.setSplitSize(10);
        assertFalse(config.isGray("123", 10));
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnTrueWhenGraySwitchIsTrue() {
        config.setSplitSize(10);
        config.setGraySwitch(true);
        assertTrue(config.isGray("123", 11));
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnFalseWhenUidIsEmpty() {
        config.setSplitSize(5);
        assertFalse(config.isGray("", 11));
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnFalseWhenGrayUidPrefixIsEmpty() {
        config.setSplitSize(5);
        config.setGrayUidPrefix(Collections.emptyList());
        assertFalse(config.isGray("123", 11));
    }

    @Test
    public void isGray_WithUidAndSize_ShouldReturnTrueWhenUidStartsWithGrayUidPrefix() {
        config.setSplitSize(5);
        config.setGrayUidPrefix(Arrays.asList("12", "34"));
        assertTrue(config.isGray("123", 11));
    }

    @Test
    public void isGray_WithSize_ShouldReturnFalseWhenSplitSizeIsNull() {
        config.setSplitSize(null);
        assertFalse(config.isGray(10));
    }

    @Test
    public void isGray_WithSize_ShouldReturnFalseWhenSizeLessThanOrEqualToSplitSize() {
        config.setSplitSize(10);
        assertFalse(config.isGray(10));
    }

    @Test
    public void isGray_WithSize_ShouldReturnTrueWhenGraySwitchIsTrue() {
        config.setSplitSize(10);
        config.setGraySwitch(true);
        assertTrue(config.isGray(11));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnFalseWhenSplitSizeIsNull() {
        config.setSplitSize(null);
        assertFalse(config.isGray(Arrays.asList("123"), 10));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnFalseWhenSplitSizeIsZero() {
        config.setSplitSize(0);
        assertFalse(config.isGray(Arrays.asList("123"), 10));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnFalseWhenSizeLessThanOrEqualToSplitSize() {
        config.setSplitSize(10);
        assertFalse(config.isGray(Arrays.asList("123"), 10));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnTrueWhenGraySwitchIsTrue() {
        config.setGraySwitch(true);
        config.setSplitSize(10);
        assertTrue(config.isGray(Arrays.asList("123"), 11));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnFalseWhenUidListIsEmpty() {
        config.setSplitSize(5);
        assertFalse(config.isGray(Collections.emptyList(), 11));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnFalseWhenGrayUidPrefixIsEmpty() {
        config.setSplitSize(5);
        config.setGrayUidPrefix(Collections.emptyList());
        assertFalse(config.isGray(Arrays.asList("123"), 11));
    }

    @Test
    public void isGray_WithUidListAndSize_ShouldReturnTrueWhenUidInListStartsWithGrayUidPrefix() {
        config.setSplitSize(5);
        config.setGrayUidPrefix(Arrays.asList("12", "34"));
        assertTrue(config.isGray(Arrays.asList("123", "456"), 11));
    }
}
