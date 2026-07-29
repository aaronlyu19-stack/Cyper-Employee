package cn.caijiajia.lendengine.safetyrpc.client;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.HttpFuseUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseConfig;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.HttpFuseResp;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditTypeEnum;
import cn.caijiajia.realrisk.common.req.LoanAuditDto;
import cn.caijiajia.realrisk.common.req.LoanAuditReq;
import cn.caijiajia.realrisk.common.req.QueryLoanAuditDto;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.realrisk.common.resp.QueryLoanAuditResp;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 */
@Slf4j
@Component
public class LoanAuditClient {

    private static final int LOAN_AUDIT_SUBMIT_V2_FUSE_TIMEOUT_TIME = 500;
    @Autowired
    private LoanAuditFeignClient loanAuditFeignClient;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private Configs configs;
    @Autowired
    private RiskBizCoreService riskBizCoreService;

    public static LoanAuditResp buildDefaultLoanAuditResult() {
        LoanAuditResp loanAuditResp = new LoanAuditResp();
        loanAuditResp.setLoanAuditStatus(LoanAuditStatusEnum.AUDIT);
        return loanAuditResp;
    }

    /**
     * 风控审核提交
     */
    public LeLoanAuditResp loanAuditSubmitV2(LoanAuditDto loanAuditDto,
                                             Map<String, Object> requestParam,
                                             LoanAuditTypeEnum loanAuditType,
                                             String channel,
                                             boolean fuse) {
        LoanAuditReq req = LoanAuditReq.builder()
                .loanAuditDto(loanAuditDto)
                .headInfo(requestParam)
                .loanAuditType(loanAuditType)
                .channel(channel)
                .build();
        return doLoanAudit(req, fuse);
    }

    private LeLoanAuditResp doLoanAudit(LoanAuditReq req, boolean fuse) {
        if (req.getLoanAuditType() == LoanAuditTypeEnum.QUICK_SYNC) {
            return doLoanAuditWithQuickSync(req);
        }
        LoanAuditResp loanAuditResp = doLoanAuditWithAsync(req, fuse);
        return LeLoanAuditResp.of(loanAuditResp);
    }

    private LeLoanAuditResp doLoanAuditWithQuickSync(LoanAuditReq req) {
        try {
            HttpClientThreadLocal.setConnectTimeout(configFunctions.httpClientConnectTimeout());
            HttpClientThreadLocal.setReadTimeout(configFunctions.httpClientReadTimeout());
            LoanAuditResp loanAuditResp = riskBizCoreService.loanAuditV2(req);
            dealLoanAuditRespWithQuickSync(loanAuditResp);
            return LeLoanAuditResp.of(loanAuditResp);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "借款审核「闪付」调用异常，置为失败状态");
            return LeLoanAuditResp.fail();
        } finally {
            HttpClientThreadLocal.setConnectTimeout(null);
            HttpClientThreadLocal.setReadTimeout(null);
        }
    }

    private void dealLoanAuditRespWithQuickSync(LoanAuditResp loanAuditResp) {
        LoanAuditStatusEnum status = loanAuditResp.getLoanAuditStatus();
        if (status == LoanAuditStatusEnum.PASS || status == LoanAuditStatusEnum.REJECT) {
            return;
        }
        LELog.warn(log, null, () -> LogPayLoad.of("风控审核「快速审核」结果存在异常，主动设为审核拒绝", loanAuditResp));
        loanAuditResp.setLoanAuditStatus(LoanAuditStatusEnum.REJECT);
        loanAuditResp.setRefuseReason("「快速审核」结果异常，设为拒绝");
    }

    /**
     * 调用异步审核提交接口
     *
     * @param fuse 是否熔断
     * @return
     */
    private LoanAuditResp doLoanAuditWithAsync(LoanAuditReq req, boolean fuse) {
        // 异步调用做熔断
        HttpFuseResp<LoanAuditResp> loanAuditRespHttpFuseResp = HttpFuseUtils.doPostWithFuse(() -> riskBizCoreService.loanAuditV2(req),
                HttpFuseConfig.of(LOAN_AUDIT_SUBMIT_V2_FUSE_TIMEOUT_TIME, fuse),
                LoanAuditClient::buildDefaultLoanAuditResult);
        // 不关心是否熔断，直接返回数据
        return loanAuditRespHttpFuseResp.getData();
    }

    /**
     * 风控审核结果查询
     */
    public LoanAuditStatusEnum loanAuditResult(String stageOrderNo) {
        QueryLoanAuditResp queryLoanAuditResp = riskBizCoreService.queryLoanAuditStatus(QueryLoanAuditDto.builder()
                .orderNos(Lists.newArrayList(stageOrderNo))
                .build());
        Map<String, String> auditResult = queryLoanAuditResp.getStatusMap();
        if (auditResult == null || !auditResult.containsKey(stageOrderNo)) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.LOAN_AUDIT_RESULT_ERROR.getMsg(), stageOrderNo));
            throw ExceptionUtils.newClientException(ErrorRspCode.LOAN_AUDIT_RESULT_ERROR, stageOrderNo);
        }

        return EnumUtils.getIfPresent(LoanAuditStatusEnum.class, auditResult.get(stageOrderNo))
                .orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.LOAN_AUDIT_RESULT_ERROR, stageOrderNo));
    }

    /**
     * 查询风控审核结果扩展信息
     */
    public Map<String, Object> queryLoanAuditExtInfo(String stageOrderNo) {
        String extendStr = riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo);
        Map<String, Object> extend = JSON.parseObject(extendStr);
        if (extend == null) {
            return Maps.newHashMap();
        }
        return extend;
    }
}
