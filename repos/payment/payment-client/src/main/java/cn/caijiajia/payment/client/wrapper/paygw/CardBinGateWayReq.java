package cn.caijiajia.payment.client.wrapper.paygw;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;

/**
 * 银联卡bin查询请求参数
 *
 * @date 2021-09-24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
public class CardBinGateWayReq extends BaseGateWayRequest {

    /**
     * 和渠道方交互参数
     */
    private ThirdChannelForm thirdChannelForm;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ThirdChannelForm{
        /**
         * 银行卡号
         */
        private String cardNo;

        /**
         * 交易日期
         */
        private Date orderDate;

        /**
         * 最大 32 位数字的订单号
         */
        private String thirdPartyMerchSerial;

        /**
         * 商户号
         */
        private String merchId;

    }
}
