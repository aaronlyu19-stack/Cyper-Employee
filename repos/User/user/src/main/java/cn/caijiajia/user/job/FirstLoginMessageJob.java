package cn.caijiajia.user.job;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.deviceinfo.common.resp.DeviceResp;
import cn.caijiajia.deviceinfo.rpc.DeviceInfoFeignClient;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.App;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserFirstLoginRecord;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.AppMapper;
import cn.caijiajia.user.mapper.UserFirstLoginRecordMapper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 首登消息补偿JOb
 */
@Slf4j
@Service
@JobInfo
public class FirstLoginMessageJob extends AbstractJobConfigExecutor<UserFirstLoginRecord> {

    @Resource(name = "asyncRabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private UserFirstLoginRecordMapper userFirstLoginRecordMapper;
    @Autowired
    private AppMapper appMapper;
    @Autowired
    private DeviceInfoFeignClient deviceInfoFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private UserDao userDao;

    /**
     * 获取任务
     *
     * @param jobConfig
     * @return
     */
    @Override
    protected List<UserFirstLoginRecord> getTasks(JobConfig jobConfig) {
        Long startId = Long.parseLong(jobConfig.getStartRangeValue());
        Long endId = Long.parseLong(jobConfig.getEndRangeValue());
        int limitCount = jobConfig.getLimitCount();
        return userFirstLoginRecordMapper.listUserFirstLoginRecord(startId, endId, limitCount);
    }

    /**
     * 处理任务
     *
     * @param o
     * @return
     */
    @Override
    protected boolean handleTask(UserFirstLoginRecord o) {
        try {
            if (StringUtils.isAnyBlank(o.getAppName(), o.getUid())){
                log.info("补偿首登消息失败，数据不全：{}", JSON.toJSONString(o));
                return false;
            }

            User user = userDao.findOneByUid(o.getUid());
            if (Objects.isNull(user)){
                log.info("补偿首登消息失败，用户不存在：{}", JSON.toJSONString(o));
                return false;
            }
            if (Objects.equals(user.getStatus(), Meta.Status.CLOSED)){
                // job，无需处理状态兼容
                log.info("补偿首登消息失败，用户已注销：{}", JSON.toJSONString(o));
                return false;
            }
            if (Objects.equals(user.getStatus(), Meta.Status.CHANGE_MOBILE)){
                // job，无需处理状态兼容
                log.info("补偿首登消息失败，用户已更改手机号：{}", JSON.toJSONString(o));
                return false;
            }

            Map<String, Object> map = new HashMap<>();
            map.put("uid", o.getUid());
            map.put("appName", StringUtils.defaultIfBlank(o.getAppName(), user.getFromAppName()));
            map.put("trigger", UserConstants.USEREVENT_FIRST_LOGIN_ON_APP);
            map.put("mobile", user.getMobile());
            map.put("firstLoginAt", o.getFirstLoginAt().getTime());
            map.put("osName", o.getOsName());

            App app = appMapper.getAppByCjjIdAndAppName(o.getFirstCjjId(), o.getAppName());
            if (Objects.isNull(app)){
                app = appMapper.getLastAppByCjjId(o.getFirstCjjId());
            }
            if (Objects.nonNull(app)){
                map.put("oaid", app.getOaid());
                map.put("imei",app.getImei());
                map.put("idfaUuid", app.getIdfaUUID());
            }
            if (Objects.isNull(map.get("oaid")) && Objects.isNull(map.get("imei")) && Objects.isNull(map.get("idfaUuid"))){
                DeviceResp device = deviceInfoFeignClient.getDevice(o.getFirstCjjId());
                if (Objects.nonNull(device)){
                    map.put("androidId", device.getAndroidId());
                    if (Objects.isNull(map.get("imei"))){
                        map.put("imei",device.getImei());
                    }
                    if (Objects.isNull(map.get("idfaUuid"))){
                        map.put("idfaUuid",device.getIdfaUuid());
                    }
                }
            }
            if (Objects.isNull(map.get("androidId")) && Objects.isNull(map.get("oaid"))
                    && Objects.isNull(map.get("imei")) && Objects.isNull(map.get("idfaUuid"))){
                log.info("补偿首登消息失败，缺少设备参数：{}", JSON.toJSONString(o));
                return false;
            }

            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_FIRST_LOGIN_ON_APP, null, map);
            }else{
                log.info("user.exchange.firstLoginOnApp切事件平台:{}", map);
                eventProducer.send("usr_1st_lgn", System.currentTimeMillis(), o.getUid(), map);
            }
            log.info("补偿首登消息成功：uid={}, appName={}", o.getUid(), o.getAppName());
        } catch (Exception e) {
            log.warn("补偿首登消息失败，发送异常: uid=" + o.getUid() + ", appName=" + o.getAppName(), e);
        }
        return super.handleTask(o);
    }

}
