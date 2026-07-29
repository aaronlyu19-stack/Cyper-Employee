package cn.caijiajia.lendengine.lendapply.service.loancore.dto;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * @author limingliang
 */
@Data
public class FeeRateProxyInfo {

    private List<StagePricingBo> stagePricingBoList;

    public static FeeRateProxyInfo instanceEmpty() {
        FeeRateProxyInfo feeRateProxyInfo = new FeeRateProxyInfo();
        feeRateProxyInfo.setStagePricingBoList(Lists.newArrayList());
        return feeRateProxyInfo;
    }

    public Optional<StagePricingBo> findByFeeType(String stageNo, String feeType) {
        if (CollectionUtils.isEmpty(stagePricingBoList)) {
            return Optional.empty();
        }
        return stagePricingBoList.stream()
                .filter(item -> StringUtils.equals(feeType, item.getFeeType()))
                .filter(item -> StringUtils.equals(stageNo, item.getStageNo()))
                .findFirst();
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagePricingBo {
        private String stageNo;
        private String feeType;
        private String feeValue;
    }

}
