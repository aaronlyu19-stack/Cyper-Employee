package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.bean.LockTermDetails;
import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.resp.BaseResp;
import cn.caijiajia.loancore.common.resp.RepayApplyResp;
import cn.caijiajia.loancore.common.resp.RepayLockLoan;
import cn.caijiajia.loancore.common.resp.RepayLockTerm;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.OrderStatus;
import cn.caijiajia.loancore.common.type.OrderType;
import cn.caijiajia.loancore.common.type.PostingFlag;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.lend.CouponBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.service.query.FundLoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderFundDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金借据交易管理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/10/9
 */
@Component
public class OrderFundManager {

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private FundLoanQueryService fundLoanQueryService;

    /**
     * 创建还款流水
     *
     * @param repayBO          还款业务对象
     * @param loan             借款信息
     * @param businessDateTime 业务时间
     * @param org              主体
     * @param repayDeductBO    还款入账明细
     * @param incomeAmount     入账金额
     * @param loanChangeBO     借款变动信息
     * @return OrderFundDO
     */
    public OrderFundDO newRepayIncomeOrder(RepayBO repayBO, LoanBO loan, LocalDateTime businessDateTime, String org, RepayDeductBO repayDeductBO, int incomeAmount, LoanChangeBO loanChangeBO) {
        return new OrderFundDO()
                .setOrg(org)
                .setOrderId(SimpleUUIDUtils.generator())
                .setCustId(loan.getCustomerNo())
                .setUid(repayBO.getUid())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setBillNo(loan.getBillNo())
                .setProductCd(loan.getProductCd())
                .setOrderType(repayBO.getDeductType().convertToOrderType())
                .setDealAmt(incomeAmount)
                .setExtBizOrderId(repayDeductBO.getDeductBizSerialNo())
                .setPayChannel(repayDeductBO.getDeductChannel())
                .setRepayInfo(JSONObject.toJSONString(loanChangeBO))
                .setDealTime(businessDateTime)
                .setOrderStatus(OrderStatus.S)
                .setPostingFlag(PostingFlag.F00)
                .setSetupDate(repayBO.getRepayDay())
                .setOrigOrderId(repayBO.getRepaySerialNo())
                ;
    }

