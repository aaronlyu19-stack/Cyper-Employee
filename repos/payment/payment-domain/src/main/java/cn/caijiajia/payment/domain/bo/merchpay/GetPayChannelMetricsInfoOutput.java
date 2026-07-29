package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.domain.bo.common.metrics.MetricsInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetPayChannelMetricsInfoOutput {

    /**
     * 累计
     */
    List<MetricsInfo> metricsInfoCountList;

    /**
     * 任意数值
     */
    List<MetricsInfo> metricsInfoGaugeList;

}
