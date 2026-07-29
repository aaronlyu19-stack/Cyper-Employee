package cn.sunline.service.withdraw;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.util.LoanInfoMapping;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.BillNoList;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidResp;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.repay.RepayPrepare;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 退汇测试
 * </pre>
 * Created by wangtaotao on 2021/12/15.
 */
@Ignore
public class WithDrawVoidTest extends BaseTest {

    @Autowired
    private RepayPrepare prepare;
    @Autowired
    @Qualifier("tfcWithdrawVoid")
    private CommonProcessor tfcWithdrawVoid;

    @Test
    public void test1(){
        LoanInfoNewItem orderLoanInfo = prepare.createOrderLoanInfo();
        String billNo = orderLoanInfo.getBillNo();
        Map<String, BigDecimal> termSchdTotalAmtMap = orderLoanInfo.getTermList().stream()
                .collect(Collectors.toMap(LoanTermNewItem::getTermNo, LoanInfoMapping::getTermSchdTotalAmt));

        TFCWithdrawVoidReq req = new TFCWithdrawVoidReq();
        BillNoList billNoList = new BillNoList();
        billNoList.setBillNo(billNo);
        billNoList.setExTxnSeq(UUID.randomUUID().toString());
        billNoList.setSuccessInd("Y");
        req.setBillNoList(Lists.newArrayList(billNoList));
        TFCWithdrawVoidResp resp = (TFCWithdrawVoidResp) tfcWithdrawVoid.process(req);
        Assert.assertNotNull(resp);
        Assert.assertEquals("S_000", resp.getRespCode());

        LoanInfoNewItem loanInfoNewItem = prepare.getLoanInfoNewItem(billNo);
        Assert.assertNotNull(loanInfoNewItem);
        Assert.assertEquals(BigDecimal.ZERO, loanInfoNewItem.getXfrOutPrin());
        Assert.assertEquals(BigDecimal.ZERO, loanInfoNewItem.getUnpaidAmt());

        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        Assert.assertNotNull(termList);
        for (LoanTermNewItem term : termList) {
            Assert.assertEquals(BigDecimal.ZERO, LoanInfoMapping.getTermSchdTotalAmt(term));
            Assert.assertEquals(BigDecimal.ZERO, LoanInfoMapping.getTermLeftAmt(term));
            Assert.assertEquals(termSchdTotalAmtMap.get(term.getTermNo()), LoanInfoMapping.getTermAdjAmt(term));
            // 原始应还 = 应还 + 调整 + 优惠
            Assert.assertEquals(LoanInfoMapping.getBnpOrigSchdAmt(BnpTypeEnum.PRINCIPAL,term),
                    LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL,term).add(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.PRINCIPAL,term)));
            Assert.assertEquals(LoanInfoMapping.getBnpOrigSchdAmt(BnpTypeEnum.INTEREST,term),
                    LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL,term).add(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.INTEREST,term)).add(term.getCoupInt()));
            Assert.assertEquals(LoanInfoMapping.getBnpOrigSchdAmt(BnpTypeEnum.GUARANTEE_FEE,term),
                    LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL,term).add(LoanInfoMapping.getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE,term)).add(term.getCoupGuarFee()));

        }
    }
}
