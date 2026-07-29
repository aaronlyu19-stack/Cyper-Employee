package cn.caijiajia.lendengine.lendcommonservice.util;

import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;

/**
 * @author zengxiaojie
 */
public class LendConvertUtil {

    public static String calcAccountType(String assetType, String bizType, String productCd) {
        if (AssetTypeEnum.HEAVY.name().equals(assetType)) {
            if (ProductEnum.FLASH_PAY.name().equals(bizType) || ProductEnum.STORE_PAY.name().equals(bizType)) {
                return BusinessTypeEnum.ENJOY_PAY.name();
            }
        } else if (AssetTypeEnum.LIGHT.name().equals(assetType)) {
            if (BusinessTypeEnum.BALANCE_TRANSFER.name().equals(bizType)) {
                return BusinessTypeEnum.TRAFFIC_TRANSFER.name();
            } else if (BusinessTypeEnum.CASH.name().equals(bizType)) {
                return BusinessTypeEnum.TT_CASH.name();
            }
        }

        return bizType;
    }
}
