package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.*;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AibankdcpOperatorDataBaseServiceTest extends BaseMockTest {

    @InjectMocks
    AibankdcpOperatorDataBaseService service;
    @Mock
    private BizFlowFactory bizFlowFactory;
    @Mock
    private GenerateImagesTransferNode generateImagesTransferNode;
    @Mock
    private RepayLogService repayLogService;


    @Test
    public void doAfterRepayOver() {

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlans(anyList())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(repayLogService).updateStagePlanWhenRepaySuccess(anyBoolean(), anyList(), any(), anyInt());
        when(stagePlanService.updateByPrimaryKeySelective(any())).thenReturn(1);

        doNothing().when(transLogService).updateTransLogByBizSerial(any(), anyString());
        doNothing().when(stageOrderService).updateOrderStatusToPayOff(anyString(),any());

        RepayResult result = new RepayResult();
        result.setRetCode("000");
        result.setRetMsg("成功");
        result.setRepayNo("CH1111");
        result.setRepayChannel("BANK");
        result.setRepayPart(true);
        result.setStatus(StatusEnum.SUCCESS);
        RepayResult.RepayStagePlan repayStagePlan = new RepayResult.RepayStagePlan();
        repayStagePlan.setRepaidTotalAmt(new BigDecimal(100));
        result.setRepayStagePlanList(Arrays.asList(repayStagePlan));
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBizSerial("CH111");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repayTransBo.setOrderNo("CH11");
        RepayReq repayReq = new RepayReq();
        repayReq.setRepayTotal(100);
        repayReq.setCardNo("11111");
        repayReq.setOrderNo("CH111");
        RepayReq.StagePlanBo stagePlanBo = new RepayReq.StagePlanBo();
        stagePlanBo.setTotalStage(3);
        stagePlanBo.setStage(3);
        repayReq.setStagePlans(Arrays.asList(stagePlanBo));
        repayTransBo.setSettle(true);
        repayTransBo.setRepayReq(repayReq);
        repayTransBo.setRepayResult(result);
        JSONObject dataJson = new JSONObject();
        dataJson.put("refundTransBo", new RefundTransBo());
        repayTransBo.setDataJson(dataJson);
        RepayTrialResp repayTrialResp = RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build();
        repayTransBo.setRepayTrialResp(repayTrialResp);
        service.doAfterRepayOver(new ProcessContext() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }

            @Override
            public Object getRequestParam() {
                return repayTransBo;
            }

            @Override
            public ProcessInfo getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        });
    }

    @Test
    public void doAfterCreditSuccess() {


        FileTransferNode fileTransferNode = new FileTransferNode();

        when(generateImagesTransferNode.generateImages(anyString(), anyString(), anyBoolean(), anyMap())).thenReturn(fileTransferNode);

        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),any(),any());

        Map<String, Map<String, SeqGenerateRule>> seqMap = new HashMap<>();
        Map<String, SeqGenerateRule> stringSeqGenerateRuleMap = new HashMap<>();
        SeqGenerateRule seqGenerateRule = new SeqGenerateRule();
        seqGenerateRule.setPrefix("CH");
        stringSeqGenerateRuleMap.put(BankEnum.AIBANKDCP.name(), seqGenerateRule);
        seqMap.put(BizSupportEnum.CREDIT.name(), stringSeqGenerateRuleMap);
        when(configs.getFundcoreSeqGenerateRule()).thenReturn(seqMap);

        LendTransBo lendTransBo = new LendTransBo();
        lendTransBo.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH1111");
        LendProcessParam lendProcess = new LendProcessParam();
        CreditApplyResult creditApplyResult = new CreditApplyResult();
        creditApplyResult.setStatus(StatusEnum.SUCCESS);
        creditApplyResult.setApplyNo("CH1111111111111111111111");
        lendProcess.setCreditResult(creditApplyResult);
        lendTransBo.setLendProcess(lendProcess);
        lendTransBo.setLendForm(lendForm);

        service.doAfterCreditSuccess(new ProcessContext() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }
            @Override
            public Object getRequestParam() {
                return lendTransBo;
            }

            @Override
            public ProcessInfo getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        });
    }
    @Test
    public void doAfterCreditFail() {


        FileTransferNode fileTransferNode = new FileTransferNode();

        when(generateImagesTransferNode.generateImages(anyString(), anyString(), anyBoolean(), anyMap())).thenReturn(fileTransferNode);

        doNothing().when(bizFlowFactory).createBizFlow(anyString(),anyString(),any(),any());

        Map<String, Map<String, SeqGenerateRule>> seqMap = new HashMap<>();
        Map<String, SeqGenerateRule> stringSeqGenerateRuleMap = new HashMap<>();
        SeqGenerateRule seqGenerateRule = new SeqGenerateRule();
        seqGenerateRule.setPrefix("CH");
        stringSeqGenerateRuleMap.put(BankEnum.AIBANKDCP.name(), seqGenerateRule);
        seqMap.put(BizSupportEnum.CREDIT.name(), stringSeqGenerateRuleMap);
        when(configs.getFundcoreSeqGenerateRule()).thenReturn(seqMap);

        LendTransBo lendTransBo = new LendTransBo();
        lendTransBo.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH1111");
        LendProcessParam lendProcess = new LendProcessParam();
        CreditApplyResult creditApplyResult = new CreditApplyResult();
        creditApplyResult.setStatus(StatusEnum.SUCCESS);
        creditApplyResult.setApplyNo("CH1111111111111111111111");
        lendProcess.setCreditResult(creditApplyResult);
        lendTransBo.setLendProcess(lendProcess);
        lendTransBo.setLendForm(lendForm);

        service.doAfterCreditFail(new ProcessContext() {
            @Override
            public boolean isLastTimeExecute() {
                return false;
            }

            @Override
            public boolean isFirstTimeExecute() {
                return false;
            }

            @Override
            public String getBizKey() {
                return null;
            }

            @Override
            public String getBizSerial() {
                return null;
            }
            @Override
            public Object getRequestParam() {
                return lendTransBo;
            }

            @Override
            public ProcessInfo getProcessInfo() {
                return null;
            }

            @Override
            public BizFlowTask getBizFlowTask() {
                return null;
            }

            @Override
            public void addFact(String s, Object o) {

            }

            @Override
            public void addFacts(Map map) {

            }

            @Override
            public Map<String, Object> getFacts() {
                return null;
            }
        });
    }

    @Test
    public void getBank() {
    }
}