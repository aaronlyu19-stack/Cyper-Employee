package cn.sunline.service.maintest.withdraw;

import cn.sunline.cls.base.facility.util.LoanInfoMapping;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.LoanTermNewItem;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import cn.sunline.cls.own.service.api.tfb.proto.TFBPPSynReq;
import cn.sunline.cls.param.enums.BnpTypeEnum;
import cn.sunline.common.DateUtils;
import cn.sunline.rpc.common.txn.process.CommonProcessor;
import cn.sunline.service.repay.RepayPrepare;
import cn.sunline.service.util.ResourceUtils;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Assert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 〈一句话功能简述〉<br>
 *
 * @author 18048474
 * @see [相关类/方法]（可选）
 * @since [产品/模块版本] （可选）
 */
@Service("withDrawServiceTest")
public class WithDrawService {

    @Autowired
    @Qualifier("tfdSetupWithdraw")
    private CommonProcessor tfdSetupWithdraw;
    @Autowired
    @Qualifier("tfdWithdraw")
    private CommonProcessor tfdWithdraw;
    @Autowired
    @Qualifier("tnqOrder")
    private CommonProcessor tnqOrder;
    @Autowired
    @Qualifier("tfbPPSyn")
    private CommonProcessor tfbPPSyn;
    @Autowired
    private RepayPrepare prepare;

    /**
     * 检查调整金额
     *
     * @param billNo
     */
    public void checkLoanAdjAmt(String billNo) {
        LoanInfoNewItem loanInfoNewItem = prepare.getLoanInfoNewItem(billNo);
        Assert.assertNotNull(loanInfoNewItem);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        Assert.assertTrue(CollectionUtils.isNotEmpty(termList));
        BigDecimal loanAdjAmt = LoanInfoMapping.getLoanAdjAmt(loanInfoNewItem);
        Assert.assertTrue(loanAdjAmt.compareTo(BigDecimal.ZERO) > 0);
    }

