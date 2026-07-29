package cn.sunline.cls.base.facility.manager;

import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.infrastructure.server.repos.RClsTermExt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.infrastructure.shared.model.QClsTermExt;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.cls.param.enums.LogicModule;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 期供扩展参数管理员
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/5/28
 */
@Component
public class TermExtManager {
    private Logger logger = LoggerFactory.getLogger(getClass());

    private QClsTermExt qClsTermExt = QClsTermExt.clsTermExt;

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private RClsTermExt rClsTermExt;


    /**
     * 构建ClsTermExt
     *
     * @param req         还款计划
     * @return
     */
    public ClsTermExt newClsTermExt(ClsTerm term, ScheduleReq req) {
        ClsTermExt clsTermExt = new ClsTermExt();
        clsTermExt.setUid(term.getUid());
        clsTermExt.setBillNo(term.getBillNo());
        clsTermExt.setTermId(term.getTermId());
        // 设置返现相关金额
        clsTermExt.setSchdTotalRebatePrin(req.getRebatePrin());
        clsTermExt.setSchdTotalRebateInt(req.getRebateInt());
        clsTermExt.setSchdTotalRebateGuarFee(req.getRebateGuaranteeFee());
        clsTermExt.setSchdTotalRebatePreFee(req.getRebatePreFee());
        clsTermExt.setSchdTotalRebateAmcFee(req.getRebateAmcFee());
        clsTermExt.setSchdTotalRebateAmt(MathUtil.add(req.getRebatePrin(), req.getRebateInt(), req.getRebateGuaranteeFee(), req.getRebatePreFee(), req.getRebateAmcFee()));
        clsTermExt.setOriginRebatePrin(req.getRebatePrin());
        clsTermExt.setOriginRebateInt(req.getRebateInt());
        clsTermExt.setOriginRebateGuarFee(req.getRebateGuaranteeFee());
        clsTermExt.setOriginRebatePreFee(req.getRebatePreFee());
        clsTermExt.setOriginRebateAmcFee(req.getRebateAmcFee());
        clsTermExt.setOriginRebateAmt(MathUtil.add(req.getRebatePrin(), req.getRebateInt(), req.getRebateGuaranteeFee(), req.getRebatePreFee(), req.getRebateAmcFee()));
        // 设置双保费相关金额
        clsTermExt.setOrigSchdGuarFeeIn(req.getOrigSchdGuarFeeIn());
        clsTermExt.setOrigSchdGuarFeeOut(req.getOrigSchdGuarFeeOut());
        clsTermExt.setSchdGuaranteeFeeIn(req.getSchdGuaranteeFeeIn());
        clsTermExt.setSchdGuaranteeFeeOut(req.getSchdGuaranteeFeeOut());
        clsTermExt.setSchdTotalGuarFeeIn(req.getSchdTotalGuarFeeIn());
        clsTermExt.setSchdTotalGuarFeeOut(req.getSchdTotalGuarFeeOut());
        clsTermExt.setCoupGuarFeeIn(req.getCoupGuarFeeIn());
        clsTermExt.setCoupGuarFeeOut(req.getCoupGuarFeeOut());
        clsTermExt.setAdjGuarFeeIn(req.getAdjGuarFeeIn());
        clsTermExt.setAdjGuarFeeOut(req.getAdjGuarFeeOut());
        clsTermExt.setPaidGuaranteeFeeIn(req.getPaidGuaranteeFeeIn());
        clsTermExt.setPaidGuaranteeFeeOut(req.getPaidGuaranteeFeeOut());
        clsTermExt.setUnpaidGuarFeeIn(req.getUnpaidGuarFeeIn());
        clsTermExt.setUnpaidGuarFeeOut(req.getUnpaidGuarFeeOut());
        rClsTermExt.save(clsTermExt);
        return clsTermExt;
    }


