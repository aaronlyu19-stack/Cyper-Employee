package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.fql.constants.FqlConstants;
import cn.caijiajia.channelcore.difference.fql.entity.notify.FqlAccountStateNotify;
import cn.caijiajia.channelcore.entity.mqdto.BlockCodeRabbitMqRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.lend.IBlockCodeService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 分期乐管制码
 *
 * @author wuxiaoxing
 * @date 2023/2/6 16:03
 */
@Slf4j
@Service
public class FqlBlockCodeServiceImpl implements IBlockCodeService {
    @Resource
    private CommonService commonService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;
    @Override
    public String channel() {
        return SystemChannel.FQL.getChannel();
    }

    @Override
    public void blockCodeNotify(BlockCodeRabbitMqRequest request) {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.FQL.getChannel());

        UserApply userApply = userApplyWrapMapper.getUserApply(request.getUid(), SystemChannel.FQL.getChannel());

        if(Objects.isNull(userApply)||!CreditStatusEnum.isAccepted(userApply.getStatus())){
            return;
        }

        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(request.getUid());
        FqlAccountStateNotify fqlAccountStateNotify = FqlAccountStateNotify.builder()
                .openId(userApply.getCuid())
                .userState(CollectionUtils.isNotEmpty(blockCodeBOList) ? 2 : 1)
                .reason("管制")
                .build();

        HttpReqContextLocal.getArgs().put(FqlConstants.BIZ_REQUEST_METHOD, "callback.notify.userStateChange");
        commonService.egressPost(SystemChannel.FQL.getChannel(), "availableQuotaChangeNotify", fqlAccountStateNotify, null, null);
    }

}
