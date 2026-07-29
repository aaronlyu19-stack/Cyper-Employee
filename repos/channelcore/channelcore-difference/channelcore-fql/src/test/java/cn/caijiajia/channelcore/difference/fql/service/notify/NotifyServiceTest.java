package cn.caijiajia.channelcore.difference.fql.service.notify;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendQueryServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/13 16:32
 */
public class NotifyServiceTest {

    @InjectMocks
    private NotifyService notifyService;

    @Mock
    private CommonService commonService;

    @Mock
    private LendQueryServiceImpl lendQueryService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void repayResultNotify() {
    }

    @Test
    public void lendNotify() {

        // 创建LendOrder对象
        LendOrder lendOrder = new LendOrder();
        lendOrder.setCuid("testCuid");
        lendOrder.setSerial("testSerial");
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setMessage("testMessage");
        lendOrder.setLentTime(new Date());
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setCreatedAt(new Date());
        lendOrder.setAmount(100000L);

        // 设置Mock对象的行为
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(null);

        // 调用被测试方法
        notifyService.lendNotify(lendOrder);

    }

    @Test
    public void loanNotify() {
        // Arrange
        LendOrder lendOrder = new LendOrder();
        lendOrder.setUid("123");
        lendOrder.setOrderNo("456");
        lendOrder.setCuid("789");
        lendOrder.setSerial("101");
        lendOrder.setStage(1);

        List<String> stagePlanNoList = new ArrayList<>();
        stagePlanNoList.add("plan1");
        stagePlanNoList.add("plan2");

        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid("123");
        lendQueryReq.setOrderNo("456");

        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setPlanInfoList(Lists.newArrayList());
        OrdersInfo.PlanInfo planInfo1 = new OrdersInfo.PlanInfo();
        planInfo1.setStagePlanNo("plan1");
        planInfo1.setPaidAmount(100);
        planInfo1.setAmount(200);
        planInfo1.setPrincipal(100);
        planInfo1.setFee(10);
        planInfo1.setWarrantyFee(5);
        planInfo1.setPrepaymentFee(5);
        planInfo1.setLateFee(6);
        planInfo1.setInterest(10);
        planInfo1.setRepaidAt(new Date());
        planInfo1.setRepaymentDate(new Date());
        ordersInfo.getPlanInfoList().add(planInfo1);

        OrdersInfo.PlanInfo planInfo2 = new OrdersInfo.PlanInfo();
        planInfo2.setStagePlanNo("plan2");
        planInfo2.setPaidAmount(200);
        planInfo2.setAmount(300);
        planInfo2.setPrincipal(200);
        planInfo2.setFee(20);
        planInfo2.setWarrantyFee(10);
        planInfo2.setPrepaymentFee(10);
        planInfo2.setLateFee(6);
        planInfo2.setInterest(10);
        planInfo2.setRepaidAt(new Date());
        planInfo2.setRepaymentDate(new Date());
        ordersInfo.getPlanInfoList().add(planInfo2);

        Mockito.when(lendQueryService.lendQuery(Mockito.any())).thenReturn(ordersInfo);

        // Act
        notifyService.loanNotify(lendOrder, stagePlanNoList);

    }
}