package cn.caijiajia.fundcore.feign.obtiandata;

import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.imagedata.bo.ImageDataFacePhotoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.company.BusinessLicenseInfo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.company.CompanyInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.ObtainDeviceService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.division.ObtainDivisionService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 这个类后续会删除
 */
@Service
@Slf4j
@Deprecated
public class ObtainDataService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private ObtainDivisionService obtainDivisionService;
    @Autowired
    private ObtainDeviceService obtainDeviceService;
    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    /**
     * 通过userId入参获取当前用户信息
     *
     * @param userId
     * @return
     */
    @Deprecated
    public UserApplyInfoResp getUserInfo(String userId) {
        return obtainUserInfoService.getUserInfo(userId);
    }

    /**
     * 通过地址入参获取当前地址的信息
     *
     * @param address
     * @return
     */
    @Deprecated
    public DivisionCodeResp getDivisionCodeInfo(String address) {
        return obtainDivisionService.getDvisionInfo(address);
    }

    /**
     * 通过卡号入参获取当前卡信息
     *
     * @param cardNo
     * @return
     */
    @Deprecated
    public CardVo getCardInfo(String cardNo) {
        try {
            return obtainCardService.getCardInfo(cardNo);
        } catch (Exception e) {
            log.warn("获取卡信息失败", e);
            return null;
        }
    }

    /**
     * 通过userId入参获取当前用户手机信息
     *
     * @param userId
     * @return
     */
    @Deprecated
    public DeviceInfoDetailBo getDeviceInfo(String userId) {
        return obtainDeviceService.getDeviceInfo(userId);
    }

    /**
     * 通过userId入参获取当前用户手机信息
     */
    @Deprecated
    public DeviceInfoDetailBo getUserLatestDeviceInfo(String userId) {
        return obtainDeviceService.getUserLatestDeviceInfo(userId);
    }

    /**
     * 通过uid获取行业门类代码
     */
    @Deprecated
    public CompanyInfoBo getIndustryPhyCode(String uid) {
        return obtainDeviceService.getIndustryPhyCode(uid);
    }

    /**
     * 通过uid获取营业执照信息
     */
    @Deprecated
    public BusinessLicenseInfo getBusinessLicenseInfo(String uid) {
        return obtainDeviceService.getBusinessLicenseInfo(uid);
    }

    /**
     * 通过uid获取人脸最新采集时间
     */
    @Deprecated
    public String getLastestFaceCreated(String uid) {
        return obtainDeviceService.getLastestFaceCreated(uid);
    }

    /**
     * 通过uid获取最新人脸信息
     */
    @Deprecated
    public ImageDataFacePhotoBo getLastFacePhotoInfo(String uid) {
        try {
            return obtainImageInfoService.getLastFacePhoto(uid);
        } catch (Exception e) {
            log.warn("获取用户活体信息异常" + uid, e);
        }
        return null;
    }

    /**
     * 通过uid获取cust标签
     */
    @Deprecated
    public String getHqCustTag(String uid) {
        try {
            return obtainDeviceService.getHqCustTag(uid);
        } catch (Exception e) {
            log.warn("获取cust标签信息异常" + uid, e);
        }
        return null;
    }
}
