package cn.caijiajia.repayfront.common.resp.feature;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Feature 查询响应
 *
 * @author repayfront-dev
 * @since 2026-03-04
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureQueryResp {

    /**
     * 特征列表
     */
    private List<FeatureMeta> list;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 特征元数据
     */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FeatureMeta {

        /**
         * 特征Key
         */
        private String featureKey;

        /**
         * 特征类型
         */
        private String featureType;

        /**
         * 特征名称
         */
        private String featureName;

        /**
         * 域Code
         */
        private String domainCode;

        /**
         * 来源类型
         */
        private String sourceType;

        /**
         * 特征Code
         */
        private String featureCode;

        /**
         * 特征描述
         */
        private String desc;

        /**
         * 别名Key
         */
        private String aliasKey;

        /**
         * 组Code
         */
        private String groupCode;
    }
}