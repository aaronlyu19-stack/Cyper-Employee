package cn.caijiajia.accountingoperation.service.impl.resolver.deduction;

import cn.caijiajia.accountingoperation.common.bo.ChargeUpInfoBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.ManualDeductionRpcService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import com.alibaba.csp.sentinel.util.AssertUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.mockito.runners.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.when;

@Ignore
@RunWith(MockitoJUnitRunner.class)
public class StagePlanResolverTest {

    @InjectMocks
    StagePlanResolver stagePlanResolver;

    @Mock
    ManualDeductionRpcService manualDeductionRpcService;

    @Mock
    Configs configs;

    public static void main(String[] args) {
        Map<String, String> map = Maps.newHashMap();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            System.out.println("entry.getValue() = " + entry.getValue());

        }

        List<ChargeUpInfoBo> chargeUpInfoBos = Lists.newArrayList();
        Map<String, List<ChargeUpInfoBo>> collect = chargeUpInfoBos.stream().distinct().collect(Collectors.groupingBy(ChargeUpInfoBo::getBankSerial));
        System.out.println("collect = " + collect);
    }

    @Test
    public void validateAnyRepayOrderTest() {
        StagePlanResolver resolver = new StagePlanResolver();
        Object o = null;

        List<OrderInfo.PlanInfo> planInfoList = Lists.newArrayList();
        OrderInfo.PlanInfo planInfo = new OrderInfo.PlanInfo();
        planInfo.setLendStatus("LENDING");
        planInfo.setStageNo(1);
        planInfo.setStagePlanNo("planNoA");
        planInfo.setExceedStatus("M0");
        planInfo.setRepaymentDate(DateUtil.conver2Date("20200626"));
        planInfoList.add(planInfo);

        planInfo = new OrderInfo.PlanInfo();
        planInfo.setLendStatus("LENDING");
        planInfo.setStageNo(2);
        planInfo.setStagePlanNo("planNoA");
        planInfo.setRepaymentDate(DateUtil.conver2Date("20200726"));
        planInfo.setExceedStatus("M1");
        planInfoList.add(planInfo);

        planInfo = new OrderInfo.PlanInfo();
        planInfo.setLendStatus("LENDING");
        planInfo.setStagePlanNo("planNoA");
        planInfo.setExceedStatus("M1");
        planInfo.setRepaymentDate(DateUtil.conver2Date("20200826"));
        planInfo.setStageNo(3);
        planInfoList.add(planInfo);

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setStage(3);
        orderInfo.setUid("a");
        orderInfo.setProduct("ANY_REPAY");
        orderInfo.setOrderNo("order1");
        orderInfo.setPlanInfoList(planInfoList);

        List<String> stagePlanNoList = Lists.newArrayList("planNoA");
        Map<String, OrderInfo> orderInfoMap = new HashMap<>();
        orderInfoMap.put("planNoA", orderInfo);

        ManualDeductionInput manualDeductionInput = new ManualDeductionInput();
        manualDeductionInput.setUid("a");
        manualDeductionInput.setAllocationTag(true);
        manualDeductionInput.setStagePlanNoList(stagePlanNoList);

        when(manualDeductionRpcService.getOrderInfoMap(any(), anyObject())).thenReturn(orderInfoMap);
        when(manualDeductionRpcService.isAnyPayOrder(any())).thenReturn(true);

        Map<String, Object> map = new HashMap<>();
        map.put("REPAY_RULE_SWITCH", "0");
        when(configs.getManualCommonConfig()).thenReturn(map);

        when(manualDeductionRpcService.isFinalStatus(any(), any())).thenReturn(true);

        TradeSubmitReq.TradeSubmitReqBuilder tradeSubmitBuilder =
                stagePlanResolver.resolveManualDeduction(TradeSubmitReq.builder(), manualDeductionInput);
        System.out.println(tradeSubmitBuilder.toString());
        AssertUtil.notEmpty(tradeSubmitBuilder.toString(), "tradeSubmitReq builder error");
    }
}
