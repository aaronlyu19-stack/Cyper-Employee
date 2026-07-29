package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateInput;
import cn.caijiajia.lendengine.rpcservice.vipship.po.EquityCreateResult;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 权益创建执行节点
 *
 * @author 付晓飞
 * @date 2025/6/7 10:38
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_CREATE)
public class BfLendApplyLendEquityCreateModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LoanCorePricingProxyService loanCorePricingProxyService;
    @Autowired
    private EquitySystemRpcService equitySystemRpcService;
    @Autowired
    private EquityService equityService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 判断当前订单是否需要创建权益，或已创建完成，如果不需要或已创建完成直接返回
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        if (!equityInfo.isHasUsedEquity() || StringUtils.isNotBlank(equityInfo.getEquityOrderNo())) {
            return createSuccessProcessResult();
        }
        try {
            // 2. 需要创建，调用权益创建服务
            EquityCreateResult equityOrder = equitySystemRpcService.createEquityOrder(buildEquityCreateInput(context));
            // 3. 构建并保存权益订单(重建订单时为更新权益订单)
            equityInfo.setEquityValue(equityOrder.getEquityAmount());
            equityInfo.setEquityOrderNo(equityOrder.getEquityOrderNo());
            equityService.createOrUpdateEquity(context.getInput().getUid(), lendApplyBo);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("权益创建失败", lendApplyBo.getParentBizSerial()));
            int createRetryTimes = equityInfo.getCreateRetryTimes() + 1;
            equityInfo.setCreateRetryTimes(createRetryTimes);
            EquityConf equityConf = equityService.getEquityConf(lendApplyBo.fetchLendRecordDataBo().getBank(), context.getInput().getUid(), context.getInput().getExposeEquityProductClass());
            // 异常处理，根据重试次数判断是否继续执行 (重试次数为-1时代表一直重试)
            return (equityConf.getCreateRetryCount() != -1 && createRetryTimes >= equityConf.getCreateRetryCount())
                    ? createSuccessProcessResult() : createPausedProcessResult("权益创建重试");
        }

        return createSuccessProcessResult();
    }

    private EquityCreateInput buildEquityCreateInput(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        EquityCreateInput equityCreateInput = new EquityCreateInput();
        equityCreateInput.setUid(context.getInput().getUid());
        equityCreateInput.setBizSerial(lendApplyBo.getParentBizSerial());
        equityCreateInput.setOrderNo(lendApplyBo.getStageOrderNo());
        equityCreateInput.setEquityProductCd(lendApplyBo.getEquityInfo().getEquityProductCd());
        equityCreateInput.setSceneType(lendApplyBo.getEquityInfo().getSceneType());
        equityCreateInput.setEquityToken(lendApplyBo.getEquityInfo().getEquityToken());
        equityCreateInput.setBank(lendApplyBo.fetchLendRecordDataBo().getBank());
        equityCreateInput.setLendAmount(lendApplyBo.fetchAmount().getApplyPrincipal());
        //需要判断是否为api  为api则传给经营 lendSource
        equityCreateInput.setLendSource(lendApplyBo.getLendSource() != null && LendSourceService.isApi(lendApplyBo.getLendSource())  ?
                LendSourceService.getChannel(lendApplyBo.getLendSource()) : null);
        return equityCreateInput;
    }

}
