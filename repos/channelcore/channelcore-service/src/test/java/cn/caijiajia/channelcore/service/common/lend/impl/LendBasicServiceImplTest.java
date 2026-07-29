package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.HashOperations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.*;

/**
 * @author wuxiaoxing
 * @date 2024/3/15 15:56
 */
public class LendBasicServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private List<ILendResultService> lendResultServiceList;

    @Mock
    private RedisClient redisClientService;

    @Mock
    private DefaultStringRedisTemplate redisTemplate;

    @Mock
    private HashOperations hashOperations;

    @Mock
    private ConfigsUtil configsUtil;

    @Test
    public void handleLendOrderAndExtSubmitFail() {
        lendBasicService.handleLendOrderAndExtSubmitFail("1111", "1111", "1111", "1111", "1111");
    }

    @Test
    public void lendAuditResultNotify() {
        lendBasicService.lendAuditResultNotify("1111", "1111");
    }

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(redisClientService.getRedisOps()).thenReturn(redisTemplate);
        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
    }

    /**
     * 测试用例：TC01 - 处于灰度开关状态
     */
    @Test
    public void testRefreshLendBizSerial_GrayEnabled() {
        // Arrange
        String channel = "CJ";
        String uid = "U123";
        boolean isDel = false;

        when(configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid)).thenReturn(true);

        // Act
        String result = lendBasicService.refreshLendBizSerial(channel, uid, isDel);

        // Assert
        assertNotNull(result);
        assertNotEquals("", result);
        verify(configsUtil).commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid);
    }

    /**
     * 测试用例：TC02 - isDel为true时删除key
     */
    @Test
    public void testRefreshLendBizSerial_DeleteMode() {
        // Arrange
        String channel = "CJ";
        String uid = "U123";
        boolean isDel = true;

        when(configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid)).thenReturn(false);

        // Act
        String result = lendBasicService.refreshLendBizSerial(channel, uid, isDel);

        // Assert
        assertNull(result);
        verify(hashOperations).delete("channelcore:hash:lendBizSerial", "CJ_U123");
    }

    /**
     * 测试用例：TC03 - Redis中无值，需生成新UUID
     */
    @Test
    public void testRefreshLendBizSerial_NewUUIDGenerated() {
        // Arrange
        String channel = "CJ";
        String uid = "U123";
        boolean isDel = false;

        when(configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid)).thenReturn(false);
        when(hashOperations.get("channelcore:hash:lendBizSerial", "CJ_U123")).thenReturn(null);

        // Act
        String result = lendBasicService.refreshLendBizSerial(channel, uid, isDel);

        // Assert
        assertNotNull(result);
        assertNotEquals("", result);
        verify(hashOperations).put(eq("channelcore:hash:lendBizSerial"), eq("CJ_U123"), anyString());
    }

    /**
     * 测试用例：TC04 - Redis中已有值，直接返回
     */
    @Test
    public void testRefreshLendBizSerial_ExistingValueReturned() {
        // Arrange
        String channel = "CJ";
        String uid = "U123";
        boolean isDel = false;
        String existingUuid = "EXISTING-UUID";

        when(configsUtil.commonInGray(CommonGraySwitch.RANDOM_REFRESH_LEND_BIZ_SERIAL, channel, uid)).thenReturn(false);
        when(hashOperations.get("channelcore:hash:lendBizSerial", "CJ_U123")).thenReturn(existingUuid);

        // Act
        String result = lendBasicService.refreshLendBizSerial(channel, uid, isDel);

        // Assert
        assertEquals(existingUuid, result);
        verify(hashOperations, never()).put(anyString(), anyString(), anyString()); // 不应写入
    }
}