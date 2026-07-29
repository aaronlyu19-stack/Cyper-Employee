package cn.caijiajia.fundcore.service.pipeline.lend.backtracking;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BackTrackingQueryBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BackTrackingEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.lend.backtracking.LendBackTrackingServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.BackTrackingConstant.*;

/**
 * 补录查询流程
 *
 * @author liuchenglong
 * @date 2021/09/26 下午5:39
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LendBackTrackingQueryProcess extends AutoNameProcess<LendTransBo> {

    private final LendBackTrackingServiceFactory backTrackingServiceFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("补录查询流程 lendTransBo:{}", JSON.toJSONString(lendTransBo));
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            String bankSupport = lendForm.getBank();
            Map<String, String> lendExtParam = lendTransBo.getLendProcess().getLendResult().getLendExtParam();
            String redistributeFlag = lendExtParam.get(REDISTRIBUTE_FLAG);
            String uid = lendTransBo.getLendForm().getUid();
            String bank = lendTransBo.getLendForm().getBank();
            QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
            BackTrackingQueryBo backTrackingQueryBo = BackTrackingQueryBo.build()
                    .setBank(bank)
                    .setUid(uid)
                    .setLoanNo(lendResult.getApplyNo())
                    .setRedistributeFlag(redistributeFlag)
                    .setInputType(BackTrackingEnum.getItem(redistributeFlag).getInputType());
            QuotaHandleResult result = backTrackingServiceFactory.getCreditAccountService(lendTransBo.getLendForm().getBank()).query(backTrackingQueryBo);
            if (result != null && Objects.equals(result.getStatus(), StatusEnum.SUCCESS)) {
                // 将补录查询结果放入 lendTransBo
                Map<String, String> resultLendExtParam = result.getLendExtParam();
                lendExtParam.put(REDISTRIBUTE_FLAG, redistributeFlag);
                lendExtParam.put(INPUT_TYPE, backTrackingQueryBo.getInputType());
                lendExtParam.put(ISK_INPUT, resultLendExtParam.get(ISK_INPUT));
                lendExtParam.put(AGREEMENT, resultLendExtParam.get(AGREEMENT));
                lendExtParam.put(AGREEMENT_COMMON, resultLendExtParam.get(AGREEMENT_COMMON));
                lendExtParam.put(AGREEMENT_LOAN, resultLendExtParam.get(AGREEMENT_LOAN));
                lendExtParam.put(NEED_IMAGE, resultLendExtParam.get(NEED_IMAGE));
                return createSuccessProcessResult();
            }
            log.warn("{}补录查询流程失败，等待重试，请求参数，lendExtParam:{}, backTrackingApplyBo:{}",
                    bankSupport, JSON.toJSONString(lendExtParam), JSON.toJSONString(backTrackingQueryBo));
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        } catch (Exception e) {
            log.warn("补录查询失败", e);
            return createPausedProcessResult("补录查询失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
