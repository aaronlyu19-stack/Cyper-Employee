package cn.caijiajia.fundcore.service.gateway.obtaindata.device;

import cn.caijiajia.fundcore.bo.obtaindata.DivisionCodeByIdAddressResp;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerParseAddressService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerDistrictCodeBo;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerParseAddressInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.GrayReleaseService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import cn.caijiajia.personas.common.resp.ParseAddressInfoResp;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 省市区编码
 *
 * @auth ：majc
 * @date ：2025/3/18
 **/
@Slf4j
@Service
@Deprecated
public class DistrictCodeService {

    @Autowired
    private GrayReleaseService grayReleaseService;
    @Autowired
    private FundCoreCustomerParseAddressService fundCoreCustomerParseAddressService;


    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    private List<String> DIVISION_CODE_KEYS = Lists.newArrayList("areaCode", "cityCode", "provinceCode");
    private List<String> ID_DIVISION_CODE_KEYS = Lists.newArrayList("idProvinceCode", "idCityCode", "idAreaCode");
    private List<String> DIVISION_KEYS = Lists.newArrayList("province", "city", "area");


    /**
     * 根据地址获取省市区编码
     *
     * @param address 地址
     * @return 获取省市区编码
     */
    public DivisionCodeResp getIdAddressCode(String address) {
        try {
            DivisionCodeResp divisionCodeResp = new DivisionCodeResp();
            CustomerDistrictCodeBo data = fundCoreCustomerParseAddressService.getIdAddressCode(address, null);

            if (data != null) {
                divisionCodeResp.setProvinceCode(data.getProvinceCode());
                divisionCodeResp.setCityCode(data.getCityCode());
                divisionCodeResp.setAreaCode(data.getAreaCode());
                divisionCodeResp.setProvince(data.getProvince());
                divisionCodeResp.setCity(data.getCity());
                divisionCodeResp.setArea(data.getArea());
                return divisionCodeResp;
            }
        } catch (Exception e) {
            log.warn("DistrictCodeService,getIdAddressCode,{}", address, e);
        }
        return null;
    }


