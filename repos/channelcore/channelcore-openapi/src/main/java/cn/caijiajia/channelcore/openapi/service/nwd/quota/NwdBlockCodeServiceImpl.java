package cn.caijiajia.channelcore.openapi.service.nwd.quota;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdQuotaStatus;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * <pre>
 * 管制回调
 * </pre>
 */
@Slf4j
@Service
public class NwdBlockCodeServiceImpl extends NwdBaseQuotaService implements IBlockCodeService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;

    @Override
    public String channel() {
        return SystemConstant.NWD_ROUTENAME;
    }

    @Override
    public void blockCodeNotify(BlockCodeRabbitMqRequest request) {
        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), channel());
        if (Objects.isNull(userApply) || !CreditStatusEnum.isAccepted(userApply.getStatus())) {
            log.info("NWD blockCodeNotify user illegal");
            return;
        }
        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(request.getUid());
        if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
            // 用户被管制,额度为0
            quotaNotify(userApply, NwdQuotaStatus.FROZEN.getCode(),0);
        }
    }
}
