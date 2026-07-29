package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.ChannelBizflowFactsContants;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.user.UserBO;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_REGISTER_USER_ERROR;

/**
 * <pre>
 * 用户注册
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("registerUser")
public class RegisterUser extends BaseChannelProcess {
    @Resource
    private UserServiceImpl userService;
    @Autowired
    private ConfigsUtil configsUtil;
    
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String md5 = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.MD5);
        String cuid = creditApplyRequest.getCuid();
        String channel = creditApplyRequest.getChannel();
        UserBaseInfoReq userBaseInfoReq = creditApplyRequest.getUserBaseInfoBO();
        String identificationNo = userBaseInfoReq.getIdentificationNo();
        String mobile = userBaseInfoReq.getMobile();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("userName", userBaseInfoReq.getName());
        log.info("registerUserProcess获取到channel:{} cuid:{} mobile:{}", channel, cuid, mobile);
        // 是否灰度
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, channel, mobile);
        // 新流程
        if (isGray) {
        	UserBO userBO = userService.newUserRegiByRealNameCheck(channel, cuid, identificationNo, mobile, md5);
        	processContext.addFact(CommonConsts.UID, userBO.getUid());
        	JSONObject channelParams = creditApplyRequest.getChannelParams();
        	channelParams.put(ChannelBizflowFactsContants.FACTS_CREDIT_REALNAME_MOBILE_CHANNGE, userBO.getRealNameMobileChannge());
        } else {
        	//注册用户
            UserInfo userInfo = userService.registerUser(channel,cuid, mobile,md5);
            processContext.addFact(CommonConsts.UID, userInfo.getUid());
        }
        return createSuccessProcessResult();
    }

    @Override
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("registerUser error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_REGISTER_USER_ERROR.getCode());
        throw e;
    }

    @Override
    public String getName() {
        return "用户注册";
    }
}
