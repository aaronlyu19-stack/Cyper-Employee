package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.assemble.element.domainobj.channelcore.ChannelPartnerElementObject;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyDbOperate;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleMgrPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleVo;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicyDropDownEntryDefinition;
import cn.caijiajia.repayfront.audit.dto.mgr.input.BpmAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.input.MgrAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyDetailDefinitionGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyListGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyMainGetOutput;
import cn.caijiajia.repayfront.audit.dto.mgr.output.MgrAuditPolicyPostOutput;
import cn.caijiajia.repayfront.audit.service.IMgrAuditPolicyService;
import cn.caijiajia.repayfront.audit.service.mgr.builder.AuditPolicyRepositoryBuilder;
import cn.caijiajia.repayfront.audit.service.mgr.check.AuditPolicyArticleRefresher;
import cn.caijiajia.repayfront.audit.service.mgr.check.AuditPolicyArticleUpdateDbChecker;
import cn.caijiajia.repayfront.audit.service.mgr.check.AuditPolicySectionOptionChecker;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bizflow.RepayBizFlowHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.AuditPolicyUpdateBpmDisplayHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyUpdateBpmLockService;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.BizMapRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.tradelog.AuditPolicyUpdateTradeLogHelper;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionDefinitionConstants;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyAssetBankOption;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyBizTypeOption;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.option.AuditPolicyCustomerGroupOption;
import cn.caijiajia.repayfront.client.ChannelCoreConfigClient;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.TradeStatus;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.middleware.distributedlock.idempotenttool.AuditPolicyUpdateIdempotentService;
import cn.caijiajia.repayfront.middleware.magic.IMagicQuery;
import cn.caijiajia.repayfront.repository.auditpolicy.IAuditPolicyRepository;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.repayfront.audit.service.mgr.builder.AuditPolicyDefinitionBuilder.*;
import static cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils.calcSectionOptionMgrKey;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Slf4j
@Service
public class MgrAuditPolicyServiceImpl implements IMgrAuditPolicyService {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IAuditPolicyRepository auditPolicyRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private AuditPolicyArticleRefresher articleRefresher;

    @Autowired
    private AuditPolicyArticleUpdateDbChecker articleUpdateDbChecker;

    @Autowired
    private AuditPolicyRepositoryBuilder repositoryBuilder;

    @Autowired
    private AuditPolicyRepositoryProxy auditPolicyRepositoryProxy;

    @Autowired
    private RepayBizFlowHelper repayBizFlowHelper;

    @Autowired
    private AuditPolicyUpdateIdempotentService idempotentService;

    @Autowired
    private AuditPolicyUpdateBpmLockService auditPolicyUpdateBpmLockService;

    @Autowired
    private BizMapRepositoryProxy bizMapRepositoryProxy;

    @Autowired
    private AuditPolicyUpdateTradeLogHelper tradeLogHelper;

    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private ChannelCoreConfigClient channelCoreConfigClient;

    @Autowired
    private IMagicQuery magicQuery;

    @Override
    public MgrAuditPolicyMainGetOutput fetchAuditPolicyMain() {
        AuditPolicyMain auditPolicyMain = bizMapRepositoryProxy.selectAuditPolicyMain();
        return MgrAuditPolicyMainGetOutput.builder().policyMain(auditPolicyMain).build();
    }

    @Override
    public MgrAuditPolicyListGetOutput fetchAuditPolicyList() {
        List<AuditPolicyArticleVo> auditPolicyPoList = auditPolicyRepository.selectByStatusList(Lists.newArrayList(
            AuditPolicyStatusCode.ONLINE,
            AuditPolicyStatusCode.OFFLINE)
        ).stream().map(po -> {
            AuditPolicyArticleVo article = modelMapper.map(po, AuditPolicyArticleVo.class);
            validator.validate(article);
            return article;
        }).collect(Collectors.toList());
        return MgrAuditPolicyListGetOutput.builder().policyList(auditPolicyPoList).build();
    }

