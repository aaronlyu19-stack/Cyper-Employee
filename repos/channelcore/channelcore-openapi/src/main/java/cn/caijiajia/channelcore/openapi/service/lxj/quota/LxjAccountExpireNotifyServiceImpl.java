package cn.caijiajia.channelcore.openapi.service.lxj.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjLimitStatus;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Objects;


/**
 * <pre>
 * 账户有效期过期回调
 * </pre>
 */
@Slf4j
@Service
public class LxjAccountExpireNotifyServiceImpl extends LxjBaseQuotaService implements IAccountExpireNotifyService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("LXJ账户有效期消息:{}", JSONObject.toJSON(request));

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("LXJ AccountExpire user illegal");
            return;
        }
        quotaNotify(userApply, LxjLimitStatus.EXPIRED.getCode(),null );
    }

}
