package cn.caijiajia.channelcore.openapi.service.lxj.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.ClosedAccountInfo;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjLimitStatus;
import cn.caijiajia.channelcore.service.difference.credit.ICloseAccountNotifyService;
import org.springframework.stereotype.Service;

/**
 * 用户注销通知
 */
@Service
public class LxjCloseAccountNotifyServiceImpl extends LxjBaseQuotaService implements ICloseAccountNotifyService {

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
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
    @Override
    public void notify(ClosedAccountInfo closedAccountInfo, UserApply userApply) {
        quotaNotify(userApply,LxjLimitStatus.EXPIRED.getCode(),null);
    }
}
