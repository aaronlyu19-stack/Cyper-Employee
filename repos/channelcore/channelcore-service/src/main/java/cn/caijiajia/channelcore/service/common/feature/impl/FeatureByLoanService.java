package cn.caijiajia.channelcore.service.common.feature.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.feature.IFeatureBySceneService;
import cn.caijiajia.channelcore.utilities.json.JsonPathBuildUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class FeatureByLoanService implements IFeatureBySceneService {
	protected final Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Override
    public String getScene() {
        return SceneCodeEnum.LOAN_STEP.name();
    }


    @Override
    public JSONObject getFeature(String uid, String channel, String key) {
        if(HttpReqContextLocal.getArgs().get("orderNo")==null){
            log.warn("FeatureByLoanService getFeature orderNo is null");
        }
        String orderNo=(String) HttpReqContextLocal.getArgs().get("orderNo");
        LendOrderExt lendOrderExt=lendOrderExtWrapMapper.queryExtByOrderNo(orderNo);
        Object keyValue="";
        if(lendOrderExt!=null && StringUtils.isNotEmpty(lendOrderExt.getExtInfo())){
            keyValue=JsonPathBuildUtils.read(lendOrderExt.getExtInfo(),key,"");
        }
        JSONObject jsonObject=new JSONObject();
        jsonObject.put(key,keyValue);
        return jsonObject;
    }


}
