package cn.caijiajia.channelcore.service.common.access.impl;

import cn.caijiajia.channelcore.service.common.access.IAccessService;
import cn.caijiajia.channelcore.service.consts.AccessType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author xun.wang
 * @description CloseAccessServiceImpl
 * @date 2020/6/2 3:55 下午
 */
@Slf4j
@Service
public class CloseAccessServiceImpl implements IAccessService {

    @Override
    public AccessType accessType() {
        return AccessType.CLOSE;
    }

    @Override
    public boolean access(String md5, String productId, String userId) {
        log.info("productId:{}关闭撞库..",productId);
        return false;
    }

}
