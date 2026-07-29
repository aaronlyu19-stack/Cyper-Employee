package cn.caijiajia.fundcore.service.fundcore.bindcard.bank;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.resp.UserStatusQueryResp;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class SrcbCheckBindCardServiceTest extends BaseMockTest {

    @InjectMocks
    SrcbCheckBindCardService service;
    @Mock
    private SequenceUtil sequenceUtil;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private IObtainDataService obtainDataService;

    @Test
    public void userStatusCheck() {
        TryBindCardReq tryBindCardReq = new TryBindCardReq();
        tryBindCardReq.setUid("1111");
        tryBindCardReq.setBank("SRCBANK");
        TransLog transLog = new TransLog();
        transLog.setResult(StatusEnum.SUCCESS.name());
        when(transLogService.getTransLog(anyString(), anyString())).thenReturn(transLog);

        when(sequenceUtil.getSeqNo(anyString(), any())).thenReturn("SEQ_1111111");

        JSONObject jsonObject = new JSONObject();
        when(obtainDataService.obtainData(anyString(), any(), any())).thenReturn(jsonObject);
        UserStatusQueryResp statusQueryResp = new UserStatusQueryResp();
        statusQueryResp.setStatus(StatusEnum.SUCCESS);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(statusQueryResp);
        doNothing().when(transLogService).insertTransLog(any());
        service.userStatusCheck("1111", tryBindCardReq);
    }

    @Test
    public void userStatusQuery() {
    }

    @Test
    public void insertTransLogRecord() {
    }
}