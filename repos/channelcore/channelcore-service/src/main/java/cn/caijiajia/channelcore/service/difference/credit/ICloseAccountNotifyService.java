package cn.caijiajia.channelcore.service.difference.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * 账户注销通知
 */
public interface ICloseAccountNotifyService extends BaseRestFulService {

    /**
     * 账户注销通知
     */
    @Override
    default String serviceId() {
        return RestFulServices.CLOSE_ACCOUNT.getServiceId();
    }

    /**
     * 重写通知方法，用于处理账户关闭相关的通知流程
     *
     * @param closedAccountInfo       关闭账户的请求对象，包含关闭账户所需的信息
     * @param userApply     用户申请对象，包含用户的申请信息
     *
     * 该方法的主要目的是根据用户申请和配置信息，构建并发送一个通知消息
     * 这个通知消息是关于可用额度变更的，通常在关闭账户时触发
     */
    void notify(ClosedAccountInfo closedAccountInfo, UserApply userApply);
}
