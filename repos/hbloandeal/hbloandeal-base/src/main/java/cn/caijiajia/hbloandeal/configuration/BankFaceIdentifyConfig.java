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
public class BankFaceIdentifyConfig {

    private Map<String, BankFaceIdentify> bankFaceIdentifyMap;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankFaceIdentify {

        private String itemKey;

        private String magicItemKey;

        private String supplier;
    }
}
