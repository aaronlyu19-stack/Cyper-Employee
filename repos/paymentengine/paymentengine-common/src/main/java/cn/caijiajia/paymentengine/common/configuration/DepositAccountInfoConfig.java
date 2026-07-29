package cn.caijiajia.paymentengine.common.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/17 19:46
 */
@Data
public class DepositAccountInfoConfig {
    /**
     * <assetBank#product,<product,DepositAccountInfo>>
     */
    private Map<String, DepositAccountInfo> depositAccountInfos;


    public DepositAccountInfo getDepositAccountInfo(String assetBank, String product, DepositAccountInfoConfig config) {
        if (config == null || StringUtils.isBlank(assetBank) || StringUtils.isBlank(product) || config.depositAccountInfos == null) {
            return null;
        }
        return config.depositAccountInfos.get(assetBank + "#" + product);

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DepositAccountInfo {

        private String cardNo;

        private String cardType;

        private String name;

        private String payeeBankAssociatedCode;

        private String payeeBankFullname;

        private String payeeBankName;
    }

}
