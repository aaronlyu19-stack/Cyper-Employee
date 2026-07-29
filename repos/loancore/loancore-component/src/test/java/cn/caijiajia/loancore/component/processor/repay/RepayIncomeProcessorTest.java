package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermComponentChangeBO;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/10 10:06 AM
 */
public class RepayIncomeProcessorTest extends BaseTestWithoutSpring {

    @Test
    public void testFilterUnChangeChangeBOS() {
        LoanChangeBO loanChangeBO1 = new LoanChangeBO();
        LoanChangeBO loanChangeBO2 = new LoanChangeBO();

        TermChangeBO termChangeBO1 = new TermChangeBO();
        TermChangeBO termChangeBO2 = new TermChangeBO();

        TermComponentChangeBO termComponentChangeBO0 = TermComponentChangeBO.builder().termComponentType(TermComponentType.ACCTING).componentAmountType(ComponentAmountType.SCHD).amountBO(AmountBO.builder().preVal(132).build()).build();
        TermComponentChangeBO termComponentChangeBO1 = TermComponentChangeBO.builder().termComponentType(TermComponentType.COMPOUND).componentAmountType(ComponentAmountType.SCHD).amountBO(new AmountBO()).build();
        TermComponentChangeBO termComponentChangeBO2 = TermComponentChangeBO.builder().termComponentType(TermComponentType.PRINCIPAL).componentAmountType(ComponentAmountType.SCHD).amountBO(new AmountBO()).build();
        TermComponentChangeBO termComponentChangeBO3 = TermComponentChangeBO.builder().termComponentType(TermComponentType.INTEREST).componentAmountType(ComponentAmountType.SCHD).amountBO(new AmountBO()).build();

        List<TermComponentChangeBO> termComponentChangeBOS1 = Lists.newArrayList(termComponentChangeBO0, termComponentChangeBO1, termComponentChangeBO2, termComponentChangeBO3);
        List<TermComponentChangeBO> termComponentChangeBOS2 = Lists.newArrayList(termComponentChangeBO1, termComponentChangeBO2, termComponentChangeBO3);
        termChangeBO1.setTermComponentChangeBOS(termComponentChangeBOS1);
        termChangeBO2.setTermComponentChangeBOS(termComponentChangeBOS2);

        List<TermChangeBO> termChangeBOS1 = Lists.newArrayList(termChangeBO1, termChangeBO2);
        List<TermChangeBO> termChangeBOS2 = Lists.newArrayList(termChangeBO2);
        loanChangeBO1.setTermChangeBOS(termChangeBOS1);
        loanChangeBO2.setTermChangeBOS(termChangeBOS2);

        List<LoanChangeBO> loanChangeBOS = Lists.newArrayList(loanChangeBO1, loanChangeBO2);

        List<LoanChangeBO> changeLoanBos = RepayUtilService.filterUnChangeChangeBOS(loanChangeBOS);
        System.out.println(JSONObject.toJSONString(changeLoanBos));

        Assert.assertEquals(1, changeLoanBos.size());
        Assert.assertEquals(1, changeLoanBos.get(0).getTermChangeBOS().size());
        Assert.assertEquals(1, changeLoanBos.get(0).getTermChangeBOS().get(0).getTermComponentChangeBOS().size());
    }

}