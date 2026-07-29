package cn.caijiajia.lendengine.service.function;

import cn.caijiajia.lendengine.base.BaseTest;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author handian
 * @Date 2022/8/1 11:18
 * @Description:
 */
@Ignore
public class ConfigFunctionsTest extends BaseTest {

    @Autowired
    private ConfigFunctions functions;

    @Test
    public void test() {
        BankSelectedResult result = functions.resolveBankSelectedResultForBankRoute("FOCUS_LOAN_ZHX_FDB", null);
        Assert.assertEquals(result.getBank(), "FOCUS_LOAN");
        BankSelectedResult result1 = functions.resolveBankSelectedResultForBankRoute("FOCUS_LOAN_ZHX", null);
        Assert.assertEquals(result1.getBank(), "FOCUS_LOAN");
        BankSelectedResult result2 = functions.resolveBankSelectedResultForBankRoute("AIBANKDCP_ZSPH", null);
        Assert.assertEquals(result2.getBank(), "AIBANKDCP");

    }
}
