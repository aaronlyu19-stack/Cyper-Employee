package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：协议签约策略结果bo
 * @date 2/2/23 10:26 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProtocolSignSprklingResultBo {

    /**
     * 是否需要协议签约
     */
    private Boolean needSign;

    /**
     * 是否必须要动码
     */
    private Boolean mustNeedVCode;

}
