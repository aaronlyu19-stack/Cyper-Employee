package cn.caijiajia.fundcore.bo.cutline.focusloan;

import lombok.*;

import java.util.Map;

/**
 * 风险贷前授信审核结果对象
 * @author chenyeting
 * @date 20230609
 */
@Getter
@Setter
public class CreditInfoResp {
    /**
     * 用户id
     */
    private String uid;
    private String lawId;
    /**
     * 审核状态
     */
    private String auditStatus;
    /**
     * 错误原因
     */
    private String reason;

    /**
     * 策略结果
     */
    private FundRiskOuts outs;

    /**
     * 系统授信结果
     */
    private FinalResult finalResult;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FundRiskOuts {

        private Map<String, Object> realFacts;

        /**
         * 人工审核结果
         */
        private Map<String, Object> manualResult;

        /**
         * 系统审核结果
         */
        private Map<String, Object> finalResult;

    }

    @Getter
    @Setter
    public static class FinalResult {
        /**
         * 额度
         */
        private String limit;
        /**
         * 过期时间 根据不同账户会没有过期时间
         */
        private String expireDay;
    }
}
