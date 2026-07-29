package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 代付账户余额同步结果
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayChannelAccountInfoOutput {

    private List<AccountInfo> merchPayChannelAccountInfoList;

    @Setter
    @Getter
    public static class AccountInfo{

        /**
         * 渠道
         */
        private String payChannel;

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 查询状态
         */
        private String queryStatus;

        /**
         * 账户余额
         */
        private Long balance = null;
    }

}
