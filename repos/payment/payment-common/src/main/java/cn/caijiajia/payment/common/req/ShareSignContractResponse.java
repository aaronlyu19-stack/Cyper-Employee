package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 共享协议签约记录请求
 *
 * @author GengZhuozhuo
 * @date 2020-09-13
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShareSignContractResponse {

    /**
     * 共享结果，{@link TransResultStatus}
     * 批量保存时 result = FAILED：部分成功部分失败，全部失败，具体情况需进一步看明细
     */
    private String result;

    /**
     * 共享结果
     */
    private List<SignContractInfo> signContractInfoList;

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class SignContractInfo {

        /**
         * 卡号
         */
        private String cardNo;

        /**
         * 协议签约渠道，对应枚举值：BAOFOOPAY、ALLINPAY、KUAIQIANPAY、LIANLIANPAY
         * {@link ThirdPartyChannel}
         */
        private String thirdPartyChannel;

        /**
         * 单调共享结果，{@link TransResultStatus}
         * 批量保存时 result = FAILED：共享失败
         */
        private String result;

        /**
         * 失败原因描述，支付渠道原始
         */
        private String thirdPartyMessage;
    }
}
