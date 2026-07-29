package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：试算卡列表构建入参
 * @date 9/7/23 10:43 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrialSchemeCardBuildParamBo {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 资方bank
     */
    private String assetBank;
    /**
     * 资方机构id
     */
    private String assetId;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 借款卡id
     */
    private String lendCardId;
    /**
     * 还款卡id
     */
    private String repayCardId;
    /**
     * 试算场景（业务流程）
     */
    private LendSchemeSceneEnum scene;

    /**
     * 试算调用场景（操作流程）
     */
    private String trialSchemeSubScene;

    /**
     * 借款金额
     */
    private Integer lendAmt;
    /**
     * 借款唯一流水号
     */
    private String loanLifeToken;

    /**
     * 是否只只用储蓄卡
     */
    private Boolean useDebitOnly;

    /**
     * 是否是轻资产资方
     */
    private Boolean lightAsset;

    private String lendScene;
}
