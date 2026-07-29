package cn.caijiajia.payment.domain.bo.common.metrics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;


/**
 * 指标数据
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetricsInfo {

    /**
     * 指标名称
     * {@link cn.caijiajia.payment.common.enums.MetricsInfoNameEnum}
     */
    private String name;

    /**
     * 标签
     */
    private LinkedHashMap<String, String> tags;

    /**
     * 指标value
     */
    private long value;

}
