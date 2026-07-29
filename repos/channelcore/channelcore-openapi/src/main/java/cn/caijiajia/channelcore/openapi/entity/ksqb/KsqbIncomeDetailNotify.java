package cn.caijiajia.channelcore.openapi.entity.ksqb;

import lombok.*;

import java.util.List;

/**
 * 收益明细
 * @author wuxiaoxing
 * @date 2024/5/15 14:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbIncomeDetailNotify {

    /**
     * 日期
     * yyyy-MM-dd
     */
    private String incomeDate;

    /**
     * 收益（单位分）
     */
    private List<IncomeDetail> incomeDetailList;

    /**
     * 明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncomeDetail {
        /**
         * 收益（单位分）
         */
        private Long incomeFen;
        /**
         * 收益，时间戳
         */
        private Long incomeTime;
        /**
         * 机构侧授信信息编号
         */
        private String institutionCreditContractNo;
        /**
         * 机构侧借款申请单号
         */
        private String institutionLoanApplyNo;
        /**
         * 期次
         */
        private Integer currentPeriod;
    }
}
