package cn.caijiajia.payment.service.common.prometheus;

import cn.caijiajia.metrics.client.api.AbstractMetricsExporter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class PaymentCustomizedMetrics extends AbstractMetricsExporter {

    public PaymentCustomizedMetrics() {
        // 指标前缀
        super(StringUtils.EMPTY);
    }

}
