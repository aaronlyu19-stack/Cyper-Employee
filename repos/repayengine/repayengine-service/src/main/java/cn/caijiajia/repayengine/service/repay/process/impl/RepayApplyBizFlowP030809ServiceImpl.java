package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 快鱼业务处理
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030809ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030809;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
