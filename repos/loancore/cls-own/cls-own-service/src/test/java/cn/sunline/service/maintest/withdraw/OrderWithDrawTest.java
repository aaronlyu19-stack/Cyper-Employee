package cn.sunline.service.maintest.withdraw;

import cn.sunline.BaseTest;
import cn.sunline.service.repay.RepayPrepare;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;


/**
 * 〈一句话功能简述〉<br>
 *
 * @author wangtaotao
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Ignore
public class OrderWithDrawTest extends BaseTest {

    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayPrepare prepare;
    @Value("classpath:withdraw/订单制放款仅本息.json")
    private Resource orderWithDraw;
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

    /**
     * 订单制放款有保费
     */
    @Test
    public void orderWithDrawWithGuarTest() {
        // 开户放款
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithGuar, orderPpsynWithGuar);
        // 检查担保金额
        withDrawService.checkLoanGuarAmt(billNo);
    }

    /**
     * 订单制放款使用优惠券
     */
    @Test
    public void orderWithDrawWithAdjTest() {
        // 开户放款
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithAdj, orderPpsynWithAdj);
        // 检查调整金额
        withDrawService.checkLoanAdjAmt(billNo);
    }

    /**
     * 订单制放款使用优惠券
     */
    @Test
    public void orderWithDrawWithCouponTest() {
        // 开户放款
        String billNo = withDrawService.orderWithDraw(orderWithDrawWithCoupon, orderPpsynWithCoupon);
        // 检查优惠金额
        withDrawService.checkLoanCoupAmt(billNo);
    }

    /**
     * 订单制放款
     */
    @Test
    public void orderWithDrawTest() {
        // 开户放款
        withDrawService.orderWithDraw(orderWithDraw, orderPpsyn);
    }

}
