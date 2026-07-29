package cn.caijiajia.hbloandeal.bo.limit;

import cn.caijiajia.lendengine.common.bo.AssetBank;
import cn.caijiajia.lendengine.common.bo.StageBo;
import lombok.*;

import java.util.List;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-12 10:38
 * @Description: 资方借款限额信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetLendLimitInfo {

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 可用额度
     */
    private Integer availableLimit;

    /**
     * 资方列表
     */
    private List<AssetBank> assetBanks;

    /**
     * 分期列表
     */
    private List<StageBo> stageBos;

    private String bankInfoToken;

    /**
     * 当前试算分期
     * */
    private Integer currentStage;

}
