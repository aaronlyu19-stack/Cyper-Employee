package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-05-28
 */
@Data
public class BankForDeductBaseConfig {

    private Map<String, BankNameComponent> bankNameMap;

    @Data
    public static class BankNameComponent {

        /**
         * 唯一Id
         */
        private String id;

        /**
         * 拆分扣款金额
         */
        private Long splitDeductAmount;
    }
}
