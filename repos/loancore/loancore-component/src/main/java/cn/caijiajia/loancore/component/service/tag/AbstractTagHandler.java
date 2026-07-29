package cn.caijiajia.loancore.component.service.tag;

import cn.caijiajia.loancore.common.bean.TermLogSpecFiled;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.component.bo.common.*;
import cn.caijiajia.loancore.component.bo.loancode.LoanWithCode;
import cn.caijiajia.loancore.component.bo.tag.AssetTaggingBo;
import cn.caijiajia.loancore.component.bo.tag.TermTaggingBo;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanManager;
import cn.caijiajia.loancore.component.manager.TermManager;
import cn.caijiajia.loancore.component.mapper.LoanCodeMapperProxy;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.tag.context.TagContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeOperationService;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.component.util.AssetTagReflection;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.dto.TagDTO;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 标处理抽象类
 * @description: AbstractTagHandler
 * @author: zfl
 * @create: 2025-08-21 14:46
 **/

public abstract class AbstractTagHandler {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermManager termManager;
    @Autowired
    private LoanManager loanManager;
    @Autowired
    private LoanCodeMapperProxy loanCodeMapperProxy;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private LoanCodeOperationService loanCodeOperationService;

    /**
     * 打标操作
     * @param context 上下文
     */
    public void doProcess(TagContext context) {
        TagType tagType = context.getTagType();
        TagKind tagKind = context.getTagKind();
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        List<TermTaggingBo> assetTaggingList = assetTaggingBo.getAssetTaggingList();
        Map<String, TermTagBo> termTagMap = context.getCurrentTermTagMap();
        LoanTagBo loanTagBo = context.getLoanTagBo();
        // ~ 如果loanTagBo为空，初始化loanTag
        if (loanTagBo == null) {
            loanTagBo = loanManager.newLoanTagBo(assetTaggingBo.getBillNo(), assetTaggingBo.getUid());
        }
        // ~ loan_tag打标
        taggingLoanTag(context, assetTaggingList, loanTagBo, tagKind, tagType);
        // termTag打标
        termTagMap = taggingTermTags(termTagMap, assetTaggingList, assetTaggingBo);
        context.setCurrentTermTagMap(termTagMap);
        doProcessByTagKind(context);
    }

    protected abstract void doProcessByTagKind(TagContext context) ;

    /**
     * 基于变更前、后分期，产生
     * @param loan         loan
     * @param currentTermTagMap termTagMap
     * @param tagChangeBOMap tagChangeBOMap
     * @param loanMap         loanMap
     * @param termsMap        preTermMap
     * @param currentTermsMap postTermMap
     * @param compensate      compensate
     * @return LoanChangeBO
     */
    public LoanChangeBO transferChangeBOMap(LoanBO loan, Map<String, TermBO> termsMap,
                                            Map<String, TermBO> currentTermsMap,
                                            Map<String, TermTagBo> termTagMap,
                                            Map<String, TermTagBo> currentTermTagMap) {

        List<TermChangeBO> termChangeBoList = currentTermTagMap.values().stream()
                .map(currentTermTag -> {
                    TermBO preTerm = termsMap.get(currentTermTag.getTermId());
                    TermBO currentTerm = currentTermsMap.get(currentTermTag.getTermId());
                    TermTagBo termTagBo = termTagMap.get(currentTermTag.getTermId());
                    List<TagChangeBO> tagChangeBOS = AssetTagReflection.buildTagChangeBO(termTagBo, currentTermTag);
                    List<TermComponentChangeBO> changeBOS = LoanAmtReflectionUtil.buildNewTermChangeBO(preTerm, currentTerm);
                    return TermChangeBO.builder()
                            .termNo(preTerm.getTermNo())
                            .billNo(preTerm.getBillNo())
                            .termId(preTerm.getTermId())
                            .termComponentChangeBOS(changeBOS)
                            .termTagChangeBOS(tagChangeBOS)
                            .preOutAccountStatus(ObjectUtils.defaultIfNull(preTerm.getOutAccount(), Indicator.N))
                            .postOutAccountStatus(currentTerm.getOutAccount())
                            .preOwnedOrg(preTerm.getOwnedOrg())
                            .postOwnedOrg(currentTerm.getOwnedOrg())
                            .preCompensatedStatus(preTerm.getCompensated())
                            .postCompensatedStatus(currentTerm.getCompensated())
                            .build();
                })
                .collect(Collectors.toList());
        return loanCodeMapperProxy.transferLoanChangeBO(loan, termChangeBoList);
    }


