package cn.caijiajia.hbloandeal.bo.legacy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FunctionInfoConfig {

    private RaiseCreditConfig raiseCreditConfig;

    private HbPendRepayConfig hbPendRepayConfig;

    private TransLogConfig transLogConfig;

    private AmountDetailsConfig amountDetailsConfig;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RaiseCreditConfig{
        private String title;
        private String canRaiseCreditStatus;
        private String canNotRaiseCreditStatus;
        private String jumpUrl;
        private String logoUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HbPendRepayConfig{
        private String title;
        private Map<String,String> statusMap;
        private String jumpUrl;
        private String logoUrl;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransLogConfig{
        private String title;
        private String jumpUrl;
        private String logoUrl;
    }
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AmountDetailsConfig{
        private String title;
        private String jumpUrl;
        private String logoUrl;
    }
}
