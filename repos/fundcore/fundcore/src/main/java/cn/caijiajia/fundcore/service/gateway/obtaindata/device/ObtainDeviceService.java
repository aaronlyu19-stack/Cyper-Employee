package cn.caijiajia.fundcore.service.gateway.obtaindata.device;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerPropertyService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCompanyInfoBo;
import cn.caijiajia.fundcore.feign.deviceInfo.FundCoreDeviceInfoService;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.imagedata.FundCoreImageDataService;
import cn.caijiajia.fundcore.feign.imagedata.bo.BusinessLicenseOcrInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.company.BusinessLicenseInfo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.company.CompanyInfoBo;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.imagedata.common.bo.ImageInfoBO;
import cn.caijiajia.imagedata.common.resp.BusinessLicenseOcrInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 获取设备信息
 *
 * @Author wangjingyuan
 * @Date 2019-11-18 15:17
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainDeviceService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Autowired
    private FundCoreDeviceInfoService fundCoreDeviceInfoService;

    @Autowired
    private FundCoreCustomerPropertyService fundCoreCustomerPropertyService;

    @Autowired
    private FundCoreImageDataService fundCoreImageDataService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    /**
     * 获取设备信息（支持两阶段灰度）
     * 直接调用 getDeviceInfoNew 方法
     *
     * @param uid 用户uid
     * @return 设备信息
     */
    public DeviceInfoDetailBo getDeviceInfo(String uid) {
        try {
            return fundCoreDeviceInfoService.getLatestDeviceInfo(uid);
        } catch (Exception e) {
            log.warn("获取设备信息失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取最新的设备信息（支持两阶段灰度）
     * 直接调用 getUserLatestDeviceInfoNew 方法
     *
     * @param uid 用户uid
     * @return 设备信息
     */
    public DeviceInfoDetailBo getUserLatestDeviceInfo(String uid) {
        try {
            return fundCoreDeviceInfoService.getLatestDeviceInfo(uid);
        } catch (Exception e) {
            log.warn("[新API] 获取最新设备信息失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 通过uid获取行业门类代码（支持两阶段灰度）
     *
     * 直接调用 getIndustryPhyCodeNew 方法
     *
     * @param uid 用户uid
     * @return 公司信息
     */
    public CompanyInfoBo getIndustryPhyCode(String uid) {
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 用户UID
                () -> getIndustryPhyCodeOld(uid),                          // 旧API
                () -> getIndustryPhyCodeNew(uid),                          // 新API
                "获取公司信息-industryPhyCode"                                        // 业务标识
        );
    }

    /**
     * 获取行业门类代码 - 新API（客户中心）
     *
     * @param uid 用户uid
     * @return 公司信息
     */
    private CompanyInfoBo getIndustryPhyCodeNew(String uid) {
        try {
            CustomerCompanyInfoBo companyInfo = fundCoreCustomerPropertyService.getCustomerCompanyInfo(uid);
            return JSONObject.parseObject(JSONObject.toJSONString(companyInfo), CompanyInfoBo.class);
        } catch (Exception e) {
            log.warn("[新API] 获取行业门类代码失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取行业门类代码 - 旧API（待下线）
     *
     * @param uid 用户uid
     * @return 公司信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private CompanyInfoBo getIndustryPhyCodeOld(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.PERSONAS_INDUSTRY_CODE, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.PERSONAS_INDUSTRY_CODE);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), CompanyInfoBo.class);
        } catch (Exception e) {
            log.warn("[旧API] 获取行业门类代码失败, uid={}", uid, e);
            return null;
        }
    }


    /**
     * 通过uid获取营业执照信息（支持两阶段灰度）
     *
     * 灰度策略（单配置，通过枚举后缀区分阶段）：
     * - API_REPLACE_FEATURE_GRAY_COMP：阶段1-影子流量验证（使用旧API返回，异步比对新API）
     * - API_REPLACE_FEATURE_GRAY_SWITCH：阶段2-流量切换（使用新API返回，异常时返回null）
     *
     * TODO 灰度完成后的下线步骤：
     * 1. 删除灰度调用，直接调用 getBusinessLicenseInfoNew 方法
     * 2. 删除 getBusinessLicenseInfoOld 方法
     *
     * @param uid 用户uid
     * @return 营业执照信息
     */
    public BusinessLicenseInfo getBusinessLicenseInfo(String uid) {
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                        // 用户UID
                () -> getBusinessLicenseInfoOld(uid),                      // 旧API
                () -> getBusinessLicenseInfoNew(uid),                      // 新API
                "获取营业执照信息-businessLicenseInfo"                                    // 业务标识
        );
    }

    /**
     * 获取营业执照信息 - 新API（影像中心）
     *
     * @param uid 用户uid
     * @return 营业执照信息
     */
    private BusinessLicenseInfo getBusinessLicenseInfoNew(String uid) {
        try {
            BusinessLicenseOcrInfoBo ocrInfo = fundCoreImageDataService.getLastBusinessLicenseOcrInfo(uid);
            if (ocrInfo == null) {
                return null;
            }
            BusinessLicenseInfo info = new BusinessLicenseInfo();
            info.setEntName(ocrInfo.getEntName());
            info.setCreditCode(ocrInfo.getCreditCode());
            // 从嵌套的licenseImageInfoBO中提取图片信息
            if (ocrInfo.getLicenseImageInfoBO() != null) {
                info.setBucketName(ocrInfo.getLicenseImageInfoBO().getBucketName());
                info.setPath(ocrInfo.getLicenseImageInfoBO().getPath());
                info.setFileName(ocrInfo.getLicenseImageInfoBO().getFileName());
            }
            return info;
        } catch (Exception e) {
            log.warn("[新API] 获取营业执照信息失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 获取营业执照信息 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param uid 用户uid
     * @return 营业执照信息
     * @deprecated 使用新影像中心API替代
     */
    @Deprecated
    private BusinessLicenseInfo getBusinessLicenseInfoOld(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.IMAGE_DATA_LICENCE_INFO_KEY, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.IMAGE_DATA_LICENCE_INFO_KEY);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), BusinessLicenseInfo.class);
        } catch (Exception e) {
            log.warn("[旧API] 获取营业执照信息失败, uid={}", uid, e);
            return null;
        }
    }

    /**
     * 通过uid获取人脸最新采集时间
     */
    public String getLastestFaceCreated(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.CREDIT_CORE_FACE_CREATED_AT_STR_KEY, params);
        return ((JSONObject) json).getString(FeatureKeyConstant.CREDIT_CORE_FACE_CREATED_AT_STR_KEY);
    }

    /**
     * 通过uid获取cust标签
     */
    public String getHqCustTag(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_HQ_CUST_TAG_KEY, params);
        return ((JSONObject) json).getString(FeatureKeyConstant.QUERY_HQ_CUST_TAG_KEY);
    }

    /**
     * SPEL 在用
     *
     * r_personas_r_xinlianCompanyInfo_API 逻辑同r_personas_r_industryCode，可直接使用getIndustryPhyCode的灰度逻辑
     * 通过uid获取公司信息
     */
    public String getCompanyInfo(String uid) {
        CompanyInfoBo industryPhyCode = getIndustryPhyCode(uid);
        if (industryPhyCode == null) {
            return null;
        }

        return JSONObject.toJSONString(industryPhyCode);
    }

    /**
     * 获取营业执照文件信息
     * 继续使用BusinessLicenseOcrInfoResp的原因是，资方脚本里会判断licenseImageInfoBO是否为空。
     *
     * @param uid
     * @return
     */
    public BusinessLicenseOcrInfoResp getLicenseImage(String uid) {
        BusinessLicenseInfo businessLicenseInfo = getBusinessLicenseInfo(uid);
        if (businessLicenseInfo == null) {
            return new BusinessLicenseOcrInfoResp();
        }
        // 检查关键字段是否有效，避免返回空对象
        if (businessLicenseInfo.getBucketName() == null || businessLicenseInfo.getPath() == null || businessLicenseInfo.getFileName() == null) {
            log.info("营业执照图片信息为空, uid={}", uid);
            return new BusinessLicenseOcrInfoResp();
        }

        BusinessLicenseOcrInfoResp businessLicenseOcrInfoResp = new BusinessLicenseOcrInfoResp();
        ImageInfoBO imageInfoBO = new ImageInfoBO();
        imageInfoBO.setBucketName(businessLicenseInfo.getBucketName());
        imageInfoBO.setPath(businessLicenseInfo.getPath());
        imageInfoBO.setFileName(businessLicenseInfo.getFileName());
        businessLicenseOcrInfoResp.setLicenseImageInfoBO(imageInfoBO);

        return businessLicenseOcrInfoResp;
    }
}
