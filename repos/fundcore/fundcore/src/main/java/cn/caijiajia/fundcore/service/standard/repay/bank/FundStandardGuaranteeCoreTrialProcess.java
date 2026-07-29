package cn.caijiajia.fundcore.service.standard.repay.bank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.guarantcore.GuaranteeCoreService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.guaranteecore.common.resp.BankPlanTrialResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 担保核心试算
 * 资方回购，调用资方回购试算存在本息罚成分，需要按照资方的试算成分，计算联合担保各比例的成分金额
 *
 * @author 黄士民
 * @date 2025/8/13 15:54
 */
@Service
public class FundStandardGuaranteeCoreTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private GuaranteeCoreService guaranteeCoreService;

    @Autowired
    private StageOrderService stageOrderService;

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
        // 获取回购首期
        Integer stageNo = repayTransBo.getStageNoList().get(0);
        // 资方试算信息
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        // 调用担保核心试算
        Map<String, List<BankPlanTrialResp>> stringBankPlanTrialRespMap = guaranteeCoreService.guaranteeCoreTrial(stageOrder, repayTrialResp, stageNo);

        if (stringBankPlanTrialRespMap == null || !stringBankPlanTrialRespMap.containsKey(zhxGuaranteeCompanyName)) {
            return createPausedProcessResult(stringBankPlanTrialRespMap == null ? "融担试算失败" : "无中禾信担保数据");
        }

        // 判读另一家融担是否非中禾信
        String otherGuaranteeCompanyName = stringBankPlanTrialRespMap.keySet().stream()
                .filter(key -> !key.equals(zhxGuaranteeCompanyName)).findFirst()
                .orElseThrow(() -> new RuntimeException("融担系统无非中禾信担保数据"));

        JSONObject guaranteeSplitMap = new JSONObject();
        // 两家担保公司分成金额计算
        guaranteeSplitMap.put("guaranteeZHX", guaranteeCoreService.buildGuaranteeTrialInfo(stringBankPlanTrialRespMap.get(zhxGuaranteeCompanyName), stageNo));
        guaranteeSplitMap.put("guaranteeOther", guaranteeCoreService.buildGuaranteeTrialInfo(stringBankPlanTrialRespMap.get(otherGuaranteeCompanyName), stageNo));
        repayTransBo.getDataJson().put("unionGranteeAmountInfo", guaranteeSplitMap);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getName();
    }
}
