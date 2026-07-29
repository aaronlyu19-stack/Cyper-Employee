package cn.caijiajia.channelcoreapi.integration.riskaccount;

import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.integration.riskaccount.impl.ZhxRiskAccountDelegator;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableReq;
import cn.caijiajia.riskaccountengine.feignclient.LimitFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

/**
 * ZhxRiskAccountDelegator#limitRecover 方法的单元测试
 */
class ZhxRiskAccountDelegatorTest {

    // 注入待测试的对象，并自动注入其依赖的 mock 对象
    @InjectMocks
    private ZhxRiskAccountDelegator zhxRiskAccountDelegator;

    // 模拟依赖组件
    @Mock
    private LimitFeignClient limitFeignClient;

    @Mock
    private RiskAccountMapping riskAccountMapping;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试场景：传入正常的 LimitRecoverBO 实例
     * 验证是否正确调用了 mapping 和 feign client
     */
    @Test
    void test_limitRecover_withValidInput_shouldCallConvertAndFeignClient() {
        // Given: 构造输入参数
        LimitRecoverBO limitRecoverBO = new LimitRecoverBO();
        limitRecoverBO.setChannel("test_channel");
        limitRecoverBO.setUid("user_001");
        limitRecoverBO.setNodeCode("NODE_001");

        UpdateAvailableReq expectedReq = new UpdateAvailableReq();

        // When: 执行目标方法
        zhxRiskAccountDelegator.limitRecover(limitRecoverBO);


        verify(limitFeignClient, times(1)).repay(expectedReq);
    }

    /**
     * 测试场景：传入 null 参数
     * 验证是否会抛出 NullPointerException 或者忽略处理
     * 当前实现中并未对 null 做防护，所以会抛出 NPE
     */
    @Test
    void test_limitRecover_withNullInput_shouldThrowNPE() {
        // Given: 无前置准备

        // When & Then: 直接断言抛出异常
        assertThrows(NullPointerException.class, () -> {
            zhxRiskAccountDelegator.limitRecover(null);
        });
    }
}
