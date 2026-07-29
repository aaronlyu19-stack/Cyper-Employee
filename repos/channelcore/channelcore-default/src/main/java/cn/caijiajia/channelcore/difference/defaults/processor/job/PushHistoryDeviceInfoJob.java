package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.integration.http.feign.deviceinfo.DeviceInfoFeignClient;
import cn.caijiajia.deviceinfo.common.req.ThirdPartyDeviceInfoReq;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


/*
 * 将api渠道历史进件的设备信息通过deviceinfo的接口重新推送到客户中心设备信息表
 * */
@JobInfo
public class PushHistoryDeviceInfoJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Resource
    private DeviceInfoFeignClient deviceInfoFeignClient;

    @Override
    public JobResult execute(String externalData) {
        List<String> lawids = new ArrayList<>();
        if (StringUtils.isNotBlank(externalData)) {
            JSONObject params = JSONObject.parseObject(externalData);
            String channel = params.getString("channel");
            JSONArray lawIdList = params.getJSONArray("lawIdList");
            if (StringUtils.isNotBlank(channel)) {
                lawids = userApplyWrapMapper.findLawidsByChannel(channel);
            } else if (CollectionUtils.isNotEmpty(lawIdList)) {
                lawids = lawIdList.toJavaList(String.class);
            }
        } else {
            logger.warn("参数为空，不推送历史进件设备信息");
        }
        //根据lawId查询applyLog表获取设备信息
        ExecutorService fixedThreadPool = Executors.newFixedThreadPool(10);
        for (String lawid : lawids) {
            logger.info("遍历历史授信记录数：{}", lawids.size());
            fixedThreadPool.execute(() -> {
                UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogByLawId(lawid);
                if (userApplyLog != null) {
                    try {
                        CreditApplyRequest applyRequest = JSONObject.parseObject(userApplyLog.getApplyInfo(), CreditApplyRequest.class);
                        DeviceInfoReq deviceInfoBO = applyRequest.getDeviceInfoBO();
                        if (deviceInfoBO != null && "VIVO".equals(userApplyLog.getChannel())) {
                            //vivo历史授信渠道设备信息新增随机ip
                            deviceInfoBO.setClientIp(getRandomIp());
                        }
                        //拍拍贷如果有ip放弃，如果没有则产生随机ip并推送
                        if (deviceInfoBO != null && "PPD".equals(userApplyLog.getChannel())) {
                            if (StringUtils.isNotBlank(deviceInfoBO.getClientIp())) {
                                return;
                            } else {
                                deviceInfoBO.setClientIp(getRandomIp());
                                logger.info("拍拍贷生成随机ip并推送,lawId:{}", lawid);
                            }

                        }
                        ThirdPartyDeviceInfoReq thirdPartyDeviceInfoReq = ThirdPartyDeviceInfoReq.builder().build();
                        BeanUtils.copyProperties(thirdPartyDeviceInfoReq, applyRequest.getDeviceInfoBO());
                        thirdPartyDeviceInfoReq.setUid(userApplyLog.getUid());
                        thirdPartyDeviceInfoReq.setChannel(userApplyLog.getChannel());
                        logger.info("补推设备信息：{}", JSON.toJSON(thirdPartyDeviceInfoReq));
                        deviceInfoFeignClient.saveThirdPartyDeviceInfo(thirdPartyDeviceInfoReq);
                    } catch (Exception e) {
                        logger.error("推送设备信息失败:", e);
                    }

                }
            });
        }
        fixedThreadPool.shutdown();
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

    public static String getRandomIp() {
        List<String> randomIps = Lists.newArrayList(
                "61.164.88.254", "171.217.84.231", "223.88.66.41", "183.251.120.178", "106.59.218.92", "223.104.148.5", "39.149.16.27", "27.225.115.176", "120.235.175.177", "175.11.21.207",
                "116.20.196.64", "117.63.144.55", "223.10.216.151", "111.14.34.234", "49.94.108.112", "39.148.225.117", "223.11.197.228", "39.149.216.202", "112.36.43.171", "183.200.110.255",
                "39.144.138.147", "180.158.8.139", "118.78.190.69", "182.138.249.242", "118.212.159.227", "223.104.64.155", "223.104.20.185", "10.35.7.208", "171.93.101.103", "39.144.177.14",
                "42.235.33.132", "223.104.162.189", "113.220.113.201", "171.214.246.79", "39.144.169.100", "223.104.60.139", "182.146.132.146", "220.202.228.124", "125.115.148.114", "117.36.141.245",
                "112.1.112.67", "49.93.243.233", "60.215.188.238", "14.28.18.102", "39.144.180.135", "58.21.80.14", "117.136.2.231", "223.104.161.39", "112.224.151.249", "223.89.111.221", "223.104.109.120",
                "223.104.39.131", "106.3.64.87", "221.197.139.200", "39.144.95.84", "117.136.79.133"
        );
        return randomIps.get((int) (Math.random() * randomIps.size()));
    }


}