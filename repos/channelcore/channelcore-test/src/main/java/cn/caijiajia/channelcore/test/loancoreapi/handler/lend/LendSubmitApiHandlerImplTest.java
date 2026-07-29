package cn.caijiajia.channelcore.test.loancoreapi.handler.lend;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.ChannelCoreMainApi;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitResp;
import cn.caijiajia.channelcoreapi.config.*;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.api.consumer.LendResultConsumer;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendResultMessage;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.channelgw.impl.HbChannelGwDelegatorImpl;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.HbCustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.lend.impl.HbLendDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.impl.HbPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.processor.lend.LendCardCheckProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendPreCheckProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendSyncCardDataProcess;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.mapper.LendRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.card.CheckBindCardService;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.card.SyncCardAgreementNoService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import cn.caijiajia.channelcoreapi.service.repay.RepayPlanService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_SUBMIT;
import static org.mockito.Mockito.*;

/**
 * 借款提交接口集成测试
 *
 * @author liuchenglong
 * @date 2025-02-27 15:25
 */
class LendSubmitApiHandlerImplTest extends BaseIntegrationTest {

    @Autowired
    private LendRecordRepository lendRecordRepository;
    @Autowired
    private LendPreCheckProcess lendPreCheckProcess;
    @Autowired
    private LendSubmitProcess lendSubmitProcess;
    @Autowired
    private HbLendDelegator lendDelegator;
    @Autowired
    private LendCardCheckProcess lendCardCheckProcess;
    @Autowired
    private LendSyncCardDataProcess lendSyncCardDataProcess;
    @Autowired
    private LendSubmitService lendSubmitService;
    @Autowired
    private UserService userService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private LendResultConsumer lendResultConsumer;
    @Autowired
    private HbChannelGwDelegatorImpl hbChannelGwDelegator;


    @Autowired
    private ChannelCoreMainApi channelCoreMainApi;

    @Autowired
    private HbPaymentEngineDelegator hbPaymentEngineDelegator;
    @Autowired
    private HbCustomerCenterDelegator hbCustomerCenterDelegator;
    @Autowired
    private HbLoanDelegator hbLoanDelegator;