    @Override
    public MgrAuditPolicyDetailDefinitionGetOutput fetchAuditPolicyDefinition() {
        MgrAuditPolicyDetailDefinitionGetOutput output = new MgrAuditPolicyDetailDefinitionGetOutput();
        output.setAuditPolicySectionList(buildForAuditPolicySection());
        output.setPolicyMatchActionSection(buildForPolicyMatchActionSection());
        output.setDropDownMap(Maps.newHashMap());

        output.getDropDownMap().put(
            calcSectionOptionMgrKey(AuditPolicySectionCode.ASSET_BANK, AuditPolicyAssetBankOption.ASSET_ID),
            fundConfigGather.getFundsPartners().stream()
                .map(BUILD_FOR_ASSET_ID_DROP_DOWN)
                .collect(Collectors.toList())
        );

//        output.getDropDownMap().put(
//            calcSectionOptionMgrKey(AuditPolicySectionCode.CUSTOMER_GROUP, AuditPolicyCustomerGroupOption.MAGIC),
//            magicQuery.magicTagList(AuditPolicySectionDefinitionConstants.MAGIC_TAG_GROUP_NAME).stream()
//                .map(component -> AuditPolicyDropDownEntryDefinition.builder()
//                    .caption(component.getCaption())
//                    .value(component.getKey())
//                    .build()
//                ).collect(Collectors.toList())
//        );

        //初始化渠道列表
        output.getDropDownMap().put(
            calcSectionOptionMgrKey(AuditPolicySectionCode.BIZ_TYPE, AuditPolicyBizTypeOption.API_ASSET),
                channelCoreConfigClient.queryAPIChannelList().stream()
                .map(component -> AuditPolicyDropDownEntryDefinition.builder()
                        .caption(component.getChannelName()+ "[" + component.getChannelCode() + "]")
                        .value(component.getChannelCode())
                        .build()
                ).collect(Collectors.toList())
        );

        return validator.requireVerified(output);
    }

    @Override
    public MgrAuditPolicyPostOutput mgrUpdateAuditPolicy(MgrAuditPolicyPostInput input) {
        validator.validate(input);
        Map<String, String> apiChannelNameMap = channelCoreConfigClient.queryAPIChannelList().stream().collect(Collectors.toMap(ChannelPartnerElementObject::getChannelCode, ChannelPartnerElementObject::getChannelName,(existingValue, newValue) -> existingValue));
        String developMsg = idempotentService.supplier(() -> {
            Map<String, AuditPolicyArticlePo> articlePoMap = selectPolicyArticlePoActiveList();

            List<AuditPolicyArticleDbPost> dbPostList = checkAndMapToArticleDbPostList(input.getPolicyList(), articlePoMap, input.getOperator());
            BpmSimpleForm bpmSimpleForm = AuditPolicyUpdateBpmDisplayHelper.create(input.getPolicyMain(), dbPostList, articlePoMap,apiChannelNameMap);

            String bizSerial = IDUtils.genUUID();

            if (auditPolicyUpdateBpmLockService.isLocked(bizSerial)) {
                throw ExceptionUtils.newClientException(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_UPDATE_BPM_SUBMIT_REDUNDANCY);
            }
            BizflowResp resp = repayBizFlowHelper.runAuditPolicyUpdate(input, bpmSimpleForm, dbPostList, bizSerial);
            return bizSerial;
        });
        return MgrAuditPolicyPostOutput.builder()
            .status(TradeStatus.SUCCESS)
            .developMsg(developMsg)
            .build();
    }

