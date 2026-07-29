package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.hbloandeal.util.LoandealArgs;
import lombok.*;

import java.util.Map;

/**
 * @ClassName AssetBankLimitConfig
 * @Author wangzhenbin
 * @Date 2019/4/25 10:48 AM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetBankLimitConfig {

    private Map<String, AssetBankLimit> assetBankLimit;

    @Setter
    @Getter
    public static class AssetBankLimit {
        private Integer maxAmount;

        private Integer minAmount;
    }

    public AssetBankLimit getAssetBankLimit(String bank) {
        LoandealArgs.notNull(assetBankLimit, "assetBankLimit");
        AssetBankLimit assetBank = assetBankLimit.get(bank);
        if (null == assetBank) {
            assetBank = assetBankLimit.get("default");
        }

        LoandealArgs.notNull(assetBank, "AssetBankLimitConfig : bank {" + bank + "}");
        return assetBank;
    }
}
