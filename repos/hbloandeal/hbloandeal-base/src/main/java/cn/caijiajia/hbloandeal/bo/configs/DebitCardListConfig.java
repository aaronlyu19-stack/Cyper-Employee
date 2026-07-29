package cn.caijiajia.hbloandeal.bo.configs;

import lombok.*;

import java.util.Map;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitCardListConfig {

    private Map<String,ContractInfo> contractInfo;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContractInfo{
        private String contractHint;
        private String contractName;
    }
}
