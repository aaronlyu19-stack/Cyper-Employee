package cn.caijiajia.loancore.component.processor.logincome.tag;

import cn.caijiajia.loancore.common.bean.LoanLogSpecFiled;
import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanCheckManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.repository.TagRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.TagDTO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 打标回灌 - 入账处理器
 * <p>
 * 根据TC码更新业务表数据，更新标签表，生成loanLog/termLog，保存全部数据
 *
 * @author zfl
 * @date 2026-02-10
 */
@Slf4j
@Component
public class TagIncomeProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private ConfigsProxy configs;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCheckManager loanCheckManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;
    @Autowired
    private TagRepositoryProxy tagRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 1. 备份pre快照，生成post对象
        LoanDO postLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(context.getPreLoanDO());
        List<TermDO> postTermDOList = LoanQueryMapper.INSTANCE.snapshotTermDOList(context.getPreTermDOList());
        List<TermExtDO> postTermExtDOList = LoanQueryMapper.INSTANCE.snapshotTermExtDOList(context.getPreTermExtDOList());
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(postTermExtDOList, TermExtDO::getTermId);

        // 2. 根据TC码更新loan/term金额字段
        updateByLoanCode(context, postLoanDO, postTermDOList, termExtDOMap);

        // 3. 统计分期状态 & 订单状态 & 校验
        statAndCheck(context, postLoanDO, postTermDOList, termExtDOMap);

        // 4. 更新标签表
        LoanTagDO postLoanTagDO = buildPostLoanTagDO(context);
        List<TermTagDO> postTermTagDOList = buildPostTermTagDOList(context);

        // 出让更新订单状态
        if(TagType.SOLD == postLoanTagDO.getHandleTagType()){
            postLoanDO.setLoanStatus(LoanStatus.E);
        }

        // 5. 生成loanLog/termLog
        LedgerSeqDO ledgerSeq = ledgerManager.getNextLedgerSeq(postLoanDO.getUid(), postLoanDO.getBillNo());
        LoanLogDO loanLogDO = generateLoanLog(context, postLoanDO, ledgerSeq);
        List<TermLogDO> termLogDOList = generateTermLogs(context, postLoanDO, postTermDOList, termExtDOMap, loanLogDO);

        // 6. 通过TagRepositoryProxy保存全部数据
        saveAll(context, postLoanDO, postTermDOList, postLoanTagDO, postTermTagDOList,
                loanLogDO, termLogDOList, ledgerSeq);

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 根据TC码更新loan/term金额字段
     */
    private void updateByLoanCode(LogIncomeContext context, LoanDO postLoanDO,
                                  List<TermDO> postTermDOList, Map<String, TermExtDO> termExtDOMap) {
        LoanWithCode loanWithCode = new LoanWithCode();
        loanWithCode.setClsLoan(postLoanDO);
        loanWithCode.setClsTermList(postTermDOList);
        loanWithCode.setClsTermExtMap(termExtDOMap);
        loanWithCode.setLoanCodeDOS(context.getLoanCodeDOS());
        loanWithCode.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        context.setLoanEventMappingConfigMap(configs.getLoanEventMappingConfigMap());
        loanCodeOperationService.updateLoanByLoanCode(loanWithCode);
    }

    /**
     * 统计分期状态、订单状态、订单校验
     */
    private void statAndCheck(LogIncomeContext context, LoanDO postLoanDO,
                              List<TermDO> postTermDOList, Map<String, TermExtDO> termExtDOMap) {
        Map<String, TermLogDTO> termLogDTOMap = ClsCollectionUtil.toMap(context.getTermLog(), TermLogDTO::getTermId);
        postTermDOList.forEach(term -> termManager.statTerm(
                term,
                termExtDOMap.get(term.getTermId()),
                DateUtil.toLocalDate(context.getLoanLog().getTransDate()),
                null,
                context.getLoanEventEnum()
        ));
        loanManager.statLoan(postLoanDO, postTermDOList);
        loanCheckManager.checkLoan(postLoanDO, postTermDOList);
    }

    /**
     * 构建打标后的借据标签
     */
    private LoanTagDO buildPostLoanTagDO(LogIncomeContext context) {
        LoanTagDO loanTagDO = context.getPreLoanTagDO();
        if (loanTagDO == null) {
            loanTagDO = new LoanTagDO();
            loanTagDO.setUid(context.getUid());
            loanTagDO.setBillNo(context.getBillNo());
        }
        // 从termLog中取第一条的标签信息更新到loanTag
        List<TermLogDTO> termLogs = context.getTermLog();
        if (CollectionUtils.isNotEmpty(termLogs)) {
            TermLogDTO firstTermLog = termLogs.stream()
                    .filter(t -> StringUtils.isNotBlank(t.getTagType()))
                    .findFirst().orElse(null);
            if (firstTermLog != null) {
                updateLoanTagByKind(loanTagDO, firstTermLog);
            }
        }
        return loanTagDO;
    }

    /**
     * 构建打标后的分期标签列表
     */
    private List<TermTagDO> buildPostTermTagDOList(LogIncomeContext context) {
        Map<String, TermTagDO> preTermTagMap = buildPreTermTagMap(context);
        Map<String, TermLogDTO> termLogMap = ClsCollectionUtil.toMap(context.getTermLog(), TermLogDTO::getTermId);

        List<TermTagDO> result = Lists.newArrayList();
        for (TermLogDTO termLogDTO : context.getTermLog()) {
            if (StringUtils.isBlank(termLogDTO.getTagType())) {
                continue;
            }
            TermTagDO termTagDO = preTermTagMap.get(termLogDTO.getTermId());
            if (termTagDO == null) {
                termTagDO = new TermTagDO();
                termTagDO.setUid(context.getUid());
                termTagDO.setBillNo(context.getBillNo());
                termTagDO.setTermId(termLogDTO.getTermId());
            }
            updateTermTagByKind(termTagDO, termLogDTO);
            result.add(termTagDO);
        }
        return result;
    }

    /**
     * 生成借据日志
     */
    private LoanLogDO generateLoanLog(LogIncomeContext context, LoanDO postLoanDO, LedgerSeqDO ledgerSeq) {
        LoanLogSpecFiled specFiled = new LoanLogSpecFiled();
        specFiled.setBatchNo(context.getLoanLog().getBatchNo());
        specFiled.setTransDate(context.getLoanLog().getTransDate());

        return ledgerManager.generateLoanLogWithSpecFiled(
                context.getAdjustId(),
                context.getLoanEventEnum(),
                context.getPreLoanDO(),
                postLoanDO,
                ledgerSeq,
                specFiled,
                ClsCollectionUtil.extractDistinctToList(context.getLoanCodeDOS(), LoanCodeDO::getTermNo),
                DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()));
    }

    /**
     * 生成分期日志
     */
    private List<TermLogDO> generateTermLogs(LogIncomeContext context, LoanDO postLoanDO,
                                             List<TermDO> postTermDOList,
                                             Map<String, TermExtDO> termExtDOMap,
                                             LoanLogDO loanLogDO) {
        Map<String, TermDO> preTermDOMap = ClsCollectionUtil.toMap(context.getPreTermDOList(), TermDO::getTermId);
        Map<String, TermExtDO> preTermExtDOMap = ClsCollectionUtil.toMap(context.getPreTermExtDOList(), TermExtDO::getTermId);
        Map<String, TermLogDTO> termLogDTOMap = ClsCollectionUtil.toMap(context.getTermLog(), TermLogDTO::getTermId);

        List<Integer> affectedTermNos = ClsCollectionUtil.extractDistinctToList(
                context.getLoanCodeDOS(), LoanCodeDO::getTermNo);

        return postTermDOList.stream()
                .filter(term -> affectedTermNos.contains(term.getTermNo()))
                .map(term -> {
                    TermLogSpecFiled filed = buildTermLogSpecFiled(termLogDTOMap.get(term.getTermId()));
                    return ledgerManager.generateTermLog(
                            loanLogDO,
                            preTermDOMap.get(term.getTermId()),
                            term,
                            filed,
                            preTermExtDOMap.get(term.getTermId()),
                            termExtDOMap.get(term.getTermId()),
                            DateUtil.toLocalDateTime(context.getLoanLog().getTransDate())
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 保存全部数据
     */
    private void saveAll(LogIncomeContext context, LoanDO postLoanDO, List<TermDO> postTermDOList,
                         LoanTagDO postLoanTagDO, List<TermTagDO> postTermTagDOList,
                         LoanLogDO loanLogDO, List<TermLogDO> termLogDOList, LedgerSeqDO ledgerSeq) {
        TagDTO tagDTO = new TagDTO();
        tagDTO.setBizSerial(context.getAdjustId());
        tagDTO.setLoanDO(postLoanDO);
        tagDTO.setTermList(postTermDOList);
        tagDTO.setLoanTagDO(postLoanTagDO);
        tagDTO.setTermTagDOList(postTermTagDOList);
        tagDTO.setLoanLogDO(loanLogDO);
        tagDTO.setTermLogList(termLogDOList);
        tagDTO.setLoanCodeDOS(context.getLoanCodeDOS());
        tagDTO.setLedgerSeqDO(ledgerSeq);
        tagRepositoryProxy.tagIncome(tagDTO);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 构建分期日志特殊字段（打标信息）
     */
    private TermLogSpecFiled buildTermLogSpecFiled(TermLogDTO termLogDTO) {
        TermLogSpecFiled filed = new TermLogSpecFiled();
        if (termLogDTO == null || StringUtils.isBlank(termLogDTO.getTagType())) {
            return filed;
        }
        TagType tagType = TagType.valueOf(termLogDTO.getTagType());
        filed.setTagType(tagType);
        filed.setTagKind(tagType.getTagKind());
        filed.setTagTime(termLogDTO.getTagTime());
        filed.setTagContent(termLogDTO.getTagContent());
        return filed;
    }

    /**
     * 根据tagKind更新借据标签
     */
    private void updateLoanTagByKind(LoanTagDO loanTagDO, TermLogDTO termLogDTO) {
        TagType tagType = TagType.valueOf(termLogDTO.getTagType());
        TagKind tagKind = tagType.getTagKind();
        switch (tagKind) {
            case P:
                loanTagDO.setProcessTagType(tagType);
                loanTagDO.setProcessTagTime(termLogDTO.getTagTime());
                loanTagDO.setProcessTagContent(termLogDTO.getTagContent());
                break;
            case H:
                loanTagDO.setHandleTagType(tagType);
                loanTagDO.setHandleTagTime(termLogDTO.getTagTime());
                loanTagDO.setHandleTagContent(termLogDTO.getTagContent());
                break;
            case W:
                loanTagDO.setWriteOffTagType(tagType);
                loanTagDO.setWriteOffTagTime(termLogDTO.getTagTime());
                loanTagDO.setWriteOffTagContent(termLogDTO.getTagContent());
                break;
            case O:
                loanTagDO.setObtainedTagType(tagType);
                loanTagDO.setObtainedTagTime(termLogDTO.getTagTime());
                loanTagDO.setObtainedTagContent(termLogDTO.getTagContent());
                break;
            default:
                log.warn("不支持的tagKind: {}", tagKind);
        }
    }

    /**
     * 根据tagKind更新分期标签
     */
    private void updateTermTagByKind(TermTagDO termTagDO, TermLogDTO termLogDTO) {
        TagType tagType = TagType.valueOf(termLogDTO.getTagType());
        TagKind tagKind = tagType.getTagKind();
        switch (tagKind) {
            case P:
                termTagDO.setProcessTagType(tagType);
                termTagDO.setProcessTagTime(termLogDTO.getTagTime());
                termTagDO.setProcessTagContent(termLogDTO.getTagContent());
                break;
            case H:
                termTagDO.setHandleTagType(tagType);
                termTagDO.setHandleTagTime(termLogDTO.getTagTime());
                termTagDO.setHandleTagContent(termLogDTO.getTagContent());
                break;
            case W:
                termTagDO.setWriteOffTagType(tagType);
                termTagDO.setWriteOffTagTime(termLogDTO.getTagTime());
                termTagDO.setWriteOffTagContent(termLogDTO.getTagContent());
                break;
            case O:
                termTagDO.setObtainedTagType(tagType);
                termTagDO.setObtainedTagTime(termLogDTO.getTagTime());
                termTagDO.setObtainedTagContent(termLogDTO.getTagContent());
                break;
            default:
                log.warn("不支持的tagKind: {}", tagKind);
        }
    }

    /**
     * 构建打标前分期标签映射
     */
    private Map<String, TermTagDO> buildPreTermTagMap(LogIncomeContext context) {
        List<TermTagDO> preTermTagDOList = context.getPreTermTagDOList();
        if (CollectionUtils.isEmpty(preTermTagDOList)) {
            return java.util.Collections.emptyMap();
        }
        return ClsCollectionUtil.toMap(preTermTagDOList, TermTagDO::getTermId);
    }
}
