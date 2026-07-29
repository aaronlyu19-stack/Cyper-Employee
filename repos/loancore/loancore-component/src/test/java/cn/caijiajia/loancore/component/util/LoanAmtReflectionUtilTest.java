package cn.caijiajia.loancore.component.util;

import cn.caijiajia.loancore.common.bean.TermAmountDefinitionData;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class LoanAmtReflectionUtilTest extends BaseTestWithoutSpring {

    @Test
    public void test() {
        LoanAmtReflectionUtil.initMap(TestAmt.class);
        Map<TermComponentType, Map<ComponentAmountType, AmountBO>> map = LoanAmtReflectionUtil.termBo2ComponentMap(new TestAmt(), BigDecimalUtil::intValue);
        Assert.assertTrue(map.containsKey(TermComponentType.PRINCIPAL));
        Map<ComponentAmountType, AmountBO> componentAmountTypeAmountBOMap = map.get(TermComponentType.PRINCIPAL);
        Assert.assertTrue(componentAmountTypeAmountBOMap.containsKey(ComponentAmountType.ORIG));
        Assert.assertTrue(componentAmountTypeAmountBOMap.containsKey(ComponentAmountType.SCHD));

        AmountBO amountBO = componentAmountTypeAmountBOMap.get(ComponentAmountType.ORIG);
        Assert.assertEquals(amountBO.getPostVal(), 1);

        Assert.assertTrue(map.containsKey(TermComponentType.INTEREST));
        Assert.assertTrue(map.containsKey(TermComponentType.GUARANTEE_FEE));

        TestAmt testAmt = new TestAmt();
        LoanAmtReflectionUtil.updateTerm(testAmt, new TermAmountDefinitionData(TermComponentType.PENALTY, ComponentAmountType.SCHD), 10);
        Assert.assertEquals(10, (int) testAmt.getAmt6());

    }

    @Test
    public void getTermAmt() {
        LoanAmtReflectionUtil.initMap(TermDO.class);
        TermDO testAmt = new TermDO();
        testAmt.setPaidInt(11);
        Assert.assertEquals(0, LoanAmtReflectionUtil.getTermIntAmt(testAmt, new TermAmountDefinitionData(TermComponentType.PRINCIPAL, ComponentAmountType.ORIG)));
        Assert.assertEquals(11, LoanAmtReflectionUtil.getTermIntAmt(testAmt, new TermAmountDefinitionData(TermComponentType.INTEREST, ComponentAmountType.PAID)));
        Assert.assertEquals(11, LoanAmtReflectionUtil.getTermIntAmt(testAmt, TermComponentType.INTEREST, ComponentAmountType.PAID));
        Assert.assertEquals(0, LoanAmtReflectionUtil.getTermIntAmt(testAmt, TermComponentType.INTEREST, ComponentAmountType.OVER_PAY));

    }


    @Test
    public void termFormat(){
        List<TermWihBigDecimalBO> termBOList = Lists.newArrayList();
        TermWihBigDecimalBO termWihBigDecimalBO = new TermWihBigDecimalBO();
        TermWihBigDecimalBO termWihBigDecimalBO2 = new TermWihBigDecimalBO();
        termBOList.add(termWihBigDecimalBO);
        termBOList.add(termWihBigDecimalBO2);

        termWihBigDecimalBO.setTermId("Badasd00");
        termWihBigDecimalBO.setTermNo(1);
        termWihBigDecimalBO.setPrincipal(BigDecimal.valueOf(1000.6));
        termWihBigDecimalBO.setOriginPrincipal(BigDecimal.valueOf(1000.6));
        termWihBigDecimalBO.setUnpaidPrincipal(BigDecimal.valueOf(1000.6));
        termWihBigDecimalBO.setOriginInterest(BigDecimal.valueOf(100.6));
        termWihBigDecimalBO.setInterest(BigDecimal.valueOf(100.6));

        termWihBigDecimalBO2.setTermId("Badasd01");
        termWihBigDecimalBO2.setTermNo(2);
        termWihBigDecimalBO2.setPrincipal(BigDecimal.valueOf(1010.4));
        termWihBigDecimalBO2.setOriginPrincipal(BigDecimal.valueOf(1010.4));
        termWihBigDecimalBO2.setUnpaidPrincipal(BigDecimal.valueOf(1010.4));
        termWihBigDecimalBO2.setOriginInterest(BigDecimal.valueOf(90.8));
        termWihBigDecimalBO2.setInterest(BigDecimal.valueOf(90.8));


        List<TermBO> termBOS = LoanAmtReflectionUtil.termBOFormat(2011, termBOList);

        System.out.println(JSONObject.toJSONString(termBOS));
        termBOList.forEach(wihBigDecimalBO -> {
            TermBO termBO = termBOS.stream().filter(term -> term.getTermId().equals(wihBigDecimalBO.getTermId())).findFirst().orElse(new TermBO());
            if (termBO.getTermNo() != termBOS.size()) {// 最后一期由于需要处理本金尾差，总金额确实会变
                BigDecimal sum = BigDecimalUtil.add(wihBigDecimalBO.getPrincipal(), wihBigDecimalBO.getInterest());
                int expectSum = BigDecimalUtil.intValue(sum);
                int actualSum = IntegerUtil.sum(termBO.getPrincipal(), termBO.getInterest());
                Assert.assertEquals(expectSum, actualSum);
            }
        });
        BigDecimal origP = BigDecimal.ZERO;
        BigDecimal schdP = BigDecimal.ZERO;
        for (TermWihBigDecimalBO e : termBOList) {
            origP = BigDecimalUtil.add(origP, (BigDecimal) LoanAmtReflectionUtil.getTermAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.ORIG));
            schdP = BigDecimalUtil.add(schdP, (BigDecimal) LoanAmtReflectionUtil.getTermAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.SCHD));
        }
        Assert.assertEquals(termBOS.stream().mapToInt(e -> LoanAmtReflectionUtil.getTermIntAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.ORIG)).sum(),BigDecimalUtil.intValue(origP));
        Assert.assertEquals(termBOS.stream().mapToInt(e -> LoanAmtReflectionUtil.getTermIntAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.SCHD)).sum(),BigDecimalUtil.intValue(schdP
        ));

    }

    @Test
    public void termFormatContainlPenalty(){
        List<TermWihBigDecimalBO> termBOList = JSONObject.parseArray("[{\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":999,\"originGuaranteeFee\":0,\"originInterest\":999,\"originPrincipal\":16255,\"pmtDueDate\":\"2025-01-02\",\"preFee\":0,\"principal\":16255,\"termId\":\"XDCH2024120210000010600\",\"termNo\":1,\"unpaidInterest\":999,\"unpaidPrincipal\":16255},{\"acctingInterest\":28,\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":836,\"originGuaranteeFee\":0,\"originInterest\":836,\"originPrincipal\":16418,\"pmtDueDate\":\"2025-02-02\",\"preFee\":0,\"principal\":16418,\"termId\":\"XDCH2024120210000010601\",\"termNo\":2,\"unpaidInterest\":836,\"unpaidPrincipal\":16418},{\"acctingInterest\":672,\"adjustInterest\":582.305474444324752,\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":89.694525555675248,\"originGuaranteeFee\":0,\"originInterest\":672,\"originPrincipal\":16582,\"pmtDueDate\":\"2025-03-02\",\"preFee\":0,\"principal\":16582,\"termId\":\"XDCH2024120210000010602\",\"termNo\":3,\"unpaidInterest\":89.694525555675248,\"unpaidPrincipal\":16582},{\"adjustInterest\":507.000000000000000,\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":0,\"originGuaranteeFee\":0,\"originInterest\":507,\"originPrincipal\":16747,\"pmtDueDate\":\"2025-04-02\",\"preFee\":0,\"principal\":16747,\"termId\":\"XDCH2024120210000010603\",\"termNo\":4,\"unpaidInterest\":0E-15,\"unpaidPrincipal\":16747},{\"adjustInterest\":339.000000000000000,\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":0,\"originGuaranteeFee\":0,\"originInterest\":339,\"originPrincipal\":16915,\"pmtDueDate\":\"2025-05-02\",\"preFee\":0,\"principal\":16915,\"termId\":\"XDCH2024120210000010604\",\"termNo\":5,\"unpaidInterest\":0E-15,\"unpaidPrincipal\":16915},{\"adjustInterest\":170.000000000000000,\"billNo\":\"XDCH202412021000001\",\"guaranteeFee\":0,\"interest\":0,\"originGuaranteeFee\":0,\"originInterest\":170,\"originPrincipal\":17083,\"pmtDueDate\":\"2025-06-02\",\"preFee\":0,\"principal\":17083,\"termId\":\"XDCH2024120210000010605\",\"termNo\":6,\"unpaidInterest\":0E-15,\"unpaidPrincipal\":17083}]", TermWihBigDecimalBO.class);
        List<TermBO> termBOS = LoanAmtReflectionUtil.termBOFormat(100000, termBOList);

        System.out.println(JSONObject.toJSONString(termBOS));
        termBOList.forEach(wihBigDecimalBO -> {
            TermBO termBO = termBOS.stream().filter(term -> term.getTermId().equals(wihBigDecimalBO.getTermId())).findFirst().orElse(new TermBO());
            BigDecimal expectUnpaidAmt = LoanAmtReflectionUtil.totalUnpaidAmt(wihBigDecimalBO);
            int actualUnpaid = LoanAmtReflectionUtil.totalUnpaidAmt(termBO);
            Assert.assertEquals(BigDecimalUtil.intValue(expectUnpaidAmt), actualUnpaid);
        });
        BigDecimal origP = BigDecimal.ZERO;
        BigDecimal schdP = BigDecimal.ZERO;
        for (TermWihBigDecimalBO e : termBOList) {
            origP = BigDecimalUtil.add(origP, (BigDecimal) LoanAmtReflectionUtil.getTermAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.ORIG));
            schdP = BigDecimalUtil.add(schdP, (BigDecimal) LoanAmtReflectionUtil.getTermAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.SCHD));
        }
        Assert.assertEquals(termBOS.stream().mapToInt(e -> LoanAmtReflectionUtil.getTermIntAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.ORIG)).sum(),BigDecimalUtil.intValue(origP));
        Assert.assertEquals(termBOS.stream().mapToInt(e -> LoanAmtReflectionUtil.getTermIntAmt(e, TermComponentType.PRINCIPAL, ComponentAmountType.SCHD)).sum(),BigDecimalUtil.intValue(schdP
        ));



    }
}
