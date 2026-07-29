package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.bo.RefundLoanRepaidBo;
import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffTransLogBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.RefundBankEnterPrisesTypeEnum;
import cn.caijiajia.accountingoperation.common.req.RefundAccountReq;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.common.req.RefundVoucherReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.converter.RefundConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.mapper.*;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.ExcelUtil;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.standingbook.ChargeTransManger;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.BeanCopyMapping;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.standingbook.common.req.RefundedAmountReq;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RefundRepository {
    private final List<PayTradeHandleStatus> SUCCESS_SET = Lists.newArrayList(PayTradeHandleStatus.SUCCESS, PayTradeHandleStatus.PART_SUCCESS);
    private final List<PayTradeHandleStatus> FAIL_SET = Lists.newArrayList(PayTradeHandleStatus.FAILURE, PayTradeHandleStatus.INIT_ABORT);
    private final List<PayTradeHandleStatus> PROCESSING_SET = Lists.newArrayList(PayTradeHandleStatus.PROCESSING);

    @Autowired
    private RefundPaymentMapper paymentMapper;
    @Autowired
    private RefundMapper refundMapper;
    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;
    @Autowired
    private RefundConverter refundConverter;
    @Autowired
    private RefundChargeUpVoucherMapper refundVoucherMapper;
    @Autowired
    private RefundAttachmentMapper attachmentMapper;
    @Autowired
    private RefundPaymentMapper refundPaymentMapper;
    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;
    @Autowired
    private StandingBookFeignClient standingBookFeignClient;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private RefundCompensationOrderMapper compensationOrderMapper;
    @Autowired
    private RefundCompensationOrderLogMapper compensationOrderLogMapper;
    @Autowired
    private LoanRpcService loanRpcService;
    @Autowired
    private Configs configs;
    @Autowired
    private ExcelUtil excelUtil;
    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;
    @Autowired
    private ChargeTransManger chargeTransManger;
    @Autowired
    private PostLoanService postLoanService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private RefundBankEnterprisesMapper refundBankEnterprisesMapper;

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void storeSubmit(Refund refund, RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos) {
        String paymentAcctNo = null;
        RefundType refundType = RefundType.valueOf(refund.getRefundType());
        if (refundType == RefundType.SINGLE_REFUND) {
            validateSingle(submitReq);
            updateStatus(submitReq.getVoucherReqs(), ChargeUpStatusEnum.CHARGING_UP, ChargeUpStatusEnum.REFUND_DOING, true);
            //获取付方账号
            if(RefundChargeUpFirstReasonType.REFUND_NORMAL.equals(submitReq.getRefundFirstReason())) {
                paymentAcctNo = getPaymentAccount(submitReq.getVoucherReqs());
            }
        }
        if (refundType == RefundType.COMPENSATION_REFUND) {
            validateCompensation(submitReq,compensationBos, true);
        }
        //保存数据
        refundMapper.insertSelective(refund);
        List<RefundPayment> refundPayments = refundConverter.convertPayments(refund, submitReq.getAccountReqs(), paymentAcctNo);
        refundPayments.forEach(it -> paymentMapper.insertSelective(it));

        //溢缴款退款
        if(refundType == RefundType.SINGLE_REFUND || refundType == RefundType.BATCH_REFUND) {
            List<RefundChargeUpVoucher> vouchers = refundConverter.convertVouchers(refund,
                    selectFlowPayment(submitReq.getVoucherReqs()));
            vouchers.forEach(it -> refundVoucherMapper.insertSelective(it));
        }
        //补偿退款
        if(refundType == RefundType.COMPENSATION_REFUND){
            saveCompensation(refund,submitReq,compensationBos);
        }

        updateAttachment(refund, submitReq);

    }

    /**
     * 获取付方账户号
     * @param voucherReqs
     * @return
     */
    private String getPaymentAccount(List<RefundVoucherReq> voucherReqs) {
        //单渠道校验
        List<String> channels = voucherReqs.stream().map(RefundVoucherReq::getChannel).distinct().collect(Collectors.toList());
        if(channels.size() > 1) {
            throw new CjjClientException(ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_MULIT_CHANNEL_ERROR.getCode(), ErrorCodeMsgEnum.REFUND_SUBMIT_FLOW_MULIT_CHANNEL_ERROR.getDesc());
        }
        String channel = channels.get(0);
        Map<String, Object> getCMBFlowConfig = configs.getGetCMBFlowConfig();
        Object account = getCMBFlowConfig.get(channel);
        if(account != null) {
            return account.toString();
        }
        return null;
    }

    private void saveCompensation(Refund refund,RefundChargeUpSubmitReq submitReq,List<RefundCompensationBo> compensationBos){
        for (RefundCompensationBo compensationBo : compensationBos) {
            //更新领域
            compensationBo.updateOrderAndLog(refund.getRefundNo(),submitReq.getRefundFirstReason(),matchRefundAmount(submitReq.getAccountReqs(), compensationBo.getLoanRepaidBo()));
            RefundCompensationOrder order = compensationBo.getCompensationOrder();
            RefundCompensationOrderExample example = new RefundCompensationOrderExample();
            RefundCompensationOrderExample.Criteria criteria = example.createCriteria();
            criteria.andOrderNoEqualTo(order.getOrderNo());
            List<RefundCompensationOrder> orders = compensationOrderMapper.selectByExample(example);
            if(CollectionUtils.isNotEmpty(orders)){
                RefundCompensationOrder record = new RefundCompensationOrder();
                record.setRefundable(order.getRefundable());
                record.setRebateRefundedAmount(order.getRebateRefundedAmount());
                record.setRepayRefundedAmount(order.getRepayRefundedAmount());
                criteria.andRefundableEqualTo(Boolean.TRUE.toString());
                int row = compensationOrderMapper.updateByExampleSelective(record, example);
                Checker.checkArgument(row == 1,"订单锁定中不能发起退款");
            }else{
                RefundCompensationOrder refundCompensationOrder = compensationBo.getCompensationOrder();
                compensationOrderMapper.insertSelective(refundCompensationOrder);
            }
            compensationOrderLogMapper.insertSelective(compensationBo.getCompensationOrderLog());
        }
    }

    private void updateAttachment(Refund refund, RefundChargeUpSubmitReq submitReq) {
        if (CollectionUtils.isEmpty(submitReq.getAttachmentNos())) {
            return;
        }
        RefundAttachmentExample example = new RefundAttachmentExample();
        example.createCriteria().andAttachmentNoIn(submitReq.getAttachmentNos());

        RefundAttachment record = new RefundAttachment();
        record.setRefundNo(refund.getRefundNo());
        record.setUploadBy(submitReq.getSubmitBy());
        record.setUpdateBy(submitReq.getSubmitBy());
        attachmentMapper.updateByExampleSelective(record, example);
    }


    private void validateSingle(RefundChargeUpSubmitReq submitReq) {
//        Checker.checkArgument(submitReq.getAccountReqs().size() == 1, "单笔退款只能有一个收款人");
        checkInput(submitReq.getVoucherReqs(), submitReq.getAccountReqs(), ChargeUpStatusEnum.CHARGING_UP);
    }

    /**
     * 补偿退款校验
     * @param submitReq
     * @param compensationBos
     * @param refundableFlag 如果是工单审批阶段，不需要重校验refundable字段
     */
    public void validateCompensation(RefundChargeUpSubmitReq submitReq,
                                     List<RefundCompensationBo> compensationBos,
                                     boolean refundableFlag) {
        for (RefundCompensationBo compensationBo : compensationBos) {
            RefundCompensationOrder order = compensationBo.getCompensationOrder();
            if(refundableFlag){
                Checker.checkArgument(order==null
                                || StringUtils.equalsIgnoreCase(order.getRefundable(), Boolean.TRUE.toString()),
                        "订单锁定中不能发起退款");
            }
            compensationBo.check(submitReq.getRefundFirstReason(), matchRefundAmount(submitReq.getAccountReqs(), compensationBo.getLoanRepaidBo()));
        }
    }

    /**
     * 匹配提交退款金额
     * @param accountReqs
     * @param loanRepaidBo
     * @return
     */
    private int matchRefundAmount(List<RefundAccountReq> accountReqs, RefundLoanRepaidBo loanRepaidBo){
        Optional<RefundAccountReq> optional = accountReqs.stream().filter(req -> req.getOrderNo().equals(loanRepaidBo.getOrderNo())).findFirst();
        if(!optional.isPresent()){
            log.info("matchRefundAmount orderNo:{}", loanRepaidBo.getOrderNo());
            throw new CjjClientException(12001,"未成功匹配到订单号，请重新提交");
        }
        return optional.get().getAmount();
    }

    public Refund getRefund(String refundNo) {
        RefundExample example = new RefundExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        List<Refund> refunds = refundMapper.selectByExample(example);
        return CollectionUtils.isEmpty(refunds) ? null : refunds.get(0);
    }

    public Refund getRefundByWorkOrderNo(String auditNo) {
        RefundExample example = new RefundExample();
        example.createCriteria().andAuditNoEqualTo(auditNo);
        List<Refund> refunds = refundMapper.selectByExample(example);
        return CollectionUtils.isEmpty(refunds) ? null : refunds.get(0);
    }


    public void updateAudit(String refundNo, RefundStatus status, String auditBy, String auditMessage, String bpmNo) {
        RefundExample example = new RefundExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);

        Refund record = new Refund();
        record.setAuditBy(auditBy);
        record.setAuditComment(auditMessage);
        record.setAuditNo(bpmNo);
        record.setAuditTime(new Date());
        record.setStatus(status.name());
        refundMapper.updateByExampleSelective(record, example);
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void handleRefundPayment(Refund refund, RefundPayment payment, String errCode, ChargeSubTypeEnum chargeSubTypeEnum) {
        PayTradeHandleStatus status = convertPaymentStatus(payment.getStatus());
        if (status != null) {
            if(status == PayTradeHandleStatus.INIT){
                log.warn("Payment result status is init  {}", refund.getRefundNo());
                return;
            }
            int row = savePaymentResult(payment, PayTradeHandleStatus.PROCESSING);
            if (row < 1) {
                log.warn("重复的支付结果处理 {}", JSON.toJSONString(payment));
                return;
            }
            RefundType refundType = RefundType.valueOf(refund.getRefundType());
            if (refundType == RefundType.SINGLE_REFUND) {
                handSingleRefund(refund, payment, status, chargeSubTypeEnum);
                handBankEnterprisesRefund(refund, payment, errCode);
                return;
            }
            if (refundType == RefundType.COMPENSATION_REFUND) {
                handCompensationRefund(refund, payment, status);
                return;
            }
            Checker.throwClientException("未实现" + refund.getRefundType());
        }
    }

    /**
     * 银企退款
     * @param refund
     * @param payment
     * @param errCode
     */
    private void handBankEnterprisesRefund(Refund refund, RefundPayment payment, String errCode) {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andRefundNoEqualTo(refund.getRefundNo()).andRefundPaymentNoEqualTo(payment.getRefundPaymentNo())
                .andStatusIn(Arrays.asList(RefundBankEnterPrisesStatusEnum.PROCESSING.name(), RefundBankEnterPrisesStatusEnum.PAYMENT_PROCESSING.name()));
        List<RefundBankEnterprises> bankEnterprises = refundBankEnterprisesMapper.selectByExample(example);
        bankEnterprises.forEach(orig->{
            if(PayTradeHandleStatus.SUCCESS.name().equals(payment.getStatus())) {
                orig.setStatus(RefundBankEnterPrisesStatusEnum.SUCCESS.name());
            } else if(PayTradeHandleStatus.FAILURE.name().equals(payment.getStatus())) {
                orig.setErrorCode(errCode);
                orig.setErrorMsg(payment.getMessage());
                orig.setStatus(RefundBankEnterPrisesStatusEnum.FAIL.name());
                //原路退回失败
                List<String> errCodes = configs.getReserveRepayControlConfig().getBackRefundErrorCode();
                if(RefundBankEnterPrisesTypeEnum.ORIGIN.name().equals(orig.getType()) && errCodes.contains(errCode)) {
                    addBackChannelRefund(orig);
                }
            } else if(PayTradeHandleStatus.PROCESSING.name().equals(payment.getStatus())) {
                orig.setStatus(RefundBankEnterPrisesStatusEnum.PAYMENT_PROCESSING.name());
            }
            //更新状态
            refundBankEnterprisesMapper.updateStatus(orig);
        });
    }

    private void addBackChannelRefund(RefundBankEnterprises bankEnterprises) {
        String backChannel = bankEnterprises.getBackChannel();
        if(Constants.BACK_CHANNEL_NULL.equals(backChannel)) {
            return;
        }

        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andOrigRefundNoEqualTo(bankEnterprises.getRefundNo());
        List<RefundBankEnterprises> otherPays = refundBankEnterprisesMapper.selectByExample(example);
        //已存在备份通道退款记录则不再创建
        if(CollectionUtils.isNotEmpty(otherPays) && !RefundBankEnterPrisesOriginEnum.CHARGE_REFUND.name().equals(bankEnterprises.getOriginType())) {
            return;
        }
        //创建备用通道退款记录
        RefundBankEnterprises backRefund = bulidBackRefund(bankEnterprises);
        if(Constants.BACK_CHANNEL_TRIPARTITE.equals(backChannel)) {
            backRefund.setChannel(bankEnterprises.getChannel());
            backRefund.setRefundChannel(RefundChannelEnum.TRIPARTITE_PAYMENT.name());
        } else {
            backRefund.setRefundChannel(RefundChannelEnum.BANKS_ENTERPRISES.name());
            backRefund.setChannel(backChannel);
        }
        refundBankEnterprisesMapper.insertSelective(backRefund);
    }

    private RefundBankEnterprises bulidBackRefund(RefundBankEnterprises otherPay) {
        RefundBankEnterprises backRefund = new RefundBankEnterprises();
        backRefund.setOrigRefundNo(otherPay.getRefundNo());
        backRefund.setBankSerial(otherPay.getBankSerial());
        backRefund.setAmount(otherPay.getAmount());
        backRefund.setStatus(RefundBankEnterPrisesStatusEnum.INIT.name());
        backRefund.setType(RefundBankEnterPrisesTypeEnum.BACK_CHANNEL.name());
        backRefund.setRefundReason(otherPay.getRefundReason());
        backRefund.setOriginType(otherPay.getOriginType());
        backRefund.setCreatedBy(Constants.SYSTEM_DOWN);
        backRefund.setUpdatedBy(Constants.SYSTEM_DOWN);
        return backRefund;
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void updateFailRefundRecord(Refund refund, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        String refundNo = refund.getRefundNo();
        updateRefundRecord(refundNo, operator, rejectReason, workOrderStatusEnum);
        updateRefundPayment(refundNo, PayTradeHandleStatus.INIT_ABORT.name());
        RefundType refundType = RefundType.valueOf(refund.getRefundType());
        if(refundType == RefundType.SINGLE_REFUND || refundType == RefundType.BATCH_REFUND){
            unlockOverFlowPaymentRecord(refundNo);
        }
        if(refundType == RefundType.COMPENSATION_REFUND){
            rollbackCompensation(refund);
        }
    }

    public void rollbackCompensation(Refund refund){
        String refundNo = refund.getRefundNo();
        List<RefundPayment> refundPayments = getRefundPayment(refundNo);
        for (RefundPayment refundPayment : refundPayments) {
           rollbackCompensationAmount(refund, refundPayment);
        }
    }
    public void rollbackCompensation(Refund refund, String orderNo){
        String refundNo = refund.getRefundNo();
        List<RefundPayment> refundPayments = getRefundPayment(refundNo, orderNo);
        if (CollectionUtils.isEmpty(refundPayments)){
            return;
        }
        RefundPayment refundPayment = refundPayments.get(0);
       rollbackCompensationAmount(refund, refundPayment);
    }
    private void rollbackCompensationAmount(Refund refund, RefundPayment refundPayment){
        RefundCompensationBo compensation = getRefundCompensation(refund.getRefundNo(), refundPayment.getOrderNo());

        compensation.rollbackRefundedAmount(RefundChargeUpFirstReasonType.valueOf(refund.getRefundFirstReason()),refundPayment.getAmount());

        RefundCompensationOrder order = compensation.getCompensationOrder();

        RefundCompensationOrder record = new RefundCompensationOrder();
        record.setRefundable(order.getRefundable());
        record.setRepayRefundedAmount(order.getRepayRefundedAmount());
        record.setRebateRefundedAmount(order.getRebateRefundedAmount());

        RefundCompensationOrderExample example = new RefundCompensationOrderExample();
        example.createCriteria().andRefundableEqualTo(Boolean.FALSE.toString())
                .andOrderNoEqualTo(order.getOrderNo());
        int row = compensationOrderMapper.updateByExampleSelective(record, example);
        Checker.checkArgument(row == 1,"回滚补偿金额失败");
    }

    private void unlockOverFlowPaymentRecord(String refundNo) {
        RefundChargeUpVoucherExample example = new RefundChargeUpVoucherExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        List<RefundChargeUpVoucher> refundChargeUpVouchers = refundVoucherMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(refundChargeUpVouchers)) {
            log.warn("退款工单号【%s】不存在对应流水信息", refundNo);
        }
        refundChargeUpVouchers.forEach(v -> overFlowPaymentService.updateStatus(v.getBankSerial(), ChargeUpStatusEnum.REFUND_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name()));
    }

    private void updateRefundPayment(String refundNo, String status) {
        RefundPaymentExample example = new RefundPaymentExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        RefundPayment refundPayment = new RefundPayment();
        refundPayment.setStatus(status);
        refundPaymentMapper.updateByExampleSelective(refundPayment, example);
    }

    private void updateRefundRecord(String refundNo, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        RefundExample example = new RefundExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);

        Refund record = new Refund();
        record.setAuditBy(operator);
        record.setAuditComment(rejectReason);
        record.setAuditTime(new Date());
        record.setStatus(workOrderStatusEnum.name());
        refundMapper.updateByExampleSelective(record, example);

    }


    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void handleBpmReject(Refund refund, RefundStatus status, String auditBy, String auditMessage, String auditNo) {
        updateAudit(refund.getRefundNo(), status, auditBy, auditMessage, auditNo);
        /**
         * 将每条挂账流水的状态从“挂账处理中”调整为“挂账成功”
         */
        List<RefundVoucherReq> voucherReqs = getRefundVoucherReq(refund.getRefundNo(), null);
        updateStatus(voucherReqs, ChargeUpStatusEnum.CHARGE_UP_DOING, ChargeUpStatusEnum.CHARGING_UP, false);
    }

    private List<RefundVoucherReq> getRefundVoucherReq(String refundNo, String bankSerial) {
        List<RefundChargeUpVoucher> refundVoucher = getRefundVoucher(refundNo, bankSerial);
        List<RefundVoucherReq> voucherReqs = refundVoucher.stream().map(it -> {
            RefundVoucherReq voucherReq = new RefundVoucherReq();
            voucherReq.setBankSerial(it.getBankSerial());
            voucherReq.setOverFlowAmount(it.getOverFlowAmount());
            voucherReq.setEnterAmount(it.getEnterAmount());
            voucherReq.setRefundAmount(it.getRefundAmount());
            return voucherReq;
        }).collect(Collectors.toList());
        return voucherReqs;
    }
    private void invokeStandingBook(Refund refund, RefundPayment payment,OverFlowPayment overFlowPayment) {
        RefundedAmountReq amountReq = new RefundedAmountReq();
        amountReq.setRefundedAmount(payment.getAmount());
        amountReq.setRefundedSerial(payment.getRefundPaymentNo());
        amountReq.setWorkOrderType(refund.getRefundFirstReason());
        amountReq.setTradeAt(payment.getTradeAt());
        amountReq.setWorkOrderNo(payment.getRefundNo());
        amountReq.setPaymentBizSerial(payment.getPaymentOrderNo());
        String bankSerial = overFlowPayment.getBankSerial();
        if (StringUtils.isNotBlank(bankSerial) && bankSerial.startsWith("REPAY_")) {
            StringBuilder reverse = new StringBuilder(bankSerial).reverse();
            String substring = reverse.substring(0, 36);
            reverse.setLength(0);
            bankSerial = reverse.append(substring).reverse().toString();
        }
        amountReq.setDeductSerial(bankSerial);
        amountReq.setDeductChannel(getRepayChannel(overFlowPayment.getChannel()).getString("NAME"));
        String orderNo = overFlowPayment.getDebitOrderNo();
        if (StringUtils.isNotBlank(orderNo)) {
            amountReq.setOrderNo(orderNo);
            StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                    .orderNo(Lists.newArrayList(orderNo))
                    .includePlan(false)
                    .build();
            StageOrdersResp stageOrdersResp=loanRpcService.getOrdersInfo(stageOrdersReq);
            if (stageOrdersResp != null && CollectionUtils.isNotEmpty(stageOrdersResp.getOrdersInfoList())){
                OrdersInfo info = stageOrdersResp.getOrdersInfoList().get(0);
                amountReq.setUid(info.getUid());
                amountReq.setBank(info.getBank());
                amountReq.setAssetId(info.getAssetId());
                amountReq.setLendFundCode(info.getLendFundCode());
                amountReq.setProduct(info.getProduct());
                amountReq.setBusinessType(info.getBusinessType());
            }
        }
        standingBookFeignClient.receiveRefundedEvent(amountReq);
    }

    private void invokeStandingBook4Compensaction(Refund refund,
                                                  RefundPayment payment,
                                                  RefundCompensationOrderLog orderLog,
                                                  OrdersInfo info) {
        String refundFirstReason = refund.getRefundFirstReason();
        RefundedAmountReq amountReq = new RefundedAmountReq();
        amountReq.setRefundedAmount(payment.getAmount());
        amountReq.setRefundedSerial(payment.getRefundPaymentNo());
        amountReq.setWorkOrderType(refundFirstReason);
        amountReq.setOrderNo(orderLog.getOrderNo());
        amountReq.setTradeAt(payment.getTradeAt());
        amountReq.setWorkOrderNo(payment.getRefundNo());
        amountReq.setPaymentBizSerial(payment.getPaymentOrderNo());
        String bank = "";
        if(info != null){
            bank = info.getBank();
            amountReq.setUid(info.getUid());
            amountReq.setBank(info.getBank());
            amountReq.setAssetId(info.getAssetId());
            amountReq.setLendFundCode(info.getLendFundCode());
            amountReq.setProduct(info.getProduct());
            amountReq.setBusinessType(info.getBusinessType());
            // 如果一级原因类型为'优惠返现重汇'，需要传入分期参数
            if(RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE.name().equals(refundFirstReason)){
                List<OrdersInfo.PlanInfo> planInfoList = info.getPlanInfoList();
                if(CollectionUtils.isNotEmpty(planInfoList)){
                    List<RefundedAmountReq.StagePlanInfo> stagePlanInfos = stagePlanInfos(planInfoList, payment.getAmount());
                    amountReq.setStagePlanInfos(stagePlanInfos);
                }
            }
        }
        // 考虑17，18年的历史订单数据可能会出现从loancore拿不到assetid，所以重新查询资金组接口覆盖掉assetid
        String assetId = bankGatewayGetStageOrder(info.getUid(), orderLog.getOrderNo(), bank);
        log.info("assetId = {}", assetId);
        if(StringUtils.isNotBlank(assetId)){
            amountReq.setAssetId(assetId);
        }
        Checker.checkAndThrowException(StringUtils.isBlank(amountReq.getAssetId()), "assetId为空!");
        standingBookFeignClient.receiveRefundedEvent(amountReq);
    }

    /**
     * 分期列表--拆分金额到每期
     * @param planInfoList
     * @param refund
     * @return
     */
    public List<RefundedAmountReq.StagePlanInfo> stagePlanInfos(List<OrdersInfo.PlanInfo> planInfoList, Integer amount){
        List<RefundedAmountReq.StagePlanInfo> collect = new ArrayList<>();
        for (OrdersInfo.PlanInfo planInfo: planInfoList) {
            // 可退金额
            Integer leftRebateAmt = planInfo.getLeftRebateAmt();
            if(leftRebateAmt == null || leftRebateAmt <= 0){
                continue;
            }
            RefundedAmountReq.StagePlanInfo stagePlanInfo = new RefundedAmountReq.StagePlanInfo();
            stagePlanInfo.setStageNo(planInfo.getStageNo());
            if(amount.equals(leftRebateAmt)){
                stagePlanInfo.setRefundedAmount(amount);
                collect.add(stagePlanInfo);
                break;
            }
            if(amount < leftRebateAmt){
                stagePlanInfo.setRefundedAmount(amount);
                collect.add(stagePlanInfo);
                break;
            }
            stagePlanInfo.setRefundedAmount(leftRebateAmt);
            collect.add(stagePlanInfo);
            amount -= leftRebateAmt;
        }
        return collect;
    }


