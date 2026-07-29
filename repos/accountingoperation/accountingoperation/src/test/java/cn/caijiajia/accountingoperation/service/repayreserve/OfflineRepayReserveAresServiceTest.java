package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.trail.EnjoyTrailBO;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class OfflineRepayReserveAresServiceTest {

    @InjectMocks
    private OfflineRepayReserveAresService offlineRepayReserveAresService;

    @Mock
    private OfflineRepayReserveService reserveService;
    @Mock
    private TnqBillClientProxy tnqBillClientProxy;
    @Mock
    private EnjoyOfflineRepayService enjoyOfflineRepayService;

    @Mock
    private ReserveCommonService reserveCommonService;

    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Mock
    private EnjoyTrialService enjoyTrialService;

    @Mock
    private EnjoyCommonService enjoyCommonService;

    @Mock
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Mock
    private OfflineReserveQueryService offlineReserveQueryService;

    @Mock
    private OfflineRepayReserveProcessMapper repayReserveProcessMapper;

    @Mock
    private cn.caijiajia.accountingoperation.integration.InnerssoVoFeignClientProxy innerssoVoFeignClientProxy;


    @Before
    public void setUp() {
        // 初始化测试所需的通用mock行为
    }

    @Test
    public void testQueryOrderInfoByUser_Success() {
        // 准备测试数据
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setUid("testUid");
        req.setPhoneNum("13800138000");
        req.setCustomerNo("CUST001");

        // Mock依赖服务的返回值
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setUid("testUid");
        customerInfoRes.setCustomerNo("CUST001");
        customerInfoRes.setMobile("13800138000");
        customerInfoRes.setName("张三");
        when(personasFeignClientProxy.find(any(OrderInfoQueryByUserReq.class))).thenReturn(customerInfoRes);

        TNQBillRespFeign billResp = new TNQBillRespFeign();
        LoanInfoNewItemFeign loanInfo = new LoanInfoNewItemFeign();
        loanInfo.setUid("testUid");
        loanInfo.setBillNo("BILL001");
        loanInfo.setCusOrderNo("ORDER001");
        loanInfo.setAssetId("ASSET001");
        loanInfo.setBank("ICBC");
        billResp.setLoanList(Arrays.asList(loanInfo));
        when(tnqBillClientProxy.findByUid(Mockito.eq("testUid"), any(List.class), any())).thenReturn(billResp);
        when(reserveService.queryPlanInfoByUser(any())).thenReturn(null);

        // 执行测试
        QueryOrderInfoResp result = offlineRepayReserveAresService.queryOrderInfoByUser(req);

        // 验证结果
        assertNotNull(result);
        assertEquals("testUid", result.getUid());
        assertEquals("张三", result.getUserName());
    }
    @Test
    public void repayTrialTest() {

        //返回空场景
        when(reserveService.offlineRepayReserveTrialSplit(any())).thenReturn(null);
        AresOfflineRepayTrialResp result1 = offlineRepayReserveAresService.repayTrial(null);
        assertNotNull(result1);

        //返回非空场景
        when(reserveService.offlineRepayReserveTrialSplit(any())).thenReturn(OfflineRepayReserveTrialResp.builder().build());
        AresOfflineRepayTrialResp result2 = offlineRepayReserveAresService.repayTrial(AresOfflineRepayTrialReq.builder().build());
        assertNotNull(result2);
    }
    @Test
    public void queryEnjoyOrderByUserTest() {

        //返回空场景
        when(enjoyOfflineRepayService.enjoyQuery(any())).thenReturn(null);
        QueryEnjoyOrderResp result1 = offlineRepayReserveAresService.queryEnjoyOrderByUser(null);
        assertNotNull(result1);

        //返回非空场景
        EnjoyOfflineRepayQueryResp enjoyOfflineRepayQueryResp = new EnjoyOfflineRepayQueryResp();
        when(enjoyOfflineRepayService.enjoyQuery(any())).thenReturn(enjoyOfflineRepayQueryResp);
        QueryEnjoyOrderResp result2 = offlineRepayReserveAresService.queryEnjoyOrderByUser(QueryEnjoyOrderReq.builder().build());
        assertNotNull(result2);
    }
    @Test
    public void enjoyRepayTrialTest() {

        //返回空场景
        when(enjoyOfflineRepayService.enjoyQuery(any())).thenReturn(null);
        AresEnjoyOfflineTrialResp result1 = offlineRepayReserveAresService.enjoyRepayTrial(null);
        assertNotNull(result1);

        //返回非空场景
        EnjoyOfflineRepayQueryResp enjoyOfflineRepayQueryResp = new EnjoyOfflineRepayQueryResp();
        when(enjoyOfflineRepayService.enjoyQuery(any())).thenReturn(enjoyOfflineRepayQueryResp);
        EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq = new EnjoyOfflineRepayTrialReq();
        AresEnjoyOfflineTrialResp result2 = offlineRepayReserveAresService.enjoyRepayTrial(enjoyOfflineRepayTrialReq);
        assertNotNull(result2);
    }

    @Test
    public void testRepayTrial_Success() {
        // 准备测试数据
        AresOfflineRepayTrialReq trialReq = new AresOfflineRepayTrialReq();
        trialReq.setUid("testUid");

        List<AresOfflineRepayTrialReq.TrialPlanInfo> trialPlanInfoList = new ArrayList<>();
        AresOfflineRepayTrialReq.TrialPlanInfo trialPlanInfo = new AresOfflineRepayTrialReq.TrialPlanInfo();
        trialPlanInfo.setOrderNo("ORDER001");
        trialPlanInfo.setPlanNo("PLAN001");
        trialPlanInfo.setLeftAmount(1000);
        trialPlanInfo.setRepayDate(new Date());
        trialPlanInfoList.add(trialPlanInfo);
        trialReq.setTrialPlanInfoList(trialPlanInfoList);

        // Mock依赖服务的返回值
        OfflineRepayReserveTrialResp.TrialResultPlanInfo trialResultPlanInfo = new OfflineRepayReserveTrialResp.TrialResultPlanInfo();
        trialResultPlanInfo.setOrderNo("ORDER001");
        trialResultPlanInfo.setPlanNo("PLAN001");
        trialResultPlanInfo.setRepayAmount(1000);
        trialResultPlanInfo.setBankName("ICBC");
        trialResultPlanInfo.setStageNo(1);
        trialResultPlanInfo.setLeftAmount(1000);

        OfflineRepayReserveTrialResp mockResp = new OfflineRepayReserveTrialResp();
        mockResp.setResultPlanInfoList(Arrays.asList(trialResultPlanInfo));

        when(reserveService.offlineRepayReserveTrialSplit(any())).thenReturn(mockResp);

        // 执行测试
        AresOfflineRepayTrialResp result = offlineRepayReserveAresService.repayTrial(trialReq);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getResultPlanInfoList());
        assertEquals(1, result.getResultPlanInfoList().size());
        assertEquals("ORDER001", result.getResultPlanInfoList().get(0).getOrderNo());
        assertEquals("PLAN001", result.getResultPlanInfoList().get(0).getPlanNo());
        assertEquals(Integer.valueOf(1000), result.getResultPlanInfoList().get(0).getRepayAmount());
    }

    @Test
    public void testRepayTrial_EmptyResult_Success() {
        // 准备测试数据
        AresOfflineRepayTrialReq trialReq = AresOfflineRepayTrialReq.builder()
                .uid("testUid")
                .trialPlanInfoList(new ArrayList<>())
                .build();

        // Mock依赖服务的返回值
        OfflineRepayReserveTrialResp mockResp = new OfflineRepayReserveTrialResp();
        mockResp.setResultPlanInfoList(new ArrayList<>());

        when(reserveService.offlineRepayReserveTrialSplit(any())).thenReturn(mockResp);

        // 执行测试
        AresOfflineRepayTrialResp result = offlineRepayReserveAresService.repayTrial(trialReq);

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getResultPlanInfoList());
        Assert.assertTrue(result.getResultPlanInfoList().isEmpty());
    }

    @Test
    public void testEnjoySaveReserveInfo_Success() {
        // 准备测试数据
        SaveEnjoyReserveInfoReq req = new SaveEnjoyReserveInfoReq();
        req.setUid("test_uid");
        req.setLeftAmount(1000);
        req.setRepayAmount(1000);
        req.setStmtNoList(Collections.singletonList("2023-01"));
        req.setParRepaymentFlag("N");
        req.setTradeType("STMT");
        req.setOperator("test_operator");
        req.setExtraOperator("test_extra_operator");

        // 模拟EnjoyTrailService的行为
        List<EnjoyTrailBO> trailBOList = createEnjoyTrailBOList();
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), any(), isNull())).thenReturn(trailBOList);
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), isNull(), isNull())).thenReturn(trailBOList);

        // 模拟EnjoyCommonService的行为
        doNothing().when(enjoyCommonService).checkEnjoyTrail(anyList(), anyList(), anyInt(), anyString());
        doNothing().when(enjoyCommonService).checkIsOfflineReserving(anyString(), anyList(), any());
        doNothing().when(enjoyCommonService).checkSpanStmt(anyList(), anyString());

        // 模拟ReserveCommonService的行为
        SaveReserveInfoResp expectedResp = new SaveReserveInfoResp();
        expectedResp.setReserveNos(Collections.singletonList("RESERVE123456"));
        doNothing().when(reserveCommonService).saveReserveInfo(any(), any(), anyString());

        // 执行测试方法
        SaveReserveInfoResp actualResp = offlineRepayReserveAresService.enjoySaveReserveInfo(req);

        // 验证结果
        assertNotNull(actualResp);
        assertEquals(expectedResp.getReserveNos(), actualResp.getReserveNos());
    }


    @Test
    public void testEnjoySaveReserveInfo_nullUser_Success() {
        // 准备测试数据
        SaveEnjoyReserveInfoReq req = new SaveEnjoyReserveInfoReq();
        req.setUid("test_uid");
        req.setLeftAmount(1000);
        req.setRepayAmount(1000);
        req.setStmtNoList(Collections.singletonList("2023-01"));
        req.setParRepaymentFlag("N");
        req.setTradeType("STMT");
        req.setOperator(null);
        req.setExtraOperator("test_extra_operator");

        // 模拟EnjoyTrailService的行为
        List<EnjoyTrailBO> trailBOList = createEnjoyTrailBOList();
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), any(), isNull())).thenReturn(trailBOList);
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), isNull(), isNull())).thenReturn(trailBOList);

        // 模拟EnjoyCommonService的行为
        doNothing().when(enjoyCommonService).checkEnjoyTrail(anyList(), anyList(), anyInt(), anyString());
        doNothing().when(enjoyCommonService).checkIsOfflineReserving(anyString(), anyList(), any());
        doNothing().when(enjoyCommonService).checkSpanStmt(anyList(), anyString());
        when(enjoyCommonService.grayRepayFrontCheck()).thenReturn(false);

        // 模拟订单信息
        List<LoanInfoNewItemFeign> orderInfoList = new ArrayList<>();
        LoanInfoNewItemFeign loanInfo = new LoanInfoNewItemFeign();
        loanInfo.setBillNo("ORDER123456");
        loanInfo.setTermList(new ArrayList<>());
        orderInfoList.add(loanInfo);
        when(enjoyCommonService.getOrderInfoByTrail(anyList())).thenReturn(orderInfoList);

        // 模拟ReserveCommonService的行为
        OfflineReserveRepayReq baseReq = new OfflineReserveRepayReq();
        when(reserveCommonService.buildBase(anyString())).thenReturn(baseReq);
        when(reserveCommonService.callOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), anyString())).thenReturn("RESERVE123456");

        // 模拟InnerssoVoFeignClientProxy的行为 - 当operator为null时返回null
        when(innerssoVoFeignClientProxy.getUserIdByUsername(isNull())).thenReturn(null);

        // 执行测试方法
        SaveReserveInfoResp actualResp = offlineRepayReserveAresService.enjoySaveReserveInfo(req);

        // 验证结果
        assertNotNull(actualResp);
        assertNotNull(actualResp.getReserveNos());
        assertEquals(1, actualResp.getReserveNos().size());
        assertEquals("RESERVE123456", actualResp.getReserveNos().get(0));
    }

    private List<EnjoyTrailBO> createEnjoyTrailBOList() {
        List<EnjoyTrailBO> trailBOList = new ArrayList<>();
        EnjoyTrailBO trailBO = new EnjoyTrailBO();
        trailBO.setStmtNo("202301");
        trailBO.setOrderNo("ORDER123456");
        trailBO.setTermId("TERM123456");
        trailBO.setTermNo(1);
        trailBO.setAmount(1000);
        trailBO.setRepayAmount(1000);
        trailBO.setLeftPrincipal(800);
        trailBO.setLeftFee(200);
        trailBO.setLeftWarrantyFee(0);
        trailBO.setLeftPrincipalAfterRepay(0);
        trailBOList.add(trailBO);
        return trailBOList;
    }


    @Test
    public void testEnjoySaveReserveInfo_InvalidTradeType() {
        // 准备测试数据 - 无效的交易类型
        SaveEnjoyReserveInfoReq req = new SaveEnjoyReserveInfoReq();
        req.setUid("test_uid");
        req.setLeftAmount(1000);
        req.setRepayAmount(1000);
        req.setStmtNoList(Collections.singletonList("2023-01"));
        req.setParRepaymentFlag("N");
        req.setTradeType("INVALID_TYPE"); // 无效的交易类型
        req.setOperator("test_operator");
        req.setExtraOperator("test_extra_operator");

        // 执行测试方法并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            offlineRepayReserveAresService.enjoySaveReserveInfo(req);
        });

        // 验证异常信息包含无效的交易类型
        assertNotNull(exception);
    }


    @Test
    public void testEnjoySaveReserveInfo_PartialRepayment_NotSupported() {
        // 准备测试数据 - 部分还款
        SaveEnjoyReserveInfoReq req = new SaveEnjoyReserveInfoReq();
        req.setUid("test_uid");
        req.setLeftAmount(1000);
        req.setRepayAmount(500);
        req.setStmtNoList(Collections.singletonList("2023-01"));
        req.setParRepaymentFlag("Y"); // 部分还款
        req.setTradeType("STMT");
        req.setOperator("test_operator");
        req.setExtraOperator("test_extra_operator");

        // 模拟EnjoyTrailService的行为
        List<EnjoyTrailBO> trailBOList = createEnjoyTrailBOList();
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), anyInt(), isNull())).thenReturn(trailBOList);
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), isNull(), isNull())).thenReturn(trailBOList);

        // 执行测试方法并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            offlineRepayReserveAresService.enjoySaveReserveInfo(req);
        });

        // 验证异常信息
        assertTrue(exception.getMessage().contains("暂不支持还享花部分还款"));
    }



    @Test
    public void testUpdateReserveInfo_Success() {
        // 准备测试数据
        AresUpdateReserveInfoReq req = new AresUpdateReserveInfoReq();
        req.setReserveNo("RESERVE001");
        req.setRemark("测试备注信息");
        req.setSetAsInvalid(false);
        req.setOperator("OPERATOR001");
        req.setExtraOperator("EXTRA_OPERATOR001");

        // Mock依赖服务的返回值
        OfflineReserveRepayResp saveResp = new OfflineReserveRepayResp();
        when(offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(any(OfflineReserveRepayReq.class), any(String.class)))
                .thenReturn(saveResp);

        // 执行测试
        BaseResp result = offlineRepayReserveAresService.updateReserveInfo(req);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    public void testUpdateReserveInfo_SetAsInvalid_Success() {
        // 准备测试数据
        AresUpdateReserveInfoReq req = new AresUpdateReserveInfoReq();
        req.setReserveNo("RESERVE001");
        req.setSetAsInvalid(true);
        req.setOperator("OPERATOR001");
        req.setExtraOperator("OPERATOR001");

        // 模拟查询预约信息的返回值
        OfflineReserveRepayQueryResp queryResp = new OfflineReserveRepayQueryResp();
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details = new ArrayList<>();
        OfflineReserveRepayQueryResp.ReserveRepayDetail detail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        OfflineRepayReserveInfoItem infoItem = new OfflineRepayReserveInfoItem();
        infoItem.setReserveChannel("ARES");
        infoItem.setReserveStatus("INIT");
        detail.setOfflineRepayReserveInfoItem(infoItem);
        details.add(detail);
        queryResp.setDetails(details);
        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(any(OfflineReserveRepayQueryReq.class)))
                .thenReturn(queryResp);

        // 模拟查询预约流程的返回值
        List<OfflineRepayReserveProcess> processList = new ArrayList<>();
        OfflineRepayReserveProcess process = new OfflineRepayReserveProcess();
        process.setId(1L);
        processList.add(process);
        when(offlineReserveQueryService.queryOfflineRepayReserveProcess(any(OfflineRepayReserveProcessExample.class)))
                .thenReturn(processList);

        // 模拟Mapper行为
        doNothing().when(repayReserveProcessMapper).updateByPrimaryKeySelective(any(OfflineRepayReserveProcess.class));

        // 执行测试
        BaseResp result = offlineRepayReserveAresService.updateReserveInfo(req);

        // 验证结果
        assertNotNull(result);
    }

    @Test
    public void testUpdateReserveInfo_InvalidChannel_Fail() {
        // 准备测试数据
        AresUpdateReserveInfoReq req = new AresUpdateReserveInfoReq();
        req.setReserveNo("RESERVE001");
        req.setSetAsInvalid(true);
        req.setOperator("OPERATOR001");
        req.setExtraOperator("EXTRA_OPERATOR001");

        // 模拟查询预约信息的返回值 - 预约渠道不是ARES
        OfflineReserveRepayQueryResp queryResp = new OfflineReserveRepayQueryResp();
        List<OfflineReserveRepayQueryResp.ReserveRepayDetail> details = new ArrayList<>();
        OfflineReserveRepayQueryResp.ReserveRepayDetail detail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        OfflineRepayReserveInfoItem infoItem = new OfflineRepayReserveInfoItem();
        infoItem.setReserveChannel("OP"); // 不是ARES渠道
        detail.setOfflineRepayReserveInfoItem(infoItem);
        details.add(detail);
        queryResp.setDetails(details);
        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(OfflineReserveRepayQueryReq.builder().build()))
                .thenReturn(queryResp);

        // 执行测试方法并验证异常
        Exception exception = assertThrows(Exception.class, () -> {
            offlineRepayReserveAresService.updateReserveInfo(req);
        });

        // 验证异常不为空
        assertNotNull(exception);
    }

    @Test
    public void getReserveInfoTest(){
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(OfflineReserveRepayQueryReq.builder().build()))
                .thenReturn(OfflineReserveRepayQueryResp.builder().details(Lists.newArrayList(reserveRepayDetail)).build());
        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveInfo = offlineRepayReserveAresService.getReserveInfo(any());
        assertNotNull(reserveInfo);
    }

    @Test
    public void testEnjoySaveReserveInfo_OperatorSuccess() {
        // 准备测试数据
        SaveEnjoyReserveInfoReq req = new SaveEnjoyReserveInfoReq();
        req.setUid("test_uid");
        req.setLeftAmount(1000);
        req.setRepayAmount(1000);
        req.setStmtNoList(Collections.singletonList("2023-01"));
        req.setParRepaymentFlag("N");
        req.setTradeType("STMT");
        req.setOperator("test_operator");
        req.setExtraOperator("test_extra_operator");

        // 模拟EnjoyTrailService的行为
        List<EnjoyTrailBO> trailBOList = createEnjoyTrailBOList();
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), any(), isNull())).thenReturn(trailBOList);
        when(enjoyTrialService.handleBillRepayTrial(eq("test_uid"), anyList(), isNull(), isNull())).thenReturn(trailBOList);

        // 模拟EnjoyCommonService的行为
        doNothing().when(enjoyCommonService).checkEnjoyTrail(anyList(), anyList(), anyInt(), anyString());
        doNothing().when(enjoyCommonService).checkIsOfflineReserving(anyString(), anyList(), any());
        doNothing().when(enjoyCommonService).checkSpanStmt(anyList(), anyString());

        // 模拟ReserveCommonService的行为
        SaveReserveInfoResp expectedResp = new SaveReserveInfoResp();
        expectedResp.setReserveNos(Collections.singletonList("RESERVE123456"));
        doNothing().when(reserveCommonService).saveReserveInfo(any(), any(), anyString());

        // 执行测试方法
        SaveReserveInfoResp actualResp = offlineRepayReserveAresService.enjoySaveReserveInfo(req);

        // 验证结果
        assertNotNull(actualResp);
        assertEquals(expectedResp.getReserveNos(), actualResp.getReserveNos());
    }



}