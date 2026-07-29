package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import groovy.util.logging.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 联合贷放款后通知资方
 *
 * @author huchen
 * @date 2025/07/17
 */
@Slf4j
@Component
public class FundStandardJointFundLendNotifyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final List<StatusEnum> DONE_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 放款成功 走借据同步
        if (lendResult != null && DONE_STATUS.contains(lendResult.getStatus())) {
            // 构建参数 请求资方 借据生效
            CommonResult commonResult = buildCommonResult(lendTransBo);
            if (commonResult == null || !DONE_STATUS.contains(commonResult.getStatus())) {
                return createPausedProcessResult("联合贷放款后通知资方失败");
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 请求fundgw 获取结果
     *
     * @param lendTransBo lendTransBo
     * @return {@link CommonResult }
     */
    private CommonResult buildCommonResult(LendTransBo lendTransBo) {
        JSONObject requestParam = new JSONObject();
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(lendTransBo.getStageOrderNo());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(lendTransBo.getStageOrderNo());
        LendForm lendForm = lendTransBo.getLendForm();
        requestParam.put(GwParamKeyConstant.BANK, lendTransBo.getBank());
        requestParam.put(GwParamKeyConstant.ASSET_ID, lendForm.getAssetId());
        requestParam.put(GwParamKeyConstant.BIZ_SERIAL, lendForm.getBizSerial());
        requestParam.put(GwParamKeyConstant.ORDER_NO, lendForm.getStageOrderNo());
        requestParam.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getApplyNo());
        requestParam.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        requestParam.put(GwParamKeyConstant.LEND_FORM, lendForm);
        requestParam.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        requestParam.put(GwParamKeyConstant.STAGE_ORDER, stageOrder);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            stagePlans = stagePlans.stream()
                    .sorted(Comparator.comparingInt(StagePlan::getStageNo))
                    .collect(Collectors.toList());
            StagePlan firstStagePlan = stagePlans.get(0);
            StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
            Date firstRepayDate = firstStagePlan.getRepayDate();
            Date lastRepayDate = lastStagePlan.getRepayDate();
            requestParam.put(GwParamKeyConstant.LOAN_START_DATE, firstRepayDate);
            requestParam.put(GwParamKeyConstant.LOAN_END_DATE, lastRepayDate);
        }
        return fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                TransCodeEnum.FUND_LOAN_NOTIFY, JSON.toJSONString(requestParam), CommonResult.class);
    }
}
