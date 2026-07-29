package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.metricquery.common.resp.MetricRecordQueryResp;
import cn.caijiajia.metricquery.feignclient.MetricQueryFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

@Ignore
public class FeatureByFuseServiceTest extends PowerMockBaseTest {

    @InjectMocks
    FeatureByFuseService featureByFuseService;

    @Mock
    private Configs configs;
    @Mock
    private MetricQueryFeignClient metricQueryFeignClient;

    @Before
    public void init(){

        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("businessType","API_ASSET");
        List<String> channelcoreFuseAdbNames=new ArrayList<>();
        channelcoreFuseAdbNames.add("12");
        channelcoreFuseAdbNames.add("32");

        MetricRecordQueryResp resp = new  MetricRecordQueryResp();
        Map<String, MetricRecordQueryResp.MetricData> data=new HashMap<>();
        MetricRecordQueryResp.MetricData metricData=MetricRecordQueryResp.MetricData.builder()
                .build();
        List<MetricRecordQueryResp.Record> records=new ArrayList<>();
        MetricRecordQueryResp.Record record=MetricRecordQueryResp.Record.builder()
                .value("212")
                .build();
        records.add(record);
        metricData.setRecords(records);
        data.put("key1",metricData);

        resp.setData(data);
        try {
            when(configs,"getChannelcoreFuseAdbNames").thenReturn(channelcoreFuseAdbNames);

            when(metricQueryFeignClient,"queryMetricRecords",any()).thenReturn(resp);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Test
    public void getScene() {
        featureByFuseService.getScene();
    }

    @Test
    public void getFeature() {
        featureByFuseService.getFeature("21","21","ewq");
    }
}