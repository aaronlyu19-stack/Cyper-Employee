package cn.caijiajia.fundcore.service.gateway.obtaindata.user;

import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.ObtainDataAdaptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * 用户信息获取
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 09:56
 * @Version 1.0
 **/
@Slf4j
@Service
@Deprecated
public class ObtainUserInfoService {


    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    /**
     * 重资产账户最早授信时间 华瑞、中原4期在用
     * @param uid 用户uid
     * @return
     */
    public String getHeavyAssetFirstCreditTime(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.R_RISKACCOUNTENGINE_R_HEAVYASSETFIRSTCREDITTIME, params);
            String firstCreditTime = (String) ((JSONObject) json).get(FeatureKeyConstant.R_RISKACCOUNTENGINE_R_HEAVYASSETFIRSTCREDITTIME);
            return firstCreditTime;
        } catch (Exception e) {
            log.warn("{}重资产账户最早授信时间获取异常", uid);
        }
        return "";
    }

    /**
     * 人脸识别分数
     * @param uid 用户uid
     * @return
     */
    public String getLastestFaceScore(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE, params);
            String faceScore = (String) ((JSONObject) json).get(FeatureKeyConstant.R_CREDITCORE_R_LASTEST_FACESCORE);
            return faceScore;
        } catch (Exception e) {
            log.warn("{}人脸识别分数获取异常", uid);
        }
        return "";
    }

    /**
     * 获取用户信息
     *
     * @param uid
     * @return
     */
    public UserApplyInfoResp getUserInfo(String uid) {
        return fundCoreCustomerInfoService.getUserApplyInfoByUid(uid);
    }

    public Pair<String, String> getTencentFace(String uid) throws FaceFailException {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.IMAGE_DATA_FACE_PHOTO, params);
        Object o = ((JSONObject) json).get(FeatureKeyConstant.IMAGE_DATA_FACE_PHOTO);
        if (!(o instanceof JSONObject)) {
            throw new FaceFailException("无法获取到腾讯人脸 uid={}" + uid);
        }
        JSONObject object = (JSONObject) o;
        return Pair.of(object.getString("s3BucketName"), object.getString("folderName") + "/" + object.getString("photo1"));
    }


    public class FaceFailException extends Exception {
        private String message;

        public FaceFailException(String message) {
            super(message);
            this.message = message;
        }
    }

    /**
     * 获取省市区的码
     *
     * @param province
     * @param city
     * @param area
     * @return
     */
    public JSONObject getDivisionCode(String province, String city, String area) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("province", province);
            params.put("city", city);
            params.put("area", area);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.DIVISION_CODE, params);
            JSON data = (JSON) ((JSONObject) json).get(FeatureKeyConstant.DIVISION_CODE);
            if (data instanceof JSONArray) {
                return (JSONObject) (((JSONArray) data).get(0));
            }
            return (JSONObject) data;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", province, e);
            return null;
        }
    }

    /**
     * 判断是否村镇
     *
     * @param uid
     * @return
     */
    public String getAddressIsCountrySide(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.PERSONAS_IS_COUNTRYSIDE, params);
            String isCountrySide = (String) ((JSONObject) json).get(FeatureKeyConstant.PERSONAS_IS_COUNTRYSIDE);
            return isCountrySide;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }


    /**
     * 获取用户申请时间
     *
     * @param uid
     * @return
     */
    public Date getUserFirstApplyTime(String uid) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.AUDIT_FIRST_APPLY_TIME, params);
        Date firstApplyTime = (Date) ((JSONObject) json).get(FeatureKeyConstant.AUDIT_FIRST_APPLY_TIME);
        return firstApplyTime;
    }

    /**
     *  获取用户Ipv6归属信息
     *
     * @param uid 用户uid
     * @return 用户Ipv6归属信息
     */
    public Object getIpv6ProxyCodeMap(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_IPV6_PROXY_CODE_MAP, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.QUERY_IPV6_PROXY_CODE_MAP);
            if (obj instanceof String && "D#999".equals(obj)) {
                log.info("{}获取用户Ipv6归属信息**:{}", uid, JSONObject.toJSONString(obj));
                return null;
            }
            log.info("{}获取用户Ipv6归属信息:{}", uid, JSONObject.toJSONString(obj));
            return obj;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }

    /**
     * 获取用户借款时填写的居住地址
     *
     * @param uid
     * @return {"code":200,"data":{"r_hbloandeal_r_queryLendLocation":["陕西省/宝鸡市","福建省/泉州市","黑龙江省|哈尔滨市|道里区","辽宁省/沈阳市","江苏省/南京市"]}}
     */
    public Object getLendLocation(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_LEND_LOCATION, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.QUERY_LEND_LOCATION);
            if (obj instanceof String && "D#999".equals(obj)) {
                return null;
            }
            log.info("{}获取用户借款填写居住地址:{}", uid, JSONObject.toJSONString(obj));
            return obj;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }

    /**
     * 获取API渠道用户的居住地址用于模拟地址放全国
     * @param uid
     * @return {"code":200,"data":{"r_channelcore_r_queryLendLocation_API":{"queryLendLocation_api":["山东省/济南市","福建省/厦门市"]}}}
     */
    public Object getApiLendLocation(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.API_QUERY_LEND_LOCATION, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.API_QUERY_LEND_LOCATION);
            if (obj instanceof String && "D#999".equals(obj)) {
                return null;
            }
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(obj);
            Object objFinanll = jsonObject.get("queryLendLocation_api");
            log.info("{}获取API用户借款填写居住地址:{}", uid, JSONObject.toJSONString(objFinanll));
            return objFinanll;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }

    /**
     * 获取用户借款时填写的居住地址
     *
     * @param uid
     * @return
     */
    public Object getBusinessTurnover(String uid) {
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            JSON json = obtainDataAdaptor.obtainData(FeatureKeyConstant.QUERY_LEND_BUSINESS_TURNOVER, params);
            Object obj = ((JSONObject) json).get(FeatureKeyConstant.QUERY_LEND_BUSINESS_TURNOVER);
            if (obj instanceof String && StringUtils.isEmpty(String.valueOf(obj))) {
                return null;
            }
            return obj;
        } catch (Exception e) {
            log.warn("FeatureQueryApiAdaptor,取数异常,{}", uid, e);
            return null;
        }
    }

    public Object getSelfByKey(String uid, String key) {
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        JSON json = obtainDataAdaptor.obtainData(key, params);
        Object obj = ((JSONObject) json).get(key);
        log.info("{}调用{}返回值为:{}", uid, key, JSONObject.toJSONString(obj));
        return obj;
    }
}