    /**
     * 测试提交借款接口，提交返回处理中，且不需要二次绑卡
     */
    @Test
    void testSubmitProcessingWithNotNeedBindCard() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 不需要二次绑卡
        mockNoNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_submit_param.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        final String channel = lendSubmitReq.getChannel();
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), channel);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果查询成功
        mockLendEngineInvokeSuccess("lend/lend_le_lend_success_result.json");

        String lendSerial = lendRecordBO.getLendSerial();
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, null);
        Assertions.assertNotNull(bizflowResp);
        Assertions.assertNotNull(bizflowResp.getCode());
        Assertions.assertEquals(BizFlowStatus.SUCCESS, bizflowResp.getResult());
        Assertions.assertNotNull(bizflowResp.getRequestParam());

        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getOrderNo());
        Assertions.assertEquals(LendStatus.SUCCESS, lendRecordBO.getLoanStatus());
        Assertions.assertEquals(ResponseEnum.SUCCESS, lendRecordBO.getCode());
        Assertions.assertNotNull(LendStatus.SUCCESS.getMessage(), lendRecordBO.getMessage());
    }

    /**
     * 测试提交借款接口，提交返回处理中，需要二次绑卡
     */
    @Test
    void testSubmitProcessingWithNeedBindCard() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 需要二次绑卡
        mockNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();
        // 绑卡流程mock
        dealBindCardMock();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_submit_param.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.LEND_NEED_SMS_CHECK.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.LEND_NEED_SMS_CHECK.getMsg(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PRE_PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), lendSubmitReq.getChannel());
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果查询成功
        mockLendEngineInvokeSuccess("lend/lend_le_lend_success_result.json");

        lendSubmitReq.setVerifyCode("12345");
        gateWayMessageRequest.setMessageBody(JSON.toJSONString(lendSubmitReq));
        final GateWayMessageResponse verifyCodeResponse = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());
        lendSubmitResp = JSON.parseObject(verifyCodeResponse.getMessageBody(), LendSubmitResp.class);

        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

    }

    /**
     * 测试提交借款接口，提交返回处理中，查询还款结果失败
     */
    @Test
    void testSubmitProcessingWithLeResultFail() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 不需要二次绑卡
        mockNoNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_submit_param.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        final String channel = lendSubmitReq.getChannel();
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), channel);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果查询失败
        mockLendEngineInvokeSuccess("lend/lend_le_lend_fail_result.json");

        String lendSerial = lendRecordBO.getLendSerial();
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, null);
        Assertions.assertNotNull(bizflowResp);
        Assertions.assertNotNull(bizflowResp.getCode());
        Assertions.assertEquals(BizFlowStatus.SUCCESS, bizflowResp.getResult());
        Assertions.assertNotNull(bizflowResp.getRequestParam());

        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getOrderNo());
        Assertions.assertEquals(LendStatus.FAILED, lendRecordBO.getLoanStatus());
        Assertions.assertEquals(ResponseEnum.SUCCESS, lendRecordBO.getCode());
        Assertions.assertNotNull(lendRecordBO.getMessage());
    }

    @Test
    void testSubmitWithLendNoticeSuccess() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 不需要二次绑卡
        mockNoNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_submit_param.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        final String channel = lendSubmitReq.getChannel();
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), channel);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果放款中
        mockLendEngineInvokeSuccess("lend/lend_le_lending_result.json");

        String lendSerial = lendRecordBO.getLendSerial();
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, null);
        // 验证业务流暂停
        Assertions.assertNotNull(bizflowResp);
        Assertions.assertNotNull(bizflowResp.getCode());
        Assertions.assertEquals(BizFlowStatus.PAUSED, bizflowResp.getResult());
        Assertions.assertNotNull(bizflowResp.getRequestParam());

        // 验证借款结果处理中
        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getOrderNo());
        Assertions.assertEquals(LendStatus.PROCESSING, lendRecordBO.getLoanStatus());

        // 模拟 le 发送借款结果通知
        LeLendResultMessage leLendResultMessage = super.parseObject("lend/lend_notice_success.json", LeLendResultMessage.class);
        leLendResultMessage.setSubmitBizSerial(lendSerial);
        lendResultConsumer.receiveLendResult(leLendResultMessage);

        // 验证借款结果成功
        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertEquals(LendStatus.SUCCESS, lendRecordBO.getLoanStatus());
        Assertions.assertEquals(ResponseEnum.SUCCESS, lendRecordBO.getCode());
        Assertions.assertEquals(LendStatus.SUCCESS.getMessage(), lendRecordBO.getMessage());
        Assertions.assertNotNull(lendRecordBO.getLentTime());
    }

    @Test
    void testSubmitWithLendNoticeFail() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 不需要二次绑卡
        mockNoNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_submit_param.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        final String channel = lendSubmitReq.getChannel();
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), channel);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果放款中
        mockLendEngineInvokeSuccess("lend/lend_le_lending_result.json");

        String lendSerial = lendRecordBO.getLendSerial();
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, null);
        // 验证业务流暂停
        Assertions.assertNotNull(bizflowResp);
        Assertions.assertNotNull(bizflowResp.getCode());
        Assertions.assertEquals(BizFlowStatus.PAUSED, bizflowResp.getResult());
        Assertions.assertNotNull(bizflowResp.getRequestParam());

        // 验证借款结果处理中
        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getOrderNo());
        Assertions.assertEquals(LendStatus.PROCESSING, lendRecordBO.getLoanStatus());

        // 模拟 le 发送借款结果通知
        LeLendResultMessage leLendResultMessage = super.parseObject("lend/lend_notice_fail.json", LeLendResultMessage.class);
        leLendResultMessage.setSubmitBizSerial(lendSerial);
        lendResultConsumer.receiveLendResult(leLendResultMessage);

        // 验证借款结果成功
        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertEquals(LendStatus.FAILED, lendRecordBO.getLoanStatus());
        Assertions.assertEquals(ResponseEnum.SUCCESS, lendRecordBO.getCode());
        Assertions.assertNotNull(lendRecordBO.getMessage());
    }

    /**
     * 测试贷中补件
     */
    @Test
    void testLendSupply() {
        // 重置Mock，避免同时依次执行其他测试用例时，其他测试用例Mock对象，影响当前用例执行结果
        Object lendRecordMapper = ReflectionTestUtils.getField(lendRecordRepository, "lendRecordMapper");
        if (lendRecordMapper != null && Mockito.mockingDetails(lendRecordMapper).isMock()) {
            Mockito.reset(lendRecordMapper);
        }
        // mock 正常借款配置
        mockNormalLendConfig();
        // mock uid 数据
        mockNormalUid();
        // mock 借款校验通过
        mockLendCheckPass();
        // mock 借款路由成功
        mockNormalLendRoute();
        // mock 卡信息正常同步
        mockLendSyncCardDataSuccess();
        // mock 不需要二次绑卡
        mockNoNeedRebindCard();
        mockThreadPoolTaskExecutor();
        // mock 网关请求成功
        mockChannelGwInvokeSuccess();
        // mock 还款计划通知
        mockRepayPlanNotice();
        // mock loancore订单
        mockStageOrder();

        // Setup
        LendSubmitReq lendSubmitReq = super.parseObject("lend/lend_supply.json", LendSubmitReq.class);
        GateWayMessageRequest gateWayMessageRequest = new GateWayMessageRequest();
        String lendSubmitReqJson = JSON.toJSONString(lendSubmitReq).replace("{% mock 'guid' %}", UUID.randomUUID().toString());
        gateWayMessageRequest.setMessageBody(lendSubmitReqJson);
        final GateWayMessageResponse response = channelCoreMainApi.receive(gateWayMessageRequest, Maps.newHashMap());

        // Verify the results
        Assertions.assertNotNull(response);
        Assertions.assertEquals(response.getHead().getCode(), ResponseEnum.SUCCESS.getCode());

        final String responseBody = response.getMessageBody();
        LendSubmitResp lendSubmitResp = JSON.parseObject(responseBody, LendSubmitResp.class);
        Assertions.assertNotNull(lendSubmitResp);
        Assertions.assertNotNull(lendSubmitResp.getCode());
        Assertions.assertEquals(ResponseEnum.SUCCESS.getCode(), lendSubmitResp.getCode());
        Assertions.assertEquals(LendStatus.SUBMIT_SUCCESS.getMessage(), lendSubmitResp.getMsg());
        Assertions.assertEquals(LendStatus.PROCESSING.getStatus(), lendSubmitResp.getLendStatus());

        lendSubmitReq = JSON.parseObject(lendSubmitReqJson, LendSubmitReq.class);
        // 拉起callback业务流，继续执行
        final String channel = lendSubmitReq.getChannel();
        LendRecord lendRecordBO = lendRecordRepository.queryByChannelSerialAndChannel(lendSubmitReq.getChannelLendSerial(), channel);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getLendSerial());

        // mock 获取卡 id 成功
        mockCardIdGetSuccess();
        // mock 调用 le 借款提交成功，调用 le 借款确认成功, 调用 le 借款结果查询成功
        mockLendEngineInvokeSuccess("lend/lend_le_lend_success_result.json");

        String lendSerial = lendRecordBO.getLendSerial();
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, null);
        Assertions.assertNotNull(bizflowResp);
        Assertions.assertNotNull(bizflowResp.getCode());
        Assertions.assertEquals(BizFlowStatus.SUCCESS, bizflowResp.getResult());
        Assertions.assertNotNull(bizflowResp.getRequestParam());

        lendRecordBO = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        Assertions.assertNotNull(lendRecordBO);
        Assertions.assertNotNull(lendRecordBO.getOrderNo());
        Assertions.assertEquals(LendStatus.SUCCESS, lendRecordBO.getLoanStatus());
        Assertions.assertEquals(ResponseEnum.SUCCESS, lendRecordBO.getCode());
        Assertions.assertNotNull(LendStatus.SUCCESS.getMessage(), lendRecordBO.getMessage());
    }


    void mockLendRecordExist() {
        final LendRecordMapper lendRecordMapper = mock(LendRecordMapper.class);
        ReflectionTestUtils.setField(lendRecordRepository, "lendRecordMapper", lendRecordMapper);
        when(lendRecordMapper.findOne(any())).thenReturn(super.parseObject("lend/lend_record.json", LendRecord.class));
        when(lendRecordMapper.findAllByConditionHints(any(), any())).thenReturn(Lists.newArrayList(super.parseObject("lend/lend_record.json", LendRecord.class)));
    }


    void mockNormalLendConfig() {
        final ChannelApiConfigs mockChannelApiConfigs = mock(ChannelApiConfigs.class);
        ReflectionTestUtils.setField(channelConfigService, "configs", mockChannelApiConfigs);
        ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setLendConfig(super.parseObject("lend/credit_config.json", LendConfig.class));
        channelConfig.setBindCardConfig(super.parseObject("card/bind_card_config.json", BindCardConfig.class));
        channelConfig.setCreditConfig(super.parseObject("lend/credit_config.json", CreditConfig.class));
        Map<String, ChannelConfig> channelConfigMap = Maps.newHashMap();
        channelConfigMap.put("channel", channelConfig);
        when(mockChannelApiConfigs.getChannelConfig()).thenReturn(channelConfigMap);
    }

    void mockNormalUid() {
        final CreditApplyRepository creditApplyRepository = mock(CreditApplyRepository.class);
        ReflectionTestUtils.setField(userService, "creditApplyRepository", creditApplyRepository);
        when(creditApplyRepository.findByChannelAndRequestSerial(anyString(), anyString()))
                .thenReturn(super.parseObject("lend/credit_apply_record.json", CreditApplyRecord.class));
        final UserRepository userRepository = mock(UserRepository.class);
        ReflectionTestUtils.setField(userService, "userRepository", userRepository);
        when(userRepository.findByChannelAndCuid(any(), any())).thenReturn(new UserMapping().setUid(IdUtil.fastSimpleUUID()));
        when(userRepository.findByChannelAndUid(any(), any())).thenReturn(new UserMapping().setUid(IdUtil.fastSimpleUUID()));
    }

    void mockLendCheckPass() {
        final LendCheckService lendCheckService = mock(LendCheckService.class);
        ReflectionTestUtils.setField(lendPreCheckProcess, "lendCheckService", lendCheckService);
        when(lendCheckService.lendPreCheck(any())).thenReturn(super.parseObject("lend/lend_check_pass_result.json", LendCheckResultBO.class));
        when(lendCheckService.checkCouponId(anyString(), anyString(), anyString())).thenReturn(new LendCheckResultBO().setPassCheck(true));
    }

    void mockNormalLendRoute() {
        final LendEngineRouteFeignClient lendEngineRouteFeignClient = mock(LendEngineRouteFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendEngineRouteFeignClient", lendEngineRouteFeignClient);
        when(lendEngineRouteFeignClient.lendRoute(anyMap())).thenReturn(super.parseObject("lend/lend_route_success.json", LendRouteV3Resp.class));
    }

    void mockLendSyncCardDataSuccess() {
        final SyncCardAgreementNoService syncCardAgreementNoService = mock(SyncCardAgreementNoService.class);
        ReflectionTestUtils.setField(lendSyncCardDataProcess, "syncCardAgreementNoService", syncCardAgreementNoService);
        when(syncCardAgreementNoService.syncCardData(any())).thenReturn("mock_cardId");
    }

    void mockCardIdGetSuccess() {
        final QueryCardService queryCardService = mock(QueryCardService.class);
        ReflectionTestUtils.setField(lendSubmitProcess, "queryCardService", queryCardService);
        when(queryCardService.getCardByBankCardNo(anyString())).thenReturn(new CardBO().setCardId("mock_cardId"));
    }

    void mockNoNeedRebindCard() {
        final CheckBindCardService checkBindCardService = mock(CheckBindCardService.class);
        ReflectionTestUtils.setField(lendCardCheckProcess, "checkBindCardService", checkBindCardService);
        when(checkBindCardService.needReBindCard(any())).thenReturn(false);
    }

    void mockNeedRebindCard() {
        final CheckBindCardService checkBindCardService = mock(CheckBindCardService.class);
        ReflectionTestUtils.setField(lendCardCheckProcess, "checkBindCardService", checkBindCardService);
        when(checkBindCardService.needReBindCard(any())).thenReturn(true);
    }

    void mockThreadPoolTaskExecutor() {
        final ThreadPoolTaskExecutor threadPoolTaskExecutor = mock(ThreadPoolTaskExecutor.class);
        ReflectionTestUtils.setField(lendSubmitService, "lendApplySubmitExecutor", threadPoolTaskExecutor);
        doNothing().when(threadPoolTaskExecutor).execute(any());
    }

    void mockLendEngineInvokeSuccess(String lendQueryResult) {
        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        cn.caijiajia.lendengine.common.resp.LendSubmitResp lendSubmitResp = cn.caijiajia.lendengine.common.resp.LendSubmitResp.builder().build();
        lendSubmitResp.setRespCode(ResponseEnum.SUCCESS.getCode());
        lendSubmitResp.setRespMsg(ResponseEnum.SUCCESS.getMsg());
        when(lendFeignClient.submitLend(any())).thenReturn(lendSubmitResp);
        LendConfirmResp lendConfirmResp = LendConfirmResp.builder().build();
        lendConfirmResp.setRespCode(ResponseEnum.SUCCESS.getCode());
        lendConfirmResp.setRespMsg(ResponseEnum.SUCCESS.getMsg());
        lendConfirmResp.setOrderNo("mock_orderNo");
        when(lendFeignClient.confirmLend(any())).thenReturn(lendConfirmResp);

        when(lendFeignClient.getLendResultV2(any())).thenReturn(super.parseObject(lendQueryResult, GetLendResultV2Resp.class));
    }

    void mockGetLendResultSuccess() {
        final LendFeignClient lendFeignClient = mock(LendFeignClient.class);
        ReflectionTestUtils.setField(lendDelegator, "lendFeignClient", lendFeignClient);
        when(lendFeignClient.getLendResultV2(any())).thenReturn(super.parseObject("lend/lend_le_lend_success_result.json", GetLendResultV2Resp.class));
    }

    private void dealBindCardMock() {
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
        final cn.caijiajia.paymentengine.common.response.UnBindCardResp unBindCardResp = super.parseObject("card/base_card_bo.json", cn.caijiajia.paymentengine.common.response.UnBindCardResp.class);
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

    void mockChannelGwInvokeSuccess() {
        final TransmissionSendService transmissionSendService = mock(TransmissionSendService.class);
        ReflectionTestUtils.setField(hbChannelGwDelegator, "transmissionSendService", transmissionSendService);
        when(transmissionSendService.send(any())).thenReturn(super.parseObject("lend/channel_gw_resp_success.json", GateWayMessageResponse.class));
    }

    void mockRepayPlanNotice() {
        final RepayPlanService repayPlanService = mock(RepayPlanService.class);
        ReflectionTestUtils.setField(lendSubmitService, "repayPlanService", repayPlanService);
        BaseChannelGwResult baseChannelGwResult = new BaseChannelGwResult();
        baseChannelGwResult.setStatus(ChannelGwStatus.SUCCESS);
        baseChannelGwResult.setRetMsg("success");
        baseChannelGwResult.setRetCode("0000");
        when(repayPlanService.repayPlanNotice(any(), any())).thenReturn(baseChannelGwResult);
    }

    void mockStageOrder() {
        final LoanFeignClientProxy loanFeignClientProxy = mock(LoanFeignClientProxy.class);
        ReflectionTestUtils.setField(hbLoanDelegator, "loanFeignClientProxy", loanFeignClientProxy);
        when(loanFeignClientProxy.getOrdersInfo(any(), any(), any(), any(), any(), any()))
                .thenReturn(super.parseObject("repay/resp_loan_order_pass.json", StageOrdersResp.class));
    }

}

