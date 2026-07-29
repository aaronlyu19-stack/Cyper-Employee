package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy;


/**
 * 还享花-人工扣扣-bizflow
 */

import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public abstract class AbstractEnjoyManualDeductBizFlowService<T> extends BaseBizFlowProcess<T> {

    @Autowired
    private CacheService cacheService;

    @Override
    protected ProcessResult doProcess(ProcessContext<T> processContext, T t) {
        try {
            ProcessResult result = process(processContext, t);
            return result;
        } catch (Exception ex) {
            log.warn(String.format("BizFlow occur error by bizSerial %s", processContext.getBizSerial()), ex);
            return createErrorProcessResult(ex.getMessage());
        }
    }

    public ProcessResult process(ProcessContext<T> processContext, T t) {
        return null;
    }

    @Override
    public String getName() {
        EnjoyBizFlowNodeEnum currentBizFlowNode = this.getCurrentBizFlowNode();
        return new StringBuilder(currentBizFlowNode.name()).append("-").append(currentBizFlowNode.getDesc()).toString();
    }

    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        throw new CjjClientException(ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getCode(), ErrorCode.ERR_RETURN_BIZ_FLOW_NODE.getValue());
    }

    protected ProcessResult createSuccessProcessFlag(ProcessContext<T> processContext, String key, String value) {
        processContext.getFacts().put(key, value);
        return createSuccessProcessResult();
    }


    protected Long getDeductCardNum(String key) {
        String numStr = cacheService.get(key);
        return StringUtils.isBlank(numStr) ? 0L : Long.valueOf(numStr);
    }
}
