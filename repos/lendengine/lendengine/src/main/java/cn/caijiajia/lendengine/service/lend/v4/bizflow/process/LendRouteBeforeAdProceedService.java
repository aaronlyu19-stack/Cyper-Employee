package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 准入前筛策略后置处理
 *
 * @author 付晓飞
 * @date 2023/7/12 2:48 下午
 */
@Service
public class LendRouteBeforeAdProceedService extends BizFlowLendService {
    @Override
    public String getBizNodeName() {
        return "准入前筛策略后置处理";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        if (StringUtils.equals(String.valueOf(processContext.getFacts().get(LendRouteV3Constants.YI_DUN_DECISION_RESULT)),
                LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AD_V3, ErrorRspCode.BEFORE_ADMISSION_ERROR.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.BEFORE_ADMISSION_ERROR);
        }
        return createSuccessProcessResult();
    }
}
