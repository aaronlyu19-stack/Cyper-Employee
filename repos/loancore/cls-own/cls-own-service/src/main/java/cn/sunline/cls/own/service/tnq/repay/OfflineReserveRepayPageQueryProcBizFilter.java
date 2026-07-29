package cn.sunline.cls.own.service.tnq.repay;


import cn.sunline.cls.base.facility.query.OfflineReserveRepayInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveDetail;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.infrastructure.shared.model.QOfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp.ReserveRepayDetail;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 分期明细查询接口
 *
 * @author admin
 */
public class OfflineReserveRepayPageQueryProcBizFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayPageQueryReq, OfflineReserveRepayPageQueryResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());


    @Autowired
    private OfflineReserveRepayInquirer offlineReserveRepayInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayPageQueryReq, OfflineReserveRepayPageQueryResp> context) {
        OfflineReserveRepayPageQueryReq req = context.getReqInfo();
        QOfflineRepayReserveInfo offlineRepayReserveInfo = QOfflineRepayReserveInfo.offlineRepayReserveInfo;
        String billNo = req.getBillNo();

        BooleanBuilder booleanBuilder = getBooleanBuilder(req, offlineRepayReserveInfo);
        if (StringUtils.isNotBlank(billNo)) {
            List<OfflineRepayReserveDetail> repayReserveDetails = offlineReserveRepayInquirer.queryReserveDetails(billNo);
            if (CollectionUtils.isEmpty(repayReserveDetails)) {
                context.getRespInfo().setDetails(Lists.newArrayList());
                context.getRespInfo().setPageNo(req.getPageNo());
                context.getRespInfo().setTotalRecord(0);
                context.getRespInfo().setTotalPageNum(0);
                context.getRespInfo().setRespDesc(String.format("billNo %s not find reserve", billNo));
                return ExecuteStatus.STOP;
            }
            List<String> reserveNos = repayReserveDetails.stream().map(OfflineRepayReserveDetail::getReserveNo).collect(Collectors.toList());
            booleanBuilder.and(offlineRepayReserveInfo.reserveNo.in(reserveNos));
        }

        List<OfflineRepayReserveInfo> offlineRepayReserveInfos = offlineReserveRepayInquirer.queryPageReserveInfos(booleanBuilder, req.getPageNo(), req.getPageSize());
        long count = offlineReserveRepayInquirer.queryPageReserveInfosCount(booleanBuilder);
        List<ReserveRepayDetail> repayDetails = offlineReserveRepayInquirer.convertRepayDetails(offlineRepayReserveInfos);
        context.getRespInfo().setDetails(repayDetails);
        context.getRespInfo().setPageNo(req.getPageNo());
        int totalRecord = Math.toIntExact(count);
        context.getRespInfo().setTotalRecord(totalRecord);
        context.getRespInfo().setTotalPageNum(calculatePageCount(totalRecord, req.getPageSize()));

        return ExecuteStatus.CONTINUE;
    }

    private BooleanBuilder getBooleanBuilder(OfflineReserveRepayPageQueryReq req, QOfflineRepayReserveInfo offlineRepayReserveInfo) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(req.getUid())) {
            booleanBuilder.and(offlineRepayReserveInfo.uid.eq(req.getUid()));
        }
        if (StringUtils.isNotBlank(req.getName())) {
            booleanBuilder.and(offlineRepayReserveInfo.name.like("%" + req.getName() + "%"));
        }
        if (StringUtils.isNotBlank(req.getMobile())) {
            booleanBuilder.and(offlineRepayReserveInfo.mobile.eq(req.getMobile()));
        }
        if (StringUtils.isNotBlank(req.getReserveNo())) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveNo.eq(req.getReserveNo()));
        }
        if (StringUtils.isNotBlank(req.getReserveChannel())) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveChannel.eq(req.getReserveChannel()));
        }
        if (req.getReserveStartDate() != null) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveDate.goe(req.getReserveStartDate()));
        }
        if (req.getReserveEndDate() != null) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveDate.loe(req.getReserveEndDate()));
        }
        if (StringUtils.isNotBlank(req.getOperator())) {
            booleanBuilder.and(offlineRepayReserveInfo.operator.like("%" + req.getOperator() + "%"));
        }
        if (StringUtils.isNotBlank(req.getReserveState())) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveStatus.eq(req.getReserveState()));
        }
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(req.getReserveStatus())) {
            booleanBuilder.and(offlineRepayReserveInfo.reserveStatus.in(req.getReserveStatus()));
        }
        return booleanBuilder;
    }

    private Integer calculatePageCount(int totalRecord, int pageSize) {
        return (totalRecord + pageSize - 1) / pageSize;
    }


}