    /**
     * 检查
     *
     * @param context 上下文
     */
    public void check(TagContext context) {

        // 通用校验
        checkLoanInfo(context);
        // 个性化校验
        checkByTagKind(context);
    }

    /**
     * 个性化校验
     *
     * @param context 上下文
     */
    protected abstract void checkByTagKind(TagContext context);

    /**
     * 校验订单数据
     * <p>
     * 1.校验订单状态是否终止
     * 2.校验订单打标顺序
     * 3.订单在途校验
     * 4.部分标签与其他标互斥
     *
     * @param context 上下文
     */
    private void checkLoanInfo(TagContext context) {
        LoanBO loan = context.getLoan();
        String billNo = loan.getBillNo();
        String uid = loan.getUid();
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        TermTaggingBo termTaggingBo = assetTaggingBo.getAssetTaggingList().get(0);
        TagType tagType = termTaggingBo.getTagType();
        LoanTagBo loanTagBo = context.getLoanTagBo();
        if (Objects.nonNull(loanTagBo)) {
            Map<String, TermTagBo> termTagMap = context.getTermTagMap();
            this.checkTermTag(assetTaggingBo, termTagMap);
        }

        // 校验打标顺序
        final List<TagType> afterAt = tagType.getAfterAt();
        if (CollectionUtils.isNotEmpty(afterAt)) {
            LoanTagDO loanTag = loanQueryService.findLoanTag(uid, billNo, afterAt);
            ExceptionUtils.checkArgument(Objects.nonNull(loanTag), "打标顺序校验失败");
        }
    }

    /**
     * 校验期供标签标签
     *
     * @param assetTaggingBo 资产打标信息
     * @param termTagBoMap   标签列表
     */
    private void checkTermTag(AssetTaggingBo assetTaggingBo, Map<String, TermTagBo> termTagBoMap) {

        assetTaggingBo.getAssetTaggingList().forEach(
                termTaggingBo -> {
                    TermTagBo termTagBo = termTagBoMap.get(termTaggingBo.getTermId());
                    TagType tagType = termTaggingBo.getTagType();
                    final TagKind tagKind = tagType.getTagKind();
                    // ~ 标签存在校验
                    TagType existType = AssetTagReflection.getTagType(termTagBo, tagKind);
                    ExceptionUtils.checkArgument(tagType != existType && !tagType.isRevoke(), "订单已存在该标签,不允许重复打标");
                    // 是否同类型互斥标
                    final boolean exclusive = tagType.isExclusive();
                    ExceptionUtils.checkArgument(existType == null && exclusive, "订单已存在同类标签,不允许重复打标");
                }
        );

    }

    /**
     * termTag打标
     *
     * @param termTagMap       term_tag
     * @param assetTaggingList 资产打标列表
     * @param assetTaggingBo   资产打标
     */
    private Map<String, TermTagBo> taggingTermTags(Map<String, TermTagBo> termTagMap, List<TermTaggingBo> assetTaggingList, AssetTaggingBo assetTaggingBo) {
        if (MapUtils.isEmpty(termTagMap)) {
            termTagMap = Maps.newHashMap();
        }
        for (TermTaggingBo assetTagging : assetTaggingList) {
            TermTagBo termTagBo = termTagMap.get(assetTagging.getTermId());
            if (Objects.isNull(termTagBo)) {
                termTagBo = termManager.newTermTagBo(assetTaggingBo.getBillNo(), assetTaggingBo.getUid(), assetTagging.getTermId());
            }
            AssetTagReflection.setTagType(termTagBo, assetTagging.getTagKind(), assetTagging.getTagType());
            AssetTagReflection.setTagTime(termTagBo, assetTagging.getTagKind(), assetTagging.getTagTime());
            AssetTagReflection.setTagConTent(termTagBo, assetTagging.getTagKind(), assetTagging.getTagContent());
            termTagMap.put(assetTagging.getTermId(), termTagBo);
        }
        return termTagMap;
    }

