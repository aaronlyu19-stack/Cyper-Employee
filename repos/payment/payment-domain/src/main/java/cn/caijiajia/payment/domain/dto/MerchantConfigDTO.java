package cn.caijiajia.payment.domain.dto;

import lombok.Data;

@Data
public class MerchantConfigDTO {

    private String type;

    private String value;

    private MerchantConfigModule module;
}
