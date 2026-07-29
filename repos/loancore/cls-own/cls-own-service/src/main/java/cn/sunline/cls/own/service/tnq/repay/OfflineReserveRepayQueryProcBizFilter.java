package cn.sunline.cls.own.service.tnq.repay;


import cn.sunline.cls.base.facility.query.OfflineReserveRepayInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.infrastructure.shared.model.QOfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp.ReserveRepayDetail;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


/**
 * 分期明细查询接口
 * @author admin
 *
 */
public class OfflineReserveRepayQueryProcBizFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayQueryReq, OfflineReserveRepayQueryResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	

	@Autowired
	private OfflineReserveRepayInquirer offlineReserveRepayInquirer;

	@Override
	public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayQueryReq, OfflineReserveRepayQueryResp> context) {
		OfflineReserveRepayQueryReq req = context.getReqInfo();
		QOfflineRepayReserveInfo offlineRepayReserveInfo = QOfflineRepayReserveInfo.offlineRepayReserveInfo;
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
		if (StringUtils.isNotBlank(req.getOperator())) {
			booleanBuilder.and(offlineRepayReserveInfo.operator.like("%" + req.getOperator()+ "%"));
		}
		if (req.getReserveStartDate() != null) {
			booleanBuilder.and(offlineRepayReserveInfo.reserveDate.goe(req.getReserveStartDate()));
		}
		if (req.getReserveEndDate() != null) {
			booleanBuilder.and(offlineRepayReserveInfo.reserveDate.loe(req.getReserveEndDate()));
		}
		if (CollectionUtils.isNotEmpty(req.getReserveStatus())) {
			booleanBuilder.and(offlineRepayReserveInfo.reserveStatus.in(req.getReserveStatus()));
		}
		List<OfflineRepayReserveInfo> offlineRepayReserveInfos = offlineReserveRepayInquirer.queryReserveInfos(booleanBuilder);
		List<ReserveRepayDetail> repayDetails = offlineReserveRepayInquirer.convertRepayDetails(offlineRepayReserveInfos);
		context.getRespInfo().setDetails(repayDetails);

		return ExecuteStatus.CONTINUE;
	}


}