    /**
     * loan_tag打标
     *
     * @param context          运行时上下文
     * @param assetTaggingList 资产打标列表
     * @param loanTagBo        loan_tag
     * @param tagKind          标记分组
     * @param tagType          标记类型
     */
    private static void taggingLoanTag(TagContext context, List<TermTaggingBo> assetTaggingList, LoanTagBo loanTagBo, TagKind tagKind, TagType tagType) {
        TermTaggingBo termTaggingBo = assetTaggingList.get(0);
        AssetTagReflection.setTagType(loanTagBo, tagKind, tagType);
        AssetTagReflection.setTagTime(loanTagBo, tagKind, termTaggingBo.getTagTime());
        AssetTagReflection.setTagConTent(loanTagBo, tagKind, termTaggingBo.getTagContent());
        context.setLoanTagBo(loanTagBo);
    }


    /**
     * 标签处理
     *
     * @param context 上下文
     * @return 标签结果
     */
    public TagDTO tagIncome(TagContext context) {
        AssetTaggingBo assetTaggingBo = context.getAssetTaggingBo();
        List<LoanCodeDO> allLoanCodes = context.getLoanCodeDOS();
        Map<String, TermTagBo> termTagBoMap = context.getCurrentTermTagMap();
        Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = context.getLoanCodeConfigMap();
        String uid = assetTaggingBo.getUid();
        String billNo = assetTaggingBo.getBillNo();

        // 加载最新借据、分期数据、标签、变更序列号
        LoanDO loanDO = loanQueryService.findLoan(uid, billNo);
        List<TermDO> termDOS = termQueryService.findTerm(uid, billNo);
        // 加载标签
        LoanTagDO loanTag = loanQueryService.findLoanTag(uid, billNo);
        if (Objects.isNull(loanTag)) {
            loanTag = loanManager.newLoanTagDo(context.getLoanTagBo());
        }
        // 加载分期标签
        List<String> termIds = assetTaggingBo.getTermIds();
        // 更新分期标签
        List<TermTagDO> termTagDos = termQueryService.findTermTagDoByTermIds(uid, termIds);
        Map<String, TermTagDO> termTagDOMap = convertTermTagMaps(termTagDos);
        // 初始化代偿分期
        termTagBoMap.values().forEach(
                termTagBo -> {
                    TermTagDO termTagDO = termTagDOMap.get(termTagBo.getTermId());
                    if (Objects.isNull(termTagDO)) {
                        termTagDO = termManager.newTermTagDo(termTagBo);
                    }
                    termTagDOMap.put(termTagBo.getTermId(), termTagDO);
                }
        );
        // 加载借据序列对象
        final LedgerSeqDO nextLedgerSeq = ledgerManager.getNextLedgerSeq(context.getLoan().getUid(), context.getLoan().getBillNo());

        LoanDO preLoanDO = LoanQueryMapper.INSTANCE.snapshotLoanDO(loanDO);
        List<TermDO> preTermDos = LoanQueryMapper.INSTANCE.snapshotTermDOList(termDOS);
        // 更新DO数据
        LoanWithCode loanWithCode = buildLoanWithCode(loanDO, termDOS, allLoanCodes, loanCodeConfigMap);
        // 根据tc更新业务数据
        loanCodeOperationService.updateLoanByLoanCode(loanWithCode);
        // 根据tagBo更新TagDo
        updateTagDoByTagBo(context.getLoanTagBo(), loanTag);
        termTagBoMap.values().forEach(
                termTagBo -> {
                    updateTagDoByTagBo(termTagBo, termTagDOMap.get(termTagBo.getTermId()));
                }
        );
        // 生成变更流水
        Set<Integer> termNos = allLoanCodes.stream().map(LoanCodeDO::getTermNo).collect(Collectors.toSet());
        final LoanLogDO loanLog = ledgerManager.generateLoanLog(context.getBizSerial(),context.getLoanEvent(),
                preLoanDO, loanDO, nextLedgerSeq, new ArrayList<>(termNos),context.getTagTime().toLocalDate());
        Map<String, TermDO> termDOMap = termDOS.stream().collect(Collectors.toMap(TermDO::getTermId, Function.identity()));
        Map<String, TermDO> preTermDOMap = preTermDos.stream().collect(Collectors.toMap(TermDO::getTermId, Function.identity()));
        List<TermLogDO> termLogDOS = assetTaggingBo.getAssetTaggingList().stream()
                .map(termTaggingBo -> {
                    TermLogSpecFiled termLogSpecFiled = getTermLogSpecFiled(termTaggingBo);
                    return ledgerManager.generateTermLog(loanLog,
                            preTermDOMap.get(termTaggingBo.getTermId()), termDOMap.get(termTaggingBo.getTermId()), termLogSpecFiled, null, null,context.getTagTime());
                })
                .collect(Collectors.toList());

        // 还款入账数据库对象
        return new TagDTO()
                .setBizSerial(context.getBizSerial())
                .setTermList(termDOS)
                .setLoanDO(loanDO)
                .setTermLogList(termLogDOS)
                .setLoanLogDO(loanLog)
                .setLoanTagDO(loanTag)
                .setTermTagDOList(new ArrayList<>(termTagDOMap.values()))
                .setLoanCodeDOS(allLoanCodes)
                .setLedgerSeqDO(nextLedgerSeq);

    }

