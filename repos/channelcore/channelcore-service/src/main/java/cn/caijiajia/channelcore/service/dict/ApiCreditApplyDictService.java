package cn.caijiajia.channelcore.service.dict;

import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

/**
 * @author wuxiaoxing
 * @date 2023/2/28 16:47
 */
@Slf4j
@Service
public class ApiCreditApplyDictService {

    @Dict(code = CommonConsts.API_LEND_PURPOSE,level = 1)
    private LinkedHashMap<String, DictItem> apiLendPurposeMap;

    @Autowired
    private Configs configs;

    public String apiLendPurpose(String channel,String channelLendPurposeCode,String defaultLendPurpose){
        if(!configs.getApiLendPurposeDictConfig().contains(channel)){
            return defaultLendPurpose;
        }
        String dictItemCode = CommonConsts.API_LEND_PURPOSE+"_"+channel+"_"+channelLendPurposeCode;
        if(MapUtils.isNotEmpty(apiLendPurposeMap) && apiLendPurposeMap.containsKey(dictItemCode)){
            return apiLendPurposeMap.get(dictItemCode).getDictItemName();
        }
        return defaultLendPurpose;
    }

    public String apiLendPurpose(String channel,String channelLendPurposeCode){
        String dictItemCode = CommonConsts.API_LEND_PURPOSE+"_"+channel+"_"+channelLendPurposeCode;
        if(MapUtils.isNotEmpty(apiLendPurposeMap) && apiLendPurposeMap.containsKey(dictItemCode)){
            return apiLendPurposeMap.get(dictItemCode).getDictItemName();
        }
        return channelLendPurposeCode;
    }

}
