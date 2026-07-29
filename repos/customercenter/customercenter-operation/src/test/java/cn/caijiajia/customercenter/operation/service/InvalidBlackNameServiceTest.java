package cn.caijiajia.customercenter.operation.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.operation.repository.CustomerInvalidBlackNameRepository;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * 功能描述：黑名单单元测试
 *
 * @author 刘豪
 * @date 2024/5/27 16:35
 */
public class InvalidBlackNameServiceTest extends BaseMockTest {
    @Mock
    private CustomerInvalidBlackNameRepository customerInvalidBlackNameRepository;

    @InjectMocks
    private InvalidBlackNameService invalidBlackNameService;



    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // 测试中不想调用真实的数据库，因此模拟返回值
        when(invalidBlackNameService.getAllBlackName()).thenReturn(Collections.singletonList("黑名单名字"));
    }

    @Test
    public void testIsValidName_WithBlankName() {
        assertFalse(invalidBlackNameService.isValidName(" "), "Blank name should be invalid");
    }

    @Test
    public void testIsValidName_WithEmptyName() {
        assertFalse(invalidBlackNameService.isValidName(""), "Empty name should be invalid");
    }

    @Test
    public void testIsValidName_WithNullName() {
        assertFalse(invalidBlackNameService.isValidName(null), "Null name should be invalid");
    }

    @Test
    public void testIsValidName_WithBlacklistedName() {
        assertTrue(invalidBlackNameService.isValidName("黑名单名字"), "Blacklisted name should be invalid");
    }

    @Test
    public void testIsValidName_WithValidName() {
        assertTrue(invalidBlackNameService.isValidName("合法名字"), "Valid name should be valid");
    }

}