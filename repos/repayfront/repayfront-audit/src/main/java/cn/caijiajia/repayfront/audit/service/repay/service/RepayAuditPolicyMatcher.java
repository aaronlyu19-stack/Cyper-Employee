package cn.caijiajia.repayfront.audit.service.repay.service;

import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.repository.auditrecord.po.SectionMatchInfo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/4
 */
@Slf4j
@Service
public class RepayAuditPolicyMatcher {

    private static final Logger LOGGER = Logger.of(log);

    public Optional<ArticleMatchInfo> match(RepayPolicyUserInfo repayPolicyUserInfo, List<AuditPolicyArticlePo> auditPolicyArticlePoList) {
        for (AuditPolicyArticlePo articlePo : auditPolicyArticlePoList) {
            ArticleMatchInfo articleMatchInfo = matchForArticle(repayPolicyUserInfo, articlePo);
            if (articleMatchInfo.isAllMatched()) {
                LOGGER.info(LogPayLoad.of("匹配规则成功:" + articlePo.getPolicyCode() + ", " + repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayElementNo()
                    , articleMatchInfo), repayPolicyUserInfo.getUid());
                return Optional.of(articleMatchInfo);
            } else {
                LOGGER.info(LogPayLoad.of("未能匹配该规则:" + articlePo.getPolicyCode() + ", " + repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo().getRepayElementNo()
                    , articleMatchInfo), repayPolicyUserInfo.getUid());
            }
        }
        return Optional.empty();
    }

    private ArticleMatchInfo matchForArticle(RepayPolicyUserInfo repayPolicyUserInfo, AuditPolicyArticlePo articlePo) {
        int waitInterval = 0;
        String comment = "";
        List<String> valueList = articlePo.getAuditPolicyForm().getPolicyMatchActionSection().getOptionList().get(0).getValueList();
        if (CollectionUtils.isNotEmpty(valueList)) {
            waitInterval = Integer.parseInt(valueList.get(0));
            comment = StringUtils.trimToEmpty(valueList.get(1));
        }
        ArticleMatchInfo articleMatchInfo = ArticleMatchInfo.create(articlePo.getPolicyMatchAction(), articlePo.getPolicyCode(), waitInterval, comment);
        for (AuditPolicyForm.AuditPolicySection auditPolicySection : articlePo.getAuditPolicyForm().getAuditPolicySectionList()) {
            if (articleMatchInfo.isAllMatched()) {
                Pair<AuditPolicySectionCode, AuditPolicyForm.AuditPolicySection> sectionInfoPair = AuditPolicySectionDefinitionUtils.mapToSectionCodeSectionEntry(auditPolicySection);
                SectionMatchInfo userInfoMatchSection = AuditPolicySectionDefinitionUtils.userInfoMatchSection(sectionInfoPair.getLeft(), sectionInfoPair.getRight().getOptionList(), repayPolicyUserInfo);
                articleMatchInfo.putSection(sectionInfoPair.getLeft(), userInfoMatchSection);
            }
        }
        return articleMatchInfo;
    }
}
