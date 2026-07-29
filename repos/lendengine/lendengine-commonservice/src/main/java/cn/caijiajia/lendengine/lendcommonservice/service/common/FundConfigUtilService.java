package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.util.FundsPartnerServiceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class FundConfigUtilService {

    @Autowired
    private FundsPartnerServiceUtil fundsPartnerServiceUtil;

    public boolean isLightAssetBank(String bank) {
        return AssetAttributeEnum.LIGNT_ASSET.equals(fundsPartnerServiceUtil.getAssetAttributeEnumByBank(bank));
    }


}
