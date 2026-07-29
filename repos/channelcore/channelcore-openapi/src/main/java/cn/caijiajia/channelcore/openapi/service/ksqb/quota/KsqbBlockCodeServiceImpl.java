package cn.caijiajia.channelcore.openapi.service.ksqb.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;


/**
 * <pre>
 * 管制回调
 * </pre>
 */
@Slf4j
@Service
public class KsqbBlockCodeServiceImpl extends KsqbBaseQuotaService implements IBlockCodeService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }

    @Override
    public void blockCodeNotify(BlockCodeRabbitMqRequest request) {
        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("KSQB blockCodeNotify user illegal");
            return;
        }
        quotaNotify(userApply);
    }
}
