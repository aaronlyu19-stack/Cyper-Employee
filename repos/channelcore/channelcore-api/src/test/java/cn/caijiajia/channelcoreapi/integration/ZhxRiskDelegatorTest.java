package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.ShuheVpcEgressConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.egressgateway.EgressGwFeignClient;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.impl.ZhxRiskDelegator;
import cn.caijiajia.guaranteeriskbiz.common.constant.AuditResultEnum;
import cn.caijiajia.guaranteeriskbiz.common.constant.GuaranteeStatusEnum;
import cn.caijiajia.guaranteeriskbiz.common.resp.ZhxAccessResp;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * ZhxRiskDelegator 单测
 *
 * @author liuchenglong
 * @date 2025-09-18 15:21
 */
@ExtendWith(MockitoExtension.class)
class ZhxRiskDelegatorTest {

    @InjectMocks
    private ZhxRiskDelegator zhxRiskDelegator;
    @Mock
    private EgressGwFeignClient egressGwFeignClient;
    @Mock
    private ChannelApiConfigs channelApiConfigs;


    /**
     * 测试正常流程：远程调用返回成功响应
     */
    @Test
    void testAuditApiAccess_Success() {
        // 准备数据
        AccessBO accessBO = AccessBO.builder()
                .mobile("13800138000")
                .idNo("110101199003072316")
                .name("张三")
                .accessScene(AccessScene.ACCESS)
                .channelAccessTime(LocalDateTime.now())
                .uid("uid123")
                .channel("channel123")
                .build();


        // Mock远程调用
        ZhxAccessResp zhxAccessResp = new ZhxAccessResp();
        zhxAccessResp.setStatus(GuaranteeStatusEnum.SUCCESS);
        zhxAccessResp.setResult(AuditResultEnum.PASS);
        zhxAccessResp.setResponseCode("200");
        zhxAccessResp.setResponseMsg("成功");
        Map<String, Object> outs = new HashMap<>();
        outs.put("key", "value");
        zhxAccessResp.setOuts(outs);
        when(egressGwFeignClient.post(any(), any(), any(), any())).thenReturn(JSON.toJSONString(zhxAccessResp));


        // 执行测试
        RiskAccessBO result = zhxRiskDelegator.auditApiAccess(accessBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(AccessStatus.ACCEPTED, result.getAccessStatus());
        assertEquals("200", result.getCode());
        assertEquals("成功", result.getMessage());
        assertNotNull(result.getOuts());
    }

    /**
     * 测试异常流程：远程调用返回null
     */
    @Test
    void testAuditApiAccess_NullResponse() {
        // 准备数据
        AccessBO accessBO = AccessBO.builder()
                .mobile("13800138000")
                .idNo("110101199003072316")
                .name("张三")
                .accessScene(AccessScene.ACCESS)
                .channelAccessTime(LocalDateTime.now())
                .uid("uid123")
                .channel("channel123")
                .build();

        when(channelApiConfigs.getShuheVpcEgressConfig()).thenReturn(ShuheVpcEgressConfig.builder().build());
        // Mock远程调用返回null
        when(egressGwFeignClient.post(any(), any(), any(), any())).thenReturn(null);

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            zhxRiskDelegator.auditApiAccess(accessBO);
        });

        assertEquals(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), exception.getErrorCode());
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().startsWith("调用风险接口异常"));
    }

    /**
     * 测试异常流程：远程调用返回FAILED状态
     */
    @Test
    void testAuditApiAccess_FailedStatus() {
        // 准备数据
        AccessBO accessBO = AccessBO.builder()
                .mobile("13800138000")
                .idNo("110101199003072316")
                .name("张三")
                .accessScene(AccessScene.ACCESS)
                .channelAccessTime(LocalDateTime.now())
                .uid("uid123")
                .channel("channel123")
                .build();

        when(channelApiConfigs.getShuheVpcEgressConfig()).thenReturn(ShuheVpcEgressConfig.builder().build());

        // Mock远程调用返回FAILED状态
        ZhxAccessResp zhxAccessResp = new ZhxAccessResp();
        zhxAccessResp.setStatus(GuaranteeStatusEnum.FAILED);
        when(egressGwFeignClient.post(any(), any(), any(), any())).thenReturn(JSON.toJSONString(zhxAccessResp));

        // 执行测试并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            zhxRiskDelegator.auditApiAccess(accessBO);
        });

        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().startsWith("调用风险接口异常"));
    }

    /**
     * 测试边界条件：accessScene为null
     */
    @Test
    void testAuditApiAccess_NullAccessScene() {
        // 准备数据
        AccessBO accessBO = AccessBO.builder()
                .mobile("13800138000")
                .idNo("110101199003072316")
                .name("张三")
                .accessScene(null) // 场景为null
                .channelAccessTime(LocalDateTime.now())
                .uid("uid123")
                .channel("channel123")
                .build();

        when(channelApiConfigs.getShuheVpcEgressConfig()).thenReturn(ShuheVpcEgressConfig.builder().build());

        // Mock远程调用
        ZhxAccessResp zhxAccessResp = new ZhxAccessResp();
        zhxAccessResp.setStatus(GuaranteeStatusEnum.SUCCESS);
        zhxAccessResp.setResult(AuditResultEnum.PASS);
        when(egressGwFeignClient.post(any(), any(), any(), any())).thenReturn(JSON.toJSONString(zhxAccessResp));


        // 执行测试
        RiskAccessBO result = zhxRiskDelegator.auditApiAccess(accessBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(AccessStatus.ACCEPTED, result.getAccessStatus());
        assertNotNull(result.getOuts());
    }

    /**
     * 测试边界条件：channelAccessTime为null
     */
    @Test
    void testAuditApiAccess_NullChannelAccessTime() {
        // 准备数据
        AccessBO accessBO = AccessBO.builder()
                .mobile("13800138000")
                .idNo("110101199003072316")
                .name("张三")
                .accessScene(AccessScene.ACCESS)
                .channelAccessTime(null) // 时间为null
                .uid("uid123")
                .channel("channel123")
                .build();


        // Mock远程调用
        ZhxAccessResp zhxAccessResp = new ZhxAccessResp();
        zhxAccessResp.setStatus(GuaranteeStatusEnum.SUCCESS);
        zhxAccessResp.setResult(AuditResultEnum.PASS);
        when(egressGwFeignClient.post(any(), any(), any(), any())).thenReturn(JSON.toJSONString(zhxAccessResp));

        when(channelApiConfigs.getShuheVpcEgressConfig()).thenReturn(ShuheVpcEgressConfig.builder().build());

        // 执行测试
        RiskAccessBO result = zhxRiskDelegator.auditApiAccess(accessBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(AccessStatus.ACCEPTED, result.getAccessStatus());
        assertNotNull(result.getOuts());
    }
}
