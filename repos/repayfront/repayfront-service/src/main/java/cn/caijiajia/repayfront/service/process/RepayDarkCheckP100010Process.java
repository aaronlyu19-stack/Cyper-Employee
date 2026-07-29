package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayfront.common.constant.BizFlowFactKeys;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.RefuseRepayInfoBo;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayFrontRouteConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description: 还款黑暗期校验
 * @author: wuqingwu
 * @create: 2023/07/27 15:33
 */
@Slf4j
@Service("repayDarkCheckP100010")
public class RepayDarkCheckP100010Process extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private IFundConfigGather fundConfigGather;

    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Autowired
    private Configs configs;

    private static final Logger logger = Logger.of(log);

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {

        String endFlag = RepayFrontRouteConvertUtils.parseFact(processContext.getFacts().get(BizFlowFactKeys.END_FLAG));
        if(StringUtils.isNotBlank(endFlag) && BizFlowFactKeys.END_RESULT.equals(endFlag)){
            // 前序逻辑已触发拦截，不进行后续判断。流程可以结束
            return createSuccessProcessResult();
        }
        if(configs.getNewCheckDarkGrayUidConf().stream().noneMatch(repayOrderBo.getUid()::startsWith)){
            // 灰度外 流程可以结束
            Map<String, Object> facts = processContext.getFacts();
            facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);
            return createSuccessProcessResult();
        }

        String darkPeriodMsg = repayRuleConfigService.repayDarkPeriodBlock(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId(), repayOrderBo.getUid());
        //如果在黑暗期内,走后续策略决策
        if (StringUtils.isNotBlank(darkPeriodMsg)) {
            repayOrderBo.setRefuseRepayInfo(RefuseRepayInfoBo.builder().code(ErrorResponseConstants.DARK_PERIOD.getCode()).msg(darkPeriodMsg).build());
            return createSuccessProcessResult();
        }
        // 非黑暗期, 流程可以结束
        Map<String, Object> facts = processContext.getFacts();
        facts.put(BizFlowFactKeys.END_FLAG, BizFlowFactKeys.END_RESULT);
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