    /**
     * 还款入账场景调整分期扩展应值
     *
     * @param clsTermExt
     * @param adjustAmountInfoMap
     * @return
     */
    public ClsTermExt handleTermExtAdjust(ClsTermExt clsTermExt, Map<String, AdjustAmountInfoBo> adjustAmountInfoMap) {
        AdjustAmountInfoBo adjustAmountInfo = adjustAmountInfoMap.get(ShuHeBucketConstants.AMOUNT);
        AdjustAmountInfoBo adjustPrincipalInfo = adjustAmountInfoMap.get(ShuHeBucketConstants.PRINCIPAL);
        AdjustAmountInfoBo adjustIntInfo = adjustAmountInfoMap.get(ShuHeBucketConstants.FEE);
        AdjustAmountInfoBo adjustWarrantyFeeInfo = adjustAmountInfoMap.get(ShuHeBucketConstants.WARRANTY_FEE);
        AdjustAmountInfoBo adjustPreFeeInfo = adjustAmountInfoMap.get(ShuHeBucketConstants.EARLY_SETTLE_FEE);
        if (checkRebateChange(adjustPrincipalInfo)) {
            clsTermExt.setSchdTotalRebatePrin(adjustPrincipalInfo.getPostRebateValue());
            clsTermExt.setSchdTotalRebateAmt(adjustAmountInfo.getPostRebateValue());
        }
        if (checkRebateChange(adjustIntInfo)) {
            clsTermExt.setSchdTotalRebateInt(adjustIntInfo.getPostRebateValue());
            clsTermExt.setSchdTotalRebateAmt(adjustAmountInfo.getPostRebateValue());
        }
        if (checkRebateChange(adjustWarrantyFeeInfo)) {
            clsTermExt.setSchdTotalRebateGuarFee(adjustWarrantyFeeInfo.getPostRebateValue());
            clsTermExt.setSchdTotalRebateAmt(adjustAmountInfo.getPostRebateValue());
        }
        if (checkRebateChange(adjustPreFeeInfo)) {
            clsTermExt.setSchdTotalRebatePreFee(adjustPreFeeInfo.getPostRebateValue());
            clsTermExt.setSchdTotalRebateAmt(adjustAmountInfo.getPostRebateValue());

        }
        rClsTermExt.save(clsTermExt);
        return clsTermExt;
    }

