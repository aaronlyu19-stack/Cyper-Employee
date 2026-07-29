package cn.caijiajia.repayfront.audit.service.mgr.check;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyDbOperate;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyMgrOperate;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleMgrPost;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.sequence.ISequenceNumClient;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Service
public class AuditPolicyArticleRefresher {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ISequenceNumClient sequenceNumClient;

    /**
     * 1. 生成 ArticleDbPost，校验并刷新 policyCode，policyName，dbOperate，status <br />
     * 2. 刷新 PolicyEdition <br />
     */
    public List<AuditPolicyArticleDbPost> refresh(List<AuditPolicyArticleMgrPost> postList, Map<String, AuditPolicyArticlePo> currentArticlePoMap, String operator) {
        int edition = calcCurrentPolicyEdition(currentArticlePoMap.values());
        return postList.stream()
            .map(post -> this.mapToArticleDbPost(post, currentArticlePoMap))
            .flatMap(Collection::stream)
            .peek(article -> article.setPolicyEdition(edition))
            .peek(article -> article.setOperator(operator))
            .collect(Collectors.toList());
    }

    private int calcCurrentPolicyEdition(Collection<AuditPolicyArticlePo> activeArticleList) {
        Set<Integer> editionSet = activeArticleList.stream()
            .map(AuditPolicyArticlePo::getPolicyEdition)
            .collect(Collectors.toSet());
        if (editionSet.isEmpty()) {
            return 0;
        }
        if (editionSet.size() > 1) {
            throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_EDITION_ERROR, JSON.toJSONString(activeArticleList));
        }
        return editionSet.toArray(new Integer[0])[0];
    }

    /**
     * 单条审核策略必填项校验
     * 根据审核策略内容，移除冗余字段
     */
    private List<AuditPolicyArticleDbPost> mapToArticleDbPost(AuditPolicyArticleMgrPost mgrPost, Map<String, AuditPolicyArticlePo> articlePoMap) {
        AuditPolicyArticlePo po = articlePoMap.get(mgrPost.getPolicyCode());
        AuditPolicyArticleDbPost dbPost = modelMapper.map(mgrPost, AuditPolicyArticleDbPost.class);

        if (mgrPost.getMgrOperate() == AuditPolicyMgrOperate.DELETE ||
            mgrPost.getMgrOperate() == AuditPolicyMgrOperate.OFFLINE) {

            if (po == null) {
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(mgrPost));
            }

            dbPost.setDbOperate(AuditPolicyDbOperate.UPDATE);
            dbPost.setPriority(0);
            dbPost.setAuditPolicyForm(null);
            dbPost.setStatus(mgrPost.getMgrOperate() == AuditPolicyMgrOperate.OFFLINE ?
                AuditPolicyStatusCode.OFFLINE : AuditPolicyStatusCode.DELETED);
            return Lists.newArrayList(dbPost);
        }

        if (mgrPost.getMgrOperate() == AuditPolicyMgrOperate.ONLINE) {

            // 新增并上线
            if (po == null) {
                Args.notNull(dbPost.getAuditPolicyForm(), "auditPolicyForm「策略详细表单」");
                dbPost.setDbOperate(AuditPolicyDbOperate.ADD);
                dbPost.setPolicyCode(sequenceNumClient.auditPolicy());
                dbPost.setStatus(AuditPolicyStatusCode.ONLINE);
                return Lists.newArrayList(dbPost);
            }

            dbPost.setDbOperate(AuditPolicyDbOperate.UPDATE);
            dbPost.setStatus(AuditPolicyStatusCode.ONLINE);

            // 仅更改外围信息，仅更新
            if (dbPost.getAuditPolicyForm() == null) {
                return Lists.newArrayList(dbPost);
            }

            // 更改了表单信息，需生成新的规则
            AuditPolicyArticleDbPost dbPostAdd = duplicateForArticleUpdate(dbPost, po);
            return Lists.newArrayList(dbPost, dbPostAdd);
        }
        throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, JSON.toJSONString(mgrPost));
    }

    private AuditPolicyArticleDbPost duplicateForArticleUpdate(AuditPolicyArticleDbPost dbPost, AuditPolicyArticlePo articlePo) {
        AuditPolicyArticleDbPost dbPostAdd = JSON.parseObject(JSON.toJSONString(dbPost), AuditPolicyArticleDbPost.class);
        dbPostAdd.setDbOperate(AuditPolicyDbOperate.ADD);
        dbPostAdd.setPolicyCode(sequenceNumClient.auditPolicy());

        dbPost.setPolicyName(articlePo.getPolicyName());
        dbPost.setStatus(AuditPolicyStatusCode.DELETED);
        dbPost.setPriority(0);
        dbPost.setAuditPolicyForm(null);
        return dbPostAdd;
    }

}
