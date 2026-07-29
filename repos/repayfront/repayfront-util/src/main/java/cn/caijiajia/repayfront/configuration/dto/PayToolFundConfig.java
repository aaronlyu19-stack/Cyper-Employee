package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/6/1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayToolFundConfig {

    /**
     * 支付工具类型
     */
    private String payType;

    /**
     * 资方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 露出（是否支持支付）
     */
    private Boolean exposed;

    /**
     * 支持（是否支持签约）
     */
    private Boolean supported;

}
