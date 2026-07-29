package cn.caijiajia.fundcore.service.fundcore.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.bizflow.common.api.BizFlowFactory;
import cn.caijiajia.bizflow.common.api.BizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.resp.BizflowAllResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowEnhanceClient;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class CommonBindCardServiceTest extends BaseMockTest {

    @InjectMocks
    CommonBindCardService service;
    @Mock
    private BizFlowEnhanceClient bizFlowClient;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private IObtainDataService obtainDataService;
    @Mock
    private BindCardService bindCardService;
    
    @Test
    public void tryBindCard() {
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK1");
        tryBindCardReq.setCardNo("1111");

        Map<String, String> bindCardMap = new HashMap<>();
        bindCardMap.put("DEFAULT", "bskey");
        when(configs.getTryBindCardBsKey()).thenReturn(bindCardMap);
        BizflowResp<BindCardBo> bindCardBoBizflowResp = new BizflowResp<>();
        BindCardBo bindCardBo = new BindCardBo();
        TryBindCardResp tryBindCardResp = new TryBindCardResp();
        tryBindCardResp.setCode("0000");
        bindCardBo.setTryBindCardResp(tryBindCardResp);
        bindCardBoBizflowResp.setRequestParam(bindCardBo);
        when(bizFlowClient.runBizFlow(any())).thenReturn(bindCardBoBizflowResp);
        service.tryBindCard(tryBindCardReq);
    }

    @Test
    public void getTryBindCardResult() {

        when(creditInfoService.obtainFundOpenId(any())).thenReturn("1111");

        JSONObject jsonObject = new JSONObject();
        when(obtainDataService.obtainData(anyString(), any(), any())).thenReturn(jsonObject);
        UserRegisterResult userRegisterResult = new UserRegisterResult();
        userRegisterResult.setStatus(StatusEnum.SUCCESS);
        userRegisterResult.setOpenId("CH111");

        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        tryBindCardResult.setStatus(StatusEnum.FAIL);
        tryBindCardResult.setFundSend(true);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(userRegisterResult).thenReturn(tryBindCardResult);

        when(sequenceUtil.getSeqNo(anyString(), any())).thenReturn("1111");
        when(bindCardService.alreadyBindCard(any(TryBindCardReq.class))).thenReturn(true);
        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfo(any())).thenReturn(creditInfo);

        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK");
        tryBindCardReq.setCardNo("1111");
        service.getTryBindCardResult(tryBindCardReq);
    }

    @Test
    public void getNeedTryBindCardResult() {

        JSONObject jsonObject = new JSONObject();
        when(obtainDataService.obtainData(anyString(), any(), any())).thenReturn(jsonObject);
        when(bindCardService.alreadyBindCard(any(TryBindCardReq.class))).thenReturn(true);

        TryBindCardResult tryBindCardResult = new TryBindCardResult();
        tryBindCardResult.setStatus(StatusEnum.FAIL);
        tryBindCardResult.setFundSend(true);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(tryBindCardResult);
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK");
        tryBindCardReq.setCardNo("1111");
        service.getNeedTryBindCardResult(tryBindCardReq);
    }

    @Test
    public void confirmBindCard() {
        Map<String, String> bindCardMap = new HashMap<>();
        bindCardMap.put("SRCBANK", "bskey");
        when(configs.getConfirmBindCardBsKey()).thenReturn(bindCardMap);

        when(bizFlowClient.newBizFlow(any())).thenReturn(new BizFlowTask() {
            @Override
            public BizflowResp execute() {
                BizflowResp bizflowResp = new BizflowResp();
                BindCardBo bindCardBo = new BindCardBo();
                bizflowResp.setRequestParam(bindCardBo);
                return bizflowResp;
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
        ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
        confirmBindCardReq.setBank("SRCBANK");
        service.confirmBindCard(confirmBindCardReq);
    }

    @Test
    public void getConfirmBindCardResult() {

        when(creditInfoService.obtainFundOpenId(any())).thenReturn("1111");

        JSONObject jsonObject = new JSONObject();
        when(obtainDataService.obtainData(anyString(), any(), any())).thenReturn(jsonObject);

        CreditInfo creditInfo = new CreditInfo();
        when(creditInfoService.queryCreditInfo(any())).thenReturn(creditInfo);

        ConfirmBindCardResult result = new ConfirmBindCardResult();
        result.setStatus(StatusEnum.FAIL);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
        confirmBindCardReq.setBank("SRCBANK");
        confirmBindCardReq.setUid("11111");
        ValidationLog vLog = new ValidationLog();
        service.getConfirmBindCardResult(confirmBindCardReq,vLog);
    }

    @Test
    public void getChangeBindCardV2Result() {


        JSONObject jsonObject = new JSONObject();
        when(obtainDataService.obtainData(anyString(), any(), any())).thenReturn(jsonObject);

        ConfirmBindCardResult result = new ConfirmBindCardResult();
        result.setStatus(StatusEnum.FAIL);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
        confirmBindCardReq.setBank("SRCBANK");
        confirmBindCardReq.setUid("11111");
        ValidationLog vLog = new ValidationLog();
        service.getChangeBindCardV2Result(confirmBindCardReq,vLog);
    }

    @Test
    public void queryBindCardResult() {

        ConfirmBindCardResult result = new ConfirmBindCardResult();
        result.setStatus(StatusEnum.FAIL);

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        ConfirmBindCardReq confirmBindCardReq = new ConfirmBindCardReq();
        confirmBindCardReq.setBank("SRCBANK");
        confirmBindCardReq.setUid("11111");
        ValidationLog vLog = new ValidationLog();
        service.queryBindCardResult(confirmBindCardReq,vLog);
    }
}