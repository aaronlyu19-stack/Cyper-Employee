package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.paymentengine.common.request.NoCodeBindCardReq;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/08/13 19:56
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BindCardBizFlowServiceImplTest {

    @InjectMocks
    private BindCardBizFlowServiceImpl bindCardBizFlowService;

    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    @Test
    public void jtest(){
        Mockito.when(bizSystemTriggerService.dealSystemPlanV2(Mockito.any(),Mockito.any())).thenReturn(BizSystemBo.builder().bizflowResp(BizflowResp.builder().result(BizFlowStatus.SUCCESS).build()).build());
        bindCardBizFlowService.noCodeBindCard(NoCodeBindCardReq.builder().build());


    }

}
