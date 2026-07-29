package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.facility.migrate.TermLogSpecFiled;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.TagInquirer;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanTag;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.yer.dictionary.enums.AdjustType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资产打标管理类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/13
 */
@Component
public class TagManager {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RClsLoanTag rClsLoanTag;
    @Autowired
    private RClsTermTag rClsTermTag;
    @Autowired
    private TagInquirer tagInquirer;
    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 订单结清时过程标"诉讼中"自动打上处置标"诉讼完成"
     * 并推送台账
     *
     * @param clsLoan
     * @param loanAdjustId
     */
    public void tagLitigationFinishByRepay(ClsLoan clsLoan, String loanAdjustId) {
        if (clsLoan.getLoanStatus().isEnd()) {
            final String billNo = clsLoan.getBillNo();
            final ClsLoanTag clsLoanTag = tagInquirer.queryLoanProcessTag(billNo, TagType.LITIGATION);
            if (clsLoanTag != null && StringUtils.isBlank(clsLoanTag.getHandleTagType())) {
                logger.info("loan {} settle start litigation_finish", billNo);
                Date tagTime = new Date();
                String logUnionId = UUID.randomUUID().toString();
                List<Integer> termNos = Lists.newArrayList();
                final List<ClsTermTag> clsTermTags = tagInquirer.queryTermProcessTag(billNo, TagType.LITIGATION);
                if (CollectionUtils.isNotEmpty(clsTermTags)) {
                    final List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(billNo);
                    final Map<String, ClsTerm> clsTermMap = clsTerms.stream().collect(Collectors.toMap(ClsTerm::getTermId, clsTerm -> clsTerm));
                    for (ClsTermTag clsTermTag : clsTermTags) {
                        clsTermTag.setHandleTagType(TagType.LITIGATION_FINISH.name());
                        clsTermTag.setHandleTagTime(tagTime);
                        JSONObject tagContent = new JSONObject();
                        tagContent.put("desc", "订单结清诉讼完成");
                        clsTermTag.setHandleTagContent(tagContent.toJSONString());
                        rClsTermTag.save(clsTermTag);
                        // 推送分期台账
                        TermLogSpecFiled filed = new TermLogSpecFiled();
                        filed.setTagType(TagType.LITIGATION_FINISH.name());
                        filed.setTagTime(tagTime);
                        filed.setTagContent(tagContent.toJSONString());
                        filed.setBatchNo(loanAdjustId);
                        final ClsTerm clsTerm = clsTermMap.get(clsTermTag.getTermId());
                        standingBookCom.generateTermLog(clsTerm, clsTerm, AdjustType.TAG, loanAdjustId, filed, logUnionId);
                        termNos.add(clsTerm.getTermNo());
                    }
                }
                clsLoanTag.setHandleTagType(TagType.LITIGATION_FINISH.name());
                clsLoanTag.setHandleTagTime(tagTime);
                JSONObject tagContent = new JSONObject();
                tagContent.put("desc", "订单结清诉讼完成");
                clsLoanTag.setHandleTagContent(tagContent.toJSONString());
                rClsLoanTag.save(clsLoanTag);
                // 推送订单台账
                LoanLogSpecFiled filed1 = new LoanLogSpecFiled();
                filed1.setBatchNo(loanAdjustId);
                standingBookCom.generateLoanLog(clsLoan, clsLoan, null, AdjustType.TAG, loanAdjustId, filed1, logUnionId, null, termNos);
                // 联合贷拆分子借据
                jointLoanService.generateJointLoanSubLoan(logUnionId, clsLoan);
            }
        }
    }

    /**
     * 订单结清时过程标"富强公证相关过程标"自动打上处置标"赋强公证已结案"
     * 并推送台账
     *
     * @param clsLoan
     * @param loanAdjustId
     */
    public void tagFpnFinishByRepay(ClsLoan clsLoan, String loanAdjustId) {
        if (clsLoan.getLoanStatus().isEnd()) {
            final String billNo = clsLoan.getBillNo();
            final List<ClsLoanTag> clsLoanTags = tagInquirer.queryLoanProcessTagList(billNo, Lists.newArrayList(TagType.FPN_ADJUST, TagType.FPN_NEGOTIATE, TagType.FPN_NO_URGE));
            final List<ClsLoanTag> processingLoanTags = clsLoanTags.stream().filter(tag -> StringUtils.isBlank(tag.getHandleTagType())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(processingLoanTags)) {
                logger.info("loan {} settle start fpn_finish", billNo);
                final ClsLoanTag clsLoanTag = processingLoanTags.get(0);
                Date tagTime = new Date();
                String logUnionId = UUID.randomUUID().toString();
                List<Integer> termNos = Lists.newArrayList();
                final List<ClsTermTag> clsTermTags = tagInquirer.queryTermProcessTag(billNo, Lists.newArrayList(TagType.FPN_ADJUST, TagType.FPN_NEGOTIATE, TagType.FPN_NO_URGE));
                if (CollectionUtils.isNotEmpty(clsTermTags)) {
                    final List<ClsTerm> clsTerms = loanInquirer.findTermByBillNo(billNo);
                    final Map<String, ClsTerm> clsTermMap = clsTerms.stream().collect(Collectors.toMap(ClsTerm::getTermId, clsTerm -> clsTerm));
                    for (ClsTermTag clsTermTag : clsTermTags) {
                        clsTermTag.setHandleTagType(TagType.FPN_END.name());
                        clsTermTag.setHandleTagTime(tagTime);
                        JSONObject tagContent = new JSONObject();
                        tagContent.put("desc", "订单结清富强公证完成");
                        clsTermTag.setHandleTagContent(tagContent.toJSONString());
                        rClsTermTag.save(clsTermTag);
                        // 推送分期台账
                        TermLogSpecFiled filed = new TermLogSpecFiled();
                        filed.setTagType(TagType.FPN_END.name());
                        filed.setTagTime(tagTime);
                        filed.setTagContent(tagContent.toJSONString());
                        filed.setBatchNo(loanAdjustId);
                        final ClsTerm clsTerm = clsTermMap.get(clsTermTag.getTermId());
                        standingBookCom.generateTermLog(clsTerm, clsTerm, AdjustType.TAG, loanAdjustId, filed, logUnionId);
                        termNos.add(clsTerm.getTermNo());
                    }
                }
                clsLoanTag.setHandleTagType(TagType.FPN_END.name());
                clsLoanTag.setHandleTagTime(tagTime);
                JSONObject tagContent = new JSONObject();
                tagContent.put("desc", "订单结清富强公证完成");
                clsLoanTag.setHandleTagContent(tagContent.toJSONString());
                rClsLoanTag.save(clsLoanTag);
                // 推送订单台账
                LoanLogSpecFiled filed1 = new LoanLogSpecFiled();
                filed1.setBatchNo(loanAdjustId);
                standingBookCom.generateLoanLog(clsLoan, clsLoan, null, AdjustType.TAG, loanAdjustId, filed1, logUnionId, null, termNos);
                // 联合贷拆分子借据
                jointLoanService.generateJointLoanSubLoan(logUnionId, clsLoan);
            }
        }
    }
}
