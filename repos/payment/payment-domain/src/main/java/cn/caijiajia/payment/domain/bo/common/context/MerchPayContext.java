package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 转账业务流上下文
 *
 * @date 2021-09-01 10:13
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayContext {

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
     * 渠道配置信息
     */
    private ChannelInfoBo channelInfoBoFullParam;

    public static MerchPayApplyContext mapMerchPayApplyInput2This(MerchPayApplyInput merchPayApplyInput) {
        MerchPayApplyContext merchPayApplyContext = new MerchPayApplyContext();
        
        // 用户信息
        merchPayApplyContext.setMerchPayUserInfo(merchPayApplyInput.getMerchPayUserInfo());
        // 交易信息
        merchPayApplyContext.setMerchPayTransInfo(merchPayApplyInput.getMerchPayTransInfo());
        // 收款信息
        merchPayApplyContext.setMerchPayPayeeInfo(merchPayApplyInput.getMerchPayPayeeInfo());
        // 付款信息
        merchPayApplyContext.setMerchPayPayInfo(merchPayApplyInput.getMerchPayPayInfo());

        return merchPayApplyContext;
    }

}
