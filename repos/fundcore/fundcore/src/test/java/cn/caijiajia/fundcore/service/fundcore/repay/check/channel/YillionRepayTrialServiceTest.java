package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.seed.CommonRecordService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class YillionRepayTrialServiceTest extends BaseMockTest {

    @InjectMocks
    private YillionRepayTrialService service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private CommonRecordService commonRecordService;
    @Mock
    private LoanClient loanOrdersInfoClient;
    @Mock
    private IObtainDataService obtainDataService;
    @Test
    public void testGetRepayTrial() throws ParseException {
        String stageOrderNo = "test";
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund(BankEnum.YGXJCFC.name());
        stageOrder.setStageOrderNo("CH111111111");

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.toString(), 1);

        RepayTrialResp repayTrialResp = RepayTrialResp.builder()
                .status(StatusEnum.SUCCESS)
                .trialAmount(new BigDecimal("100"))
                .build();
//        when(obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo)).thenReturn(obtainData);
        when(commonRecordService.getStageOrder(anyString())).thenReturn(stageOrder);
        when(fundGatewayAdaptor.sendMsg(anyString(),any(),anyString(),any()))
                .thenReturn(repayTrialResp);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setRepayDate(DateUtils.parseDate("2022-01-28"));
        stagePlan.setTotalAmount(1);
        stagePlan.setStageNo(1);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        Map<String, Map<String, Object> > bankProperties = new HashMap<>();
        Map<String, Object>  map = new HashMap<>();
        map.put("imtateCurDate", "2022-01-28");
        bankProperties.put(stageOrder.getFund(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StageOrdersResp loanOrdersInfo = new StageOrdersResp();
        OrdersInfo ordersInfo = new OrdersInfo();
        List<OrdersInfo.PlanInfo> planInfos = new ArrayList<>();
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStageNo(1);
        planInfo.setRepaymentDate(DateUtils.parseDate("2022-01-01"));
        planInfos.add(planInfo);
        ordersInfo.setPlanInfoList(planInfos);
        loanOrdersInfo.setOrdersInfoList(Arrays.asList(ordersInfo));
        when(loanOrdersInfoClient.getLoanOrdersInfo(any())).thenReturn(loanOrdersInfo);

        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());
        service.getRepayTrial(stageOrderNo);

    }

}