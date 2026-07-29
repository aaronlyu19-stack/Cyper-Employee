package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.bo.RefundLoanRepaidBo;
import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.bo.RefundUploadFileBo;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.RefundConfigBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.msg.OrderUnarchiveMsg;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.refund.RefundUploadResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.converter.RefundConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.excel.ExcelService;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.accountingoperation.service.refund.RefundCompensationOrderRepository;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.reconciliation.common.bo.AuditOrExeStatus;
import cn.caijiajia.reconciliation.common.req.repair.SubProcessResultReq;
import cn.caijiajia.reconciliation.feignclient.ReconciliationFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.req.QueryRefundBillReq;
import cn.caijiajia.repayengine.common.resp.QueryRefundBillResp;
import cn.caijiajia.riskaccountengine.common.constant.BlockCodeEnum;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Service
@Slf4j
public class RefundService {
    @Autowired
    private RefundPayService refundPayService;
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private RefundConverter refundConverter;
    @Autowired
    private RefundPayService payService;
    @Autowired
    private Configs configs;
    @Autowired
    @Setter
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    @Setter
    private RepayFeignClient repayFeignClient;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    @Setter
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private ReconciliationFeignClient reconciliationFeignClient;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private ExcelService excelService;

    @Autowired
    private RefundCompensationOrderRepository refundCompensationOrderRepository;

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Autowired
    private CardCommonService cardCommonService;
    @Autowired
    private RefundBankEnterprisesService refundBankEnterprisesService;
    @Autowired
    private AccountBillWorkShopService workShopService;


    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Value("${autoRefund.system.bpm.r_u}")
    private String bpmRu;

    public Refund submitRefund(RefundChargeUpSubmitReq submitReq) {
        //补偿退款发单校验
        if (RefundType.COMPENSATION_REFUND.equals(submitReq.getRefundType())){
            validateCompensationRefund(submitReq.getRefundSecondReason(), submitReq.getAccountReqs());
        }

        String submitBy = workOrderCommonService.getCorrectName(ParameterThreadLocal.getName());
        submitReq.setSubmitBy(submitBy);
        //转换参数
        Refund refund = refundConverter.convert(submitReq);
        //保存业务数据
        List<RefundCompensationBo> compensationBos = null;
        if (submitReq.getRefundType() == RefundType.COMPENSATION_REFUND){
            List<String> orderNos = submitReq.getAccountReqs().stream().map(RefundAccountReq::getOrderNo).collect(Collectors.toList());
            compensationBos = getRefundCompensation(orderNos);
        }

        refundRepository.storeSubmit(refund, submitReq, compensationBos);
        //提交bpm请求
        String auditNo = submitBpm(refund, submitBy, submitReq, compensationBos);
        refund.setAuditNo(auditNo);
        return refund;
    }

    /**
     * bpm提交
     * @param refund
     * @param submitBy
     * @param submitReq
     * @param compensationBos
     * @return
     */
    public String submitBpm(Refund refund, String submitBy, RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos) {
        try {
            ProcessInstanceResp processInstanceResp = flowplusRpcService.startRefundWorkOrder(submitReq, refund, compensationBos, false);
            if (Objects.isNull(processInstanceResp.getOrderNo())) {
                throw new CjjClientException(12001, "请联系BPM人员，询问【为什么退款工单没有任务号】");
            }
            refundRepository.updateRefundWithWorkOrderNo(refund.getRefundNo(), processInstanceResp.getOrderNo());
            return processInstanceResp.getOrderNo();
        } catch (Exception e) {
            refundRepository.updateFailRefundRecord(refund, submitBy, "发单失败", WorkOrderStatusEnum.EXCEPTION);
            throw new CjjClientException(12001, "退款工单发起失败，请稍后重试", e);
        }
    }

    /**
     * bpm提交
     * @param refund
     * @param submitBy
     * @param submitReq
     * @param compensationBos
     * @return
     */
    public String submitBpmBySystem(Refund refund, String submitBy, RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos) {
        try {
            ParameterThreadLocal.setUid(bpmRu);
            ParameterThreadLocal.setEnterprise(Constants.SHUHE_ENTERPRISE);
            ProcessInstanceResp processInstanceResp = flowplusRpcService.startRefundWorkOrderV2(submitReq, refund, compensationBos, true);
            if (Objects.isNull(processInstanceResp.getOrderNo())) {
                throw new CjjClientException(12001, "请联系BPM人员，询问【为什么退款工单没有任务号】");
            }
            refundRepository.updateRefundWithWorkOrderNo(refund.getRefundNo(), processInstanceResp.getOrderNo());
            return processInstanceResp.getOrderNo();
        } catch (Exception e) {
            refundRepository.updateFailRefundRecord(refund, submitBy, "发单失败", WorkOrderStatusEnum.EXCEPTION);
            throw new CjjClientException(12001, "退款工单发起失败，请稍后重试", e);
        }
    }

    private void validateCompensationRefund(RefundChargeUpSecondReasonType refundSecondReason, List<RefundAccountReq> accountReqs){

        //校验是否存在“复核结果”字段为不一致的收款信息
        Optional<RefundAccountReq> optional = accountReqs.stream().filter(it->Boolean.FALSE.equals(it.getCheckResult())).findFirst();
        Checker.checkAndThrowException(optional.isPresent(), "退款金额有差异，无法提交");

        List<String> orderNos = accountReqs.stream().map(RefundAccountReq::getOrderNo).collect(Collectors.toList());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientProxy.findByBillsV2(orderNos, RangeType.T);
        List<RefundStatus> refundStatusList = Arrays.asList(RefundStatus.INIT, RefundStatus.PRE_REFUND, RefundStatus.REFUNDING);

        //校验退款状态为“INIT-待退款 PRE_REFUND-锁定 REFUNDING-退款处理中”
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : respFeignV2.getLoanList()) {
            RefundStatus refundStatus = reRefundStatus(loanInfoNewItemFeignV2);
            Checker.checkAndThrowException(refundStatusList.contains(refundStatus), "系统正在处理退款，不能重复提交");
        }

