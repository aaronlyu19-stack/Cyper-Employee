package cn.caijiajia.hbloandeal.service.function;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.ExceptionCommonService;
import cn.caijiajia.hbloandeal.service.MagicService;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.function
 * @date:2020/6/23
 **/
@Component
@Slf4j
public class MagicQueryFunctions {

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private ExceptionCommonService exceptionCommonService;

    @Autowired
    private MagicService magicService;

    @Autowired
    private Configs configs;

    public Boolean userDataByMagic(String uid, String key){
        if (1 == configs.getMagicQueryGrayConfig()) {
            Boolean result = userDataByMagicV2(uid, key);
            log.info("MagicQueryFunctions : uid-{},key-{},result-{}", uid, key, result);
            return result;
        }
        Boolean result = false;
        try {
            Map<String,Object> params = Maps.newHashMap();
            params.put("uid",uid);
            CommonResponseV2 response = magicQueryApiService.getValuesV2(uid, Lists.newArrayList(key),params);
            if (response != null && response.getData() != null && response.getData().get(key) != null) {
                exceptionCommonService.dealMagicResp(response);
                result = (Boolean) response.getData().get(key).getValue();
            }
        } catch (Exception e) {
            log.warn("调用魔法获取客户信息失败", e);
        }
        return result;
    }

    /**
     * 该方法通过调用magicService的getMagicDataV2方法来获取用户的特定数据
     * 主要用于在升级过程中获取客户信息
     *
     * @param uid 用户ID，用于标识特定的用户
     * @param key 密钥，用于指定需要获取的数据类型
     * @return Boolean 获取的数据结果，如果获取成功则返回true，否则返回false
     */
    public Boolean userDataByMagicV2(String uid, String key){
        try{
            // 调用magicService获取指定用户的魔法数据
            Map<String, FetchFeatureResultResp> resultRespMap = magicService.getMagicDataV2(uid, Lists.newArrayList(key));

            // 检查返回的结果是否为空，如果为空则直接返回false
            if (MapUtils.isEmpty(resultRespMap)){
                return false;
            }

            // 检查指定密钥对应的数据是否为空，如果为空则返回false
            if (null == resultRespMap.get(key)){
                return false;
            }

            // 如果数据获取成功（包括状态码为21000的情况），则返回数据结果
            if (resultRespMap.get(key).isSuccessInclude21000() && null != resultRespMap.get(key).getResult()){
                return (Boolean) resultRespMap.get(key).getResult();
            }
        }catch (Exception e){
            // 记录异常日志，当调用魔法获取客户信息失败时
            log.warn("[升级]调用魔法获取客户信息失败", e);
        }

        // 如果发生异常或者数据获取不成功，则返回false
        return false;
    }
}
