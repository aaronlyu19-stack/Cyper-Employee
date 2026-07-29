package cn.caijiajia.payment.service.common.paychannel.wechat.constants;

import cn.caijiajia.payment.common.constant.PayGwAppId;
import cn.caijiajia.payment.service.common.egress.constants.WeChatEgressPath;
import cn.caijiajia.payment.service.common.egress.egresschannelapi.IEgressChannelApi;
import lombok.Getter;

import java.util.function.UnaryOperator;

/**
 * @author liMingLiang
 * @date 2019/10/28
 */
public enum WeChatEgressApi implements IEgressChannelApi {
    /**
     * weChatEgressApi
     */
    REFUND("退款", WeChatEgressPath::refund),
    // 接口文档：https://pay.weixin.qq.com/wiki/doc/api/tools/mch_pay.php?chapter=14_2
    TRANSFER("企业付款到零钱", WeChatEgressPath::transfer),
    TRANSFER_RESULT("企业付款到零钱结果查询", WeChatEgressPath::transferResult),
    ;

    @Getter
    private final String apiDesc;

    /**
     * egress路径获取器
     */
    private final UnaryOperator<String> egressPath;

    WeChatEgressApi(String apiDesc, UnaryOperator<String> egressPath) {
        this.apiDesc = apiDesc;
        this.egressPath = egressPath;
    }

    @Override
    public PayGwAppId getPayGwAppId() {
        return PayGwAppId.WECHAT_PAY;
    }


    @Override
    public String egressPath(String merchantId) {
        return egressPath.apply(merchantId);
    }
}
