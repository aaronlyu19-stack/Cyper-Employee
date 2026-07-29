package cn.caijiajia.fundcore.service.gateway.obtaindata.base;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 体系化取数适配器
 *
 * @Author wangjingyuan
 * @Date 2019-05-07 15:39
 * @Version 1.0
 **/
@Slf4j
@Component
public class ObtainDataAdaptor {

    @Autowired
    private FeatureQueryApiAdaptor featureQueryApiAdaptor;

    /**
     * 通过体系化取数获取参数信息
     *
     * @param tmplId 模板ID
     * @param params 请求参数
     * @return
     */
    public JSON obtainData(String tmplId, Map<String, Object> params) {
        List<String> tmplKeys = Lists.newArrayList();
        tmplKeys.add(tmplId);
        return obtainData(tmplKeys, params);
    }

    /**
     * 通过体系化取数获取参数信息
     *
     * @param tmplIds
     * @param params
     * @return
     */
    private JSON obtainData(List<String> tmplIds, Map<String, Object> params) {
        log.info("通过体系化取数:{},参数:{}", JSONObject.toJSONString(tmplIds), JSONObject.toJSONString(params));
        return featureQueryApiAdaptor.obtainData(tmplIds, params);
    }
}

