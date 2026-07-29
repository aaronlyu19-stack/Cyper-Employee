package cn.caijiajia.loancore.function.fee;

import cn.caijiajia.loancore.common.type.CalcInterestType;
import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.common.type.RepayMethod;
import cn.caijiajia.loancore.function.bo.TermPrincipalInterest;
import cn.caijiajia.loancore.function.bo.input.CalcTermPrincipalInterest;
import cn.caijiajia.loancore.function.fee.lend.PrincipalAndInterestFunction;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/2 3:10 PM
 */
public class PrincipalAndInterestFunctionTest {

    @Test
    public void testCalcTermPrincipalInterest() {
        CalcTermPrincipalInterest calc = new CalcTermPrincipalInterest();
        calc.setAnnualRate(BigDecimal.valueOf(0.22));
        calc.setLoanPrincipal(BigDecimal.valueOf(10000));
        calc.setLendingDate(LocalDate.of(2024, 9, 1));
        calc.setCycleIntervalValue(1);
        calc.setLoanTerm(11);
        calc.setCycleType(CycleType.M);
        calc.setRepayMethod(RepayMethod.AI);
//        calc.setTermDaysMap(mockTermDaysMap(calc.getLoanTerm()));
        List<TermPrincipalInterest> actualList = PrincipalAndInterestFunction.calcTermPrincipalInterest(calc);
        System.out.println(JSONObject.toJSONString(actualList));
        String expectStr = "[{\"interest\":183.333333333330000,\"principal\":828.783429656788495,\"termNo\":1},{\"interest\":168.138970456289154,\"principal\":843.977792533829341,\"termNo\":2},{\"interest\":152.666044259835897,\"principal\":859.450718730282598,\"termNo\":3},{\"interest\":136.909447749781003,\"principal\":875.207315240337492,\"termNo\":4},{\"interest\":120.863980303708440,\"principal\":891.252782686410055,\"termNo\":5},{\"interest\":104.524345954457887,\"principal\":907.592417035660608,\"termNo\":6},{\"interest\":87.885151642137745,\"principal\":924.231611347980750,\"termNo\":7},{\"interest\":70.940905434091739,\"principal\":941.175857556026756,\"termNo\":8},{\"interest\":53.686014712231562,\"principal\":958.430748277886933,\"termNo\":9},{\"interest\":36.114784327137288,\"principal\":976.001978662981207,\"termNo\":10},{\"interest\":18.221414718316291,\"principal\":993.895348271815765,\"termNo\":11}]";
        check(expectStr, actualList);
    }
    @Test
    public void testCalcTermPrincipalInterestByDay() {
        CalcTermPrincipalInterest calc = new CalcTermPrincipalInterest();
        calc.setAnnualRate(BigDecimal.valueOf(0.22));
        calc.setLoanPrincipal(BigDecimal.valueOf(10000));
        calc.setLendingDate(LocalDate.of(2024, 9, 1));
        calc.setCycleIntervalValue(1);
        calc.setLoanTerm(11);
        calc.setCycleType(CycleType.M);
        calc.setRepayMethod(RepayMethod.AI);
        calc.setCalcInterestType(CalcInterestType.BY_DAY);
        calc.setTermDaysMap(mockTermDaysMap(calc.getLoanTerm()));
        List<TermPrincipalInterest> actualList = PrincipalAndInterestFunction.calcTermPrincipalInterest(calc);
        System.out.println(JSONObject.toJSONString(actualList));
        String expectStr = "[{\"interest\":6.111111111110000,\"principal\":1006.005651879008495,\"termNo\":1},{\"interest\":10.992659758812547,\"principal\":1001.124103231305948,\"termNo\":2},{\"interest\":14.653595448961759,\"principal\":997.463167541156736,\"termNo\":3},{\"interest\":17.099883966848850,\"principal\":995.016879023269645,\"termNo\":4},{\"interest\":18.334525605990514,\"principal\":993.782237384127981,\"termNo\":5},{\"interest\":18.357562523447477,\"principal\":993.759200466671018,\"termNo\":6},{\"interest\":17.166075253137625,\"principal\":994.950687736980870,\"termNo\":7},{\"interest\":14.754168355602772,\"principal\":997.362594634515723,\"termNo\":8},{\"interest\":11.112945129564279,\"principal\":1001.003817860554216,\"termNo\":9},{\"interest\":6.230471257035813,\"principal\":1005.886291733082682,\"termNo\":10},{\"interest\":0.091727199423790,\"principal\":13.645368509326686,\"termNo\":11}]";
        check(expectStr, actualList);
    }
    @Test
    public void testCalcTermPrincipal() {
        CalcTermPrincipalInterest calc = new CalcTermPrincipalInterest();
        calc.setAnnualRate(BigDecimal.valueOf(0.22));
        calc.setLoanPrincipal(BigDecimal.valueOf(10000));
        calc.setLendingDate(LocalDate.of(2024, 9, 1));
        calc.setCycleIntervalValue(1);
        calc.setLoanTerm(11);
        calc.setCycleType(CycleType.M);
        calc.setRepayMethod(RepayMethod.AP);
        calc.setCalcInterestType(CalcInterestType.BY_TERM);
//        calc.setTermDaysMap(); TODO
        List<TermPrincipalInterest> actualList = PrincipalAndInterestFunction.calcTermPrincipalInterest(calc);
        System.out.println(JSONObject.toJSONString(actualList));
        String expectStr = "[{\"interest\":183.333333333330000,\"principal\":909.090909090909091,\"termNo\":1},{\"interest\":166.666666666663636,\"principal\":909.090909090909091,\"termNo\":2},{\"interest\":149.999999999997273,\"principal\":909.090909090909091,\"termNo\":3},{\"interest\":133.333333333330909,\"principal\":909.090909090909091,\"termNo\":4},{\"interest\":116.666666666664545,\"principal\":909.090909090909091,\"termNo\":5},{\"interest\":99.999999999998182,\"principal\":909.090909090909091,\"termNo\":6},{\"interest\":83.333333333331818,\"principal\":909.090909090909091,\"termNo\":7},{\"interest\":66.666666666665455,\"principal\":909.090909090909091,\"termNo\":8},{\"interest\":49.999999999999091,\"principal\":909.090909090909091,\"termNo\":9},{\"interest\":33.333333333332727,\"principal\":909.090909090909091,\"termNo\":10},{\"interest\":16.666666666666364,\"principal\":909.090909090909090,\"termNo\":11}]";
        check(expectStr, actualList);
    }
    @Test
    public void testCalcTermPrincipalByDay() {
        CalcTermPrincipalInterest calc = new CalcTermPrincipalInterest();
        calc.setAnnualRate(BigDecimal.valueOf(0.22));
        calc.setLoanPrincipal(BigDecimal.valueOf(10000));
        calc.setLendingDate(LocalDate.of(2024, 9, 1));
        calc.setCycleIntervalValue(1);
        calc.setLoanTerm(11);
        calc.setCycleType(CycleType.M);
        calc.setRepayMethod(RepayMethod.AP);
        calc.setCalcInterestType(CalcInterestType.BY_DAY);
        calc.setTermDaysMap(mockTermDaysMap(calc.getLoanTerm()));
        List<TermPrincipalInterest> actualList = PrincipalAndInterestFunction.calcTermPrincipalInterest(calc);
        System.out.println(JSONObject.toJSONString(actualList));
        String expectStr = "[{\"interest\":6.111111111110000,\"principal\":909.090909090909091,\"termNo\":1},{\"interest\":11.111111111109091,\"principal\":909.090909090909091,\"termNo\":2},{\"interest\":14.999999999997273,\"principal\":909.090909090909091,\"termNo\":3},{\"interest\":17.777777777774545,\"principal\":909.090909090909091,\"termNo\":4},{\"interest\":19.444444444440909,\"principal\":909.090909090909091,\"termNo\":5},{\"interest\":19.999999999996364,\"principal\":909.090909090909091,\"termNo\":6},{\"interest\":19.444444444440909,\"principal\":909.090909090909091,\"termNo\":7},{\"interest\":17.777777777774545,\"principal\":909.090909090909091,\"termNo\":8},{\"interest\":14.999999999997273,\"principal\":909.090909090909091,\"termNo\":9},{\"interest\":11.111111111109091,\"principal\":909.090909090909091,\"termNo\":10},{\"interest\":6.111111111110000,\"principal\":909.090909090909090,\"termNo\":11}]";
        check(expectStr, actualList);
    }

