package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.ServiceFuseResultType;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.ServiceFuseInfo;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;


@Slf4j
public class CusStrategyV3ServiceTest {

    @Mock
    private LendRouteV3FunctionService mockFunctionService;
    @Mock
    private CustomerStrategyV4Service mockCustomerStrategyV4Service;
    @Mock
    private CreditAccountFeignClient mockCreditAccountFeignClient;
    @Mock
    private ConfigFunctions mockConfigFunctions;

    @InjectMocks
    private CusStrategyV3Service cusStrategyV3ServiceUnderTest;

    @BeforeEach
    void setUp() {
        cusStrategyV3ServiceUnderTest.functionService = mockFunctionService;
    }

    @Test
    void testGetBizNodeName() {
        assertThat(cusStrategyV3ServiceUnderTest.getBizNodeName()).isEqualTo("客群策略节点");
    }

    @Test
    void testDoProcessAction() {
        // Setup
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setRiskAvailableAcl(0);
        getLimitResp.setVisibleAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = List.of(getLimitResp);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        // Configure CustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(...).
        final CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(CommonResp.builder()
                .code(0)
                .data("data")
                .build());
        final ServiceFuseInfo serviceFuseInfo = new ServiceFuseInfo();
        serviceFuseInfo.setResultType(ServiceFuseResultType.NORMAL);
        serviceFuseInfo.setResultDesc("resultDesc");
        customerStrategyV4RpcResp.setServiceFuseInfo(serviceFuseInfo);
        final CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setBizSerial("bizSerial");
        req.setUid("uid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setAvailableLimitSupplier(0);
        req.setLendType(LendTypeCode.LOAN);
        req.setBizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)));
        when(mockCustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(req))
                .thenReturn(customerStrategyV4RpcResp);


        when(mockCustomerStrategyV4Service.checkMinLendLimit(0, 0)).thenReturn(false);
        when(mockCustomerStrategyV4Service.validateLendingOrder("uid")).thenReturn(false);

        // Run the test
        final ProcessResult result = cusStrategyV3ServiceUnderTest.doProcessAction(null, context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testDoProcessAction_CreditAccountFeignClientReturnsNoItems() {
        // Setup
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();
        final ProcessResult expectedResult = ProcessResult.builder().processExecStatus(BizFlowStatus.INIT).message("message").isSaveProcessInfo(false).build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(Collections.emptyList());

        // Configure CustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(...).
        final CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(CommonResp.builder()
                .code(0)
                .data("data")
                .build());
        final ServiceFuseInfo serviceFuseInfo = new ServiceFuseInfo();
        serviceFuseInfo.setResultType(ServiceFuseResultType.NORMAL);
        serviceFuseInfo.setResultDesc("resultDesc");
        customerStrategyV4RpcResp.setServiceFuseInfo(serviceFuseInfo);
        final CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setBizSerial("bizSerial");
        req.setUid("uid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setAvailableLimitSupplier(0);
        req.setLendType(LendTypeCode.LOAN);
        req.setBizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)));
        when(mockCustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(req))
                .thenReturn(customerStrategyV4RpcResp);

        when(mockCustomerStrategyV4Service.checkMinLendLimit(0, 0)).thenReturn(false);
        when(mockCustomerStrategyV4Service.validateLendingOrder("uid")).thenReturn(false);

        // Run the test
        final ProcessResult result = cusStrategyV3ServiceUnderTest.doProcessAction(null, context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testGetCustomerStrategy() {
        // Setup
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setRiskAvailableAcl(0);
        getLimitResp.setVisibleAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = List.of(getLimitResp);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        // Configure CustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(...).
        final CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(CommonResp.builder()
                .code(0)
                .data("data")
                .build());
        final ServiceFuseInfo serviceFuseInfo = new ServiceFuseInfo();
        serviceFuseInfo.setResultType(ServiceFuseResultType.NORMAL);
        serviceFuseInfo.setResultDesc("resultDesc");
        customerStrategyV4RpcResp.setServiceFuseInfo(serviceFuseInfo);
        final CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setBizSerial("bizSerial");
        req.setUid("uid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setAvailableLimitSupplier(0);
        req.setLendType(LendTypeCode.LOAN);
        req.setBizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)));
        when(mockCustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(req))
                .thenReturn(customerStrategyV4RpcResp);

        when(mockCustomerStrategyV4Service.checkMinLendLimit(0, 0)).thenReturn(false);
        when(mockCustomerStrategyV4Service.validateLendingOrder("uid")).thenReturn(false);

        // Run the test
        cusStrategyV3ServiceUnderTest.getCustomerStrategy(context);

        // Verify the results
    }

    @Test
    void testGetCustomerStrategy_CreditAccountFeignClientReturnsNoItems() {
        // Setup
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(Collections.emptyList());

        // Configure CustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(...).
        final CustomerStrategyV4RpcResp customerStrategyV4RpcResp = new CustomerStrategyV4RpcResp();
        customerStrategyV4RpcResp.setCommonResp(CommonResp.builder()
                .code(0)
                .data("data")
                .build());
        final ServiceFuseInfo serviceFuseInfo = new ServiceFuseInfo();
        serviceFuseInfo.setResultType(ServiceFuseResultType.NORMAL);
        serviceFuseInfo.setResultDesc("resultDesc");
        customerStrategyV4RpcResp.setServiceFuseInfo(serviceFuseInfo);
        final CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setBizSerial("bizSerial");
        req.setUid("uid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setAvailableLimitSupplier(0);
        req.setLendType(LendTypeCode.LOAN);
        req.setBizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)));
        when(mockCustomerStrategyV4Service.doFetchCustomerStrategyV2ForLendRoute(req))
                .thenReturn(customerStrategyV4RpcResp);

        when(mockCustomerStrategyV4Service.checkMinLendLimit(0, 0)).thenReturn(false);
        when(mockCustomerStrategyV4Service.validateLendingOrder("uid")).thenReturn(false);

        // Run the test
        cusStrategyV3ServiceUnderTest.getCustomerStrategy(context);

        // Verify the results
    }

    @Test
    void testQueryLimitResult() {
        // Setup
        final LendRouteV3Bo lendRouteV3Bo = LendRouteV3Bo.builder()
                .uid("uid")
                .bizType("bizType")
                .bizSerial("bizSerial")
                .lendType("lendType")
                .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                .customerLimitSupport(false)
                .availableMaxLimit(0)
                .customerAvailableLimit(0)
                .traceSerial("traceSerial")
                .build();
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setRiskAvailableAcl(0);
        getLimitResp.setVisibleAvailableAcl(0);
        final List<GetLimitResp> expectedResult = List.of(getLimitResp);

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitResp getLimitResp1 = new GetLimitResp();
        getLimitResp1.setUid("uid");
        getLimitResp1.setBusinessType("businessType");
        getLimitResp1.setBusinessTypeName("businessTypeName");
        getLimitResp1.setRiskAvailableAcl(0);
        getLimitResp1.setVisibleAvailableAcl(0);
        final List<GetLimitResp> getLimitResps = List.of(getLimitResp1);
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(getLimitResps);

        // Run the test
        final List<GetLimitResp> result = cusStrategyV3ServiceUnderTest.queryLimitResult(lendRouteV3Bo, context);

        // Verify the results
        assertThat(result).isEqualTo(expectedResult);
    }

    @Test
    void testQueryLimitResult_CreditAccountFeignClientReturnsNoItems() {
        // Setup
        final LendRouteV3Bo lendRouteV3Bo = LendRouteV3Bo.builder()
                .uid("uid")
                .bizType("bizType")
                .bizSerial("bizSerial")
                .lendType("lendType")
                .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                .customerLimitSupport(false)
                .availableMaxLimit(0)
                .customerAvailableLimit(0)
                .traceSerial("traceSerial")
                .build();
        final LendRouteContextV3 context = LendRouteContextV3.builder()
                .lendRouteBoV3(LendRouteV3Bo.builder()
                        .uid("uid")
                        .bizType("bizType")
                        .bizSerial("bizSerial")
                        .lendType("lendType")
                        .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                        .customerLimitSupport(false)
                        .availableMaxLimit(0)
                        .customerAvailableLimit(0)
                        .traceSerial("traceSerial")
                        .build())
                .lendRouteV3Resp(LendRouteV3Resp.builder()
                        .minLend(0)
                        .stageList(Collections.singletonList(StageBoV3.builder().build()))
                        .repayTypList(Collections.singletonList(RepayTypeBoV3.builder().build()))
                        .build())
                .customerStrategyV3Bo(new CustomerStrategyBoV3())
                .invokeSeq(new LinkedHashMap<>())
                .build();

        // Configure CreditAccountFeignClient.listLimitsV1(...).
        final GetLimitReq getLimitReq = new GetLimitReq();
        getLimitReq.setUid("uid");
        getLimitReq.setAccountNo("accountNo");
        getLimitReq.setBusinessTypes(List.of("value"));
        getLimitReq.setRequireMarketLimit(false);
        getLimitReq.setRequireBlockCode(false);
        when(mockCreditAccountFeignClient.listLimitsV1(getLimitReq)).thenReturn(Collections.emptyList());

        // Run the test
        final List<GetLimitResp> result = cusStrategyV3ServiceUnderTest.queryLimitResult(lendRouteV3Bo, context);

        // Verify the results
        assertThat(result).isEqualTo(Collections.emptyList());
    }

    @Test
    void testQueryAvailableLimit() {
        // Setup
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setRiskAvailableAcl(0);
        getLimitResp.setVisibleAvailableAcl(0);
        final List<GetLimitResp> limitRespList = List.of(getLimitResp);
        final LendRouteV3Bo lendRouteV3Bo = LendRouteV3Bo.builder()
                .uid("uid")
                .bizType("bizType")
                .bizSerial("bizSerial")
                .lendType("lendType")
                .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                .customerLimitSupport(false)
                .availableMaxLimit(0)
                .customerAvailableLimit(0)
                .traceSerial("traceSerial")
                .build();

        // Run the test
        final Integer result = cusStrategyV3ServiceUnderTest.queryAvailableLimit(limitRespList, lendRouteV3Bo);

        // Verify the results
        assertThat(result).isEqualTo(0);
    }

    @Test
    void testSetLendRouteV3BoAvailableLimit() {
        // Setup
        final GetLimitResp getLimitResp = new GetLimitResp();
        getLimitResp.setUid("uid");
        getLimitResp.setBusinessType("businessType");
        getLimitResp.setBusinessTypeName("businessTypeName");
        getLimitResp.setRiskAvailableAcl(0);
        getLimitResp.setVisibleAvailableAcl(0);
        final List<GetLimitResp> limitRespList = List.of(getLimitResp);
        final LendRouteV3Bo lendRouteV3Bo = LendRouteV3Bo.builder()
                .uid("uid")
                .bizType("bizType")
                .bizSerial("bizSerial")
                .lendType("lendType")
                .bizTypeTagCodeSet(new HashSet<>(List.of(BizTypeTagCode.REPAY_ANY)))
                .customerLimitSupport(false)
                .availableMaxLimit(0)
                .customerAvailableLimit(0)
                .traceSerial("traceSerial")
                .build();

        // Run the test
        cusStrategyV3ServiceUnderTest.setLendRouteV3BoAvailableLimit(limitRespList, lendRouteV3Bo);

        // Verify the results
    }
}
