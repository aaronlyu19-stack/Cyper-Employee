package cn.caijiajia.hbloandeal.lend.v3;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权益信息bo
 *
 * @author: 黄昊
 * @date: 2025/6/7 10:28 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityInfo {

    /**
     * 是否勾选了权益
     */
    private Boolean hasSelectedEquity;

    /**
     * 勾选的权益产品code
     */
    private String equityProductCd;

    /**
     * token vipship生成
     */
    private String equityToken;

    /**
     * 权益勾选所在步骤
     */
    private String equitySelectStep;
}
