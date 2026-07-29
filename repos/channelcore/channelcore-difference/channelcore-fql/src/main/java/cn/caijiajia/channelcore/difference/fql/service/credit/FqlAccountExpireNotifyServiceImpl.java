package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.credit.IAccountExpireNotifyService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * <pre>
 * 重资产账户有效期过期回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/19
 */
@Slf4j
@Service
public class FqlAccountExpireNotifyServiceImpl implements IAccountExpireNotifyService {

    @Autowired
    private FqlQuotaCallBackService fqlQuotaCallBackService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    @Override
    public void notify(AccountExpireRabbitMqRequest request) {
        log.info("FQL重资产账户有效期消息:{}", JSONObject.toJSON(request));
        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), SystemChannel.FQL.getChannel());

        if(Objects.isNull(userApply)||!CreditStatusEnum.isAccepted(userApply.getStatus())){
            return;
        }
        HttpReqContextLocal.creation();
        fqlQuotaCallBackService.creditQuotaPush(userApply.getCuid(),userApply.getLawid(),"账户有效期变更");

    }
}
