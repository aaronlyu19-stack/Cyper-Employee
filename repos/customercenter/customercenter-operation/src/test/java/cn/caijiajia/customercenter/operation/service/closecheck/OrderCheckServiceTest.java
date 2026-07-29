package cn.caijiajia.customercenter.operation.service.closecheck;


import base.BaseMockTest;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.feignclient.TradeViewFeignClient;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class OrderCheckServiceTest extends BaseMockTest {

    @Mock
    private TradeViewFeignClient tradeViewFeignClient;

    @InjectMocks
    private OrderCheckService orderCheckService;


    @Mock
    private CustomerCenterOperationConfigs configs;

    /**
     * 返回全部结清的订单
     */
    @Test
    public void testCheckCloseWithSettleOrders() {
        String uid = "testUid";

        // 模拟checkFreeAsset返回null，表示用户没有未结清订单
        when(tradeViewFeignClient.isFreeAsset(uid)).thenReturn(true);

        // 调用待测方法
        CustomerCloseAuditReport result = orderCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.LOAN.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.LOAN.getDesc(), result.getStepName());
        assertEquals(result.getAuditFlag(), true);
        assertEquals(OrderCheckService.ALL_SETTLE_REASON, result.getAuditReason()); // 预期没有审核原因
    }

    /**
     * 返回服务报错
     */
    @Test
    public void testFeignError() {
        String uid = "testUid";

        String errorMsg = "feign error";
        // 模拟checkFreeAsset返回null，表示用户没有未结清订单
        when(tradeViewFeignClient.isFreeAsset(uid)).thenThrow(new CjjServerException(500, errorMsg));

        // 调用待测方法
        CustomerCloseAuditReport result = orderCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.LOAN.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.LOAN.getDesc(), result.getStepName());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), false);
        assertEquals("/tradeorder/view/asset/free/{uid} - 请求失败", result.getAuditReason()); // 预期没有审核原因
    }

    /**
     * 返回未结清订单
     */
    @Test
    public void testCloseAssetOrder() {
        String uid = "testUid";
        List<StagePlanDom> stagePlanDoms = toList("mockData/operation/closeCheck/pendingOrderBo.json",
                StagePlanDom.class);

        // 模拟checkFreeAsset返回null，表示用户没有未结清订单
        when(tradeViewFeignClient.isFreeAsset(uid)).thenReturn(false);
        when(tradeViewFeignClient.queryStagePlan(any())).thenReturn(stagePlanDoms);
        when(configs.getAssetFilterMap()).thenReturn(null);

        // 调用待测方法
        CustomerCloseAuditReport result = orderCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.LOAN.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.LOAN.getDesc(), result.getStepName());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), false);
        assertEquals("系统检测到您有未结清订单，暂无法注销：普通订单：未还 4 笔，本金总计 3700 元", result.getAuditReason()); // 预期没有审核原因

        //有还享花订单
        List<StagePlanDom> stagePlanDomsWithEnjoyPay = toList("mockData/operation/closeCheck" +
                        "/pendingOrderBoWithEnjoyPay.json",
                StagePlanDom.class);
        when(tradeViewFeignClient.queryStagePlan(any())).thenReturn(stagePlanDomsWithEnjoyPay);
        // 调用待测方法
        CustomerCloseAuditReport result1 = orderCheckService.checkClose(uid);
        assertEquals("系统检测到您有未结清订单，暂无法注销：还享花订单：未还总计636 元;普通订单：未还 1 笔，本金总计 500 元", result1.getAuditReason()); // 预期没有审核原因

    }

    /**
     * 返回FILTER 过滤
     */
    @Test
    public void testfilterCloseAssetOrder() {
        String uid = "testUid";
        List<StagePlanDom> stagePlanDoms = toList("mockData/operation/closeCheck/pendingOrderBo.json",
                StagePlanDom.class);

        // 模拟checkFreeAsset返回null，表示用户没有未结清订单
        when(tradeViewFeignClient.isFreeAsset(uid)).thenReturn(false);
        when(tradeViewFeignClient.queryStagePlan(any())).thenReturn(stagePlanDoms);
        Map<String, List<String>> assertFilter = new HashMap<>();
        assertFilter.put(OrderCheckService.ASSET, toList("mockData/operation/closeCheck/assetFilter.json",
                String.class));
        when(configs.getAssetFilterMap()).thenReturn(assertFilter);

        // 调用待测方法
        CustomerCloseAuditReport result = orderCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(CloseCheckTypeEnum.LOAN.name(), result.getStepType());
        assertEquals(CloseCheckTypeEnum.LOAN.getDesc(), result.getStepName());
        assertEquals(result.getAuditFlag(), false);
        assertEquals(result.getSkipAuditFlag(), false);
        assertEquals("系统检测到您有未结清订单，暂无法注销：普通订单：未还 1 笔，本金总计 500 元", result.getAuditReason()); // 预期没有审核原因


        assertFilter.put(OrderCheckService.ASSET_PRODUCT, toList("mockData/operation/closeCheck/assetFilter.json",
                String.class));
        when(configs.getAssetFilterMap()).thenReturn(assertFilter);

        // 调用待测方法
        CustomerCloseAuditReport result_filter_all = orderCheckService.checkClose(uid);
        assertEquals(result_filter_all.getAuditFlag(), true);
        assertEquals("【允许注销】存在不合作资方未结清订单：CH202***28,CH202405261078909,CH202405181305950,CH202***82",
                result_filter_all.getNote()); // 预期没有审核原因
    }
}