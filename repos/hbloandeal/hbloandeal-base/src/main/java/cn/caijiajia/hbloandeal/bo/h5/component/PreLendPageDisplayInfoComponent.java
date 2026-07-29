package cn.caijiajia.hbloandeal.bo.h5.component;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 预提交页主体信息组件
 *
 * @author hh～～
 * @date 2022/3/1 下午4:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendPageDisplayInfoComponent extends ComponentBaseInfo {

    private PreLendPageDisplayInfoComponentData componentData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PreLendPageDisplayInfoComponentData {

        private String title;

        private List<TabBaseInfo> content;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AccountData {

        /**
         * 借款金额
         */
        private TabBaseInfo lendAmt;

        /**
         * 借款期限
         */
        private TabBaseInfo lendStage;

        /**
         * 还款方式
         */
        private TabBaseInfo repayType;

        /**
         * 首次还款日
         */
        private TabBaseInfo firstRepayDate;

        /**
         * 日利率
         */
        private TabBaseInfo dayRatio;

        /**
         * 年利率
         */
        private TabBaseInfo yearRatio;

        /**
         * 总利息
         */
        private TabBaseInfo totalRatio;

        /**
         * 收款账户
         */
        private TabBaseInfo collectionAccount;

        /**
         * 起止时间
         */
        private TabBaseInfo startEndTime;

        /**
         * 还款日
         */
        private TabBaseInfo repayDay;

        /**
         * 借款用途
         */
        private TabBaseInfo lendPurpose;

        /**
         * 放款机构
         */
        private TabBaseInfo lendOrganization;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TabBaseInfo {

        private String keyWord;

        private String key;

        private String value;

        private String tips;

    }
}
