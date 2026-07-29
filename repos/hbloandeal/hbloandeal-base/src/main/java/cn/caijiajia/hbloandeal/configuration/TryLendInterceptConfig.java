package cn.caijiajia.hbloandeal.configuration;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryLendInterceptConfig {

    // 标签生产规则
    private String tagKeyGenerateRule;

    // 标签生产规则-by魔方
    private String tagKeyGenerateByMagicRule;

    // 提示话术
    private String tips;

}
