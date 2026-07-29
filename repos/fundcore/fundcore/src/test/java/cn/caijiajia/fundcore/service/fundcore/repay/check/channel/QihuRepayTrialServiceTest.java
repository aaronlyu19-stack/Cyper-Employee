package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

public class QihuRepayTrialServiceTest extends BaseMockTest {

    @InjectMocks
    private QihuRepayTrialService service;
    @Mock
    private PsbcxjRepayTrialService repayTrialService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private IObtainDataService obtainDataService;

    @Test
    public void testGetRepayTrial() {
        String stageOrderNo = "test";
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("fund");

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .resultMap(resultMap)
                .uid(stageOrder.getUid())
                .repayReq(RepayReq.builder().uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .loanNo(stageOrder.getLoanReceiptNo())
                .build();
        JSONObject obtainData = new JSONObject();
        RepayTrialResp repayTrialResp = RepayTrialResp.builder().build();
//        when(obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo)).thenReturn(obtainData);
        when(stageOrderService.getStageOrderByStageOrderNo(stageOrderNo)).thenReturn(stageOrder);
        when(fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class))
                .thenReturn(repayTrialResp);

        service.getRepayTrial(stageOrderNo);

        Mockito.verify(stageOrderService,times(1)).getStageOrderByStageOrderNo(stageOrderNo);

        when(stageOrderService.getStageOrderByStageOrderNo(stageOrderNo)).thenReturn(null);
        Integer s = service.getRepayTrial(stageOrderNo);
        Assert.assertNull(s);
    }

    @Test
    public void testTestGetRepayTrial() {
        StageOrder stageOrder = new StageOrder();
        List<RepayPlanStoreResult.RepayPlan> fundPlans = Lists.newArrayList();
        when(repayTrialService.getRepayTrial(stageOrder, fundPlans)).thenReturn(5);

        Integer repayTrial = service.getRepayTrial(stageOrder, fundPlans);
        Assert.assertEquals(5,repayTrial.intValue());
    }
}