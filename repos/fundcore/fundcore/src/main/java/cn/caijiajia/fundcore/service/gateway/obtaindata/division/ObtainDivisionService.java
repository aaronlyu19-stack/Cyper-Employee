package cn.caijiajia.fundcore.service.gateway.obtaindata.division;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerParseAddressService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerParseAddressInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Author wangjingyuan
 * @Date 2019-11-26 20:06
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainDivisionService {

    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private DistrictCodeService districtCodeService;
    @Autowired
    private GrayReleaseService grayReleaseService;
    @Autowired
    private FundCoreCustomerParseAddressService fundCoreCustomerParseAddressService;


    /**
     * 获取设备信息
     *
     * @param address
     * @return
     */
    public DivisionCodeResp getDvisionInfo(String address) {
        try {
            return districtCodeService.getIdAddressCode(address);
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", address, e);
            return null;
        }
    }

    /**
     * 解析地址code（支持两阶段灰度）- 返回CustomerParseAddressInfoBo
     * 1 - 身份证所在地
     * 2 - 身份证ocr地址
     * 3 - LBS地址
     * 4 - 手机号码归属地编码
     * 8 - 公司名称
     * 直接调用 getCustomerParseAddressInfoNew 方法
     *
     * @param uid 用户uid
     * @param parseType 解析类型
     * @return 客户地址信息
     */
    public CustomerParseAddressInfoBo getParseAddressInfo(String uid, String parseType) {
        // 先通过旧接口获取用户信息和parseValue
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        String parseValue = getParseValueByType(userInfo, parseType);

        if (StringUtils.isEmpty(parseValue)) {
            return null;
        }

        // 使用uid走灰度逻辑
        return grayReleaseService.executeGrayByBizIdentifier(
                uid,                                                              // 使用uid做灰度判断
                () -> getCustomerParseAddressInfoOld(parseValue, parseType),    // 旧API
                () -> getCustomerParseAddressInfoNew(parseValue, parseType),    // 新API
                "根据parseType获取地址信息-parseAddressInfoByUidAndType"                                     // 业务标识
        );
    }

    /**
     * 根据parseType获取对应的parseValue
     *
     * @param userInfo 用户信息
     * @param parseType 解析类型
     * @return parseValue
     */
    private String getParseValueByType(UserApplyInfoResp userInfo, String parseType) {
        String parseValue;
        switch (parseType) {
            case "1":
                parseValue = userInfo.getIdentificationNo();
                break;
            case "2":
                parseValue = userInfo.getIdentAddress();
                break;
            case "3":
                if (StringUtils.isNotEmpty(userInfo.getAddress()) && StringUtils.isNotEmpty(userInfo.getProvince()) && StringUtils.isNotEmpty(userInfo.getCity()) &&
                        !userInfo.getAddress().contains(userInfo.getProvince().replace("省", "")) &&
                        !userInfo.getAddress().contains(userInfo.getCity())
                ) {
                    //address值不全的时候防止取不到code,拼接地址全路径
                    parseValue = userInfo.getProvince() + userInfo.getCity() + userInfo.getCountryTown() + userInfo.getAddress();
                } else {
                    if (StringUtils.isEmpty(userInfo.getAddress())) {
                        parseValue = userInfo.getProvince() + userInfo.getCity();
                    } else {
                        parseValue = userInfo.getAddress();
                    }
                }
                break;
            case "4":
                parseValue = userInfo.getMobile();
                break;
            case "8":
                parseValue = userInfo.getCompanyName();
                break;
            default:
                parseValue = userInfo.getIdentAddress();
        }
        return parseValue;
    }

    /**
     * 解析地址信息 - 新API（客户中心）
     *
     * @param parseValue 解析值
     * @param parseType 解析类型
     * @return 客户地址信息
     */
    private CustomerParseAddressInfoBo getCustomerParseAddressInfoNew(String parseValue, String parseType) {
        try {
            Integer parseTypeInt = Integer.parseInt(parseType);
            return fundCoreCustomerParseAddressService.getCustomerParseAddressInfo(parseTypeInt, parseValue);
        } catch (Exception e) {
            log.warn("[新API] 解析地址信息失败, parseValue={}, parseType={}", parseValue, parseType, e);
            return null;
        }
    }

    /**
     * 解析地址信息 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param parseValue 解析值
     * @param parseType 解析类型
     * @return 客户地址信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private CustomerParseAddressInfoBo getCustomerParseAddressInfoOld(String parseValue, String parseType) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("parseValue", parseValue);
            params.put("parseType", parseType);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.PARSE_ADDRESS_CODE_KEY, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.PARSE_ADDRESS_CODE_KEY);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), CustomerParseAddressInfoBo.class);
        } catch (Exception e) {
            log.warn("[旧API] 解析地址信息失败, parseValue={}, parseType={}", parseValue, parseType, e);
            return null;
        }
    }

    /**
     * 解析地址信息（支持两阶段灰度）
     * parseType固定为5
     * 直接调用 getCustomerParseAddressInfoNewByValue 方法
     *
     * @param address 地址
     * @return 解析地址信息
     */
    public CustomerParseAddressInfoBo getParseAddressInfo(String address) {
        if (StringUtils.isEmpty(address)) {
            return null;
        }

        return getCustomerParseAddressInfoNewByValue(address, "5");
    }

    /**
     * 解析地址信息（支持两阶段灰度）- 返回CustomerParseAddressInfoBo
     * parseType固定为5
     * 直接调用 getCustomerParseAddressInfoNewByValue 方法
     *
     * @param address 地址
     * @return 客户地址信息
     */
    public CustomerParseAddressInfoBo getCustomerParseAddressInfo(String address, String parseType) {
        if (StringUtils.isEmpty(address)) {
            return null;
        }

        return getCustomerParseAddressInfoNewByValue(address, parseType);
    }

    /**
     * 解析地址信息 - 新API（客户中心）
     *
     * @param address 地址
     * @param parseType 解析类型
     * @return 客户地址信息
     */
    private CustomerParseAddressInfoBo getCustomerParseAddressInfoNewByValue(String address, String parseType) {
        try {
            Integer parseTypeInt = Integer.parseInt(parseType);
            return fundCoreCustomerParseAddressService.getCustomerParseAddressInfo(parseTypeInt, address);
        } catch (Exception e) {
            log.warn("[新API] 解析地址信息失败, address={}, parseType={}", address, parseType, e);
            return null;
        }
    }

    /**
     * 解析地址信息 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param address 地址
     * @param parseType 解析类型
     * @return 客户地址信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private CustomerParseAddressInfoBo getCustomerParseAddressInfoOldByValue(String address, String parseType) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("parseValue", address);
            params.put("parseType", parseType);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_LEND_LOCATION, params);
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.QUERY_LEND_LOCATION);
            return JSONObject.parseObject(JSONObject.toJSONString(jsonObj), CustomerParseAddressInfoBo.class);
        } catch (Exception e) {
            log.warn("[旧API] 解析地址信息失败, address={}, parseType={}", address, parseType, e);
            return null;
        }
    }

    /**
     * 根据地址和类型解析地址信息（支持两阶段灰度）
     * 直接调用 getCustomerParseAddressInfoNewByValue 方法
     *
     * @param address 地址
     * @param type 解析类型
     * @return 解析地址信息
     */
    public CustomerParseAddressInfoBo getParseAddressInfoByCode(String address, String type) {
        if (StringUtils.isEmpty(address)) {
            return null;
        }

        return getCustomerParseAddressInfoNewByValue(address, type);
    }

    /**
     * 获取用户借款时填写的居住地址和对应code
     * @param uid
     * @return
     */
    public CustomerParseAddressInfoBo getLendLocationCode(String uid, String province, String type) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_LEND_LOCATION, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.QUERY_LEND_LOCATION);
            if (obj instanceof String && "D#999".equals(obj)) {
                return null;
            }
            log.info("{}获取用户借款填写居住地址:{}", uid, JSONObject.toJSONString(obj));
            List<String> locations = (List) obj;
            log.info("location-{}", locations);
            String residence = locations.stream().filter(location -> location.contains(province))
                    .findFirst().orElse(null);
            if (StringUtils.isBlank(residence)) {
                return null;
            }
            return getParseAddressInfoByCode(residence, type);
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }
}
