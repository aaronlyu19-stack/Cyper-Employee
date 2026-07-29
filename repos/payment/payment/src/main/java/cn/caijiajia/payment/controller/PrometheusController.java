package cn.caijiajia.payment.controller;

import cn.caijiajia.metrics.client.util.Constant;
import cn.caijiajia.payment.domain.bo.common.metrics.MetricsInfo;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelMetricsInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelMetricsInfoOutput;
import cn.caijiajia.payment.service.common.prometheus.PaymentCustomizedMetrics;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
public class PrometheusController {

    @Autowired
    private PaymentCustomizedMetrics paymentCustomizedMetrics;

    @Autowired
    private IMerchPayService merchPayService;

    @GetMapping(value = "/metric", produces = {Constant.CONTENT_TYPE_004})
    public String reportMetrics() {
        GetPayChannelMetricsInfoInput getPayChannelMetricsInfoInput = new GetPayChannelMetricsInfoInput();
        GetPayChannelMetricsInfoOutput payChannelMetricsInfo = merchPayService.getPayChannelMetricsInfo(getPayChannelMetricsInfoInput);

        if (!Objects.isNull(payChannelMetricsInfo)) {
            // 累计值
            List<MetricsInfo> metricsInfoCountList = payChannelMetricsInfo.getMetricsInfoCountList();
            if (!CollectionUtils.isEmpty(metricsInfoCountList)) {
                metricsInfoCountList.stream()
                        .forEach(metricsInfoCount -> paymentCustomizedMetrics.count(metricsInfoCount.getName(), metricsInfoCount.getTags(), metricsInfoCount.getValue()));
            }

            // 任意值
            List<MetricsInfo> metricsInfoGaugeList = payChannelMetricsInfo.getMetricsInfoGaugeList();
            if (!CollectionUtils.isEmpty(metricsInfoGaugeList)) {
                metricsInfoGaugeList.stream()
                        .forEach(metricsInfoGauge -> paymentCustomizedMetrics.gauge(metricsInfoGauge.getName(), metricsInfoGauge.getTags(), metricsInfoGauge.getValue()));
            }
        }

        return paymentCustomizedMetrics.scrape();
    }

}
