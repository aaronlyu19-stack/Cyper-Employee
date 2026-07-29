package cn.caijiajia.fundcore.service.fundcore.common.impl.dxalbank;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class DxalBankOperatorDataBaseServiceTest extends BaseMockTest {

    @InjectMocks
    DxalBankOperatorDataBaseService service;
    @Mock
    private S3Service s3Service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Test
    public void doAfterLendSuccess() {

        CommonResult result = new CommonResult();
        result.setStatus(StatusEnum.SUCCESS);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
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

    @Test(expected = CjjClientException.class)
    public void doAfterLendFinish() {
        doNothing().when(creditInfoService).updateByPrimaryKeySelective(any());
        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfo(any())).thenReturn(creditInfo);

        when(s3Service.uploadFile(isNull(), anyString(), any())).thenReturn(true);
        LendTransBo lendTransBo = new LendTransBo();
        LendForm lendForm = new LendForm();
        lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        lendForm.setUid("CH111");
        LendProcessParam lendProcess = new LendProcessParam();
        lendTransBo.setLendProcess(lendProcess);
        lendTransBo.setLendForm(lendForm);
        QuotaHandleResult quotaHandleResult = new QuotaHandleResult();
        quotaHandleResult.setStatus(StatusEnum.SUCCESS);
        quotaHandleResult.setContractDownloadUrl("11111");
        lendProcess.setLendResult(quotaHandleResult);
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
        service.doAfterLendFinish(context);
    }
}