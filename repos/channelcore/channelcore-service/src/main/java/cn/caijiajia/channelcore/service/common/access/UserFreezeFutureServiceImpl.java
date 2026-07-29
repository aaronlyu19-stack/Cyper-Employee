package cn.caijiajia.channelcore.service.common.access;

import cn.caijiajia.accountbalance.common.constant.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class UserFreezeFutureServiceImpl extends AbsAccessFutureCall {
    @Resource
    private IAccountService accountService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private CreditAccountFeignClient creditAccountFeignClient;

    @Override
    public String getTargeKey() {
        return AccessTargetBizFlowEnum.ACC_RULE_NOT_USER_FREEZE.getTargetKey();
    }

    @Override
    public Boolean when(Map<String, Object> fact) {
        return true;
    }

    @Override
    public String then(Map<String, Object> fact) {
        String userFreezeTag = ACCESS_TARGE_TRUE;
        Object uidObj = fact.get(ACCESS_RUN_ARGUMENT_UID);
        if (null == uidObj) {
            logger.warn(">>>>警告.参数不合法 直接返回 false");
            return ACCESS_TARGE_DEFAULT;
        }
        String channel = HttpReqContextLocal.getChannel(), uid = uidObj.toString();

        try {
            logger.info("准入判断 查询账户是否冻结,uid={},channel={}", uid, channel);
            String businessType = configsUtil.getChannelBusinessType(channel);
            List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimits(uid, Lists.newArrayList(businessType), false);
            if(CollectionUtils.isNotEmpty(getLimitRespList)){
                for(GetLimitResp getLimitResp:getLimitRespList){
                    if(getLimitResp!=null && AccountStatusEnum.FROZEN.name().equals(getLimitResp.getAccountStatus())) {
                        logger.info("此用户账户被冻结! uid:" + uid);
                        userFreezeTag=ACCESS_TARGE_FALSE;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("调用管制码结果异常! uid:" + uidObj, e);
            userFreezeTag = ACCESS_TARGE_DEFAULT;
        }
        return userFreezeTag;
    }


}