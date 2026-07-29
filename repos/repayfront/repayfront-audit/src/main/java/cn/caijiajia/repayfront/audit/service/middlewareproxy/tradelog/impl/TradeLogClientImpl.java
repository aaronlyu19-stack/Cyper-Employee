package cn.caijiajia.repayfront.audit.service.middlewareproxy.tradelog.impl;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.tradelog.ITradeLogClient;
import cn.caijiajia.repayfront.middleware.tradelog.RepayTradeLogService;
import cn.caijiajia.repayfront.middleware.tradelog.constants.TradeLogBizCode;
import cn.caijiajia.repayfront.middleware.tradelog.util.TradeLogBuilder;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import cn.caijiajia.tradecommon.tradelog.constant.ActionTypes;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Component
public class TradeLogClientImpl implements ITradeLogClient {

    @Autowired
    private RepayTradeLogService repayTradeLogService;

    @Override
    public void addPolicyArticle(String policyCode, String operator, AuditPolicyArticlePo articlePo) {
        TradeLog tradeLog = TradeLogBuilder.buildForObject(TradeLogBizCode.AUDIT_POLICY_UPDATE, policyCode, ActionTypes.ADD, "新增审批规则", operator, null, articlePo);
        repayTradeLogService.addLog(tradeLog);
    }

    @Override
    public void deletePolicyArticle(String policyCode, String operator, AuditPolicyArticlePo before, AuditPolicyArticlePo after) {
        TradeLog tradeLog = TradeLogBuilder.buildForObject(TradeLogBizCode.AUDIT_POLICY_UPDATE, policyCode, ActionTypes.DELETE, "删除审批规则", operator, removeForm(before), removeForm(after));
        repayTradeLogService.addLog(tradeLog);
    }

    @Override
    public void updatePolicyArticle(String policyCode, String operator, AuditPolicyArticlePo before, AuditPolicyArticlePo after) {
        TradeLog tradeLog = TradeLogBuilder.buildForObject(TradeLogBizCode.AUDIT_POLICY_UPDATE, policyCode, ActionTypes.UPDATE, "更新审批规则「不含表单」", operator, removeForm(before), removeForm(after));
        repayTradeLogService.addLog(tradeLog);
    }

    @Override
    public void updatePolicyMain(String operator, AuditPolicyMain before, AuditPolicyMain after) {
        TradeLog tradeLog = TradeLogBuilder.buildForObject(TradeLogBizCode.AUDIT_POLICY_MAIN_UPDATE, IDUtils.genUUID(), ActionTypes.UPDATE, "更新全局审批规则", operator, before, after);
        repayTradeLogService.addLog(tradeLog);
    }

    private AuditPolicyArticlePo removeForm(AuditPolicyArticlePo articlePo) {
        AuditPolicyArticlePo articlePoAfter = JSON.parseObject(JSON.toJSONString(articlePo), AuditPolicyArticlePo.class);
        articlePoAfter.setAuditPolicyForm(null);
        return articlePoAfter;
    }
}
