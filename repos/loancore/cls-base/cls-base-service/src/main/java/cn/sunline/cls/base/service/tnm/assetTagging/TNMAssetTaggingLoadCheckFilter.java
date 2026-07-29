package cn.sunline.cls.base.service.tnm.assetTagging;

import java.util.List;
import java.util.Optional;

import cn.hutool.json.JSONUtil;
import cn.sunline.cls.base.facility.arch.ClsTermArchContext;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.service.context.tag.ClsAssetTagContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TagKind;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.proto.tnt.AssetTagging;
import cn.sunline.common.exception.ProcessException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingResp;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 资产打标校验
 *
 * @author gaomeiling
 */
public class TNMAssetTaggingLoadCheckFilter extends AbstractProcessFilter<ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp>> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    @Autowired
    private TermManager termManager;
    @Autowired
    private ClsTermArchContext clsTermArchContext;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private NegotiateInquirer negotiateInquirer;

    @Override
    public ExecuteStatus process(ClsAssetTagContext<TNMAssetTaggingReq, TNMAssetTaggingResp> context) {
        TNMAssetTaggingReq req = context.getReqInfo();
        TNMAssetTaggingResp resp = context.getRespInfo();

        try {
            // 加载订单数据
            ClsLoan clsLoan = loanInquirer.findLoanByBillNo(req.getBillNo());
            clsTermArchContext.checkLoanArch(clsLoan);
            List<ClsTerm> termList = termManager.findAllTerms(req.getBillNo());
            if (null == clsLoan || CollectionUtils.isEmpty(termList)) {
                RespCode.E_001.exception("订单入参不正确：" + req.getBillNo());
            }
            context.setClsLoan(clsLoan);
            context.setClsTermList(termList);

            // 校验订单数据
            checkLoanInfo(clsLoan, termList, req.getAssetTaggingList());
        } catch (ProcessException e) {
            logger.error(String.format("批次号%s-打标失败,%s", req.getBatchNo(), e.getMessage()), e);
            resp.setRespCode(e.getErrorCode());
            resp.setRespDesc(e.getMessage());
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 校验订单数据
     * <p>
     * 1.校验订单状态是否终止
     * 2.校验订单打标顺序
     * 3.订单在途校验
     * 4.部分标签与其他标互斥
     *
     * @param loan
     * @param assetTaggingList
     */
    private void checkLoanInfo(ClsLoan loan, List<ClsTerm> clsTermList, List<AssetTagging> assetTaggingList) {
        Optional<String> tagTypeOptional = assetTaggingList.stream().findFirst().map(AssetTagging::getTagType);
        tagTypeOptional.ifPresent(type -> {
            TagType tagType = TagType.valueOf(type);
            final TagKind tagKind = tagType.getTagKind();
            // 校验订单状态
            if (tagType.isStatusTag()
                    && loan.getLoanStatus() != null && loan.getLoanStatus().isEnd()) {
                RespCode.E_003.exception("订单：" + loan.getBillNo() + "已终止");
            }
            // 校验打标顺序
            final List<TagType> afterAt = tagType.getAfterAt();
            if (CollectionUtils.isNotEmpty(afterAt)) {
                ClsLoanTag clsLoanTag = loanInquirer.findClsLoanTag(loan.getBillNo(), afterAt);
                if (clsLoanTag == null) {
                    RespCode.E_003.exception("订单：" + loan.getBillNo() + "打标顺序错误");
                }
            }
            // 是否已存在互斥标
            final List<ClsLoanTag> clsLoanTag = loanInquirer.findClsLoanTag(loan.getBillNo());
            if (!tagType.isRevoke()) {
                final boolean existExclusive = clsLoanTag.stream().anyMatch(tag -> {
                    if (TagKind.P.equals(tagKind) && StringUtils.isNotBlank(tag.getProcessTagType()) && TagType.valueOf(tag.getProcessTagType()).isExclusive()) {
                        return true;
                    }
                    if (TagKind.H.equals(tagKind) && StringUtils.isNotBlank(tag.getHandleTagType()) && TagType.valueOf(tag.getHandleTagType()).isExclusive()) {
                        return true;
                    }
                    return false;
                });
                if (existExclusive) {
                    RespCode.E_003.exception("订单：" + loan.getBillNo() + "标签类型已存在,不能重复打标");
                }
            }
            // 是否同类型互斥标
            final boolean exclusive = tagType.isExclusive();
            if (exclusive) {
                final boolean existTagKind = clsLoanTag.stream()
                        .filter(tag -> StringUtils.isBlank(tag.getProcessTagType()) || !TagType.valueOf(tag.getProcessTagType()).isRevoke())
                        .filter(tag -> StringUtils.isBlank(tag.getHandleTagType()) || !TagType.valueOf(tag.getHandleTagType()).isRevoke())
                        .anyMatch(tag -> {
                            if (TagKind.P.equals(tagKind)) {
                                return StringUtils.isNotBlank(tag.getProcessTagType());
                            }
                            if (TagKind.H.equals(tagKind)) {
                                return StringUtils.isNotBlank(tag.getHandleTagType());
                            }
                            return false;
                        });
                if (existTagKind) {
                    RespCode.E_003.exception("订单：" + loan.getBillNo() + "标签类型已存在,不能重复打标");
                }
            }
        });
        // 在途校验
        List<String> stringList = orderManager.journeyOrder(Lists.newArrayList(loan.getBillNo()));
        if (CollectionUtils.isNotEmpty(stringList)) {
            RespCode.E_003.exception(String.format("存在在途订单:%s", JSON.toJSONString(stringList)));
        }
        // 校验tagContent格式
        final boolean tagContentError = assetTaggingList.stream()
                .anyMatch(assetTagging -> !JSONUtil.isJson(assetTagging.getTagContent()) && !JSONUtil.isJsonArray(assetTagging.getTagContent()));
        if (tagContentError) {
            RespCode.E_003.exception("tagContent不是json");
        }
        // 增加协商还款校验
        final boolean anyMatch = assetTaggingList.stream().map(AssetTagging::getTagType).anyMatch(tagType -> TagType.PRE_SOLD.toString().equals(tagType) || TagType.LITIGATION.toString().equals(tagType));
        if (anyMatch) {
            negotiateInquirer.checkOrderNegotiateFlow(loan.getBillNo());
        }
    }
}