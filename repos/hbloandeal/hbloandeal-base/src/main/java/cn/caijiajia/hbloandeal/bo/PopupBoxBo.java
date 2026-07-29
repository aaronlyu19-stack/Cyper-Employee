package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 弹窗信息配置
 *
 * @author 黄昊
 * @date 2024/9/3 3:33 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PopupBoxBo {

    /**
     * 是否禁用弹出
     */
    private Boolean popup = false;

    /**
     * 弹窗的文案提示
     */
    private String popupTips;

    /**
     * 弹窗内容补充说明的文案
     */
    private List<ExplainBo> explainText;

    /**
     * 多长时间内不弹 单位：天
     * 比如用户操作30日内不弹出
     */
    private Integer popupCycle;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ExplainBo {

        /**
         * 标题
         */
        private String title;

        /**
         * 内容
         */
        private List<String> content;

    }


}
