package cn.caijiajia.loancore.component.service.repay;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.processor.repay.RepayConfigProcessor;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RepayConfigProcessorTest extends BaseTestWithoutSpring {
    private String billNo = "BTOO1";
    public static final String CASE_BASE_PATH = "repay/income/case/case1_repayConfig";

    @Test
    public void rechargeConfig() {
        RepayConfig repayConfig = readFile(CASE_BASE_PATH, RepayConfig.class);
        Map<String, RepayConfig> map = Maps.newHashMap();
        map.put(billNo, repayConfig);
        RepayBO repayBO = repayBO();
        RepayUtilService.rechargeConfig(repayBO, map);
        Assert.assertEquals(Indicator.N, repayBO.getRepayLoanList().get(0).getRecharge());

    }

    @Test
    public void rechargeConfigChange() {
        RepayConfig repayConfig = readFile(CASE_BASE_PATH, RepayConfig.class);
        List<String> collect = Arrays.stream(RepaySceneEnum.values()).map(Enum::name).collect(Collectors.toList());
        repayConfig.setIncomeWithBankCondition(collect);
        Map<String, RepayConfig> map = Maps.newHashMap();
        map.put(billNo, repayConfig);
        RepayBO repayBO = repayBO();
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        RepayUtilService.rechargeConfig(repayBO, map);
        Assert.assertEquals(Indicator.Y, repayBO.getRepayLoanList().get(0).getRecharge());
    }


    private RepayBO repayBO() {
        RepayBO repayBO = new RepayBO();
        repayBO.setRepayLoanList(Lists.newArrayList(buildRepayLoanBO()));
        return repayBO;
    }

    private RepayLoanBO buildRepayLoanBO() {
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setRecharge(Indicator.N);
        repayLoanBO.setBillNo(billNo);
        repayLoanBO.setRepayTermList(Lists.newArrayList(buildRepayTermBO()));
        repayLoanBO.setRepayTermRechargeList(Lists.newArrayList(repayTermRechargeBO()));
        return repayLoanBO;
    }

    private RepayTermRechargeBO repayTermRechargeBO(){
        RepayTermRechargeBO repayTermBO = new RepayTermRechargeBO();
        repayTermBO.setTermNo(1);
        return repayTermBO;
    }

    private RepayTermBO buildRepayTermBO(){
        RepayTermBO repayTermBO = new RepayTermBO();
        repayTermBO.setTermNo(1);
        repayTermBO.setRepaySceneEnum(RepaySceneEnum.EARLY_REPAY);
        return repayTermBO;
    }
}
