package cn.caijiajia.payment.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 字典编码枚举类
 * <p>
 * 本枚举类维护业务类型、支付渠道、子业务类型在字典编码的配置映射关系
 * 当有新增的业务类型、支付渠道、子业务类型时，定义出一级父类条目编码后，
 * 那么当前业务下的产出需要维护一套字典映射时，就可以在这个一级父类条目下新增不同场景下的产出。
 * 比如要维护渠道返回code与接口需要的hbCode，就可以在此一级父类条目下维护不同场景的code与hbCode关系。
 *
 * 使用方法及建议：为区分出同一渠道不同的api接口返回的code相同但意义不同的情况，subBizType（子业务类型）强烈建议
 * 使用简短的驼峰命名，且不包含下划线
 * 调用字典api方法
 * @see cn.caijiajia.dict.starter.DictClient#getDictItem(String code, String itemCode)
 * 其中code为 {@link cn.caijiajia.payment.common.constant.DictCodeEnum#subBizType}+"_"+"渠道返回的code"；
 * itemCode为 {@link cn.caijiajia.payment.common.constant.DictCodeEnum#dictKey}
 *
 *
 * @version 1.0.0
 * @date 2021/11/6
 */
@Getter
@AllArgsConstructor
public enum DictCodeEnum {
    BFB_ONE_CLICK_BIND_BANK_LIST(PayChannelEnum.BAIDUFULLCARDPAY, SignCardTypeEnum.ONE_CLICK_BIND.name(),
            "supportBankList",
            "bfbOneClickBindSupportBankList", "百付宝一键绑卡获取银行支持列表",
            "PAYMENT_BIND_CARD_HB_CODE", "绑卡的hbCode"),
    BFB_ONE_CLICK_BIND_SIGN_PARAMS(PayChannelEnum.BAIDUFULLCARDPAY, SignCardTypeEnum.ONE_CLICK_BIND.name(),
            "signParams",
            "bfbOneClickBindSignParams", "百付宝一键绑卡跳转银行",
            "PAYMENT_BIND_CARD_HB_CODE", "绑卡的hbCode"),
    BFB_ONE_CLICK_BIND_SIGN_RESULT(PayChannelEnum.BAIDUFULLCARDPAY, SignCardTypeEnum.ONE_CLICK_BIND.name(),
            "signResult",
            "bfbOneClickBindSignResult", "百付宝一键绑卡查询签约结果",
            "PAYMENT_BIND_CARD_HB_CODE", "绑卡的hbCode"),
    YEEPAY_BATCH_SIGN_CARD(PayChannelEnum.YEEPAY,"BATCH_SIGN_CARD","downloadResult","yeePayBatchSignResult","易宝导卡结果查询",
            "PAYMENT_BIND_CARD_HB_CODE",
            "绑卡的hbCode"),
    ;

    /**
     * 支付渠道
     */
    private PayChannelEnum payChannel;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 子业务类型
     */
    private String subBizType;

    /**
     * 当前支付渠道的绑卡业务的条目编码
     */
    private String itemCode;

    /**
     * 字典条目说明
     */
    private String itemCaption;
    /**
     * 当前支付渠道的绑卡业务所属的字典编码
     */
    private String dictKey;

    /**
     * 字典名称
     */
    private String dictName;

    /**
     * 找到维护某个渠道上业务的字典配置
     * @param bizType 业务类型
     * @param payChannel 支付渠道
     * @param subBizType 子业务类型
     * @return 字典配置
     */
    public static DictCodeEnum getDictItemCode(String bizType, PayChannelEnum payChannel, String subBizType) {
        if (StringUtils.isAnyBlank(bizType, subBizType) || payChannel == null) {
            return null;
        }
        for (DictCodeEnum dictCodeEnum : values()) {
            if (Objects.equals(bizType, dictCodeEnum.getBizType()) && Objects.equals(payChannel, dictCodeEnum.getPayChannel())
                    && Objects.equals(subBizType, dictCodeEnum.getSubBizType())) {
                return dictCodeEnum;
            }
        }
        return null;
    }

}
