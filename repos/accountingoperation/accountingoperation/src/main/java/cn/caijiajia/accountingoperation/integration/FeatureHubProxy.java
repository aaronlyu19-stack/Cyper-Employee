package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.featurehub.feignclient.FeaturehubApiFeignClient;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.caijiajia.magicquery.service.FeatureQueryApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/8 11:35
 */
@Service
public class FeatureHubProxy {

    @Autowired
    private FeaturehubApiFeignClient featurehubApiFeignClient;

    @Autowired
    private FeatureQueryApiService featureQueryApiService;

    @Autowired
    private Configs configs;

    /**
     * 获取标签平台数据
     *
     * @param req
     * @return
     */
    public FeatureValueResp getFeatureValue(FeatureValueReq req) {
        return featurehubApiFeignClient.getFeatureValueByApi(req);

    }

    /**
     * 获取标签平台数据
     *
     * @param fetchFeatureReq
     * @return FeatureValueResp
     */
    public Map<String, FetchFeatureResultResp> getFeatureValue(FetchFeatureReq fetchFeatureReq) {
        return featureQueryApiService.fetchFeatureValues(fetchFeatureReq);

    }

    /**
     * 获取标签平台数据
     * @param respMap  标签平台数据
     * @param code code
     * @return 标签平台数据
     */
    public Object getFeatureValue(Map<String, FetchFeatureResultResp> respMap, String code) {
        if (respMap == null) {
            return null;
        }
        FetchFeatureResultResp resp = respMap.get(code);
        if (resp == null) {
            return null;
        }
        Object offCrdSigAgr = null;
        if(resp.isSuccessInclude21000()){
            offCrdSigAgr = resp.getResult();
        }
        return offCrdSigAgr;
    }
    /**
     * 切换sdk开关
     * @param bizSerial 业务流水号
     * @return  切换sdk开关
     */
    public boolean checkSDKSwitch(String bizSerial) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getCheckSDKSwitch();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, bizSerial);
    }
}