    /**
     * 检查是否重复入账
     *
     * @param repayDeductBOList 还款入账明细
     * @param orderFundList     还款流水
     */
    public static void checkRepeatIncome(List<RepayDeductBO> repayDeductBOList, List<OrderFundDO> orderFundList) {
        List<String> deductSerials = repayDeductBOList.stream().map(RepayDeductBO::getDeductBizSerialNo).collect(Collectors.toList());
        List<String> repeatIncomeSerials = orderFundList.stream().map(OrderFundDO::getExtBizOrderId).filter(deductSerials::contains).collect(Collectors.toList());
        ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isEmpty(repeatIncomeSerials), ErrorResponseEnum.REPAY_INCOME_REPEAT, repeatIncomeSerials.toString());
    }

    /**
     * 获取锁单分期列表
     *
     * @param orderFundDO 还款流水
     * @return 锁单分期列表
     */
    public static List<String> findLockTermList(OrderFundDO orderFundDO) {
        ExceptionUtils.checkArgument(StringUtils.isNotBlank(orderFundDO.getLockTermDetails()));
        LockTermDetails lockTermDetails = JSONObject.parseObject(orderFundDO.getLockTermDetails(), LockTermDetails.class);
        return JSONObject.parseArray(lockTermDetails.getLoanTermDetails(), String.class);
    }

    /**
     * 过滤出还款行为中锁单流水记录
     *
     * @param orderList 还款流水
     * @return 锁单流水，以订单号分组
     */
    public static Map<String, OrderFundDO> findLockOrderMap(List<OrderFundDO> orderList) {
        return orderList.stream().filter(orderDO -> StringUtils.isNotBlank(orderDO.getBillNo()) && StringUtils.isBlank(orderDO.getExtBizOrderId())).collect(Collectors.toMap(OrderFundDO::getBillNo, v -> v));
    }

    /**
     * 过滤出还款行为中父流水记录
     *
     * @param orderList 还款流水
     * @return 父流水
     */
    public static OrderFundDO findParentOrder(List<OrderFundDO> orderList) {
        return orderList.stream().filter(orderDO -> StringUtils.isBlank(orderDO.getBillNo())).findFirst().orElse(null);
    }

    /**
     * 创建还款父订单支付流水
     *
     * @param repayBO          还款业务对象
     * @param businessDateTime 业务时间
     * @param org              主体
     * @return OrderFundDO
     */
    public OrderFundDO newRepayOrderParent(RepayBO repayBO, LocalDateTime businessDateTime, String org) {
        final List<RepayTermBO> repayTermBOList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).collect(Collectors.toList());
        return new OrderFundDO()
                .setOrg(org)
                .setOrderId(SimpleUUIDUtils.generator())
                .setUid(repayBO.getUid())
                .setOrderType(repayBO.getDeductType().convertToOrderType())
                .setOrderAmt(repayBO.getRepayAmount())
                .setDealAmt(IntegerUtil.ZERO)
                .setDealTime(businessDateTime)
                .setOrderStatus(OrderStatus.J)
                .setPostingFlag(PostingFlag.FFF)
                .setSetupDate(repayBO.getRepayDay())
                .setOrigOrderId(repayBO.getRepaySerialNo())
                .setLockTermDetails(orderManager.convertLockTermDetails(repayTermBOList));
    }

    /**
     * 创建还款订单支付流水
     *
     * @param repayBO          还款业务对象
     * @param repayLoan        还款订单业务对象
     * @param loan             订单业务对象
     * @param businessDateTime 业务时间
     * @param org              主体
     * @return OrderFundDO
     */
    public OrderFundDO newRepayApplyOrder(RepayBO repayBO, RepayLoanBO repayLoan, LoanBO loan, LocalDateTime businessDateTime, String org) {
        return new OrderFundDO()
                .setOrg(org)
                .setOrderId(SimpleUUIDUtils.generator())
                .setCustId(loan.getCustomerNo())
                .setUid(repayBO.getUid())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setBillNo(repayLoan.getBillNo())
                .setProductCd(loan.getProductCd())
                .setOrderType(repayBO.getDeductType().convertToOrderType())
                .setDealAmt(IntegerUtil.ZERO)
                .setDealTime(businessDateTime)
                .setOrderStatus(OrderStatus.J)
                .setPostingFlag(PostingFlag.FFF)
                .setSetupDate(repayBO.getRepayDay())
                .setOrigOrderId(repayBO.getRepaySerialNo())
                .setLockTermDetails(orderManager.convertLockTermDetails(repayLoan.getRepayTermList()));
    }

    /**
     * 检查订单是否在途
     *
     * @param uid        用户id
     * @param billNoList 订单列表
     */
    public void checkLoanJourney(String uid, List<String> billNoList) {
        final List<OrderFundDO> loanOrderList = fundLoanQueryService.findOrderByBillNo(uid, billNoList);
        if (CollectionUtils.isNotEmpty(loanOrderList)) {
            final boolean loanProcessing = loanOrderList.stream().anyMatch(orderDO -> !orderDO.getOrderStatus().isEnd());
            ExceptionUtils.checkArgumentWithExtraMsg(!loanProcessing, ErrorResponseEnum.LOAN_IS_JOURNEY, billNoList.toString());
        }
    }

    /**
     * 构建还款申请返回对象
     *
     * @param orderMap 订单交易流水列表
     * @return RepayApplyResp
     */
    public RepayApplyResp buildRepayApplyResp(String repaySerialNo, Map<String, List<OrderFundDO>> orderMap, boolean isRepeat) {
        final List<RepayLockLoan> repayLockLoanList = orderMap.entrySet().stream().map(entry -> {
            List<RepayLockTerm> repayLockTermList = Lists.newArrayList();
            entry.getValue().forEach(orderDO -> repayLockTermList.addAll(orderManager.parseLockTermDetails(orderDO.getLockTermDetails())));
            return new RepayLockLoan()
                    .setBillNo(entry.getKey())
                    .setRepayLockTermList(repayLockTermList);
        }).collect(Collectors.toList());
        if (isRepeat) {
            return BaseResp.newRepeatResp(new RepayApplyResp().setRepaySerialNo(repaySerialNo).setRepayLockLoanList(repayLockLoanList));
        } else {
            return BaseResp.newSuccessResp(new RepayApplyResp().setRepaySerialNo(repaySerialNo).setRepayLockLoanList(repayLockLoanList));
        }
    }

    /**
     * 创建提现订单支付流水
     *
     * @param org          主体
     * @param businessDateTime 业务时间
     * @param loan         订单业务对象
     * @param coupon        优惠券
     * @return OrderFundDO
     */
    public OrderFundDO newWithdrawOrderFund(String org, LocalDateTime businessDateTime, LoanBO loan, CouponBO coupon) {
        return new OrderFundDO()
                .setOrg(org)
                .setOrderId(SimpleUUIDUtils.generator())
                .setCustId(loan.getCustomerNo())
                .setUid(loan.getUid())
                .setProductCd(loan.getProductCd())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setBillNo(loan.getBillNo())
                .setOrderType(OrderType.WITHDRAW)
                .setOrderAmt(loan.getWithdrawAmt())
                .setOrderStatus(OrderStatus.S)
                .setDealAmt(loan.getWithdrawAmt())
                .setDealTime(businessDateTime)
                .setSetupDate(loan.getWithdrawDate())
                .setPostingFlag(PostingFlag.F00)
                .setOrigOrderId(Constants.DEFAULT_ORIG_ORDER_ID)
                .setCoupInfo(Optional.ofNullable(coupon).map(JSONObject::toJSONString).orElse(null))
                .setExtBizOrderId(loan.getExBizOrderId())
                .setExtOrderType(loan.getExtOrderType())
                ;
    }

}
