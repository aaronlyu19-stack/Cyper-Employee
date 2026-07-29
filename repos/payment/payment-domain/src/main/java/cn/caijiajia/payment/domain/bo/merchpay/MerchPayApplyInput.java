package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.WechatTransferReq;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Setter
@Getter
public class MerchPayApplyInput {

    /**
     * 用户信息
     */
    private MerchPayUserInfo merchPayUserInfo;

    /**
     * 代付交易信息
     */
    private MerchPayTransInfo merchPayTransInfo;

    /**
     * 收款人信息
     */
    private MerchPayPayeeInfo merchPayPayeeInfo;

    /**
     * 付款人信息
     */
    private MerchPayPayInfo merchPayPayInfo;

    /**
     * MerchPayForm to MerchPayApplyInput
     *
     * @param merchPayForm
     * @return
     */
    public static MerchPayApplyInput mapMerchPayForm2This(MerchPayForm merchPayForm) {
        MerchPayApplyInput merchPayApplyInput = new MerchPayApplyInput();
        // 用户信息
        MerchPayUserInfo merchPayUserInfo = new MerchPayUserInfo();
        merchPayUserInfo.setUid(merchPayForm.getUid());
        merchPayUserInfo.setCertificateNo(merchPayForm.getIdCardNo());
        merchPayUserInfo.setName(merchPayForm.getName());
        merchPayApplyInput.setMerchPayUserInfo(merchPayUserInfo);

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = new MerchPayTransInfo();
        merchPayTransInfo.setBizCode(merchPayForm.getBizCode());
        merchPayTransInfo.setBizSerial(merchPayForm.getBizSerial());
        merchPayTransInfo.setAmount(merchPayForm.getLargeAmount());
        if (Objects.isNull(merchPayForm.getAccountType())) {
            merchPayForm.setAccountType(AccountTypeEnum.TO_P);
        }
        merchPayTransInfo.setAccountTypeEnum(merchPayForm.getAccountType());
        merchPayTransInfo.setRemark(merchPayForm.getRemark());
        merchPayTransInfo.setTransactionChannelSource(merchPayForm.getTransactionChannelSource());
        merchPayTransInfo.setLoanLifeToken(merchPayForm.getLoanLifeToken());
        JSONObject extend = merchPayForm.getExtend();
        if (!Objects.isNull(extend)) {
            merchPayTransInfo.setReqExtend(extend);
        }
        merchPayApplyInput.setMerchPayTransInfo(merchPayTransInfo);
        merchPayTransInfo.setNeedApproval(merchPayForm.isNeedApproval());
        merchPayTransInfo.setPayToolEnum(merchPayForm.getPayToolEnum());
        merchPayTransInfo.setCurrency(merchPayForm.getCurrency());
        merchPayTransInfo.setUrgentTag(merchPayForm.getUrgentTag());
        merchPayTransInfo.setCityFlag(merchPayForm.isCityFlag());
        merchPayTransInfo.setApplicantName(merchPayForm.getApplicantName());
        merchPayTransInfo.setApplicantDepartmentName(merchPayForm.getApplicantDepartmentName());
        merchPayTransInfo.setPayChannel(merchPayForm.getPayChannel());
        merchPayTransInfo.setUpstreamDefMerchId(merchPayForm.getMerchId());
        merchPayTransInfo.setBizName(merchPayForm.getBizName());
        merchPayTransInfo.setEntityTypeEnum(merchPayForm.getEntityTypeEnum());
        merchPayTransInfo.setCollaborativeEntity(merchPayForm.getCollaborativeEntity());
        merchPayTransInfo.setJointMerchPayDetailList(merchPayForm.getJointMerchPayDetailList());

        // 供退款使用
        merchPayTransInfo.setTransType(merchPayForm.getTransType());
        merchPayTransInfo.setUserPayMerchDay(merchPayForm.getOriginalTransDate());
        merchPayTransInfo.setUserPayMerchId(merchPayForm.getOriginalMerchId());
        merchPayTransInfo.setUserPayChannel(merchPayForm.getOriginalChannel());
        merchPayTransInfo.setRefundTransCount(merchPayForm.getRefundTransCount());
        merchPayTransInfo.setUserPayMerchSerial(merchPayForm.getOriginalMerchSerial());
        if (merchPayForm.getTransType() != null && merchPayForm.getTransType() == TransType.REFUND) {
            merchPayTransInfo.setNeedQueryAccountBalance(Boolean.TRUE);
        }

        // 收款人信息
        MerchPayPayeeInfo merchPayPayeeInfo = new MerchPayPayeeInfo();
        merchPayPayeeInfo.setPayeeCardNo(merchPayForm.getCardNo());
        merchPayPayeeInfo.setPayeeBankName(merchPayForm.getPayeeBankName());
        merchPayPayeeInfo.setPayeeBankFullname(merchPayForm.getPayeeBankFullname());
        merchPayPayeeInfo.setPayeeCardType(merchPayForm.getCardType());
        if (!Objects.isNull(merchPayForm.getPayeeAccountTypeEnum())) {
            merchPayPayeeInfo.setPayeeAccountTypeEnum(merchPayForm.getPayeeAccountTypeEnum());
        }
        merchPayPayeeInfo.setPayeeBankAssociatedCode(merchPayForm.getPayeeBankAssociatedCode());
        merchPayPayeeInfo.setPayeeBankAddress(merchPayForm.getPayeeBankAddress());
        merchPayPayeeInfo.setPayeeCity(merchPayForm.getCrtcty());
        merchPayPayeeInfo.setPayeeProvince(merchPayForm.getCrtpvc());
        merchPayPayeeInfo.setPayeeName(merchPayForm.getName());
        merchPayPayeeInfo.setPayeeBankType(merchPayForm.getPayeeBankType());
        merchPayApplyInput.setMerchPayPayeeInfo(merchPayPayeeInfo);

        // 付款人信息
        MerchPayPayInfo merchPayPayInfo = new MerchPayPayInfo();
        merchPayPayInfo.setPayAccountNo(merchPayForm.getPayAccnbr());
        merchPayPayInfo.setPayAccName(merchPayForm.getPayAccName());
        merchPayPayInfo.setPayDbtbbk(merchPayForm.getDbtbbk());
        merchPayPayInfo.setPayBankCode(merchPayForm.getPayBankCode());
        merchPayPayInfo.setPayBankFullName(merchPayForm.getPayBankFullName());
        merchPayApplyInput.setMerchPayPayInfo(merchPayPayInfo);

        return merchPayApplyInput;
    }

