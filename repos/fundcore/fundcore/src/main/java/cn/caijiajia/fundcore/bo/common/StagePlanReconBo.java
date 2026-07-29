package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.*;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StagePlanReconBo {
    /**
     * 借据号（资方）
     */
    private String loanNo;

    /**
     * 还款计划列表
     */
    private List<StagePlanBo> plans;
    /**
     * 还款状态
     */
    private TransResultStatus transStatus;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanBo {

        /**
         * 还款期号
         */
        private Integer stageNo;

        /**
         * 总期数
         */
        private Integer totalStage;

        /**
         * 还款日期
         */
        private Date repayDate;

        /**
         * 资方还款计划明细
         */
        private String extraParams;
    }
}
