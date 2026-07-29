package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.esign.FundStandardContractObtainDataService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CREDIT_APPLY_NO;

/**
 * 授信取数
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_PREPARE)
public class FundStandardCreditFetchDataProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Resource(name = "commonCreditApplyService")
    private ICreditApplyService creditApplyService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private FundStandardContractObtainDataService fundStandardContractObtainDataService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_CREDIT_FETCH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        try {
            return super.process(context);
        } finally {
            FundCoreLendFlowHelper.setLendCreditFetch(context);

        }
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            // 是否命中断直连模式
            if (StringUtils.isBlank(lendTransBo.getLendForm().getCutLineMode()) && StringUtils.isBlank(lendTransBo.getLendForm().getExecuteMode())) {
                JSONObject dataJson = creditApplyService.obtainDataByStrategy(lendTransBo);
                if (dataJson == null) {
                    log.warn("授信体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial());
                    return createPausedProcessResult("授信体系化取数失败");
                }

                if (lendTransBo.getDataJson() != null) {
                    lendTransBo.getDataJson().putAll(dataJson);
                } else {
                    lendTransBo.setDataJson(dataJson);
                }

                if (lendTransBo.getLendProcess() == null) {
                    lendTransBo.setLendProcess(new LendProcessParam());
                }
            }

            // 流水号生成
            String seqNo = sequenceUtil.getSeqNo(lendTransBo.getBank(), BizSupportEnum.CREDIT);
            lendTransBo.getLendProcess().setCreditApplyNo(seqNo);
            lendTransBo.getDataJson().put(CREDIT_APPLY_NO, seqNo);

            // 添加其他参数
            tryAddExtralParams(lendTransBo);

            // 获取序列号并保存到数据库中
            if (!Strings.isNullOrEmpty(seqNo) && lendTransBo.getBizSupport() != BizSupportEnum.ID_CARD_CHANGE_NOTIFY) {
                creditInfoService.saveCreditApplyNoToCreditInfo(lendTransBo.getCreditInfoCondition(), seqNo);
            }

            fundStandardContractObtainDataService.setLprResult(lendTransBo);

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("授信体系化取数失败,bizSerial={}", lendTransBo.getLendForm().getBizSerial(), e);
            return createPausedProcessResult("授信体系化取数失败");
        }
    }

    /**
     * 尝试添加其他扩展参数
     *
     * @param lendTransBo
     * @author bazhandao
     * @date 2023-12-27
     */
    private void tryAddExtralParams(LendTransBo lendTransBo) {
        try {
            //计算ARP月利率
            LendForm lendForm = lendTransBo.getLendForm();
            if (lendForm.getAnnualFeeRate() != null) {
                BigDecimal arpMonthRate = FunctionTools.calcMonthFeeRate(lendForm.getAnnualFeeRate().divide(BigDecimal.valueOf(100), 6, BigDecimal.ROUND_HALF_UP), lendForm.getTotalStage(), lendForm.getAmount());
                lendTransBo.getDataJson().put("arpMonthRate", arpMonthRate.multiply(BigDecimal.valueOf(100)).setScale(6, BigDecimal.ROUND_HALF_UP).toString());
            }
        } catch (Exception e) {
            log.warn("授信取数,尝试添加其他扩展参数出错,bizSerial={}", lendTransBo.getBizSerial(), e);
        }
    }

}
