package cn.caijiajia.lendengine.lendapply.service.risk;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.audit.LeLoanAuditStatusEnum;
import cn.caijiajia.lendengine.lendapply.service.risk.dto.LeLendReAuditResp;
import cn.caijiajia.lendengine.lendapply.util.valextend.ValueExtend;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeResp;
import cn.caijiajia.realrisk.common.req.LoanAuditReq;
import cn.caijiajia.realrisk.common.req.QueryLoanAuditDto;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.realrisk.common.resp.QueryLoanAuditResp;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.riskbizcore.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.riskbizcore.common.req.lend.LendReauditReq;
import cn.caijiajia.riskbizcore.common.resp.lend.LendReauditResp;
import cn.caijiajia.riskbizcore.feignclient.RealriskMigrateFeignClient;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class RiskBizCoreService {

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Autowired
    private RealriskMigrateFeignClient realriskMigrateFeignClient;

    @Autowired
    private BlockCodeFeignClient blockCodeRpc;


    @Autowired
    private Configs configs;


    /**
     * 验证用户管制码
     *
     * @param req 请求参数
     */
    public void validateUserCode(ChannelBlockCodeReq req) {
        realriskMigrateFeignClient.validateUserCode(req);
    }

    /**
     * 获取渠道管制码响应
     *
     * @param req 请求参数
     * @return 渠道管制码响应
     */
    public ChannelBlockCodeResp getChannelBlockCodeResp(ChannelBlockCodeReq req) {
        return realriskMigrateFeignClient.getChannelBlockCodeResp(req);
    }

    /**
     * 查询风控审核扩展信息
     *
     * @param stageOrderNo 分期订单号
     * @return 扩展信息字符串
     */
    public String queryLoanAuditExtInfo(String stageOrderNo) {
        return realriskMigrateFeignClient.queryLoanAuditExtInfo(stageOrderNo);

    }

    /**
     * 查询风控审核状态
     *
     * @param queryLoanAuditDto 查询参数
     * @return 审核状态响应
     */
    public QueryLoanAuditResp queryLoanAuditStatus(QueryLoanAuditDto queryLoanAuditDto) {
        return realriskMigrateFeignClient.queryLoanAuditStatus(queryLoanAuditDto);

    }

    /**
     * 风控审核提交V2
     *
     * @param req 审核请求参数
     * @return 审核响应
     */
    public LoanAuditResp loanAuditV2(LoanAuditReq req) {
        return realriskMigrateFeignClient.loanAuditV2(req);
    }

    /**
     * 获取规则参数
     *
     * @param uid 用户ID
     * @return 规则参数Map
     */
    public Map<String, Object> getRuleParam(String uid) {
        return realriskMigrateFeignClient.getRuleParam(uid);
    }


    public LeLendReAuditResp lendReAudit(LendReauditReq lendReauditReq) {
        LendReauditResp resp = riskbizcoreFeignClient.lendReAudit(lendReauditReq);

        LeLendReAuditResp rtn = new LeLendReAuditResp();
        rtn.setStatus(calcStatus(resp.getAuditStatus()));
        rtn.setRefuseReason(resp.getRefuseReason());
        arrangeResp(rtn);
        return rtn;
    }

    private void arrangeResp(LeLendReAuditResp rtn) {
        if (StringUtils.isBlank(rtn.getRefuseReason())) {
            rtn.setRefuseReason("无描述");
        }
    }

    private ValueExtend<LeLoanAuditStatusEnum> calcStatus(String rawAuditStatus) {
        LoanAuditStatusEnum statusEnum = EnumUtils.getIfPresent(LoanAuditStatusEnum.class, rawAuditStatus).orElseGet(() -> {
            LELog.warn(log, null, () -> String.format(ErrorRspCode.ENUM_CONVERT_EXCEPTION.getMsg(),
                    LoanAuditStatusEnum.class.getSimpleName(), rawAuditStatus));
            return null;
        });
        if (LoanAuditStatusEnum.SUCC == statusEnum || LoanAuditStatusEnum.PASS == statusEnum) {
            return ValueExtend.of(LeLoanAuditStatusEnum.PASS, rawAuditStatus, null);
        }
        if (LoanAuditStatusEnum.REJECT == statusEnum) {
            return ValueExtend.of(LeLoanAuditStatusEnum.REJECT, rawAuditStatus, null);
        }
        return ValueExtend.of(null, rawAuditStatus, "未识别状态");
    }

}
