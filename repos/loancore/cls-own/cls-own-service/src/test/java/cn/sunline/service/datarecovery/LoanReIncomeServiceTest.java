package cn.sunline.service.datarecovery;

import cn.sunline.BaseTest;
import cn.sunline.cls.own.service.datarecovery.LoanReIncomeService;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2020/12/24.
 */
@Profile("local")
public class LoanReIncomeServiceTest extends BaseTest {

    @Autowired
    private LoanReIncomeService loanReIncomeService;

    @Test
    public void trialAndIncomeWithOrder() {
        String uid = "cyy000055";
        String billNo = "BT210218863791702";
        String bank = "ZBANK";
        boolean isTrial = true;
//        loanReIncomeService.trialAndIncomeWithOrder(uid, billNo, bank, isTrial);
        System.out.println(1);
    }
}
