package cn.sunline.cls.base.service.tnm.assetTagging;

import cn.hutool.core.date.DateUtil;
import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.message.LoanCutMsgManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.query.StmtInquirer;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingResp;
import cn.sunline.cls.base.service.context.tag.ClsAssetTagContext;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermDealType;
import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 资产打标逻辑实现
 *
 * @author gaomeiling
 */
public class TNMAssetTaggingProcBizFilter extends AbstractProcessFilter<ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp>> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private TermManager termManager;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private RClsLoanTag rClsLoanTag;
    @Autowired
    private StmtInquirer stmtInquirer;
    @Autowired
    private StmtManager stmtManager;
    @Autowired
    private LoanCutMsgManager loanCutMsgManager;
    @Autowired
    private JointLoanService jointLoanService;


    @Override
    public ExecuteStatus process(ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp> context) {
        TNMAssetTaggingReq req = context.getReqInfo();
        TNMAssetTaggingResp rep = context.getRespInfo();
        List<AssetTagging> assetTaggingList = req.getAssetTaggingList();

        ClsLoan loan = context.getClsLoan();
		String uid = loan.getUid();
		List<ClsTerm> clsTermList = context.getClsTermList();

        ClsLoan preLoan = new ClsLoan();
        preLoan.fillValueFromBO(loan.toBO());
        //打标批次号
        String loanAdjustId = req.getBatchNo();
        // 先生成流水号
        String logUnionId = UUID.randomUUID().toString();
        List<Integer> termNos = Lists.newArrayList();

        ClsLoanTag clsLoanTag = getClsLoanTag(req);
        ClsLoanTag preClsLoanTag = new ClsLoanTag();
        preClsLoanTag.fillValueFromBO(clsLoanTag.toBO());
        context.setPreClsLoanTag(preClsLoanTag);

        List<ClsTerm> revokePenTerms = Lists.newArrayList();
        for (AssetTagging assetTagging : assetTaggingList) {
            // 打标时间设置成当前时间
            assetTagging.setTagTime(DateUtil.date());
            TagType tagType = TagType.valueOf(assetTagging.getTagType());
            ClsTerm term = clsTermList.stream().filter(clsTerm -> clsTerm.getBillNo().equals(req.getBillNo()) && clsTerm.getTermId().equals(assetTagging.getTermId())).findFirst().orElse(null);
            // 校验分期
            if (!checkTermInfo(req.getBillNo(), assetTagging.getTermId(), tagType, term)) {
                continue;
            }

            // 保存打标信息
            ClsTermTag clsTermTag = getClsTermTag(req, assetTagging);
            saveTag(uid, assetTagging.getTagKind(), clsLoanTag, clsTermTag, assetTagging);
            // 处理标签
            ClsTerm preTerm = new ClsTerm();
            preTerm.fillValueFromBO(term.toBO());
            handlerTag(tagType, loan, term, revokePenTerms);
            TermLogSpecFiled filed = new TermLogSpecFiled();
            filed.setTagType(assetTagging.getTagType());
            filed.setTagTime(assetTagging.getTagTime());
            filed.setTagContent(assetTagging.getTagContent());
            filed.setBatchNo(loanAdjustId);
            standingBookCom.generateTermLog(preTerm, term, AdjustType.TAG, loanAdjustId, filed, logUnionId);
            termNos.add(term.getTermNo());

        }
        LoanLogSpecFiled filed1 = new LoanLogSpecFiled();
        filed1.setBatchNo(loanAdjustId);
        standingBookCom.generateLoanLog(preLoan, loan, null, AdjustType.TAG, loanAdjustId, filed1, logUnionId, null,termNos);
        // 联合贷拆分子借据
        jointLoanService.generateJointLoanSubLoan(logUnionId, loan);

        TagType loanTagType = assetTaggingList.stream().findFirst().map(AssetTagging::getTagType).map(TagType::valueOf).get();
        // 更新账单状态
        this.updateClsStmtRepayStatus(uid, clsTermList, loanTagType);

        // ~ 发送出让消息
        loanCutMsgManager.sendLoanChangeMsgSold(uid, loanAdjustId, assetTaggingList,loan);

        context.setTagType(loanTagType);
        context.setRevokePenTerms(revokePenTerms);
        rep.setBillNo(req.getBillNo());
        rep.setRespCode(RespCode.S_000.name());
        rep.setRespDesc("更新成功");
        context.setRespInfo(rep);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 获取当前订单的标签表
     *
     * @param req
     * @return
     */
    private ClsLoanTag getClsLoanTag(TNMAssetTaggingReq req) {
        return Optional.ofNullable(termManager.findClsLoanTagByBillNo(req.getBillNo()))
                .orElseGet(() -> {
                    ClsLoanTag clsLoanTag = new ClsLoanTag();
                    clsLoanTag.setBillNo(req.getBillNo());
                    return clsLoanTag;
                });
    }

    /**
     * 获取当前分期的标签表
     *
     * @param req
     * @param assetTagging
     * @return
     */
    private ClsTermTag getClsTermTag(TNMAssetTaggingReq req, AssetTagging assetTagging) {
        return Optional.ofNullable(termManager.findClsTermTagByBillNoAndTermId(req.getBillNo(), assetTagging.getTermId()))
                .orElseGet(() -> {
                    ClsTermTag clsTermTag = new ClsTermTag();
                    clsTermTag.setBillNo(req.getBillNo());
                    clsTermTag.setTermId(assetTagging.getTermId());
                    return clsTermTag;
                });
    }

    /**
     * 保存打标信息
     *
	 * @param uid
	 * @param tagKind
	 * @param clsLoanTag
	 * @param clsTermTag
	 * @param assetTagging
	 */
    private void saveTag(String uid, TagKind tagKind, ClsLoanTag clsLoanTag, ClsTermTag clsTermTag, AssetTagging assetTagging) {
        if (tagKind.equals(TagKind.P)) {
            // 打标类型
            clsTermTag.setProcessTagType(assetTagging.getTagType());
            clsLoanTag.setProcessTagType(assetTagging.getTagType());
            // 打标时间
            clsTermTag.setProcessTagTime(assetTagging.getTagTime());
            clsLoanTag.setProcessTagTime(assetTagging.getTagTime());
            // 标签内容
            clsTermTag.setProcessTagContent(assetTagging.getTagContent());
            clsLoanTag.setProcessTagContent(assetTagging.getTagContent());
        }
        if (tagKind.equals(TagKind.H)) {
            // 打标类型
            clsTermTag.setHandleTagType(assetTagging.getTagType());
            // 打标时间
            clsTermTag.setHandleTagTime(assetTagging.getTagTime());
            // 标签内容
            clsTermTag.setHandleTagContent(assetTagging.getTagContent());
            // 打标类型
            clsLoanTag.setHandleTagType(assetTagging.getTagType());
            // 打标时间
            clsLoanTag.setHandleTagTime(assetTagging.getTagTime());
            // 标签内容
            clsLoanTag.setHandleTagContent(assetTagging.getTagContent());
        }
		clsLoanTag.setUid(uid);
		clsTermTag.setUid(uid);
        rClsLoanTag.save(clsLoanTag);
        termManager.updateAssetTaggingTerm(clsTermTag);
    }

    /**
     * 账单制订单打出让\预出让\预出让撤销时要重算账单状态
     * @param uid
     * @param clsTermList
     * @param tagType
     */
    private void updateClsStmtRepayStatus(String uid, List<ClsTerm> clsTermList, TagType tagType) {
        if (TagType.PRE_SOLD.equals(tagType)
                || TagType.SOLD.equals(tagType)
                || TagType.PRE_SOLD_REVERT.equals(tagType)) {
            if (CollectionUtils.isNotEmpty(clsTermList)) {
                // 账单号
                final List<String> stmtNos = clsTermList.stream()
                        .map(ClsTerm::getStmtNo)
                        .filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
                final List<ClsStmt> clsStmtList = stmtInquirer.findClsStmtByUidAndStmNo(uid, stmtNos);
                // 更新账单状态
                stmtManager.updateClsStmtRepayStatus(uid, clsStmtList);
            }
        }
    }

    /**
     * 处理标签
     *
     * @param tagType
     * @param clsLoan
     * @param clsTerm
     * @param revokePenTerms
     */
    private void handlerTag(TagType tagType, ClsLoan clsLoan, ClsTerm clsTerm, List<ClsTerm> revokePenTerms) {
        switch (tagType) {
            case PRE_SOLD:
            case LITIGATION:
            case LITIGATION_FINISH:
                clsTerm.setTermDealType(TermDealType.S);
                break;
            case PRE_SOLD_REVERT:
                clsTerm.setTermDealType(null);
                // 罚息补记
                revokePenTerms.add(clsTerm);
                break;
            case LITIGATION_REVERT:
                clsTerm.setTermDealType(null);
                break;
            case SOLD:
                clsTerm.setTermDealType(TermDealType.S);
                // 更新借据状态为已出让
                clsLoan.setLoanStatus(LoanStatus.E);
                break;
            default:
                logger.warn("not support tagType {}", tagType.name());
        }
    }

    /**
     * 校验分期信息
     *
     * @param billNo  订单号
     * @param termId  分期号
     * @param tagType 标签
     * @param term    分期
     * @return
     */
    private boolean checkTermInfo(String billNo, String termId, TagType tagType, ClsTerm term) {
        if (term == null) {
            logger.warn("分期{}不存在,跳过打标", termId);
            return false;
        }
        if (tagType.isStatusTag() && term.getTermStatus() != null && term.getTermStatus().isEnd()) {
            logger.warn("分期{}已终止,跳过打标", term.getTermId());
            return false;
        }
        final List<TagType> afterAt = tagType.getAfterAt();
        if (CollectionUtils.isNotEmpty(afterAt)) {
            ClsTermTag termTag = termManager.findClsTermTag(billNo, term.getTermId(), afterAt);
            if (termTag == null) {
                logger.warn("分期{}打标顺序错误,跳过打标", term.getTermId());
                return false;
            }
        }
        return true;
    }

}
