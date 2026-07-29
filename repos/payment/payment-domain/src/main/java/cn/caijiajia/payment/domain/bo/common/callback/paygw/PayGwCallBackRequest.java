package cn.caijiajia.payment.domain.bo.common.callback.paygw;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.http.util.Args;

/**
 * paygw 回调请求参数
 *
 * @date 2021-09-28 14:58
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayGwCallBackRequest {

    /**
     * 报文网关中interface id
     */
    private String interfaceId;

    /**
     * paygw 回调请求报文，不能为空
     */
    private MessageBody messageBody;

    @Setter
    @Getter
    public static class MessageBody {

        /**
         * 交易类型，不能为空
         */
        private TransType transType;

        /**
         * 交易渠道，不能为空
         */
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * 渠道方返回流水号，不能为空
         */
        private String thirdPartyMerchSerial;

        /**
         * 交易结果，不能为空
         */
        private TransResultStatus thirdPartyResult;

        /**
         * 渠道方自己生成的交易流水号，不能为空
         */
        private String thirdPartySerial;

        /**
         * 渠道方返回的描述
         */
        private String thirdPartyMessage;

        /**
         * 支付渠道code
         */
        private String thirdPartyCode;

        /**
         * 使用场景：
         *  支付宝回调
         */
        private String appId;

        /**
         * 协议签约协议号
         */
        private String contractNo;

        /**
         * 扩展字段
         */
        private JSONObject extend;

        /**
         * 回调版本
         */
        private String version;

        /**
         * 关键参数校验
         */
        public void checkParam() {
            Args.notNull(transType, "transType");
            Args.notNull(thirdPartyChannel, "thirdPartyChannel");
            Args.notBlank(thirdPartyMerchSerial, "thirdPartyMerchSerial");
            Args.notNull(thirdPartyResult, "thirdPartyResult");
        }

    }

}
