package cn.caijiajia.user.service;

import cn.caijiajia.user.mapper.UserAuthorizedDeviceMapper;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author luzhenyu
 * @date 2020/03/06
 */
@Service
public class DeviceService {

    @Resource
    private UserAuthorizedDeviceMapper userAuthorizedDeviceMapper;

    public Integer getDeviceCount(String uid, Integer minutesBefore) {
        DateTime beforeTime = new DateTime().minusMinutes(minutesBefore);
        return userAuthorizedDeviceMapper.countOfDevice(uid, beforeTime.toDate());
    }
}
