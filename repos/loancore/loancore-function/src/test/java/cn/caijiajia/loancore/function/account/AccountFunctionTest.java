package cn.caijiajia.loancore.function.account;

import cn.caijiajia.loancore.common.type.StmtRepayDayType;
import cn.caijiajia.loancore.function.bo.StmtRepayDay;
import cn.caijiajia.loancore.function.bo.input.CalcStmtDate;
import cn.caijiajia.loancore.function.bo.rule.StmtAccountDayRule;
import cn.caijiajia.loancore.function.bo.rule.StmtMappingRepayDayRule;
import cn.caijiajia.loancore.function.bo.rule.StmtRepayDayRule;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.time.LocalDate;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/4 2:18 PM
 */
public class AccountFunctionTest {

    @Test
    public void calcStmtDate() {
        LocalDate openAccountDate = LocalDate.of(2024, 9, 1);
        CalcStmtDate calcStmtDate = mockCalcStmtDateConfig(openAccountDate);
        StmtRepayDay stmtRepayDay = AccountFunction.calcStmtDate(calcStmtDate);
        System.out.println(openAccountDate + ":" + JSONObject.toJSONString(stmtRepayDay));
        Assert.assertEquals(1, (int) stmtRepayDay.getPmtDay());
        Assert.assertEquals(18, (int) stmtRepayDay.getStmtDay());

        openAccountDate = LocalDate.of(2024, 9, 19);
        calcStmtDate = mockCalcStmtDateConfig(openAccountDate);
        stmtRepayDay = AccountFunction.calcStmtDate(calcStmtDate);
        System.out.println(openAccountDate + ":" + JSONObject.toJSONString(stmtRepayDay));
        Assert.assertEquals(19, (int) stmtRepayDay.getPmtDay());
        Assert.assertEquals(5, (int) stmtRepayDay.getStmtDay());

        openAccountDate = LocalDate.of(2024, 9, 30);
        calcStmtDate = mockCalcStmtDateConfig(openAccountDate);
        stmtRepayDay = AccountFunction.calcStmtDate(calcStmtDate);
        System.out.println(openAccountDate + ":" + JSONObject.toJSONString(stmtRepayDay));
        Assert.assertEquals(25, (int) stmtRepayDay.getPmtDay());
        Assert.assertEquals(11, (int) stmtRepayDay.getStmtDay());
    }

    private static CalcStmtDate mockCalcStmtDateConfig(LocalDate openAccountDate) {
        CalcStmtDate calcStmtDate = CalcStmtDate.builder()
                .openAccountDate(openAccountDate)
                .stmtRepayDayRule(StmtRepayDayRule
                        .builder()
                        .stmtMappingRepayDays(
                                Lists.newArrayList(
                                        StmtMappingRepayDayRule
                                                .builder()
                                                .adjustRepayDay(15)
                                                .repayDays(Lists.newArrayList(13,14,15))
                                                .build(),
                                        StmtMappingRepayDayRule
                                                .builder()
                                                .adjustRepayDay(25)
                                                .repayDays(Lists.newArrayList(28,29,30,31))
                                                .build()
                                )
                        ).build())
                .stmtAccountDayRule(StmtAccountDayRule.builder().minusDays(14).stmtRepayDayType(StmtRepayDayType.MINUS_DAY).build())
                .build();
        return calcStmtDate;
    }
}