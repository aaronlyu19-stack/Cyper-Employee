package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 代扣预提交
 *
 * @date 2021-08-31 10:29
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreUserPayBo {

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @NotBlank(message = "uid不能为空")
    private String uid;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "amount 金额不能为空")
    @Min(value = 1, message = "金额不能小于1")
    private Long amount;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    /**
     * 渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 渠道维度下，支付场景比如，ALIPAY 下根据场景不一致又分为：ALIPAY_SDK 和 ALIPAY_API
     */
    private ThirdPartyChannel realChannel;

    /**
     * 预还款申请时间
     */
    private Date preUserPayApplyTime;

    /**
     * 和渠道方交互流水号
     */
    private String thirdPartyMerchSerial;

    /**
     * 商户号
     */
    private String thirdPartyMerchId;

    /**
     * 渠道方回调url
     */
    private String thirdPartyNotifyUrl;

    /**
     * 从外部 app 回跳到某个 url
     */
    private String thirdPartyReturnUrl;

    /**
     * app 支付时订单主题
     */
    private String subject;

    /**
     * 交易渠道来源
     */
    private String transactionChannelSource;

    /**
     * 分账信息
     */
    private List<MulShareInfo> mulShareInfoList;

    /**
     * appId by 和商户号同一个维度（一个商户号对应一个appId）
     */
    private String thirdPartyAppId;

    /**
     * 请求来源 ParameterThreadLocal.getRequestChannel()
     */
    private String requestChannel;

    private String clientIp;

    /**
     * 用户在商户appid下的唯一标识
     */
    private String openid;

    /**
     * 描述
     */
    private String remark;

    /**
     * 交易类型
     * 使用场景：微信SDK支付
     */
    private String tradeType;

    /**
     * 订单过期时间，单位：分钟
     */
    private int timeoutTimeInterval;

    /**
     * 微信md5 key
     */
    private String md5Key;

    /**
     * 代扣交易明细: List<TransDetailBo>
     *    兼容老的微信还款逻辑，交易明细，后续可废弃
     */
    private String transDetail;

    /**
     * 证件号码
     */
    private String certificateNo;

    /**
     * 证件类型
     */
    private CertificateType certificateTypeEnum;

    /**
     * personas系统中用户姓名
     */
    private String userNamePersonas;

    /**
     * 主体
     */
    private EntityTypeEnum entityTypeEnum = EntityTypeEnum.SH;

    /**
     * 请求，app还是h5
     */
    private String os;

    /**
     * 内部订单号
     */
    private String orderNo;

    /**
     * ThirdPayParamsForm 转换 成 ThirdPayParamsForm
     *
     * @param thirdPayParamsForm
     */
    public void thirdPayParamsForm2PreUserPaySubmitBo(ThirdPayParamsForm thirdPayParamsForm) {
        setBizSerial(thirdPayParamsForm.getBizSerial());
        setBizCode(thirdPayParamsForm.getBizCode());
        setAmount((new BigDecimal(thirdPayParamsForm.getTotalAmount()).multiply(new BigDecimal(100))).longValue());
        JSONObject jsonObject = JSON.parseObject(thirdPayParamsForm.getPassbackParams());
        setUid(jsonObject.getString("uid"));
        setTransactionChannelSource(thirdPayParamsForm.getTransactionChannelSource());
        setSubject(thirdPayParamsForm.getSubject());
        setMulShareInfoList(fullMulShareInfo(getAmount(), thirdPayParamsForm.getMulShareInfoList()));
        setClientIp(thirdPayParamsForm.getClientIp());
        setOpenid(thirdPayParamsForm.getOpenid());
        setTradeType(thirdPayParamsForm.getTradeType());
    }

    /**
     * 完善分账信息
     * 支付宝 笔笔分账，即使 re 告诉 payment 不需要分账 payment 也会默认分到数禾商户号中
     *
     * @param totalAmount
     * @param mulShareInfoList
     * @return
     */
    private List<MulShareInfo> fullMulShareInfo(Long totalAmount, List<MulShareInfo> mulShareInfoList) {

        List<MulShareInfo> fullMulShareInfoList = mulShareInfoList;
        if (CollectionUtils.isEmpty(mulShareInfoList)) {
            fullMulShareInfoList = Lists.newArrayList();
        }

        // 计算数禾分账金额
        int shareAmount = fullMulShareInfoList.stream().mapToInt(MulShareInfo::getShareAmount).sum();
        int hbAmount = totalAmount.intValue() - shareAmount;
        if (hbAmount < 0) {
            throw new CjjServerException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_SELF_AMOUNT_ERROR.getCode(), ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_SELF_AMOUNT_ERROR.getMsg());
        }

        // 分账信息中追加 数禾分账信息
        MulShareInfo hbShareInfo = MulShareInfo.builder()
                .shareCode(ShareCodeEnum.HB.name())
                .shareAmount(hbAmount)
                .build();
        fullMulShareInfoList.add(hbShareInfo);

        return fullMulShareInfoList;
    }
}
