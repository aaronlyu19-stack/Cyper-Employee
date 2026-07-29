package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UserApplyLocalService extends BaseLocalService<UserApplyWrapMapper, UserApply>{

    @Resource
    private Configs configs;
    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;

    public UserApply getUserApply(String cuid, String channel, String applyNo){
        return baseMapper.getUserApplyByCuidAndSerial(cuid,applyNo,channel);
    }

    public UserApply getUserApplyByCuidAndLawId(String cuid, String channel, String lawId){
        return baseMapper.getUserApplyByCuidAndLawId(cuid,lawId,channel);
    }

    public UserApply getUserApply(String uid, String channel){
        return baseMapper.getUserApply(uid,channel);
    }

    public UserApply getUserApplyPassByCuid(String cuid, String channel) {
        return baseMapper.getUserApplyPassByCuid(cuid, channel);
    }
}