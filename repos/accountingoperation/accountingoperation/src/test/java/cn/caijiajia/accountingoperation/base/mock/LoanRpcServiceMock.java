package cn.caijiajia.accountingoperation.base.mock;

import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradebase.test.BaseMock;
import com.google.common.collect.Lists;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;

/**
 * @author wuxiaoxing
 * @date 2020-04-08 19:42
 */

public class LoanRpcServiceMock extends BaseMock<LoanRpcService> {

    @Override
    public void initMock(LoanRpcService loanRpcService) {
    //
    //     when(loanRpcService.getCustomerByCustomerNo(Mockito.anyString())).then(invocationOnMock -> CustomerResp.builder()
    //             .customerNo(invocationOnMock.getArgument(0))
    //             .build());
    //
    //     when(loanRpcService.getCustomerByUid(Mockito.anyString())).then(invocationOnMock -> CustomerResp.builder()
    //             .auditMobile("15894913109")
    //             .availableLimit(1990000)
    //             .creditLimit(1990000)
    //             .customerNo("0162792741")
    //             .defaultDebitCard("f21deb62-58b0-4de5-9047-5e1a215dc4ce")
    //             .mobile("15894913109")
    //             .name("莎日娜")
    //             .build());
    //
    //     when(loanRpcService.getOrdersInfo(Mockito.any(StageOrdersReq.class))).then((Answer <StageOrdersResp>) invocationOnMock -> {
    //         StageOrdersReq stageOrdersReq = invocationOnMock.getArgument(0);
    //         List<OrdersInfo> ordersInfoList = Lists.newArrayList();
    //         for (String orderNo : stageOrdersReq.getOrderNo()){
    //             OrdersInfo ordersInfo = OrdersInfo.builder()
    //                     .assetId(BankEnum.FUQICEB.name())
    //                     .createdAt(DateUtil.convert2Date("2020-01-22 20:13:45",DateUtil.ALL))
    //                     .bank(BankEnum.FUQICEB.name())
    //                     .uid(stageOrdersReq.getUid())
    //                     .businessType(BusinessTypeEnum.BALANCE_TRANSFER.name())
    //                     .orderNo(orderNo)
    //                     .accountNo("016279274101")
    //                     .channel("HNB")
    //                     .exceedStatus("LENDING")
    //                     .annualFeeRate(new BigDecimal(35.99))
    //                     .build();
    //             ordersInfoList.add(ordersInfo);
    //         }
    //         return StageOrdersResp.builder()
    //                 .ordersInfoList(ordersInfoList)
    //                 .build();
    //     });
    //
    }
}
