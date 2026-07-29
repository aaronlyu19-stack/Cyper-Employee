package cn.sunline.service;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.enums.AdjustType;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/4/28.
 */
@Ignore
public class TermLogTest extends BaseTest {

    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LoanManager loanManager;

    @Test
    public void testTermLog(){
        String billNo = "CH202010141024542";
        List<ClsTerm> allTerms = loanInquirer.findTermByBillNoDDBX(billNo);
        ClsTerm clsTerm = allTerms.get(0);
        ClsTerm preClsTerm = new ClsTerm();
        BeanUtils.copyProperties(clsTerm,preClsTerm);


        clsTerm.setSchdTotalAmt(clsTerm.getSchdTotalAmt().add(new BigDecimal(6938)));
        clsTerm.setAdjAmt(clsTerm.getAdjAmt().add(new BigDecimal(6938)));
        clsTerm.setPaidAmt(clsTerm.getPaidAmt().add(new BigDecimal(6938)));

        clsTerm.setSchdTotalPrin(clsTerm.getSchdTotalPrin().add(new BigDecimal(4473)));
        clsTerm.setAdjPrin(clsTerm.getAdjPrin().add(new BigDecimal(4473)));
        clsTerm.setPaidPrin(clsTerm.getPaidPrin().add(new BigDecimal(4473)));

        clsTerm.setSchdTotalInt(clsTerm.getSchdTotalInt().add(new BigDecimal(918)));
        clsTerm.setAdjInt(clsTerm.getAdjInt().add(new BigDecimal(918)));
        clsTerm.setPaidInt(clsTerm.getPaidInt().add(new BigDecimal(918)));

        clsTerm.setSchdTotalPen(clsTerm.getSchdTotalPen().add(new BigDecimal(46)));
        clsTerm.setAdjPen(clsTerm.getAdjPen().add(new BigDecimal(46)));
        clsTerm.setPaidPen(clsTerm.getPaidPen().add(new BigDecimal(46)));

        clsTerm.setSchdTotalGuarFee(clsTerm.getSchdTotalGuarFee().add(new BigDecimal(1501)));
        clsTerm.setAdjGuarFee(clsTerm.getAdjGuarFee().add(new BigDecimal(1501)));
        clsTerm.setPaidPen(clsTerm.getPaidPen().add(new BigDecimal(1501)));
        //调台账处理
        standingBookCom.generateTermLog(preClsTerm, clsTerm, AdjustType.ADJUST, UUID.randomUUID().toString(), null,UUID.randomUUID().toString());

    }

}
