package cn.caijiajia.repayfront.audit.service.mgr.check;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyDbOperate;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Service
public class AuditPolicyArticleUpdateDbChecker {

    @Autowired
    private RepayPropertyValidator validator;

    /**
     * 校验 Priority，dbOperate，PolicyEdition <br />
     * <p>
     * 1. 审核策略优先级规则校验
     * 2. 校验DBPost对数据库的操作是否正确
     * 3. 检查规则的版本是否合法「是否冲突」
     * 4. 校验规则是否全量更新
     */
    public void check(List<AuditPolicyArticleDbPost> dbPostList, Map<String, AuditPolicyArticlePo> currentArticlePoMap) {
        checkForPriority(dbPostList);
        checkForDbOperate(dbPostList, currentArticlePoMap);
        checkForPolicyEdition(dbPostList, currentArticlePoMap);
        checkForFullCoverage(dbPostList, Maps.newHashMap(currentArticlePoMap));
        dbPostList.forEach(validator::validateWarn);
    }

    /**
     * 校验 priority
     * 「审核策略优先级规则校验」
     */
    private void checkForPriority(List<AuditPolicyArticleDbPost> articleDbPostList) {
        List<AuditPolicyArticleDbPost> activePostList = articleDbPostList.stream()
            .filter(post -> post.getStatus() == AuditPolicyStatusCode.ONLINE)
            .sorted(Comparator.comparingInt(AuditPolicyArticleDbPost::getPriority))
            .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(activePostList)) {
            return;
        }

        TreeSet<Integer> activePriorityTreeSet = activePostList.stream()
            .map(AuditPolicyArticleDbPost::getPriority)
            .collect(Collectors.toCollection(Sets::newTreeSet));
        if (activePriorityTreeSet.size() != activePostList.size()) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_ARTICLE_ERROR, JSON.toJSONString(articleDbPostList));
        }
        if (activePriorityTreeSet.first() != 1 || activePriorityTreeSet.last() != activePriorityTreeSet.size()) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_ARTICLE_ERROR, JSON.toJSONString(articleDbPostList));
        }
    }

    /**
     * 校验DBPost对数据库的操作是否正确
     */
    private void checkForDbOperate(List<AuditPolicyArticleDbPost> articleDbPostList, Map<String, AuditPolicyArticlePo> articlePoMap) {
        articleDbPostList.forEach(articleDbPost -> {
            AuditPolicyArticlePo po = articlePoMap.get(articleDbPost.getPolicyCode());
            if (articleDbPost.getDbOperate() == AuditPolicyDbOperate.ADD) {
                if (po != null) {
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(articleDbPost));
                }
                if (articleDbPost.getAuditPolicyForm() == null) {
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(articleDbPost));
                }
            } else if (articleDbPost.getDbOperate() == AuditPolicyDbOperate.UPDATE) {
                if (po == null) {
                    throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(articleDbPost));
                }
            }
        });
    }

    /**
     * 检查规则的版本是否合法「是否冲突」
     */
    private void checkForPolicyEdition(List<AuditPolicyArticleDbPost> dbPostList, Map<String, AuditPolicyArticlePo> currentArticlePoMap) {
        Set<Integer> postEditionSet = dbPostList.stream()
            .map(AuditPolicyArticleDbPost::getPolicyEdition)
            .collect(Collectors.toSet());
        Set<Integer> dbEditionSet = currentArticlePoMap.values().stream()
            .map(AuditPolicyArticlePo::getPolicyEdition)
            .collect(Collectors.toSet());
        if (dbEditionSet.isEmpty()) {
            dbEditionSet.add(0);
        }
        if (postEditionSet.size() != 1 ||
            dbEditionSet.size() != 1 ||
            postEditionSet.iterator().next().intValue() != dbEditionSet.iterator().next().intValue()
        ) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(dbPostList));
        }
    }

    private void checkForFullCoverage(List<AuditPolicyArticleDbPost> dbPostList, Map<String, AuditPolicyArticlePo> articlePoMap) {
        Set<AuditPolicyArticleDbPost> dbPostSet = dbPostList.stream()
            .filter(item -> item.getDbOperate() != AuditPolicyDbOperate.ADD)
            .collect(Collectors.toSet());
        for (AuditPolicyArticleDbPost dbPost : dbPostSet) {
            articlePoMap.remove(dbPost.getPolicyCode());
        }
        if (!articlePoMap.isEmpty()) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_UPDATE_RECORD_OUT_OF_DATE, JSON.toJSONString(articlePoMap));
        }

    }
}
