package cn.caijiajia.fundcore.service.pipeline.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.HBAuditStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.raisecredit.RaisecreditFeignclient;
import cn.caijiajia.fundcore.feign.raisecredit.req.AuditStatusResp;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 授信申请process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 17:09
 * @Version 1.0
 **/
@Slf4j
@Component
public class PortraitEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditPortraitService creditPortraitService;
    @Autowired
    private RaisecreditFeignclient raisecreditFeignclient;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BfFlowService bfFlowService;


    private static final String U_ID_BACK = "u.%s.id.back";
    private static final String U_ID_FRONT = "u.%s.id.front";
    private static final String U_ID_LIVEPHOTO = "u.%s.livephoto";
    /**
     * 处理中状态
     */
    private static final List<String> CREDIT_PROCESSING_STATUS = Lists.newArrayList();

    static {
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.CREATED.name());
        CREDIT_PROCESSING_STATUS.add(CreditStatusEnum.PROCESSING.name());
    }

    /**
     * 授信申请
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {
            String uid = lendTransBo.getLendForm().getUid();
            CreditPortrait creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
            if (lendTransBo.getBizSupport().equals(BizSupportEnum.LEND)) {
                //判断当前credit_info数据是否过期,如果过期需重新调用授信
                if (creditPortrait != null) {
                    CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                    if (creditInfo != null) {
                        String creditStatus = creditInfo.getCreditStatus();
                        if (CreditStatusEnum.SUCCESS.name().equals(creditStatus)
                                || CreditStatusEnum.AUTHORIZED.name().equals(creditStatus)) {
                            // 授信成功 或 授权
                            if (!Strings.isNullOrEmpty(creditInfo.getRsv2())) {
                                Date creditEndDt = DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
                                // 授信失效日期早于当前日期，则需要重新授信
                                if (creditEndDt.before(new Date())) {
                                    Map<String, String> uniteRiskControlBsKey = configs.getUniteRiskControlBsKey();
                                    String bsKey = uniteRiskControlBsKey.get(lendTransBo.getBank());
                                    if (lendTransBo.getLendProcess().getPortraitResult() == null) {
                                        bizFlowFactory.runBizFlow(lendTransBo.getBank(), bsKey, lendTransBo.getLendForm().getStageOrderNo() + "portrait", Maps.newHashMap(), lendTransBo);
                                        LprApplyResult portraitResult = LprApplyResult.builder().status(StatusEnum.PROCESS).build();
                                        lendTransBo.getLendProcess().setPortraitResult(portraitResult);
                                    }
                                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                                    return ProcessResult.builder().
                                            processExecStatus(BizFlowStatus.PAUSED).
                                            build();
                                }
                            }
                        } else if (CREDIT_PROCESSING_STATUS.contains(creditStatus)) {
                            // 处理中状态
                            log.warn("uid={}存在非终态授信记录,status={}", uid, creditStatus);
                            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED)
                                    .message(String.format("uid=%s存在非终态授信记录,status=%s", uid, creditStatus))
                                    .build();
                        } else {
                            // 走放款失败流程
                            context.addFact(DecisionInputConstant.FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL);
                        }
                    }
                }
            }
            if (creditPortrait != null) {
                if (creditPortrait.getApplyNo() != null) {
                    lendTransBo.getLendProcess().setCreditApplyNo(creditPortrait.getApplyNo());
                } else {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                AuditStatusResp auditStatusResp = raisecreditFeignclient.selectAuditStatus(uid);
                if (auditStatusResp == null) {
                    log.warn("auditStatusResp = null, bank = {}, uid = {}", lendTransBo.getBank(), uid);
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                String hbAuditStatus = auditStatusResp.getHeavyAuditStatus();
                CreditPortraitWithBLOBs creditPortraitWithBLOBs = new CreditPortraitWithBLOBs();
                creditPortraitWithBLOBs.setHandledTimes(creditPortrait.getHandledTimes() + 1);
                if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)
                        || HBAuditStatusEnum.DENIED.name().equals(hbAuditStatus)) {

                    creditPortraitWithBLOBs.setHbAuditStatus(hbAuditStatus);
                } else {
                    log.info("{}查询风控状态{},待重试", uid, hbAuditStatus);
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.PROCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.PAUSED).
                            build();
                }
                creditPortraitService.updateSelectPortrait(uid, creditPortraitWithBLOBs);
                if (lendTransBo.getLendProcess().getPortraitResult() != null) {
                    lendTransBo.getLendProcess().getPortraitResult().setHbResult(hbAuditStatus);

                } else {
                    LprApplyResult lprApplyResult = LprApplyResult.builder().hbResult(hbAuditStatus).build();
                    lendTransBo.getLendProcess().setPortraitResult(lprApplyResult);
                }
                if (HBAuditStatusEnum.ACCEPTED.name().equals(hbAuditStatus)) {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.SUCCESS).
                            build();
                } else {
                    context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                    return ProcessResult.builder().
                            processExecStatus(BizFlowStatus.SUCCESS).
                            build();
                }
            } else {
                context.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                return ProcessResult.builder().
                        processExecStatus(BizFlowStatus.SUCCESS).
                        build();
            }
        } catch (Exception e) {
            log.warn("调用{}异常{}", getName(), e);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.PAUSED).
                    build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
