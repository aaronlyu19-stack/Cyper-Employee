package cn.caijiajia.loancore.component.processor.logincome.tag;

import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.LoanSyncMapper;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 打标回灌 - 构建LoanChangeBO处理器
 * <p>
 * 根据回灌数据中的前后值和标签信息构建LoanChangeBO（含TagChangeBO）
 *
 * @author zfl
 * @date 2026-02-10
 */
@Slf4j
@Component
public class TagChangeBuildProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 1. 构建基础LoanChangeBO（金额、状态变更）
        LoanChangeBO loanChangeBO = buildBaseLoanChangeBO(context);

        // 2. 补充标签变更信息（TagChangeBO）
        enrichTagChanges(loanChangeBO, context);

        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 构建基础LoanChangeBO（复用LoanCodeServiceUtil）
     */
    private LoanChangeBO buildBaseLoanChangeBO(LogIncomeContext context) {
        LoanBO preLoanBO = LoanQueryMapper.INSTANCE.convertLoan(context.getPreLoanDO());
        LoanBO postLoanBO = LoanSyncMapper.INSTANCE.convertLoanBO(context.getLoanLog());

        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(
                context.getPreTermExtDOList(), TermExtDO::getTermId);
        List<TermBO> preTermBOList = context.getPreTermDOList().stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(
                        preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());

        List<TermBO> postTermBOList = LoanSyncMapper.INSTANCE.convertTermBOList(context.getTermLog());

        return LoanCodeServiceUtil.buildLoanChangeBO(
                preLoanBO, postLoanBO, preTermBOList, postTermBOList);
    }

    /**
     * 补充标签变更信息到TermChangeBO中
     */
    private void enrichTagChanges(LoanChangeBO loanChangeBO, LogIncomeContext context) {
        List<TermLogDTO> termLogs = context.getTermLog();
        if (CollectionUtils.isEmpty(termLogs)) {
            return;
        }

        // 构建preTermTag映射 (termId -> TermTagDO)
        Map<String, TermTagDO> preTermTagMap = buildPreTermTagMap(context);

        // 构建termLog映射 (termId -> TermLogDTO)
        Map<String, TermLogDTO> termLogMap = ClsCollectionUtil.toMap(termLogs, TermLogDTO::getTermId);

        // 为每个TermChangeBO补充标签变更
        for (TermChangeBO termChangeBO : loanChangeBO.getTermChangeBOS()) {
            TermLogDTO termLogDTO = termLogMap.get(termChangeBO.getTermId());
            if (termLogDTO == null || StringUtils.isBlank(termLogDTO.getTagType())) {
                continue;
            }

            TagType postTagType = TagType.valueOf(termLogDTO.getTagType());
            TagKind tagKind = postTagType.getTagKind();

            // 获取前值标签类型
            TagType preTagType = getPreTagType(preTermTagMap, termChangeBO.getTermId(), tagKind);

            TagChangeBO tagChangeBO = TagChangeBO.builder()
                    .tagKind(tagKind)
                    .preTagType(preTagType)
                    .postTagType(postTagType)
                    .build();

            termChangeBO.setTermTagChangeBOS(Lists.newArrayList(tagChangeBO));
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

    /**
     * 获取打标前的标签类型
     */
    private TagType getPreTagType(Map<String, TermTagDO> preTermTagMap,
                                  String termId, TagKind tagKind) {
        TermTagDO preTermTag = preTermTagMap.get(termId);
        if (preTermTag == null) {
            return null;
        }
        switch (tagKind) {
            case P:
                return preTermTag.getProcessTagType();
            case H:
                return preTermTag.getHandleTagType();
            case W:
                return preTermTag.getWriteOffTagType();
            case O:
                return preTermTag.getObtainedTagType();
            default:
                return null;
        }
    }
}
