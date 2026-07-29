package cn.caijiajia.lendengine.lendapply.service.middleware.metric.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author handian
 * @Date 2022/8/15 17:37
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetricQueryDto {
    /**
     * 指标名
     */
    private String name;

    /**
     * 标签组合
     */
    private Map<String, String> labels;

    /**
     * 指标值
     */
    private String value;

    /**
     * 指标产生时间（毫秒值）
     */
    private Long endProcessTime;
}
