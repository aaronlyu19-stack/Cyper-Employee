package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款试算页还款方式
 *
 * @author hh～～
 * @date 2022/2/28 上午11:29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageRepayWayComponent extends ComponentBaseInfo {

    private LendTrialPageRepayWayComponentInfo componentData;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendTrialPageRepayWayComponentInfo {

        private String keyName;

        /**
         * 分期还款信息描述基础信息(这个前端无用，配置数据)
         */
        private String repayDescBaseInfo;

        /**
         * 分期还款信息描述基础信息（有保费的情况）(这个前端无用，配置数据)
         */
        private String repayDescBaseInfoWithWarrantyFee;

        /**
         * 还款基数描述信息
         */
        private String repayBaseInfo;

        /**
         * 还款方式列表
         */
        private List<RepayInfo> repayWayList;

        /**
         * 选择了还款方式之后的还款计划列表
         */
        private List<RepayPlanInfo> repayPlanList;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayPlanInfo {

        /**
         * 还款描述
         */
        private String repayDesc;

        /**
         * 期数信息
         */
        private String stageNo;

        /**
         * 还款日期
         */
        private String repayDate;

        /**
         * 金额信息
         */
        private String leftAmountStr;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayInfo {

        /**
         * 还款方式code
         */
        private String repayTypeCode;

        /**
         * 还款方式名称
         */
        private String repayTypeName;

        /**
         * 还款描述
         */
        private String repayDesc;

        /**
         * 是否默认选中
         */
        private Boolean selectDefault;

    }
}
