package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoan4CmsFeignClient;
import cn.caijiajia.hbloandeal.cms.UserLimitStatsInfo;
import cn.caijiajia.hbloandeal.contants.AssetTypeEnum;
import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.service.limit.LightLimitSyncService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

/**
 * 根据资产类型（重资产、轻资产、轻重资产）获取用户额度
 *
 * @author Terry
 * @date 2019/11/13
 */
@Service
public class CMSUserLimitService {
    private static final String MICROCREDIT_LV1_BIZ_TYPE = "HB_MICROCREDIT_LV1";

    @Autowired
    private RiskaccountengineFeignClient riskaccountengineFeignClient;

    @Autowired
    private CampaignLoan4CmsFeignClient campaignLoanFeignClient;

    @Autowired
    private LightLimitSyncService lightLimitSyncService;

    public UserLimitStatsInfo getUserLimitStatsInfo(String uid, AssetTypeEnum assetsType) {
        if (StringUtils.isEmpty(uid)) {
            return new UserLimitStatsInfo();
        }
        lightLimitSyncService.notifySyncLightAssetsLimits(uid);
        if (AssetTypeEnum.HEAVY_ASSET.equals(assetsType) || assetsType == null) {
            // 重资产额度
            ArrayList<String> businessTypes = new ArrayList<>(Collections.singletonList(MICROCREDIT_LV1_BIZ_TYPE));
            List<GetLimitResp> limitRespList = riskaccountengineFeignClient.listLimits(uid, businessTypes, false);
            OptionalInt availableLimitOptional = limitRespList.stream().mapToInt(GetLimitResp::getRiskAvailableAcl).findFirst();
            int availableLimit = availableLimitOptional.isPresent() ? availableLimitOptional.getAsInt() : 0;
            String formattedAvailableLimit = TradeUtils.decimalFormatFromFen(availableLimit);
            return UserLimitStatsInfo.builder().totalAvailableLimit(formattedAvailableLimit).build();
        } else if (AssetTypeEnum.LIGHT_ASSET.equals(assetsType)) {
            // 轻资产额度
            CommonResp lightAssetLimitByUid = campaignLoanFeignClient.getLightAssetLimitByUid(uid);
            return UserLimitStatsInfo.builder().lightTotalAvailableLimit(lightAssetLimitByUid.getData().toString()).build();
        } else {
            // 总额度
            CommonResp allAssetLimitByUid = campaignLoanFeignClient.getAllAssetLimitByUid(uid);
            return UserLimitStatsInfo.builder().lightAndHeavyAvailableLimit(allAssetLimitByUid.getData().toString()).build();
        }
    }
}
