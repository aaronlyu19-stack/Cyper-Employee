package cn.sunline.cls.own.surface.loanInq;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.server.repos.RClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.own.surface.api.loanInq.IFundCompenOrderSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsFundCompenOrderReq;
import cn.sunline.cls.param.def.AgentPartner;
import cn.sunline.cls.param.def.GuaranteePartner;
import cn.sunline.cls.param.enums.Auditing;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.CompenReason;
import cn.sunline.cls.param.enums.PartnerType;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;

/**
 * 代偿订单service
 */
@Service
@Transactional
public class FundCompenOrderSurface implements IFundCompenOrderSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Autowired
	private RClsFundCompenOrder rClsFundCompenOrder;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private CompenManager compenManager;
	QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
	@Autowired
	private SystemStatusService globalManagementService;

	@Override
	public void review(List<String> ids, String auditing, String memo) {
		List<ClsFundCompenOrder> list = new JPAQueryFactory(em).select(qClsFundCompenOrder).from(qClsFundCompenOrder)
				.where(qClsFundCompenOrder.fundCompenId.in(ids)).fetch();
		for (ClsFundCompenOrder order : list) {
			order.setAuditResult(Auditing.valueOf(auditing).getAuditResult());
			order.setAuditMemo(memo);
		}
	}

	@Override
	public ClsFundCompenOrder getClsFundCompenOrder(String fundCompenId) {
		return rClsFundCompenOrder.findOne(qClsFundCompenOrder.fundCompenId.eq(fundCompenId)).orElse(null);
	}

	@Override
	public PageInfo<ClsFundCompenOrder> queryFundCompenOrderPaging(ClsFundCompenOrderReq queryParam,
																   PageInfo<ClsFundCompenOrder> pageInfo) {
		logger.debug("开始分页查询代偿订单");
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsFundCompenOrder).where(getBooleanBuilder(queryParam))
				.order(qClsFundCompenOrder.createdAt.asc()).fetchPage(pageInfo);
	}

	public PageInfo<ClsFundCompenOrder> queryCompenOrderPaging(ClsFundCompenOrderReq queryParam,
															   PageInfo<ClsFundCompenOrder> pageInfo) {
		logger.debug("开始分页查询代偿订单");
		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsFundCompenOrder)
				.where(getBooleanBuilder(queryParam).and(qClsFundCompenOrder.postingFlag.ne(PostingFlag.F00))
						.and(qClsFundCompenOrder.compenOrderStatus.eq(CompenOrderStatus.S)))
				.order(qClsFundCompenOrder.createdAt.asc()).fetchPage(pageInfo);
	}

	/**
	 * 获取借据信息查询项选择
	 *
	 * @param queryParam
	 * @return
	 */
	private BooleanBuilder getBooleanBuilder(ClsFundCompenOrderReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		bb.and(qClsFundCompenOrder.isNotNull());
		if (StringUtils.isNotBlank(queryParam.getFundCompenId())) {
			bb.and(qClsFundCompenOrder.fundCompenId.like(BaseQueryUtils.like(queryParam.getFundCompenId())));
		}
		if (StringUtils.isNotBlank(queryParam.getContrNo())) {
			bb.and(qClsFundCompenOrder.loanAcctNo.like(BaseQueryUtils.like(queryParam.getContrNo())));
		}
		if (StringUtils.isNotBlank(queryParam.getBillNo())) {
			bb.and(qClsFundCompenOrder.billNo.like(BaseQueryUtils.like(queryParam.getBillNo())));
		}
		if (StringUtils.isNotBlank(queryParam.getClearStatus())) {
			bb.and(qClsFundCompenOrder.clearStatus.eq(ClearStatus.valueOf(queryParam.getClearStatus())));
		}
		if (StringUtils.isNotBlank(queryParam.getCompenOrderStatus())) {
			bb.and(qClsFundCompenOrder.compenOrderStatus
					.eq(CompenOrderStatus.valueOf(queryParam.getCompenOrderStatus())));
		}
		if (StringUtils.isNotBlank(queryParam.getCompenReason())) {
			bb.and(qClsFundCompenOrder.compenReason.eq(CompenReason.valueOf(queryParam.getCompenReason())));
		}
		if (StringUtils.isNotBlank(queryParam.getPartnerType())) {
			bb.and(qClsFundCompenOrder.partnerType.eq(PartnerType.valueOf(queryParam.getPartnerType())));
		}
		if (StringUtils.isNotBlank(queryParam.getIsNeedAudit())) {
			bb.and(qClsFundCompenOrder.isNeedAudit.eq(Indicator.valueOf(queryParam.getIsNeedAudit())));
		}
		if (StringUtils.isNotBlank(queryParam.getSetupDate())) {
			bb.and(qClsFundCompenOrder.setupDate.eq(KC.date.parse(queryParam.getSetupDate(), "yyyy-MM-dd")));
		}
		return bb;
	}

	/**
	 * 重入账
	 *
	 * @param fundCompenIds
	 * @return
	 */

	@Override
	public void revisit(String fundCompenIds) {
		// TODO Auto-generated method stub
		// List<Long> ids = ConvertUtils.splitToLongList(item.get("ids"), ",");
		String[] ids = fundCompenIds.split(",");
		List<String> idss = new ArrayList<>();
		for (int i = 0; i < ids.length; i++) {
			idss.add(ids[i]);
		}
		if (idss != null && idss.size() > 0) {
			for (int j = 0; j < idss.size(); j++) {
				ClsFundCompenOrder clsFundCompenOrder = getClsFundCompenOrder(idss.get(j));
				if (clsFundCompenOrder.getPostingFlag() != PostingFlag.F00
						&& clsFundCompenOrder.getCompenOrderStatus() == CompenOrderStatus.S) {
					Date processDate = globalManagementService.getSystemStatus().getBizDate();
					compenManager.compenPosting(clsFundCompenOrder, processDate);
				}
			}
		}
	}

	@Override
	public Map<String, String> getPartnerMap() {

		Map<String, GuaranteePartner> guaranteePartner = unifiedParameterFacility
				.retrieveParameterObject(GuaranteePartner.class);

		Map<String, AgentPartner> agentPartner = unifiedParameterFacility.retrieveParameterObject(AgentPartner.class);

		Map<String, String> partnerMap = new HashMap<String, String>();
		if (null != guaranteePartner) {
			for (Entry<String, GuaranteePartner> entry : guaranteePartner.entrySet()) {
				partnerMap.put(entry.getValue().guarPartnerCd, entry.getValue().guarPartnerName);
			}
		}
		if (null != agentPartner) {
			for (Entry<String, AgentPartner> entry : agentPartner.entrySet()) {
				partnerMap.put(entry.getValue().agentPartnerCd, entry.getValue().agentPartnerName);
			}
		}
		return partnerMap;
	}
}