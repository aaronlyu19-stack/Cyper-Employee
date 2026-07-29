package cn.caijiajia.user.controller;

import cn.caijiajia.user.service.DeviceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author luzhenyu
 * @date 2020/03/06
 */
@RestController
public class DeviceController {

    @Resource
    private DeviceService deviceService;

    /**
     * 计算用户换设备次数
     */
    @GetMapping("/device/change/count")
    public Integer getDeviceCount(@RequestParam("uid") String uid, @RequestParam("minutesBefore") Integer minuteBefore) {
        return deviceService.getDeviceCount(uid, minuteBefore);
    }
}
