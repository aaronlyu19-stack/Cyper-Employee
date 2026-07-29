package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

import java.util.Map;

/**
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendMaxAmountStageConfig {

    private Integer maxAmount;

    private Map<Integer, String> tipMap;
}
