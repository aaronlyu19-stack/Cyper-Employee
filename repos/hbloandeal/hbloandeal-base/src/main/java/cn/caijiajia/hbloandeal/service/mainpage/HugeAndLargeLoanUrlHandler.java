package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.configs.HugeLoanUrlConfig;
import cn.caijiajia.hbloandeal.common.bo.HugeLoanUrlNewConfig;
import cn.caijiajia.hbloandeal.common.resp.HugeLoanJumpUrlResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.ExceptionCommonService;
import cn.caijiajia.hbloandeal.service.function.MagicQueryFunctions;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 获取用户大额贷跳转链接
 *
 * @author wangtingting
 */
@Slf4j
@Service
public class HugeAndLargeLoanUrlHandler{

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private ExceptionCommonService exceptionCommonService;

    @Autowired
    private FeatureHubLendService featureHubLendService;

    @Autowired
    private MagicQueryFunctions magicQueryFunctions;

    private static final String LOGIN = "huanbei://login";

    private static final String HOME = "huanbei://tab/O";

    private static final String LABEL_MAGIC_TYPE = "magic";

    private static final String LABEL_FEATURE_TYPE = "featureHub";

    public HugeLoanJumpUrlResp getHugeAndLargeLoanUrl(String uid){
        HugeLoanJumpUrlResp resp = new HugeLoanJumpUrlResp();
        if(StringUtil.isNullOrEmpty(uid)){
            return HugeLoanJumpUrlResp.builder().jumpUrl(LOGIN).build();
        }
        List<HugeLoanUrlNewConfig> configList = configs.getHugeLoanJumpUrlNewConfig();
        for (HugeLoanUrlNewConfig hugeLoanUrlNewConfig :configList){
            //魔方
            if (LABEL_MAGIC_TYPE.equals(hugeLoanUrlNewConfig.getType())){
                if (userTagsByMagic(uid,hugeLoanUrlNewConfig.getMagicLabel())){
                    resp.setJumpUrl(hugeLoanUrlNewConfig.getJumpUrl());
                    return resp;
                }
            }else if (LABEL_FEATURE_TYPE.equals(hugeLoanUrlNewConfig.getType())){
                boolean resultBoolean = Boolean.parseBoolean(hugeLoanUrlNewConfig.getResultBoolean());
                if (BooleanUtils.isTrue(resultBoolean)){
                    if (featureHubForHugeLoanJump(uid,Lists.newArrayList(hugeLoanUrlNewConfig.getFeatureHubLabel()))){
                        resp.setJumpUrl(hugeLoanUrlNewConfig.getJumpUrl());
                        return resp;
                    }
                }else {
                    if (!featureHubForHugeLoanJump(uid,Lists.newArrayList(hugeLoanUrlNewConfig.getFeatureHubLabel()))){
                        resp.setJumpUrl(hugeLoanUrlNewConfig.getJumpUrl());
                        return resp;
                    }
                }
            }
        }
        //如果根据uid没有配置内的客户群匹配，则跳首页
        resp.setJumpUrl(HOME);
        return resp;
    }

    public Boolean userTagsByMagic(String uid,String key){
        if (1 == configs.getMagicQueryGrayConfig()){
            return magicQueryFunctions.userDataByMagicV2(uid, key);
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
            log.warn("大额贷统一跳转链接业务，获取用户客群异常", e);
        }
        return result;
    }


    public boolean featureHubForHugeLoanJump(String uid,List<String> featureHubList) {
        try {
            if (CollectionUtils.isEmpty(featureHubList)) {
                return false;
            }
            List<Map<String, String>> featureHubData = featureHubLendService.getFeatureValues(uid, featureHubList, 1000);
            for (Map<String, String> map : featureHubData) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    if (featureHubList.contains(entry.getKey()) &&"1".equals(entry.getValue())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.info("app首页大额贷首页卡片跳转链接标签灰度异常:{}", uid);
        }
        return true;
    }
}
