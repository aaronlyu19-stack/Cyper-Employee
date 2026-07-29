package cn.caijiajia.hbloandeal.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * @ClassName SchemeContentConfig
 * @Author wangzhenbin
 * @Date 2019/3/18 5:00 PM
 * @Version 1.0
 **/
@Setter
@Getter
public class SchemeContentConfig {

    private Map<String, SchemeInfo> content;

    @Setter
    @Getter
    public static class SchemeInfo {
        private String feeKey;
        private String feeTitle;
        private String feeContent;

        private String monthKey;
        private String monthTitle;
        private String monthContent;

        private String discountContent;

        private String saleContent;

        private String defaultMonthContent;

        private String firstMonthContent;

        private String impFirstMonthContent;

        private String impReduceContent;
    }
}
