package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryPayResultResponse extends DefaultResponseBody {

        /**
         * 机构客户号
         */
        private String customerId;
        /**
         * 机构权益订单 ID
         */
        private String instPrimeOrderId;

        /**
         * 机构侧支付/退款流水号
         */
        private String instPayNo;
        /**
         * 业务类型：1-扣款 2-退款
         */
        private Integer bizOrderType;
        /**
         * 总金额（单位：分）
         */
        private Long amount;
        /**
         * 分账金额（单位：分）
         */
        private Long profitAmount;

        /**
         * 支付状态：1-支付中、2-成功、3-失败
         */
        private Integer status;
        /**
         * 支付时间
         */
        private String payTime;
        /**
         * 用户支付/退款账户信息，
         */
        private DxmQueryPayResultResponse.PayAccount payAccount;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayAccount implements Serializable {
        /**
         * 银行卡号
         */
        private String bankcard;
        /**
         * 银行名称
         */
        private String bankName;
        /**
         * 银行编码
         */
        private String bankcode;
    }

}
