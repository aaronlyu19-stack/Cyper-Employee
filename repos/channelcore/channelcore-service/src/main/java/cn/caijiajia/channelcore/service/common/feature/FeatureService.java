package cn.caijiajia.channelcore.service.common.feature;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.channelcore.exception.ServiceException;

@Service
public class FeatureService {

    @Autowired
    private List<IFeatureBySceneService> featureBySceneServiceList;

    /** 查询标签值
     *  uid      用户uid
     *  channel  API渠道标识
     *  scene  环节
     *       APPLY_STEP("申请环节");
     *       LOAN_STEP("借款环节");
     *       REGISTER_STEP("注册环节");
     *       BINDCARD_STEP("绑卡环节");
     *       FUSE_STEP("熔断输入项");
     *       USER_BANK_AREA("用户所选择过资方区域地址");
     *       ADD_INFO("补充信息");
     *  key  标签特征key
     */
    public JSON getFeature(String uid, String channel, String scene, String key){

        if(CollectionUtils.isEmpty(featureBySceneServiceList)){
            throw new ServiceException("API输入项标签实现未定义");
        }
        IFeatureBySceneService targetFeatureBySceneService=null;
        for(IFeatureBySceneService iFeatureBySceneService:featureBySceneServiceList){
            if(scene.equalsIgnoreCase(iFeatureBySceneService.getScene())){
                targetFeatureBySceneService=iFeatureBySceneService;
                break;
            }
        }
        if(targetFeatureBySceneService==null){
            throw new ServiceException("API输入项标签实现未匹配");
        }

        return targetFeatureBySceneService.getFeature(uid,channel,key);


    }

}
