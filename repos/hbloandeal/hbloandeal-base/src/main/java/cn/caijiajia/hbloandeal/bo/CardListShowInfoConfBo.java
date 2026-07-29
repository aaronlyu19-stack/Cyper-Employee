package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：对该类的描述（该类的功能）
 * @date 6/2/23 2:22 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardListShowInfoConfBo {

    /**
     * 还呗默认卡
     */
    private CornerMark hbDefaultCard;

    /**
     * 还享花默认卡
     */
    private CornerMark enjoyPayDefaultCard;

    private CornerMark needSignCard;

    /**
     * 储蓄卡解绑提示
     */
    private String debitUnbindTips;

    /**
     * 设置还呗还享花默认还款卡提示
     */
    private String hbOrEnjoyPayDefaultCardTips;

    /**
     * 设置资方默认还款卡提示
     */
    private String assetCardTips;

    /**
     * 弹窗拦截提示
     */
    private String interceptTips;

    /**
     * 页面顶部提示
     */
    private String pageTopTips;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CornerMark {

        /**
         * 文案
         */
        private String desc;

        /**
         * 样式
         */
        private String style;
    }
}
