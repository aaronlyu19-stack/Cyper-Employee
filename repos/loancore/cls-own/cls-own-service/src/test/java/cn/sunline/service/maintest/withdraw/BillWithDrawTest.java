package cn.sunline.service.maintest.withdraw;

import cn.sunline.BaseTest;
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
public class BillWithDrawTest extends BaseTest {

    @Autowired
    private WithDrawService withDrawService;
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
     * 订单制放款有保费
     */
    @Test
    public void orderWithDrawWithGuarTest() {
        // 放款
        String billNo = withDrawService.billWithDraw(billWithDrawWithGuar, billPpsynWithGuar);
        // 检查担保金额
        withDrawService.checkLoanGuarAmt(billNo);
    }

    /**
     * 订单制放款使用优惠券
     */
    @Test
    public void orderWithDrawWithCouponTest() {
        // 放款
        String billNo = withDrawService.billWithDraw(billWithDrawWithCoupon, billPpsynWithCoupon);
        // 检查优惠金额
        withDrawService.checkLoanCoupAmt(billNo);
    }

    /**
     * 账单制放款仅本息
     */
    @Test
    public void billWithDrawTest() {
        // 放款
        withDrawService.billWithDraw(billWithDraw, billPpsyn);
    }
}