    @Test
    public void testInterestBeforePrincipal() {
        CalcTermPrincipalInterest calc = new CalcTermPrincipalInterest();
        calc.setAnnualRate(BigDecimal.valueOf(0.22));
        calc.setLoanPrincipal(BigDecimal.valueOf(10000));
        calc.setLendingDate(LocalDate.of(2024, 9, 1));
        calc.setCycleIntervalValue(1);
        calc.setLoanTerm(11);
        calc.setCycleType(CycleType.M);
        calc.setRepayMethod(RepayMethod.IF);
//        calc.setTermDaysMap(); TODO
        List<TermPrincipalInterest> actualList = PrincipalAndInterestFunction.calcTermPrincipalInterest(calc);
        System.out.println(JSONObject.toJSONString(actualList));
        String expectStr = "[{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":1},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":2},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":3},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":4},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":5},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":6},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":7},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":8},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":9},{\"interest\":183.333333333330000,\"principal\":0,\"termNo\":10},{\"interest\":183.333333333330000,\"principal\":10000,\"termNo\":11}]";
        check(expectStr, actualList);
    }

    private Map<Integer, Integer> mockTermDaysMap(int loanTerm) {
        Map<Integer, Integer> daysByTerm = Maps.newHashMap();
        for (int i = 1; i <= loanTerm; i++) {
            daysByTerm.put(i, i);
        }
        return daysByTerm;
    }

    private static void check(String expectStr, List<TermPrincipalInterest> actualList) {
        List<TermPrincipalInterest> expectList = JSONObject.parseArray(expectStr, TermPrincipalInterest.class);
        expectList.forEach(expect->{
            TermPrincipalInterest actual = actualList.stream().filter(e -> expect.getTermNo() == e.getTermNo()).findFirst().orElseThrow(RuntimeException::new);
            Assert.assertTrue(String.format("本金校验异常：%s expect: %s ,actual: %s", expect.getTermNo(), expect.getPrincipal(), actual.getPrincipal()), BigDecimalUtil.equals(expect.getPrincipal(), actual.getPrincipal()));
            Assert.assertTrue(String.format("利息校验异常：%s expect: %s ,actual: %s", expect.getTermNo(), expect.getInterest(), actual.getInterest()), BigDecimalUtil.equals(expect.getInterest(), actual.getInterest()));
        });
    }
}