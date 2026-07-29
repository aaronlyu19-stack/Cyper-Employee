package cn.caijiajia.accountingoperation.service.point;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.point.PointAdjustDetailStatus;
import cn.caijiajia.accountingoperation.domain.PointAdjustWork;
import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.proxy.PointCoreProxy;
import cn.caijiajia.accountingoperation.repository.point.PointAdjustWorkDetailRepository;
import cn.caijiajia.accountingoperation.repository.point.PointAdjustWorkRepository;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.pointcore.constans.BusinessType;
import cn.caijiajia.pointcore.constans.TcCodeEnum;
import cn.caijiajia.pointcore.req.AddPendingPointTradeReq;
import cn.caijiajia.pointcore.resp.TransResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: job-service
 * @author: xiajiyun
 * @createDate: 2022-10-14 2:28 下午
 */
@Service
@Slf4j
public class PointAdjustJobService {

    @Autowired
    private PointAdjustWorkRepository pointAdjustWorkRepository;
    @Autowired
    private PointAdjustWorkDetailRepository pointAdjustWorkDetailRepository;
    @Autowired
    private PointCoreProxy pointCoreProxy;

    /**
     * job-处理明细表，将status = PROCESS的数据，调用积分系统发起调账
     *
     * @param externalData
     */
    public void execute(String externalData) {
        int limit = 20;
        if (StringUtils.isNotBlank(externalData)) {
            String[] split = externalData.split(",");
            if (split.length >= 1) {
                limit = Integer.parseInt(split[0]);
            }
        }
        // 查主工单表
        List<PointAdjustWork> pointAdjustWorkList = pointAdjustWorkRepository.getPointAdjustWorkList(null, WorkOrderStatusEnum.SUCCESS, limit);
        // 处理积分调账
        handleWorkDetailPointAdjust(pointAdjustWorkList);
        // 更新主表状态
        updateWorkStatus(pointAdjustWorkList);
    }

    /**
     * 更新主表状态
     *
     * @param pointAdjustWorkList
     */
    private void updateWorkStatus(List<PointAdjustWork> pointAdjustWorkList) {
        for (PointAdjustWork pointAdjustWork : pointAdjustWorkList) {
            List<PointAdjustWorkDetail> pointAdjustWorkDetails = pointAdjustWorkDetailRepository.getPointAdjustWorkList(pointAdjustWork.getWorkOrderNo());
            if (!WorkOrderStatusEnum.SUCCESS.getBizName().equals(pointAdjustWork.getStatus())) {
                log.info("工单号 = {}, 非SUCCESS状态，跳过不处理", pointAdjustWork.getWorkOrderNo());
                return;
            }

            List<String> statusCollect = pointAdjustWorkDetails.stream().map(PointAdjustWorkDetail::getStatus).distinct().collect(Collectors.toList());
            if (statusCollect.contains(PointAdjustDetailStatus.INIT.getValue())
                    || statusCollect.contains(PointAdjustDetailStatus.PROCESS.getValue())) {
                log.info("工单号 = {}, 明细表包含INIT或PROCESS状态数据，跳过不处理", pointAdjustWork.getWorkOrderNo());
                return;
            }
            // 工单状态转换
            WorkOrderStatusEnum updateStatus = null;
            if (statusCollect.size() == 1) {
                if (statusCollect.contains(PointAdjustDetailStatus.SUCCESS.getValue())) {
                    updateStatus = WorkOrderStatusEnum.FINISHED;
                } else if (statusCollect.contains(PointAdjustDetailStatus.FAIL.getValue())) {
                    updateStatus = WorkOrderStatusEnum.FAIL;
                }
            } else if (statusCollect.size() > 1) {
                updateStatus = WorkOrderStatusEnum.PART_FINISHED;
            }

            // 更新数据库
            if (Objects.nonNull(updateStatus)) {
                pointAdjustWorkRepository.updateByStatus(pointAdjustWork, updateStatus);
            }
        }
    }


    /**
     * 处理积分调账
     */
    public void handleWorkDetailPointAdjust(List<PointAdjustWork> pointAdjustWorkList) {
        if (CollectionUtils.isEmpty(pointAdjustWorkList)) {
            return;
        }
        try {
            for (PointAdjustWork pointAdjustWork : pointAdjustWorkList) {
                // 明细表数据
                List<PointAdjustWorkDetail> pointAdjustWorkDetails = pointAdjustWorkDetailRepository.getPointAdjustWorkList(pointAdjustWork.getWorkOrderNo(), PointAdjustDetailStatus.PROCESS);
                if (CollectionUtils.isEmpty(pointAdjustWorkDetails)) {
                    return;
                }

                for (PointAdjustWorkDetail pointAdjustWorkDetail : pointAdjustWorkDetails) {
                    AddPendingPointTradeReq addPendingPointTradeReq = buildAddPendingPointTradeReq(pointAdjustWork, pointAdjustWorkDetail);
                    TransResultResp transResultResp = pointCoreProxy.pointTradTcc(addPendingPointTradeReq);
                    // 更新明细表
                    pointAdjustWorkDetailRepository.updateDetailStatus(pointAdjustWorkDetail, transResultResp);
                }
            }
        } catch (Exception e) {
            log.error("处理明细表, 调用积分系统调账异常: ", e);
        }
    }

    /**
     * 组装积分交易接口参数
     *
     * @param pointAdjustWork
     * @param pointAdjustWorkDetail
     * @return
     */
    private AddPendingPointTradeReq buildAddPendingPointTradeReq(PointAdjustWork pointAdjustWork, PointAdjustWorkDetail pointAdjustWorkDetail) {
        boolean isUp = AccountAdjustOrderDirectionEnum.UP.name().equals(pointAdjustWork.getAdjustDirection());
        TcCodeEnum tcCode = isUp ? TcCodeEnum.MANUAL_INCREASE : TcCodeEnum.MANUAL_DECREASE;

        AddPendingPointTradeReq addPendingPointTradeReq = new AddPendingPointTradeReq();
        addPendingPointTradeReq.setBizSerial(pointAdjustWorkDetail.getBizSerial());
        addPendingPointTradeReq.setUid(pointAdjustWorkDetail.getUid());
        addPendingPointTradeReq.setBusinessType(BusinessType.CAMPAIGN);
        addPendingPointTradeReq.setValue(pointAdjustWorkDetail.getPoint());
        addPendingPointTradeReq.setTcCode(tcCode.getCode());
        if (!isUp) {
            // 调减，传原交易流水号
            addPendingPointTradeReq.setSubTradeTypeSerial(pointAdjustWorkDetail.getOriginalBizSerial());
        }
        addPendingPointTradeReq.setAdjustNo(pointAdjustWork.getWorkOrderNo());
        addPendingPointTradeReq.setChannel(Constants.APP);
        addPendingPointTradeReq.setCampaignName(cn.caijiajia.accountingoperation.constant.Constants.AO_ADJUST_POINT);
        addPendingPointTradeReq.setActivityCode(pointAdjustWork.getActivityCode());
        return addPendingPointTradeReq;
    }


}
