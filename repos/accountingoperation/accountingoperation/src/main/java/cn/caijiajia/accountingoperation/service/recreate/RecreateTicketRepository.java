package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.common.req.RecreateOrderWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.domain.RecreateTicketExample;
import cn.caijiajia.accountingoperation.mapper.RecreateTicketMapper;
import cn.caijiajia.accountingoperation.util.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class RecreateTicketRepository {
	@Autowired
	private RecreateTicketMapper recreateTicketMapper;

	public List<RecreateTicket> queryWith(RecreateOrderWorkOrderDetailReq recreateOrderWorkOrderDetailReq, List<String> taskNos) {
		RecreateTicketExample example = new RecreateTicketExample();
		RecreateTicketExample.Criteria criteria = example.createCriteria();
		if (StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getAssetId())) {
			criteria.andAssetIdEqualTo(recreateOrderWorkOrderDetailReq.getAssetId());
		}
		if (StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getTaskNo())) {
			if(CollectionUtils.isEmpty(taskNos) || taskNos.contains(recreateOrderWorkOrderDetailReq.getTaskNo())){
				criteria.andRecreateNoEqualTo(recreateOrderWorkOrderDetailReq.getTaskNo());
			}else {
				return null;
			}
		} else {
			if (CollectionUtils.isNotEmpty(taskNos)) {
				criteria.andRecreateNoIn(taskNos);
			}
		}
		if(StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getTaskStatus())){
			criteria.andStatusEqualTo(recreateOrderWorkOrderDetailReq.getTaskStatus());
		}

		if (StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getSubmitTime())) {
			Date date = DateUtil.convert2Date(recreateOrderWorkOrderDetailReq.getSubmitTime(), Constants.FORMATE1);
			Date rightDate = DateUtils.addDays(date, 1);
			criteria.andSubmitTimeBetween(date, rightDate);
		}
		if (StringUtils.isNotBlank(recreateOrderWorkOrderDetailReq.getAuditTime())) {
			Date date = DateUtil.convert2Date(recreateOrderWorkOrderDetailReq.getAuditTime(), Constants.FORMATE1);
			Date rightDate = DateUtils.addDays(date, 1);
			criteria.andAuditTimeBetween(date, rightDate);
		}

		return recreateTicketMapper.selectByExample(example);
	}

	public RecreateTicket queryWithAuditNo(String auditNo) {
		RecreateTicketExample example = new RecreateTicketExample();
		example.createCriteria().andAuditNoEqualTo(auditNo);
		List<RecreateTicket> recreateTickets = recreateTicketMapper.selectByExample(example);
		if (CollectionUtils.isNotEmpty(recreateTickets)) {
			return recreateTickets.get(0);
		}
		return null;
	}
}
