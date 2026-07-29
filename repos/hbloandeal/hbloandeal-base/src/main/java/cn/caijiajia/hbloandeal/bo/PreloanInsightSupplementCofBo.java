package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：预借款洞察补件配置bo
 * @date 2/13/23 11:27 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreloanInsightSupplementCofBo {

    /**
     * 补件列表tab 标题
     */
    private String title;

    /**
     * 补件列表tab 提示文案
     */
    private String tips;

    /**
     * 补件列表tab 小图标url
     */
    private String iconUrl;

    /**
     * 补件列表tab 已补件
     */
    private String buttonNameHadSupplement;

    /**
     * 补件列表tab 需补件
     */
    private String buttonNameNeedSupplement;

    /**
     * 补件列表tab 按钮是否可用
     */
    private String buttonAvailable;

    /**
     * 补件列表tab 按钮点击弹窗信息
     */
    private PopUpInfo popUpInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PopUpInfo {

        /**
         * 弹窗标题
         */
        private String title;

        /**
         * 弹窗提示文案
         */
        private String tips;

        /**
         * 左按钮名称
         */
        private String leftButtonName;

        /**
         * 左按钮url
         */
        private String leftButtonUrl;

        /**
         * 右按钮名称
         */
        private String rightButtonName;

        /**
         * 右按钮url
         */
        private String rightButtonUrl;

    }

}
