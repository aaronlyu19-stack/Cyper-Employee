package cn.sunline.service.datarecovery;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/7/6.
 */
@Profile("local")
public class FixTermTest extends BaseTest {

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LedgerCommonUtil standingBookCom;

    @Test
    public void test1() {
        List<ClsTerm> termByBillNoAndTermId = loanInquirer.findTermByBillNoAndTermId(Lists.newArrayList("CH202008191054688"), Lists.newArrayList("CH2020081910546880603"));
        ClsTerm clsTerm = termByBillNoAndTermId.get(0);

        ClsTerm preTerm = new ClsTerm();
        preTerm.fillValueFromBO(clsTerm.toBO());

        BigDecimal adjustAmt = new BigDecimal(3000);
        clsTerm.setPaidGuaranteeFee(clsTerm.getPaidGuaranteeFee().add(adjustAmt));
        clsTerm.setPaidAmt(clsTerm.getPaidAmt().add(adjustAmt));
        clsTerm.setUnpaidGuarFee(clsTerm.getUnpaidGuarFee().subtract(adjustAmt));
        clsTerm.setUnpaidAmt(clsTerm.getUnpaidAmt().subtract(adjustAmt));

        standingBookCom.generateTermLog(preTerm, clsTerm, AdjustType.ADJUST, UUID.randomUUID().toString(), null,UUID.randomUUID().toString());


    }
}
