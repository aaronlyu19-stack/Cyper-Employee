package cn.caijiajia.accountingoperation.service.impl.resolver.deduction;

import cn.caijiajia.accountingoperation.bo.manualdeduction.RepaymentTrialFees;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderInfoBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.RepaymentTrialOutput;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.RepaymentTypeEnum;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.RepayApplySubmitReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq.TradeSubmitReqBuilder;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.accountingoperation.service.ManualDeductionRpcService;
import cn.caijiajia.accountingoperation.service.ManualRepayService;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.accountingoperation.service.resolver.deduction.IManualDeductionResolver;
import cn.caijiajia.accountingoperation.service.resolver.deduction.ResolverManager;
import cn.caijiajia.accountingoperation.util.MathUtils;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.feignclient.LoanBillFeignClient;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 以账单为最小维度的人工扣款相关的 resolver，如还享花账单
 * 相关的人工扣款。
 *
 * @author Gintoki-97
 * @version 2019-03-19
 */
@Slf4j
@Service
public class BillResolver implements IManualDeductionResolver, InitializingBean {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private LoanBillFeignClient loanBillFeignClient;
    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClientProxy;

    @Autowired
    private ManualRepayService manualRepayService;

    @Autowired
    private CardCommonService cardCommonService;

    @Autowired
    private Configs configs;

    @Override
    public void afterPropertiesSet() {
        ResolverManager.regisiterResolver(Constants.RESOLVER_BILL, this);
    }

    @Override
    public RepaymentTrialOutput resolveRepaymentTrial(RepaymentTrialInput repaymentTrialInput) {

        if (repaymentTrialInput == null) {
            log.info("Accept the repayment trial request, but the request parameter is empty");
            return null;
        }

        String uid = this.manualDeductionRpcService.getUidByTrialInputItems(repaymentTrialInput);
        if (StringUtils.isBlank(uid)) {
            if (StringUtils.isNoneBlank(repaymentTrialInput.getMobile(), repaymentTrialInput.getCustomerNo())) {
                throw new CjjClientException(12001, "请输入正确的手机号或者客户号");
            }
        }
        //校验用户是否有权限
        manualRepayService.validateLoginUserRole(uid);
        repaymentTrialInput.setUid(uid);

        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(422, Constants.Error.Client.REPAYMENT_TRIAL_INVALID_USER_INFO);
        }

        // ~ 获取账单详情（相当于试算结果）
        BillQueryReq billQueryReq = this.buildBillQueryReq(uid, repaymentTrialInput.getBillDate());
        BillQueryResp billQueryResp = loanBillFeignClientProxy.billQuery(billQueryReq);

        List<BillDetailBo> bills;
        if (billQueryResp == null || CollectionUtils.isEmpty(bills = billQueryResp.getBills())) {
            return null;
        }

