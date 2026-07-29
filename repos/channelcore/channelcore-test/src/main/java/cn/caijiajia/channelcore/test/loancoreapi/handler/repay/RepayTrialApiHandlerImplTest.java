package cn.caijiajia.channelcore.test.loancoreapi.handler.repay;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialReq;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.impl.HbRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.impl.HbRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RepayTrialApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;
    @Autowired
    private HbLoanDelegator hbLoanDelegator;
    @Autowired
    private HbRepayFrontDelegator hbRepayFrontDelegator;
    @Autowired
    private HbRepayEngineDelegator hbRepayEngineDelegator;
    @Autowired
    private RepayCheckService repayCheckService;


    @Test
    public void repayTrialSuccess() {
        final RepayTrialReq repayTrialReq = super.parseObject("repay/trail_param_normal.json", RepayTrialReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repayTrialReq));

        // mock loancore订单查询
        final LoanFeignClientProxy loanFeignClientProxy = mock(LoanFeignClientProxy.class);
        ReflectionTestUtils.setField(hbLoanDelegator, "loanFeignClientProxy", loanFeignClientProxy);
        when(loanFeignClientProxy.getOrdersInfo(any(),any(),any(),any(),any(),any())).thenReturn(super.parseObject("repay/resp_loan_order_pass.json", StageOrdersResp.class));

        // mock repayfront校验
        final RepayFrontFeignClient repayFrontFeignClient = mock(RepayFrontFeignClient.class);
        ReflectionTestUtils.setField(hbRepayFrontDelegator, "repayFrontFeignClient", repayFrontFeignClient);
        when(repayFrontFeignClient.repayCheck(any())).thenReturn(super.parseObject("repay/resp_repay_front_check_pass.json", RepaymentCheckResp.class));

        // mock repayengine试算
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.repayTrial(any())).thenReturn(super.parseObject("repay/resp_repayengine_trial.json", RepayTrialResp.class));

        // mock 还款配置
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(repayCheckService, "channelConfigService", channelConfigService);
        when(channelConfigService.getRepayConfig(any())).thenReturn(super.parseObject("repay/config_repay_config.json", RepayConfig.class));


        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

    }


}
