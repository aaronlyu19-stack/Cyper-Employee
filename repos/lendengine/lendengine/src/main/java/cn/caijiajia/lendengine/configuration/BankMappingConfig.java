package cn.caijiajia.lendengine.configuration;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankMappingConfig {

    private String bankName;

    private String assetBank;

    private String assetProductId;
}
