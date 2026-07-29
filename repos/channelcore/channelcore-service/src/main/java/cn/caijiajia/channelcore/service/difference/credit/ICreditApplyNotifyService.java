package cn.caijiajia.channelcore.service.difference.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
public interface ICreditApplyNotifyService extends BaseRestFulService {

    /**
     * 授信回调
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.CREDIT_APPLY_NOTIFY.getServiceId();
    }

    /**
     * 授信回调
     *
     * @param userApiAccount
     */
    void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog);
}