//    public static void main(String[] args) {
//        RefundRepository refundRepository = new RefundRepository();
//        String str = "[{\"stagePlanNo\":\"CH2021071210000380300\",\"exceedStatus\":\"M0\",\"fee\":750,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"PAY_OFF\",\"principal\":33085,\"repaidAt\":1622623706000,\"repaymentDate\":1628697600000,\"amount\":34534,\"stageNo\":1,\"leftPrincipal\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":0,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":699,\"leftWarrantyFee\":0,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":\"MANUAL_REPAY\",\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":34534,\"paidPrincipal\":33085,\"paidFee\":750,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":699,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":121,\"leftRebateInterestAmt\":121,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":113,\"leftRebateGuarFeeAmt\":113,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":1,\"leftRebateAmt\":1,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021071210000380301\",\"exceedStatus\":\"M0\",\"fee\":502,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":33333,\"repaidAt\":null,\"repaymentDate\":1631376000000,\"amount\":34534,\"stageNo\":2,\"leftPrincipal\":33333,\"leftFee\":502,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":34534,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":699,\"leftWarrantyFee\":699,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":6,\"rebatedAmt\":0},{\"stagePlanNo\":\"CH2021071210000380302\",\"exceedStatus\":\"M0\",\"fee\":252,\"interest\":0,\"lateFee\":0,\"lendStatus\":\"LENDING\",\"principal\":33582,\"repaidAt\":null,\"repaymentDate\":1633968000000,\"amount\":34535,\"stageNo\":3,\"leftPrincipal\":33582,\"leftFee\":252,\"leftInterest\":0,\"leftLateFee\":0,\"leftAmount\":34535,\"prepaymentFee\":0,\"leftPrepaymentFee\":0,\"warrantyFee\":701,\"leftWarrantyFee\":701,\"compoundInterest\":null,\"leftCompoundInterest\":null,\"compensateStatus\":\"NOT_COMPENSATED\",\"compensateDate\":null,\"deductType\":null,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"processTagType\":null,\"processTagTime\":null,\"processTagContent\":null,\"handleTagType\":null,\"handleTagTime\":null,\"handleTagContent\":null,\"aheadRepayDayFeeDownAmount\":0,\"aheadRepayDayWarrantyFeeDownAmount\":0,\"workOrderFeeDownAmount\":0,\"workOrderWarrantyFeeDownAmount\":0,\"workOrderInterestDownAmount\":0,\"workOrderLateFeeDownAmount\":0,\"paidAmount\":0,\"paidPrincipal\":0,\"paidFee\":0,\"paidInterest\":0,\"paidLateFee\":0,\"paidWarrantyFee\":0,\"paidPrepaymentFee\":0,\"paidCompound\":0,\"schdTotRebatePrinAmt\":0,\"leftRebatePrinAmt\":0,\"rebatedPrinAmt\":0,\"schdTotRebateInterestAmt\":0,\"leftRebateInterestAmt\":0,\"rebatedInterestAmt\":0,\"schdTotRebateGuarFeeAmt\":0,\"leftRebateGuarFeeAmt\":0,\"rebatedGuarFeeAmt\":0,\"schdTotRebateAmt\":0,\"leftRebateAmt\":2,\"rebatedAmt\":0}]";
//        List<OrdersInfo.PlanInfo> planInfos = JSONObject.parseObject(str, new TypeReference<List<OrdersInfo.PlanInfo>>() {
//        });
//
//        Refund refund = new Refund();
//        refund.setAmount(10);
////        refundRepository.
// (planInfos, refund);
//        refundRepository.rebateTerms(planInfos, refund);
//
//
//    }


    public JSONObject getRepayChannel(String channel) {
        JSONObject chargeConfigs = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        JSONObject colletionJsonObject = chargeConfigs.getJSONObject(Constants.COLLECTION_ACCOUNT);
        Set<String> keySet = colletionJsonObject.keySet();
        JSONObject zhiheJsonObject = chargeConfigs.getJSONObject("ZHIHE");
        keySet.forEach(zhiheJsonObject::remove);
        JSONObject shuheJsonObject = chargeConfigs.getJSONObject("SHUHE");
        JSONObject tempJsonObject = new JSONObject();
        tempJsonObject.putAll(zhiheJsonObject);
        tempJsonObject.putAll(shuheJsonObject);
        return tempJsonObject.getJSONObject(channel);
    }

    private void handCompensationRefund(Refund refund, RefundPayment payment, PayTradeHandleStatus status) {
        if (PROCESSING_SET.contains(status)) {
            log.info("退款处理中，不再更新「%s」", JSON.toJSONString(payment));
            return;
        }

        //退款工单,终态更新
        refundFinishedStatus(refund);

        if (SUCCESS_SET.contains(status)) {
            String refundFirstReason = refund.getRefundFirstReason();
            RefundCompensationOrderLog orderLog = updateRefundable(refund, payment.getOrderNo());

            //查询订单信息
            StageOrdersReq stageOrdersReq = StageOrdersReq.builder()
                    .orderNo(Lists.newArrayList(orderLog.getOrderNo()))
                    .includePlan(true)
                    .build();
            OrdersInfo ordersInfo = loanRpcService.getOrdersInfo(stageOrdersReq).getOrdersInfoList().get(0);

            //暂时放在事物内部 保证本地状态和调用台账一起成功 否则需要通过job重试发送台账
            //目前由支付结果查询job保证重试
            invokeStandingBook4Compensaction(refund, payment,orderLog, ordersInfo);
            //调用loan记账
            RefundChargeUpFirstReasonType type = RefundChargeUpFirstReasonType.valueOf(refundFirstReason);
            List<RefundChargeUpFirstReasonType> needRefundIncomes = Lists.newArrayList(RefundChargeUpFirstReasonType.REFUND_REMITTANCE,
                                                        RefundChargeUpFirstReasonType.REFUND_COMPENSATION,
                                                        RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE);
            if(needRefundIncomes.contains(type)){
                RefundIncomeReq incomeReq = new RefundIncomeReq();
                incomeReq.setOrderNo(orderLog.getOrderNo());
                incomeReq.setRequestSerial(payment.getRefundPaymentNo());
                RefundIncomeReq.RequestEnum requestType;
                incomeReq.setRefundAmount(payment.getAmount());
                if(RefundChargeUpFirstReasonType.REFUND_REMITTANCE.equals(type)){
                    requestType = RefundIncomeReq.RequestEnum.MANUAL_RECOUP_REFUND;
                }else{
                    requestType = RefundIncomeReq.RequestEnum.REFUNDED_COMPENSATE;
                }
                incomeReq.setRequestType(requestType);
                incomeReq.setTransDate(payment.getTradeAt());
                // 如果一级原因类型为'优惠返现重汇'，需要传入分期参数
                if(RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE.name().equals(refundFirstReason)) {
                    incomeReq.setRequestType(RefundIncomeReq.RequestEnum.MANUAL_RECOUP_REFUND_REBATE);
                    List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList();
                    if (CollectionUtils.isNotEmpty(planInfoList)) {
                        List<RefundIncomeReq.RebateTerm> rebateTerms = rebateTerms(planInfoList, payment);
                        incomeReq.setRebateTerms(rebateTerms);
                    }
                }
                loanOrderFeignClientProxy.orderRefundIncome(incomeReq);
            }
            return;
        }

        if (FAIL_SET.contains(status)) {
            //补偿退款工单失败日志收集，钉钉告警
            LogMonitorUtils.logMonitor(AoLogMonitorEnum.COMPENSATION_REFUND_RE_FAIL);
            rollbackCompensation(refund, payment.getOrderNo());
        }
    }

    /**
     * 更新对应挂账流水的退款金额，溢缴款金额；
     * 插入销账流水（销账ID、销账日期、销账金额）
     * 更新挂账状态：系统销账，如果更新后溢缴款金额=0
     * @param refund
     */
    private void refundFinishedStatus(Refund refund) {
        //全部订单均退款终态则更新工单状态为Finished
        List<RefundPayment> refundPayment = getRefundPayment(refund.getRefundNo());
        List<Boolean> finalStatusList = refundPayment.stream().map(it -> PayTradeHandleStatus.isFinalStatus(PayTradeHandleStatus.valueOf(it.getStatus()))).collect(Collectors.toList());
        if (!finalStatusList.contains(Boolean.FALSE)){
            boolean allFail = refundPayment.stream().allMatch(it -> PayTradeHandleStatus.FAILURE.equals(PayTradeHandleStatus.valueOf(it.getStatus())));
            if(allFail) {
                updateRefundStatus(refund, WorkOrderStatusEnum.FAIL.name());
            } else {
                updateRefundFinishedStatus(refund);
            }
        }
    }

    /**
     * 分期列表--拆分金额到每期
     *   根据订单的分期计划和本次支付的退款金额,计算每期应退金额。
     *     退款金额按分期顺序分配,优先退第一期,第一期退完退第二期,以此类推。
     *     如果某期的可退金额为0或null,则跳过该期。
     * @param planInfoList 订单的分期计划列表,包含每期的可退金额(leftRebateAmt)
     * @param payment 退款支付对象,使用 payment.getAmount() 作为本次支付的退款金额
     * @return 每期的退款金额列表,按分期顺序排列。如果分期列表为空或无可退金额,返回空列表
     */
    public List<RefundIncomeReq.RebateTerm> rebateTerms(List<OrdersInfo.PlanInfo> planInfoList, RefundPayment payment){
        List<RefundIncomeReq.RebateTerm> collect = new ArrayList<>();
        // 退款金额
        Integer amount = payment.getAmount();
        for (OrdersInfo.PlanInfo planInfo: planInfoList) {
            // 可退金额
            Integer leftRebateAmt = planInfo.getLeftRebateAmt();
            if(leftRebateAmt == null || leftRebateAmt <= 0){
                continue;
            }
            RefundIncomeReq.RebateTerm rebateTerm = new RefundIncomeReq.RebateTerm();
            rebateTerm.setTermId(planInfo.getStagePlanNo());
            if(amount.equals(leftRebateAmt)){
                rebateTerm.setRebateAmt(amount);
                collect.add(rebateTerm);
                break;
            }
            if(amount < leftRebateAmt){
                rebateTerm.setRebateAmt(amount);
                collect.add(rebateTerm);
                break;
            }
            rebateTerm.setRebateAmt(leftRebateAmt);
            collect.add(rebateTerm);
            amount -= leftRebateAmt;
        }
        return collect;
    }


    private RefundCompensationOrderLog updateRefundable(Refund refund, String orderNo){
        RefundCompensationOrderLog orderLog = getRefundCompensationOrderLog(refund.getRefundNo(), orderNo);
        RefundCompensationOrder record = new RefundCompensationOrder();
        record.setRefundable(Boolean.TRUE.toString());

        RefundCompensationOrderExample example = new RefundCompensationOrderExample();
        example.createCriteria().andRefundableEqualTo(Boolean.FALSE.toString())
                .andOrderNoEqualTo(orderLog.getOrderNo());
        int row = compensationOrderMapper.updateByExampleSelective(record, example);
        Checker.checkArgument(row == 1,"更新退款状态失败");
        return orderLog;
    }

    private void handSingleRefund(Refund refund, RefundPayment payment, PayTradeHandleStatus status, ChargeSubTypeEnum chargeSubTypeEnum) {
        if (PROCESSING_SET.contains(status)) {
            log.info("退款处理中，不再更新「{}」", JSON.toJSONString(payment));
            return;
        }

        //退款工单,终态更新
        refundFinishedStatus(refund);

        if (SUCCESS_SET.contains(status)) {
            //单笔只有一笔支付
            List<RefundVoucherReq> voucherReqs = getRefundVoucherReq(refund.getRefundNo(), payment.getBankSerial());
            List<OverFlowPayment> payments = selectFlowPayment(voucherReqs);
            Map<String, RefundVoucherReq> map = voucherReqs.stream().collect(Collectors.toMap(RefundVoucherReq::getBankSerial, Function.identity()));
            payments.forEach(it -> {
                RefundVoucherReq voucherReq = map.get(it.getBankSerial());
                OverFlowPayment record = new OverFlowPayment();
                record.setId(it.getId());
                record.setRefundAmount(AmountUtil.null2ZeroAdd(it.getRefundAmount(), voucherReq.getOverFlowAmount()));
                record.setOverFlowAmount(AmountUtil.null2ZeroSub(it.getOverFlowAmount(), voucherReq.getOverFlowAmount()));
                if (record.getOverFlowAmount() == 0) {
                    record.setStatus(ChargeOffStatusEnum.SYSTEM_CHARGE_OFF.name());
                } else {
                    record.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
                    log.warn("part refund!{}", refund.getRefundNo());
                }
                record.setChargeOffDate(new Date());
                record.setChargeOffId(ChargeOffStatusEnum.SYSTEM_REFUND.name());
                record.setWorkNo(refund.getRefundNo());
                overFlowPaymentMapper.updateByPrimaryKeySelective(record);
                OverFlowPayment newOverFlowPayment = mergeOverFlowPayment(it, record);
                chargeTransManger.buildChargeTransLog(newOverFlowPayment, ChargeTypeEnum.CHARGE_OFF.name(), chargeSubTypeEnum.name(), BooleanUtils.toInteger(newOverFlowPayment.getReincomeFlag()), voucherReq.getOverFlowAmount());
                insertChargeOffTransLogRecord(refund, it, voucherReq, record, payment.getPaymentOrderNo());
            });
            List<String> uidList = payments.stream().map(OverFlowPayment::getRepayUid).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
            postLoanService.deletePostLoanQueryCache(uidList);
            //暂时放在事物内部 保证本地状态和调用台账一起成功 否则需要通过job重试发送台账
            //目前由支付结果查询job保证重试
            for (OverFlowPayment overFlowPayment : payments) {
                invokeStandingBook(refund, payment, overFlowPayment);
            }
            return;
        }
        /***
         * 释放挂账流水状态：从挂账处理中的状态调整为挂账成功
         * ***/
        if (FAIL_SET.contains(status)) {
            List<RefundVoucherReq> voucherReqs = getRefundVoucherReq(refund.getRefundNo(), payment.getBankSerial());
            updateStatus(voucherReqs, ChargeUpStatusEnum.REFUND_DOING, ChargeUpStatusEnum.CHARGING_UP, false);
            return;
        }
    }

    private OverFlowPayment mergeOverFlowPayment(OverFlowPayment preOverFlowPayment, OverFlowPayment postOverFlowPayment){
        OverFlowPayment newOverFlowPayment = new OverFlowPayment();
        BeanCopyUtil.copy(preOverFlowPayment,newOverFlowPayment );

        if(postOverFlowPayment.getRefundAmount() != null){
            newOverFlowPayment.setRefundAmount(postOverFlowPayment.getRefundAmount());
        }
        if(postOverFlowPayment.getOverFlowAmount() != null){
            newOverFlowPayment.setOverFlowAmount(postOverFlowPayment.getOverFlowAmount());
        }
        if(postOverFlowPayment.getStatus() != null){
            newOverFlowPayment.setStatus(postOverFlowPayment.getStatus());
        }
        if(postOverFlowPayment.getChargeOffDate() != null){
            newOverFlowPayment.setChargeOffDate(postOverFlowPayment.getChargeOffDate());
        }
        if(postOverFlowPayment.getChargeOffId() != null){
            newOverFlowPayment.setChargeOffId(postOverFlowPayment.getChargeOffId());
        }

        if(postOverFlowPayment.getWorkNo() != null){
            newOverFlowPayment.setWorkNo(postOverFlowPayment.getWorkNo());
        }

        return newOverFlowPayment;


    }

    private void updateRefundFinishedStatus(Refund refund) {
        Refund newRecord = new Refund();
        newRecord.setId(refund.getId());
        newRecord.setStatus(WorkOrderStatusEnum.FINISHED.name());
        refundMapper.updateByPrimaryKeySelective(newRecord);
    }

    private void updateRefundStatus(Refund refund, String status) {
        Refund newRecord = new Refund();
        newRecord.setId(refund.getId());
        newRecord.setStatus(status);
        refundMapper.updateByPrimaryKeySelective(newRecord);
    }

    private void insertChargeOffTransLogRecord(Refund refund, OverFlowPayment it, RefundVoucherReq voucherReq, OverFlowPayment record, String paymentOrderNo) {
        overFlowPaymentMapper.updateByPrimaryKeySelective(record);
        ChargeOffTransLogBo chargeOffTransLogBo = new ChargeOffTransLogBo();
        chargeOffTransLogBo.setTransSerial(excelUtil.getUuid());
        chargeOffTransLogBo.setBankSerial(it.getBankSerial());
        chargeOffTransLogBo.setStatus(ChargeOffStatusEnum.CHARGE_OFF_SUCCESS.name());
        chargeOffTransLogBo.setChargeOffType(ChargeOffTypeEnum.SYSTEM_REFUND.name());
        //目前该字段存放操作人
        chargeOffTransLogBo.setChargeOffId("system");
        chargeOffTransLogBo.setAmount(voucherReq.getOverFlowAmount());
        chargeOffTransLogBo.setChargeOffDate(new Date());
        chargeOffTransLogBo.setWorkNo(refund.getRefundNo());
        chargeOffTransLogBo.setBizSerial(paymentOrderNo);
        chargeOffTransLogService.insertRecord(chargeOffTransLogBo);
    }

    public int savePaymentResult(RefundPayment payment, PayTradeHandleStatus beforeStatus) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundPaymentNoEqualTo(payment.getRefundPaymentNo());
        if (beforeStatus != null) {
            criteria.andStatusEqualTo(beforeStatus.name());
        }

        RefundPayment record = new RefundPayment();
        record.setStatus(payment.getStatus());
        record.setMessage(payment.getMessage());
        record.setPaymentTime(payment.getPaymentTime());
        record.setPaymentCoreOrderNo(payment.getPaymentCoreOrderNo());
        record.setPaymentOrderNo(payment.getPaymentOrderNo());
        return paymentMapper.updateByExampleSelective(record, example);
    }

    public void storePaymentChannel(RefundPayment payment) {
        if (StringUtils.isBlank(payment.getChannelNo())) {
            return;
        }
        RefundPayment record = new RefundPayment();
        record.setId(payment.getId());
        record.setChannelNo(payment.getChannelNo());
        record.setPaymentChannel(payment.getPaymentChannel());
        paymentMapper.updateByPrimaryKeySelective(record);
    }

    public List<RefundPayment> limitRefundPayment(Long minId, List<PayTradeHandleStatus> statuses, int pageSize) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        if (minId != null) {
            criteria.andIdGreaterThan(minId);
        }
        criteria.andStatusIn(statuses.stream().map(it -> it.name()).collect(Collectors.toList()));
        example.setOrderByClause("id ASC");
        PageHelper.startPage(1, pageSize, false);
        return paymentMapper.selectByExampleWithBLOBs(example);
    }

    public List<RefundPayment> limitPaymentChannelNull(Long minId,  int pageSize) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        if (minId != null) {
            criteria.andIdGreaterThan(minId);
        }
        criteria.andStatusEqualTo(PayTradeHandleStatus.SUCCESS.name());
        criteria.andChannelNoEqualTo(Constants.EMPTY);
        example.setOrderByClause("id ASC");
        PageHelper.startPage(1, pageSize, false);
        return paymentMapper.selectByExampleWithBLOBs(example);
    }

    public List<RefundPayment> getRefundPayment(String refundNo) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundNoEqualTo(refundNo);
        return paymentMapper.selectByExampleWithBLOBs(example);
    }

    public RefundPayment getRefundPaymentByNo(String refundPaymentNo) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundPaymentNoEqualTo(refundPaymentNo);
        List<RefundPayment> payments = paymentMapper.selectByExampleWithBLOBs(example);
        if(CollectionUtils.isEmpty(payments)) {
            return null;
        }
        return payments.get(0);
    }

    public List<RefundPayment> getRefundPaymentByNo(List<String> refundPaymentNos) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundPaymentNoIn(refundPaymentNos);
        List<RefundPayment> payments = paymentMapper.selectByExampleWithBLOBs(example);
        if(CollectionUtils.isEmpty(payments)) {
            return new ArrayList<>();
        }
        return payments;
    }

    public List<RefundPayment> getRefundPayment(String refundNo, String orderNo) {
        RefundPaymentExample example = new RefundPaymentExample();
        RefundPaymentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundNoEqualTo(refundNo).andOrderNoEqualTo(orderNo);
        return paymentMapper.selectByExampleWithBLOBs(example);
    }

    public List<RefundChargeUpVoucher> getRefundVoucher(String refundNo, String bankSerial) {
        RefundChargeUpVoucherExample example = new RefundChargeUpVoucherExample();
        RefundChargeUpVoucherExample.Criteria criteria = example.createCriteria();
        criteria.andRefundNoEqualTo(refundNo);
        if (StringUtils.isNotBlank(bankSerial)){
            criteria.andBankSerialEqualTo(bankSerial);
        }
        return refundVoucherMapper.selectByExample(example);
    }

    public List<RefundAttachment> getRefundAttachment(String refundNo) {
        RefundAttachmentExample example = new RefundAttachmentExample();
        RefundAttachmentExample.Criteria criteria = example.createCriteria();
        criteria.andRefundNoEqualTo(refundNo);
        return attachmentMapper.selectByExample(example);
    }



    private List<OverFlowPayment> selectFlowPayment(List<RefundVoucherReq> voucherReqs) {
        OverFlowPaymentExample example = new OverFlowPaymentExample();
        example.createCriteria().andBankSerialIn(voucherReqs.stream()
                .map(RefundVoucherReq::getBankSerial).collect(Collectors.toList()));
        return overFlowPaymentMapper.selectByExample(example);
    }

    private void checkInput(List<RefundVoucherReq> voucherReqs, List<RefundAccountReq> accountReqs, ChargeUpStatusEnum statusEnum) {
        StringBuilder builder = new StringBuilder();
        for(RefundVoucherReq it : voucherReqs){
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            OverFlowPaymentExample.Criteria criteria = example.createCriteria();
            criteria.andBankSerialEqualTo(it.getBankSerial());
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
            if(CollectionUtils.isEmpty(overFlowPayments)){
                builder.append(String.format("挂帐订单不存在，请重新提交，包含序号%d。 ", it.getSeq()));
                continue;
            }
            OverFlowPayment overFlowPayment = overFlowPayments.get(0);
            if(!overFlowPayment.getStatus().equals(statusEnum.name())){
                builder.append(String.format("挂账状态不符合，请重新提交，包含序号%d。 ", it.getSeq()));
                continue;
            }
            if(!overFlowPayment.getOverFlowAmount().equals(it.getOverFlowAmount())){
                builder.append(String.format("溢缴款金额已变化，请重新提交，包含序号%d。 ", it.getSeq()));
                continue;
            }
        }
        String error = builder.toString();
        Checker.checkArgument(StringUtils.isBlank(error), error);
        int dbAmt = voucherReqs.stream().mapToInt(RefundVoucherReq::getOverFlowAmount).sum();
        int inputAmt = accountReqs.stream().mapToInt(RefundAccountReq::getAmount).sum();
        Checker.checkArgument(inputAmt == dbAmt, String.format("溢缴款金额和退款金额不一致"));
    }

    private void updateStatus(List<RefundVoucherReq> voucherReqs, ChargeUpStatusEnum beforeStatus, ChargeUpStatusEnum status, boolean checkAmount) {
        voucherReqs.forEach(it -> {
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            OverFlowPaymentExample.Criteria criteria = example.createCriteria();
            criteria.andBankSerialEqualTo(it.getBankSerial());
            criteria.andStatusEqualTo(beforeStatus.name());
            if (checkAmount) {
                criteria.andOverFlowAmountEqualTo(it.getOverFlowAmount());
            }
            OverFlowPayment record = new OverFlowPayment();
            record.setStatus(status.name());
            int rows = overFlowPaymentMapper.updateByExampleSelective(record, example);
            Checker.checkArgument(rows > 0, String.format("挂账状态不符合，溢缴款金额已变化，请重新提交。包含序号：%d", it.getSeq()));
        });
    }

    private PayTradeHandleStatus convertPaymentStatus(String status) {
        return StringUtils.isBlank(status) ? null : PayTradeHandleStatus.valueOf(status);
    }

    public void expiredRefundWorkOrder(Refund refund, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        updateFailRefundRecord(refund, operator, rejectReason, workOrderStatusEnum);
    }

    public void rejectedRefundWorkOrder(Refund refund, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        updateFailRefundRecord(refund, operator, rejectReason, workOrderStatusEnum);

    }

    public void successRefundWorkOrder(String refundNo, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        updateRefundRecord(refundNo, operator, rejectReason, workOrderStatusEnum);

    }

    public void updateRefundWithWorkOrderNo(String refundNo, String auditNo) {
        Refund refund = new Refund();
        refund.setAuditNo(auditNo);
        RefundExample example = new RefundExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        refundMapper.updateByExampleSelective(refund, example);
    }

    public List<RefundAttachment> getRefundAttachmentWithAttachmentNos(List<String> attachmentNos) {
        RefundAttachmentExample example = new RefundAttachmentExample();
        example.createCriteria().andAttachmentNoIn(attachmentNos);
       return attachmentMapper.selectByExample(example);
    }

    public RefundCompensationBo getRefundCompensation(String refundNo, String orderNo){
        RefundCompensationOrderLog orderLog = getRefundCompensationOrderLog(refundNo, orderNo);
        RefundCompensationOrder order = null;
        if(orderLog != null){
            order = getRefundCompensationOrder(orderLog.getOrderNo());
        }
        RefundCompensationBo compensationBo = new RefundCompensationBo();
        compensationBo.setCompensationOrder(order);
        compensationBo.setCompensationOrderLog(orderLog);
        return compensationBo;
    }

    public RefundCompensationOrderLog getRefundCompensationOrderLog(String refundNo){
        RefundCompensationOrderLogExample example = new RefundCompensationOrderLogExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        List<RefundCompensationOrderLog> orderLogs = compensationOrderLogMapper.selectByExample(example);
        return CollectionUtils.isEmpty(orderLogs) ? null : orderLogs.get(0);
    }

    public RefundCompensationOrderLog getRefundCompensationOrderLog(String refundNo, String orderNo){
        RefundCompensationOrderLogExample example = new RefundCompensationOrderLogExample();
        example.createCriteria().andRefundNoEqualTo(refundNo).andOrderNoEqualTo(orderNo);
        List<RefundCompensationOrderLog> orderLogs = compensationOrderLogMapper.selectByExample(example);
        return CollectionUtils.isEmpty(orderLogs) ? null : orderLogs.get(0);
    }

    public List<RefundCompensationOrderLog> getRefundCompensationOrderLogs(String refundNo){
        RefundCompensationOrderLogExample example = new RefundCompensationOrderLogExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        List<RefundCompensationOrderLog> orderLogs = compensationOrderLogMapper.selectByExample(example);
        return CollectionUtils.isEmpty(orderLogs) ? null : orderLogs;
    }

    public RefundCompensationOrder getRefundCompensationOrder(String orderNo){
        RefundCompensationOrderExample orderExample = new RefundCompensationOrderExample();
        orderExample.createCriteria().andOrderNoEqualTo(orderNo);
        List<RefundCompensationOrder> orders = compensationOrderMapper.selectByExample(orderExample);
        return CollectionUtils.isEmpty(orders) ? null : orders.get(0);
    }

    /**
     * 从资金组接口获取assetid
     * @param orderNo
     * @param bank
     * @return
     */
    public String bankGatewayGetStageOrder(String uid, String orderNo, String bank){
        log.info("bankGatewayGetStageOrder(), uid = {}, orderNo = {}, bank ={}", uid, orderNo, bank);
        if(StringUtils.isAnyBlank(uid, orderNo, bank)){
            log.info("uid or orderNo or bank is null");
            return null;
        }
        GetStageOrderReq req = new GetStageOrderReq();
        req.setBank(bank);
        req.setOrderNo(orderNo);
        req.setUid(uid);
        String assetId = "";
        try {
            BankStageOrderBo stageOrder = bankGatewayProxyService.getStageOrder(req);
            if(Objects.isNull(stageOrder)){
                assetId = mappingAssetId(orderNo);
                return assetId;
            }
            assetId = stageOrder.getAssetId();
        }catch (Exception ex){
            log.warn("getStageOrder ex:{}", ex.getMessage());
            assetId = mappingAssetId(orderNo);
        }
        return assetId;
    }

    /**
     * 根据订单号映射资金包
     * @param orderNo
     * @return
     */
    private String mappingAssetId(String orderNo){
        Map<String, String> assetIdMapping = configs.getRefundOrderNoAssetIdMapping();
        if (MapUtils.isNotEmpty(assetIdMapping)){
            for (Map.Entry<String, String> entry : assetIdMapping.entrySet()) {
                if (orderNo.equals(entry.getKey())){
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    /**
     * 根据状态、更新时间查询支付信息
     * @param payTradeHandleStatuses 状态
     * @param updateAt  更新时间
     * @return
     */
    public List<RefundPaymentBo> queryRefundPaymentByStatusAndUpdateAt(List<PayTradeHandleStatus> payTradeHandleStatuses, Date updateAt) {
        RefundPaymentExample example = new RefundPaymentExample();
        example.createCriteria()
                .andStatusIn(payTradeHandleStatuses.stream().map(it -> it.name()).collect(Collectors.toList()))
                .andUpdatedAtGreaterThan(updateAt)
                .andOrderNoIsNotNull();
        List<RefundPayment> refundPayments = refundPaymentMapper.selectByExampleWithBLOBs(example);
        if(CollectionUtils.isEmpty(refundPayments)){
            return new ArrayList<>();
        }
        return BeanCopyMapping.INSTANCE.convertRefundPaymentBoList(refundPayments);


    }
}
