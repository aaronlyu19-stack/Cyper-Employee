package cn.caijiajia.lendengine.lendapply.service.middleware.metric.service;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.dto.MetricQueryDto;
import cn.caijiajia.metricquery.common.req.MetricRecordQueryReq;
import cn.caijiajia.metricquery.common.resp.MetricRecordQueryResp;
import cn.caijiajia.metricquery.feignclient.MetricQueryFeignClient;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author handian
 * @Date 2022/8/15 17:34
 * @Description:
 */
@Service
public class MetricQueryService {

    @Autowired
    private MetricQueryFeignClient metricQueryFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    /**
     * 获取指标数据List
     *
     * @param metricNameList
     * @return
     */
    public List<MetricQueryDto> queryMetricRecords(List<String> metricNameList) {
        if (CollectionUtils.isEmpty(metricNameList)) {
            return Collections.emptyList();
        }
        // 标签中心 每次只能取20个指标，分割list 循环取
        List<List<String>> batchList = Lists.partition(metricNameList, configs.getMetricQuerySize());
        List<MetricQueryDto> result = Lists.newArrayList();
        for (List<String> subList : batchList) {
            MetricRecordQueryResp resp = metricQueryFeignClient.queryMetricRecords(
                    MetricRecordQueryReq.builder()
                            .conditions(subList.stream()
                                    .map(metricName -> MetricRecordQueryReq.Condition.builder().metricName(metricName).build()).collect(Collectors.toList()))
                            .build());
            if (resp == null || MapUtils.isEmpty(resp.getData())) {
                continue;
            }
            result.addAll(resp.getData().values().stream()
                    .map(MetricRecordQueryResp.MetricData::getRecords)
                    .flatMap(records -> records.stream())
                    .map(record -> modelMapper.map(record, MetricQueryDto.class))
                    .collect(Collectors.toList()));
        }
        return result;
    }

    /**
     * 获取指标，key:指标名 value:指标dto
     *
     * @param metricNameList
     * @return
     */
    public Map<String, List<MetricQueryDto>> getQueryMetricRecordMaps(List<String> metricNameList) {
        return queryMetricRecords(metricNameList).stream().collect(Collectors.groupingBy(MetricQueryDto::getName));
    }
}
