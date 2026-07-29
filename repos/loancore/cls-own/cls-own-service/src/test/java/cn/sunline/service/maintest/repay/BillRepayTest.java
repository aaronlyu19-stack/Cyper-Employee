package cn.sunline.service.maintest.repay;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import cn.sunline.service.repay.RepayPrepare;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Ignore
public class BillRepayTest extends BaseTest {

    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayService repayService;
    @Autowired
    private RepayPrepare repayPrepare;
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

    @Test
    public void stmtRepay(){
        repay(billWithDraw, billPpsyn);
        repay(billWithDrawWithCoupon, billPpsynWithCoupon);
        repay(billWithDrawWithGuar, billPpsynWithGuar);
    }

    /**
     * 单账单先部分再全额还款
     * 多账单先部分再全额还款
     * @param withDraw
     * @param ppsyn
     */
    private void repay(Resource withDraw, Resource ppsyn) {
        String billNo = withDrawService.billWithDraw(withDraw, ppsyn);
        LoanInfoNewItem loanInfoNewItem = repayPrepare.getLoanInfoNewItem(billNo);
        String uid = loanInfoNewItem.getUid();
        List<String> stmtNos = loanInfoNewItem.getTermList().stream().map(LoanTermNewItem::getStmtNo).collect(Collectors.toList());
        String stmtNo = stmtNos.get(0);
        repayService.repayPartWithStmt(uid,stmtNo);
        repayService.repayWithStmt(uid,stmtNo);
        stmtNos.remove(stmtNo);
        repayService.repayPartWithStmt(uid,stmtNos);
        repayService.repayWithStmt(uid,stmtNos);
    }

    /**
     * 百信提前还当期
     */
    @Test
    public void repay1() {
        String stmtNo = "202302";
        String uid = "32b8701d-dddf-469b-a241-96d9245f8ad0";
//        repayService.repayPartWithStmt(uid,stmtNo);
        repayService.repayWithStmt(uid,stmtNo);
    }
}
