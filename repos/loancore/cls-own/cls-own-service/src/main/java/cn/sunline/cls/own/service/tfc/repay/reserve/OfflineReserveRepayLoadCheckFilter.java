package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq.ReserveTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayResp;
import cn.sunline.cls.param.enums.AccountAdjust;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * <pre>
 * 线下预约还款数据校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveRepayLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp>> {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayReq, OfflineReserveRepayResp> context) {
        OfflineReserveRepayReq req = context.getReqInfo();
        try {
            if (StringUtils.isBlank(req.getReserveNo())) {
                // 新增预约时参数校验
                checkParam(req);
                String isAccountAdjust = req.getIsAccountAdjust();
                if (StringUtils.isNotBlank(isAccountAdjust)
                        && AccountAdjust.ADJUST.name().equals(isAccountAdjust)) {
                    checkAccountAdjust(req);
                }
            } else {
                // 校验预约状态
                checkReserveStatus(req);
            }
        } catch (ProcessException e) {
            log.warn("OfflineReserveRepayLoadCheckFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

    /**
     * reverseStatus:正确性
     *
     * @param req
     */
    private void checkReserveStatus(OfflineReserveRepayReq req) {
        if (StringUtils.isNotBlank(req.getReserveStatus()) && ReserveStatus.valueFrom(req.getReserveStatus()) == null) {
            RespCode.E_001.exception("预约线下还款调账状态不正确");
        }
    }

    /**
     * accountAdjustType\accountAdjustAmount:非空
     *
     * @param req
     */
    private void checkAccountAdjust(OfflineReserveRepayReq req) {
        if (StringUtils.isBlank(req.getAccountAdjustType())
                || req.getAccountAdjustAmount() == null) {
            RespCode.E_001.exception("预约线下还款调账信息不正确");
        }
    }

    /**
     * uid\reserveChannel\reserveDate:非空
     * amount\repayAmount:大于0
     * reserveTerms:非空列表
     * reverseStatus:非空\传参正确
     *
     * @param req
     */
    private void checkParam(OfflineReserveRepayReq req) {
        if (StringUtils.isAnyBlank(req.getUid(), req.getReserveChannel())
                || req.getReserveDate() == null
                || ObjectUtils.defaultIfNull(req.getAmount(), 0) <= 0
                || ObjectUtils.defaultIfNull(req.getRepayAmount(), 0) < 0
                || CollectionUtils.isEmpty(req.getReserveTerms())) {
            RespCode.E_001.exception("预约线下还款信息不正确");
        }
        if (StringUtils.isBlank(req.getReserveStatus())) {
            RespCode.E_001.exception("预约线下还款调账状态不能为空");
        }
        if (ReserveStatus.valueFrom(req.getReserveStatus()) == null) {
            RespCode.E_001.exception("预约线下还款预约状态不正确");
        }

        List<ReserveTerm> reserveTerms = req.getReserveTerms();
        for (ReserveTerm reserveTerm : reserveTerms) {
            if (StringUtils.isAnyBlank(reserveTerm.getOrderNo(), reserveTerm.getStagePlanNo())
                    || reserveTerm.getStageNo() == null
                    || reserveTerm.getRepayDate() == null
                    || ObjectUtils.defaultIfNull(reserveTerm.getAmount(), 0) <= 0
                    || ObjectUtils.defaultIfNull(reserveTerm.getRepayAmount(), 0) < 0) {
                RespCode.E_001.exception("预约线下还款明细信息不正确");
            }
        }
    }

}