    /**
     * 工单调账场景调整分期扩展应值
     *
     * @param termId 分期号
     * @param txnCode 工单调整交易码
     * @param txnAmt 工单调整交易金额
     */
    public void handleTermExtAdjust(String termId, TxnCode txnCode, BigDecimal txnAmt) {
        ClsTermExt termExt = this.findTermExt(termId);
        if (termExt != null && txnAmt != null) {
            BigDecimal adjAmt = txnAmt.abs();
            LogicModule logicModule = txnCode.getLogicModule();
            switch (logicModule) {
                case REBATE_PRIN_D_ADJ:
                    termExt.setSchdTotalRebatePrin(MathUtil.add(termExt.getSchdTotalRebatePrin(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.add(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_INT_D_ADJ:
                    termExt.setSchdTotalRebateInt(MathUtil.add(termExt.getSchdTotalRebateInt(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.add(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_GUARFEE_D_ADJ:
                    termExt.setSchdTotalRebateGuarFee(MathUtil.add(termExt.getSchdTotalRebateGuarFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.add(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_PREFEE_D_ADJ:
                    termExt.setSchdTotalRebatePreFee(MathUtil.add(termExt.getSchdTotalRebatePreFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.add(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_AMC_FEE_D_ADJ:
                    termExt.setSchdTotalRebateAmcFee(MathUtil.add(termExt.getSchdTotalRebateAmcFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.add(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_PRIN_C_ADJ:
                    termExt.setSchdTotalRebatePrin(MathUtil.subtract(termExt.getSchdTotalRebatePrin(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.subtract(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_INT_C_ADJ:
                    termExt.setSchdTotalRebateInt(MathUtil.subtract(termExt.getSchdTotalRebateInt(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.subtract(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_GUARFEE_C_ADJ:
                    termExt.setSchdTotalRebateGuarFee(MathUtil.subtract(termExt.getSchdTotalRebateGuarFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.subtract(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_PREFEE_C_ADJ:
                    termExt.setSchdTotalRebatePreFee(MathUtil.subtract(termExt.getSchdTotalRebatePreFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.subtract(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case REBATE_AMC_FEE_C_ADJ:
                    termExt.setSchdTotalRebateAmcFee(MathUtil.subtract(termExt.getSchdTotalRebateAmcFee(), adjAmt.intValue()));
                    termExt.setSchdTotalRebateAmt(MathUtil.subtract(termExt.getSchdTotalRebateAmt(), adjAmt.intValue()));
                    break;
                case SUB_GUARFEE_IN_D_ADJ:
                    termExt.setSchdTotalGuarFeeIn(MathUtil.add(termExt.getSchdTotalGuarFeeIn(), adjAmt.intValue()));
                    termExt.setSchdGuaranteeFeeIn(MathUtil.add(termExt.getSchdGuaranteeFeeIn(), adjAmt.intValue()));
                    termExt.setUnpaidGuarFeeIn(MathUtil.add(termExt.getUnpaidGuarFeeIn(), adjAmt.intValue()));
                    termExt.setAdjGuarFeeIn(MathUtil.subtract(termExt.getAdjGuarFeeIn(), adjAmt.intValue()));
                    break;
                case SUB_GUARFEE_OUT_D_ADJ:
                    termExt.setSchdTotalGuarFeeOut(MathUtil.add(termExt.getSchdTotalGuarFeeOut(), adjAmt.intValue()));
                    termExt.setSchdGuaranteeFeeOut(MathUtil.add(termExt.getSchdGuaranteeFeeOut(), adjAmt.intValue()));
                    termExt.setUnpaidGuarFeeOut(MathUtil.add(termExt.getUnpaidGuarFeeOut(), adjAmt.intValue()));
                    termExt.setAdjGuarFeeOut(MathUtil.subtract(termExt.getAdjGuarFeeOut(), adjAmt.intValue()));
                    break;
                case SUB_GUARFEE_IN_C_ADJ:
                    if (termExt.getUnpaidGuarFeeIn().compareTo(adjAmt.intValue()) < 0) {
                        throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "贷调金额不能大于余额成分金额");
                    }
                    termExt.setSchdTotalGuarFeeIn(MathUtil.subtract(termExt.getSchdTotalGuarFeeIn(), adjAmt.intValue()));
                    termExt.setSchdGuaranteeFeeIn(MathUtil.subtract(termExt.getSchdGuaranteeFeeIn(), adjAmt.intValue()));
                    termExt.setUnpaidGuarFeeIn(MathUtil.subtract(termExt.getUnpaidGuarFeeIn(), adjAmt.intValue()));
                    termExt.setAdjGuarFeeIn(MathUtil.add(termExt.getAdjGuarFeeIn(), adjAmt.intValue()));
                    break;
                case SUB_GUARFEE_OUT_C_ADJ:
                    if (termExt.getUnpaidGuarFeeOut().compareTo(adjAmt.intValue()) < 0) {
                        throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "贷调金额不能大于余额成分金额");
                    }
                    termExt.setSchdTotalGuarFeeOut(MathUtil.subtract(termExt.getSchdTotalGuarFeeOut(), adjAmt.intValue()));
                    termExt.setSchdGuaranteeFeeOut(MathUtil.subtract(termExt.getSchdGuaranteeFeeOut(), adjAmt.intValue()));
                    termExt.setUnpaidGuarFeeOut(MathUtil.subtract(termExt.getUnpaidGuarFeeOut(), adjAmt.intValue()));
                    termExt.setAdjGuarFeeOut(MathUtil.add(termExt.getAdjGuarFeeOut(), adjAmt.intValue()));
                    break;
                default:
                    throw new ProcessException(String.format("logicModule %s termExtAdj: error %s", logicModule.name(), RespCode.E_001.name()));

            }
            rClsTermExt.save(termExt);
        }
    }

    /**
     * 退款场景调整分期扩展已返金额
     *
     * @param termId
     * @param refundAmt
     */
    public void handleTermExtRefund(String termId, Integer refundAmt) {
        ClsTermExt termExt = this.findTermExt(termId);
        if (termExt != null && refundAmt != null) {
            Integer leftRebateAmt = Optional.ofNullable(termExt.getSchdTotalRebateAmt()).orElse(0) - Optional.ofNullable(termExt.getRebatedAmt()).orElse(0);
            if (!leftRebateAmt.equals(refundAmt)) {
                RespCode.E_999.exception("返现金额校验异常");
            }
            termExt.setRebatedAmt(termExt.getSchdTotalRebateAmt());
            termExt.setRebatedPrin(termExt.getSchdTotalRebatePrin());
            termExt.setRebatedInt(termExt.getSchdTotalRebateInt());
            termExt.setRebatedGuarFee(termExt.getSchdTotalRebateGuarFee());
            termExt.setRebatedPreFee(termExt.getSchdTotalRebatePreFee());
            termExt.setRebatedAmcFee(termExt.getSchdTotalRebateAmcFee());
            rClsTermExt.save(termExt);
        }
    }

    /**
     * 退款场景调整分期扩展已返金额
     *
     * @param termId
     * @param refundAmt
     */
    public void checkTermExtRefund(String termId, Integer refundAmt) {
        ClsTermExt termExt = this.findTermExt(termId);
        if (termExt != null && refundAmt != null) {
            Integer leftRebateAmt = Optional.ofNullable(termExt.getSchdTotalRebateAmt()).orElse(0) - Optional.ofNullable(termExt.getRebatedAmt()).orElse(0);
            if (!leftRebateAmt.equals(refundAmt)) {
                RespCode.E_999.exception("返现金额校验异常");
            }
        }
    }

    /**
     * 根据期供号查询期供扩展信息
     *
     * @param termId 分期号
     * @return
     */
    public ClsTermExt findTermExt(String termId) {
        return new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.termId.eq(termId)).fetchOne();
    }

    /**
     * 根据期供号查询期供扩展信息
     *
     * @param uid 用户ID
     * @param billNos 订单号
     * @param termIds 分期号
     * @return
     */
    public List<ClsTermExt> findTermExts(String uid, List<String> billNos, List<String> termIds) {
        return new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.uid.eq(uid), qClsTermExt.billNo.in(billNos), qClsTermExt.termId.in(termIds)).fetch();
    }

    /**
     * 根据期供号查询期供扩展信息
     *
     * @param uid 用户ID
     * @param termIds 分期号
     * @return
     */
    public List<ClsTermExt> findTermExts(String uid, List<String> termIds) {
        return new JPAQueryFactory(em).selectFrom(qClsTermExt).where(qClsTermExt.uid.eq(uid), qClsTermExt.termId.in(termIds)).fetch();
    }

    /**
     * 校验应返金额是否变更
     *
     * @param bo
     * @return
     */
    private boolean checkRebateChange(AdjustAmountInfoBo bo) {
        return bo != null && bo.getChangeRebateValue() != null && bo.getChangeRebateValue() != 0;
    }

    /**
     * 分期扩展余额成分平衡检查
     * 1. 应返现总金额 = 应返现本金 + 应返现利息 + 应返现担保费 + 应返现提前结清手续费
     * 2. 实返现总金额 = 实返现本金 + 实返现利息 + 实返现担保费 + 实返现提前结清手续费
     * 2. 应返金额 > 实返金额
     * @param termExt
     * @return
     */
    public boolean checkRebateAmt(ClsTermExt termExt) {
        Integer schdTotalRebateAmt = termExt.getSchdTotalRebateAmt();
        Integer schdTotalAddRebateAmt = MathUtil.add(termExt.getSchdTotalRebatePrin(), termExt.getSchdTotalRebateInt(), termExt.getSchdTotalRebateGuarFee(), termExt.getSchdTotalRebatePreFee());
        if (schdTotalRebateAmt != null && !schdTotalRebateAmt.equals(schdTotalAddRebateAmt)) {
            logger.warn("termAmtCheck term {} schdTotalRebateAmt {} equals schdTotalAddRebateAmt {} inconformity", termExt.getTermId(), schdTotalRebateAmt, schdTotalAddRebateAmt);
            return false;
        }
        Integer rebatedAmt = termExt.getRebatedAmt();
        Integer rebatedAddAmt = MathUtil.add(termExt.getRebatedPrin(), termExt.getRebatedInt(), termExt.getRebatedGuarFee(), termExt.getRebatedPreFee());
        if (rebatedAmt != null && !rebatedAmt.equals(rebatedAddAmt)) {
            logger.warn("termAmtCheck term {} rebatedAmt {} equals rebatedAddAmt {} inconformity", termExt.getTermId(), rebatedAmt, rebatedAddAmt);
            return false;
        }
        if (schdTotalRebateAmt != null && rebatedAmt != null && schdTotalRebateAmt < rebatedAmt) {
            logger.warn("termAmtCheck term {} schdTotalRebateAmt {} less than rebatedAmt {} inconformity", termExt.getTermId(), schdTotalRebateAmt, rebatedAmt);
            return false;
        }
        return true;
    }

    /**
     * 记录分期工单调账发生金额
     * @param term
     * @param txnAmt
     */
    public void recordAdjustChangeAmt(ClsTerm term, BigDecimal txnAmt) {
        ClsTermExt clsTermExt = this.findTermExt(term.getTermId());
        if (clsTermExt == null) {
            clsTermExt = new ClsTermExt();
            clsTermExt.setUid(term.getUid());
            clsTermExt.setBillNo(term.getBillNo());
            clsTermExt.setTermId(term.getTermId());
        }
        // 累加工单调账发生金额
        clsTermExt.setAdjustChangeAmt(MathUtil.subtract(clsTermExt.getAdjustChangeAmt(), MathUtil.intValue(txnAmt)));
        rClsTermExt.save(clsTermExt);
    }

    /**
     * copyClsTermExt
     *
     * @param termExt 子期信息
     * @return 变更前的子期信息
     */
    public List<ClsTermExt> copyClsTermExt(List<ClsTermExt> termExt) {
        if(CollectionUtils.isEmpty(termExt)){
            return new ArrayList<>();
        }
        return termExt.stream()
                .map(this::copyTermExt)
                .collect(Collectors.toList());
    }

    /**
     * copy termExt
     *
     * @param termExt 子贷款信息
     * @return 变更前的子贷款信息
     */
    private ClsTermExt copyTermExt(ClsTermExt termExt) {
        ClsTermExt preTermExt = new ClsTermExt();
        preTermExt.fillValueFromBO(termExt.toBO());
        return preTermExt;
    }
}
