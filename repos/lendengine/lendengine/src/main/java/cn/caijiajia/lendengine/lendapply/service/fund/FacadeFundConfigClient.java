package cn.caijiajia.lendengine.lendapply.service.fund;

import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.client.FundConfigClient;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 包含与资方相关的配置获取逻辑，不应包含借款业务的处理
 *
 * @author limingliang
 */
@Service
public class FacadeFundConfigClient {

    @Autowired
    private FundConfigClient fundConfigClient;

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    /**
     * 资金配置中心已完成指定的资方配置
     */
    public boolean fundConfigComplete(String bank, String assetId) {
        Args.notBlank(bank, "bank 不能为空");
        Args.notBlank(assetId, "assetId 不能为空");

        return fundConfigClient.fundsPartnerConfig(bank, assetId).isPresent();
    }

    /**
     * 判断资方的资产类型
     */
    public UserAccTypeCode userAccTypeCode(String bank) {
        AssetAttributeEnum assetAttributeEnum = fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bank);
        switch (assetAttributeEnum) {
            case HEAVY_ASSET:
                return UserAccTypeCode.HEAVY_ASSET;
            case LIGNT_ASSET:
                return UserAccTypeCode.LIGHT_ASSET;
            default:
                throw ExceptionUtils.newClientException(ErrorRspCode.ASSET_TYPE_PARSE_ERROR, bank);
        }
    }
}
