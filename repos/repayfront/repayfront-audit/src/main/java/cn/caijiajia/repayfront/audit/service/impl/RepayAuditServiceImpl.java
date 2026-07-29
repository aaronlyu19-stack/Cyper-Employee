package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.dto.repay.CommonRepayAuditConfig;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditResultInput;
import cn.caijiajia.repayfront.audit.dto.repay.output.*;
import cn.caijiajia.repayfront.audit.service.IRepayAuditService;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.BizMapRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.repay.RepayAuditSubmitService;
import cn.caijiajia.repayfront.audit.service.repay.service.AuditPolicyArrange;
import cn.caijiajia.repayfront.audit.service.repay.service.StageOrderInfoCollector;
import cn.caijiajia.repayfront.audit.service.repay.utils.AuditRecordResultUtils;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.PreAuditPolicyGrayConfig;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.distributedlock.IPaymentDistributedLock;
import cn.caijiajia.repayfront.middleware.distributedlock.constants.DistributedLockKeyCode;
import cn.caijiajia.repayfront.middleware.distributedlock.idempotenttool.RepayAuditSubmitIdempotentService;
import cn.caijiajia.repayfront.mysql.domain.TBizMapChangeLog;
import cn.caijiajia.repayfront.mysql.domain.TPreAuditRecord;
import cn.caijiajia.repayfront.mysql.mapper.TBizMapChangeLogMapper;
import cn.caijiajia.repayfront.mysql.mapper.TPreAuditRecordMapper;
import cn.caijiajia.repayfront.repository.auditpolicy.IAuditPolicyRepository;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapChangeType;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapStatus;
import cn.caijiajia.repayfront.repository.bizmap.po.BizMapPo;
import cn.caijiajia.repayfront.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayfront.service.flowtrace.RepayFrontFlowTraceProxy;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Slf4j
@Service
public class RepayAuditServiceImpl implements IRepayAuditService {

    @Autowired
    private BizMapRepositoryProxy bizMapRepositoryProxy;

    @Autowired
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Autowired
    private IAuditPolicyRepository auditPolicyRepository;

    @Autowired
    private RepayAuditSubmitService repayAuditSubmitService;

    @Autowired
    private IBizMapRepository bizMapRepository;

    @Autowired
    private AuditPolicyArrange auditPolicyArrange;

    @Autowired
    private StageOrderInfoCollector stageOrderInfoCollector;

    @Autowired
    private RepayAuditSubmitIdempotentService idempotentService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RepayFrontFlowTraceProxy repayFrontFlowTraceProxy;

    @Autowired
    private TPreAuditRecordMapper preAuditRecordMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private IPaymentDistributedLock distributedLock;

    @Autowired
    private TBizMapChangeLogMapper bizMapChangeLogMapper;

    @Override
    public List<RepayElementPreSubmitOutput> repayAuditPreSubmit(String uid, String bizSerial, String repayFlowId, List<RepayAuditElementInfo> repayAuditElementInfoList) {
        // 灰度判断：灰度开关开启 && UID在灰度范围内
        PreAuditPolicyGrayConfig grayConfig = configs.getPreAuditPolicyGrayConfig();
        if (grayConfig != null && grayConfig.isEnabled() && isInGrayGroup(uid, grayConfig)) {
            if (grayConfig.isLogEnabled()) {
                log.info("[预审灰度] uid={} 进入新逻辑 V2", uid);
            }
            return repayAuditPreSubmit_V2(uid, bizSerial, repayFlowId, repayAuditElementInfoList);
        }

        // 原逻辑：灰度外或开关关闭时使用
        if (grayConfig != null && grayConfig.isLogEnabled()) {
            log.info("[预审灰度] uid={} 使用旧逻辑", uid);
        }

        CommonRepayAuditConfig config = buildCommonRepayAuditConfig(uid);
        return repayAuditElementInfoList.stream()
            .map(info -> RepayElementPreSubmitOutput.builder()
                .repayCategory(info.getRepayCategory())
                .repayElementNo(info.getRepayElementNo())
                .status(repayAuditSubmitService.preSubmitStatusByPreSubmit(uid, info, config))
                .build())
            .collect(Collectors.toList());
    }

