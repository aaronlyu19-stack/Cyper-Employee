package cn.caijiajia.payment.bo.allinpay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfoQueryRespBo {

    @JSONField(name = "ACNODE")
    private AcNode acNode;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AcNode {
        /**
         * 账户号
         */
        @JSONField(name = "ACCTNO")
        private String accountNo;
        /**
         * 账户名
         */
        @JSONField(name = "ACCTNAME")
        private String accountName;
        /**
         * 余额
         */
        @JSONField(name = "BALANCE")
        private Long balance;
        /**
         * 可用余额
         */
        @JSONField(name = "USABLEBAL")
        private Long usableBalance;
        /**
         * 是否允许提现
         */
        @JSONField(name = "WITHDRAW")
        private Integer withdrawJudge;
    }
}
