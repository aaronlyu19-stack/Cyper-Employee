package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 14:34
 */
@Component("lendTrialLightHeavyRouteProcess002")
public class LendTrialLightHeavyRouteProcess002 extends BaseChannelProcess {

    @Resource
    private AccountServiceImpl accountServiceImpl;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        String uid =  FactsUtils.getFactsString(processContext.getFacts(),BizFact.UID.getCode());
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(uid).channel(channel).build());
        processContext.getRequestParam().setUserTradBusineTypeOutBo(userTradBusType);
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        String errorMsg = ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg();
        if (e instanceof ServiceException) {
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        processContext.addFact(BizFact.ERROR_MSG.getCode(), errorMsg);
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "轻重路由";
    }
}