    @Override
    public MgrAuditPolicyPostOutput bpmUpdateAuditPolicy(BpmAuditPolicyPostInput input) {
        validator.validate(input);

        try {
            List<AuditPolicyArticlePo> doPostListForInsert = Lists.newArrayList();
            List<AuditPolicyArticlePo> doPostPoListForUpdate = Lists.newArrayList();

            if (CollectionUtils.isNotEmpty(input.getDbPostList())) {
                Map<String, AuditPolicyArticlePo> articlePoMap = selectPolicyArticlePoActiveList();
                Pair<List<AuditPolicyArticlePo>, List<AuditPolicyArticlePo>> pair = checkAndSplitForInsertDb(input.getDbPostList(), articlePoMap);
                doPostListForInsert = pair.getLeft();
                doPostPoListForUpdate = pair.getRight();
                tradeLogHelper.insertArticlePoList(doPostListForInsert, input.getOperator());
                tradeLogHelper.updateArticlePoList(doPostPoListForUpdate, articlePoMap, input.getOperator());
            }
            tradeLogHelper.updatePolicyMain(input.getPolicyMain(), bizMapRepositoryProxy.selectAuditPolicyMain(), input.getOperator());

            auditPolicyRepositoryProxy.updateBatch(input.getPolicyMain(), doPostListForInsert, doPostPoListForUpdate, input.getOperator());
            return MgrAuditPolicyPostOutput.builder()
                .status(TradeStatus.SUCCESS)
                .build();
        } catch (Exception e) {
            LOGGER.error(e, LogPayLoad.of("审批规则实际变更出现异常，变更可能未生效", input));
            return MgrAuditPolicyPostOutput.builder()
                .status(TradeStatus.FAILURE)
                .developMsg(e.getMessage())
                .build();
        }
    }

    private Map<String, AuditPolicyArticlePo> selectPolicyArticlePoActiveList() {
        List<AuditPolicyArticlePo> policyPoList = auditPolicyRepository.selectByStatusList(Lists.newArrayList(
            AuditPolicyStatusCode.ONLINE,
            AuditPolicyStatusCode.OFFLINE
        ));
        return Maps.uniqueIndex(policyPoList, AuditPolicyArticlePo::getPolicyCode);
    }

    private Pair<List<AuditPolicyArticlePo>, List<AuditPolicyArticlePo>> checkAndSplitForInsertDb(List<AuditPolicyArticleDbPost> dbPostList, Map<String, AuditPolicyArticlePo> articlePoMap) {
        articleUpdateDbChecker.check(dbPostList, articlePoMap);

        int policyEdition = dbPostList.get(0).getPolicyEdition() + 1;
        dbPostList.forEach(item -> item.setPolicyEdition(policyEdition));

        List<AuditPolicyArticlePo> poListForInsert = dbPostList.stream()
            .filter(item -> item.getDbOperate() == AuditPolicyDbOperate.ADD)
            .map(repositoryBuilder::buildArticlePo)
            .collect(Collectors.toList());


        List<AuditPolicyArticlePo> poListForUpdate = dbPostList.stream()
            .filter(item -> item.getDbOperate() == AuditPolicyDbOperate.UPDATE)
            .map(repositoryBuilder::buildArticlePo)
            .collect(Collectors.toList());

        return Pair.of(poListForInsert, poListForUpdate);
    }

    private List<AuditPolicyArticleDbPost> checkAndMapToArticleDbPostList(List<AuditPolicyArticleMgrPost> articleMgrPostList, Map<String, AuditPolicyArticlePo> articlePoMap, String operator) {
        if (CollectionUtils.isEmpty(articleMgrPostList)) {
            return Lists.newArrayList();
        }
        List<AuditPolicyForm> policyFormList = articleMgrPostList.stream()
            .map(AuditPolicyArticleMgrPost::getAuditPolicyForm)
            .collect(Collectors.toList());

        AuditPolicySectionOptionChecker.checkForPostAuditPolicy(policyFormList);
        List<AuditPolicyArticleDbPost> articleDbPostList = articleRefresher.refresh(articleMgrPostList, articlePoMap, operator);
        articleUpdateDbChecker.check(articleDbPostList, articlePoMap);
        return articleDbPostList;
    }

}
