package cn.caijiajia.channelcore.service.common.access;

import cn.caijiajia.channelcore.service.Access;
import cn.caijiajia.channelcore.service.consts.AccessType;

/**
 * @author xun.wang
 * @description IAccessService
 * @date 2020/6/2 3:50 下午
 */
public interface IAccessService extends Access {
    /**
     * 鉴权类型
     * @return
     */
    AccessType accessType();
    /**
     * 手机号鉴权接口
     * @param md5
     * @param productId
     * @param userId
     */
    boolean access(String md5,String productId,String userId);

}
