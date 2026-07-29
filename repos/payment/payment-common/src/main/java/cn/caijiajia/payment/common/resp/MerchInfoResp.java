package cn.caijiajia.payment.common.resp;

import lombok.*;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchInfoResp {
    /**
     * 主题
     */
    private String merchantSubject;

    /**
     * 分账商户号信息
     */
    private List<ShareMerchShare> shareMerchShareList;

    @Setter
    @Getter
    public static final class ShareMerchShare {

        /**
         * 分账商户号
         */
        private String merchId;

        /**
         * 主题
         */
        private String merchantSubject;

        /**
         * 分账金额（金额单位：分）
         */
        private Long amount;

        /**
         * 分账业务类型，资方、三方
         * 参考: {@link cn.caijiajia.payment.common.constant.ShareCodeEnum}
         */
        private String shareCode;

    }
}
