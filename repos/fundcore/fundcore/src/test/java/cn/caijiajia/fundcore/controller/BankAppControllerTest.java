package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.bo.*;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.form.ApplyCreditPortraitForm;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.*;
import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.ThirdSerialReq;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.OfflineRepay;
import cn.caijiajia.fundcore.bo.reconciliation.ReconDiffLogBo;
import cn.caijiajia.fundcore.bo.reconciliation.ReconSummaryBo;
import cn.caijiajia.fundcore.bo.req.FileNotifyReq;
import cn.caijiajia.fundcore.bo.ycbo.request.QueryTrustAccountRequest;
import cn.caijiajia.fundcore.bo.ycbo.response.QueryTrustAccountResponse;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.common.InputItemInfoService;
import cn.caijiajia.fundcore.service.fundcore.notify.FileNotifyBridge;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ReconFixReconService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.CreditRepayService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.github.pagehelper.PageInfo;
import com.google.common.base.Splitter;
import org.assertj.core.util.Lists;
import org.assertj.core.util.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class BankAppControllerTest extends BaseMockTest {

    //配置MockMvc
    @Autowired
    protected MockMvc mockMvc;

    @InjectMocks
    private BankAppController controller;

    @Mock
    private FundCoreService fundCoreService;
    @Mock
    private IRepayService repayService;
    @Mock
    private InputItemInfoService inputItemInfoService;
    @Mock
    private CreditRepayService creditRepayService;
    @Mock
    private FileNotifyBridge fileNotifyBridge;
    @Mock
    private CommonService commonService;
    @Mock
    private ReconFixReconService reconFixReconService;

    @Test
    public void testOpenAcct() {
        OpenAcctResp openAcctResp = OpenAcctResp.builder().build();
        OpenAcctReq openAcctReq = OpenAcctReq.builder().amount(1).assetId("test").bankEnum("bank").bizType("type").build();
        when(fundCoreService.openAcct(openAcctReq)).thenReturn(openAcctResp);

        OpenAcctResp resp = controller.openAcct(openAcctReq);
        Assert.assertTrue(resp == openAcctResp);
//        when(fundCoreService.openAcct(openAcctReq)).thenReturn(openAcctResp);
//
//        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(JSONObject.toJSONString(openAcctReq)))
//                .andReturn();
//
//        System.out.println("111");
    }

    @Test
    public void testPreLend() {
        PreLendReq req = PreLendReq.builder().amount(1).bankEnum(BankEnum.AIBANK).bizSerial("test").build();
        PreLendResp resp = PreLendResp.builder().status("ok").build();
        when(fundCoreService.preLend(req)).thenReturn(resp);

        PreLendResp result = controller.preLend(req);
        Assert.assertTrue(resp == result);
    }

    //授信申请
    @Test
    public void testApplyCredit() {
        ApplyCreditReq applyCreditReq = ApplyCreditReq.builder().isApplyCredit(true).bankEnum(BankEnum.AIBANK).build();
        ApplyCreditResp applyCreditResp = ApplyCreditResp.builder().creditLimit(4).creditStatus(CreditStatusEnum.SUCCESS).build();
        when(fundCoreService.applyCredit(applyCreditReq)).thenReturn(applyCreditResp);

        ApplyCreditResp resp = controller.applyCredit(applyCreditReq);
        Assert.assertTrue(applyCreditResp == resp);
    }

    @Test
    public void testQueryCreditInfo() {
        CreditInfoDto creditInfoDto = CreditInfoDto.builder().assetId("test").channel("channel").build();
        CreditInfoMsg creditInfoMsg = CreditInfoMsg.builder().creditLimit(3).amountValidSatus("succ").build();
        when(fundCoreService.queryCreditInfo(creditInfoDto)).thenReturn(creditInfoMsg);

        CreditInfoMsg infoMsg = controller.queryCreditInfo(creditInfoDto);
        Assert.assertEquals(creditInfoMsg,infoMsg);
    }

    @Test
    public void testGetCreditAccountInfo() {
        CreditAccountReq req = CreditAccountReq.builder().build();
        CreditAccountResp resp = CreditAccountResp.builder().build();

        when(fundCoreService.getCreditAccountInfo(req)).thenReturn(resp);

        CreditAccountResp accountInfo = controller.getCreditAccountInfo(req);
        Assert.assertEquals(resp,accountInfo);
    }

    @Test
    public void testGetAvailableStages() {
        GetAvailableStagesReq req = GetAvailableStagesReq.builder().build();
        List<GetAvailableStagesResp> list = Lists.newArrayList();
        GetAvailableStagesResp resp = GetAvailableStagesResp.builder().build();
        list.add(resp);

        when(fundCoreService.getAvailableStages(req)).thenReturn(list);

        List<GetAvailableStagesResp> stages = controller.getAvailableStages(req);
        Assert.assertEquals(list.size(),stages.size());
        Assert.assertEquals(list,stages);
    }


    @Test
    public void testGetFirstLoanQuestions() {
        GetFirstLoanQuestionReq req = GetFirstLoanQuestionReq.builder().build();
        List<FirstLoanQuestion> list = Lists.newArrayList();
        FirstLoanQuestion question = FirstLoanQuestion.builder().build();

//        when(fundCoreService.getFirstLoanQuestions(req)).thenReturn(list);
        List<FirstLoanQuestion> result = controller.getFirstLoanQuestions(req);

        Assert.assertEquals(list.size(),result.size());
        Assert.assertEquals(list,result);
    }


    @Test
    public void testQueryStageOrderTrialInfo() {
        StageOrderTrialReq req = StageOrderTrialReq.builder().build();
        StageOrderTrialResp resp = StageOrderTrialResp.builder().build();

        when(fundCoreService.queryStageOrderTrialInfo(req)).thenReturn(resp);
        StageOrderTrialResp resp1 = controller.queryStageOrderTrialInfo(req);
        Assert.assertEquals(resp,resp1);
    }

    @Test
    public void testLend() throws Exception{
        CipherRequest request = new CipherRequest();
        request.setContext("context");
        request.setBizCode("code");
        request.setVersion("v1");
        Map<String, Object> map =Maps.newHashMap("key","test");

        when(fundCoreService.lend(request)).thenReturn(map);
        Map<String, Object> lend = controller.lend(request);
        Assert.assertEquals(map.get("key"),lend.get("key"));
    }

    @Test
    public void testGetStageOrder() {
        GetStageOrderReq req = GetStageOrderReq.builder().build();
        BankStageOrderBo bo = BankStageOrderBo.builder().build();

        when(fundCoreService.getStageOrder(req)).thenReturn(bo);
        BankStageOrderBo stageOrder = controller.getStageOrder(req);
        Assert.assertEquals(bo,stageOrder);
    }

    @Test
    public void testGetStageOrderByLoanReceipt() {
        GetLoanReceiptReq receiptReq = GetLoanReceiptReq.builder().build();
        BankStageOrderBo orderBo = BankStageOrderBo.builder().build();

        when(fundCoreService.getStageOrder(receiptReq)).thenReturn(orderBo);

        BankStageOrderBo stageOrderByLoanReceipt = controller.getStageOrderByLoanReceipt(receiptReq);
        Assert.assertEquals(orderBo,stageOrderByLoanReceipt);
    }

    @Test
    public void testQueryTradeStatus() throws Exception{
        QueryTradeReq tradeReq = new QueryTradeReq();
        tradeReq.setBizSerial("test");
        Map<String, Object> map = Maps.newHashMap("key","val");

        when(fundCoreService.queryTradeStatus(tradeReq)).thenReturn(map);
        Map<String, Object> objectMap = controller.queryTradeStatus(tradeReq);
        Assert.assertEquals(map.get("key"),objectMap.get("key"));
    }

    @Test
    public void testQuerySupportBank() {
        QuerySupportBankReq bankReq = QuerySupportBankReq.builder().build();
        QuerySupportBankResp bankResp = QuerySupportBankResp.builder().build();
        when(fundCoreService.querySupportBank(bankReq)).thenReturn(bankResp);

        QuerySupportBankResp resp = controller.querySupportBank(bankReq);
        Assert.assertEquals(bankResp,resp);
    }

    @Test
    public void testPreRepay() {
        PreRepayReq preRepayReq = PreRepayReq.builder().build();
        PreRepayResp resp = PreRepayResp.builder().build();
        when(fundCoreService.preRepay(preRepayReq)).thenReturn(resp);

        PreRepayResp repay = controller.preRepay(preRepayReq);
        Assert.assertEquals(resp,repay);
    }

    @Test
    public void testRepay() throws Exception{
        CipherRequest request = new CipherRequest();
        request.setBizCode("code");
        request.setVersion("v1");
        request.setContext("context");
        RepayResp response = new RepayResp();
        response.setMessage("success");
        when(fundCoreService.repay(request)).thenReturn(response);

        RepayResp repay = controller.repay(request);
        Assert.assertEquals("success",repay.getMessage());

    }

    @Test
    public void testCommonRepayTrial() throws Exception {
        CommonRepayTrialReq request = CommonRepayTrialReq.builder().build();
        CommonRepayTrialResp response = CommonRepayTrialResp.builder().build();
        when(repayService.getPaymentQuery(request)).thenReturn(response);

        CommonRepayTrialResp resp = controller.commonRepayTrial(request);
        Assert.assertEquals(resp,response);
    }

    @Test
    public void testQueryRepayStatus() throws Exception{
        QueryTradeReq tradeReq = new QueryTradeReq();
        tradeReq.setBizSerial("test");
        RepayResp response = new RepayResp();
        response.setMessage("success");

        when(fundCoreService.queryRepayStatus(tradeReq)).thenReturn(response);
        RepayResp repayResp = controller.queryRepayStatus(tradeReq);
        Assert.assertEquals("success",repayResp.getMessage());
    }

    @Test
    public void testQueryInputItemInfo() {
        String bank = "test";
        List<InputItemReq> inputItemReqs = Lists.newArrayList();
        InputItemReq req = InputItemReq.builder().build();
        inputItemReqs.add(req);
        Map<String, Object> response = Maps.newHashMap("key","val");

        when(inputItemInfoService.queryInputItemInfo(bank,inputItemReqs)).thenReturn(response);
        Map<String, Object> map = controller.queryInputItemInfo(bank, inputItemReqs);
        Assert.assertEquals(response.get("key"),map.get("key"));
        Assert.assertEquals("val",map.get("key"));
    }

    @Test
    public void testTryBindCard() {
        TryBindCardReq request = TryBindCardReq.builder().build();
        TryBindCardResp response = TryBindCardResp.builder().build();
        when(fundCoreService.tryBindCard(request)).thenReturn(response);

        TryBindCardResp resp = controller.tryBindCard(request);
        Assert.assertEquals(resp,response);

    }

    @Test
    public void testConfirmBindCard() {
        ConfirmBindCardReq request = ConfirmBindCardReq.builder().build();
        ConfirmBindCardResp response = ConfirmBindCardResp.builder().build();
        when(fundCoreService.confirmBindCard(request)).thenReturn(response);

        ConfirmBindCardResp cardResp = controller.confirmBindCard(request);
        Assert.assertEquals(response,cardResp);
    }

    @Test
    public void testQueryTrustAccount() {
        String assetId = "ZRTRUST_1";
        QueryTrustAccountRequest request = new QueryTrustAccountRequest();
        request.setBank("ZRTRUST");
        QueryTrustAccountResponse response = QueryTrustAccountResponse.builder().build();
        when(fundCoreService.queryTrustAccount(assetId,request)).thenReturn(response);

        QueryTrustAccountResponse queryTrustAccountResponse = controller.queryTrustAccount(assetId, request);
        Assert.assertEquals(response,queryTrustAccountResponse);
    }

    @Test
    public void testGetBankDeductLogs() {
        BankDeductLogReq request = BankDeductLogReq.builder().build();
        BankDeductLogResp response = BankDeductLogResp.builder().build();
        when(fundCoreService.getBankDeductLogs(request)).thenReturn(response);

        BankDeductLogResp bankDeductLogs = controller.getBankDeductLogs(request);
        Assert.assertEquals(response,bankDeductLogs);
    }

    @Test
    public void testRunOfflineRepay() {
        List<OfflineRepay> offlineRepays = Lists.newArrayList();
        OfflineRepay build = OfflineRepay.builder().build();
        offlineRepays.add(build);

        creditRepayService.runOfflineRepay(offlineRepays);

        Mockito.verify(creditRepayService,times(1)).runOfflineRepay(offlineRepays);

    }

    @Test
    public void testGetLoanUse() {
        GetLoanUseReq request = GetLoanUseReq.builder().build();
        List<GetLoanUseResp> list = Lists.newArrayList();
        list.add(GetLoanUseResp.builder().build());

        when(fundCoreService.getLoanUse(request)).thenReturn(list);
        List<GetLoanUseResp> response = controller.getLoanUse(request);
        Assert.assertEquals(list,response);
    }

    @Test
    public void testApplyCreditPortrait() {
        ApplyCreditPortraitForm form = new ApplyCreditPortraitForm();
        Object obj = "result";
        when(fundCoreService.applyCreditPortrait(form)).thenReturn(obj);

        Object o = controller.applyCreditPortrait(form);
        Assert.assertEquals(obj,o);
    }

    @Test
    public void testAnalysisFile() {
        ParseReconReq request = ParseReconReq.builder().build();
        ReconBo reconBo = ReconBo.builder().build();
        when(fundCoreService.parseRecon(request)).thenReturn(reconBo);

        ReconBo bo = controller.analysisFile(request);
        Assert.assertEquals(reconBo,bo);
    }

    @Test
    public void testRepayTrial() throws Exception{
        String bank = "bank", stageOrderNo = "orderNO";
        Integer response = 1;

        when(fundCoreService.getRepayTrial(stageOrderNo, bank)).thenReturn(response);
        Integer result = controller.repayTrial(bank, stageOrderNo);
        Assert.assertEquals(response,result);
        Assert.assertEquals(result,new Integer(1));
    }

    @Test
    public void testGetPlanDetail() throws Exception {
        String bank = "bank", stageOrderNo = "orderNO", stages = "1,2,3";
        PlanDetail detail = PlanDetail.builder().build();
        detail.setStageOrderNo("orderNo");


        Splitter split = Splitter.on(',').trimResults().omitEmptyStrings();
        List<String> stageList = split.splitToList(stages);
        when(fundCoreService.getPlanDetail(stageOrderNo, stageList)).thenReturn(detail);

        PlanDetail planDetail = controller.getPlanDetail(bank, stageOrderNo, stages);
        Assert.assertEquals(detail,planDetail);

    }

    @Test
    public void testFileNotify() {
        FileNotifyReq request = FileNotifyReq.builder().build();
        CommonResult response = new CommonResult();
        response.setRetMsg("msg");
        response.setStatus(StatusEnum.SUCCESS);

        when(fileNotifyBridge.connectAndNotify(request)).thenReturn(response);
        CommonResult result = controller.fileNotify(request);
        Assert.assertEquals(response,result);
    }


    @Test
    public void testIncomeNotify() {
        IncomeNotify request = IncomeNotify.builder().build();
        Mockito.doNothing().when(fundCoreService).incomeNotify(any());
        controller.incomeNotify(request);

    }

    @Test
    public void testGetDefaultCard() {
        GetDefaultCard request = GetDefaultCard.builder().build();
        DefaultCardInfo response = DefaultCardInfo.builder().build();
        when(fundCoreService.getDefaultCardInfo(request)).thenReturn(response);

        DefaultCardInfo result = controller.getDefaultCard(request);
        Assert.assertEquals(response,result);
    }

    @Test
    public void testOrderReexChangeApply() {
        OrderReexChangeReq request = OrderReexChangeReq.builder().build();
        OrderReexChangeBo response = OrderReexChangeBo.builder().build();
        when(fundCoreService.orderReexChangeApply(request)).thenReturn(response);

        OrderReexChangeBo orderReexChangeBo = controller.orderReexChangeApply(request);
        Assert.assertEquals(response,orderReexChangeBo);
    }

    @Test
    public void testOrderReexChangeQuery() {
        OrderReexChangeReq request = OrderReexChangeReq.builder().build();
        List<OrderReexChangeBo> response = Lists.newArrayList();
        response.add(OrderReexChangeBo.builder().build());

        when(fundCoreService.orderReexChangeQuery(request)).thenReturn(response);
        List<OrderReexChangeBo> changeBos = controller.orderReexChangeQuery(request);
        Assert.assertEquals(1,changeBos.size());
        Assert.assertEquals(response,changeBos);
    }

    @Test
    public void testGetOrderInfos() {
        GetOrderInfoBo request = GetOrderInfoBo.builder().build();
        QueryOrderStatusResp response = QueryOrderStatusResp.builder().build();
        when(fundCoreService.getOrderInfos(request)).thenReturn(response);

        QueryOrderStatusResp orderInfos = controller.getOrderInfos(request);
        Assert.assertEquals(response,orderInfos);
    }

    @Test
    public void testGetContractParams() {
        ContractReq request = ContractReq.builder().build();
        ContractParamsResp response = ContractParamsResp.builder().build();

        when(fundCoreService.getContractParams(request)).thenReturn(response);
        ContractParamsResp contractParams = controller.getContractParams(request);
        Assert.assertEquals(response,contractParams);
    }

    @Test
    public void testQueryAdmissionResult() {
        QueryAdmissionResultReq request = QueryAdmissionResultReq.builder().build();
        QueryAdmissionResultResp response = QueryAdmissionResultResp.builder().build();

        when(fundCoreService.queryAdmissionResult(request)).thenReturn(response);
        QueryAdmissionResultResp queryAdmissionResultResp = controller.queryAdmissionResult(request);
        Assert.assertEquals(response,queryAdmissionResultResp);
    }

    @Test
    public void testGetFundCanSettleAmount() {
        FundCanSettleReq request = FundCanSettleReq.builder().build();
        FundCanSettleResp response = FundCanSettleResp.builder().build();
        when(fundCoreService.getFundCanSettleAmount(request)).thenReturn(response);

        FundCanSettleResp resp = controller.getFundCanSettleAmount(request);
        Assert.assertEquals(response,resp);
    }

    @Test
    public void testQueryCreditAccess() {
        String uid = "uid" , bank = "bank";
        String result = "true";
        when(fundCoreService.queryCreditAccess(uid,bank,null,null,null, null)).thenReturn(result);

        String access = controller.queryCreditAccess(uid, bank,null,null,null, null);
        Assert.assertEquals("true",access);
    }

    @Test
    public void testGeThirdSerial() {
        ThirdSerialReq request = ThirdSerialReq.builder().build();
        String response = "response";

        when(fundCoreService.geThirdSerial(request.getStageOrderNo(),request.getStageNo())).thenReturn(response);
        String thirdSerial = controller.geThirdSerial(request);
        Assert.assertEquals(response,thirdSerial);
    }

    @Test
    public void testBuildContractUrl() {
        ContractReq contractReq = ContractReq.builder().build();
        String result = "response";

        when(fundCoreService.buildContractUrl(contractReq)).thenReturn(result);
        String res = controller.buildContractUrl(contractReq);
        Assert.assertEquals(result,res);
    }

    @Test
    public void testQuerySummary() {
        String reconDate = "test", bank = "bank", reconResult = "result";
        List<ReconSummaryBo> list = Lists.newArrayList();
        list.add(ReconSummaryBo.builder().build());

        when(reconFixReconService.querySummary(reconDate,bank,reconResult)).thenReturn(list);
        List<ReconSummaryBo> summaryBos = controller.querySummary(reconDate, bank, reconResult);
        Assert.assertEquals(1,summaryBos.size());
    }

    @Test
    public void testQueryDiffDetail() {
        String reconDate = "test",  bank = "bank",  reconType = "reconType";
        Integer pageNum = 1, pageSize = 20;
        PageInfo<ReconDiffLogBo> pageInfo = new PageInfo<>();
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        when(reconFixReconService.queryDiffDetail(reconDate, bank, reconType, pageNum, pageSize)).thenReturn(pageInfo);

        PageInfo<ReconDiffLogBo> info = controller.queryDiffDetail(reconDate, bank, reconType, pageNum, pageSize);
        Assert.assertEquals(1,info.getPageNum());
        Assert.assertEquals(20,info.getPageSize());
    }

    @Test
    public void testDownloadDiffDetail() {
        String bank = "bank";
        Integer[] diffLogIds = {1,2,3};
        List<ReconDiffLogBo> list = Lists.newArrayList();
        list.add(ReconDiffLogBo.builder().build());

        when(reconFixReconService.downloadDiffDetail(Arrays.asList(diffLogIds))).thenReturn(list);
        List<ReconDiffLogBo> reconDiffLogBos = controller.downloadDiffDetail(bank, diffLogIds);
        Assert.assertEquals(list,reconDiffLogBos);
    }

    @Test
    public void testUpdateStagePlan() {
        ReconStagePlanReq req = new ReconStagePlanReq();
        CommonResult result = new CommonResult();
        result.setStatus(StatusEnum.SUCCESS);

        when(reconFixReconService.updateStagePlan(req.getFileName())).thenReturn(result);
        CommonResult result1 = controller.updateStagePlan(req);
        Assert.assertEquals(StatusEnum.SUCCESS,result1.getStatus());
    }

    @Test
    public void testCheckFileFormat() {
        String bank = "bank";
        String fileName = "test";
        Integer[] diffLogIds = {1,2,3};
        String fileContent = "content";
        CommonResult result = new CommonResult();
        result.setStatus(StatusEnum.SUCCESS);

        when(reconFixReconService.checkFileFormat(fileName, Arrays.asList(diffLogIds), fileContent)).thenReturn(result);
        CommonResult result1 = controller.checkFileFormat(bank, fileName, diffLogIds, fileContent);
        Assert.assertEquals(StatusEnum.SUCCESS,result1.getStatus());
    }

    @Test
    public void testCountDiffLog() {
        String bank = "bank";
        String reconType = "type";
        String reconDate = "data";
        CommonResult result = new CommonResult();
        result.setStatus(StatusEnum.SUCCESS);

        when(reconFixReconService.countDiffLog(reconType, reconDate)).thenReturn(result);
        CommonResult result1 = controller.countDiffLog(bank, reconType, reconDate);
        Assert.assertEquals(StatusEnum.SUCCESS,result1.getStatus());
    }
}