package cn.caijiajia.channelcoreapi.api.handler.lend;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.PreLendTrialReq;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.PreLendTrialApplyBO;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcoreapi.constants.Method.NO_UID_LEND_TRIAL;

/**
 * 无uid借款试算
 *
 * @author liuchenglong
 * @date 2025-06-25 15:40
 */
@Slf4j
@Service
public class LendTrialWithoutUidApiHandlerImpl implements IApiHandler<PreLendTrialReq, LendTrialResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private LendTrialService lendTrialService;

    @Override
    public String method() {
        return NO_UID_LEND_TRIAL.getMethod();
    }

    @Override
    public LendTrialResp handle(PreLendTrialReq preLendTrialReq) {
        ValidateUtil.checkArgument(preLendTrialReq.getStage() != null, ResponseEnum.PARAM_ERROR, "借款期数不能为空");
        ValidateUtil.checkArgument(preLendTrialReq.getStage() > 0, ResponseEnum.PARAM_ERROR, "借款期数必须大于0");

        return lockService.lock(String.format(LockKey.LEND_TRIAL_LOCK_KEY, preLendTrialReq.getChannel(), preLendTrialReq.getChannelLendTrialSerial()), () -> {
            PreLendTrialApplyBO preLendTrialApplyBO = LendMapping.INSTANCE.convertToPreLendTrialApplyBO(preLendTrialReq);
            LendTrialResultBO lendTrialResultBO = lendTrialService.lendTrialWithoutUid(preLendTrialApplyBO);
            return RespUtil.createSuccessResp(LendMapping.INSTANCE.convertToLendTrialResp(lendTrialResultBO));
        });
    }

    @Override
    public Class<PreLendTrialReq> requestClass() {
        return PreLendTrialReq.class;
    }
}
