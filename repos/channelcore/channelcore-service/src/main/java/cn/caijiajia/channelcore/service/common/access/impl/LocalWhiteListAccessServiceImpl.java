package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.channelcore.service.common.access.IAccessService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author xun.wang
 * @description LocalUserAccessServiceImpl
 * @date 2020/9/28 10:43 上午
 * @remark confplus白名单列表
 */
@Slf4j
@Service
@Data
public class LocalWhiteListAccessServiceImpl implements IAccessService  {

    @Resource
    private ConfigsUtil configsUtil;
    @Override
    public AccessType accessType() {
        return AccessType.LOCAL_WHITELIST;
    }

    @Override
    public boolean access(String md5, String productId, String userId) {
        boolean result=configsUtil.getMobileWhiteList().containsKey(md5);
        log.info("confplus白名单校验->手机号md5:{} 结果:{}",md5,result);
        return result;
    }

}
