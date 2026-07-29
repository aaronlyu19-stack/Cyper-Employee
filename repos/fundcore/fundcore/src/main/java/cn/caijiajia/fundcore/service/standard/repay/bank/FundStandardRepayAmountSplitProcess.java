package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.guarantcore.GuaranteeCoreService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.guaranteecore.common.resp.GuaranteeComponentCalculateResp;
import cn.caijiajia.guaranteecore.common.resp.GuaranteeOrderInfoResp;
import cn.caijiajia.guaranteecore.common.resp.GuaranteePlanInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.ErrorResponse.GUARANTEE_SPLIT_AMOUNT_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.GUARANTEE_SPLIT_AMOUNT_ERROR_MSG;

/**
 * 推送金额拆分
 * 默认调用担保核心获取2:8比例拆分后的金额成份
 *
 * @author zengxiaojie
 */
@Service
public class FundStandardRepayAmountSplitProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private GuaranteeCoreService guaranteeCoreService;


    /**
     * 获取融担拆分金额
     *
     * @param processContext 业务流上下文
     * @param repayTransBo   还款业务对象
     * @return 业务处理结果
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 非代偿逻辑，不需要
        if (!repayTransBo.getIsMargin()) {
            return createSuccessProcessResult();
        }

        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(repayTransBo.getOrderNo());

        // 如果不是联保担保，不需要设置拆分金额，直接返回
        if (!CutLineModelEnum.CUT_LINE_MODE_UNION.getModel().equals(stageOrder.getGuaranteeModel())) {
            return createSuccessProcessResult();
        }

        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        if (orderExtendBo == null) {
            return createPausedProcessResult("订单扩展信息解析失败");
        }

        // 由于联保肯定有一个中禾信，所以先确定中禾信，剩下的就是其他融担公司
        String zhxGuaranteeCompanyName = guaranteeCoreService.getZHXCompanyName(orderExtendBo);
        if (Strings.isNullOrEmpty(zhxGuaranteeCompanyName)) {
            return createPausedProcessResult("联保无中禾信担保");
        }
        List<Integer> stageNoList = Optional.ofNullable(repayTransBo.getStagePlans())
                .filter(CollectionUtils::isNotEmpty)
                .map(plans -> plans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()))
                .orElseGet(repayTransBo::getStageNoList);
        // 调用融担获取本息拆分金额，by担保公司分组
        Map<String, GuaranteeOrderInfoResp> guaranteeOrderMap = guaranteeCoreService.getGuaranteeOrderInfoRespMap(repayTransBo.getOrderNo(), stageNoList);

        // 获取中禾信融担里面主担保公司的金额
        GuaranteeOrderInfoResp zhxGuaranteeOrder = guaranteeOrderMap.get(zhxGuaranteeCompanyName);
        if (zhxGuaranteeOrder == null) {
            throw new RuntimeException("无中禾信担保取值错误:" + zhxGuaranteeCompanyName);
        }

        // 获取非中禾信融担公司金额
        GuaranteeOrderInfoResp otherGuaranteeOrder = guaranteeOrderMap.values().stream()
                .filter(guaranteeOrderInfo -> !zhxGuaranteeCompanyName.equals(guaranteeOrderInfo.getGuaranteeCompany()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("融担系统无非中禾信担保数据"));

        HashMap guaranteeSplitMap = new HashMap<>(2);
        // 拆分后中禾信的本息罚总金额
        HashMap<String, Integer> zhxSplitAmount;

        // 拆分后非中禾信的本息罚总金额
        HashMap<String, Integer> otherSplitAmount;

        // 判断是否有罚息，如果有，调用融担获取分析拆分金额
        if (repayTransBo.getRepayTrialResp() != null && repayTransBo.getRepayTrialResp().getPenaltyInterest() != null
                && repayTransBo.getRepayTrialResp().getPenaltyInterest().compareTo(BigDecimal.ZERO) > 0) {
            List<GuaranteeComponentCalculateResp> guaranteeComponentCalculateResp = guaranteeCoreService.getGuaranteeComponentCalculateResp(repayTransBo.getOrderNo(),
                    repayTransBo.getStageNoList().get(0), repayTransBo.getRepayTrialResp());
            GuaranteeComponentCalculateResp zhxCalculateAmount = guaranteeComponentCalculateResp.stream()
                    .filter(calculateAmountResp -> zhxGuaranteeCompanyName.equals(calculateAmountResp.getGuaranteeCompany()))
                    .findFirst().orElseThrow(() -> new RuntimeException("融担拆分无中禾信金额成份"));

            GuaranteeComponentCalculateResp otherCalculateAmount = guaranteeComponentCalculateResp.stream()
                    .filter(calculateAmountResp -> !zhxGuaranteeCompanyName.equals(calculateAmountResp.getGuaranteeCompany()))
                    .findFirst().orElseThrow(() -> new RuntimeException("融担拆分无非中禾信金额成份"));

            zhxSplitAmount = buildGuaranteeAmount(zhxGuaranteeOrder, zhxCalculateAmount);
            otherSplitAmount = buildGuaranteeAmount(otherGuaranteeOrder, otherCalculateAmount);
        } else {
            zhxSplitAmount = buildGuaranteeAmount(zhxGuaranteeOrder, null);
            otherSplitAmount = buildGuaranteeAmount(otherGuaranteeOrder, null);
        }

        guaranteeSplitMap.put("guaranteeZHX", zhxSplitAmount);
        guaranteeSplitMap.put("guaranteeOther", otherSplitAmount);

        JSONObject dataJson = Optional.ofNullable(repayTransBo.getDataJson()).orElseGet(JSONObject::new);
        dataJson.put("unionGranteeAmountInfo", guaranteeSplitMap);
        repayTransBo.setDataJson(dataJson);

        return createSuccessProcessResult();
    }

    /**
     * 构造各融担公司金额，主要是本金、利息、总金额
     *
     * @param guaranteeOrder 融担公司的本息总金额
     * @param calculateResp  拆分的罚息金额
     * @return 组装好的成份金额
     */
    private HashMap<String, Integer> buildGuaranteeAmount(GuaranteeOrderInfoResp guaranteeOrder, GuaranteeComponentCalculateResp calculateResp) {
        if (CollectionUtils.isEmpty(guaranteeOrder.getPlanInfoRespList())) {
            throw new CjjServerException(GUARANTEE_SPLIT_AMOUNT_ERROR_CODE, GUARANTEE_SPLIT_AMOUNT_ERROR_MSG);
        }

        HashMap<String, Integer> componentMap = new HashMap<>(8);
        GuaranteePlanInfoResp planInfoResp = guaranteeOrder.getPlanInfoRespList().get(0);
        componentMap.put(ComponentsEnum.PRINCIPAL.name(), planInfoResp.getDuePrincipal());
        componentMap.put(ComponentsEnum.FEE.name(), planInfoResp.getDueInterest());
        componentMap.put(ComponentsEnum.AMOUNT.name(), planInfoResp.getDueTotalAmount());

        // 设置罚息
        if (calculateResp != null && calculateResp.getDuePen() != null) {
            componentMap.put(ComponentsEnum.INTEREST.name(), calculateResp.getDuePen());
            componentMap.put(ComponentsEnum.AMOUNT.name(), planInfoResp.getDueTotalAmount() + calculateResp.getDuePen());
        }

        return componentMap;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
