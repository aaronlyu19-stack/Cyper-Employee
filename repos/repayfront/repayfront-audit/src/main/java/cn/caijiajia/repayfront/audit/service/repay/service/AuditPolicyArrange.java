package cn.caijiajia.repayfront.audit.service.repay.service;

import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/3/3
 */
@Slf4j
@Service
public class AuditPolicyArrange {

    private static final Logger LOGGER = Logger.of(log);

    public void arrange(List<AuditPolicyArticlePo> policyArticlePoList) {
        if (policyArticlePoList.isEmpty()) {
            return;
        }
        check(policyArticlePoList);
        policyArticlePoList.sort(Comparator.comparingInt(AuditPolicyArticlePo::getPriority));
    }

    private void check(List<AuditPolicyArticlePo> policyArticlePoList) {
        TreeSet<Integer> activePriorityTreeSet = policyArticlePoList.stream()
            .map(AuditPolicyArticlePo::getPriority)
            .collect(Collectors.toCollection(Sets::newTreeSet));
        if (activePriorityTreeSet.size() != policyArticlePoList.size()) {
            LOGGER.warn(null, LogPayLoad.of("审批规则表有误，有重复优先级的审批规则",
                "activePriorityTreeSet.size():" + activePriorityTreeSet.size()
                    + ", policyArticlePoList.size():" + policyArticlePoList.size()
                    + ", activePriorityTreeSet:" + JSON.toJSONString(activePriorityTreeSet)));
        }
        if (activePriorityTreeSet.first() != 1 || activePriorityTreeSet.last() != activePriorityTreeSet.size()) {
            LOGGER.warn(null, LogPayLoad.of("审批规则表有误，审批规则优先级有误",
                "activePriorityTreeSet.size():" + activePriorityTreeSet.size()
                    + ", policyArticlePoList.size():" + policyArticlePoList.size()
                    + ", activePriorityTreeSet:" + JSON.toJSONString(activePriorityTreeSet)));
        }
    }
}
