package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.payment.common.bo.UserPaySignContractInfoBo;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.PaymentResultRespBo;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 支付
 *
 * @author: wuqingwu
 * @create: 2025/05/28 17:38
 */
@Component
public class PaymentClientService {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    /**
     * 执行扣款
     * @param deductBill 扣款单
     * @param cardBo 卡信息
     * @return 扣款结果
     */
    public PaymentResultRespBo userPay(DeductBill deductBill, CardBo cardBo){
        DeductBillExtend extInfo = deductBill.fetchExtInfo();
        UserPayFormReq req = new UserPayFormReq();
        req.setBizSerial(deductBill.getDeductBillNo());
        req.setUid(deductBill.getUid());
        req.setAmount(deductBill.getDeductAmount());
        req.setBizCode(extInfo.getBizCode());
        req.setCardNo(deductBill.getPayInstrumentNo());
        req.setCardType(CardTypeEnum.DEBIT);

        req.setCertificateNo(cardBo.getCertificateNo());
        req.setCertificateType(CertificateType.ID_CARD);
        req.setName(cardBo.getName());
        req.setBankCardReservedMobile(cardBo.getMobile());
        req.setEntityTypeEnum(EntityTypeEnum.XD);
        req.setCollaborativeEntity(extInfo.getCollaborativeEntity());

        //分账金额信息
        ArrayList<MulShareInfo> mulShareInfos = Lists.newArrayList(MulShareInfo.builder().shareCode(ShareCodeEnum.THIRD_PARTY.name()).shareAmount(extInfo.getShareAmount()).build());
        if(SplitProfitsType.FOUR_PARTY.equals(extInfo.getSplitProfitsType())){
            mulShareInfos.add(MulShareInfo.builder().shareCode(ShareCodeEnum.BANK.name()).shareAmount(extInfo.getShareBankAmount()).build());
        }
        req.setMulShareInfos(mulShareInfos);

        //协议号信息
        List<UserPaySignContractInfoBo> signContractInfoBos = extInfo.getPayContractInfos().stream().map(payContractInfoBo -> {
            UserPaySignContractInfoBo userPaySignContractInfoBo = new UserPaySignContractInfoBo();
            userPaySignContractInfoBo.setContractNo(payContractInfoBo.getContractNo());
            userPaySignContractInfoBo.setThirdPartyChannel(ThirdPartyChannel.valueOf(payContractInfoBo.getPayChannel()));
            return userPaySignContractInfoBo;
        }).collect(Collectors.toList());
        req.setUserPaySignContractInfoBos(signContractInfoBos);

        UserPayResultResp userPayResultResp = paymentFeignClient.userPayV2(req);
        return RepayMapping.INSTANCE.convertPaymentResultRespBo(userPayResultResp);
    }

    /**
     * 查询扣款结果
     * @param deductBill 扣款单
     * @return 结果
     */
    public PaymentResultRespBo queryDeductResult(DeductBill deductBill){
        SearchLogForm searchLogForm = new SearchLogForm();
        searchLogForm.setBizSerial(deductBill.getDeductBillNo());
        searchLogForm.setTransType(TransType.USER_PAY);
        searchLogForm.setEntityTypeEnum(EntityTypeEnum.XD);
        TransLogResp transLogResp = paymentFeignClient.searchLogV2(searchLogForm);
        return RepayMapping.INSTANCE.convertPaymentResultRespBo(transLogResp);
    }
}

