package cn.caijiajia.fundcore.service.fundcore.common.impl.zafr;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.SrcbankCreditLimitQueryService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.substitutor.DateFormatUtil;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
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

public class ZafrOperatorDataBaseServiceTest extends BaseMockTest {


    @InjectMocks
    ZafrOperatorDataBaseService service;
    @Mock
    private LoanIncomeInfoService loanIncomeInfoServicel;
    @Mock
    private SrcbankCreditLimitQueryService creditLimitQueryService;

    @Test
    public void doAfterIncomeNotify() {


        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(new Date());
        stagePlan.setStageNo(1);
        when(stagePlanService.getStagePlansWithBlobs(anyString(),anyList())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(stagePlanService).updateStagePlanSelective(any(), any());

        doNothing().when(transLogService).insertTransLog(any());

        IncomeNotify incomeNotify = IncomeNotify.builder().bizSerial("1111")
                .stageOrderNo("1111")
                .uid("uid")
                .bank("SRCBANK")
                .repaymentDate(DateUtils.addDay(new Date(),-2))
                .notifyPlans(Lists.newArrayList(IncomeNotify.NotifyPlan.builder()
                        .stageNo(1)
                        .realRepayAmount(100)
                        .stageOrderNo("1111")
                        .status(StagePlanStatusEnum.PAY_OFF.name())
                        .totalAmount(100)
                        .build()))
                .ext("{\"merchSerial\":\"1111\",\"settle\":true}")
                .deductChannel("channel")
                .stageOrderNo("CH111")
                .build();

        service.doAfterIncomeNotify(incomeNotify);
    }

    @Test
    public void doAfterLendSuccess() {


        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setId(1);
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);
        CreditLimitBo creditLimitBo = new CreditLimitBo();
        creditLimitBo.setCreditLimit(new BigDecimal(100));
        creditLimitBo.setCreditAvailableLimit(new BigDecimal(1000));
        when(creditLimitQueryService.getCreditLimit(anyString(), anyString(), isNull(), anyString())).thenReturn(creditLimitBo);

        doNothing().when(creditInfoService).updateLimitByAccountant(any(), anyInt(),anyInt());

        StagePlanBo stagePlanBo = new StagePlanBo();
        Map<String, String> lendExtParam = new HashMap<>();
        lendExtParam.put("iSAdjustAccount", "iSAdjustAccount");

        LendForm lendForm = LendForm.builder().stageOrderNo("1").planList(Lists.newArrayList(stagePlanBo)).build();
        lendForm.setBank("SRCBNAK");
        lendForm.setUid("CH11111");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(lendForm)
                .bank("SRCBNAK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200722")).lendResult(QuotaHandleResult.builder().contractNo("123").lendExtParam(lendExtParam).actualLendDt(new Date()).build()).build())
                .build();

        service.doAfterLendSuccess(new ProcessContext() {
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
    public void doAfterLendFail() {


        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setId(1);
        when(creditInfoService.queryCreditInfoByUid(anyString())).thenReturn(creditInfo);
        CreditLimitBo creditLimitBo = new CreditLimitBo();
        creditLimitBo.setCreditLimit(new BigDecimal(100));
        creditLimitBo.setCreditAvailableLimit(new BigDecimal(1000));
        when(creditLimitQueryService.getCreditLimit(anyString(), anyString(), isNull(), anyString())).thenReturn(creditLimitBo);

        doNothing().when(creditInfoService).updateLimitByAccountant(any(), anyInt(),anyInt());

        StagePlanBo stagePlanBo = new StagePlanBo();
        Map<String, String> lendExtParam = new HashMap<>();
        lendExtParam.put("iSAdjustAccount", "iSAdjustAccount");

        LendForm lendForm = LendForm.builder().stageOrderNo("1").planList(Lists.newArrayList(stagePlanBo)).build();
        lendForm.setBank("SRCBNAK");
        lendForm.setUid("CH11111");
        LendTransBo lendTransBo = LendTransBo.builder()
                .bizSupport(BizSupportEnum.CREDIT)
                .lendForm(lendForm)
                .bank("SRCBNAK")
                .lendProcess(LendProcessParam.builder().lendApplyTime(DateFormatUtil.parse("yyyyMMdd", "20200722")).lendResult(QuotaHandleResult.builder().contractNo("123").lendExtParam(lendExtParam).actualLendDt(new Date()).build()).build())
                .build();

        service.doAfterLendFail(new ProcessContext() {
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
}