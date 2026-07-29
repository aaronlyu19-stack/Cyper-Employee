package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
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
 * @program: accountingoperation-parent
 * @description: 扣款卡次数校验
 * @author: moruihai
 * @create: 2021-08-02 20:40
 **/
@Service("manualDeductCardNumCheckProcess")
@Slf4j
public class ManualDeductCardNumCheckProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {


    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private Configs configs;

    private static String deductCardNumPass = "deductCardNumPass";

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        // 扣款卡号是否可以为空
        boolean cardNumberBeEmpty = manualDeductContext.getCardNumberBeEmpty();
        String key = adFunctions.getDeductCardCntnKey(manualDeductContext.getSubmitReq().getDeductCardId(), DateUtil.conver2Str(new Date()));
        if(!cardNumberBeEmpty && getDeductCardNum(key) > configs.getManualDeductConfigBo().getCardMaxDeductNum()){
            throw new CjjClientException(12001, "扣款卡次数超过当天阀值");
        }

        return createSuccessProcessFlag(processContext,deductCardNumPass, Indicator.Y.name());
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductCardNumCheckProcess;
    }
}
