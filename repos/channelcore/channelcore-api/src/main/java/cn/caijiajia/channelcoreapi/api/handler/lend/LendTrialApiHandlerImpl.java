package cn.caijiajia.channelcoreapi.api.handler.lend;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_TRIAL;

/**
 * 借款试算
 *
 * @author liuchenglong
 * @date 2025-02-14 16:29
 */
@Slf4j
@Service
public class LendTrialApiHandlerImpl implements IApiHandler<LendTrialReq, LendTrialResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private LendTrialService lendTrialService;
    @Autowired
    private UserService userService;

    @Override
    public String method() {
        return LEND_TRIAL.getMethod();
    }

    @Override
    public LendTrialResp handle(LendTrialReq lendTrialReq) {
        ValidateUtil.checkArgument(lendTrialReq.getStage() != null, ResponseEnum.PARAM_ERROR, "借款期数不能为空");
        ValidateUtil.checkArgument(lendTrialReq.getStage() > 0, ResponseEnum.PARAM_ERROR, "借款期数必须大于0");

        return lockService.lock(String.format(LockKey.LEND_TRIAL_LOCK_KEY, lendTrialReq.getChannel(), lendTrialReq.getChannelLendTrialSerial()), () -> {
            LendTrialApplyBO lendTrialApplyBO = LendMapping.INSTANCE.convertToLendTrialApplyBO(lendTrialReq);
            // 获取内部用户
            final UserMapping userMapping = userService.getUserMapping(lendTrialApplyBO.getChannel(), lendTrialApplyBO.getCuid(), lendTrialApplyBO.getChannelCreditSerial());
            if (userMapping != null) {
                lendTrialApplyBO.setUid(userMapping.getUid());
                lendTrialApplyBO.setCuid(userMapping.getCuid());
            }
            LendTrialResultBO lendTrialResultBO = lendTrialService.lendTrial(lendTrialApplyBO);
            return RespUtil.createSuccessResp(LendMapping.INSTANCE.convertToLendTrialResp(lendTrialResultBO));
        });
    }

    @Override
    public Class<LendTrialReq> requestClass() {
        return LendTrialReq.class;
    }
}
