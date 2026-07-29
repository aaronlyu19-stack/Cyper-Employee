package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：默认还款卡页面信息查询返回
 * @date 6/6/23 3:56 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardPageQueryResp {

    private String cardId;

    /**
     * 是否还呗默认卡
     */
    private Boolean hbDefault;

    /**
     * 是否还享花默认卡
     */
    private Boolean enjoyPayDefault;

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

    /**
     * 银行logo
     */
    private String bankLogo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 卡号后四位
     */
    private String shortCardNo;

    /**
     * 当前银行卡绑定手机号
     */
    private String mobile;

    /**
     * 资方默认卡信息
     */
    private List<AssetDefault> assetDefaultCardList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetDefault {

        /**
         * 资方bank
         */
        private String assetBank;

        /**
         * 资方机构id
         */
        private String assetId;

        /**
         * 是否资方默认卡
         */
        private Boolean defaultCard;

        /**
         * 资方银行名称
         */
        private String bankName;

    }

}