    /**
     * 预审接口新逻辑（V2版本）
     * 使用批量预审 + 预审记录落库
     */
    private List<RepayElementPreSubmitOutput> repayAuditPreSubmit_V2(String uid, String bizSerial, String repayFlowId, List<RepayAuditElementInfo> repayAuditElementInfoList) {
        CommonRepayAuditConfig config = buildCommonRepayAuditConfig(uid);

        // 1. 批量预审判断（使用新的优化方法）
        Map<String, PreAuditResult> preAuditResultMap =
            repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(uid, repayAuditElementInfoList, config);

        // 2. 对每个订单保存预审记录（与审核接口保持一致）
        return repayAuditElementInfoList.stream()
            .map(info -> {
                PreAuditResult preAuditResult = preAuditResultMap.get(info.getRepayElementNo());

                // 保存预审记录到 pre_audit_record 表
                savePreAuditRecord(uid, bizSerial, repayFlowId, info, preAuditResult);

                // 返回结果
                return RepayElementPreSubmitOutput.builder()
                    .repayCategory(info.getRepayCategory())
                    .repayElementNo(info.getRepayElementNo())
                    .status(preAuditResult.getStatus())
                    .build();
            })
            .collect(Collectors.toList());
    }

    /**
     * 判断UID是否在灰度范围内
     */
    private boolean isInGrayGroup(String uid, PreAuditPolicyGrayConfig grayConfig) {
        if (StringUtils.isBlank(uid)) {
            return false;
        }

        List<String> uidPrefixList = grayConfig.getUidPrefixList();

        // 空列表表示全量放开
        if (CollectionUtils.isEmpty(uidPrefixList)) {
            return true;
        }

        // 判断UID前缀是否在灰度列表中
        for (String prefix : uidPrefixList) {
            if (uid.startsWith(prefix)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 保存预审记录到 pre_audit_record 表
     * 与审核接口保持一致：每个订单保存一条记录
     */
    private void savePreAuditRecord(String uid, String bizSerial, String repayFlowId, RepayAuditElementInfo info,
                                     PreAuditResult preAuditResult) {
        try {
            TPreAuditRecord record = TPreAuditRecord.builder()
                .bizSerial(bizSerial)
                .repayFlowId(repayFlowId)
                .uid(uid)
                .repayElementNo(info.getRepayElementNo())
                .repayCategory(info.getRepayCategory() != null ? info.getRepayCategory().name() : null)
                .auditStatus(preAuditResult.getStatus().name())
                .policyCode(preAuditResult.getRuleId())
                .createdBy("SYSTEM")
                .updatedBy("SYSTEM")
                .build();

            preAuditRecordMapper.save(record);
            log.info("预审记录已保存: bizSerial={}, repayFlowId={}, uid={}, repayElementNo={}, auditStatus={}, policyCode={}",
                record.getBizSerial(), record.getRepayFlowId(), record.getUid(), record.getRepayElementNo(),
                record.getAuditStatus(), record.getPolicyCode());
        } catch (Exception e) {
            // 预审记录保存失败不影响主流程，只记录日志
            log.error("保存预审记录失败: uid={}, repayElementNo={}, error={}",
                uid, info.getRepayElementNo(), e.getMessage(), e);
        }
    }

    @Override
    public List<RepayElementSubmitOutput> repayAuditSubmit(String uid, String bizSerial, String repayFlowId, List<RepayAuditElementInfo> repayAuditElementInfoList) {
        return idempotentService.supplier(bizSerial, () -> {
            //获取审核主策略及uid是否在白名单
            CommonRepayAuditConfig config = buildCommonRepayAuditConfig(uid);
            Set<RepayElementPreSubmitOutput.PreSubmitStatus> preSubmitStatusSet = repayAuditElementInfoList.stream()
                .map(info -> repayAuditSubmitService.preSubmitStatusByPreSubmit(uid, info, config))
                .collect(Collectors.toSet());
            //如果有多个预审核状态或者没有需要人工审核状态，返回异常。只有需要人工审核才需要进到此逻辑。
            if (preSubmitStatusSet.size() != 1 || !preSubmitStatusSet.contains(RepayElementPreSubmitOutput.PreSubmitStatus.MANUAL_AUDIT)) {
                log.warn("还款审核必须为需要人工审核状态, repayAuditElementInfoList={}, preSubmitStatusSet={}", repayAuditElementInfoList, preSubmitStatusSet);
                throw RepayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_MUST_MANUAL_AUDIT_ONLY, uid);
            }

            //获取提前结清审核策略，由页面配置。
            List<AuditPolicyArticlePo> policyArticlePoList = auditPolicyRepository.selectByStatusList(Lists.newArrayList(AuditPolicyStatusCode.ONLINE));
            //检查策略配置是否正确，及按照指定顺序排序。
            auditPolicyArrange.arrange(policyArticlePoList);
            //获取魔方客群、特征平台标签结果
            RepayPolicyUserInfo repayPolicyUserInfo = stageOrderInfoCollector.buildRepayPolicyUserInfoByUid(uid, bizSerial, policyArticlePoList);
            repayPolicyUserInfo.setRepayFlowId(repayFlowId);

            //添加动态流程视图埋点日志
            repayFrontFlowTraceProxy.earlyAuditDeal(FlowTraceBo.builder().uid(uid).repayLifeToken(bizSerial).build());

            List<RepayElementSubmitOutput> repayElementSubmitOutputList = Lists.newArrayList();
            for (RepayAuditElementInfo repayAuditElementInfo : repayAuditElementInfoList) {
                AuditStatus auditStatus = repayAuditSubmitService.repayAuditSubmit(config, policyArticlePoList, repayAuditElementInfo, repayPolicyUserInfo);
                repayElementSubmitOutputList.add(RepayElementSubmitOutput.builder()
                    .status(auditStatus)
                    .repayCategory(repayAuditElementInfo.getRepayCategory())
                    .repayElementNo(repayAuditElementInfo.getRepayElementNo())
                    .build());
            }
            return repayElementSubmitOutputList;
        });
    }

    @Override
    public RepayAuditResultOutput repayAuditResult(RepayAuditResultInput input) {
        AuditRecordResultUtils.checkInput(input);
        AuditRecordPo po = modelMapper.map(input, AuditRecordPo.class);
        PageInfo<AuditRecordPo> auditRecordPoList = auditRecordRepositoryProxy.selectRange(po, input);
        return RepayAuditResultOutput.builder()
                .auditRecordPoList(auditRecordPoList)
                .build();
    }

    @Override
    public boolean whiteListContained(String uid) {
        return bizMapRepository.selectOneByKeyAndValue(BizMapCode.UID_WHITE_LIST, uid).isPresent();
    }

    @Override
    public RepayAuditWhiteListGetOutput whiteListContainedByUid(String uid,String whiteType) {
        BizMapCode bizMapCode = BizMapCode.UID_WHITE_LIST;
        if(StringUtils.isNotBlank(whiteType)){
            bizMapCode = BizMapCode.valueOf(whiteType);
        }
        Optional<BizMapPo> optionalBizMapPo = bizMapRepository.selectOneByKeyAndValue(bizMapCode, uid);
        RepayAuditWhiteListGetOutput output = new RepayAuditWhiteListGetOutput();
        if (optionalBizMapPo.isPresent()) {
            output.setContained(true);
            output.setOperator(optionalBizMapPo.get().getUpdatedBy());
        } else {
            output.setContained(false);
        }
        return output;
    }

    @Override
    public void whiteListUpdate(String uid, boolean contained, String operator, String whiteType) {
        // 设置默认操作人
        String finalOperator = StringUtils.isNotBlank(operator) ? operator : "SYSTEM";

        BizMapCode bizMapCode = BizMapCode.UID_WHITE_LIST;
        if (StringUtils.isNotBlank(whiteType)) {
            bizMapCode = BizMapCode.valueOf(whiteType);
        }

        // 使用分布式锁防止并发修改
        final BizMapCode finalBizMapCode = bizMapCode;
        distributedLock.lock(DistributedLockKeyCode.WHITE_LIST_UPDATE, uid, () -> {
            whiteListUpdateInternal(uid, contained, finalOperator, finalBizMapCode);
            return null;
        });
    }

    /**
     * 白名单更新内部实现（在分布式锁保护下执行）
     */
    private void whiteListUpdateInternal(String uid, boolean contained, String operator, BizMapCode bizMapCode) {
        if (contained) {
            // 新增白名单逻辑
            handleAddWhiteList(uid, operator, bizMapCode);
        } else {
            // 过期白名单逻辑
            handleExpireWhiteList(uid, operator, bizMapCode);
        }
    }

    /**
     * 处理新增白名单
     */
    private void handleAddWhiteList(String uid, String operator, BizMapCode bizMapCode) {
        // 查询第一条记录（无论状态）
        List<BizMapPo> allRecords = bizMapRepository.selectAllByKeyAndValue(bizMapCode, uid);

        if (CollectionUtils.isEmpty(allRecords)) {
            // 不存在任何记录，直接新增
            bizMapRepository.insertOne(BizMapPo.builder()
                .keyCode(bizMapCode)
                .value(uid)
                .status(BizMapStatus.ACTIVE)
                .updatedBy(operator)
                .build());

            // 记录变更日志（仅限 UID_WHITE_LIST 和 ALIPAY_UID_WHITE_LIST）
            saveChangeLog(bizMapCode, uid, BizMapChangeType.ADD, operator);
            log.info("新增白名单成功: uid={}, bizMapCode={}, operator={}", uid, bizMapCode, operator);
            return;
        }

        // 取第一条记录
        BizMapPo firstRecord = allRecords.get(0);

        if (BizMapStatus.ACTIVE.equals(firstRecord.getStatus()) ||
            firstRecord.getStatus() == null) {
            // 已经是 ACTIVE 状态或 NULL（历史兼容），直接返回
            log.info("白名单已存在且为ACTIVE状态，无需重复添加: uid={}, bizMapCode={}", uid, bizMapCode);
            return;
        }

        if (BizMapStatus.EXPIRED.equals(firstRecord.getStatus())) {
            // 已过期，更新为 ACTIVE
            bizMapRepository.updateStatusToActive(bizMapCode, uid, operator);

            // 记录变更日志（仅限 UID_WHITE_LIST 和 ALIPAY_UID_WHITE_LIST）
            saveChangeLog(bizMapCode, uid, BizMapChangeType.REACTIVATE, operator);
            log.info("重新激活白名单成功: uid={}, bizMapCode={}, operator={}", uid, bizMapCode, operator);
        }
    }

    /**
     * 处理过期白名单
     */
    private void handleExpireWhiteList(String uid, String operator, BizMapCode bizMapCode) {
        // 查询所有记录
        List<BizMapPo> allRecords = bizMapRepository.selectAllByKeyAndValue(bizMapCode, uid);

        if (CollectionUtils.isEmpty(allRecords)) {
            // 不存在任何记录，无需处理
            log.info("白名单不存在，无需过期: uid={}, bizMapCode={}", uid, bizMapCode);
            return;
        }

        // 过滤出需要更新的 ACTIVE 或 NULL 状态记录
        List<BizMapPo> activeRecords = allRecords.stream()
            .filter(record -> BizMapStatus.ACTIVE.equals(record.getStatus()) ||
                record.getStatus() == null)
            .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(activeRecords)) {
            // 所有记录都已经是 EXPIRED 状态
            log.info("白名单已全部过期，无需重复操作: uid={}, bizMapCode={}", uid, bizMapCode);
            return;
        }

        // 批量更新为 EXPIRED 状态
        bizMapRepository.updateStatusToExpired(bizMapCode, uid, "手动失效", operator);

        // 记录变更日志（仅限 UID_WHITE_LIST 和 ALIPAY_UID_WHITE_LIST）
        saveChangeLog(bizMapCode, uid, BizMapChangeType.EXPIRE, operator);
        log.info("过期白名单成功: uid={}, bizMapCode={}, count={}, operator={}",
            uid, bizMapCode, activeRecords.size(), operator);
    }

    /**
     * 保存变更日志（只有 UID_WHITE_LIST 才记录）
     */
    private void saveChangeLog(BizMapCode bizMapCode, String uid, BizMapChangeType changeType, String operator) {
        // 只有 UID_WHITE_LIST才记录变更日志
        if (bizMapCode != BizMapCode.UID_WHITE_LIST) {
            return;
        }

        TBizMapChangeLog changeLog = TBizMapChangeLog.builder()
                .bizMapKey(bizMapCode.getMapKey())
                .uid(uid)
                .changeType(changeType.getCode())
                .changeReason(changeType.getDescription())
                .sourceSystem("repayfront")
                .operator(operator)
                .build();

        bizMapChangeLogMapper.save(changeLog);
    }

    private CommonRepayAuditConfig buildCommonRepayAuditConfig(String uid) {
        AuditPolicyMain policyMain = bizMapRepositoryProxy.selectAuditPolicyMain();
        boolean uidWhiteList = bizMapRepository.selectOneByKeyAndValue(BizMapCode.UID_WHITE_LIST, uid).isPresent();
        return CommonRepayAuditConfig.create(policyMain, uidWhiteList);
    }
}
