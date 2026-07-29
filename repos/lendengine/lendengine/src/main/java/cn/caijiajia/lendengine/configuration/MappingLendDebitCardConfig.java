package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.constant.UseDebitCardScene;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.Map;

@Data
public class MappingLendDebitCardConfig {

    private Map<String, Boolean> applyMappingLendDebitCard;

    private Map<String, Boolean> lendMappingLendDebitCard;

    private static Boolean getUseDebitCard(Map<String, Boolean> mappingLendDebitCard, String assetProductId) {
        if (CollectionUtils.isEmpty(mappingLendDebitCard)) {
            return false;
        }
        Boolean useDebitCard = mappingLendDebitCard.get(assetProductId);
        return useDebitCard == null ? false : useDebitCard;
    }

    public Boolean isUseDebitCard(String step, String assetProductId) {
        if (UseDebitCardScene.APPLY.name().equals(step)) {
            return getUseDebitCard(applyMappingLendDebitCard, assetProductId);
        } else if (UseDebitCardScene.LEND.name().equals(step)) {
            return getUseDebitCard(lendMappingLendDebitCard, assetProductId);
        }
        return false;
    }
}
