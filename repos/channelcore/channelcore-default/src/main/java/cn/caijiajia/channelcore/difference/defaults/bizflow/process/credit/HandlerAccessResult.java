package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.credit.CreditStrategyInBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.ParamUtil;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_HANDLER_ACCESS_RESULT_ERROR;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.*;

/**
 * <pre>
 * 处理撞库结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("handlerAccessResult")
public class HandlerAccessResult extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        AccessInBo accessInBo = bizContext.getAccessInBo();
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        String lawId = creditApplyRequest.getLawId();
        PreconditionUtil.checkArgument(accessInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String hasAccess = FactsUtils.getFactsString(processContext.getFacts(), BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        if (Indicator.Y.name().equals(hasAccess)) {
            JSONObject accessOutPutData = new JSONObject();
            if (HttpReqContextLocal.getArgs().containsKey(ACCESS_OUTPUT_DATA)) {
                accessOutPutData = (JSONObject) HttpReqContextLocal.getArgs().get(ACCESS_OUTPUT_DATA);
            }
            processContext.addFact(MD5, accessInBo.getMd5());
            processContext.addFact(ACCESS_OUTPUT_DATA, accessOutPutData);
            //if_lgt_ent_flg（指的是导给轻资产的用户是否准入） 1：准入、0:不准入
            processContext.addFact(ACCESS_DIVERSION_FLAG, !ACCESS_ACCEPTED.equals(accessOutPutData.getString(IF_ENT_FLG)) && ACCESS_ACCEPTED.equals(accessOutPutData.getString(IF_LGT_ENT_FLG)));
            // 判断是否执行进件策略
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
            boolean creditStrategy = channelConfig.getCreditConfig().isCreditStrategy();
            if (creditStrategy) {
                String accessHeavy = accessOutPutData.getString(IF_ENT_FLG);
                String accessLight = accessOutPutData.getString(IF_LGT_ENT_FLG);
                CreditStrategyInBo creditStrategyInBo = new CreditStrategyInBo();
                creditStrategyInBo.setChannel(accessInBo.getChannel());
                creditStrategyInBo.setHeightFlag(CommonConsts.ACCESS_ACCEPTED.equals(accessHeavy) ? StrategyConstants.ACCESS_ACCEPTED : StrategyConstants.ACCESS_DENIED);
                creditStrategyInBo.setLightFlag(CommonConsts.ACCESS_ACCEPTED.equals(accessLight) ? StrategyConstants.ACCESS_ACCEPTED : StrategyConstants.ACCESS_DENIED);
                if (accessOutPutData.containsKey(CommonConsts.ACCESS_LIGHT_LIST)) {
                    creditStrategyInBo.setLightList(accessOutPutData.getJSONArray(CommonConsts.ACCESS_LIGHT_LIST).toJavaList(String.class));
                }
                final Map<String, Object> param = ParamUtil.beanToMap(creditStrategyInBo);
                param.put(StrategyConstants.STRATEGY_PARAM_UID, accessInBo.getMd5());
                processContext.addFacts(param);
                processContext.addFact(BizFact.CREDIT_STRATEGY.getCode(), Indicator.Y.name());
            }
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.N.name());
        } else {
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
            processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        }
        
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("handlerAccessResult error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_HANDLER_ACCESS_RESULT_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "处理撞库结果";
    }
}