        // ~ 转换响应数据
        return this.convertResponse(uid, bills);
    }

    @Override
    public TradeSubmitReqBuilder resolveManualDeduction(
            TradeSubmitReqBuilder tradeSubmitReqBuilder, ManualDeductionInput manualDeductionInput) {

        // ~ 获取 uid
        final String uid = manualDeductionInput.getUid();
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(422, Constants.Error.Client.REPAYMENT_TRIAL_INVALID_USER_INFO);
        }

        // ~ 幂等处理
        String billDate = manualDeductionInput.getBillDate();
        if (StringUtils.isBlank(billDate)) {
            throw new CjjClientException(422, Constants.Error.Client.MANUAL_DEDUCTION_INVALID_BILL_DATE);
        }
        String billDeductionNo = this.generateOrderNoByBillDate(billDate);
        if (this.isRepeatedCommit(uid, billDeductionNo)) {
            throw new CjjClientException(422, Constants.Error.Client.MANUAL_DEDUCTION_REPEATED_COMMIT_BILL);
        }
        manualDeductionInput.setOrderNo(billDeductionNo);

        // ~ 构建 repayengine 扣款的请求对象，由 tradeorder 使用此参数去调用 repayengine
        RepayApplySubmitReq.RepayApplySubmitReqBuilder repayApplySubmitReqBuilder = RepayApplySubmitReq.builder()
                .uid(uid)
                .bizSerial(manualDeductionInput.getBizSerial())
                .requestSource(Constants.REQUEST_SOURCE)
                .repayType(RepayType.BY_AMOUNT.toString())
                .repayWay(RepayWay.MANUAL_DEDUCT.toString())
                .repayAmount(manualDeductionInput.getDeductAmount());

        // ~~ Convert the pay item list (This service just need one way: bank card)
        this.manualDeductionRpcService.appendPayItemListToBuilder(
                tradeSubmitReqBuilder, repayApplySubmitReqBuilder, manualDeductionInput, true);

        return tradeSubmitReqBuilder;
    }

    // --------------------
    // Private
    // --------------------

    /**
     * 创建一个账单查询对象，使用给定的 uid 和账期，账期的格式
     * 为 yyyyMM。如 201811 则查询 18 年 11 月份的账单。
     *
     * @param uid      uid
     * @param billDate 账期，格式为 yyyyMM
     * @return {@link BillQueryReq}
     */
    private BillQueryReq buildBillQueryReq(String uid, String billDate) {

        BillQueryReq.QueryBillCycleRage queryBillCycleRage = new BillQueryReq.QueryBillCycleRage();
        queryBillCycleRage.setStartBillCycle(billDate);
        queryBillCycleRage.setEndingBillCycle(billDate);

        return new BillQueryReq(uid, true, queryBillCycleRage);
    }

    /**
     * 将账单详情转换为统一的试算结果，统计每一个账单中的相关金额。
     *
     * @param uid   uid
     * @param bills 符合查询条件的账单列表
     * @return {@link RepaymentTrialOutput}
     */
    private RepaymentTrialOutput convertResponse(String uid, List<BillDetailBo> bills) {

        if (CollectionUtils.isEmpty(bills)) {
            return null;
        }
        RepaymentTrialOutput.RepaymentTrialOutputBuilder repaymentTrialOutputBuilder = RepaymentTrialOutput.builder();

        // ~ 转换客户信息
        CustomerResp customerResp = this.manualDeductionRpcService.getCustomerByUid(uid);
        DefaultDebitCardResp debitCardResp = cardCommonService.getDebitCardResp(uid, null);
        this.manualDeductionRpcService.appendToBuilder(repaymentTrialOutputBuilder, customerResp, debitCardResp);

        // ~ 转换卡列表
//        repaymentTrialOutputBuilder.debitCardList(this.manualDeductionDelegator.wrapperCardBoList(debitCardResp));

        // ~ 计算每个账单的各项费用
        RepaymentTrialFees fees = new RepaymentTrialFees();
        // 账单与订单本质上完全不同，但是试算需要返回的结果字段大致相同，所以目前统一使用 OrderInfoBo 来表示响应数据中试算详情部分
        List<OrderInfoBo> orderInfoBoList = Lists.newArrayListWithExpectedSize(bills.size());
        bills.forEach(billDetailBo -> {

            fees.appendTotalLeftAmount(billDetailBo.getLeftAmount())
                    .appendTotalAmount(billDetailBo.getAmount())
                    .appendTotalPrincipal(billDetailBo.getLeftPrincipal())
                    .appendTotalFee(billDetailBo.getLeftFee())
                    .appendTotalInterest(billDetailBo.getLeftInterest())
                    .appendTotalLateFee(billDetailBo.getLeftLateFee())
                    .appendTotalWarrantyFee(0)
                    .appendTotalEarlySettleFee(0);

            orderInfoBoList.add(this.convertBillToOrder(billDetailBo, uid));
        });

        repaymentTrialOutputBuilder.orderInfoList(orderInfoBoList);
        repaymentTrialOutputBuilder
                .leftAmount(fees.getTotalLeftAmount())
                .totalAmount(fees.getTotalAmount())
                .leftPrincipal(fees.getTotalPrincipal())
                .leftFee(fees.getTotalFee())
                .leftLateFee(fees.getTotalLateFee())
                .leftInterest(fees.getTotalInterest())
                .leftEarlySettleFee(fees.getTotalEarlySettleFee())
                .leftWarranty(fees.getTotalWarrantyFee());

        return repaymentTrialOutputBuilder.build();
    }

    /**
     * <p>将账单中相关的数据，填充到一个新的订单对象中。账单与订单从业务上
     * 来说并不相同（账单类似花呗的月账单，订单则是对应每个独立购买记录）。</p>
     *
     * <p>但因为关键字段基本一致，而且目前只支持账单维度的查询与扣款为
     * 了保证同一个接口的响应格式基本一致，所以会用 OrderInfoBo 来表
     * 示一个账单。</p>
     *
     * @param billDetailBo {@link BillDetailBo}
     * @return {@link OrderInfoBo}
     */
    private OrderInfoBo convertBillToOrder(BillDetailBo billDetailBo, String uid) {

        if (billDetailBo == null) {
            return null;
        }

        OrderInfoBo orderInfoBo = this.modelMapper.map(billDetailBo, OrderInfoBo.class);
        orderInfoBo.setOrderNo(this.generateOrderNoByBillDate(billDetailBo.getBillCycle()));
        orderInfoBo.setTotalAmount(MathUtils.toInt(billDetailBo.getAmount()));
        orderInfoBo.setLeftInterest(MathUtils.toInt(orderInfoBo.getLeftInterest()));
        orderInfoBo.setLeftLateFee(MathUtils.toInt(billDetailBo.getLeftLateFee()));
        orderInfoBo.setLeftWarrantyFee(0);
        orderInfoBo.setLeftEarlySettleFee(0);
        orderInfoBo.setTotal(MathUtils.sum(
                orderInfoBo.getLeftPrincipal(), orderInfoBo.getLeftFee(), orderInfoBo.getLeftWarrantyFee(),
                orderInfoBo.getLeftEarlySettleFee(), orderInfoBo.getLeftLateFee(), orderInfoBo.getLeftInterest()));
        orderInfoBo.setBank("分众小贷");
        orderInfoBo.setRepaymentType(RepaymentTypeEnum.REPAYMENT_STAGE.getDesc());
        orderInfoBo.setBusinessType(BusinessTypeEnum.BALANCE_TRANSFER.name());

        // ~ Handle funds default card
        CardBo cardBo = new CardBo();
        if(configs.getManualDeductConfigBo().isGrayDefaultCard()){
            DefaultDebitCardBo debitCardBo = cardCommonService.getDefaultDebitCardV2(uid, null, BankEnum.FOCUS_LOAN.name(), null);
            if (debitCardBo != null){
                cardBo.setCardId(debitCardBo.getCardId());
                cardBo.setCardNo(debitCardBo.getCardNo());
                cardBo.setBankName(debitCardBo.getBankName());
            }
        }else {
            DefaultDebitCardResp fundsDebitCardResp = this.manualDeductionRpcService.getFundsDebitCardResp(uid, BankEnum.FOCUS_LOAN.name(), null);
            if (fundsDebitCardResp != null) {
                cardBo.setCardId(fundsDebitCardResp.getCardId());
                cardBo.setCardNo(fundsDebitCardResp.getCardNo());
                cardBo.setBankName(fundsDebitCardResp.getCardBankName());
            }
        }

        // 卡号脱敏
        String maskCardNo = AoCardServiceImpl.maskCardNo(cardBo.getCardNo());
        cardBo.setCardNo(maskCardNo);
        orderInfoBo.setFundsDefaultDebitgCard(cardBo);

        // ~ 转换卡列表
        List<QueryCardOut> allDebitCardResp = this.manualDeductionRpcService.getAllDebitCardResp(uid, BankEnum.FOCUS_LOAN.name(), null, orderInfoBo.getBusinessType());
        List<CardBo> cardBos = this.manualDeductionRpcService.wrapperAllDebitCards(allDebitCardResp);
        orderInfoBo.setDebitCardList(cardBos);

        return orderInfoBo;
    }

    /**
     * 判断此次账单扣款请求是否是重复提交，大致流程为：账单扣款的
     * orderNo 以特殊格式（BILL$BillDate）存储，当同一个用户
     * 已存在该账单扣款请求时，并且该请求并非处于最终状态，则认为
     * 第二次请求是重复提交。
     */
    private boolean isRepeatedCommit(String uid, String billDeductionNo) {

        if (StringUtils.isBlank(uid) || StringUtils.isBlank(billDeductionNo)) {
            throw new CjjServerException(500, "请求非法，无效的用户 ID 或账单扣款号");
        }

        return !this.manualDeductionRpcService.isFinalStatus(uid, billDeductionNo);
    }

    /**
     * 使用账期生成一个订单号（为账期拼接一个固定前缀），此订单号并不唯一，所以
     * 需要与 uid 一起作业务逻辑判断。
     *
     * @param billDate 账期，字符串类型，格式 yyyyMM
     * @return String: BILL$BillDate
     */
    private String generateOrderNoByBillDate(String billDate) {

        if (StringUtils.isBlank(billDate)) {
            return null;
        }

        String billOrderNo = Constants.RESOLVER_BILL + Constants.Mark.DOLLAR + billDate;
        return billOrderNo.intern();
    }
}