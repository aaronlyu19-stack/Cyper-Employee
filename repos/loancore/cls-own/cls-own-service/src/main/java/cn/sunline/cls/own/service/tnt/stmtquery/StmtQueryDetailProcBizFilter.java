package cn.sunline.cls.own.service.tnt.stmtquery;

import cn.sunline.cls.base.facility.util.MapUtil;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.context.stmt.ClsStmtDetailContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryResp;
import cn.sunline.cls.own.service.api.tnt.proto.stmt.StmtList;
import cn.sunline.cls.own.service.api.tnt.proto.stmt.TermList;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 账单查询业务逻辑
 *
 * @author gaomeiling
 */
@Service
public class StmtQueryDetailProcBizFilter extends AbstractProcessFilter<ClsStmtDetailContext<StmtDetailQueryReq, StmtDetailQueryResp>> {

    @Override
    public ExecuteStatus process(ClsStmtDetailContext<StmtDetailQueryReq, StmtDetailQueryResp> context) {
        final StmtDetailQueryResp resp = context.getRespInfo();
        // 获取上下文对象
        final List<ClsStmt> clsStmtList = context.getClsStmtList();
        final Map<String, List<ClsTerm>> termMap = context.getTermMap();
        final Map<String, ClsLoan> loanMap = context.getLoanMap();
        final Map<String, List<ClsTermTag>> termTagGroup = context.getTermTagMap();
        final Map<String, ClsTermExt> termExtMap = context.getTermExtMap();
        final Map<String, String> loanCoupTypeMap = this.parseLoanCoupTypeMap(loanMap);
        // 账期集合映射
        List<StmtList> stmtList = clsStmtList.stream()
                .map(clsStmt -> this.convertStmt(clsStmt, termMap, termTagGroup, termExtMap, loanCoupTypeMap, loanMap))
                .collect(Collectors.toList());
        resp.setStmtList(stmtList);
        context.setRespInfo(resp);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 账单映射
     *
     * @param clsStmt         账单
     * @param termMap         分期集合
     * @param termTagGroup    分期标签集合
     * @param termExtMap      分期扩展集合
     * @param loanCoupTypeMap 订单券集合
     * @param loanMap         订单集合
     * @return
     */
    private StmtList convertStmt(ClsStmt clsStmt, Map<String, List<ClsTerm>> termMap, Map<String, List<ClsTermTag>> termTagGroup, Map<String, ClsTermExt> termExtMap, Map<String, String> loanCoupTypeMap, Map<String, ClsLoan> loanMap) {
        StmtList stmt = new StmtList();
        stmt.setLoanAcctNo(clsStmt.getLoanAcctNo());
        stmt.setStmtNo(clsStmt.getStmtNo());
        stmt.setStmtDate(clsStmt.getStmtDate());
        stmt.setPmtDueDate(clsStmt.getPmtDueDate());
        stmt.setStmtStatus(clsStmt.getStmtStatus());
        stmt.setRepayStatus(clsStmt.getRepayStatus());
        final Optional<List<ClsTerm>> optionalClsTerms = MapUtil.getOptional(clsStmt.getLoanAcctNo() + clsStmt.getStmtNo(), termMap);
        final List<ClsTerm> clsTerms = optionalClsTerms.orElse(Lists.newArrayList());
        for (ClsTerm clsTerm : clsTerms) {
            if (TermStatus.R.equals(clsTerm.getTermStatus())) {
                continue;
            }
            final boolean termSold = this.checkTermSold(clsTerm.getTermId(), termTagGroup);
            if (termSold) {
                continue;
            }
            // 累加账单金额
            this.addStmtAmt(stmt, clsTerm, termExtMap);
        }
        // 账单下分期
        List<TermList> termList = clsTerms.stream().map(clsTerm -> this.convertTerm(clsTerm, loanCoupTypeMap, termTagGroup, loanMap, termExtMap)).collect(Collectors.toList());
        stmt.setTermList(termList);
        // 账单总金额
        stmt.setStmtSchdAmt(MathUtil.add(stmt.getStmtSchdPrin(), stmt.getStmtSchdInt(), stmt.getStmtSchdGuaranteeFee(), stmt.getStmtSchdPen(), stmt.getStmtSchdLateFee(), stmt.getStmtSchdPreFee(), stmt.getStmtSchdComp()));
        stmt.setStmtPaidAmt(MathUtil.add(stmt.getStmtPaidPrin(), stmt.getStmtPaidInt(), stmt.getStmtPaidGuaranteeFee(), stmt.getStmtPaidPen(), stmt.getStmtPaidLateFee(), stmt.getStmtPaidPreFee(), stmt.getStmtPaidComp()));
        stmt.setStmtLeftAmt(MathUtil.add(stmt.getStmtLeftPrin(), stmt.getStmtLeftInt(), stmt.getStmtLeftGuaranteeFee(), stmt.getStmtLeftPen(), stmt.getStmtLeftLateFee(), stmt.getStmtLeftPreFee(), stmt.getStmtLeftComp()));
        stmt.setStmtLeftRebate(MathUtil.subtract(stmt.getStmtRebate(), stmt.getStmtRebated()));
        // 逾期天数
        final Integer overdueDays = termList.stream().filter(term -> term.getOverdueDays() != null)
                .max(Comparator.comparing(TermList::getOverdueDays)).map(TermList::getOverdueDays).orElse(0);
        stmt.setOverdueDays(overdueDays);
        // 支付中
        stmt.setThirdPaying(termList.stream().anyMatch(TermList::getThirdPaying));
        // 兼容出让等其他场景导致账单实际没有剩余待还但状态未结清
        if (RepayStatus.U.name().equals(stmt.getRepayStatus()) && stmt.getStmtLeftAmt().compareTo(BigDecimal.ZERO) <= 0) {
            stmt.setRepayStatus(RepayStatus.S.name());
        }
        return stmt;
    }

    /**
     * 累加账单金额
     *
     * @param stmt       账单
     * @param clsTerm    分期
     * @param termExtMap 分期扩展
     */
    private void addStmtAmt(StmtList stmt, ClsTerm clsTerm, Map<String, ClsTermExt> termExtMap) {
        // 本金
        stmt.setStmtSchdPrin(MathUtil.add(stmt.getStmtSchdPrin(), clsTerm.getSchdTotalPrin()));
        stmt.setStmtPaidPrin(MathUtil.add(stmt.getStmtPaidPrin(), clsTerm.getPaidPrin()));
        stmt.setStmtLeftPrin(MathUtil.add(stmt.getStmtLeftPrin(), clsTerm.getUnpaidPrin()));
        // 利息
        stmt.setStmtSchdInt(MathUtil.add(stmt.getStmtSchdInt(), clsTerm.getSchdTotalInt()));
        stmt.setStmtPaidInt(MathUtil.add(stmt.getStmtPaidInt(), clsTerm.getPaidInt()));
        stmt.setStmtLeftInt(MathUtil.add(stmt.getStmtLeftInt(), clsTerm.getUnpaidInt()));
        // 担保费
        stmt.setStmtSchdGuaranteeFee(MathUtil.add(stmt.getStmtSchdGuaranteeFee(), clsTerm.getSchdTotalGuarFee()));
        stmt.setStmtPaidGuaranteeFee(MathUtil.add(stmt.getStmtPaidGuaranteeFee(), clsTerm.getPaidGuaranteeFee()));
        stmt.setStmtLeftGuaranteeFee(MathUtil.add(stmt.getStmtLeftGuaranteeFee(), clsTerm.getUnpaidGuarFee()));
        // 滞纳金
        stmt.setStmtSchdLateFee(MathUtil.add(stmt.getStmtSchdLateFee(), clsTerm.getSchdTotalLateFee()));
        stmt.setStmtPaidLateFee(MathUtil.add(stmt.getStmtPaidLateFee(), clsTerm.getPaidLateFee()));
        stmt.setStmtLeftLateFee(MathUtil.add(stmt.getStmtLeftLateFee(), clsTerm.getUnpaidLateFee()));
        // 罚息
        stmt.setStmtSchdPen(MathUtil.add(stmt.getStmtSchdPen(), clsTerm.getSchdTotalPen()));
        stmt.setStmtPaidPen(MathUtil.add(stmt.getStmtPaidPen(), clsTerm.getPaidPen()));
        stmt.setStmtLeftPen(MathUtil.add(stmt.getStmtLeftPen(), clsTerm.getUnpaidPen()));
        // 提前结清手续费
        stmt.setStmtSchdPreFee(MathUtil.add(stmt.getStmtSchdPreFee(), clsTerm.getSchdTotalPreFee()));
        stmt.setStmtPaidPreFee(MathUtil.add(stmt.getStmtPaidPreFee(), clsTerm.getPaidPreFee()));
        stmt.setStmtLeftPreFee(MathUtil.add(stmt.getStmtLeftPreFee(), clsTerm.getUnpaidPreFee()));
        // 复利
        stmt.setStmtSchdComp(MathUtil.add(stmt.getStmtSchdComp(), clsTerm.getSchdTotalComp()));
        stmt.setStmtPaidComp(MathUtil.add(stmt.getStmtPaidComp(), clsTerm.getPaidComp()));
        stmt.setStmtLeftComp(MathUtil.add(stmt.getStmtLeftComp(), clsTerm.getUnpaidComp()));
        // 退货
        stmt.setStmtReturn(MathUtil.add(stmt.getStmtReturn(), clsTerm.getRefundPrin(), clsTerm.getRefundInt(), clsTerm.getRefundGuarFee()));
        // 优惠金额
        stmt.setStmtCoup(MathUtil.add(stmt.getStmtCoup(), clsTerm.getCoupAmt()));
        // 应返现金额
        ClsTermExt clsTermExt = termExtMap.get(clsTerm.getTermId());
        if (clsTermExt != null) {
            stmt.setStmtRebate(MathUtil.bigDecimalValue(MathUtil.add(MathUtil.intValue(stmt.getStmtRebate()), clsTermExt.getSchdTotalRebateAmt())));
            stmt.setStmtRebated(MathUtil.bigDecimalValue(MathUtil.add(MathUtil.intValue(stmt.getStmtRebated()), clsTermExt.getRebatedAmt())));
        }
    }

    /**
     * 分期映射
     *
     * @param clsTerm         分期
     * @param loanCoupTypeMap 订单券
     * @param termTagGroup    分期标签
     * @param loanMap         订单
     * @param termExtMap      分期扩展参数
     * @return
     */
    private TermList convertTerm(ClsTerm clsTerm, Map<String, String> loanCoupTypeMap, Map<String, List<ClsTermTag>> termTagGroup, Map<String, ClsLoan> loanMap, Map<String, ClsTermExt> termExtMap) {
        TermList terms = new TermList();
        terms.setBillNo(clsTerm.getBillNo());
        terms.setTermId(clsTerm.getTermId());
        terms.setTermNo(clsTerm.getTermNo());
        terms.setLoanTerm(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getLoanTerm).orElse(null));
        terms.setBusinessType(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getBusinessType).orElse(null));
        terms.setProductCd(MapUtil.getOptional(clsTerm.getBillNo(), loanMap).map(ClsLoan::getProductCd).orElse(null));
        terms.setCoupType(loanCoupTypeMap.get(clsTerm.getBillNo()));
        terms.setTagType(this.getTermTag(clsTerm.getTermId(), termTagGroup));
        terms.setTermStatus(clsTerm.getTermStatus().toString());
        terms.setOverdueDays(clsTerm.getOverdueDays());
        terms.setThirdPaying(Indicator.Y.name().equals(clsTerm.getPayFlag()));
        terms.setPaidOutTime(clsTerm.getPaidOutTime());
        // 总金额
        terms.setTermSchdAmt(clsTerm.getSchdTotalAmt());
        terms.setTermPaidAmt(clsTerm.getPaidAmt());
        terms.setTermLeftAmt(clsTerm.getUnpaidAmt());
        // 本金
        terms.setTermSchdPrin(clsTerm.getSchdTotalPrin());
        terms.setTermPaidPrin(clsTerm.getPaidPrin());
        terms.setTermLeftPrin(clsTerm.getUnpaidPrin());
        // 利息
        terms.setTermSchdInt(clsTerm.getSchdInt());
        terms.setTermPaidInt(clsTerm.getPaidInt());
        terms.setTermLeftInt(clsTerm.getUnpaidInt());
        // 担保费
        terms.setTermSchdGuaranteeFee(clsTerm.getSchdGuaranteeFee());
        terms.setTermPaidGuaranteeFee(clsTerm.getPaidGuaranteeFee());
        terms.setTermLeftGuaranteeFee(clsTerm.getUnpaidGuarFee());
        // 提前结清手续费
        terms.setTermSchdPreFee(clsTerm.getSchdTotalPreFee());
        terms.setTermPaidPreFee(clsTerm.getPaidPreFee());
        terms.setTermLeftPreFee(clsTerm.getUnpaidPreFee());
        // 罚息
        terms.setTermSchdPen(clsTerm.getSchdTotalPen());
        terms.setTermPaidPen(clsTerm.getPaidPen());
        terms.setTermLeftPen(clsTerm.getUnpaidPen());
        // 滞纳金
        terms.setTermSchdLateFee(clsTerm.getSchdTotalLateFee());
        terms.setTermPaidLateFee(clsTerm.getPaidLateFee());
        terms.setTermLeftLateFee(clsTerm.getUnpaidLateFee());
        // 复利
        terms.setTermSchdComp(clsTerm.getSchdTotalComp());
        terms.setTermPaidComp(clsTerm.getPaidComp());
        terms.setTermLeftComp(clsTerm.getUnpaidComp());
        // 退货
        terms.setTermReturn(MathUtil.add(clsTerm.getRefundPrin(), clsTerm.getRefundInt(), clsTerm.getRefundGuarFee()));
        // 优惠减免
        terms.setTermCoup(clsTerm.getCoupAmt());
        // 优惠返现
        ClsTermExt clsTermExt = termExtMap.get(clsTerm.getTermId());
        if (clsTermExt != null) {
            terms.setTermRebate(MathUtil.bigDecimalValue(clsTermExt.getSchdTotalRebateAmt()));
            terms.setTermRebated(MathUtil.bigDecimalValue(clsTermExt.getRebatedAmt()));
            terms.setTermLeftRebate(MathUtil.subtract(terms.getTermRebate(), terms.getTermRebated()));
        }
        return terms;
    }


    /**
     * 解析订单的券类型
     *
     * @param loanMap
     * @return
     */
    private Map<String, String> parseLoanCoupTypeMap(Map<String, ClsLoan> loanMap) {
        Map<String, String> loanCoupTypeMap = Maps.newHashMap();
        if (loanMap != null && !loanMap.isEmpty()) {
            for (Map.Entry<String, ClsLoan> entry : loanMap.entrySet()) {
                String coupInfo = entry.getValue().getCoupInfo();
                if (StringUtils.isNotBlank(coupInfo)) {
                    Coupon coupon = JSONObject.parseObject(coupInfo, Coupon.class);
                    if (coupon != null && coupon.getCouponTypeEnum() != null) {
                        loanCoupTypeMap.put(entry.getKey(), coupon.getCouponTypeEnum().name());
                    }
                }
            }
        }
        return loanCoupTypeMap;
    }

    /**
     * 获取分期标签
     *
     * @param termId
     * @param termTagGroup
     * @return
     */
    private String getTermTag(String termId, Map<String, List<ClsTermTag>> termTagGroup) {
        if (!CollectionUtils.isEmpty(termTagGroup) && termTagGroup.containsKey(termId)) {
            final List<ClsTermTag> clsTermTags = termTagGroup.get(termId);
            return clsTermTags.stream()
                    .map(clsTermTag -> StringUtils.defaultIfBlank(clsTermTag.getHandleTagType(), clsTermTag.getProcessTagType()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    /**
     * 判断分期是否打了出让标和预出让标
     *
     * @param termId
     * @param termTagGroup
     * @return
     */
    private boolean checkTermSold(String termId, Map<String, List<ClsTermTag>> termTagGroup) {
        if (!CollectionUtils.isEmpty(termTagGroup) && termTagGroup.containsKey(termId)) {
            final List<ClsTermTag> clsTermTags = termTagGroup.get(termId);
            return clsTermTags.stream()
                    .anyMatch(clsTermTag -> TagType.PRE_SOLD.name().equals(clsTermTag.getProcessTagType()) || TagType.SOLD.name().equals(clsTermTag.getHandleTagType()));
        }
        return false;
    }

}
