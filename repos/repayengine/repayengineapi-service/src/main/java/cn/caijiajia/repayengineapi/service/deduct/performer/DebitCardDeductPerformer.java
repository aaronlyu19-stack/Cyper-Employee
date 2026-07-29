package cn.caijiajia.repayengineapi.service.deduct.performer;

import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;
import cn.caijiajia.repayengineapi.integration.CustomercenterClientService;
import cn.caijiajia.repayengineapi.integration.PaymentClientService;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.PaymentResultRespBo;
import cn.caijiajia.repayengineapi.service.deduct.IDeductPerformer;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 银行卡扣款实现
 *
 * @author: wuqingwu
 * @create: 2025/05/28 14:08
 */

@Slf4j
@Service
public class DebitCardDeductPerformer implements IDeductPerformer {

    @Autowired
    private CustomercenterClientService customercenterClientService;
    @Autowired
    private PaymentClientService paymentClientService;

    @Override
    public DeductQueryResult doRepay(DeductBill deductBill) {
        try {
            //查询卡信息
            CardBo cardBo = customercenterClientService.getCardByCardNo(deductBill.getPayInstrumentNo());
            //发起扣款
            PaymentResultRespBo paymentResultRespBo = paymentClientService.userPay(deductBill, cardBo);

            return RepayMapping.INSTANCE.convertDeductQueryResult(paymentResultRespBo);
        }catch (Exception e){
            log.error("银行卡扣款异常:{}",e.getMessage());
            //异常按照提交成功处理，避免重复扣款，等待后续查询结果
            return DeductQueryResult.builder().deductResult(DeductQueryResult.DeductResult.UNKNOWN).build();
        }
    }

    /**
     * 查询扣款结果
     * @param deductBill 扣款单
     * @return 扣款结果
     */
    @Override
    public DeductQueryResult doQuery(DeductBill deductBill) {
        try {
            PaymentResultRespBo paymentResultRespBo = paymentClientService.queryDeductResult(deductBill);
            if(paymentResultRespBo == null || (!DeductQueryResult.DeductResult.FAILED.name().equals(paymentResultRespBo.getDeductResult())
                    && !DeductQueryResult.DeductResult.SUCCESS.name().equals(paymentResultRespBo.getDeductResult()))){
                return DeductQueryResult.builder().deductResult(DeductQueryResult.DeductResult.UNKNOWN).build();
            }
            DeductBillExtend extInfo = deductBill.fetchExtInfo();
            extInfo.setCode(paymentResultRespBo.getCode() == null ? null : paymentResultRespBo.getCode().toString());
            extInfo.setMessage(paymentResultRespBo.getMessage());
            extInfo.setDeductChannel(paymentResultRespBo.getThirdPartyChannel());
            extInfo.setDeductMerchantNo(paymentResultRespBo.getMerchId());
            extInfo.setChannelSerial(paymentResultRespBo.getMerchSerial());
            if(DeductQueryResult.DeductResult.SUCCESS.name().equals(paymentResultRespBo.getDeductResult())){
                extInfo.setDeductSuccessTime(new Date());
                if(StringUtils.isBlank(extInfo.getDeductMerchantNo()) || StringUtils.isBlank(extInfo.getDeductChannel())){
                    throw REExceptionUtil.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment");
                }
                //分账商户信息
                PaymentResultRespBo.ShareInfo shareInfo = paymentResultRespBo.getShareInfo();
                if(shareInfo == null || CollectionUtils.isEmpty(shareInfo.getSubShareInfos())){
                    throw REExceptionUtil.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "payment返回缺少分账信息");
                }
                //分账主体获取
                Map<String, String> subShareInfoMap = shareInfo.getSubShareInfos().stream().collect(Collectors.toMap(PaymentResultRespBo.SubShareInfo::getShareCode, PaymentResultRespBo.SubShareInfo::getMerchantSubject));
                extInfo.setDeductShareSubject(subShareInfoMap.get(ShareCodeEnum.THIRD_PARTY.name()));
                extInfo.setBankShareSubject(subShareInfoMap.get(ShareCodeEnum.BANK.name()));
            }
            return DeductQueryResult.builder().code(extInfo.getCode()).message(extInfo.getMessage())
                    .deductResult(DeductQueryResult.DeductResult.value(paymentResultRespBo.getDeductResult())).build();
        }catch (Exception e){
            log.error("银行卡扣款异常:{}",e.getMessage());
            //异常按照提交成功处理，避免重复扣款，等待后续查询结果
            return DeductQueryResult.builder().deductResult(DeductQueryResult.DeductResult.UNKNOWN).build();
        }
    }
}
