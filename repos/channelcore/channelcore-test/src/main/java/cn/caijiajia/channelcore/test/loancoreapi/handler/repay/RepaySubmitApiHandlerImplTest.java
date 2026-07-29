package cn.caijiajia.channelcore.test.loancoreapi.handler.repay;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.SecondBindCardMode;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.HbCustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.impl.HbPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repay.impl.HbRepayEngineDelegator;
import cn.caijiajia.channelcoreapi.integration.repayfront.impl.HbRepayFrontDelegator;
import cn.caijiajia.channelcoreapi.processor.bindcard.BaseBindCardProcess;
import cn.caijiajia.channelcoreapi.processor.repay.RepayPreCheckProcess;
import cn.caijiajia.channelcoreapi.processor.repay.RepayResultNoticeProcess;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.service.card.CardService;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.repay.RepayCheckService;
import cn.caijiajia.channelcoreapi.service.repay.RepayNoticeService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.paymentengine.common.response.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.CardManageFeignClient;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 还款提交
 *
 * @author: wuqingwu
 * @create: 2025/02/21 16:01
 */
public class RepaySubmitApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;
    @Autowired
    private HbLoanDelegator hbLoanDelegator;
    @Autowired
    private HbRepayFrontDelegator hbRepayFrontDelegator;
    @Autowired
    private HbRepayEngineDelegator hbRepayEngineDelegator;
    @Autowired
    private HbCustomerCenterDelegator hbCustomerCenterDelegator;
    @Autowired
    private HbPaymentEngineDelegator hbPaymentEngineDelegator;
    @Autowired
    private RepayCheckService repayCheckService;
    @Autowired
    private RepayPreCheckProcess repayPreCheckProcess;
    @Autowired
    private RepayResultNoticeProcess repayResultNoticeProcess;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private CardService cardService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private RepayNoticeService repayNoticeService;


    /**
     * case：配置不发码，全流程成功。
     */
    @Test
    public void repaySubmitSuccess() {
        final RepaySubmitReq repaySubmitReq = super.parseObject("repay/repay_submit_param.json", RepaySubmitReq.class);
        repaySubmitReq.setChannelRepaySerial(IDUtils.genUUID());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repaySubmitReq));

        baseMock(Indicator.N,SecondBindCardMode.SIMPLE);
        // mock repayengine试算
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.repayTrial(any())).thenReturn(super.parseObject("repay/resp_repayengine_trial.json", RepayTrialResp.class));
        // mock repayengine提交
        when(repayFeignClient.repayApply(any())).thenReturn(super.parseObject("repay/resp_repay_apply.json", RepayApplySubmitResp.class));
        // mock repayengine查询结果
        when(repayFeignClient.queryApplyResult(any())).thenReturn(super.parseObject("repay/resp_repayengine_repay_result.json", RepayApplyResultResp.class));


        // mock 网关
        final ChannelGwService channelGwService = mock(ChannelGwService.class);
        ReflectionTestUtils.setField(repayNoticeService, "channelGwService", channelGwService);
        BaseChannelGwResult baseFundGwResult = new BaseChannelGwResult();
        baseFundGwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(any(),any(),any(),any())).thenReturn(baseFundGwResult);


        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        //启动异步流程
        RepaySubmitResp repaySubmitResp = JSON.parseObject(response.getMessageBody(), RepaySubmitResp.class);
        if(RepayStatusEnum.SUBMIT_SUCCESS.name().equals(repaySubmitResp.getRepayStatus())){
            String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
            BizflowResp<RepaySubmitContext> bizflowResp = bizFlowService.runBizFlowV5(bizFlowKey, repaySubmitResp.getRepaySerial(), RepaySubmitContext.builder().repaySerial(repaySubmitResp.getRepaySerial()).build(), new HashMap<>());

            Assertions.assertNotNull(bizflowResp);
        }

  }


    /**
     * case：配置不发码，提交re失败
     */
    @Test
    public void repaySubmitFail() {
        final RepaySubmitReq repaySubmitReq = super.parseObject("repay/repay_submit_param.json", RepaySubmitReq.class);
        repaySubmitReq.setChannelRepaySerial(IDUtils.genUUID());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repaySubmitReq));

        baseMock(Indicator.N,SecondBindCardMode.SIMPLE);
        // mock repayengine试算
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.repayTrial(any())).thenReturn(super.parseObject("repay/resp_repayengine_trial.json", RepayTrialResp.class));
        // mock repayengine提交
        RepayApplySubmitResp repayApplySubmitResp = super.parseObject("repay/resp_repay_apply.json", RepayApplySubmitResp.class);
        repayApplySubmitResp.setStatus(RepayStatus.INIT_ABORT);
        when(repayFeignClient.repayApply(any())).thenReturn(repayApplySubmitResp);



        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        //启动异步流程
        RepaySubmitResp repaySubmitResp = JSON.parseObject(response.getMessageBody(), RepaySubmitResp.class);
        if(RepayStatusEnum.SUBMIT_SUCCESS.name().equals(repaySubmitResp.getRepayStatus())){
            String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
            BizflowResp<RepaySubmitContext> bizflowResp = bizFlowService.runBizFlowV5(bizFlowKey, repaySubmitResp.getRepaySerial(), RepaySubmitContext.builder().repaySerial(repaySubmitResp.getRepaySerial()).build(), new HashMap<>());

            Assertions.assertNotNull(bizflowResp);
        }

    }




    /**
     * case：配置要发码，存在要绑定的渠道，不发码，全流程成功。
     */
    @Test
    public void repaySubmitNoSendCodeSuccess() {
        final RepaySubmitReq repaySubmitReq = super.parseObject("repay/repay_submit_param.json", RepaySubmitReq.class);
        repaySubmitReq.setChannelRepaySerial(IDUtils.genUUID());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repaySubmitReq));

        baseMock(Indicator.Y,SecondBindCardMode.SIMPLE);
        // mock repayengine试算
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.repayTrial(any())).thenReturn(super.parseObject("repay/resp_repayengine_trial.json", RepayTrialResp.class));
        // mock repayengine提交
        when(repayFeignClient.repayApply(any())).thenReturn(super.parseObject("repay/resp_repay_apply.json", RepayApplySubmitResp.class));
        // mock repayengine查询结果
        when(repayFeignClient.queryApplyResult(any())).thenReturn(super.parseObject("repay/resp_repayengine_repay_result.json", RepayApplyResultResp.class));

        // mock paymentengine 同步卡
        final CardManageFeignClient cardManageFeignClient = mock(CardManageFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "cardManageFeignClient", cardManageFeignClient);
        when(cardManageFeignClient.queryContractChannel(any())).thenReturn(super.parseObject("card/resp_pe_contracr_channel.json", ContractChannelResp.class));




        // mock 网关
        final ChannelGwService channelGwService = mock(ChannelGwService.class);
        ReflectionTestUtils.setField(repayNoticeService, "channelGwService", channelGwService);
        BaseChannelGwResult baseFundGwResult = new BaseChannelGwResult();
        baseFundGwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(any(),any(),any(),any())).thenReturn(baseFundGwResult);

        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        //启动异步流程
        RepaySubmitResp repaySubmitResp = JSON.parseObject(response.getMessageBody(), RepaySubmitResp.class);
        if(RepayStatusEnum.SUBMIT_SUCCESS.name().equals(repaySubmitResp.getRepayStatus())){
            String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
            BizflowResp<RepaySubmitContext> bizflowResp = bizFlowService.runBizFlowV5(bizFlowKey, repaySubmitResp.getRepaySerial(), RepaySubmitContext.builder().repaySerial(repaySubmitResp.getRepaySerial()).build(), new HashMap<>());

            Assertions.assertNotNull(bizflowResp);
        }

    }



    /**
     * case：配置要发码，发码并验码，全流程成功。
     */
    @Test
    public void repaySubmitSendCodeSuccess() {


        baseMock(Indicator.Y,SecondBindCardMode.COMPLETE);
        // mock repayengine试算
        final RepayFeignClient repayFeignClient = mock(RepayFeignClient.class);
        ReflectionTestUtils.setField(hbRepayEngineDelegator, "repayFeignClient", repayFeignClient);
        when(repayFeignClient.repayTrial(any())).thenReturn(super.parseObject("repay/resp_repayengine_trial.json", RepayTrialResp.class));
        // mock repayengine提交
        when(repayFeignClient.repayApply(any())).thenReturn(super.parseObject("repay/resp_repay_apply.json", RepayApplySubmitResp.class));
        // mock repayengine查询结果
        when(repayFeignClient.queryApplyResult(any())).thenReturn(super.parseObject("repay/resp_repayengine_repay_result.json", RepayApplyResultResp.class));

        // mock 网关
        final ChannelGwService channelGwService = mock(ChannelGwService.class);
        ReflectionTestUtils.setField(repayNoticeService, "channelGwService", channelGwService);
        BaseChannelGwResult baseFundGwResult = new BaseChannelGwResult();
        baseFundGwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(any(),any(),any(),any())).thenReturn(baseFundGwResult);

        dealBindCardMock();

        //发起还款请求(发码)
        final RepaySubmitReq repaySubmitReq = super.parseObject("repay/repay_submit_param.json", RepaySubmitReq.class);
        repaySubmitReq.setChannelRepaySerial(IDUtils.genUUID());
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(repaySubmitReq));
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        //发起还款请求(验码)
        RepaySubmitResp repaySubmitResp = JSON.parseObject(response.getMessageBody(), RepaySubmitResp.class);
        final RepaySubmitReq repaySubmitReq1 = super.parseObject("repay/repay_submit_param.json", RepaySubmitReq.class);
        repaySubmitReq1.setChannelRepaySerial(repaySubmitResp.getChannelRepaySerial());
        repaySubmitReq1.setVerifyCode("111111");
        GateWayMessageRequest gateWayMessageRequest1 = new GateWayMessageRequest();
        gateWayMessageRequest1.setMessageBody(JSON.toJSONString(repaySubmitReq1));
        final GateWayMessageResponse response1 = channelCoreMainApi.receive(gateWayMessageRequest1, Maps.newHashMap());

        Assertions.assertNotNull(response1);
        Assertions.assertEquals(response1.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        RepaySubmitResp repaySubmitResp1 = JSON.parseObject(response1.getMessageBody(), RepaySubmitResp.class);

        //启动异步流程
        if(RepayStatusEnum.SUBMIT_SUCCESS.getRepayStatus().equals(repaySubmitResp1.getRepayStatus())){
            // mock customercenter 获取卡
            final CustomerCardFeignClient customerCardFeignClient = mock(CustomerCardFeignClient.class);
            ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerCardFeignClient", customerCardFeignClient);
            ResponseData<CardWrapperResp> cardWrapperRespResponseData = new ResponseData<>();
            CardWrapperResp cardWrapperResp = new CardWrapperResp();
            CardVo cardVo = new CardVo();
            cardVo.setCardId("cardIddddddddddd");
            cardWrapperResp.setCardVo(cardVo);

            cardWrapperRespResponseData.setData(cardWrapperResp);
            cardWrapperRespResponseData.setCode(200);
            when(customerCardFeignClient.getCardByCardNo(any(),any(),any(),any(),any())).thenReturn(cardWrapperRespResponseData);

            String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_SUBMIT.getMethod());
            Map<String,Object> facts = new HashMap<>();
            facts.put(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode(), SignStatus.S.name());
            BizflowResp<RepaySubmitContext> bizflowResp = bizFlowService.callBackBizFlowV2(repaySubmitResp1.getRepaySerial(),bizFlowKey, facts);

            Assertions.assertNotNull(bizflowResp);

            //启动异步流程
            if(RepayStatusEnum.SUBMIT_SUCCESS.name().equals(bizflowResp.getRequestParam().getRepaySubmitBO().getRepayStatus().name())){
                String bizFlowKey1 = channelApiConfigs.getBizFlowKeyMapping().get(Method.REPAY_NOTICE.getMethod());
                BizflowResp<RepaySubmitContext> bizflowResp1 = bizFlowService.runBizFlowV5(bizFlowKey1, repaySubmitResp1.getRepaySerial(), RepaySubmitContext.builder().repaySerial(repaySubmitResp1.getRepaySerial()).build(), new HashMap<>());

                Assertions.assertNotNull(bizflowResp1);
            }
        }

    }




    private void baseMock(Indicator sendCode,SecondBindCardMode mode) {

        // mock loancore订单查询
        final LoanFeignClientProxy loanFeignClientProxy = mock(LoanFeignClientProxy.class);
        ReflectionTestUtils.setField(hbLoanDelegator, "loanFeignClientProxy", loanFeignClientProxy);
        when(loanFeignClientProxy.getOrdersInfo(any(),any(),any(),any(),any(),any())).thenReturn(super.parseObject("repay/resp_loan_order_pass.json", StageOrdersResp.class));

        // mock repayfront校验
        final RepayFrontFeignClient repayFrontFeignClient = mock(RepayFrontFeignClient.class);
        ReflectionTestUtils.setField(hbRepayFrontDelegator, "repayFrontFeignClient", repayFrontFeignClient);
        when(repayFrontFeignClient.repayCheck(any())).thenReturn(super.parseObject("repay/resp_repay_front_check_pass.json", RepaymentCheckResp.class));

        // mock paymentengine 同步卡
        final BindCardFeignClient bindCardFeignClient = mock(BindCardFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "bindCardFeignClient", bindCardFeignClient);
        when(bindCardFeignClient.noCodeBindCard(any())).thenReturn(super.parseObject("repay/resp_pe_card_info.json", ConfirmNoCodeBindCardResp.class));
        // mock 还款配置
        final ChannelConfigService channelConfigService = mock(ChannelConfigService.class);
        ReflectionTestUtils.setField(repayCheckService, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(repayPreCheckProcess, "channelConfigService", channelConfigService);
        ReflectionTestUtils.setField(repayResultNoticeProcess, "channelConfigService", channelConfigService);
        RepayConfig repayConfig = super.parseObject("repay/config_repay_config.json", RepayConfig.class);
        repayConfig.setRepayBindCardImmediately(sendCode);
        repayConfig.setRepaySecondBindCardMode(mode.name());
        when(channelConfigService.getRepayConfig(any())).thenReturn(repayConfig);
        // mock customercenter 获取卡
        final CustomerCardFeignClient customerCardFeignClient = mock(CustomerCardFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerCardFeignClient", customerCardFeignClient);
        ResponseData<CardWrapperResp> cardWrapperRespResponseData = new ResponseData<>();
        CardWrapperResp cardWrapperResp = new CardWrapperResp();
        CardVo cardVo = new CardVo();
        cardVo.setCardId("cardIddddddddddd");
        cardWrapperResp.setCardVo(cardVo);

        cardWrapperRespResponseData.setData(cardWrapperResp);
        cardWrapperRespResponseData.setCode(200);
        when(customerCardFeignClient.getCardByCardNo(any(),any(),any(),any(),any())).thenReturn(cardWrapperRespResponseData);
    }



    @Autowired
    private List<BaseBindCardProcess> cardProcesses;

    private void dealBindCardMock() {
        // mock paymentengine 同步卡
        final UserService userService = mock(UserService.class);
        ReflectionTestUtils.setField(cardService, "userService", userService);
        when(userService.getUidOrThrow(any(), any(), any())).thenReturn(IdUtil.fastSimpleUUID());

        when(userService.getUid(any(), any(), any())).thenReturn(Optional.of(IdUtil.fastSimpleUUID()));
        cardProcesses.forEach(it -> it.setUserService(userService));
        // payemnt绑卡接口
        final BindCardFeignClient bindCardFeignClient = mock(BindCardFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "bindCardFeignClient", bindCardFeignClient);
        final TryBindCardResp bind = super.parseObject("card/base_bind_card_submit_bo.json", TryBindCardResp.class);
        when(bindCardFeignClient.tryBindCard(any())).thenReturn(bind);

        // 无码绑卡
        final ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = super.parseObject("card/confirm_no_code_bind_card_bo.json", ConfirmNoCodeBindCardResp.class);
        when(bindCardFeignClient.confirmNoCodeBindCard(any())).thenReturn(confirmNoCodeBindCardResp);

        // 静默绑卡
        when(bindCardFeignClient.noCodeBindCard(any())).thenReturn(confirmNoCodeBindCardResp);

        // 解绑卡
        final UnBindCardFeignClient unBindCardFeignClient = mock(UnBindCardFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "unBindCardFeignClient", unBindCardFeignClient);
        final UnBindCardResp unBindCardResp = super.parseObject("card/base_card_bo.json", UnBindCardResp.class);
        when(unBindCardFeignClient.unBindCard(any())).thenReturn(unBindCardResp);

        // 获取支持的银行列表
        final BankDataFeignClient bankDataFeignClient = mock(BankDataFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "bankDataFeignClient", bankDataFeignClient);
        final List<BankInfoQueryResp> queryResps = super.parseArray("card/base_bank_list.json", BankInfoQueryResp.class);
        when(bankDataFeignClient.getBankList(any())).thenReturn(queryResps);

        // 绑卡确认
        ConfirmBindCardResp confirmBindCardResp = super.parseObject("card/base_bind_card_confirm_bo.json", ConfirmBindCardResp.class);
        when(bindCardFeignClient.confirmBindCard(any())).thenReturn(confirmBindCardResp);

        // 设置默认卡
        final BaseResp defaultCardResp = super.parseObject("card/base_card_bo.json", BaseResp.class);
        when(bindCardFeignClient.bindDefaultCard(any())).thenReturn(defaultCardResp);

        // 获取绑卡列表
        CustomerCardFeignClient customerCardFeignClient = mock(CustomerCardFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerCardFeignClient", customerCardFeignClient);


        List<CardWrapperResp> cardList = super.parseArray("card/base_card_list.json", CardWrapperResp.class);
        ResponseData<List<CardWrapperResp>> listResponseData = new ResponseData<List<CardWrapperResp>>();
        listResponseData.setCode(CodeEnum.SUCCESS.getCode());
        listResponseData.setData(cardList);
        when(customerCardFeignClient.getCardByUid(any(), any(), any(), any(), any())).thenReturn(listResponseData);


    }
}
