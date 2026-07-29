package cn.caijiajia.hbloandeal.bo.legacy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetailInfoConfig {

    private BtConfig btConfig;

    private CtConfig ctConfig;

    private CashConfig cashConfig;

    private HlConfig hlConfig;

    private String respTip;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BtConfig{
        private String title;
        private String describeInfo;
        private String zycfcDlDescribeInfo;
        private String zycfcDlPopInfo;
        private String zycfcWfDescribeInfo;
        private String zycfcWfPopInfo;
        //同时有提前花和提钱付账户
        private String zycfcDescribeInfo;
        private String zycfcPopInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CtConfig{
        private String title;
        private String describeInfo;
        private String tempLimitInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CashConfig {
        private String title;
        private String describeInfo;
        private String zycfcDlDescribeInfo;
        private String zycfcDlPopInfo;
        private String zycfcWfDescribeInfo;
        private String zycfcWfPopInfo;
        //同时有提前花和提钱付账户
        private String zycfcDescribeInfo;
        private String zycfcPopInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HlConfig {
        private String title;
        private String describeInfo;
        private String zycfcWfDescribeInfo;
        private String zycfcWfPopInfo;
        private String zycfcWfPopNoDateInfo;
    }
}
