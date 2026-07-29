package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款试算页借款金额组件内容
 *
 * @author hh～～
 * @date 2022/2/28 上午9:52
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendTrialPageLendAmtComponent extends ComponentBaseInfo {


    private LendAmtInfo componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendAmtInfo{

        /**
         * 组件栏的keymane
         */
        private String keyName;

        /**
         * 正常借款范围提示
         */
        private String normalTips;

        /**
         * 最低借款提示
         */
        private String lowerLimitTips;

        /**
         * 最高借款提示
         */
        private String upperLimitTips;

        /**
         * 最小金额
         */
        private Integer minLimit;

        /**
         * 最大金额
         */
        private Integer maxLimit;

        /**
         * 单位（比如必须是100整数）
         */
        private Integer unit;

        /**
         * 借款金额
         */
        private Integer value;
    }

}
