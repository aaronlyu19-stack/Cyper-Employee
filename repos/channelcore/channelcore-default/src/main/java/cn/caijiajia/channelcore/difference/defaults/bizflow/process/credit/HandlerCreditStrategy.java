package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_HANDLER_CREDIT_STRATEGY_ERROR;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.*;

/**
 * <pre>
 * 进件策略结果处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("handlerCreditStrategy")
public class HandlerCreditStrategy extends BaseChannelProcess {

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        // 获取撞库结果
        JSONObject accessOutPutData = FactsUtils.getFactsObj(processContext.getFacts(), ACCESS_OUTPUT_DATA, new TypeToken<JSONObject>() {
        });
        PreconditionUtil.checkArgument(accessOutPutData != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        // 处理策略返回
        String heightFlag = FactsUtils.getFactsString(processContext.getFacts(), StrategyConstants.CREDIT_STRATEGY_HEIGHTFLAG, StrategyConstants.ACCESS_DENIED);
        String lightFlag = FactsUtils.getFactsString(processContext.getFacts(), StrategyConstants.CREDIT_STRATEGY_LIGHTFLAG, StrategyConstants.ACCESS_DENIED);
        if (StringUtils.isNoneBlank(heightFlag, lightFlag)) {
            String accessHeavy = StrategyConstants.ACCESS_ACCEPTED.equals(heightFlag) ? CommonConsts.ACCESS_ACCEPTED : CommonConsts.ACCESS_DENIED;
            String accessLight = StrategyConstants.ACCESS_ACCEPTED.equals(lightFlag) ? CommonConsts.ACCESS_ACCEPTED : CommonConsts.ACCESS_DENIED;
            accessOutPutData.put(IF_ENT_FLG, accessHeavy);
            accessOutPutData.put(IF_LGT_ENT_FLG, accessLight);
            if (CommonConsts.ACCESS_DENIED.equals(accessLight)) {
                accessOutPutData.remove(CommonConsts.ACCESS_LIGHT_LIST);
            }
            processContext.addFact(ACCESS_OUTPUT_DATA, accessOutPutData);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("handlerCreditStrategy error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_HANDLER_CREDIT_STRATEGY_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "进件策略结果处理";
    }
}
