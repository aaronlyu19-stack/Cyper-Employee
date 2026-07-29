package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;

import com.google.common.collect.Maps;
import lombok.*;

import java.util.Map;

/**
 * 风险行为出参
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAuditResult {
    /**
     * 风险状态
     */
    private String riskStatus;
    /**
     * 描述
     */
    private String desc;
    /**
     * 输出结果明细
     */
    private Map<String, Object> outs = Maps.newHashMap();

}