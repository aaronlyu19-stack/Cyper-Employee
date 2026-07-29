package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.req.PaymentResultReq;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/**
 * @description: 三方支付扣款查询
 * @author: wuqingwu
 * @create: 2021/09/26 15:58
 */

@Slf4j
@Service("thirdPayRepayPerformer")
public class ThirdPayRepayPerformerImpl implements IRepayPerformer {

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    @Autowired
    private PaymentRepayPerformerImpl paymentRepayPerformer;

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        return doQueryResult(deductBill);
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        return doQueryResult(deductBill);
    }

    private RepayQueryResult doQueryResult(BaseDeductBill deductBill) {
        log.info("paymentClient.getPaymentResult, bizSerial: " + deductBill.getIncomeSerialNo() + " ,uid: " + deductBill.getUid());

        // 判断如果是小贷无担保资金包，调用doQueryV2
        if (grayApiConfigs.getXdUnsecuredAssetList().contains(deductBill.fetchExtInfo().getAssetId())) {
            log.info("ThirdPayRepayPerformer use doQueryV2 for xd unsecured asset, assetId: {}, bizSerial: {}",
                    deductBill.fetchExtInfo().getAssetId(), deductBill.getIncomeSerialNo());
            return paymentRepayPerformer.doQueryV2(deductBill);
        }

        PaymentResultResp resp = paymentClient.getPaymentResult(PaymentResultReq.builder()
                .bizSerial(deductBill.getIncomeSerialNo())
                .build());
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(getType(resp.getResult()));
        repayResult.setSuccessAmount(getSuccessAmount(deductBill, repayResult.getResult()));
        repayResult.fetchExtInfo().setMessage(resp.getMessage());
        repayResult.fetchExtInfo().setThirdPartySerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchSerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchId(resp.getMerchId());
        repayResult.fetchExtInfo().setTransChannelApplyTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelApplyTime") : null);
        repayResult.fetchExtInfo().setTransChannelFinalTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelFinalTime") : null);
        repayResult.fetchExtInfo().setCode(resp.getHbCode() != null ? resp.getHbCode().toString():null);
        if (resp.getMerchInfoResp() != null && CollectionUtils.isNotEmpty(resp.getMerchInfoResp().getShareMerchShareList())) {
            repayResult.fetchExtInfo().setShareMerchSubjectList(resp.getMerchInfoResp().getShareMerchShareList().stream()
                    .filter(item -> StringUtils.isNotBlank(item.getMerchantSubject()))
                    .map(MerchInfoResp.ShareMerchShare::getMerchantSubject).collect(Collectors.toList())
                    );
        }
        if (CollectionUtils.isNotEmpty(resp.getChannels())) {
            repayResult.fetchExtInfo().setRepayChannel(resp.getChannels().get(0));
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment");
        }
        return repayResult;
    }


    private int getSuccessAmount(BaseDeductBill deductBill, RepayQueryResult.RepayResult repayResult) {
        if (repayResult == RepayQueryResult.RepayResult.SUCCESS) {
            return deductBill.getDeductAmount();
        }
        return 0;
    }

    private RepayQueryResult.RepayResult getType(TransResultStatus result) {
        if (result == TransResultStatus.SUCCESS) {
            return RepayQueryResult.RepayResult.SUCCESS;
        }
        if (result == TransResultStatus.FAILED) {
            return RepayQueryResult.RepayResult.FAILED;
        }
        return RepayQueryResult.RepayResult.UNKNOWN;
    }
}
