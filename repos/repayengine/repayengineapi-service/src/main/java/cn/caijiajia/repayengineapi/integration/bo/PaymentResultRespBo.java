package cn.caijiajia.repayengineapi.integration.bo;

import cn.caijiajia.payment.common.resp.MerchInfoResp;
import lombok.*;

import java.util.List;

/**
 * 支付结果对象
 *
 * @author: wuqingwu
 * @create: 2025/05/28 20:28
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultRespBo {
    private Integer code;
    private String message;
    private String deductResult;
    private String merchSerial;
    private String thirdPartyChannel;
    private String thirdPartySerial;
    private String merchId;

    private ShareInfo shareInfo;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShareInfo{
        private String merchantSubject;
        private List<SubShareInfo> subShareInfos;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubShareInfo{
        private String shareCode;
        private String merchId;
        private String merchantSubject;
        private Long amount;
    }
}
