package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLightMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLightWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;
import cn.caijiajia.channelcore.service.common.credit.ICreditAssetResultService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author xyq
 * @description 授信轻资产记录处理
 * @date 20220609
 */

@Service
public class CreditAssetResultServiceImpl implements ICreditAssetResultService {
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
    @Resource
    private UserApplyLightWrapMapper userApplyLightWrapMapper;

    @Resource
    private UserApplyLightMapper userApplyLightMapper;

    @Override
    public void updateCreditAssetStatus(long id, String auditResult, String uid, String channel) {

    }

    @Override
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager")
    public void insertCreditAssetResult(List<UserApplyLight> assetInfos) {
        for(UserApplyLight record:assetInfos){
            userApplyLightMapper.insertSelective(record);
        }
    }
}
