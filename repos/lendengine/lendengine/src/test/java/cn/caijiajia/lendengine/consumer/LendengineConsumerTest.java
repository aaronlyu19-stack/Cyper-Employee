package cn.caijiajia.lendengine.consumer;

import cn.caijiajia.applycenter.common.resp.CutLineModeResp;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.config.CreditSparklingConfig;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.constant.FunSwitchCode;
import cn.caijiajia.lendengine.lendapply.ILendApplyCommitService;
import cn.caijiajia.lendengine.lendapply.service.applycenter.ApplyCenterProxyClient;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.impl.event.handler.RetryEventDcpMsgHandler;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.job.EventHandleJob;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendfaillog.ILendFailLogService;
import cn.caijiajia.lendengine.service.lendfaillog.LendFailLog;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.lendengine.service.orderpayoff.OrderPayOff;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.service.route.ICreditSparklingService;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LendengineConsumerTest {

    @Mock
    private Configs mockConfigs;
    @Mock
    private ILendFailLogService mockLendFailLogService;
    @Mock
    private ILendRecordService mockLendRecordService;
    @Mock
    private EventHandleJob mockEventHandleJob;
    @Mock
    private IEventService mockEventService;
    @Mock
    private ILendApplyService mockILendApplyService;
    @Mock
    private ConfigFunctions mockConfigFunctions;
    @Mock
    private LendFunctionService mockLendFunctionService;
    @Mock
    private ILendApplyCommitService mockLendApplyCommitService;
    @Mock
    private RetryEventDcpMsgHandler mockRetryEventDcpMsgHandler;
    @Mock
    private IOrderPayOffService mockOrderPayOffService;
    @Mock
    private ICreditSparklingService mockCreditSparklingService;
    @Mock
    private MagicQueryApiService mockMagicQueryApiService;
    @Mock
    private LESwitchConfig mockSwitchConfig;
    @Mock
    private ApplyCenterProxyClient mockApplyCenterProxyClient;
    @Mock
    private PreLoanManageService mockPreLoanManageService;

    @InjectMocks
    private LendengineConsumer lendengineConsumerUnderTest;

    @Test
    void testReceiveLoanAuditResult() {
        // Setup
        final LoanAuditMsg loanAuditMsg = LoanAuditMsg.builder()
                .orderNo("orderNo")
                .extInfo("extInfo")
                .requestChannel("requestChannel")
                .extendResult(new HashMap<>())
                .build();

        // Configure ILendRecordService.getByOrderNo(...).
        final LendRecord lendRecord = new LendRecord();
        lendRecord.setId(0);
        lendRecord.setUid("uid");
        lendRecord.setAssetBank("assetBank");
        lendRecord.setLendStatus(LendStatus.init);
        lendRecord.setLendSnapshot("lendSnapshot");
        when(mockLendRecordService.getByOrderNo("orderNo")).thenReturn(lendRecord);

        // Run the test
        lendengineConsumerUnderTest.receiveLoanAuditResult(loanAuditMsg);

        // Verify the results
        verify(mockLendApplyCommitService).receiveLoanAuditResultProceed(LoanAuditMsg.builder()
                .orderNo("orderNo")
                .extInfo("extInfo")
                .requestChannel("requestChannel")
                .extendResult(new HashMap<>())
                .build());
    }

    @Test
    void testReceiveRiskBizCodeAuditResult() {
        // Setup
        final RiskBizCoreAuditResultMsg riskBizCoreAuditResultMsg = RiskBizCoreAuditResultMsg.builder()
                .bizSerialNo("bizSerialNo")
                .build();

        // Configure ILendApplyService.getByOrderNo(...).
        final LendApply lendApply = LendApply.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .orderNo("orderNo")
                .applyStatus(LendApplyStatus.init)
                .cutLineMode("cutLineMode")
                .build();
        when(mockILendApplyService.getByOrderNo("bizSerialNo", false)).thenReturn(lendApply);

        // Run the test
        lendengineConsumerUnderTest.receiveRiskBizCodeAuditResult(riskBizCoreAuditResultMsg);

        // Verify the results
        verify(mockLendApplyCommitService).resumeRunHeavyBizFlow("bizSerial");
    }

    @Test
    void testReceiveRiskBizCodeAuditResult_ILendApplyServiceReturnsNull() {
        // Setup
        final RiskBizCoreAuditResultMsg riskBizCoreAuditResultMsg = RiskBizCoreAuditResultMsg.builder()
                .bizSerialNo("bizSerialNo")
                .build();
        when(mockILendApplyService.getByOrderNo("bizSerialNo", false)).thenReturn(null);

        // Run the test
        lendengineConsumerUnderTest.receiveRiskBizCodeAuditResult(riskBizCoreAuditResultMsg);

        // Verify the results
    }

    @Test
    void testReceiveLendFailReason() {
        // Setup
        final LendFailReasonMsg lendFailReasonMsg = LendFailReasonMsg.builder()
                .uid("uid")
                .bank("assetBank")
                .stageOrderNo("stageOrderNo")
                .failReason("failReason")
                .assetId("assetId")
                .build();
        when(mockConfigs.getMappingBank()).thenReturn(new HashMap<>());
        when(mockLendFailLogService.isRepetitionLendFailLog(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build())).thenReturn(false);

        // Configure ILendApplyService.getByOrderNo(...).
        final LendApply lendApply = LendApply.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .orderNo("orderNo")
                .applyStatus(LendApplyStatus.init)
                .cutLineMode("cutLineMode")
                .build();
        when(mockILendApplyService.getByOrderNo("stageOrderNo", false)).thenReturn(lendApply);

        // Run the test
        lendengineConsumerUnderTest.receiveLendFailReason(lendFailReasonMsg);

        // Verify the results
        verify(mockLendFailLogService).save(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build());
        verify(mockLendApplyCommitService).resumeRunHeavyBizFlow("bizSerial");
    }

    @Test
    void testReceiveLendFailReason_ILendFailLogServiceIsRepetitionLendFailLogReturnsTrue() {
        // Setup
        final LendFailReasonMsg lendFailReasonMsg = LendFailReasonMsg.builder()
                .uid("uid")
                .bank("assetBank")
                .stageOrderNo("stageOrderNo")
                .failReason("failReason")
                .assetId("assetId")
                .build();
        when(mockConfigs.getMappingBank()).thenReturn(new HashMap<>());
        when(mockLendFailLogService.isRepetitionLendFailLog(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build())).thenReturn(true);

        // Run the test
        lendengineConsumerUnderTest.receiveLendFailReason(lendFailReasonMsg);

        // Verify the results
    }

    @Test
    void testReceiveLendFailReason_ILendFailLogServiceIsRepetitionLendFailLogThrowsCjjServerException() {
        // Setup
        final LendFailReasonMsg lendFailReasonMsg = LendFailReasonMsg.builder()
                .uid("uid")
                .bank("assetBank")
                .stageOrderNo("stageOrderNo")
                .failReason("failReason")
                .assetId("assetId")
                .build();
        when(mockConfigs.getMappingBank()).thenReturn(new HashMap<>());
        when(mockLendFailLogService.isRepetitionLendFailLog(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build())).thenThrow(CjjServerException.class);

        // Run the test
        assertThatThrownBy(() -> lendengineConsumerUnderTest.receiveLendFailReason(lendFailReasonMsg))
                .isInstanceOf(Exception.class);
    }

    @Test
    void testReceiveLendFailReason_ILendFailLogServiceSaveThrowsCjjServerException() {
        // Setup
        final LendFailReasonMsg lendFailReasonMsg = LendFailReasonMsg.builder()
                .uid("uid")
                .bank("assetBank")
                .stageOrderNo("stageOrderNo")
                .failReason("failReason")
                .assetId("assetId")
                .build();
        when(mockConfigs.getMappingBank()).thenReturn(new HashMap<>());
        when(mockLendFailLogService.isRepetitionLendFailLog(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build())).thenReturn(false);
        doThrow(CjjServerException.class).when(mockLendFailLogService).save(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build());

        // Run the test
        assertThatThrownBy(() -> lendengineConsumerUnderTest.receiveLendFailReason(lendFailReasonMsg))
                .isInstanceOf(Exception.class);
    }

    @Test
    void testReceiveLendFailReason_ILendApplyServiceReturnsNull() {
        // Setup
        final LendFailReasonMsg lendFailReasonMsg = LendFailReasonMsg.builder()
                .uid("uid")
                .bank("assetBank")
                .stageOrderNo("stageOrderNo")
                .failReason("failReason")
                .assetId("assetId")
                .build();
        when(mockConfigs.getMappingBank()).thenReturn(new HashMap<>());
        when(mockLendFailLogService.isRepetitionLendFailLog(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build())).thenReturn(false);
        when(mockILendApplyService.getByOrderNo("stageOrderNo", false)).thenReturn(null);

        // Run the test
        lendengineConsumerUnderTest.receiveLendFailReason(lendFailReasonMsg);

        // Verify the results
        verify(mockLendFailLogService).save(LendFailLog.builder()
                .uid("uid")
                .orderNo("orderNo")
                .assetBank("assetBank")
                .assetProductId("assetProductId")
                .failedReason("failedReason")
                .content("content")
                .build());
    }

    @Test
    void testReceiveEventDeal() throws Exception {
        // Setup
        // Configure IEventService.queryEventsByEventIds(...).
        final List<Event> events = Arrays.asList(new Event("eventType", new HashMap<>(), "bizSerial"));
        when(mockEventService.queryEventsByEventIds(Arrays.asList(0L))).thenReturn(events);

        // Run the test
        lendengineConsumerUnderTest.receiveEventDeal(Arrays.asList(0L));

        // Verify the results
        verify(mockEventHandleJob).dealEvent(Arrays.asList(new Event("eventType", new HashMap<>(), "bizSerial")));
    }

    @Test
    void testReceiveEventDeal_IEventServiceReturnsNoItems() throws Exception {
        // Setup
        when(mockEventService.queryEventsByEventIds(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        lendengineConsumerUnderTest.receiveEventDeal(Arrays.asList(0L));

        // Verify the results
    }

    @Test
    void testReceiveEventDeal_EventHandleJobThrowsInterruptedException() throws Exception {
        // Setup
        // Configure IEventService.queryEventsByEventIds(...).
        final List<Event> events = Arrays.asList(new Event("eventType", new HashMap<>(), "bizSerial"));
        when(mockEventService.queryEventsByEventIds(Arrays.asList(0L))).thenReturn(events);

        doThrow(InterruptedException.class).when(mockEventHandleJob).dealEvent(
                Arrays.asList(new Event("eventType", new HashMap<>(), "bizSerial")));

        // Run the test
        assertThatThrownBy(() -> lendengineConsumerUnderTest.receiveEventDeal(Arrays.asList(0L)))
                .isInstanceOf(InterruptedException.class);
    }

    @Test
    void testReceiveDockingNotifyResult() {
        // Setup
        final JSONObject message = new JSONObject(0, false);

        // Configure ILendRecordService.getByBizSerial(...).
        final LendRecord lendRecord = new LendRecord();
        lendRecord.setId(0);
        lendRecord.setUid("uid");
        lendRecord.setAssetBank("assetBank");
        lendRecord.setLendStatus(LendStatus.init);
        lendRecord.setLendSnapshot("lendSnapshot");
        when(mockLendRecordService.getByBizSerial("bizSerial", true)).thenReturn(lendRecord);

        when(mockConfigFunctions.isSwitchOn(FunSwitchCode.RECEIVE_DOCKING_LEND_MSG_SWITCH, "assetBank"))
                .thenReturn(false);

        // Run the test
        lendengineConsumerUnderTest.receiveDockingNotifyResult(message);

        // Verify the results
        verify(mockLendApplyCommitService).receiveDockingNotifyResultProceed("lendRecordBizSerial",
                new JSONObject(0, false), new HashMap<>());
    }

    @Test
    void testReceiveDockingNotifyResult_ILendRecordServiceReturnsNull() {
        // Setup
        final JSONObject message = new JSONObject(0, false);
        when(mockLendRecordService.getByBizSerial("bizSerial", true)).thenReturn(null);

        // Run the test
        lendengineConsumerUnderTest.receiveDockingNotifyResult(message);

        // Verify the results
    }

    @Test
    void testReceiveDockingNotifyResult_ConfigFunctionsReturnsTrue() {
        // Setup
        final JSONObject message = new JSONObject(0, false);

        // Configure ILendRecordService.getByBizSerial(...).
        final LendRecord lendRecord = new LendRecord();
        lendRecord.setId(0);
        lendRecord.setUid("uid");
        lendRecord.setAssetBank("assetBank");
        lendRecord.setLendStatus(LendStatus.init);
        lendRecord.setLendSnapshot("lendSnapshot");
        when(mockLendRecordService.getByBizSerial("bizSerial", true)).thenReturn(lendRecord);

        when(mockConfigFunctions.isSwitchOn(FunSwitchCode.RECEIVE_DOCKING_LEND_MSG_SWITCH, "assetBank"))
                .thenReturn(true);

        // Run the test
        lendengineConsumerUnderTest.receiveDockingNotifyResult(message);

        // Verify the results
        verify(mockLendApplyCommitService).receiveDockingNotifyResultProceed("lendRecordBizSerial",
                new JSONObject(0, false), new HashMap<>());
    }

    @Test
    void testReceiveLightAssetPayoffMsg() {
        // Setup
        final JSONObject message = new JSONObject(0, false);

        // Configure ILendApplyService.getByOrderNo(...).
        final LendApply lendApply = LendApply.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .orderNo("orderNo")
                .applyStatus(LendApplyStatus.init)
                .cutLineMode("cutLineMode")
                .build();
        when(mockILendApplyService.getByOrderNo("orderNo", false)).thenReturn(lendApply);

        // Run the test
        lendengineConsumerUnderTest.receiveLightAssetPayoffMsg(message);

        // Verify the results
        // Confirm IOrderPayOffService.saveNoError(...).
        final OrderPayOff orderPayOff = new OrderPayOff();
        orderPayOff.setUid("uid");
        orderPayOff.setOrderNo("orderNo");
        orderPayOff.setCreateBy("结清消息");
        orderPayOff.setUpdateBy("结清消息");
        orderPayOff.setOrderStatus(LendApplyStatus.init);
        verify(mockOrderPayOffService).saveNoError(orderPayOff);
    }

    @Test
    void testReceiveLightAssetPayoffMsg_ILendApplyServiceReturnsNull() {
        // Setup
        final JSONObject message = new JSONObject(0, false);
        when(mockILendApplyService.getByOrderNo("orderNo", false)).thenReturn(null);

        // Run the test
        lendengineConsumerUnderTest.receiveLightAssetPayoffMsg(message);

        // Verify the results
    }

    @Test
    void testReceiveBxOrderNotifyResult() {
        // Setup
        final JSONObject message = new JSONObject(0, false);

        // Run the test
        lendengineConsumerUnderTest.receiveBxOrderNotifyResult(message);

        // Verify the results
        verify(mockLendFunctionService).updateBxOrderEventStatus("orderNo", "orderStatus", "bizSerial");
    }

    @Test
    void testReceiveClientBootingMsg() {
        // Setup
        final JSONObject message = new JSONObject(0, false);
        when(mockSwitchConfig.getLendCutLineSwitch()).thenReturn(false);

        // Configure Configs.getCreditSparklingConfig(...).
        final CreditSparklingConfig creditSparklingConfig = new CreditSparklingConfig();
        creditSparklingConfig.setDefaultResult(new HashMap<>());
        creditSparklingConfig.setCacheSeconds(0);
        creditSparklingConfig.setFuseEnabled(false);
        creditSparklingConfig.setConnectTimeout(0);
        creditSparklingConfig.setHlmMagicKey("hlmMagicKey");
        when(mockConfigs.getCreditSparklingConfig()).thenReturn(creditSparklingConfig);

        // Configure MagicQueryApiService.getValuesV2(...).
        final CommonResponseV2 commonResponseV2 = new CommonResponseV2(0, "message", new HashMap<>());
        when(mockMagicQueryApiService.getValuesV2("identifier", Arrays.asList("value"), new HashMap<>()))
                .thenReturn(commonResponseV2);

        // Configure ApplyCenterProxyClient.cutLineModeRouterRoute(...).
        final CutLineModeResp cutLineModeResp = new CutLineModeResp();
        cutLineModeResp.setUid("uid");
        cutLineModeResp.setChannel("channel");
        cutLineModeResp.setSubChannel("subChannel");
        cutLineModeResp.setCutLineMode("cutLineMode");
        cutLineModeResp.setBankCode("bankCode");
        when(mockApplyCenterProxyClient.cutLineModeRouterRoute("uid")).thenReturn(cutLineModeResp);

        // Run the test
        lendengineConsumerUnderTest.receiveClientBootingMsg(message);

        // Verify the results
        verify(mockCreditSparklingService).getCreditSparklingResult("uid", true, "channel", false);
    }

    @Test
    void testReceiveContractSignResult() {
        // Setup
        final ContractCreatedRespV2 contractCreateMsg = new ContractCreatedRespV2();
        contractCreateMsg.setReqSerial("bizSerial");
        contractCreateMsg.setUid("uid");
        contractCreateMsg.setScenePeriods(Arrays.asList("value"));
        final ContractCreatedRespV2.SnapshotResp snapshotResp = new ContractCreatedRespV2.SnapshotResp();
        snapshotResp.setBizSerial("bizSerial");
        contractCreateMsg.setSnapshotRespList(Arrays.asList(snapshotResp));

        // Configure Configs.getFunGraySwitchNew(...).
        final FunSwitchSmartGrayConfig funSwitchSmartGrayConfig = new FunSwitchSmartGrayConfig(new HashMap<>());
        when(mockConfigs.getFunGraySwitchNew()).thenReturn(funSwitchSmartGrayConfig);

        // Configure ILendApplyService.getByBizSerial(...).
        final LendApply lendApply = LendApply.builder()
                .uid("uid")
                .bizSerial("bizSerial")
                .orderNo("orderNo")
                .applyStatus(LendApplyStatus.init)
                .cutLineMode("cutLineMode")
                .build();
        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(lendApply);

        // Run the test
        lendengineConsumerUnderTest.receiveContractSignResult(contractCreateMsg);

        // Verify the results
        verify(mockLendApplyCommitService).resumeRunHeavyBizFlow("bizSerial");
    }

    @Test
    void testReceiveContractSignResult_ILendApplyServiceReturnsNull() {
        // Setup
        final ContractCreatedRespV2 contractCreateMsg = new ContractCreatedRespV2();
        contractCreateMsg.setReqSerial("bizSerial");
        contractCreateMsg.setUid("uid");
        contractCreateMsg.setScenePeriods(Arrays.asList("value"));
        final ContractCreatedRespV2.SnapshotResp snapshotResp = new ContractCreatedRespV2.SnapshotResp();
        snapshotResp.setBizSerial("bizSerial");
        contractCreateMsg.setSnapshotRespList(Arrays.asList(snapshotResp));

        // Configure Configs.getFunGraySwitchNew(...).
        final FunSwitchSmartGrayConfig funSwitchSmartGrayConfig = new FunSwitchSmartGrayConfig(new HashMap<>());
        when(mockConfigs.getFunGraySwitchNew()).thenReturn(funSwitchSmartGrayConfig);

        when(mockILendApplyService.getByBizSerial("bizSerial", false)).thenReturn(null);

        // Run the test
        lendengineConsumerUnderTest.receiveContractSignResult(contractCreateMsg);

        // Verify the results
    }

    @Test
    void testDealWithAuditResult() {
        // Setup
        // Run the test
        lendengineConsumerUnderTest.dealWithAuditResult("message");

        // Verify the results
        verify(mockPreLoanManageService).preLoanConsumerManage("uid", "result");
    }
}
