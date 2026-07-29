package cn.caijiajia.fundcore.feign.feature;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerParseAddressService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerParseAddressInfoBo;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeatureQueryApiAdaptor;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 获取特征数据服务, SpelObtainDataTypeService在使用
 *
 * @author 黄士民
 * @date 2025/12/18 11:44
 */
@Slf4j
@Service
public class FundCoreFeatureService {

    @Autowired
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;
    @Autowired
    private FundCoreCustomerParseAddressService fundCoreCustomerParseAddressService;

    /**
     * 人脸比对分
     *
     * @param uid
     */
    public String getFaceScore(String uid) {
        Map<String, Object> magicQuery = new HashMap(4);
        magicQuery.put("uid", uid);
        JSONObject verifyScoreJson = (JSONObject) featureQueryApiAdaptor.obtainData(Collections.singletonList(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE),
                magicQuery);
        if (verifyScoreJson != null) {
            try {
                BigDecimal score = new BigDecimal(verifyScoreJson.getString(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE));
                // 不同供应商，返回值不同，有些供应商是0-1之间，有些是1-100，所以大于1的，除以100
                if (score.compareTo(new BigDecimal("1")) > 0) {
                    return score.divide(new BigDecimal(100), 2, BigDecimal.ROUND_HALF_DOWN).toString();
                } else {
                    return score.toString();
                }
            } catch (Exception e) {
                log.warn("获取人脸比对分异常，uid={}", uid, e);
            }
        }
        return null;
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
            JSONObject json = (JSONObject) featureQueryApiAdaptor.obtainData(Collections.singletonList(FeatureKeyConstant.QUERY_LEND_LOCATION), params);
            Object obj = json.get(FeatureKeyConstant.QUERY_LEND_LOCATION);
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
            return getCustomerParseAddressInfoNewByValue(residence, type);
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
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
}