    /**
     * 根据用户信息获取省市区编码
     * 1.先根据用户的address地址解析
     * 2.根据用户的身份证地址解析
     * 优先取1的返回，兜底取2的返回，都返回空，则返回空json
     *
     * @param userInfo
     * @return
     */
    public JSONObject getDivisionInfo(UserApplyInfoResp userInfo) {
        DivisionCodeResp divisionInfo = getDivisionInfoByAddress(userInfo);
        DivisionCodeByIdAddressResp divisionInfoByIdAddress = getDivisionInfoByIdAddress(userInfo.getIdentAddress());
        if (divisionInfo == null && divisionInfoByIdAddress == null) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        if (divisionInfo != null) {
            jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(divisionInfo)));
        }
        if (divisionInfoByIdAddress != null) {
            jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(divisionInfoByIdAddress)));
        }
        return jsonObject;
    }

    public JSONObject getDivisionInfoByObtain(UserApplyInfoResp userInfo, JSONObject dataInfo) {
        boolean match = DIVISION_CODE_KEYS.stream().anyMatch(a -> dataInfo.containsKey(a));
        boolean matchId = ID_DIVISION_CODE_KEYS.stream().anyMatch(a -> dataInfo.containsKey(a));
        DivisionCodeResp divisionInfo = null;
        if (!match) {
            divisionInfo = getDivisionInfoByAddress(userInfo);
        }
        DivisionCodeByIdAddressResp divisionInfoByIdAddress = null;
        if (!matchId) {
            divisionInfoByIdAddress = getDivisionInfoByIdAddress(userInfo.getIdentAddress());
        }
        if (divisionInfo == null && divisionInfoByIdAddress == null) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        if (divisionInfo != null) {
            JSONObject divisionJson = JSONObject.parseObject(JSONObject.toJSONString(divisionInfo));
            divisionJson.keySet().forEach(a -> {
                if (!DIVISION_KEYS.contains(a)) {
                    jsonObject.put(a, divisionJson.get(a));
                }
            });
        }
        if (divisionInfoByIdAddress != null) {
            jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(divisionInfoByIdAddress)));
        }
        return jsonObject;
    }

    /**
     * 根据身份证地址获取省市区编码
     *
     * @param address
     * @return
     */
    private DivisionCodeByIdAddressResp getDivisionInfoByIdAddress(String address) {
        try {
            CustomerDistrictCodeBo data = fundCoreCustomerParseAddressService.getIdAddressCode(address, null);

            if (data != null) {
                DivisionCodeByIdAddressResp divisionCodeResp = new DivisionCodeByIdAddressResp();

                divisionCodeResp.setIdProvinceCode(data.getProvinceCode());
                divisionCodeResp.setIdCityCode(data.getCityCode());
                divisionCodeResp.setIdAreaCode(data.getAreaCode());
                divisionCodeResp.setIdProvince(data.getProvince());
                divisionCodeResp.setIdCity(data.getCity());
                divisionCodeResp.setIdArea(data.getArea());
                return divisionCodeResp;
            }
        } catch (Exception e) {
            log.warn("DistrictCodeService,getIdAddressCode,{}", address, e);
        }
        return null;
    }

    /**
     * 根据用户地址获取省市区编码（支持两阶段灰度）
     * 直接调用 getDivisionInfoByAddressNew 方法
     *
     * @param userInfo 用户信息
     * @return 省市区编码信息
     */
    private DivisionCodeResp getDivisionInfoByAddress(UserApplyInfoResp userInfo) {
        // 构建parseValue
        String parseValue = buildParseValue(userInfo);
        if (StringUtils.isEmpty(parseValue)) {
            return null;
        }

        // 使用parseValue作为灰度判断key
        return grayReleaseService.executeGrayByBizIdentifier(
                userInfo.getUid(),                                                    // 使用parseValue做灰度判断
                () -> getDivisionInfoByAddressOld(parseValue),                // 旧API
                () -> getDivisionInfoByAddressNew(parseValue),                // 新API
                "获取LBS地址-LBSAddressInfo"                                     // 业务标识
        );
    }

    /**
     * 构建parseValue
     *
     * @param userInfo 用户信息
     * @return parseValue
     */
    private String buildParseValue(UserApplyInfoResp userInfo) {
        String parseValue;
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
        return parseValue;
    }

    /**
     * 根据地址获取省市区编码 - 新API（客户中心）
     *
     * @param parseValue 解析值
     * @return 省市区编码信息
     */
    private DivisionCodeResp getDivisionInfoByAddressNew(String parseValue) {
        try {
            CustomerParseAddressInfoBo addressInfo = fundCoreCustomerParseAddressService.getCustomerParseAddressInfo(3, parseValue);
            if (addressInfo == null) {
                return null;
            }
            DivisionCodeResp divisionCodeResp = new DivisionCodeResp();
            divisionCodeResp.setProvinceCode(addressInfo.getProvinceCode());
            divisionCodeResp.setCityCode(addressInfo.getCityCode());
            divisionCodeResp.setAreaCode(addressInfo.getDistrictCode());
            divisionCodeResp.setProvince(addressInfo.getProvinceName());
            divisionCodeResp.setCity(addressInfo.getCityName());
            divisionCodeResp.setArea(addressInfo.getDistrictName());
            divisionCodeResp.setParseAddress(addressInfo.getParseValue());
            return divisionCodeResp;
        } catch (Exception e) {
            log.warn("[新API] 根据地址获取省市区编码失败, parseValue={}", parseValue, e);
            return null;
        }
    }

    /**
     * 根据地址获取省市区编码 - 旧API（待下线）
     * TODO 灰度完成后：删除此方法
     *
     * @param parseValue 解析值
     * @return 省市区编码信息
     * @deprecated 使用新客户中心API替代
     */
    @Deprecated
    private DivisionCodeResp getDivisionInfoByAddressOld(String parseValue) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("parseValue", parseValue);
            params.put("parseType", "3");
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.PARSE_ADDRESS_CODE_KEY, params);
            if (json == null) {
                return null;
            }
            JSONObject jsonObj = (JSONObject) ((JSONObject) json).get(FeatureKeyConstant.PARSE_ADDRESS_CODE_KEY);
            ParseAddressInfoResp parseAddressInfoResp = JSONObject.parseObject(JSONObject.toJSONString(jsonObj), ParseAddressInfoResp.class);
            DivisionCodeResp divisionCodeResp = new DivisionCodeResp();
            divisionCodeResp.setProvinceCode(parseAddressInfoResp.getProvinceCode());
            divisionCodeResp.setCityCode(parseAddressInfoResp.getCityCode());
            divisionCodeResp.setAreaCode(parseAddressInfoResp.getDistrictCode());
            divisionCodeResp.setProvince(parseAddressInfoResp.getProvinceName());
            divisionCodeResp.setCity(parseAddressInfoResp.getCityName());
            divisionCodeResp.setArea(parseAddressInfoResp.getDistrictName());
            return divisionCodeResp;
        } catch (Exception e) {
            log.warn("[旧API] 根据地址获取省市区编码失败, parseValue={}", parseValue, e);
            return null;
        }
    }

}
