package cn.caijiajia.repayengine.service.performer.util;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/12/8
 */
public class PaymentPerformerUtils {

    private PaymentPerformerUtils() {
    }

    public static List<MulShareInfo> buildMulShareInfoList(List<ClearingBill> clearingBillList) {
        return clearingBillList.stream()
                .map(ClearingBill::getClearingAmountResult)
                .map(Map::entrySet)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(Map.Entry::getKey))
                .entrySet()
                .stream()
                .map(item -> MulShareInfo.builder()
                        .shareCode(item.getKey())
                        .shareAmount(item.getValue().stream().mapToInt(Map.Entry::getValue).sum())
                        .build())
                .collect(Collectors.toList());
    }

    public static RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, PaymentResultResp resp) {
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(getResultType(resp.getResult()));
        repayResult.setSuccessAmount(getSuccessAmount(deductBill, repayResult.getResult(), resp.getAmount()));
        repayResult.fetchExtInfo().setMessage(resp.getMessage());
        repayResult.fetchExtInfo().setThirdPartySerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchSerial(resp.getMerchSerial());
        repayResult.fetchExtInfo().setMerchId(resp.getMerchId());
        repayResult.fetchExtInfo().setTransChannelApplyTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelApplyTime") : null);
        repayResult.fetchExtInfo().setTransChannelFinalTime(resp.getExtend() != null ? resp.getExtend().getDate("transChannelFinalTime") : null);
        repayResult.fetchExtInfo().setSettlementSerial(resp.getExtend() != null ? resp.getExtend().getString("bankTransSerial") : null);

        repayResult.fetchExtInfo().setCode(resp.getHbCode() != null ? resp.getHbCode().toString():null);
        if (resp.getMerchInfoResp() != null && CollectionUtils.isNotEmpty(resp.getMerchInfoResp().getShareMerchShareList())) {
            repayResult.fetchExtInfo().setShareMerchSubjectList(resp.getMerchInfoResp().getShareMerchShareList().stream()
                    .filter(item -> StringUtils.isNotBlank(item.getMerchantSubject()))
                    .map(MerchInfoResp.ShareMerchShare::getMerchantSubject).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(resp.getChannels())) {
            repayResult.fetchExtInfo().setRepayChannel(resp.getChannels().get(0));
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment");
        }
        return repayResult;
    }

    private static int getSuccessAmount(BaseDeductBill deductBill, RepayQueryResult.RepayResult repayResult, Integer successAmount) {
        if (repayResult == RepayQueryResult.RepayResult.SUCCESS) {
            return (isNotFullWithHold(deductBill)) ? ObjectUtils.defaultIfNull(successAmount, 0) : deductBill.getDeductAmount();
        }
        return 0;
    }

    /**
     * deductBill 是否非足额代扣
     */
    private static boolean isNotFullWithHold(BaseDeductBill deductBill) {
        DeductBillExtInfo deductBillExtInfo = deductBill.getDeductBillExtInfo();
        return deductBillExtInfo != null && BooleanUtils.isTrue(deductBillExtInfo.getNotFullWithHold());
    }

    private static RepayQueryResult.RepayResult getResultType(TransResultStatus result) {
        if (result == TransResultStatus.SUCCESS) {
            return RepayQueryResult.RepayResult.SUCCESS;
        }
        if (result == TransResultStatus.FAILED) {
            return RepayQueryResult.RepayResult.FAILED;
        }
        return RepayQueryResult.RepayResult.UNKNOWN;
    }
}
