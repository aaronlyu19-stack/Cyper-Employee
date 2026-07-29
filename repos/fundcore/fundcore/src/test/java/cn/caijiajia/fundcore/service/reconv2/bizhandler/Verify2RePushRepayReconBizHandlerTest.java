package cn.caijiajia.fundcore.service.reconv2.bizhandler;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconCondition;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconLineContext;
import cn.caijiajia.fundrecon.service.reconv2.service.FundRepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import junit.framework.TestCase;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Ignore
public class Verify2RePushRepayReconBizHandlerTest extends BaseTest {

    @Autowired
    private Verify2RePushRepayReconBizHandler verify2RePushRepayReconBizHandler;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundRepayReconService fundRepayReconService;

    @Test
    public void testImitateRepayNotify() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXFBANKV4.name());
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo("JJ24052022022500000219");
        RepayReconCondition condition = new RepayReconCondition();
        condition.setReconDate(DateUtils.stringToDate("2022-03-01"));
        condition.setReconType("REPAY");
        condition.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        List<RepayReconBo> repayReconBoList = fundRepayReconService.listRepayRecon(condition);
        RepayReconBo reconBo = repayReconBoList.stream().filter(v -> v.getBankTransNo().equals(stageOrder.getLoanReceiptNo())).findFirst().get();
        FundCoreRepayReconContext right = new FundCoreRepayReconContext();
        RepayReconLineContext lineContext = new RepayReconLineContext();
        lineContext.setReconBo(reconBo);
        right.setStageOrder(stageOrder);

        verify2RePushRepayReconBizHandler.imitateRepayNotify(right, lineContext);
    }
}
