package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.trial;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 15:49
 */
@Slf4j
@Component("lendTrialCheck001")
public class LendTrialCheck001 extends BaseChannelProcess {

    @Resource
    private IUserService userService;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        LendTrialRequest request = bizContext.getLendTrialRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        processContext.addFact(BizFact.UID.getCode(), userInfo.getUid());
        UserVo userVo = userFeignClient.getUserInfo(userInfo.getUid());
        if (userInfoHelper.isUserCancelled(userVo)) {
            log.warn("此用户账户注销! uid:{} ", userInfo.getUid());
            //账户注销
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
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
        return "试算校验";
    }
}
