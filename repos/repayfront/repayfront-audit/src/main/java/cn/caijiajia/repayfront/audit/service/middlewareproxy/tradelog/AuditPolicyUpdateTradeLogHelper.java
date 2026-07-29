package cn.caijiajia.repayfront.audit.service.middlewareproxy.tradelog;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.google.common.base.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Slf4j
@Service
public class AuditPolicyUpdateTradeLogHelper {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private ITradeLogClient tradeLogClient;

    public void insertArticlePoList(List<AuditPolicyArticlePo> doPostListForInsert, String operator) {
        for (AuditPolicyArticlePo articlePo : doPostListForInsert) {
            tradeLogClient.addPolicyArticle(articlePo.getPolicyCode(), operator, articlePo);
        }
    }

    public void updateArticlePoList(List<AuditPolicyArticlePo> doPostPoListForUpdate, Map<String, AuditPolicyArticlePo> articlePoMap, String operator) {
        for (AuditPolicyArticlePo articlePo : doPostPoListForUpdate) {
            AuditPolicyArticlePo articlePoBefore = articlePoMap.get(articlePo.getPolicyCode());
            if (articlePoBefore == null) {
                LOGGER.error(null, LogPayLoad.of("未从数据库中找到原始审批规则", articlePo));
            }
            if (articlePo.getStatus() == AuditPolicyStatusCode.DELETED) {
                tradeLogClient.deletePolicyArticle(articlePo.getPolicyCode(), operator, articlePoBefore, articlePo);
            } else {
                tradeLogClient.updatePolicyArticle(articlePo.getPolicyCode(), operator, articlePoBefore, articlePo);
            }
        }
    }

    public void updatePolicyMain(AuditPolicyMain policyMainAfter, AuditPolicyMain policyMainBefore, String operator) {
        if (Objects.equal(policyMainAfter, policyMainBefore)) {
            return;
        }
        tradeLogClient.updatePolicyMain(operator, policyMainBefore, policyMainAfter);
    }
}
