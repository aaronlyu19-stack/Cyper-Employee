package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预借款贷中补件配置信息
 *
 * @author gyk
 * @date 2023/01/31 11:25 AM
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplementInfoConfigBo {

    //补件类型:FORCE/COMMON
    private String supplementType;

    //是否补件
    private boolean needSupplement;

    //调用标签平台超时时间 单位:ms
    private Integer preLoanSupplementFeatureHubTime = 1000;

    //补件流程类型: LOCAL/ORIGIN
    private String supplementProcessType;
}
