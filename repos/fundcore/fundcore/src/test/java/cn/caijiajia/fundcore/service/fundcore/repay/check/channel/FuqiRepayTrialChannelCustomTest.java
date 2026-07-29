package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class FuqiRepayTrialChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private FuqiRepayTrialChannelCustom custom;
    @Mock
    private CommonRecordService commonRecordService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testGetRepayTrial() {
        StageOrder stageOrder = new StageOrder();
        String stageOrderNo = "test";
        stageOrder.setStageOrderNo(stageOrderNo);
        stageOrder.setFund("fund");
        RepayTrialResp repayTrialResp = RepayTrialResp.builder().trialAmount(new BigDecimal(100)).build();
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .dataJson(JSONObject.parseObject(JSONObject.toJSONString(stageOrder)))
                .build();

        when(commonRecordService.getStageOrder(anyString())).thenReturn(stageOrder);
        when(fundGatewayAdaptor.sendMsg("fund", TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo),
                RepayTrialResp.class)).thenReturn(repayTrialResp);

        custom.getRepayTrial(stageOrderNo);

        Mockito.verify(commonRecordService,times(1)).getStageOrder(anyString());
    }

    @Test
    public void testGetBank() {
        BankEnum bank = custom.getBank();
        Assert.assertEquals(bank,BankEnum.FUQICBHB);
    }
}