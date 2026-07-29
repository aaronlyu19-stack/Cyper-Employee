package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 轻资产试算历史记录
 *
 * @author: chenjingxuan
 * @date: 2025-11-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightAssetTrialHistoryBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 借款生命周期token
     */
    private String loanLifeToken;

    /**
     * 最后一次试算成功的资方产品ID
     */
    private String lastSuccessBankAndAssetId;

    /**
     * 轻资产资方卡片试算列表
     */
    private List<TrialRecord> trialHistoryList;

    /**
     * 试算记录
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrialRecord {

        /**
         * 是否已试算
         */
        private Boolean calculated;

        /**
         * 资方编码
         */
        private String assetBank;

        /**
         * 资金包
         */
        private String bankAndAssetId;

        /**
         * 错误码（试算成功时为null）
         */
        private String errorCode;

        /**
         * 试算本金（分）
         */
        private Integer trialAmount;

        /**
         * 试算分期数
         */
        private Integer trialStage;
    }
}
