package cn.caijiajia.fundcore.service.pipeline.credit.bobank;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.ErrorResponse.REQ_PARAM_ERROR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.REQ_PARAM_ERROR_MSG;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.NEED_CREDIT_APPLY;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.SUPPORT_SECOND_CREDIT;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.DENIED;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.SUCCESS;

/**
 * 蓝海授信检查
 * <p>
 * 1.是否为首次授信
 * 2.
 *
 * @author GengZhuozhuo
 * @date 2019-09-16
 */
@Slf4j
@Component
public class BoBankCreditCheckProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());

    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String bankSupport = lendForm.getBank();

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());

        if (creditInfo == null) {
            // 首次授信

            int orderUnknowns = stageOrderService.getOrderByUidAndStatus(uid, StageOrderStatus.UNKNOWN);
            if (orderUnknowns > 1) {
                StageOrder firstStageOrder = stageOrderService.fistStageOrderById(uid);
                if (!firstStageOrder.getStageOrderNo().equals(lendForm.getStageOrderNo())
                        && StageOrderStatus.UNKNOWN.name().equals(firstStageOrder.getHbStatus())) {
                    // 当前再借订单之前存在非终态订单
                    log.info("Exist multiple not final status order,please wait,uid={}, firstOrderNo={}, nowOrderNo={}", uid, firstStageOrder.getStageOrderNo(), lendForm.getStageOrderNo());
                    return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
                }
            }

            runCredit(lendTransBo);
            context.addFact(NEED_CREDIT_APPLY, YesNoEnum.YES);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        if (CREDIT_PROCESSING_STATUS.contains(creditInfo.getCreditStatus())) {
            // 有卡在非终态的授信记录

            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }

        if (DENIED.name().equals(creditInfo.getCreditStatus())) {
            // 第一次授信失败，再次授信也是失败，此处可以通过路由中输入项控制某个时间段内是否路由出此资方

            // todo-gzz: error 此处可以增加可再次授信的时间范围，范围内的直接失败
            String retMsg = "用户已在该资方授信失败，不允许再次授信";
            buildQuotaFailResult(lendTransBo, retMsg);
            context.addFact(SUPPORT_SECOND_CREDIT, YesNoEnum.NO);
            context.addFact(NEED_CREDIT_APPLY, YesNoEnum.YES);
        }

        if (SUCCESS.name().equals(creditInfo.getCreditStatus())) {
            // 授信成功

            // 授信有效期截止日期
            String creditEndAtStr = creditInfo.getRsv2();
            Date creditEndDate;
            try {
                creditEndDate = new SimpleDateFormat("yyyy-MM-dd").parse(creditEndAtStr);
            } catch (Exception e) {
                log.warn("授信有效期截止日期有问题，uid={}, creditEndAtStr={}, e", uid, creditEndAtStr, e);
                throw new CjjServerException(REQ_PARAM_ERROR_CODE, REQ_PARAM_ERROR_MSG);
            }

            if (creditEndDate.after(new Date())) {
                // 单次授信有效期内，不需要二次授信

                // 授信申请号
                String creditApplyNo = creditInfo.getCreditNo();
                if (StringUtils.isBlank(creditApplyNo)) {
                    log.warn("授信记录参数有误--授信成功，资方返回的申请号不能为空，uid={}, creditApplyNo={}", uid, creditEndAtStr);
                    throw new CjjServerException(REQ_PARAM_ERROR_CODE, REQ_PARAM_ERROR_MSG);
                }

                LendProcessParam param = lendTransBo.getLendProcess();
                if (param == null) {
                    param = LendProcessParam.builder()
                            .creditApplyNo(creditApplyNo)
                            .stageOrder(lendForm.getStageOrderNo())
                            .build();
                    lendTransBo.setLendProcess(param);
                } else {
                    param.setCreditApplyNo(creditApplyNo);
                }

                context.addFact(NEED_CREDIT_APPLY, YesNoEnum.NO.name());
            } else {
                runCredit(lendTransBo);
                context.addFact(SUPPORT_SECOND_CREDIT, YesNoEnum.YES);
                context.addFact(NEED_CREDIT_APPLY, YesNoEnum.YES);
            }

        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 构建放款失败结果
     *
     * @param lendTransBo
     */
    private void buildQuotaFailResult(LendTransBo lendTransBo, String retMsg) {
        // 授信有效期已过，直接放款失败
        QuotaHandleResult lendResult = QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(retMsg)
                .build();
        if (lendTransBo.getLendProcess() != null) {
            lendTransBo.getLendProcess().setLendResult(lendResult);
        } else {
            LendProcessParam lendProcessParam = LendProcessParam.builder()
                    .lendResult(lendResult)
                    .build();
            lendTransBo.setLendProcess(lendProcessParam);
        }

    }

    /**
     * 走授信流程
     *
     * @param lendTransBo
     */
    private void runCredit(LendTransBo lendTransBo) {

        if (lendTransBo != null) {
            // 授信阶段
            lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
        } else {
            lendTransBo = LendTransBo.builder()
                    .bizSupport(BizSupportEnum.CREDIT)
                    .build();
        }
    }
}
