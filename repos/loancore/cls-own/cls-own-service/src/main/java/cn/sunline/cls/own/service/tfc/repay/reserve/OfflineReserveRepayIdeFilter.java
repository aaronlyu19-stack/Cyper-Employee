package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OfflineReserveRepayInquirer;
import cn.sunline.cls.base.facility.util.MathUtil;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq.ReserveTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayResp;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.cls.param.enums.TradeType;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 线下预约还款幂等
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveRepayIdeFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp>> {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private OfflineReserveRepayInquirer repayInquirer;
    @Autowired
    private LoanInquirer loanInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp> context) {
        OfflineReserveRepayReq req = context.getReqInfo();

        String reserveNo = req.getReserveNo();

        try {
            if (StringUtils.isBlank(reserveNo)) {
                // 兼容还享花预约还款
                dealBillReserveRepay(req);
                // 新增预约
                List<ReserveTerm> reserveTerms = req.getReserveTerms();
                if (CollectionUtils.isNotEmpty(reserveTerms)) {
                    List<String> reserveTermIds = reserveTerms.stream()
                            .map(ReserveTerm::getStagePlanNo)
                            .collect(Collectors.toList());
                    List<String> reserveNos = repayInquirer.queryReserveNos(reserveTermIds);
                    if (CollectionUtils.isNotEmpty(reserveNos)) {
                        List<OfflineRepayReserveInfo> offlineRepayReserveInfos = repayInquirer.queryReserveInfoByNoAndStatus(reserveNos, ReserveStatus.reservingStatus());
                        if (CollectionUtils.isNotEmpty(offlineRepayReserveInfos)) {
                            RespCode.E_011.exception("存在预约中的分期");
                        }
                    }
                }
            } else {
                // 更新预约
                OfflineRepayReserveInfo offlineRepayReserveInfo = repayInquirer.queryReserveInfoByNo(reserveNo);
                if (offlineRepayReserveInfo == null) {
                    RespCode.E_001.exception("预约信息不存在");
                }
                if (StringUtils.isNotBlank(req.getCurrentReserveStatus()) && !offlineRepayReserveInfo.getReserveStatus().equals(req.getCurrentReserveStatus())) {
                    RespCode.E_001.exception("预约信息状态不正确");
                }
                context.setOfflineRepayReserveInfo(offlineRepayReserveInfo);
            }
        } catch (ProcessException e) {
            log.warn("OfflineReserveRepayIdeFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * 兼容还享花预约还款
     * 1. 如果上游传了预约明细,则校验账期数据是否正确
     * 2. 如果上游未传预约明细,则用账期下的全部待还数据补充预约明细
     *
     * @param req
     */
    private void dealBillReserveRepay(OfflineReserveRepayReq req) {
        String tradeType = req.getTradeType();
        List<String> stmtNos = req.getStmtNos();
        List<ReserveTerm> reserveTerms = req.getReserveTerms();
        if (TradeType.STMT.name().equals(tradeType)) {
            if (CollectionUtils.isEmpty(stmtNos)) {
                RespCode.E_001.exception("账期数据不能为空");
            }

            if (CollectionUtils.isNotEmpty(reserveTerms)) {
                checkBillReserveTerms(stmtNos, reserveTerms);
            } else {
                req.setReserveTerms(fillBillReserveTerms(req.getUid(), stmtNos, req.getReserveDate(), req.getRepayAmount()));
            }
        }
    }

    /**
     * 查询账期下所有未还分期填充预约明细
     *
     * @param uid
     * @param stmtNos
     * @param reserveDate
     * @param repayAmount
     * @return
     */
    private List<ReserveTerm> fillBillReserveTerms(String uid, List<String> stmtNos, Date reserveDate, Integer repayAmount) {
        List<ClsTerm> clsTerms = loanInquirer.findUnSettleTermByUidAndStmtNo(uid, stmtNos);
        if (CollectionUtils.isEmpty(clsTerms)) {
            RespCode.E_001.exception("预约账期不正确");
        }
        int unpaidAmtSum = clsTerms.stream().map(ClsTerm::getUnpaidAmt).mapToInt(MathUtil::intValue).sum();
        if (unpaidAmtSum < repayAmount) {
            RespCode.E_001.exception("预约还款金额不正确");
        }
        List<ReserveTerm> reserveTerms = Lists.newArrayList();
        clsTerms.forEach(clsTerm -> {
            ReserveTerm reserveTerm = new ReserveTerm();
            reserveTerm.setOrderNo(clsTerm.getBillNo());
            reserveTerm.setStagePlanNo(clsTerm.getTermId());
            reserveTerm.setStageNo(clsTerm.getTermNo());
            reserveTerm.setAmount(MathUtil.intValue(clsTerm.getSchdTotalAmt()));
            reserveTerm.setRepayAmount(MathUtil.intValue(clsTerm.getUnpaidAmt()));
            reserveTerm.setRepayDate(reserveDate);
            reserveTerm.setStmtNo(clsTerm.getStmtNo());
            reserveTerms.add(reserveTerm);
        });
        return reserveTerms;
    }

    /**
     * 1.账单制不能和订单制一起预约
     * 2.预约明细的分期要和在账期内
     *
     * @param stmtNos
     * @param reserveTerms
     */
    private void checkBillReserveTerms(List<String> stmtNos, List<ReserveTerm> reserveTerms) {
        boolean anyMatch = reserveTerms.stream()
                .anyMatch(reserveTerm -> StringUtils.isBlank(reserveTerm.getStmtNo()) || !stmtNos.contains(reserveTerm.getStmtNo()));
        if (anyMatch) {
            RespCode.E_001.exception("账期数据不正确");
        }

    }
}
