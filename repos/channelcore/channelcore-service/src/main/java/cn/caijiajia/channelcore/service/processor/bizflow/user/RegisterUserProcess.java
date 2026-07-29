package cn.caijiajia.channelcore.service.processor.bizflow.user;

import java.util.Map;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONObject;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.user.UserBO;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ChannelBizflowFactsContants;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.processor.bizflow.ChannelCoreBizflowProcess;
import lombok.extern.slf4j.Slf4j;

/**
 * @author xun.wang
 * @description RegisterUserProcess
 * @date 2020/7/15 10:45 上午
 */
@Slf4j
@Component
public class RegisterUserProcess extends ChannelCoreBizflowProcess {
    @Resource
    private IUserService userService;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request) {
        Map<String, Object> facts = processContext.getFacts();
        CreditApplyRequest creditApplyRequest = request.getCreditApplyRequest();
        UserBaseInfoReq userBaseInfoReq =creditApplyRequest.getUserBaseInfoBO();
        String cuid = (String) facts.get("userId");
        String mobile = userBaseInfoReq.getMobile();
        String identificationNo = userBaseInfoReq.getIdentificationNo();
        String channel = (String) facts.get("channel");
        HttpReqContextLocal.getArgs().put("userName",userBaseInfoReq.getName());
        log.info("registerUserProcess获取到channel:{} cuid:{} mobile:{}", channel,cuid, mobile);
        // 是否灰度
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, channel, mobile);
        // 新流程
        if (isGray) {
        	UserBO userBO = userService.newUserRegiByRealNameCheck(channel, cuid, identificationNo, mobile, (String) facts.get("md5"));
        	facts.put("uid",userBO.getUid());
        	JSONObject channelParams = creditApplyRequest.getChannelParams();
        	channelParams.put(ChannelBizflowFactsContants.FACTS_CREDIT_REALNAME_MOBILE_CHANNGE, userBO.getRealNameMobileChannge());
        } else {
        	//注册用户
            UserInfo userInfo = userService.registerUser(channel,cuid, mobile,(String) facts.get("md5"));
            facts.put("uid",userInfo.getUid());
        }
        return true;
    }

    @Override
    public ChannelBusinessErrorEnum defaultResponseResult() {
        return ChannelBusinessErrorEnum.SERVICE_ERROR;
    }

    @Override
    public String getName() {
        return "registerUserProcess";
    }
}
