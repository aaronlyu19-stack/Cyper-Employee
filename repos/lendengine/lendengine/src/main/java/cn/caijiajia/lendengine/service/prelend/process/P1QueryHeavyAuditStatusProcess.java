package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.accounting.common.constant.AssetsTypeEnum;
import cn.caijiajia.applycenter.common.resp.apply.ApplyStatusInfoResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterApplyFeignClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.riskbizcore.common.resp.LimitChangeRecordResp;
import cn.caijiajia.riskbizcore.common.resp.RiskAuditStatusResp;
import cn.caijiajia.riskbizcore.feignclient.LimitBizcoreFeignClinet;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 预借款-获取用户重资产审核状态
 *
 * @author gyk
 * @date 2022/4/15 7:18 PM
 */
@Slf4j
@Service
public class P1QueryHeavyAuditStatusProcess extends BizFlowPreLendService {

    /**
     * 需要排除的审核状态
     */
    private static final List<String> excludeAuditStatus = Lists.newArrayList("CREATED", "ABANDON");
    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;
    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private LimitBizcoreFeignClinet limitBizcoreFeignClinet;
    @Autowired
    private PreLoanManageService preLoanManageService;
    @Autowired
    private ApplycenterApplyFeignClient applycenterApplyFeignClient;

    @Autowired


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> processContext) {
        // 异步消息流程PASS
        if (isAsyProcess(processContext)) {
            return createSuccessProcessResult();
        }
        // 获取请求
        PreLendExecutionReq req = processContext.getRequestParam().getPreLendExecutionReq();
        //用户审核状态声明
        String status = null;
        //判断是否是额度重审用户
        if (preLoanManageService.notLimitReviewPreLoan(req)) {
            // 获取非额度重审用户审核状态
            status = getNonLimitReviewAuditResult(req);
        } else {
            // 获取额度重审用户审核状态
            status = getLimitReviewAuditResult(req);
        }
        //放入上下文
        processContext.getRequestParam().setAuditStatus(status);
        return createSuccessProcessResult();
    }

    /**
     * 处理授信状态
     *
     * @param uid     用户编码
     * @param bizType 业务类型
     */
    private String queryLendPlanAuditStatus(String uid, String bizType) {
        String lawId;
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.COLLECTOR_AC_SWITCH_GRAY, uid, configs.getFunGraySwitchNew())) {
            lawId = getLawIdFromAc(uid);
        } else {
            lawId = applyCollectorFeignClient.queryApplyStatusLawId(uid, excludeAuditStatus, false);
        }

        if (StringUtils.isEmpty(lawId)) {
            log.info("根据uid未查到案件编号:uid-{}", uid);
            return oldStatusProcess(uid, bizType);
        }
        // 返回的是非API渠道的审核状态
        RiskAuditStatusResp hbRiskAuditStatus = riskbizcoreFeignClient.getHbRiskAuditStatus(uid, lawId);
        log.info("hbRiskAuditStatus返回:{}", JSON.toJSONString(hbRiskAuditStatus));
        if (null == hbRiskAuditStatus || null == hbRiskAuditStatus.getHeavyStatus()) {
            return AuditStatusEnum.AUDITING.name();
        }
        return hbRiskAuditStatus.getHeavyStatus();
    }

    /**
     * 从ac获取用户lawid
     *
     * @param uid 用户id
     * @return lawid
     */
    private String getLawIdFromAc(String uid) {
        ApplyStatusInfoResp applyStatusInfoResp = applycenterApplyFeignClient.userApplyStatusInfo(uid);
        if (Objects.isNull(applyStatusInfoResp)) {
            return "";
        }

        if (excludeAuditStatus.contains(applyStatusInfoResp.getAuditStatus())) {
            return "";
        }
        return applyStatusInfoResp.getLawId();
    }

    private String oldStatusProcess(String uid, String bizType) {
        String auditStatus = applyCollectorFeignClient.dispatchGetAuditStatus(uid);
        if (BooleanUtils.isNotTrue(AuditStatusEnum.ACCEPTED.name().equals(auditStatus))) {
            return auditStatus;
        }
        //调用额度系统
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimits(uid, Lists.newArrayList(bizType), false);
        if (CollectionUtils.isEmpty(limitRespList)) {
            return AuditStatusEnum.DENIED.name();
        }
        limitRespList = limitRespList.stream().filter(x -> !x.getBusinessType().startsWith("API_ASSET")).collect(Collectors.toList());
        boolean existHeavy = limitRespList.stream().anyMatch(x -> x.getAssetsType().equals(AssetsTypeEnum.HEAVY.name()));
        return BooleanUtils.isTrue(existHeavy) ? AuditStatusEnum.ACCEPTED.name() : AuditStatusEnum.DENIED.name();
    }

    /**
     * 获取非额度重审用户审核状态
     *
     * @param req 预借款放款请求对象
     */
    private String getNonLimitReviewAuditResult(PreLendExecutionReq req) {
        // 获取用户重资产授信状态
        return queryLendPlanAuditStatus(req.getUid(), req.getBizType());
    }

    /**
     * 获取额度重审用户审核状态
     *
     * @param req 预借款请求对象
     * @return status
     */
    private String getLimitReviewAuditResult(PreLendExecutionReq req) {
        // 主动查询额度重审结果
        List<LimitChangeRecordResp> limitChangeRecordResps = limitBizcoreFeignClinet.getAdjustmentLimitRecordByBizSerialNo(req.getUid(), req.getLimitReview());
        String status = null;
        if (CollectionUtils.isNotEmpty(limitChangeRecordResps)) {
            status = limitChangeRecordResps.get(0).getStatus();
        }
        return status;
    }

}
