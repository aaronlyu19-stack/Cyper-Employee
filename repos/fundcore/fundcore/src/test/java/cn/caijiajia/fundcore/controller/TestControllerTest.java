package cn.caijiajia.fundcore.controller;

import cn.caijiajia.bankgateway.common.bo.NeedFaceDetectReq;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.NeedFaceDetectResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.api.BizFlowFactory;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.resp.BizflowAllResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.filegw.common.req.FileGwNotifyReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.filetransform.FileReTransBo;
import cn.caijiajia.fundcore.service.BobankFileGWCallBackService;
import cn.caijiajia.fundcore.service.fundcore.FundCoreService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.lend.pre.IPreLendService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.support.BizFlowEnhanceClient;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class TestControllerTest extends BaseMockTest {

    @InjectMocks
    private TestController controller;
    @Mock
    private IPreLendService preLendService;
    @Mock
    private IRepayService repayService;
    @Mock
    private BizFlowEnhanceClient bizFlowClient;
    @Mock
    private FileTransferService fileTransferService;
    @Mock
    private FundCoreService fundCoreService;
    @Mock
    private BobankFileGWCallBackService bobankFileGWCallBackService;

    @Test
    public void testTestLend() {
        LendForm form = LendForm.builder().build();
        Map<String, Object> map = new HashMap<>();

        when(preLendService.lend(form)).thenReturn(map);
        Map<String, Object> lend = controller.testLend(form);
        Assert.assertEquals(map,lend);
    }

    @Test
    public void testTestRepay() {
        RepayReq repayReq = RepayReq.builder().build();
        RepayResp repayResp = RepayResp.builder().build();

        when(repayService.repay(repayReq)).thenReturn(repayResp);
        RepayResp resp = controller.testRepay(repayReq);
        Assert.assertEquals(repayResp,resp);
    }

    @Test
    public void testRetryBizFlow() {
        String bank = "test";
        String bizKey = "key";
        String bizSerial = "serial";

        when(bizFlowClient.restoreBizFlow(bizKey, bizSerial)).thenReturn(new BizFlowTask() {
            @Override
            public BizflowResp execute() {
                return null;
            }

            @Override
            public BizflowAllResp executeAll() {
                return null;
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
            public Map<String, Object> getFacts() {
                return null;
            }

            @Override
            public Object getRequestParam() {
                return null;
            }

            @Override
            public void setRequestParam(Object o) {

            }

            @Override
            public BizFlowFactory getBizFlowFactory() {
                return null;
            }

            @Override
            public ProcessContext<?> getProcessContext() {
                return null;
            }

            @Override
            public Date getNextHandleTime() {
                return null;
            }

            @Override
            public void setNextHandleTime(Date date) {

            }

            @Override
            public Integer getHandledTimes() {
                return null;
            }

            @Override
            public void cleanHandledTimes() {

            }

            @Override
            public ProcessNode getProcessNode() {
                return null;
            }

            @Override
            public BizFlowStatus getBizFlowStatus() {
                return null;
            }

            @Override
            public void updateFlowInfoPaused() {

            }

            @Override
            public void updateFlowInfoWait() {

            }

            @Override
            public void updateFlowInfoCallback() {

            }

            @Override
            public void updateFlowInfoSuccess() {

            }

            @Override
            public void updateFlowInfoRunning() {

            }

            @Override
            public void updateFlowInfoError() {

            }

            @Override
            public boolean isStateful() {
                return false;
            }

            @Override
            public String getProcessExtraData() {
                return null;
            }

            @Override
            public void setProcessExtraData(String s) {

            }

            @Override
            public String getVersionNo() {
                return null;
            }

            @Override
            public void setVersionNo(String s) {

            }

            @Override
            public void setExceptionExecutedFlowNodeKeys(List<String> list) {

            }

            @Override
            public List<String> getExceptionExecutedFlowNodeKeys() {
                return null;
            }

            @Override
            public void setValidateFlag(Boolean aBoolean) {

            }

            @Override
            public Boolean getValidateFlag() {
                return null;
            }
        });
        controller.retryBizFlow(bank,bizKey,bizSerial);


    }


    @Test
    public void testBobankGw() {
        FileGwNotifyReq req = new FileGwNotifyReq();
        controller.bobankGw(req);
        Mockito.verify(bobankFileGWCallBackService,times(1)).service(req);
    }


    @Test
    public void testTestFileReTrans() {
        FileReTransBo reTransBo = new FileReTransBo();
        controller.testFileReTrans(reTransBo);
        Mockito.verify(fileTransferService,times(1)).reTransResultBo(reTransBo);
    }

    @Test
    public void testNeedFaceDetect(){
        NeedFaceDetectReq needFaceDetectReq = new NeedFaceDetectReq();
        needFaceDetectReq.setBank("QHJT");
        needFaceDetectReq.setUid("e9e1c1a4-502d-4fe5-86f8-4c405a524e21");
        needFaceDetectReq.setCardNo("6228480058761664666");
        needFaceDetectReq.setUserMobile("13163313317");
        needFaceDetectReq.setIdNumber("140105199003072114");
        Mockito.when(fundCoreService.needFaceDetect(any())).thenReturn(new NeedFaceDetectResp());
        controller.testNeedFaceDetect(needFaceDetectReq);


    }
}