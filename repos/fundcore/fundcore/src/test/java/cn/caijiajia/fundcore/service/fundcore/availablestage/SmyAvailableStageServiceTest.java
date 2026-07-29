package cn.caijiajia.fundcore.service.fundcore.availablestage;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.common.ProductRatesInfo;
import cn.caijiajia.fundcore.bo.lend.FundLendParamResp;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class SmyAvailableStageServiceTest extends BaseMockTest {

//    @InjectMocks
//    SmyAvailableStageService service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void getAvailableStages() {

        CreditInfoWithBLOBs creditInfo = new CreditInfoWithBLOBs();
        creditInfo.setCreditStatus(CreditStatusEnum.SUCCESS.name());
        creditInfo.setChannel("SRCBNKA");
        creditInfo.setUid("11111");
        when(creditInfoService.queryCreditInfo(anyString(), anyString(), anyString(), anyString())).thenReturn(creditInfo);

        FundLendParamResp result = new FundLendParamResp();
        result.setStatus(StatusEnum.SUCCESS);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        GetAvailableStagesReq getAvailableStagesReq = new GetAvailableStagesReq();
        getAvailableStagesReq.setAssetId("SRCBNAK");
        getAvailableStagesReq.setBank("SRCBANK");
        getAvailableStagesReq.setUid("CH11111111");
//        service.getAvailableStages(getAvailableStagesReq);
    }
}