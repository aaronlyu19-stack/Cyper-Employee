package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.sunline.cls.base.facility.query.OfflineReserveRepayInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq.ReserveDetail;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailResp;
import cn.sunline.cls.param.enums.ReserveStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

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
public class OfflineReserveDetailIdeFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveDetailReq, OfflineReserveDetailResp>> {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private OfflineReserveRepayInquirer repayInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveDetailReq, OfflineReserveDetailResp> context) {
        OfflineReserveDetailReq req = context.getReqInfo();

        String reserveNo = req.getReserveNo();

        try {
            // 更新预约明细
            OfflineRepayReserveInfo offlineRepayReserveInfo = repayInquirer.queryReserveInfoByNo(reserveNo);
            if (offlineRepayReserveInfo == null) {
                RespCode.E_001.exception("预约信息不存在");
            }
            if (!ReserveStatus.reservingStatus().contains(offlineRepayReserveInfo.getReserveStatus())) {
                RespCode.E_001.exception("预约状态错误");
            }

            List<ReserveDetail> reserveDetails = req.getReserveDetails();
            List<String> reserveTermIds = reserveDetails.stream()
                    .map(ReserveDetail::getStagePlanNo)
                    .collect(Collectors.toList());
            List<String> reserveNos = repayInquirer.queryReserveNos(reserveTermIds);
            if (CollectionUtils.isEmpty(reserveNos)) {
                RespCode.E_011.exception("预约分期数据不正确");
            }
            boolean match = reserveNos.stream().anyMatch(no -> no.equals(reserveNo));
            if (!match) {
                RespCode.E_011.exception("预约分期和预约单号不匹配");
            }
            context.setOfflineRepayReserveInfo(offlineRepayReserveInfo);
        } catch (ProcessException e) {
            log.warn("OfflineReserveDetailIdeFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }
}
