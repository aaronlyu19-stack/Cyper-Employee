package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <pre>
 * 用户进件记录相关服务实现类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/11
 */
@Service
public class UserApplyServiceImpl implements IUserApplyService {

    @Autowired
    private ConfigsUtil configsUtil;

    /**
     * 判断一条授信记录是否过期
     * 1.授信成功
     * 2.存在过期标识或额度有效期小于当期时间
     *
     * @param userApply
     * @return
     */
    @Override
    public boolean checkUserApplyAssetAccountExpired(UserApply userApply) {
        if (userApply != null) {
            final boolean channelCoreSwitch = configsUtil.getChannelCoreSwitch(userApply.getChannel(), SwitchEnum.SUPPORT_CREDIT_APPLY_BY_ASSET_ACCOUNT_EXPIRED);
            if (channelCoreSwitch) {
                if (CreditStatusEnum.ACCOUNT_EXPIRE.name().equals(userApply.getStatus())) {
                    return true;
                }
                return CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus())
                        && userApply.getAssetAccountExpireDate() != null
                        && userApply.getAssetAccountExpireDate().before(new Date());
            }
        }
        return false;
    }

    @Override
    public boolean checkUserApplyDenied(UserApply userApply) {
        if (userApply != null) {
            final boolean channelCoreSwitch = configsUtil.getChannelCoreSwitch(userApply.getChannel(), SwitchEnum.SUPPORT_CREDIT_APPLY_BY_DENIED);
            if (channelCoreSwitch) {
                return CreditStatusEnum.DENIED.name().equals(userApply.getStatus());
            }
        }
        return false;
    }

}
