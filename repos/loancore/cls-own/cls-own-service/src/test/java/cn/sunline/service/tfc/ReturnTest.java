package cn.sunline.service.tfc;

import cn.sunline.BaseTest;
import cn.sunline.cls.base.facility.util.LoanInfoMapping;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.RefundList;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.maintest.withdraw.WithDrawService;
import cn.sunline.service.repay.RepayPrepare;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;

import java.math.BigDecimal;
import java.util.*;

/**
 * <pre>
 * 退货相关测试
 * </pre>
 * Created by wangtaotao on 2022/8/24.
 */
@Ignore
public class ReturnTest extends BaseTest {

    @Autowired
    @Qualifier("tfcReturnNotice")
    private CommonProcessor tfcReturnNotice;
    @Autowired
    private WithDrawService withDrawService;
    @Autowired
    private RepayPrepare repayPrepare;

    @Value("classpath:withdraw/账单制放款仅本息.json")
    private Resource billWithDraw;
    @Value("classpath:ppsyn/账单制放款仅本息.json")
    private Resource billPpsyn;
    @Value("classpath:withdraw/账单制放款使用券优惠金额.json")
    private Resource billWithDrawWithCoupon;
    @Value("classpath:ppsyn/账单制放款使用券优惠金额.json")
    private Resource billPpsynWithCoupon;
    @Value("classpath:withdraw/账单制放款使用返现券优惠金额.json")
    private Resource billWithDrawWithRebate;
    @Value("classpath:ppsyn/账单制放款使用返现券优惠金额.json")
    private Resource billPpsynWithRebate;

    @Test
    public void commonReturnTest() {
        // 放款
        String billNo = withDrawService.billWithDraw(billWithDraw, billPpsyn);
        // 检查优惠金额
//        withDrawService.checkLoanCoupAmt(billNo);
        TFCReturnNoticeReq tfcReturnNoticeReq = getTfcReturnNoticeReq(billNo);
        TFCReturnNoticeResp tfcReturnNoticeResp = (TFCReturnNoticeResp) tfcReturnNotice.process(tfcReturnNoticeReq);
        Assert.assertNotNull(tfcReturnNoticeResp);
        Assert.assertEquals("S_000", tfcReturnNoticeResp.getRespCode());
        Assert.assertEquals("Y", tfcReturnNoticeResp.getSuccessInd());
    }

    @Test
    public void couponReturnTest() {
        // 放款
        String billNo = withDrawService.billWithDraw(billWithDrawWithCoupon, billPpsynWithCoupon);
        // 检查优惠金额
        withDrawService.checkLoanCoupAmt(billNo);
        TFCReturnNoticeReq tfcReturnNoticeReq = getTfcReturnNoticeReq(billNo);
        TFCReturnNoticeResp tfcReturnNoticeResp = (TFCReturnNoticeResp) tfcReturnNotice.process(tfcReturnNoticeReq);
        Assert.assertNotNull(tfcReturnNoticeResp);
        Assert.assertEquals("S_000", tfcReturnNoticeResp.getRespCode());
        Assert.assertEquals("Y", tfcReturnNoticeResp.getSuccessInd());
    }

    @Test
    public void rebateReturnTest() {
        // 放款
        String billNo = withDrawService.billWithDraw(billWithDrawWithRebate, billPpsynWithRebate);
        // 检查返现金额
        withDrawService.checkLoanRebateAmt(billNo);
        TFCReturnNoticeReq tfcReturnNoticeReq = getTfcReturnNoticeReq(billNo);
        TFCReturnNoticeResp tfcReturnNoticeResp = (TFCReturnNoticeResp) tfcReturnNotice.process(tfcReturnNoticeReq);
        Assert.assertNotNull(tfcReturnNoticeResp);
        Assert.assertEquals("S_000", tfcReturnNoticeResp.getRespCode());
        Assert.assertEquals("Y", tfcReturnNoticeResp.getSuccessInd());
    }

    private TFCReturnNoticeReq getTfcReturnNoticeReq(String billNo) {
        LoanInfoNewItem loanInfoNewItem = repayPrepare.getLoanInfoNewItem(billNo);
        TFCReturnNoticeReq tfcReturnNoticeReq = new TFCReturnNoticeReq();
        tfcReturnNoticeReq.setBillNo(billNo);
        tfcReturnNoticeReq.setRefundSerNo(UUID.randomUUID().toString());
        tfcReturnNoticeReq.setReturnAmt(loanInfoNewItem.getUnpaidAmt());
        tfcReturnNoticeReq.setFullRefundInd("Y");
        tfcReturnNoticeReq.setRefundType("BXBANK_REFUND");
        tfcReturnNoticeReq.setMarketingRefundAmt(BigDecimal.ZERO);
        List<RefundList> refundList = Lists.newArrayList();
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        termList.forEach(term -> {
            RefundList refundList1 = new RefundList();
            refundList1.setTermId(term.getTermId());
            refundList1.setTermNo(Integer.valueOf(term.getTermNo()));
            refundList1.setRefundPrin(MathUtil.add(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, term), LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.PRINCIPAL, term)));
            refundList1.setRefundInt(MathUtil.add(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, term), LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.INTEREST, term)));
            refundList1.setRefundGuarFee(MathUtil.add(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, term), LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.GUARANTEE_FEE, term)));
            refundList1.setSchdAdjPrin((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.PRINCIPAL, term)));
            refundList1.setSchdAdjInt((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.INTEREST, term)));
            refundList1.setSchdAdjGuarFee((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.GUARANTEE_FEE, term)));
            refundList1.setUnpaidAdjPrin((LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, term)).negate());
            refundList1.setUnpaidAdjInt((LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, term)).negate());
            refundList1.setUnpaidAdjGuarFee((LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, term)).negate());
            refundList1.setDepositBal(BigDecimal.ZERO);
            // 优惠金额调整
            refundList1.setCoupAdjPrin((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.PRINCIPAL, term)).negate());
            refundList1.setCoupAdjInt((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.INTEREST, term)).negate());
            refundList1.setCoupAdjGuarFee((LoanInfoMapping.getBnpCoupAmt(BnpTypeEnum.GUARANTEE_FEE, term)).negate());
            // 返现金额调整
            refundList1.setRebateAdjPrin((LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.PRINCIPAL, term)).negate().intValue());
            refundList1.setRebateAdjInt((LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.INTEREST, term)).negate().intValue());
            refundList1.setRebateAdjGuarFee((LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.GUARANTEE_FEE, term)).negate().intValue());
            refundList.add(refundList1);
        });
        tfcReturnNoticeReq.setRefundList(refundList);
        return tfcReturnNoticeReq;
    }

}
