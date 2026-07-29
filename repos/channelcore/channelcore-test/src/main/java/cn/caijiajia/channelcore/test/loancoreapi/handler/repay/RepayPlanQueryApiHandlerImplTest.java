package cn.caijiajia.channelcore.test.loancoreapi.handler.repay;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryReq;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 还款计划查询集成测试
 *
 * @author: wuqingwu
 * @create: 2025/02/21 13:40
 */
public class RepayPlanQueryApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;
    @Autowired
    private HbLoanDelegator hbLoanDelegator;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;

    @Test
    public void repayPlanQuerySuccess(){
        final RepayPlanQueryReq repayPlanQueryReq = super.parseObject("repay/repay_plan_query_param.json", RepayPlanQueryReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repayPlanQueryReq));

        // mock loancore订单查询
        final LoanFeignClientProxy loanFeignClientProxy = mock(LoanFeignClientProxy.class);
        ReflectionTestUtils.setField(hbLoanDelegator, "loanFeignClientProxy", loanFeignClientProxy);
        when(loanFeignClientProxy.getOrdersInfo(any(),any(),any(),any(),any(),any())).thenReturn(super.parseObject("repay/resp_loan_order_pass.json", StageOrdersResp.class));

        // mock 还款配置
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(repayPlanQueryService, "channelConfigService", channelConfigService);
        when(channelConfigService.getRepayConfig(any())).thenReturn(super.parseObject("repay/config_repay_config.json", RepayConfig.class));



        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());


    }


}
