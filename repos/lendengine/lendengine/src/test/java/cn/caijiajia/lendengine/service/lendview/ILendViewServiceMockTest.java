package cn.caijiajia.lendengine.service.lendview;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.preloan.PreLoanStatus;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.PendingLendRequestExample;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.impl.lendview.LendViewServiceImpl;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author handian
 * @Date 2022/5/30 9:45
 * @Description:
 */
public class ILendViewServiceMockTest extends BaseMockTest {

    @InjectMocks
    private LendViewServiceImpl lendViewService;

    @Mock
    private TLendApplyMapper lendApplyMapper;

    @Mock
    private LightAssetProxyService lightAssetProxyService;

    @Mock
    private PendingLendRequestMapper pendingLendRequestMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    public static List<TLendApply> getTlendApply() {
        List<TLendApply> tLendApplies = Lists.newArrayList();

        for (int i = 0; i < 5; i++) {
            TLendApply lendApply = new TLendApply();
            lendApply.setId(Long.valueOf(i));
            lendApply.setUid("abc");
            lendApply.setAccountType("tt_cash");
            if (i == 0) {
                lendApply.setApplyStatus(LendApplyStatus.lent.name());
            } else if (i == 1) {
                lendApply.setApplyStatus(LendApplyStatus.rejected.name());
            } else if (i == 2) {
                lendApply.setApplyStatus(LendApplyStatus.auditing.name());
            } else if (i == 3) {
                lendApply.setApplyStatus(LendApplyStatus.lendFailed.name());
            } else if (i == 4) {
                lendApply.setApplyStatus(LendApplyStatus.lending.name());
            }
            lendApply.setApplyTime(new Date());
            lendApply.setAssetBank(BankEnum.AIBANK.name());
            lendApply.setAssetProductId(BankEnum.AIBANK.name());
            lendApply.setBizType(BizTypeCode.CASH.name());
            lendApply.setBizSerial(IDUtils.genId());
            if (i == 0) {
                lendApply.setOrderNo("JX124");
            } else {
                lendApply.setOrderNo("124");
            }
            lendApply.setCreatedAt(new Date());
            lendApply.setUpdatedAt(new Date());
            lendApply.setStage(Byte.valueOf(i + ""));
            tLendApplies.add(lendApply);
        }
        return tLendApplies;
    }

    @Test
    public void test() {
        QueryOrderInfoReq req = QueryOrderInfoReq.builder()
                .uid("e44ff3ee-8864-4402-a417-f7d9997a24cc")
                .build();
        List<TLendApply> tLendApplies = getTlendApply();
        Mockito.when(lendApplyMapper.selectByExample(Mockito.any())).thenReturn(tLendApplies);
        Mockito.doNothing().when(lightAssetProxyService).handleForSingleLentStatus(Mockito.any());
        QueryOrderInfoResp queryOrderInfoResp = lendViewService.queryOrderInfo(req);
        System.out.println(queryOrderInfoResp);
    }

