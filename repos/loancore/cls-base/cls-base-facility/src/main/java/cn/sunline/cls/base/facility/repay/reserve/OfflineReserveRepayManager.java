package cn.sunline.cls.base.facility.repay.reserve;

import cn.sunline.cls.base.facility.query.OfflineReserveRepayInquirer;
import cn.sunline.cls.infrastructure.server.repos.ROfflineRepayReserveDetail;
import cn.sunline.cls.infrastructure.server.repos.ROfflineRepayReserveInfo;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveDetail;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq.ReserveDetail;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 线下预约还款管理员
 * </pre>
 * Created by wangtaotao on 2021/6/24.
 */
@Component
public class OfflineReserveRepayManager {

    @Autowired
    private ROfflineRepayReserveInfo rOfflineRepayReserveInfo;
    @Autowired
    private ROfflineRepayReserveDetail rOfflineRepayReserveDetail;
    @Autowired
    private OfflineReserveRepayInquirer offlineReserveRepayInquirer;

    /**
     * 新增预约信息
     *
     * @param offlineRepayReserveInfo
     * @param offlineRepayReserveDetails
     */
    public void saveReverseInfo(OfflineRepayReserveInfo offlineRepayReserveInfo, List<OfflineRepayReserveDetail> offlineRepayReserveDetails) {
        if (offlineRepayReserveInfo != null) {
            rOfflineRepayReserveInfo.save(offlineRepayReserveInfo);
            if (CollectionUtils.isNotEmpty(offlineRepayReserveDetails)) {
                offlineRepayReserveDetails.forEach(offlineRepayReserveDetail -> rOfflineRepayReserveDetail.save(offlineRepayReserveDetail));
            }
        }
    }

    /**
     * 更新预约信息
     *
     * @param offlineRepayReserveInfo
     * @param req
     */
    public void updateReverseInfo(OfflineRepayReserveInfo offlineRepayReserveInfo, OfflineReserveRepayReq req) {
        if (offlineRepayReserveInfo != null) {
            if (StringUtils.isNotBlank(req.getReserveStatus())) {
                offlineRepayReserveInfo.setReserveStatus(req.getReserveStatus());
            }
            if (req.getRemark() != null) {
                offlineRepayReserveInfo.setRemark(req.getRemark());
            }
            if (StringUtils.isNotBlank(req.getExtend())) {
                offlineRepayReserveInfo.setExtend(req.getExtend());
            }
            if (StringUtils.isNotBlank(req.getOperator())) {
                offlineRepayReserveInfo.setOperator(req.getOperator());
            }
            if (StringUtils.isNotBlank(req.getErrorCode())) {
                offlineRepayReserveInfo.setErrorCode(req.getErrorCode());
            }
            if (StringUtils.isNotBlank(req.getErrorMsg())) {
                offlineRepayReserveInfo.setErrorMsg(req.getErrorMsg());
            }
            rOfflineRepayReserveInfo.save(offlineRepayReserveInfo);
        }
    }

    /**
     * 更新预约信息
     *
     * @param offlineRepayReserveInfo
     * @param req
     */
    public void updateReverseInfo(OfflineRepayReserveInfo offlineRepayReserveInfo, OfflineReserveDetailReq req) {
        if (offlineRepayReserveInfo != null) {
            if (req.getRepayAmount() != null) {
                offlineRepayReserveInfo.setRepayAmount(req.getRepayAmount());
            }
            rOfflineRepayReserveInfo.save(offlineRepayReserveInfo);
        }
    }

    /**
     * 更新预约明细信息
     *
     * @param offlineRepayReserveInfo
     * @param req
     */
    public void updateReserveDetail(OfflineRepayReserveInfo offlineRepayReserveInfo, OfflineReserveDetailReq req) {
        if (offlineRepayReserveInfo != null) {
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineReserveRepayInquirer.queryReserveDetailsByReserveNo(offlineRepayReserveInfo.getReserveNo());
            List<ReserveDetail> reserveDetails = req.getReserveDetails();
            if (CollectionUtils.isNotEmpty(reserveDetails) && CollectionUtils.isNotEmpty(repayReserveDetails)) {
                Map<String, List<OfflineRepayReserveDetail>> detailMap = repayReserveDetails.stream().collect(Collectors.groupingBy(OfflineRepayReserveDetail::getTermId));
                for (ReserveDetail reserveDetail : reserveDetails) {
                    String stagePlanNo = reserveDetail.getStagePlanNo();
                    if (detailMap.containsKey(stagePlanNo)) {
                        List<OfflineRepayReserveDetail> detailList = detailMap.get(stagePlanNo);
                        for (OfflineRepayReserveDetail offlineRepayReserveDetail : detailList) {
                            offlineRepayReserveDetail.setRepayAmount(reserveDetail.getRepayAmount());
                            rOfflineRepayReserveDetail.save(offlineRepayReserveDetail);
                        }
                    }
                }
            }
        }
    }
}
