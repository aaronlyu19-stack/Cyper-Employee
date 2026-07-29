package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.metricquery.common.req.MetricRecordQueryReq;
import cn.caijiajia.metricquery.common.resp.MetricRecordQueryResp;
import cn.caijiajia.metricquery.feignclient.MetricQueryFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeatureByFuseService implements IFeatureBySceneService {
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
    @Resource
    private Configs configs;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private MetricQueryFeignClient metricQueryFeignClient;

    @Override
    public String getScene() {
        return SceneCodeEnum.FUSE_STEP.name();
    }

    @Override
    public JSONObject getFeature(String uid, String channel, String key) {
        if (StringUtils.isBlank(channel)) {
            throw new ServiceException("熔断参数输入项channel不可为空");
        }
        // 判断是否需要查询指标平台, 默认为false,不查询
        final boolean accessQueryFuseAdb = configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_ACCESS_QUERY_FUSE_ADB);
        if (!accessQueryFuseAdb) {
            return new JSONObject();
        }
        //通过配置参数获取adb指标名称
        List<String> channelcoreFuseAdbNames = configs.getChannelcoreFuseAdbNames();
        if(isAccessInputOfflineGrayChannel(channel)){
            channelcoreFuseAdbNames = configs.getChannelcoreAccessAdbNamesNew();
        }
        log.info("获取的adb指标名称列表为：{}", JSON.toJSON(channelcoreFuseAdbNames));
        MetricRecordQueryReq metricRecordQueryReq = new MetricRecordQueryReq();
        List<MetricRecordQueryReq.Condition> conditions = new ArrayList<>();
        metricRecordQueryReq.setConditions(conditions);
        for (String adbName : channelcoreFuseAdbNames) {
            //组装adb查询接口参数
            MetricRecordQueryReq.Condition condition = new MetricRecordQueryReq.Condition();
            Map<String, List<String>> labels = new HashMap<>();
            condition.setLabels(labels);
            labels.put("channel", Lists.newArrayList(channel));
            condition.setMetricName(adbName);
            conditions.add(condition);
        }
        log.info("请求adb接口参数为：{}", JSON.toJSON(metricRecordQueryReq));
        MetricRecordQueryResp resp = metricQueryFeignClient.queryMetricRecords(metricRecordQueryReq);
        log.info("请求adb接口响应为：{}", JSON.toJSON(resp));
        JSONObject jsonObject = new JSONObject();
        if (resp.getData() != null) {
            Map<String, MetricRecordQueryResp.MetricData> data = resp.getData();
            for (Map.Entry<String, MetricRecordQueryResp.MetricData> entry : data.entrySet()) {
                MetricRecordQueryResp.MetricData metricData = entry.getValue();
                List<MetricRecordQueryResp.Record> records = metricData.getRecords();
                if (CollectionUtils.isNotEmpty(records)) {
                    jsonObject.put(entry.getKey(), records.get(0).getValue());
                }
            }
        }
        return jsonObject;
    }

    private boolean isAccessInputOfflineGrayChannel(String channel){
        return configsUtil.commonInGray(CommonGraySwitch.OFFLINE_INPUT,channel,null);
    }
}
