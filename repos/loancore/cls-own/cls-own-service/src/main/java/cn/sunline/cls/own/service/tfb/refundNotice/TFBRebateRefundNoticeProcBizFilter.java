package cn.sunline.cls.own.service.tfb.refundNotice;

import cn.sunline.cls.base.facility.loan.JointLoanService;
import cn.sunline.cls.base.facility.manager.TermExtManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.migrate.LedgerCommonUtil;
import cn.sunline.cls.base.facility.migrate.LoanLogSpecFiled;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeReq.RebateDetail;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeResp;
import cn.sunline.cls.param.enums.RefundType;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.AdjustType;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.gson.Gson;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * <pre>
 * 返现退款结果通知业务实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class TFBRebateRefundNoticeProcBizFilter
        extends AbstractProcessFilter<ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LedgerCommonUtil standingBookCom;
    @Autowired
    private JointLoanService jointLoanService;
    @Autowired
    private TermExtManager termExtManager;
    @Autowired
    private TermManager termManager;

    @Override
    public ExecuteStatus process(ClsTxnContext<TFBRefundNoticeReq, TFBRefundNoticeResp> context) {
        TFBRefundNoticeReq req = context.getReqInfo();
        TFBRefundNoticeResp resp = context.getRespInfo();
        ClsLoan loan = context.getClsLoan();

        List<RebateDetail> rebateDetails = req.getRebateDetails();
        RefundType refundType = RefundType.valueFrom(req.getRefundType());
        if (refundType == null || !refundType.isRebate()) {
            return ExecuteStatus.CONTINUE;
        }

        try {
            switch (refundType) {
                case APPLY_REBATE:
                    checkRebateAmt(rebateDetails);
                    break;
                case REFUNDED_REBATE:
                    List<ClsTermExt> termExtList = this.findTermExtList(rebateDetails);
                    List<ClsTermExt> preExtList = termExtManager.copyClsTermExt(termExtList);
                    handleRebate(rebateDetails);
                    generateLoanLog(req,loan,preExtList);
                    break;
                case MANUAL_RECOUP_REFUND_REBATE:
                    handleRebate(rebateDetails);
                    break;
                default:
                    logger.warn("not support refundType {} by RefundSerNo {}", refundType, req.getRefundSerNo());
            }
            resp.setSuccessInd(Indicator.Y);
        } catch (Exception e) {
            logger.error(String.format("RefundNotice handle error by refundSerNo %s", req.getRefundSerNo()), e);
            throw e;
        } finally {
            resp.setBillNo(req.getBillNo());
            resp.setRefundSerNo(req.getRefundSerNo());
            context.setRespInfo(resp);
        }
        return ExecuteStatus.STOP;
    }

    /**
     * 生成loanLog推送台账
     * @param req
     * @param loan
     */
    private void generateLoanLog(TFBRefundNoticeReq req, ClsLoan loan,List<ClsTermExt> termExtList) {
        String unionId = UUID.randomUUID().toString();
        LoanLogSpecFiled filed1 = new LoanLogSpecFiled();
        filed1.setRefundAmt(req.getRefundAmt());
        filed1.setRefundChannel(req.getRefundChannel());
        filed1.setTransDate(req.getTransDate());
        filed1.setRefundType(req.getRefundType());
        List<RebateDetail> rebateDetails = req.getRebateDetails();
        if (CollectionUtils.isNotEmpty(rebateDetails)) {
            Map<String, ClsTermExt> termExtMap = termExtList.stream().collect(Collectors.toMap(ClsTermExt::getTermId, clsTermExt -> clsTermExt));
            for (RebateDetail rebateDetail : rebateDetails) {
                ClsTerm clsTerm = termManager.findClsTermByBillNoAndTermId(req.getBillNo(), rebateDetail.getTermId());
                if (clsTerm != null) {
                    rebateDetail.setTermNo(clsTerm.getTermNo());
                    ClsTermExt preTermExt = termExtMap.get(rebateDetail.getTermId());
                    ClsTermExt termExt = termExtManager.findTermExt(rebateDetail.getTermId());
                    standingBookCom.generateTermLog(clsTerm,clsTerm,AdjustType.REFUNDED_AMOUNT, req.getRefundSerNo(),
                            null, unionId, preTermExt, termExt);
                }
            }
            filed1.setRebateDetails(new Gson().toJson(rebateDetails));
        }
        standingBookCom.generateLoanLog(loan, loan, null, AdjustType.REFUNDED_AMOUNT, req.getRefundSerNo(),
                filed1, unionId, null,null);
        // 联合贷拆分子借据
        jointLoanService.generateJointLoanSubLoan(unionId, loan);
    }

    /**
     * 校验返现退款明细
     * @param rebateDetails
     */
    private void checkRebateAmt(List<RebateDetail> rebateDetails) {
        if (CollectionUtils.isEmpty(rebateDetails)) {
            RespCode.E_001.exception("返现明细不能为空");
        }
        rebateDetails.forEach(rebateDetail -> {
            termExtManager.checkTermExtRefund(rebateDetail.getTermId(), rebateDetail.getRebateAmt());
        });
    }

    /**
     * 处理返现退款明细
     *
     * @param rebateDetails
     */
    private void handleRebate(List<RebateDetail> rebateDetails) {
        if (CollectionUtils.isEmpty(rebateDetails)) {
            RespCode.E_001.exception("返现明细不能为空");
        }
        rebateDetails.forEach(rebateDetail -> {
            termExtManager.handleTermExtRefund(rebateDetail.getTermId(), rebateDetail.getRebateAmt());
        });
    }

    /**
     * 查询返现明细对应的ClsTermExt
     * @param rebateDetails 返现明细
     * @return ClsTermExt列表
     */
    private List<ClsTermExt> findTermExtList(List<RebateDetail> rebateDetails){
        if (CollectionUtils.isEmpty(rebateDetails)) {
            RespCode.E_001.exception("返现明细不能为空");
        }
        return rebateDetails.stream()
                .map(rebateDetail -> termExtManager.findTermExt(rebateDetail.getTermId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

}
