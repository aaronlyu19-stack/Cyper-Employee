package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @description: 提交扣款流程-扣款卡次数校验-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:13 下午
 */
@Slf4j
@Service("enjoyCardNumCheckProcess")
public class EnjoyCardNumCheckProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private Configs configs;

    private static String deductCardNumPass = "trailResultCheck";

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-扣款卡次数校验-节点, enjoyCardNumCheckProcess = {}", processContext.getBizSerial());
        String key = adFunctions.getDeductCardCntnKey(enjoyManualDeductContext.getSubmitReq().getDeductCardId(), DateUtil.conver2Str(new Date()));
        if (getDeductCardNum(key) > configs.getManualDeductConfigBo().getCardMaxDeductNum()) {
            throw new CjjClientException(12001, "扣款卡次数超过当天阀值");
        }
        return createSuccessProcessFlag(processContext, deductCardNumPass, Indicator.Y.name());
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyCardNumCheckProcess;
    }
}
