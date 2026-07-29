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
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayDeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.OrderDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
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
 * 借据交易管理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/10/9
 */
@Component
public class OrderManager {

    @Autowired
    private LoanQueryService loanQueryService;

    /**
     * 创建提现订单支付流水
     *
     * @param org 机构
     * @param businessDateTime 业务时间
     * @param loan 借据
     * @return 订单支付流水
     */
    public OrderDO newWithdrawOrder(String org, LocalDateTime businessDateTime, LoanBO loan) {
        return new OrderDO()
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
//                .setPostDate(businessDate)
                .setPostingFlag(PostingFlag.F00)
                .setOrigOrderId(Constants.DEFAULT_ORIG_ORDER_ID)
                .setCoupInfo(Optional.ofNullable(loan.getCoupon()).map(JSONObject::toJSONString).orElse(null))
                .setExtBizOrderId(loan.getExBizOrderId())
                .setExtOrderType(loan.getExtOrderType())
                ;
    }

    /**
     * 创建还款订单支付流水
     *
     * @param repayBO
     * @param repayLoan
     * @param loan
     * @param tradeTime
     * @param org
     * @return
     */
    public OrderDO newRepayApplyOrder(RepayBO repayBO, RepayLoanBO repayLoan, LoanBO loan, LocalDateTime businessDateTime, String org) {
        return new OrderDO()
                .setOrg(org)
                .setOrderId(SimpleUUIDUtils.generator())
                .setCustId(loan.getCustomerNo())
                .setUid(repayBO.getUid())
                .setLoanAcctNo(loan.getLoanAcctNo())
                .setBillNo(repayLoan.getBillNo())
                .setProductCd(loan.getProductCd())
                .setOrderType(repayBO.getDeductType().convertToOrderType())
//                .setOrderAmt(repayLoan.getRepayAmount())
                .setDealAmt(IntegerUtil.ZERO)
                .setDealTime(businessDateTime)
                .setOrderStatus(OrderStatus.J)
                .setPostingFlag(PostingFlag.FFF)
                .setSetupDate(repayBO.getRepayDay())
                .setOrigOrderId(repayBO.getRepaySerialNo())
                .setLockTermDetails(this.convertLockTermDetails(repayLoan.getRepayTermList()));
    }

    /**
     * 创建还款父订单支付流水
     *
     * @param repayBO
     * @param businessDateTime
     * @param org
     * @return
     */
    public OrderDO newRepayOrderParent(RepayBO repayBO, LocalDateTime businessDateTime, String org) {
        final List<RepayTermBO> repayTermBOList = repayBO.getRepayLoanList().stream().map(RepayLoanBO::getRepayTermList).flatMap(List::stream).collect(Collectors.toList());
        return new OrderDO()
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
                .setLockTermDetails(this.convertLockTermDetails(repayTermBOList));
    }

    /**
     * 创建还款订单支付流水
     * @param repayBO 还款对象
     * @param loan 借据
     * @param businessDateTime 业务时间
     * @param repayDeductBO 扣款信息
     * @param incomeAmount 收益金额
     * @param loanChangeBO 借据变更信息
     * @return 订单支付流水
     */
    public OrderDO newRepayIncomeOrder(RepayBO repayBO, LoanDO loan, LocalDateTime businessDateTime,
                                       RepayDeductBO repayDeductBO, int incomeAmount, LoanChangeBO loanChangeBO) {
        return new OrderDO()
                .setOrg(loan.getOrg())
                .setOrderId(SimpleUUIDUtils.generator())
                .setCustId(loan.getCustId())
                .setUid(loan.getUid())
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
     * 构建还款申请返回对象
     * @param repaySerialNo 还款流水号
     * @param orderMap 订单列表
     * @param isRepeat 是否重复
     * @return 还款申请返回对象
     */
    public RepayApplyResp buildRepayApplyResp(String repaySerialNo, Map<String, List<OrderDO>> orderMap,boolean isRepeat) {
        final List<RepayLockLoan> repayLockLoanList = orderMap.entrySet().stream().map(entry -> {
            List<RepayLockTerm> repayLockTermList = Lists.newArrayList();
            entry.getValue().forEach(orderDO -> repayLockTermList.addAll(this.parseLockTermDetails(orderDO.getLockTermDetails())));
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
     * 检查订单是否在途
     *
     * @param uid        用户id
     * @param billNoList 订单列表
     */
    public void checkLoanJourney(String uid, List<String> billNoList) {
        final List<OrderDO> loanOrderList = loanQueryService.findOrderByBillNo(uid, billNoList);
        if (CollectionUtils.isNotEmpty(loanOrderList)) {
            final boolean loanProcessing = loanOrderList.stream().anyMatch(orderDO -> !orderDO.getOrderStatus().isEnd());
            ExceptionUtils.checkArgumentWithExtraMsg(!loanProcessing, ErrorResponseEnum.LOAN_IS_JOURNEY, billNoList.toString());
        }
    }

    /**
     * 解析锁定分期详情
     *
     * @param lockTermDetails
     * @return
     */
    public List<RepayLockTerm> parseLockTermDetails(String lockTermDetails) {
        List<RepayLockTerm> lockTerms = Lists.newArrayList();
        if (StringUtils.isNotBlank(lockTermDetails)) {
            LockTermDetails details = new Gson().fromJson(lockTermDetails, LockTermDetails.class);
            String loanTermDetails = details.getLoanTermDetails();
            if (StringUtils.isNotBlank(loanTermDetails)) {
                List<String> lockDetails = new Gson().fromJson(loanTermDetails, new TypeToken<List<String>>() {
                }.getType());
                lockTerms.addAll(lockDetails.stream().map(termId -> new RepayLockTerm().setTermId(termId)).collect(Collectors.toList()));
            }
        }
        return lockTerms;
    }

    /**
     * 过滤出还款行为中父流水记录
     * @param orderList 还款流水
     * @return
     */
    public static OrderDO findParentOrder(List<OrderDO> orderList) {
        return orderList.stream().filter(orderDO -> StringUtils.isBlank(orderDO.getBillNo())).findFirst().orElse(null);
    }

    /**
     * 过滤出还款行为中锁单流水记录
     * @param orderList 还款流水
     * @return 锁单流水，以订单号分组
     */
    public static Map<String, OrderDO> findLockOrderMap(List<OrderDO> orderList) {
        return orderList.stream().filter(orderDO -> StringUtils.isNotBlank(orderDO.getBillNo()) && StringUtils.isBlank(orderDO.getExtBizOrderId())).collect(Collectors.toMap(OrderDO::getBillNo, v -> v));
    }

    public static List<String> findLockTermList(OrderDO orderDO) {
        ExceptionUtils.checkArgument(StringUtils.isNotBlank(orderDO.getLockTermDetails()));
        LockTermDetails lockTermDetails = JSONObject.parseObject(orderDO.getLockTermDetails(), LockTermDetails.class);
        return JSONObject.parseArray(lockTermDetails.getLoanTermDetails(), String.class);
    }

    /**
     * 构建锁定分期详情
     *
     * @param repayTermList
     * @return
     */
    public String convertLockTermDetails(List<RepayTermBO> repayTermList) {
        LockTermDetails lockTermDetails = new LockTermDetails();
        lockTermDetails.setLoanTermDetails(new Gson().toJson(repayTermList.stream().map(RepayTermBO::getTermId).collect(Collectors.toList())));
        return new Gson().toJson(lockTermDetails);
    }
}
