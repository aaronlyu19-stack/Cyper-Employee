package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.List;

/**
 * @Author: gyk
 * @Date: Created in 上午10:06 2021/06/15
 * @Description:
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MoreThanRateConfig {

    /** 轻资产配置 */
    private LightRateConfig light;

    /** 重资产配置 */
    private HeavyRateConfig heavy;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LightRateConfig {

        /** 上限利率 */
        private String upperRate;

        /** 下限利率 */
        private String lowerRate;

        /** 资方列表 */
        private List<String> bankList;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeavyRateConfig {

        /** 资方列表 */
        private List<String> bankList;

    }

}
