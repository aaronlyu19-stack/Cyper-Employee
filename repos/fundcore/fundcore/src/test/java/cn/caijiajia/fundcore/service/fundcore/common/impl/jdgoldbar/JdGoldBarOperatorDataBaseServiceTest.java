package cn.caijiajia.fundcore.service.fundcore.common.impl.jdgoldbar;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FirstLoanTagService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class JdGoldBarOperatorDataBaseServiceTest extends BaseMockTest {

    @InjectMocks
    JdGoldBarOperatorDataBaseService service;
    @Mock
    private CreditAccessService creditAccessService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private FirstLoanTagService firstLoanTagService;

    @Test
    public void doAfterLendSuccess() {
        when(firstLoanTagService.pasteFirstLoanTag(anyString(), anyString(), anyString())).thenReturn(true);
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH1111");
        LendProcessParam lendProcess = new LendProcessParam();
        lendTransBo.setLendProcess(lendProcess);
        lendTransBo.setLendForm(lendForm);
        ProcessContext context = new ProcessContext() {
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
        };
        service.doAfterLendSuccess(context);

    }

    @Test
    public void doAfterCreditSuccess() {

        CreditPreInfo creditPreInfo = new CreditPreInfo();
        when(creditAccessService.selectLatestRecord(anyString(), anyString(),anyString())).thenReturn(creditPreInfo);

        CreditRealAccountResult result = new CreditRealAccountResult();
        result.setStatus(StatusEnum.SUCCESS);
        result.setRealAccountStatus("CLOES");
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        doNothing().when(creditInfoService).updateAccountStatusAndFundInterestRateById(anyInt(), anyString(), new BigDecimal("0"));

        LendTransBo lendTransBo = new LendTransBo();
        lendTransBo.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setUid("1111");
        lendForm.setStageOrderNo("CH1111");
        LendProcessParam lendProcess = new LendProcessParam();
        CreditApplyResult creditApplyResult = new CreditApplyResult();
        creditApplyResult.setStatus(StatusEnum.SUCCESS);
        lendProcess.setCreditResult(creditApplyResult);
        lendTransBo.setLendProcess(lendProcess);
        lendTransBo.setLendForm(lendForm);
        ProcessContext context = new ProcessContext() {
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
        };
        service.doAfterCreditSuccess(context);
    }
}