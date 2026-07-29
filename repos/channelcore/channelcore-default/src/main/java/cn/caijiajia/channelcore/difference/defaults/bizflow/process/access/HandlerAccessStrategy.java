package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.ProcessError;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 处理撞库策略返回
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/28
 */
@Slf4j
@Service("handlerAccessStrategy")
public class HandlerAccessStrategy extends BaseChannelProcess {

    @Autowired
    private IAccessLogService accessLogService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        List<AccessStrategyOutBo.AccessMode> accessModeList = FactsUtils.getFactsObj(processContext.getFacts(), StrategyConstants.ACCESS_STRATEGY_RESULT, new TypeToken<List<AccessStrategyOutBo.AccessMode>>() {
        });
        final AccessInBo accessInBo = bizContext.getAccessInBo();
        accessInBo.setAccessStrategyOutBo(AccessStrategyOutBo.builder().accessModes(accessModeList).build());
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_HANDLER_ACCESS_STRATEGY.getCode());
        String errorMsg = ProcessError.SYSTEM_ERROR.getErrorMsg();
        if (e instanceof ServiceException) {
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        AccessInBo accessInBo = bizContext.getAccessInBo();
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        JSONObject extInfo = JSON.parseObject(StringUtils.defaultIfBlank(accessInBo.getAccessExtinfo(), "{}"));
        extInfo.put("if_cache", 0);
        extInfo.put("accessStep", accessInBo.getAccessStep().name());
        accessLogService.saveAccessLog(accessTypeList, accessInBo, Boolean.FALSE, extInfo.toJSONString(), errorMsg);
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "处理撞库策略返回";
    }
}
