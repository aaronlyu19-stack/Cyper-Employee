package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;

/**
 * <pre>
 * 撞库记录推送服务接口
 * </pre>
 *
 * @author YR
 * @date 2025/10/22 11:07
 */
public interface IAccessRecordPushService {
    /**
     * 同步推送撞库记录
     *
     * @param accessLog 撞库记录
     */
    void pushAccessRecord(AccessLog accessLog);

    /**
     * 标记已推送
     *
     * @param accessLog 待标记的记录
     */
    void markPushed(AccessLog accessLog);

    /**
     * 判断记录是否已推送
     *
     * @param accessLog 带判断的记录
     * @return true=已推送，false=未推送
     */
    boolean isPushed(AccessLog accessLog);
}