    @Test
    public void closeOrderStatusCheck_NoUnfinishedOrders_ReturnsFalseRefuseClose() {
        //不存在非终态订单
        String uid = "testUid";
        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class))).thenReturn(Arrays.asList());
        when(pendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class))).thenReturn(Arrays.asList());

        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        //可注销
        assertTrue(result.getCanClose());
        assertTrue(result.getUnfinishedOrders().isEmpty());
        verify(lendApplyMapper, times(1)).selectByExample(any(TLendApplyExample.class));
        verify(pendingLendRequestMapper, times(1)).selectByExample(any(PendingLendRequestExample.class));
    }

    @Test
    public void closeOrderStatusCheck_HasUnfinishedLendApply_ReturnsTrueRefuseClose() {
        // 存在非终态借款订单
        String uid = "testUid";
        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setAssetProductId("ASSET001");
        lendApply.setUid(uid);
        lendApply.setApplyStatus(LendApplyStatus.init.name());

        List<TLendApply> lendApplies = Arrays.asList(lendApply);
        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class))).thenReturn(lendApplies);
        when(pendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class))).thenReturn(Arrays.asList());

        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        //不可注销
        assertFalse(result.getCanClose());
        assertEquals(1, result.getUnfinishedOrders().size());
        assertEquals("ORDER001", result.getUnfinishedOrders().get(0).getOrderNo());
        assertEquals("ASSET001", result.getUnfinishedOrders().get(0).getAssetId());
    }

    @Test
    public void closeOrderStatusCheck_HasUnfinishedPendingLendRequest_ReturnsTrueRefuseClose() {
        // 存在非终态预借款流水
        String uid = "testUid";
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setLendToken("TOKEN001");
        pendingLendRequest.setAssetId("ASSET002");
        pendingLendRequest.setUid(uid);
        pendingLendRequest.setStatus(PreLoanStatus.PROCESSING.name());

        List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);
        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class))).thenReturn(Arrays.asList());
        when(pendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class))).thenReturn(pendingLendRequests);

        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        //不可注销
        assertFalse(result.getCanClose());
        assertEquals(1, result.getUnfinishedOrders().size());
        assertEquals("TOKEN001", result.getUnfinishedOrders().get(0).getOrderNo());
        assertEquals("ASSET002", result.getUnfinishedOrders().get(0).getAssetId());
    }

    @Test
    public void closeOrderStatusCheck_HasBothUnfinishedOrders_DuplicateOrderRemoved_ReturnsCorrectOrderInfos() {
        //存在多个非终态订单
        String uid = "testUid";

        // 模拟借款申请订单
        TLendApply lendApply = new TLendApply();
        String orderNo = "ORDER001";
        lendApply.setOrderNo(orderNo);
        lendApply.setAssetProductId("ASSET001");
        lendApply.setUid(uid);
        lendApply.setApplyStatus(LendApplyStatus.init.name());

        // 模拟预借款流水，订单号与借款申请相同
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setOrderNo(orderNo);  // 相同订单号
        pendingLendRequest.setLendToken("TOKEN001");
        pendingLendRequest.setAssetId("ASSET002");
        pendingLendRequest.setUid(uid);
        pendingLendRequest.setStatus(PreLoanStatus.PROCESSING.name());

        List<TLendApply> lendApplies = Arrays.asList(lendApply);
        List<PendingLendRequest> pendingLendRequests = new ArrayList<>();
        pendingLendRequests.add(pendingLendRequest);

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class))).thenReturn(lendApplies);
        when(pendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class))).thenReturn(pendingLendRequests);

        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        //不可注销
        assertFalse(result.getCanClose());
        // 预借款流水应该被去重，只保留借款申请订单
        assertEquals(1, result.getUnfinishedOrders().size());
        assertEquals(orderNo, result.getUnfinishedOrders().get(0).getOrderNo());
        assertEquals("ASSET001", result.getUnfinishedOrders().get(0).getAssetId());
    }

    @Test
    public void closeOrderStatusCheck_HasBothUnfinishedOrders_NoDuplicate_ReturnsAllOrderInfos() {
        String uid = "testUid";
        // 模拟借款申请订单
        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setAssetProductId("ASSET001");
        lendApply.setUid(uid);
        lendApply.setApplyStatus(LendApplyStatus.init.name());

        // 模拟预借款流水，订单号与借款申请不同
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        pendingLendRequest.setOrderNo("ORDER002");
        pendingLendRequest.setLendToken("TOKEN001");
        pendingLendRequest.setAssetId("ASSET002");
        pendingLendRequest.setUid(uid);
        pendingLendRequest.setStatus(PreLoanStatus.PROCESSING.name());

        List<TLendApply> lendApplies = Arrays.asList(lendApply);
        List<PendingLendRequest> pendingLendRequests = Arrays.asList(pendingLendRequest);

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class))).thenReturn(lendApplies);
        when(pendingLendRequestMapper.selectByExample(any(PendingLendRequestExample.class))).thenReturn(pendingLendRequests);

        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);
        //不可注销
        assertFalse(result.getCanClose());
        // 两个订单都应存在
        assertEquals(2, result.getUnfinishedOrders().size());
    }

}