    /**
     * WechatTransferReq to MerchPayApplyInput
     *
     * @param wechatTransferReq
     * @return
     */
    public static MerchPayApplyInput mapWechatTransferReq2This(WechatTransferReq wechatTransferReq) {
        MerchPayApplyInput merchPayApplyInput = new MerchPayApplyInput();
        // 用户信息
        MerchPayUserInfo merchPayUserInfo = new MerchPayUserInfo();
        merchPayUserInfo.setUid(wechatTransferReq.getUid());
        merchPayUserInfo.setCertificateNo(wechatTransferReq.getOpenId());
        merchPayUserInfo.setCertificateType(CertificateType.WECHAT_OPENID);
        merchPayUserInfo.setName(wechatTransferReq.getReUserName());
        merchPayApplyInput.setMerchPayUserInfo(merchPayUserInfo);

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = new MerchPayTransInfo();
        merchPayTransInfo.setBizCode(wechatTransferReq.getBizCode());
        merchPayTransInfo.setBizSerial(wechatTransferReq.getBizSerial());
        merchPayTransInfo.setAmount(Long.valueOf(wechatTransferReq.getAmount()));
        merchPayTransInfo.setAccountTypeEnum(AccountTypeEnum.TO_P);
        merchPayTransInfo.setRemark(wechatTransferReq.getDesc());
        merchPayTransInfo.setTransactionChannelSource(wechatTransferReq.getTransactionChannelSource());
        merchPayApplyInput.setMerchPayTransInfo(merchPayTransInfo);

        // 收款人信息
        MerchPayPayeeInfo merchPayPayeeInfo = new MerchPayPayeeInfo();
        merchPayPayeeInfo.setPayeeName(wechatTransferReq.getReUserName());
        merchPayApplyInput.setMerchPayPayeeInfo(merchPayPayeeInfo);
        return merchPayApplyInput;
    }

}
