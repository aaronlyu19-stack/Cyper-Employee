package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 检查授信结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("checkCreditResult")
public class CheckCreditResult extends BaseChannelProcess {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String channel = creditApplyRequest.getChannel();
        String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);
        String creditResult = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CREDIT_RESULT.getCode(), Indicator.N.name());
        UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
        if (ua != null && Indicator.Y.name().equals(creditResult)) {
            return createSuccessProcessResult();
        }
        return createCallbackProcessResult("等待授信结果回调");
    }

    @Override
    public String getName() {
        return "检查授信结果";
    }
}
