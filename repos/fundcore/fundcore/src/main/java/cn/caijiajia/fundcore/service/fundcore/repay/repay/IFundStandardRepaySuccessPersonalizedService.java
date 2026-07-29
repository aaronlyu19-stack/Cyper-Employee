package cn.caijiajia.fundcore.service.fundcore.repay.repay;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;

import java.math.BigDecimal;

/**
 * 标准还款-还款成功后个性化处理
 *
 * @author liuchenglong
 * @date 2022/07/07/11:29
 */
public interface IFundStandardRepaySuccessPersonalizedService {

    /**
     * 组装stage_plan拓展参数
     *
     * @param bizSerial           流水号
     * @param stagePlan           还款计划
     * @param repayTotal          还款总额
     * @param subtractAmount      用于计算shuheAmount，当做减数
     * @param stagePlanStatusEnum 还款计划状态
     * @param repayTransBo        还款流程bo参数，可用于可行化处理拓展参数
     * @return stage_plan拓展参数
     */
    String assembleExtraParam(String bizSerial, StagePlan stagePlan,
                              Integer repayTotal, BigDecimal subtractAmount,
                              StagePlanStatusEnum stagePlanStatusEnum,
                              RepayTransBo repayTransBo);


    /**
     * payment扣款成功后执行个性操作
     *
     * @param repayTransBo 还款参数
     * @return 操作结果
     */
    default ProcessResult doAfterPaymentSuccess(RepayTransBo repayTransBo) {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).isSaveProcessInfo(true).build();
    }
}
