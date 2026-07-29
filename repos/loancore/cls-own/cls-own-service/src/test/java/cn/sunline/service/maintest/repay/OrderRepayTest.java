package cn.sunline.service.maintest.repay;

import cn.sunline.BaseTest;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Ignore
public class OrderRepayTest extends BaseTest {

    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayService repayService;
    @Value("classpath:withdraw/订单制放款仅本息.json")
    private Resource orderWithDraw;
    @Value("classpath:withdraw/随借随还订单制放款仅本息.json")
    private Resource orderWithDrawFreePay;
    @Value("classpath:ppsyn/订单制放款仅本息.json")
    private Resource orderPpsyn;
    @Value("classpath:withdraw/订单制放款使用券优惠金额.json")
    private Resource orderWithDrawWithCoupon;
    @Value("classpath:ppsyn/订单制放款使用券优惠金额.json")
    private Resource orderPpsynWithCoupon;
    @Value("classpath:withdraw/订单制放款减一日息调整金额.json")
    private Resource orderWithDrawWithAdj;
    @Value("classpath:ppsyn/订单制放款减一日息调整金额.json")
    private Resource orderPpsynWithAdj;
    @Value("classpath:withdraw/订单制放款有保费.json")
    private Resource orderWithDrawWithGuar;
    @Value("classpath:ppsyn/订单制放款有保费.json")
    private Resource orderPpsynWithGuar;
    @Value("classpath:withdraw/账单制放款仅本息.json")
    private Resource billWithDraw;
    @Value("classpath:ppsyn/账单制放款仅本息.json")
    private Resource billPpsyn;
    @Value("classpath:withdraw/账单制放款使用券优惠金额.json")
    private Resource billWithDrawWithCoupon;
    @Value("classpath:ppsyn/账单制放款使用券优惠金额.json")
    private Resource billPpsynWithCoupon;
    @Value("classpath:withdraw/账单制放款有保费.json")
    private Resource billWithDrawWithGuar;
    @Value("classpath:ppsyn/账单制放款有保费.json")
    private Resource billPpsynWithGuar;

    /**
     * 各种放款类型订单制：by订单还款
     * 先还首期再全部还款
     */
    @Test
    public void orderRepay() {
        repay(orderWithDrawFreePay, orderPpsyn);
        repay(orderWithDraw, orderPpsyn);
        repay(orderWithDrawWithCoupon, orderPpsynWithCoupon);
        repay(orderWithDrawWithAdj, orderPpsynWithAdj);
        repay(orderWithDrawWithGuar, orderPpsynWithGuar);
    }

    /**
     * 各种放款类型账单制：by订单还款
     * 先还首期再全部还款
     */
    @Test
    public void billRepay() {
        repayBill(billWithDraw, billPpsyn);
        repayBill(billWithDrawWithCoupon, billPpsynWithCoupon);
        repayBill(billWithDrawWithGuar, billPpsynWithGuar);
    }

    private void repay(Resource withDraw, Resource ppsyn) {
        String billNo = withDrawService.orderWithDraw(withDraw, ppsyn);
        repayService.repayPart(billNo);
        repayService.repay(billNo);
    }

    private void repayBill(Resource withDraw, Resource ppsyn) {
        String billNo = withDrawService.billWithDraw(withDraw, ppsyn);
        repayService.repayPart(billNo);
        repayService.repay(billNo);
    }

    /**
     * 协商还款后还款入账
     */
    @Test
    public void repayNegotiate() {
//        repayService.repayPart("BT202204221000024");
        repayService.repay("BT202204221000024");
    }

}
