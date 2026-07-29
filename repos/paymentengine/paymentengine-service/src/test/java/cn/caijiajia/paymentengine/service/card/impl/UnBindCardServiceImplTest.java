package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.UnBindCardCheckReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * 解绑卡单测
 *
 * @author: wuqingwu
 * @create: 2024/12/24 11:37
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class UnBindCardServiceImplTest {
    @InjectMocks
    private UnBindCardServiceImpl unBindCardService;
    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    /**
     * 解绑卡校验单测-成功场景
     */
    @Test
    public void testUnBindCardCheckSuccess() {
        // 构造请求对象
        UnBindCardCheckReq request = UnBindCardCheckReq.builder()
                .bizSerial("test_biz_serial_001")
                .uid("test_uid_001")
                .cardId("test_card_id_001")
                .transType(TransTypeEnum.UNBIND_CARD)
                .requestSource("test_source")
                .checkDefaultCard(true)
                .build();

        // Mock业务流程执行成功
        BizflowResp<Object> successResp = BizflowResp.builder()
                .result(BizFlowStatus.SUCCESS)
                .build();

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(), Mockito.any()))
                .thenReturn(cn.caijiajia.bizplanexec.bo.BizSystemBo.builder().bizflowResp(successResp).build());

        // 执行测试
        UnBindCardCheckResp response = unBindCardService.unBindCardCheck(request);

        // 验证结果
        Assert.assertNotNull(response);
        Mockito.verify(bizSystemTriggerService, Mockito.times(1)).dealSystemPlanV2(Mockito.any(), Mockito.any());
    }

    /**
     * 解绑卡校验单测-业务流程失败场景
     */
    @Test
    public void testUnBindCardCheckFlowFailure() {
        // 构造请求对象
        UnBindCardCheckReq request = UnBindCardCheckReq.builder()
                .bizSerial("test_biz_serial_002")
                .uid("test_uid_002")
                .cardId("test_card_id_002")
                .transType(TransTypeEnum.UNBIND_CARD)
                .requestSource("test_source")
                .checkDefaultCard(false)
                .build();

        // Mock业务流程执行失败
        BizflowResp<Object> failureResp = BizflowResp.builder()
                .result(BizFlowStatus.ERROR)
                .message("业务规则校验失败")
                .build();

        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(), Mockito.any()))
                .thenReturn(cn.caijiajia.bizplanexec.bo.BizSystemBo.builder().bizflowResp(failureResp).build());

        // 执行测试
        UnBindCardCheckResp response = unBindCardService.unBindCardCheck(request);

        // 验证结果
        Assert.assertNotNull(response);
        Mockito.verify(bizSystemTriggerService, Mockito.times(1)).dealSystemPlanV2(Mockito.any(), Mockito.any());
    }

    /**
     * 解绑卡校验单测-异常场景
     */
    @Test
    public void testUnBindCardCheckException() {
        // 构造请求对象
        UnBindCardCheckReq request = UnBindCardCheckReq.builder()
                .bizSerial("test_biz_serial_003")
                .uid("test_uid_003")
                .cardId("test_card_id_003")
                .transType(TransTypeEnum.UNBIND_CARD)
                .requestSource("test_source")
                .build();

        // Mock业务流程执行异常
        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(), Mockito.any()))
                .thenThrow(new RuntimeException("系统异常"));

        // 执行测试
        UnBindCardCheckResp response = unBindCardService.unBindCardCheck(request);

        // 验证结果
        Assert.assertNotNull(response);
        Mockito.verify(bizSystemTriggerService, Mockito.times(1)).dealSystemPlanV2(Mockito.any(), Mockito.any());
    }

}