    /**
     * 检查担保金额
     *
     * @param billNo
     */
    public void checkLoanGuarAmt(String billNo) {
        LoanInfoNewItem loanInfoNewItem = prepare.getLoanInfoNewItem(billNo);
        Assert.assertNotNull(loanInfoNewItem);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        Assert.assertTrue(CollectionUtils.isNotEmpty(termList));
        int guarAmt = termList.stream().mapToInt(term -> MathUtil.intValue(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, term))).sum();
        Assert.assertTrue(guarAmt > 0);
    }

    /**
     * 检查优惠金额
     *
     * @param billNo
     */
    public void  checkLoanCoupAmt(String billNo) {
        LoanInfoNewItem loanInfoNewItem = prepare.getLoanInfoNewItem(billNo);
        Assert.assertNotNull(loanInfoNewItem);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        Assert.assertTrue(CollectionUtils.isNotEmpty(termList));
        int coupAmt = termList.stream().mapToInt(term -> MathUtil.intValue(MathUtil.add(term.getCoupGuarFee(), term.getCoupInt()))).sum();
        Assert.assertTrue(coupAmt > 0);
    }

    /**
     * 检查返现金额
     *
     * @param billNo
     */
    public void  checkLoanRebateAmt(String billNo) {
        LoanInfoNewItem loanInfoNewItem = prepare.getLoanInfoNewItem(billNo);
        Assert.assertNotNull(loanInfoNewItem);
        List<LoanTermNewItem> termList = loanInfoNewItem.getTermList();
        Assert.assertTrue(CollectionUtils.isNotEmpty(termList));
        int rebateAmt = termList.stream().mapToInt(term -> MathUtil.intValue(term.getSchdTotRebateAmt())).sum();
        Assert.assertTrue(rebateAmt > 0);
    }

    /**
     * 通用订单开户放款
     * @param withDrawResource
     * @param ppsynResource
     * @return
     */
    public String orderWithDraw(Resource withDrawResource, Resource ppsynResource){
        // 开户放款
        TFDSetupWithdrawReq withdrawReq = this.buildTFDSetupWithdrawReq(withDrawResource);
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(withdrawReq);
        Assert.assertNotNull(tfdSetupWithdrawResp);
        Assert.assertEquals("S_000", tfdSetupWithdrawResp.getRespCode());
        String billNo = tfdSetupWithdrawResp.getBillNo();
        String exBizOrderId = tfdSetupWithdrawResp.getExBizOrderId();
        // 校验订单放款中
        TNQOrderReq tnqOrderReq = checkLoanThirdPaying(billNo);
        // 支付回调
        TFBPPSynReq pushReq = this.buildTFBPPSynReq(billNo, exBizOrderId, ppsynResource);
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 校验订单放款成功
        checkLoanSuccess(tnqOrderReq);
        return billNo;
    }

    /**
     * 通用账单开户放款
     * @param withDrawResource
     * @param ppsynResource
     * @return
     */
    public String billWithDraw(Resource withDrawResource, Resource ppsynResource) {
        // 开户
        TFDSetupWithdrawReq tfdSetupWithdrawReq = this.buildTFDSetupWithdrawReq(withDrawResource);
        tfdSetupWithdrawReq.setAgreementRateReq(null);
        tfdSetupWithdrawReq.setProductGroupCd("DCP_GROUP");
        tfdSetupWithdrawReq.setDefaultTerm(1);
        tfdSetupWithdrawReq.setWithdrawReq(null);
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(tfdSetupWithdrawReq);
        // 放款
        TFDWithdrawReq withdrawReq = this.buildWithdrawReq(withDrawResource);
        withdrawReq.setContrNo(tfdSetupWithdrawResp.getContrNo());
        TFDWithdrawResp withdrawResp = (TFDWithdrawResp) tfdWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals("S_000", withdrawResp.getRespCode());
        String billNo = withdrawResp.getBillNo();
        String exBizOrderId = withdrawResp.getExBizOrderId();
        // 校验订单放款中
        TNQOrderReq tnqOrderReq = checkLoanThirdPaying(billNo);
        // 支付回调
        TFBPPSynReq pushReq = this.buildTFBPPSynReq(billNo, exBizOrderId, ppsynResource);
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 校验订单放款成功
        checkLoanSuccess(tnqOrderReq);
        return billNo;
    }

    /**
     * 通用账单开户放款
     * @param withDrawResource
     * @param ppsynResource
     * @return
     */
    public String billWithDraw1(Resource withDrawResource, Resource ppsynResource) {
        // 开户
        TFDSetupWithdrawReq tfdSetupWithdrawReq = this.buildTFDSetupWithdrawReq(withDrawResource);
        tfdSetupWithdrawReq.setAgreementRateReq(null);
        tfdSetupWithdrawReq.setProductGroupCd("DCP_GROUP");
        tfdSetupWithdrawReq.setDefaultTerm(1);
        tfdSetupWithdrawReq.setWithdrawReq(null);
        TFDSetupWithdrawResp tfdSetupWithdrawResp = (TFDSetupWithdrawResp) tfdSetupWithdraw.process(tfdSetupWithdrawReq);
        // 放款
        TFDWithdrawReq withdrawReq = this.buildWithdrawReq(withDrawResource);
        withdrawReq.setContrNo(tfdSetupWithdrawResp.getContrNo());
        TFDWithdrawResp withdrawResp = (TFDWithdrawResp) tfdWithdraw.process(withdrawReq);
        Assert.assertNotNull(withdrawResp);
        Assert.assertEquals("S_000", withdrawResp.getRespCode());
        String billNo = withdrawResp.getBillNo();
        String exBizOrderId = withdrawResp.getExBizOrderId();
        // 校验订单放款中
        TNQOrderReq tnqOrderReq = checkLoanThirdPaying(billNo);
        // 支付回调
        TFBPPSynReq pushReq = this.buildTFBPPSynReq(billNo, exBizOrderId, ppsynResource);
        PushResp pushResp = (PushResp) tfbPPSyn.process(pushReq);
        Assert.assertNotNull(pushResp);
        Assert.assertEquals("S_000", pushResp.getRespCode());
        // 校验订单放款成功
        checkLoanSuccess(tnqOrderReq);
        return tfdSetupWithdrawResp.getContrNo();
    }

    /**
     * 校验订单放款成功
     *
     * @param tnqOrderReq
     */
    public void checkLoanSuccess(TNQOrderReq tnqOrderReq) {
        TNQOrderResp tnqOrderResp1 = (TNQOrderResp) tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp1);
        Assert.assertEquals("S_000", tnqOrderResp1.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp1.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp1.getOrderList().get(0).getOrderType());
        Assert.assertTrue(tnqOrderResp1.getOrderList().get(0).getOrderAmt().compareTo(BigDecimal.ZERO) > 0);
        Assert.assertTrue(tnqOrderResp1.getOrderList().get(0).getDealAmt().compareTo(BigDecimal.ZERO) > 0);
        Assert.assertEquals(OrderStatus.S, tnqOrderResp1.getOrderList().get(0).getOrderStatus());
    }

    /**
     * 支付回调
     *
     * @param billNo
     * @param exBizOrderId
     * @return
     */
    public TFBPPSynReq buildTFBPPSynReq(String billNo, String exBizOrderId, Resource orderPpsyn) {
        TFBPPSynReq pushReq = ResourceUtils.parseObject(orderPpsyn, TFBPPSynReq.class);
        pushReq.setBillNo(billNo);
        pushReq.setExBizOrderId(exBizOrderId);
        pushReq.setDealTime(new Date());
        List<ScheduleReq> scheduleList = pushReq.getScheduleList();
        for (int i = 0; i < scheduleList.size(); i++) {
            ScheduleReq scheduleReq = scheduleList.get(i);
            scheduleReq.setTermId(billNo + i);
            LocalDate localDate = LocalDate.now().plusMonths(i + 1);
            scheduleReq.setPmtDueDate(Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        return pushReq;
    }

    /**
     * 校验订单放款中
     *
     * @param billNo
     * @return
     */
    public TNQOrderReq checkLoanThirdPaying(String billNo) {
        TNQOrderReq tnqOrderReq = new TNQOrderReq();
        tnqOrderReq.setBillNoList(Lists.newArrayList(billNo));
        TNQOrderResp tnqOrderResp = (TNQOrderResp) tnqOrder.process(tnqOrderReq);
        Assert.assertNotNull(tnqOrderResp);
        Assert.assertEquals("S_000", tnqOrderResp.getRespCode());
        Assert.assertTrue(CollectionUtils.isNotEmpty(tnqOrderResp.getOrderList()));
        Assert.assertEquals(OrderType.WITHDRAW, tnqOrderResp.getOrderList().get(0).getOrderType());
        Assert.assertTrue(tnqOrderResp.getOrderList().get(0).getOrderAmt().compareTo(BigDecimal.ZERO) > 0);
        Assert.assertEquals(new BigDecimal(0), tnqOrderResp.getOrderList().get(0).getDealAmt());
        Assert.assertEquals(OrderStatus.J, tnqOrderResp.getOrderList().get(0).getOrderStatus());
        return tnqOrderReq;
    }

    /**
     * 构建bt类型放款开户请求
     *
     * @return
     */
    public TFDSetupWithdrawReq buildTFDSetupWithdrawReq(Resource orderWithDraw) {
        // 开户放款请求
        TFDSetupWithdrawReq withdrawReq = ResourceUtils.parseObject(orderWithDraw, TFDSetupWithdrawReq.class);
        // mock
        String billNo = btBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        withdrawReq.setApplyNo(exBizOrderId);
        withdrawReq.setContrNo(SimpleUUIDUtils.generator());
        withdrawReq.setApplyDate(new Date());
        withdrawReq.getWithdrawReq().setBillNo(billNo);
        withdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        withdrawReq.getWithdrawReq().setCusOrderNo(SimpleUUIDUtils.generator());
        withdrawReq.getCustInfo().setUid("MOCK_" + SimpleUUIDUtils.generator().substring(5));
        return withdrawReq;
    }


    /**
     * 构建ep类型放款请求
     *
     * @return
     */
    private TFDWithdrawReq buildWithdrawReq(Resource orderWithDraw) {
        // 开户放款请求
        TFDWithdrawReq withdrawReq = ResourceUtils.parseObject(orderWithDraw, TFDWithdrawReq.class);
        // mock
        String billNo = epBillNo();
        String exBizOrderId = UUID.randomUUID().toString();
        withdrawReq.getWithdrawReq().setBillNo(billNo);
        withdrawReq.getWithdrawReq().setExBizOrderId(exBizOrderId);
        withdrawReq.getWithdrawReq().setCusOrderNo(SimpleUUIDUtils.generator());
        return withdrawReq;
    }

    private String btBillNo() {
        return "BT" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
    }

    private String epBillNo() {
        return "EP" + DateUtils.format(new Date(), DateUtils.YYMMDD) + Math.abs(UUID.randomUUID().toString().hashCode());
    }
}
