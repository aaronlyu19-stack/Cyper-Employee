package cn.caijiajia.repayfront.repository.auditpolicy.po;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.Data;
import lombok.Getter;

import java.util.List;

@Data
public class FeatureLable {

    /**
     * 多条件时关联关系是否是并且，and为true，or为false
     * 只能有一种存在。杨洁已确认。
     */
    private Boolean flagIsAnd;

    /**
     * 值，根据InputType，如果需要传值的话，则该值不能为空
     */
    private List<FeatureData> featureDataList;

    @Data
    public static class FeatureData {
        private String featureKey;
        private Object featureValue;
        private RelationType relationType;

    }

    public static enum RelationType {
        EQUAL("等于"),
        NOT_EQUAL("不等于"),
        GREATER_THAN("大于"),
        LESS_THAN("小于"),
        GREATER_THAN_OR_EQUAL("大于等于"),
        LESS_THAN_OR_EQUAL("小于等于");

        @Getter
        private String caption;
        RelationType(String caption) {
            this.caption = caption;
        }

        public static boolean isStringRelationType(RelationType value) {
            return isStringRelationType(value.name());
        }
        public static boolean isStringRelationType(String value) {
            return EQUAL.name().equals(value) || NOT_EQUAL.name().equals(value);
        }
    }
}