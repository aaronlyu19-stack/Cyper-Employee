package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.bo.config.CommonGrayConfig;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * @description: GrayUtilServiceTest
 * @author: zfl
 * @create: 2026-01-09
 **/
public class GrayUtilServiceTest {

    @InjectMocks
    private GrayUtilService grayUtilService;

    @Mock
    private Configs configs;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIsGray_configMapEmpty() {
        when(configs.getCommonGrayConfigMap()).thenReturn(new HashMap<>());
        assertFalse(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }

    @Test
    public void testIsGray_configMapNull() {
        when(configs.getCommonGrayConfigMap()).thenReturn(null);
        assertFalse(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }

    @Test
    public void testIsGray_grayTypeNotExist() {
        Map<String, CommonGrayConfig> configMap = new HashMap<>();
        CommonGrayConfig config = new CommonGrayConfig();
        configMap.put("OTHER_TYPE", config);
        when(configs.getCommonGrayConfigMap()).thenReturn(configMap);
        assertFalse(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }

    @Test
    public void testIsGray_graySwitchTrue() {
        Map<String, CommonGrayConfig> configMap = new HashMap<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGraySwitch(true);
        configMap.put("PRODUCT_MESSAGE", config);
        when(configs.getCommonGrayConfigMap()).thenReturn(configMap);
        assertTrue(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }

    @Test
    public void testIsGray_uidMatchPrefix() {
        Map<String, CommonGrayConfig> configMap = new HashMap<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGraySwitch(false);
        config.setGrayUidPrefix(Arrays.asList("uid", "test"));
        configMap.put("PRODUCT_MESSAGE", config);
        when(configs.getCommonGrayConfigMap()).thenReturn(configMap);
        assertTrue(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }

    @Test
    public void testIsGray_uidNotMatchPrefix() {
        Map<String, CommonGrayConfig> configMap = new HashMap<>();
        CommonGrayConfig config = new CommonGrayConfig();
        config.setGraySwitch(false);
        config.setGrayUidPrefix(Arrays.asList("test", "user"));
        configMap.put("PRODUCT_MESSAGE", config);
        when(configs.getCommonGrayConfigMap()).thenReturn(configMap);
        assertFalse(grayUtilService.isGray("uid123", "PRODUCT_MESSAGE"));
    }
}