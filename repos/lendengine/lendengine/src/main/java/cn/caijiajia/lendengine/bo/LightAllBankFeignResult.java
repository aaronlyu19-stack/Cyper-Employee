package cn.caijiajia.lendengine.bo;

import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.fundwall.common.bo.AvailableStageBo;
import cn.caijiajia.fundwall.common.bo.FeatureCreditInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 轻资产资方信息查询结果 BO
 *
 * @author gyk
 * @date 2024/11/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightAllBankFeignResult {

    /**
     * 授信准入结果 (旧接口)
     */
    private Map<String, String> creditAccessResult;

    /**
     * 授信信息结果 (旧接口)
     * key: assetId, value: CreditInfoMsg
     */
    private Map<String, CreditInfoMsg> creditInfoResult;

    /**
     * 期数信息结果 (旧接口)
     * key: assetId, value: List<GetAvailableStagesResp>
     */
    private Map<String, List<GetAvailableStagesResp>> stageInfoResult;

    /**
     * 当前授信信息结果 (新接口 queryCurrentLightAssetCreditInfo)
     * key: assetId, value: 授信详情
     */
    private Map<String, FeatureCreditInfoBo> currentCreditInfoResult;

    /**
     * 轻资产可用期数结果 (新接口 getLightAssetAvailableStages)
     * key: assetId, value: 可用期数信息
     */
    private Map<String, AvailableStageBo> lightStagesResult;
}