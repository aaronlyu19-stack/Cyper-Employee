package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author handian
 * @Date 2022/4/21 9:42
 * @Description: 进入场景
 * 1 风控审核拒绝
 * 2 二次风控拒绝
 * 3 资方放款失败无资方
 */
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_HEAVY_TO_LIGHT_PREVIOUS_CHECK)
public class BfLendApplyHeavyToLightPreviousCheckModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    public MagicQueryFunctionService magicQueryFunctionService;

    @Autowired
    private Configs configs;


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        /**
         * 导轻条件：原重资产订单不含优惠券，cash类型，不能是重建的订单。
         * 重转轻场景，剔除优惠券条件
         */
        if (toLightCheck(context, lendApplyBo)) {
            return createSuccessProcessResult();
        }
        //代表风控审核不通过链路且是风控拒绝
        Boolean loanAuditSuccess = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS).orElse(null);
        if (BooleanUtils.isFalse(loanAuditSuccess) && LoanAuditStatusEnum.REJECT != lendApplyBo.fetchLoanAudit().fetchAuditStatusBeforeDockingLend()) {
            return createSuccessProcessResult();
        }
        // 交易白名单
        if (magicQueryFunctionService.whiteListCheck(context.getInput().getUid())) {
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_CHECK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }


    /**
     * 导轻校验
     *
     * @param context     提供贷款申请上下文信息，包括输入参数等。
     * @param lendApplyBo 包含贷款申请业务信息的对象。
     * @return 返回一个布尔值
     */
    private boolean toLightCheck(LendApplyCommitContext context, LendApplyBo lendApplyBo) {
        // 检查是否开启了H2策略转换的灰度开关
        if (StringUtils.isEmpty(ParameterThreadLocal.getUid())) {
            ParameterThreadLocal.setUid(context.getInput().getUid());
        }
        // 重资产交易失败用户触发实验组和对照组
        boolean switchOn = configs.getHeavyToLightTestGrayConfig() == 1;
        // 灰度放入上下文中
        context.getLendApplyBo().setHeavyToLightTestGray(switchOn);
        if (switchOn) {
            return !BizTypeCode.isCash(lendApplyBo.getAccount().getBizType()) ||
                    BooleanUtils.isTrue(lendApplyBo.getPollingHold());
        } else {
            return StringUtils.isNotBlank(context.getInput().getCouponId()) ||
                    !BizTypeCode.isCash(lendApplyBo.getAccount().getBizType()) ||
                    BooleanUtils.isTrue(lendApplyBo.getPollingHold());
        }

    }
}