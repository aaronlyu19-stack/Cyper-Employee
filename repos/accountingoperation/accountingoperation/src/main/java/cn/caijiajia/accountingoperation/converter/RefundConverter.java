package cn.caijiajia.accountingoperation.converter;

import cn.caijiajia.accountingoperation.bo.RefundPaymentExtendBO;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpSecondReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundType;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.RefundAccountReq;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.PayTradeHandleStatus;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.Refund;
import cn.caijiajia.accountingoperation.domain.RefundChargeUpVoucher;
import cn.caijiajia.accountingoperation.domain.RefundPayment;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.ShuJiCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.sequence.client.SequenceClient;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Component
public class RefundConverter {

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    public Refund convert(RefundChargeUpSubmitReq submitReq) {
        Refund refund = new Refund();
        refund.setRefundNo(buildRefundNo(submitReq.getRefundType()));
        refund.setRefundType(submitReq.getRefundType().name());
        refund.setRefundFirstReason(submitReq.getRefundFirstReason().name());
        refund.setRefundFirstReasonName(submitReq.getRefundFirstReason().getDesc());
        refund.setRefundSecondReason(submitReq.getRefundSecondReason().name());
        refund.setRefundSecondReasonName(submitReq.getRefundSecondReason().getDesc());
        refund.setRefundReasonDetail(submitReq.getRefundReasonDetail());
        refund.setSubmitBy(submitReq.getSubmitBy());
        refund.setSubmitTime(new Date());
        refund.setStatus(WorkOrderStatusEnum.APPROVING.name());
        refund.setAmount(submitReq.calculateRefundAmount());
        refund.setIsComplaint(submitReq.getIsComplaint());
        refund.setCompensationWorkOrderNo(submitReq.getCompensationWorkOrderNo());
        return refund;
    }

    public List<RefundPayment> convertPayments(Refund refund,
                                               List<RefundAccountReq> accountReqs,
                                               String paymentAcctNo) {
        return accountReqs.stream().map(it -> {
            RefundPayment refundPayment = new RefundPayment();
            BeanUtils.copyProperties(it, refundPayment);
            refundPayment.setRefundPaymentNo(UUID.randomUUID().toString());
            refundPayment.setRefundNo(refund.getRefundNo());
            refundPayment.setStatus(PayTradeHandleStatus.INIT.name());
            refundPayment.setComment(buildRemark(refund));
            refundPayment.setChannelNo(Constants.EMPTY);
            refundPayment.setPayeeAccountType(it.getPayeeAccountType());
            refundPayment.setBankSerial(it.getBankSerial());
            refundPayment.setPayerAccount(paymentAcctNo);
            RefundPaymentExtendBO extendBO = getRefundPaymentExtendBO(it);
            refundPayment.setExtent(JSON.toJSONString(extendBO));
            return refundPayment;
        }).collect(Collectors.toList());
    }

    private RefundPaymentExtendBO getRefundPaymentExtendBO(RefundAccountReq req) {
        if (StringUtils.isBlank(req.getOrderNo())) {
            return null;
        }
        RefundPaymentExtendBO extendBO = new RefundPaymentExtendBO();
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillClientProxy.findByBillNo(req.getOrderNo(), RangeType.T);
        String collaborativeEntity = loanInfoNewItemFeignV2.getCollaborativeEntity();
        extendBO.setCollaborativeEntity(collaborativeEntity);
        return extendBO;
    }

    public List<RefundChargeUpVoucher> convertVouchers(Refund refund,
                                                       List<OverFlowPayment> flowPayments) {
        return flowPayments.stream().map(it -> {
            RefundChargeUpVoucher voucher = new RefundChargeUpVoucher();
            BeanUtils.copyProperties(it, voucher);
            voucher.setVoucherNo(UUID.randomUUID().toString());
            voucher.setRefundNo(refund.getRefundNo());
            return voucher;
        }).collect(Collectors.toList());
    }

    private String buildRemark(Refund refund) {
        RefundChargeUpSecondReasonType secondReasonType = RefundChargeUpSecondReasonType.valueOf(refund.getRefundSecondReason());
        return secondReasonType.getPayRemark();
    }


    public String buildRefundNo(RefundType refundType) {
        long seq = sequenceClient.getNormalSeqNum(refundType.getSeqName());
        return String.format("%s_%s_%d", refundType.name(),
                DateUtil.convert2Str(new Date(), DateUtil.NYR), seq);
    }
}
