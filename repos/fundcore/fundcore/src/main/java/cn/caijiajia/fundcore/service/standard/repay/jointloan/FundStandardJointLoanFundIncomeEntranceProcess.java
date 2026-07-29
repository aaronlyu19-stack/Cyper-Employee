package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.jointloan.JointLoanIncomeDetailBO;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanIncomeDetailBO;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.IS_JOINT_LOAN;
import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.JOINT_LOAN_REPAY_PLAN_DETAIL;

/**
 * 联合贷小贷入账后资方入账入口process
 *
 * @author huchen
 * @date 2025/07/17
 */
@Slf4j
@Component
public class FundStandardJointLoanFundIncomeEntranceProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Resource
    private TransLogService transLogService;
    @Resource
    private StageOrderService stageOrderService;
    private static final String INCOME_NOTIFY_SUFFIX = "INCOME_NOTIFY";
    private static final String JOINT_ASSET = "jointAssetId";
    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        // 查询联合贷子借据分账明细
        JointLoanIncomeDetailBO jointLoanRepayPlanResult = queryJointLoanRepayPlanResult(repayTransBo);
        if (jointLoanRepayPlanResult == null) {
            return  createPausedProcessResult("查询子借据分账明细失败，待重试！");
        }
        // 组建资方的repayTransBo
        buildFundRepayTransBo(repayTransBo, jointLoanRepayPlanResult);
        // 记录translog
        recordTransLog(repayTransBo, transLog, jointLoanRepayPlanResult);
        return createSuccessProcessResult();
    }

    /**
     * 记录推送资方的translog
     *
     * @param repayTransBo repayTransBo
     */
    private void recordTransLog(RepayTransBo repayTransBo, TransLog orginTransLog, JointLoanIncomeDetailBO jointLoanRepayPlanResult) {
        SubLoanIncomeDetailBO subLoanIncomeDetailBO = jointLoanRepayPlanResult.getSubLoanIncomeDetails().stream()
                .filter(incomeDetail -> Boolean.TRUE.equals(incomeDetail.isJointFund())).findFirst().orElse(null);
        // 不变的值从原始translog中复制
        TransLog pushFundTransLog = new TransLog();
        pushFundTransLog.setTransSerial(UuidUtils.getUuid());
        pushFundTransLog.setBizSerial(repayTransBo.getBizSerial());
        pushFundTransLog.setTransType(TransType.INCOME.name());
        pushFundTransLog.setSubTransType(String.join(CommonConstant.KEY_JOIN, repayTransBo.getBank(), INCOME_NOTIFY_SUFFIX));
        pushFundTransLog.setStageOrderNo(orginTransLog.getStageOrderNo());
        pushFundTransLog.setSerialNo(repayTransBo.getRepayApplyNo());
        pushFundTransLog.setBeginStage(orginTransLog.getBeginStage());
        pushFundTransLog.setEndStage(orginTransLog.getEndStage());
        pushFundTransLog.setResult(StatusEnum.UNKNOWN.name());
        pushFundTransLog.setUid(orginTransLog.getUid());
        pushFundTransLog.setAmount(subLoanIncomeDetailBO != null ? subLoanIncomeDetailBO.getSubRepayAmount() : orginTransLog.getAmount());
        pushFundTransLog.setReconState(ReconResultStatus.UNRECON.toString());
        pushFundTransLog.setBank(orginTransLog.getBank());
        pushFundTransLog.setDeductChannel(orginTransLog.getDeductChannel());
        pushFundTransLog.setMerchDate(new Date());
        transLogService.insertTransLog(pushFundTransLog);
    }

    /**
     * 构建资方入账的transBo
     *
     * @param repayTransBo repayTransBo
     * @param jointLoanIncomeDetailBO jointLoanIncomeDetailBO
     */
    private void buildFundRepayTransBo(RepayTransBo repayTransBo, JointLoanIncomeDetailBO jointLoanIncomeDetailBO) {
        // 把联合贷标记清除，切回资方自主的流程
        repayTransBo.setJointLoan(false);
        // 把分账明细放入dataJson中
        repayTransBo.getDataJson().put(JOINT_LOAN_REPAY_PLAN_DETAIL, jointLoanIncomeDetailBO);
        repayTransBo.getDataJson().put(IS_JOINT_LOAN, Boolean.TRUE);
        // 设置新资方流水号
        repayTransBo.setBizSerial(String.join(CommonConstant.KEY_JOIN, repayTransBo.getBizSerial(), INCOME_NOTIFY_SUFFIX));
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 查询联合还贷计划结果
     *
     * @param repayTransBo repayTransBo
     * @return {@link RepayPlanStoreResult }
     */
    private JointLoanIncomeDetailBO queryJointLoanRepayPlanResult(RepayTransBo repayTransBo) {
        JointLoanIncomeDetailBO jointLoanIncomeDetailBO = fundGatewayAdaptor.sendMsg(repayTransBo.getLeadBank(),
                TransCodeEnum.PAYMENT_QUERY,
                JSON.toJSONString(repayTransBo),
                JointLoanIncomeDetailBO.class);
        // 设置联合行标识
        setJointLoanFlag(jointLoanIncomeDetailBO, repayTransBo);
        return jointLoanIncomeDetailBO;
    }

    /**
     * 设置联合贷款标志
     *
     * @param jointLoanIncomeDetailBO 联合贷款收入明细bo
     * @param repayTransBo 偿还trans bo
     */
    private void setJointLoanFlag(JointLoanIncomeDetailBO jointLoanIncomeDetailBO, RepayTransBo repayTransBo) {
        if (jointLoanIncomeDetailBO != null && CollectionUtils.isNotEmpty(jointLoanIncomeDetailBO.getSubLoanIncomeDetails())) {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayTransBo.getOrderNo());
            JSONObject extend = JSON.parseObject(stageOrder.getExtend());
            jointLoanIncomeDetailBO.getSubLoanIncomeDetails().forEach(
                    incomeDetail -> {
                        if (Objects.equals(extend.getString(JOINT_ASSET), incomeDetail.getSubAssetId())) {
                            incomeDetail.setJointFund(Boolean.TRUE);
                        }
                    }
            );
        }
    }

}
