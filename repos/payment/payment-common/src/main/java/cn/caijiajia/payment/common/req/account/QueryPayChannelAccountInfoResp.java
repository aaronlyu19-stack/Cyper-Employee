package cn.caijiajia.payment.common.req.account;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryPayChannelAccountInfoResp {

    private List<AccountInfo> accountInfoList = Lists.newArrayList();

    @Setter
    @Getter
    public static class AccountInfo {

        /**
         * 支付渠道
         */
        private String payChannel;

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 账户余额
         */
        private Long balance;

        /**
         * 商户信息从支付渠道查询成功后update_at
         * 作用：后续可根据此字段判断缓存中的值是否更新
         */
        private Date successUpdateAt;

        /**
         * 同步状态
         */
        private TransResultStatus status;

        /**
         * 同步时间
         */
        private Date updateAt;
    }

}