        //校验该客户的管制码是否为“Z标被诈骗客户”
        if (RefundChargeUpSecondReasonType.REFUND_COMPENSATION_Z_FRAUD.equals(refundSecondReason)){
            List<String> uids = respFeignV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getUid).collect(Collectors.toList());
            for (String uid : uids) {
                List<BlockCodeQueryResp> queryResps = blockCodeFeignClient.listBlockCodes(uid, null, false);
                if (CollectionUtils.isNotEmpty(queryResps)){
                    for (BlockCodeQueryResp queryResp : queryResps) {
                        Checker.checkArgument(BlockCodeEnum.Z.equals(queryResp.getBlockCode()), "该客户不是Z标被诈骗客户，无法提交");
                    }
                }
            }
        }

    }

    public void singleSubmitRefund(List<SdRefundChargeUpSubmitReq> sdSubmitReqs, String workOrderNo, int stepSeq){

        for (SdRefundChargeUpSubmitReq it : sdSubmitReqs) {
            OverFlowPaymentExample example = new OverFlowPaymentExample();
            OverFlowPaymentExample.Criteria criteria = example.createCriteria();
            criteria.andBankSerialEqualTo(it.getBizSerial());
            List<OverFlowPayment> overFlowPayments = overFlowPaymentMapper.selectByExample(example);
            Checker.checkArgument(CollectionUtils.isNotEmpty(overFlowPayments), "未查询到相关挂帐记录");
            OverFlowPayment overFlowPayment = overFlowPayments.get(0);
            it.setUid(overFlowPayment.getUid());
            it.setCardId(overFlowPayment.getPaymentAccount());
        }

        //根据uid分类
        Map<String, List<SdRefundChargeUpSubmitReq>> listMap = sdSubmitReqs.stream()
                .collect(Collectors.groupingBy(SdRefundChargeUpSubmitReq::getUid));

        listMap.forEach((s, sdRefundChargeUpSubmitReqs) -> {
            RefundChargeUpSubmitReq submitReq = new RefundChargeUpSubmitReq();
            String submitBy = sdRefundChargeUpSubmitReqs.get(0).getOperator();
            List<String> bankserials = sdRefundChargeUpSubmitReqs.stream().map(SdRefundChargeUpSubmitReq::getBizSerial).collect(Collectors.toList());
            List<OverFlowPayment> overFlowPayments = overFlowPaymentService.getOverFlowPayment(bankserials);
            Checker.checkArgument(CollectionUtils.isNotEmpty(overFlowPayments) && bankserials.size() == overFlowPayments.size(), "存在未挂帐订单");

            List<String> cardList = overFlowPayments.stream().map(OverFlowPayment::getPaymentAccount).distinct().collect(Collectors.toList());
            Checker.checkArgument((cardList.size() == 1),"个人订单银行卡号不一致");

            List<RefundVoucherReq> voucherReqs = overFlowPayments.stream().map(flow->{
                RefundVoucherReq req = new RefundVoucherReq();
                req.setSeq(flow.getId());
                req.setBankSerial(flow.getBankSerial());
                req.setOverFlowAmount(flow.getOverFlowAmount());
                return req;
            }).collect(Collectors.toList());

            RefundAccountReq accountReq = new RefundAccountReq();
            accountReq.setPayeeName(overFlowPayments.get(0).getPaymentName());
            accountReq.setPayeeAccount(overFlowPayments.get(0).getPaymentAccount());
            accountReq.setBank(overFlowPayments.get(0).getAccountBank());
            accountReq.setAmount(sdRefundChargeUpSubmitReqs.stream()
                    .mapToInt(SdRefundChargeUpSubmitReq::getAmount).sum());

            submitReq.setVoucherReqs(voucherReqs);
            submitReq.setAccountReqs(Collections.singletonList(accountReq));
            submitReq.setSubmitBy(submitBy);
            submitReq.setRefundType(RefundType.SINGLE_REFUND);
            submitReq.setRefundFirstReason(RefundChargeUpFirstReasonType.REFUND_ABNORMAL_INCREMENT);
            submitReq.setRefundSecondReason(RefundChargeUpSecondReasonType.REFUND_ABNORMAL_ONLINE_INCREMENT);
            Refund refund = refundConverter.convert(submitReq);
            refund.setStatus(WorkOrderStatusEnum.SUCCESS.name());
            refund.setRefundNo(String.format("%s_%d", workOrderNo, stepSeq));

            try{
                //保存数据
                refundRepository.storeSubmit(refund, submitReq, null);
                startPay(refund,ChargeSubTypeEnum.MAGIC_LAMP_CHARG_OFF, null);
            }catch (Exception ex){
                log.warn("神灯退款异常", ex);
                throw new CjjClientException(12001, ex.getMessage(), ex);
            }
        });
    }


    public void syncPaymentResult() {
        RefundConfigBo config = configs.getRefundConfig();
        int loop = config.getSyncPaymentLoopCount();
        int pageSize = config.getSyncPaymentPageSize();
        Long id = null;
        for (int i = 0; i < loop; i++) {
            List<RefundPayment> payments = refundRepository.limitRefundPayment(id, Lists.newArrayList(PayTradeHandleStatus.PROCESSING), pageSize);
            log.info("syncPaymentResult result {}", CollectionUtils.size(payments));
            if (CollectionUtils.isEmpty(payments)) {
                break;
            }
            payments.forEach(this::queryFundPayment);
            id = payments.get(payments.size() - 1).getId();
        }

    }

    public void syncChannelNo() {
        RefundConfigBo config = configs.getRefundConfig();
        int loop = config.getSyncPaymentLoopCount();
        int pageSize = config.getSyncChannelPageSize();
        Long id = null;
        for (int i = 0; i < loop; i++) {
            List<RefundPayment> payments = refundRepository.limitPaymentChannelNull(id, pageSize);
            log.info("syncChannelNo result {}", CollectionUtils.size(payments));
            if (CollectionUtils.isEmpty(payments)) {
                break;
            }
            payments.forEach(it -> {
                refundPayService.queryChannleInfo(it);
                //业务方需要数据库存储方便对账
                refundRepository.storePaymentChannel(it);
            });
            id = payments.get(payments.size() - 1).getId();
        }

    }

    public void queryFundPayment(RefundPayment payment) {
        try {
            RefundPaymentBo refundPaymentBo = refundPayService.queryResult(payment);
            RefundPayment refundPayment = new RefundPayment();
            BeanCopyUtil.copy(refundPaymentBo, refundPayment);
            log.info("refundPayment: {}", JSON.toJSONString(refundPaymentBo));
            Refund refund = refundRepository.getRefund(payment.getRefundNo());
            if(RefundChargeUpFirstReasonType.REFUND_ABNORMAL_INCREMENT.name().equals(refund.getRefundFirstReason())
                    && RefundChargeUpSecondReasonType.REFUND_ABNORMAL_ONLINE_INCREMENT.name().equals(refund.getRefundSecondReason())){
                refundRepository.handleRefundPayment(refundRepository.getRefund(payment.getRefundNo()), refundPayment, null, ChargeSubTypeEnum.MAGIC_LAMP_CHARG_OFF);

                PayTradeHandleStatus status = StringUtils.isBlank(refundPayment.getStatus()) ? null : PayTradeHandleStatus.valueOf(refundPayment.getStatus());
                if(status == PayTradeHandleStatus.SUCCESS || status == PayTradeHandleStatus.PART_SUCCESS){
                    String workOrderNo = payment.getRefundNo().substring(0,payment.getRefundNo().indexOf("_"));
                    String stepSeq = payment.getRefundNo().substring(payment.getRefundNo().indexOf("_") + 1);
                    SubProcessResultReq resultReq = SubProcessResultReq.builder().workOrderNo(workOrderNo).stepSeq(Integer.valueOf(stepSeq)).executed(Boolean.TRUE)
                            .status(AuditOrExeStatus.SUCCESS).build();
                    reconciliationFeignClient.callBackReconSubProcessResult(resultReq);
                }
            }else {
                refundRepository.handleRefundPayment(refundRepository.getRefund(payment.getRefundNo()), refundPayment, refundPaymentBo.getCode(), ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK);
            }

        } catch (Exception ex) {
            log.warn("handleRefundPayment error! refundNo:{}", payment.getRefundNo());
            log.warn("handleRefundPayment error! ", ex);
        }
    }

    private void handInitPayment(RefundPayment oldPayment){
        try {
            Refund refund = refundRepository.getRefund(oldPayment.getRefundNo());
            if(WorkOrderStatusEnum.SUCCESS.name().equals(refund.getStatus())){
                RefundPaymentBo paymentBo = payService.pay(oldPayment, refund);
                RefundPayment payment = new RefundPayment();
                BeanCopyUtil.copy(paymentBo, payment);
                refundRepository.handleRefundPayment(refund, payment, paymentBo.getCode(), null);
            }
        }catch (Exception ex){
            log.error("handInitPayment error:{}",ex.getMessage());
        }
    }

    public void onReceiveFlowplusMessage(FlowplusWorkOrderMsg message, ChargeSubTypeEnum chargeSubTypeEnum) {
        Refund refund = null;
        String workOrderNo = message.getWorkOrderNo();
        String refundNo = workOrderNo;
        if (StringUtils.isNotBlank(refundNo)) {
            refund = refundRepository.getRefund(refundNo);
        } else if (StringUtils.isNotBlank(message.getOrderNo())) {
            workOrderNo = message.getOrderNo();
            refund = refundRepository.getRefundByWorkOrderNo(message.getOrderNo());
        }
        if (Objects.isNull(refund)) {
            log.warn("工单号【{}】不存在，请核对", workOrderNo);
            return;
        }
        if (!Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(refund.getStatus())) {
            log.warn("工单号【{}】已经被处理，请核对", workOrderNo);
            return;
        }
        try {
            distributedLock.lock(Constants.REFUND_LOCK_PRE + workOrderNo);
            WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(message.getStatus());
            switch (workOrderStatusEnum) {
                case APPROVING:
                    log.info("退款工单[{}]审核中，审核人[{}]", workOrderNo, message.getOperator());
                    break;
                case EXPIRED:
                    refundRepository.expiredRefundWorkOrder(refund, message.getOperator(), "过期工单", workOrderStatusEnum);
                    log.info("退款工单[{}]审核已过期", workOrderNo);
                    break;
                case REJECTED:
                    refundRepository.rejectedRefundWorkOrder(refund, message.getOperator(), message.getReason(), workOrderStatusEnum);
                    log.info("退款工单[{}]被踢退，审核人[{}]，踢退原因[{}]", workOrderNo, message.getOperator(), message.getRejectReason());
                    break;
                case SUCCESS:
                    refundRepository.successRefundWorkOrder(refund.getRefundNo(), message.getOperator(), null, workOrderStatusEnum);
                    // 工单重校验
                    reCheck(refund, message);
                    // 退款处理
                    startPay(refund, chargeSubTypeEnum, message.getStartUid());
                    break;
                default:
                    log.error("退款工单[{}]状态非法", workOrderNo);
                    break;
            }
        } catch (Exception ex) {
            log.warn("Handle refund message error", ex);
        } finally {
            distributedLock.unlock(Constants.REFUND_LOCK_PRE + workOrderNo);
        }
    }

    public RefundChargeUpResp getRefundResp(RefundChargeUpQueryReq queryReq) {
        Refund refund = refundRepository.getRefund(queryReq.getRefundNo());
        Checker.checkArgument(refund != null, queryReq.getRefundNo() + "不存在");
        RefundChargeUpResp resp = new RefundChargeUpResp();
        BeanUtils.copyProperties(refund, resp);

        List<RefundPayment> refundPayment = getRefundPayment(queryReq.getRefundNo());
        resp.setPaymentRespList(refundPayment.stream().map(it -> {
            refundPayService.queryChannleInfo(it);
            //业务方需要数据库存储方便对账
            refundRepository.storePaymentChannel(it);
            RefundPaymentResp paymentResp = new RefundPaymentResp();
            BeanUtils.copyProperties(it, paymentResp);
            //卡号脱敏
            paymentResp.setPayeeAccount(AoCardServiceImpl.maskCardNo(paymentResp.getPayeeAccount()));
            return paymentResp;
        }).collect(Collectors.toList()));

        List<RefundChargeUpVoucher> refundVoucher = refundRepository.getRefundVoucher(queryReq.getRefundNo(), null);
        if (CollectionUtils.isNotEmpty(refundVoucher)) {
            resp.setVoucherRespList(refundVoucher.stream().map(it -> {
                RefundVoucherResp voucherResp = new RefundVoucherResp();
                BeanUtils.copyProperties(it, voucherResp);
                //摘要手机号脱敏
                if(it.getTransAmount().compareTo(it.getOverFlowAmount()) >0) {
                    voucherResp.setAbstr(workOrderCommonService.maskPhone(it.getAbstr()));
                }
                return voucherResp;
            }).collect(Collectors.toList()));
        }

        List<RefundAttachment> attachments = refundRepository.getRefundAttachment(queryReq.getRefundNo());
        if (CollectionUtils.isNotEmpty(attachments)) {
            resp.setAttachmentRespList(attachments.stream().map(it -> {
                RefundAttachmentResp attachmentResp = new RefundAttachmentResp();
                BeanUtils.copyProperties(it, attachmentResp);
                return attachmentResp;
            }).collect(Collectors.toList()));
        }

        RefundCompensationOrderLog orderLog = refundRepository.getRefundCompensationOrderLog(queryReq.getRefundNo());
        if (orderLog != null) {
            RefundOrderDetailResp.RefundOrderDetail detail = new RefundOrderDetailResp.RefundOrderDetail();
            BeanUtils.copyProperties(orderLog, detail);
            detail.calculateTotal();
            mask(detail);
            resp.setRefundOrderDetails(Lists.newArrayList(detail));
        }
        convertRefundChargeUpResp(resp);
        //优先展示支付失败流水
        if (CollectionUtils.isNotEmpty(resp.getPaymentRespList())){
            resp.getPaymentRespList().sort(Comparator.comparing(RefundPaymentResp::getStatus));
        }
        return resp;

    }

    public List<RefundPayment> getRefundPayment(String refundNo) {
        List<RefundPayment> list = new ArrayList<>();
        List<RefundPayment> refundPayments = refundRepository.getRefundPayment(refundNo);
        list.addAll(refundPayments);
        //备用通道退款的兼容
        List<RefundBankEnterprises> bankEnterprises = refundBankEnterprisesService.selectInfoByOrigRefundNo(refundNo);
        if(CollectionUtils.isNotEmpty(bankEnterprises)) {
            List<String> paymentNos = bankEnterprises.stream().map(RefundBankEnterprises::getRefundPaymentNo).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(paymentNos)) {
                list.addAll(refundRepository.getRefundPaymentByNo(paymentNos));
            }
        }
        return list;
    }

    /**
     * 计算成功金额、成功笔数、失败笔数、失败金额
     * @param resp
     */
    private void convertRefundChargeUpResp(RefundChargeUpResp resp){
        if (resp == null || CollectionUtils.isEmpty(resp.getPaymentRespList())){
            return;
        }
        List<RefundPaymentResp> paymentRespList = resp.getPaymentRespList();
        List<RefundPaymentResp> successRefundPayments = paymentRespList.stream().filter(it -> PayTradeHandleStatus.SUCCESS.name().equals(it.getStatus()) ||
                PayTradeHandleStatus.PART_SUCCESS.name().equals(it.getStatus())).collect(Collectors.toList());
        resp.setSuccessPayNum(successRefundPayments.size());

        List<RefundPaymentResp> errorRefundPayments = paymentRespList.stream().filter(it -> PayTradeHandleStatus.FAILURE.name().equals(it.getStatus()) ||
                PayTradeHandleStatus.INIT_ABORT.name().equals(it.getStatus())).collect(Collectors.toList());
        resp.setErrorPayNum(errorRefundPayments.size());

        Integer successPayAmount = CollectionUtils.isEmpty(successRefundPayments) ? 0 : successRefundPayments.stream().mapToInt(RefundPaymentResp::getAmount).sum();
        resp.setSuccessPayAmount(successPayAmount);

        Integer errorPayAmount = CollectionUtils.isEmpty(errorRefundPayments) ? 0 : errorRefundPayments.stream().mapToInt(RefundPaymentResp::getAmount).sum();
        resp.setErrorPayAmount(errorPayAmount);
    }


    /**
     * 调payment接口退款
     * @param refundPayment
     * @param refund
     * @param chargeSubTypeEnum
     */
    public void doStartPay(RefundPayment refundPayment, Refund refund, ChargeSubTypeEnum chargeSubTypeEnum) {
        RefundPaymentBo paymentBo = payService.pay(refundPayment, refund);
        RefundPayment payment = new RefundPayment();
        BeanCopyUtil.copy(paymentBo, payment);
        refundRepository.handleRefundPayment(refund, payment, paymentBo.getCode(), chargeSubTypeEnum);
    }

    /**
     * 挂账退款
     * @param refund
     * @param chargeSubTypeEnum
     */
    public void startPay(Refund refund, ChargeSubTypeEnum chargeSubTypeEnum, String startUid) {
        List<RefundPayment> refundPayment = refundRepository.getRefundPayment(refund.getRefundNo());
        if (transferAutoRefund(refund, startUid)) {
            refundPayment.forEach(it -> batchInsertChargeRefund(it, refund.getRefundNo(), refund.getRefundSecondReason()));
        } else {
            refundPayment.forEach(it -> doStartPay(it, refund, chargeSubTypeEnum));
        }
    }

    /**
     * 退款渠道转换
     * @param refund
     * @return
     */
    private boolean transferAutoRefund(Refund refund, String startUid) {
        //开关控制,挂账退款是否走银企
        boolean isAutoFlag = configs.getRepayReserveConfigBo().isChargeRefundFlag();
        if(isAutoFlag) {
            boolean bankEnterPrisesFlag = RefundType.SINGLE_REFUND.name().equals(refund.getRefundType())
                    && RefundChargeUpFirstReasonType.REFUND_NORMAL.name().equals(refund.getRefundFirstReason());
            //自动退款bpm审批通过后,不新增原路退回数据
            if(!bpmRu.equals(startUid) && bankEnterPrisesFlag) {
                return true;
            }
        }
        return false;
    }

    /**
     * 挂账退款记录落表
     */
    private void batchInsertChargeRefund(RefundPayment refundPayment, String refundNo, String secondReason) {
        CommonRuleElementObject commonRule = workShopService.queryCommonRule();
        List<OverFlowPayment> flows = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(Arrays.asList(refundPayment.getBankSerial()));
        if(CollectionUtils.isNotEmpty(flows)) {
            List<RefundBankEnterprises> refunds = new ArrayList<>(flows.size());
            flows.forEach(flow->{
                RefundBankEnterprises origin = new RefundBankEnterprises();
                origin.setRefundNo(refundNo);
                origin.setRefundPaymentNo(refundPayment.getRefundPaymentNo());
                origin.setBankSerial(flow.getBankSerial());
                origin.setChannel(flow.getChannel());
                origin.setRefundChannel(RefundChannelEnum.BANKS_ENTERPRISES.name());
                origin.setOriginType(RefundBankEnterPrisesOriginEnum.CHARGE_REFUND.name());
                origin.setRefundReason(secondReason);
                origin.setAmount(refundBankEnterprisesService.getRefundAmt(flow));
                origin.setStatus(RefundBankEnterPrisesStatusEnum.INIT.name());
                origin.setType(RefundBankEnterPrisesTypeEnum.ORIGIN.name());
                origin.setBackChannel(commonRule.getBackChannel());
                origin.setCreatedBy(Constants.SYSTEM);
                origin.setUpdatedBy(Constants.SYSTEM);
                refunds.add(origin);
            });
            refundBankEnterprisesService.batchInsert(refunds);
        }
    }

    private List<RefundCompensationBo> getRefundCompensation(List<String> orderNos) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(orderNos);
        tnqBillReqFeign.setRange(RangeType.T.name());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);

        return respFeignV2.getLoanList().stream().map(this::convertCompensationBo).collect(Collectors.toList());
    }

    /**
     * 查询退款补偿信息（轻量版，不查用户信息和本地数据库，仅查询loancore退款金额）
     * <p>
     * 与 {@link #getRefundCompensation} 的区别：
     * <ul>
     *     <li>不调用personas查询用户姓名、身份证、手机号</li>
     *     <li>不调用enrichDefaultDebitCard查询默认还款卡</li>
     *     <li>不查询refundCompensationOrder本地数据库</li>
     *     <li>不计算reRefundStatus、repayRefundableAmount、rebateRefundableAmount、couponRefundableAmount</li>
     *     <li>不累加BNP分期已还金额</li>
     * </ul>
     * 仅保留退款金额相关字段：
     * <ul>
     *     <li>rebateRefundedAmount = totRefundAmt（还款返现已退/订单实际退款金额）</li>
     *     <li>repayRefundedAmount = totCompensateRefund（客户还款已退/累计补偿退款金额）</li>
     *     <li>couponRefundedAmount = LoanInfoMapping.getLoanRebatedAmt（优惠返现已退/分期应已返现总金额）</li>
     * </ul>
     *
     * @param orderNos 订单号列表
     * @return 退款补偿信息列表
     */
    public List<RefundCompensationBo> getRefundCompensationWithoutUser(List<String> orderNos) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(orderNos);
        tnqBillReqFeign.setRange(RangeType.T.name());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);

        return respFeignV2.getLoanList().stream().map(this::convertCompensationBoWithoutUser).collect(Collectors.toList());
    }

    private RefundCompensationBo convertCompensationBo(LoanInfoNewItemFeignV2 ordersInfo) {
        RefundLoanRepaidBo repaidBo = new RefundLoanRepaidBo();
        BankEnum bankEnum = EnumUtils.getEnum(BankEnum.class, ordersInfo.getBank());
        if (Objects.isNull(bankEnum)) {
            throw new CjjClientException(12001, String.format("请核对资金方[%s]是否已配置", ordersInfo.getBank()));
        }
        repaidBo.setBank(bankEnum.getBankName());
        repaidBo.setBusinessType(ordersInfo.getBusinessType());
        repaidBo.setUid(ordersInfo.getUid());
        repaidBo.setOrderNo(ordersInfo.getBillNo());
        //默认还款卡
        enrichDefaultDebitCard(ordersInfo, repaidBo);
        CustomerInfoRes customerResp = personasFeignClientProxy.findCustomer(ordersInfo.getUid(), true);
        repaidBo.setName(customerResp.getName());
        repaidBo.setIdentificationNo(workOrderCommonService.desensitization(customerResp.getIdentificationNo(), TuominEnum.IDCARD));
        repaidBo.setMobile(workOrderCommonService.desensitization(customerResp.getMobile(), TuominEnum.MOBILE));

        int repaidPrincipal = 0;
        int repaidFee = 0;
        int repaidWarrantyFee = 0;
        int repaidPrepaymentFee = 0;
        int repaidLateFee = 0;
        int repaidInterest = 0;
        int repaidAmcFee = 0;

        for (LoanTermNewItemFeignV2 k : ordersInfo.getTermList()) {
            if (Constants.REDUND_PLAN_STATUS.contains(OrderStatusConverter.termStatus2StagePlanStatusV2(k))) {
                Map<String, Integer> bnpMap = k.getBnpList().stream().collect(Collectors.toMap(LoanBnpNewItemFeignV2::getBnpType,
                        b -> Optional.ofNullable(b.getPaidAmt()).orElse(0)));
                repaidPrincipal += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.PRINCIPAL.name()));
                repaidFee += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.INTEREST.name()));
                repaidWarrantyFee += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.GUARANTEE_FEE.name()));
                repaidPrepaymentFee += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.ADV_SETTLE_FEE.name()));
                repaidLateFee += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.LATE_FEE.name()));
                repaidInterest += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.PENALTY.name()));
                repaidAmcFee += AmountUtil.null2Zero(bnpMap.get(BnpTypeEnum.AMC_FEE.name()));
            }
        }
        repaidBo.setRepaidPrincipal(repaidPrincipal);
        repaidBo.setRepaidFee(repaidFee);
        repaidBo.setRepaidWarrantyFee(repaidWarrantyFee);
        repaidBo.setRepaidPrepaymentFee(repaidPrepaymentFee);
        repaidBo.setRepaidLateFee(repaidLateFee);
        repaidBo.setRepaidInterest(repaidInterest);
        repaidBo.setRepaidAmcFee(repaidAmcFee);
        repaidBo.setRebateRefundableAmount(AmountUtil.null2Zero(ordersInfo.getSchRefundAmt()));
        repaidBo.setRebateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotRefundAmt()));
        repaidBo.setCompensateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotCompensateRefund()));
        RefundCompensationBo compensationBo = new RefundCompensationBo();
        compensationBo.setCompensationOrder(refundRepository.getRefundCompensationOrder(ordersInfo.getBillNo()));
        compensationBo.setLoanRepaidBo(repaidBo);
        compensationBo.setReRefundStatus(reRefundStatus(ordersInfo));
        compensationBo.setUid(ordersInfo.getUid());
        // 一定要在最后调用.
        compensationBo.setRepayRefundableAmount(AmountUtil.null2Zero(ordersInfo.getTotalRefundableAmt()) - AmountUtil.null2Zero(ordersInfo.getRepayRefundableAmt()) - AmountUtil.null2Zero(ordersInfo.getRebateRefundableAmt()));
        compensationBo.setRepayRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotCompensateRefund()));
        compensationBo.setRebateRefundableAmount(AmountUtil.null2Zero(ordersInfo.getRepayRefundableAmt()));
        compensationBo.setRebateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotRefundAmt()));
        compensationBo.setCouponRefundableAmount(AmountUtil.null2Zero(ordersInfo.getRebateRefundableAmt()));
        compensationBo.setCouponRefundedAmount(LoanInfoMapping.getLoanRebatedAmt(ordersInfo));
        compensationBo.setIsHbaseSource(ordersInfo.getHbaseSource());
        return compensationBo;
    }

    /**
     * 轻量版退款补偿BO转换，仅填充退款金额相关字段
     * <p>
     * 跳过：用户信息查询、默认还款卡、本地数据库查询、BNP分期已还金额累加、reRefundStatus判断
     *
     * @param ordersInfo loancore订单信息
     * @return 退款补偿BO（仅退款金额字段有值）
     */
    private RefundCompensationBo convertCompensationBoWithoutUser(LoanInfoNewItemFeignV2 ordersInfo) {
        RefundLoanRepaidBo repaidBo = new RefundLoanRepaidBo();
        repaidBo.setUid(ordersInfo.getUid());
        repaidBo.setOrderNo(ordersInfo.getBillNo());

        repaidBo.setRebateRefundableAmount(AmountUtil.null2Zero(ordersInfo.getSchRefundAmt()));
        repaidBo.setRebateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotRefundAmt()));
        repaidBo.setCompensateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotCompensateRefund()));
        RefundCompensationBo compensationBo = new RefundCompensationBo();
        compensationBo.setLoanRepaidBo(repaidBo);
        compensationBo.setUid(ordersInfo.getUid());
        compensationBo.setRepayRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotCompensateRefund()));
        compensationBo.setRebateRefundedAmount(AmountUtil.null2Zero(ordersInfo.getTotRefundAmt()));
        compensationBo.setCouponRefundedAmount(LoanInfoMapping.getLoanRebatedAmt(ordersInfo));
        return compensationBo;
    }

    private void enrichDefaultDebitCard(LoanInfoNewItemFeignV2 ordersInfo, RefundLoanRepaidBo repaidBo) {
        if (configs.getManualDeductConfigBo().isGrayDefaultCard()){
            DefaultDebitCardBo cardBo = cardCommonService.getDefaultDebitCardV2(ordersInfo.getUid(), ordersInfo.getBusinessType(), null, ordersInfo.getChannel());
            if (cardBo != null) {
                repaidBo.setDebitCard(cardBo.getCardNo());
                repaidBo.setBankName(cardBo.getBankName());
            }else {
                log.info("orderNo:{} uid:{} 无默认卡", ordersInfo.getBillNo(), ordersInfo.getUid());
                List<CardBriefsResp.CardBrief> cardBriefList = cardCommonService.getUserCardByUid(ordersInfo.getUid());
                if (CollectionUtils.isNotEmpty(cardBriefList)){
                    repaidBo.setDebitCard(cardBriefList.get(0).getCardNo());
                    repaidBo.setBankName(cardBriefList.get(0).getBankName());
                }
            }
        }

        DefaultDebitCardResp debitCardResp = delegatorBuildService.getDefaultDebitCard(ordersInfo.getUid(),
                ordersInfo.getBusinessType(), ordersInfo.getBank(), ordersInfo.getChannel());
        if (debitCardResp != null) {
            repaidBo.setDebitCard(debitCardResp.getCardNo());
            repaidBo.setBankName(debitCardResp.getCardBankName());
        }
    }

    /**
     * 根据订单号查询订单相关信息
     *
     */
    public RefundOrderDetailResp getOrderDetails(RefundOrderDetailReq refundOrderDetailReq) {

        //校验订单是否处于锁定状态
        List<RefundCompensationOrder> refundCompensationOrders = refundCompensationOrderRepository.queryLockOrderByOrderNos(refundOrderDetailReq.getOrderNos());
        Checker.checkArgument(refundCompensationOrders.isEmpty(), "订单处于锁定状态");

        List<RefundCompensationBo> compensationBos = getRefundCompensation(refundOrderDetailReq.getOrderNos());

        List<RefundOrderDetailResp.RefundOrderDetail> list = compensationBos.stream().map(it -> {
            RefundOrderDetailResp.RefundOrderDetail detail = new RefundOrderDetailResp.RefundOrderDetail();
            BeanUtils.copyProperties(it.getLoanRepaidBo(), detail);
            detail.setRebateRefundableAmount(it.getRebateRefundableAmount());
            detail.setRebateRefundedAmount(it.getRebateRefundedAmount());
            detail.setRepayRefundableAmount(it.getRepayRefundableAmount());
            detail.setRepayRefundedAmount(it.getRepayRefundedAmount());
            detail.setOfferRebateAndRefundedAmount(it.getCouponRefundedAmount());
            detail.setDiscountCashbackRefundableAmount(it.getCouponRefundableAmount());
            detail.setRefundable(it.calculateRefundable());
            detail.setIsHbaseSource(it.getIsHbaseSource());
            mask(detail);
            detail.calculateTotal();
            return detail;

        }).collect(Collectors.toList());

        RefundOrderDetailResp refundOrderDetailResp = new RefundOrderDetailResp();
        refundOrderDetailResp.setRefundOrderDetails(list);
        return refundOrderDetailResp;
    }

    public RefundOrderDetailResp getValidateOrderDetails(RefundOrderDetailReq refundOrderDetailReq){
        RefundOrderDetailResp resp = getOrderDetails(refundOrderDetailReq);
        //查询校验
        validateRefundOrderDetail(resp.getRefundOrderDetails());
        return resp;
    }

    private void validateRefundOrderDetail(List<RefundOrderDetailResp.RefundOrderDetail> refundOrderDetails){
        for (RefundOrderDetailResp.RefundOrderDetail refundOrderDetail : refundOrderDetails) {

            //订单可退金额大于0
            Checker.checkArgument(refundOrderDetail.getRepayRefundableAmount() > 0, "订单无可退金额");

            //退款状态不为“INIT-待退款 PRE_REFUND-锁定 REFUNDING-退款处理中“
            List<RefundStatus> refundStatusList = Arrays.asList(RefundStatus.INIT, RefundStatus.PRE_REFUND, RefundStatus.REFUNDING);
            RefundStatus refundStatus = reRefundStatus(refundOrderDetail.getOrderNo(), refundOrderDetail.getUid());
            Checker.checkArgument(!refundStatusList.contains(refundStatus), "订单自动退款处理中，预计最晚24小时后可发起");
            //校验订单是否归档
            if (Boolean.TRUE.equals(refundOrderDetail.getIsHbaseSource())){
                //已归档订单，发送订单解除归档消息，loancore接受消息会反写到mysql
                sendOrderUnarchiveMessage(refundOrderDetail);
                //抛出异常
                Checker.checkAndThrowException(refundOrderDetail.getIsHbaseSource(), String.format(convertRefundScript("isHbase"), refundOrderDetail.getOrderNo()));
            }

        }
    }

    /**
     * 订单解除归档消息
     * @param refundOrderDetail  订单信息
     */
    private void sendOrderUnarchiveMessage(RefundOrderDetailResp.RefundOrderDetail refundOrderDetail) {
        accountingOperationProducer.sendOrderUnarchiveMessage(OrderUnarchiveMsg.builder().uid(refundOrderDetail.getUid()).orderNo(refundOrderDetail.getOrderNo()).build());
    }

    private void mask(RefundOrderDetailResp.RefundOrderDetail detail) {
        detail.setDebitCardMask(AoCardServiceImpl.maskCardNo(detail.getDebitCard()));
    }

    private RefundStatus reRefundStatus(LoanInfoNewItemFeignV2 v) {
        QueryRefundBillReq queryRefundBillReq = new QueryRefundBillReq();
        queryRefundBillReq.setPageNum(1);
        queryRefundBillReq.setPageSize(1);
        queryRefundBillReq.setStageOrderNo(v.getBillNo());
        queryRefundBillReq.setUid(v.getUid());
        QueryRefundBillResp queryRefundBillResp = repayFeignClient.queryRefundBillForDataManage(queryRefundBillReq);
        if (Objects.isNull(queryRefundBillResp) || CollectionUtils.isEmpty(queryRefundBillResp.getRefundBillVoList())) {
            return null;
        }
        return queryRefundBillResp.getRefundBillVoList().get(0).getRefundStatus();
    }
    private RefundStatus reRefundStatus(String billNo, String uid) {
        QueryRefundBillReq queryRefundBillReq = new QueryRefundBillReq();
        queryRefundBillReq.setPageNum(1);
        queryRefundBillReq.setPageSize(1);
        queryRefundBillReq.setStageOrderNo(billNo);
        queryRefundBillReq.setUid(uid);
        QueryRefundBillResp queryRefundBillResp = repayFeignClient.queryRefundBillForDataManage(queryRefundBillReq);
        if (Objects.isNull(queryRefundBillResp) || CollectionUtils.isEmpty(queryRefundBillResp.getRefundBillVoList())) {
            return null;
        }
        return queryRefundBillResp.getRefundBillVoList().get(0).getRefundStatus();
    }


    /**
     * 对工单退款前重校验
     * @param refund
     */
    private void reCheck(Refund refund, FlowplusWorkOrderMsg message){
        // 开关
        String reCheckCompensationRefund = configs.getRefundConfig().getReCheckCompensationRefund();
        if(!Constants.OPEN.equals(reCheckCompensationRefund)){
            log.info("开关关闭");
            return;
        }
        try {
            // 补偿退款重校验
            checkCompensationRefund(refund);
        } catch (Exception e) {
            log.info("重校验异常:", e);
            refundRepository.updateFailRefundRecord(refund, message.getOperator(), "重校验不通过", WorkOrderStatusEnum.FAIL);
        }
    }

    /**
     * 补偿退款重校验
     * @param refund
     */
    private void checkCompensationRefund(Refund refund){
        String refundNo = refund.getRefundNo();
        RefundType refundType = RefundType.valueOf(refund.getRefundType());
        // 补偿退款
        if(RefundType.COMPENSATION_REFUND == refundType){
            List<RefundCompensationOrderLog> refundCompensationOrderLogs = refundRepository.getRefundCompensationOrderLogs(refundNo);
            if(refundCompensationOrderLogs == null){
                throw new CjjClientException(12001, "补偿退款工单信息缺少关键信息");
            }
            List<String> orderNos = refundCompensationOrderLogs.stream().map(RefundCompensationOrderLog::getOrderNo).collect(Collectors.toList());
            // 组装订单相关信息
            List<RefundCompensationBo> compensationBos = getRefundCompensation(orderNos);

            // 获取待支付信息
            List<RefundPayment> refundPayment = refundRepository.getRefundPayment(refundNo);
            Checker.checkAndThrowException(CollectionUtils.isEmpty(refundPayment), "未找到要退的款银行卡信息");

            List<RefundAccountReq> collect = refundPayment.stream().map(refundPayment1 -> {
                RefundAccountReq refundAccountReq = new RefundAccountReq();
                refundAccountReq.setPayeeName(refundPayment1.getPayeeName());
                refundAccountReq.setPayeeAccount(refundPayment1.getPayeeAccount());
                refundAccountReq.setAmount(refundPayment1.getAmount());
                refundAccountReq.setBank(refundPayment1.getBank());
                refundAccountReq.setOrderNo(refundPayment1.getOrderNo());
                return refundAccountReq;
            }).collect(Collectors.toList());

            RefundChargeUpSubmitReq submitReq = new RefundChargeUpSubmitReq();
            submitReq.setAccountReqs(collect);
            submitReq.setRefundFirstReason(RefundChargeUpFirstReasonType.valueOf(refund.getRefundFirstReason()));
            log.info("submitReq = {}, compensationBo = {}", JSON.toJSONString(submitReq), JSON.toJSONString(compensationBos));
            // 重校验
            refundRepository.validateCompensation(submitReq, compensationBos, false);

        }
    }

    /**
     * 单客户批量上传
     * @param multipartFile
     * @return
     */
    public RefundUploadResp singleCustomerUpload(MultipartFile multipartFile){
        RefundUploadResp resp = new RefundUploadResp();
        try {
            List<RefundUploadFileBo> refundUploadFileBos = readRefundFile(multipartFile.getInputStream());
            resp.setUploadSize(refundUploadFileBos.size());

            //单客户批量上传校验
            List<String> errorDetails = new ArrayList<>();
            refundUploadFileBos = validateSingleCustomer(refundUploadFileBos, errorDetails);

            //计算总可退金额、总已退金额、退款订单合计笔数、退款订单合计退款金额
            buildRefundUploadResp(resp, refundUploadFileBos, errorDetails);
        }catch (Exception ex){
            log.error("singleCustomerUpload error",ex);
        }
        return resp;
    }

    /**
     * 多客户批量上传
     * @param multipartFile
     * @return
     */
    public RefundUploadResp multipleCustomerUpload(MultipartFile multipartFile){
        RefundUploadResp resp = new RefundUploadResp();
        try {
            List<RefundUploadFileBo> refundUploadFileBos = readRefundFile(multipartFile.getInputStream());
            resp.setUploadSize(refundUploadFileBos.size());

            //多客户批量上传校验
            List<String> errorDetails = new ArrayList<>();
            refundUploadFileBos = validateMultipleCustomer(refundUploadFileBos, errorDetails);

            //计算总可退金额、总已退金额、退款订单合计笔数、退款订单合计退款金额
            buildRefundUploadResp(resp, refundUploadFileBos, errorDetails);
        }catch (Exception ex){
            log.error("singleCustomerUpload error",ex);
        }
        return resp;
    }

    /**
     * 获取退款订单详情
     * @param refundNo 退款订单号
     * @return 退款订单
     */
    public Refund getRefund(String refundNo){
        return refundRepository.getRefund(refundNo);
    }

    private void buildRefundUploadResp(RefundUploadResp resp, List<RefundUploadFileBo> refundUploadFileBos, List<String> errorDetails){

        if (CollectionUtils.isNotEmpty(refundUploadFileBos)){
            List<RefundOrderDetailResp.RefundOrderDetail> refundOrderDetails = getRefundOrderDetails(refundUploadFileBos, errorDetails);
            resp.setRefundOrderDetails(refundOrderDetails);
        }
        resp.setSuccessUploadSize(resp.getRefundOrderDetails() == null ? 0 : resp.getRefundOrderDetails().size());
        resp.setErrorUploadSize(AmountUtil.null2ZeroSub(resp.getUploadSize(), resp.getSuccessUploadSize()));
        resp.setErrorDetail(errorDetails);

        if (CollectionUtils.isEmpty(resp.getRefundOrderDetails())){
           return;
        }
        resp.setRefundFirstReason(refundUploadFileBos.get(0).convertRefundChargeUpFirstReasonType().name());
        resp.setRefundSecondReason(refundUploadFileBos.get(0).convertRefundChargeUpSecondReasonType().name());
        //总可退金额
        Integer totalRefundableAmount = resp.getRefundOrderDetails().stream().mapToInt(RefundOrderDetailResp.RefundOrderDetail::getTotalRefundableAmount).sum();
        resp.setTotalRefundableAmount(totalRefundableAmount);

        //总已退金额
        Integer totalRefundedAmount = resp.getRefundOrderDetails().stream().mapToInt(RefundOrderDetailResp.RefundOrderDetail::getTotalRefundedAmount).sum();
        resp.setTotalRefundedAmount(totalRefundedAmount);

        //退款订单合计笔数
        resp.setRefundOrderNum(resp.getRefundOrderDetails().size());

        //退款订单合计退款金额
        Integer refundTotalAmount = resp.getRefundOrderDetails().stream().mapToInt(RefundOrderDetailResp.RefundOrderDetail::getRefundAmount).sum();
        resp.setRefundTotalAmount(refundTotalAmount);
    }

    private List<RefundOrderDetailResp.RefundOrderDetail> getRefundOrderDetails(List<RefundUploadFileBo> refundUploadFileBos, List<String> errorDetails){
        List<String> orderNos = refundUploadFileBos.stream().map(RefundUploadFileBo::getOrderNo).collect(Collectors.toList());

        //退款分类
        String refundFirstReason = refundUploadFileBos.get(0).getRefundFirstReason();

        RefundOrderDetailReq req = new RefundOrderDetailReq();
        req.setOrderNos(orderNos);
        //查询订单信息
        RefundOrderDetailResp orderDetails = getOrderDetails(req);

        if (CollectionUtils.isEmpty(orderDetails.getRefundOrderDetails())){
            return Collections.emptyList();
        }

        //上传校验
        Iterator<RefundOrderDetailResp.RefundOrderDetail> iterator = orderDetails.getRefundOrderDetails().iterator();
        while (iterator.hasNext()){
            RefundOrderDetailResp.RefundOrderDetail refundOrderDetail = iterator.next();
            Optional<RefundUploadFileBo> uploadFileBo = refundUploadFileBos.stream().filter(it -> refundOrderDetail.getOrderNo().equals(it.getOrderNo())).findFirst();
            if (!uploadFileBo.isPresent()){
                continue;
            }
            RefundUploadFileBo refundUploadFileBo = uploadFileBo.get();

            //补偿退款，退款金额必填
            if (RefundChargeUpFirstReasonType.REFUND_COMPENSATION.getDesc().equals(refundFirstReason)){
                if (StringUtils.isBlank(refundUploadFileBo.getRefundAmount())){
                    errorDetails.add(String.format("订单号：%s 退款金额必填", refundOrderDetail.getOrderNo()));
                    iterator.remove();
                    continue;
                }else {
                    refundOrderDetail.setRefundAmount(refundUploadFileBo.convertRefundAmount());
                }

            }else if(RefundChargeUpFirstReasonType.REFUND_REMITTANCE.getDesc().equals(refundFirstReason)){
                //“提前结清返现重汇“默认为"还款返现可退金额"
                refundOrderDetail.setRefundAmount(refundOrderDetail.getRebateRefundableAmount());
            }else if(RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE.getDesc().equals(refundFirstReason)){
                //“优惠返现重汇“默认为"优惠返现可退金额"
                refundOrderDetail.setRefundAmount(refundOrderDetail.getDiscountCashbackRefundableAmount());
            }

            //补偿退款 校验退款金额小于等于客户还款可退金额
            if (RefundChargeUpFirstReasonType.REFUND_COMPENSATION.getDesc().equals(refundFirstReason) &&
                    refundUploadFileBo.convertRefundAmount() > refundOrderDetail.getTotalRefundableAmount()){
                errorDetails.add(String.format("订单号：%s 退款金额大于客户还款可退金额", refundOrderDetail.getOrderNo()));
                iterator.remove();
                continue;
            }

            //校验订单可退金额大于0
            if (refundOrderDetail.getRefundAmount() <= 0){
                errorDetails.add(String.format("%s订单无可退金额", refundOrderDetail.getOrderNo()));
                iterator.remove();
            }
            //校验订单是否为归档订单
            if (Objects.nonNull(refundOrderDetail.getIsHbaseSource()) && refundOrderDetail.getIsHbaseSource()){
                //已归档订单，发送订单解除归档消息，loancore接受消息会反写到mysql
                sendOrderUnarchiveMessage(refundOrderDetail);

                errorDetails.add(String.format(convertRefundScript("isHbase"), refundOrderDetail.getOrderNo()));
                iterator.remove();
            }
        }
        return orderDetails.getRefundOrderDetails();
    }

    /**
     * 获取退款话术
     * @param key
     * @return
     */
    private String convertRefundScript(String key){
        Map<String, String> refundScript = configs.getRefundConfig().getRefundScript();
        return Objects.nonNull(refundScript.get(key)) ? refundScript.get(key) : "校验不通过，请稍后重试";
    }

    /**
     * 单客户批量上传校验
     * @param refundUploadFileBos
     */
    private List<RefundUploadFileBo> validateSingleCustomer(List<RefundUploadFileBo> refundUploadFileBos, List<String> errorDetails){
        //校验表格数据是否有缺失
        errorDetails.addAll(validateExcelData(refundUploadFileBos));
        if (CollectionUtils.isEmpty(refundUploadFileBos)){
            return Collections.emptyList();
        }
        //校验退款分类、原因是否一致
        if (!isRefundTypeAndReasonEquals(refundUploadFileBos)){
            errorDetails.add("退款分类不一致");
            refundUploadFileBos.clear();
            return refundUploadFileBos;
        }
        //仅支持单客户多订单上传
        if (!isSingleCustomer(refundUploadFileBos)){
            errorDetails.add("存在不同客户");
            refundUploadFileBos.clear();
            return refundUploadFileBos;
        }

        //需要过滤掉的订单
        List<String> delOrderNos = new ArrayList<>();

        //退款分类字段只能为：补偿退款、提前结清返现重汇、优惠返现重汇
        errorDetails.addAll(validateRefundType(refundUploadFileBos, delOrderNos));

        //退款状态不为“INIT-待退款 PRE_REFUND-锁定 REFUNDING-退款处理中“
        errorDetails.addAll(validateRefundStatus(refundUploadFileBos, delOrderNos));

        //订单不处于锁定状态
        errorDetails.addAll(validateLockOrder(refundUploadFileBos, delOrderNos));

        if (CollectionUtils.isNotEmpty(delOrderNos)){
            refundUploadFileBos = refundUploadFileBos.stream().filter(it->!delOrderNos.contains(it.getOrderNo())).collect(Collectors.toList());
        }

        return refundUploadFileBos;
    }

    private List<RefundUploadFileBo> validateMultipleCustomer(List<RefundUploadFileBo> refundUploadFileBos, List<String> errorDetails){
        //校验表格数据是否有缺失
        errorDetails.addAll(validateExcelData(refundUploadFileBos));
        if (CollectionUtils.isEmpty(refundUploadFileBos)){
            return Collections.emptyList();
        }
        //校验退款分类、原因是否一致
        if (!isRefundTypeAndReasonEquals(refundUploadFileBos)){
            errorDetails.add("退款分类不一致");
            refundUploadFileBos.clear();
            return refundUploadFileBos;
        }
        //需要过滤掉的订单
        List<String> delOrderNos = new ArrayList<>();

        //退款分类字段只能为：补偿退款、提前结清返现重汇、优惠返现重汇
        errorDetails.addAll(validateRefundType(refundUploadFileBos, delOrderNos));

        //退款状态不为“INIT-待退款 PRE_REFUND-锁定 REFUNDING-退款处理中“
        errorDetails.addAll(validateRefundStatus(refundUploadFileBos, delOrderNos));

        //订单不处于锁定状态
        errorDetails.addAll(validateLockOrder(refundUploadFileBos, delOrderNos));

        if (CollectionUtils.isNotEmpty(delOrderNos)){
            refundUploadFileBos = refundUploadFileBos.stream().filter(it->!delOrderNos.contains(it.getOrderNo())).collect(Collectors.toList());
        }

        return refundUploadFileBos;
    }

    /**
     * 校验excel表格数据是否完整
     * @param refundUploadFileBos
     */
    private List<String> validateExcelData(List<RefundUploadFileBo> refundUploadFileBos){
        List<String> errorDetails = new ArrayList<>();

        Iterator<RefundUploadFileBo> iterator = refundUploadFileBos.iterator();
        while(iterator.hasNext()){
            RefundUploadFileBo refundUploadFileBo = iterator.next();
            if (StringUtils.isBlank(refundUploadFileBo.getOrderNo())){
                errorDetails.add(String.format("第%d行数据订单号缺失", refundUploadFileBo.getRowIndex()));
                iterator.remove();
                continue;
            }
            if (StringUtils.isBlank(refundUploadFileBo.getRefundFirstReason())){
                errorDetails.add(String.format("订单号：%s 退款分类缺失", refundUploadFileBo.getOrderNo()));
                iterator.remove();
                continue;
            }
            if (StringUtils.isBlank(refundUploadFileBo.getRefundSecondReason())){
                errorDetails.add(String.format("订单号：%s 退款原因缺失", refundUploadFileBo.getOrderNo()));
                iterator.remove();
                continue;
            }
            //退款金额大于0
            if(StringUtils.isNotBlank(refundUploadFileBo.getRefundAmount()) && refundUploadFileBo.convertRefundAmount() <= 0){
                errorDetails.add(String.format("订单号：%s 退款金额应大于0", refundUploadFileBo.getOrderNo()));
                iterator.remove();
                continue;
            }
        }
        return errorDetails;
    }

    /**
     * 校验退款分类、原因是否一致
     * @param refundUploadFileBos
     * @return
     */
    private Boolean isRefundTypeAndReasonEquals(List<RefundUploadFileBo> refundUploadFileBos){
        List<RefundChargeUpFirstReasonType> refundTypeList = refundUploadFileBos.stream()
                .map(RefundUploadFileBo::convertRefundChargeUpFirstReasonType).distinct().filter(Objects::nonNull).collect(Collectors.toList());

        List<RefundChargeUpSecondReasonType> refundReasonList = refundUploadFileBos.stream()
                .map(RefundUploadFileBo::convertRefundChargeUpSecondReasonType).distinct().filter(Objects::nonNull).collect(Collectors.toList());

        return refundTypeList.size() == 1 && refundReasonList.size() == 1;
    }

    /**
     * 校验是否多客户
     * @param refundUploadFileBos
     * @return
     */
    private Boolean isSingleCustomer(List<RefundUploadFileBo> refundUploadFileBos){
        List<String> orderNos = refundUploadFileBos.stream().map(RefundUploadFileBo::getOrderNo).collect(Collectors.toList());
        TnqBillRespFeignV2 billsV2 = tnqBillClientProxy.findByBillsV2(orderNos, RangeType.T);
        List<String> uids = billsV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getUid).distinct().collect(Collectors.toList());
        return uids.size() == 1;
    }

    /**
     * 校验退款分类
     * @param refundUploadFileBos
     */
    private List<String> validateRefundType(List<RefundUploadFileBo> refundUploadFileBos, List<String> delOrderNos){
        List<String> errorDetails = new ArrayList<>();
        for (RefundUploadFileBo refundUploadFileBo : refundUploadFileBos) {
            if (!RefundChargeUpFirstReasonType.COMPENSATION_TYPES.contains(refundUploadFileBo.convertRefundChargeUpFirstReasonType())){
                errorDetails.add(String.format("订单号：%s 退款分类不可选", refundUploadFileBo.getOrderNo()));
                delOrderNos.add(refundUploadFileBo.getOrderNo());
            }
        }
        return errorDetails;
    }

    /**
     * 校验退款状态
     * @param refundUploadFileBos
     * @return
     */
    private List<String> validateRefundStatus(List<RefundUploadFileBo> refundUploadFileBos, List<String> delOrderNos){
        List<String> errorDetails = new ArrayList<>();
        List<RefundStatus> refundStatusList = Arrays.asList(RefundStatus.INIT, RefundStatus.PRE_REFUND, RefundStatus.REFUNDING);
        List<String> orderNos = refundUploadFileBos.stream().map(RefundUploadFileBo::getOrderNo).collect(Collectors.toList());
        TnqBillRespFeignV2 respFeignV2 = tnqBillClientProxy.findByBillsV2(orderNos, RangeType.T);
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : respFeignV2.getLoanList()) {
            RefundStatus refundStatus = reRefundStatus(loanInfoNewItemFeignV2);
            if (refundStatusList.contains(refundStatus)){
                errorDetails.add(String.format("订单号：%s 自动退款处理中，预计最晚24小时后可发起", loanInfoNewItemFeignV2.getBillNo()));
                delOrderNos.add(loanInfoNewItemFeignV2.getBillNo());
            }
        }

        return errorDetails;
    }

    /**
     * 校验订单是否处于锁定状态
     * @param refundUploadFileBos
     * @param delOrderNos
     * @return
     */
    private List<String> validateLockOrder(List<RefundUploadFileBo> refundUploadFileBos, List<String> delOrderNos){
        List<String> errorDetails = new ArrayList<>();
        List<String> orderNos = refundUploadFileBos.stream().map(RefundUploadFileBo::getOrderNo).collect(Collectors.toList());
        List<RefundCompensationOrder> refundCompensationOrders = refundCompensationOrderRepository.queryLockOrderByOrderNos(orderNos);
        if (CollectionUtils.isNotEmpty(refundCompensationOrders)){
            for (RefundCompensationOrder refundCompensationOrder : refundCompensationOrders) {
                errorDetails.add(String.format("订单号：%s 处于锁定状态", refundCompensationOrder.getOrderNo()));
                delOrderNos.add(refundCompensationOrder.getOrderNo());
            }
        }
        return errorDetails;
    }

    private List<RefundUploadFileBo> readRefundFile(InputStream inputStream){
        try {
            //退款工单配置
            RefundConfigBo refundConfig = configs.getRefundConfig();
            //解析上传文件
            List<RefundUploadFileBo> refundUploadFileBos = excelService.readExcel(inputStream, RefundUploadFileBo.class, refundConfig.getMaxExcelSize(), true);
            if (CollectionUtils.isNotEmpty(refundUploadFileBos)){
                refundUploadFileBos.forEach(RefundUploadFileBo::convertRefundAmount);
            }
            return refundUploadFileBos;
        } catch (Exception ex) {
            log.error("refundUploadFile read file error", ex);
        }
        return Collections.emptyList();
    }

}