    /**
     * 获取标签数据
     *
     * @param termTaggingBo 标签数据
     */
    private static TermLogSpecFiled getTermLogSpecFiled(TermTaggingBo termTaggingBo) {
        TermLogSpecFiled termLogSpecFiled = new TermLogSpecFiled();
        termLogSpecFiled.setTagKind(termTaggingBo.getTagKind());
        termLogSpecFiled.setTagType(termTaggingBo.getTagType());
        termLogSpecFiled.setTagTime(termTaggingBo.getTagTime());
        termLogSpecFiled.setTagContent(termTaggingBo.getTagContent());
        return termLogSpecFiled;
    }

    private static LoanWithCode buildLoanWithCode(LoanDO loanDO, List<TermDO> termDOS, List<LoanCodeDO> allLoanCodes, Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap) {
        LoanWithCode loanWithCode = new LoanWithCode();
        loanWithCode.setClsLoan(loanDO);
        loanWithCode.setClsTermList(termDOS);
        loanWithCode.setLoanCodeDOS(allLoanCodes);
        loanWithCode.setLoanCodeConfigMap(loanCodeConfigMap);
        return loanWithCode;
    }


    /**
     * 转换标签数据
     *
     * @param termTagDOs 标签数据
     */
    private Map<String, TermTagDO> convertTermTagMaps(List<TermTagDO> termTagDOs) {
        if (CollectionUtils.isEmpty(termTagDOs)) {
            return Maps.newHashMap();
        } else {
            return termTagDOs.stream()
                    .collect(Collectors.toMap(TermTagDO::getTermId, Function.identity()));
        }
    }

    /**
     * 更新标签数据
     *
     * @param termTagBo termTagBo
     * @param termTagDO termTagDO
     */
    private static void updateTermTagByTermTagBo(TermTagBo termTagBo, TermTagDO termTagDO) {
        Arrays.stream(TagKind.values()).forEach(kind -> {
            TagType tagType = AssetTagReflection.getTagType(termTagBo, kind);
            if (tagType != null) {
                AssetTagReflection.setTagType(termTagDO, kind, tagType);
            }
        });
    }

    /**
     * 更新标签数据
     *
     * @param tagBo     termTagBo
     * @param termTagDO termTagDO
     */
    private static void updateTagDoByTagBo(Object tagBo, Object tagDO) {
        Arrays.stream(TagKind.values()).forEach(kind -> {
            TagType tagType = AssetTagReflection.getTagType(tagBo, kind);
            if (tagType != null) {
                AssetTagReflection.setTagType(tagDO, kind, tagType);
            }
            Date tagTime = AssetTagReflection.getTagTime(tagBo, kind);
            if (tagTime != null) {
                AssetTagReflection.setTagTime(tagDO, kind, tagTime);
            }
            String tagContent = AssetTagReflection.getTagConTent(tagBo, kind);
            if (tagContent != null) {
                AssetTagReflection.setTagConTent(tagDO, kind, tagContent);
            }
        });
    }


    public abstract TagKind getTagKind();
}
