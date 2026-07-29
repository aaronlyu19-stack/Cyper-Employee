package cn.caijiajia.fundcore.feign.deviceInfo;

import cn.caijiajia.deviceinfo.common.resp.DeviceResp;
import cn.caijiajia.deviceinfo.rpc.DeviceInfoFeignClient;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.util.RemoteCallConvertUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

/**
 * 设备信息服务
 * @author 黄士民
 * @date 2025/11/4 15:23
 */
@Slf4j
@Service
public class FundCoreDeviceInfoService {

    @Autowired
    private DeviceInfoFeignClient deviceInfoFeignClient;

    /**
     * 获取用户最新设备信息
     * @param uid 用户id
     * @return 设备信息
     */
    public DeviceInfoDetailBo getLatestDeviceInfo(String uid) {
        Supplier<DeviceResp> deviceInfoSupplier = () -> deviceInfoFeignClient.getLatestDeviceByUid(uid);
        return RemoteCallConvertUtil.callAndCopyByBeanUtils(uid, "uid={}", deviceInfoSupplier, DeviceInfoDetailBo.class, "deviceInfo获取设备信息异常");
    }
}
