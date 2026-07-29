package cn.sunline.cls.base.surface.impl.loanInq;

import java.net.URLDecoder;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.loanInq.ClsFundCompenOrderSurface;
import cn.sunline.cls.infrastructure.model.bo.BClsFundCompenOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.CompenReason;
import cn.sunline.cls.param.enums.PartnerType;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;

/**
 * <p>
 * CLS_FUND_COMPEN_ORDER : 资方代偿订单表 Surface 实现类
 * </p>
 * 
 * @version 1.0 2019-07-05 修改内容:初版
 */
@Service
public class ClsFundCompenOrderSurfaceImpl implements ClsFundCompenOrderSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsFundCompenOrder rClsFundCompenOrder;

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * queryClsFundCompenOrderList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClsFundCompenOrderList(FetchRequest request) throws Exception {
		QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
		JPAQuery<ClsFundCompenOrder> query = new JPAQueryFactory(em).select(qClsFundCompenOrder)
				.from(qClsFundCompenOrder).orderBy(qClsFundCompenOrder.setupDate.desc());
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_FUND_COMPEN_ID))) {
			String fundCompenId = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_FUND_COMPEN_ID), "UTF-8");
			query.where(qClsFundCompenOrder.fundCompenId.eq(fundCompenId));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_LOAN_ACCT_NO), "UTF-8");
			query.where(qClsFundCompenOrder.loanAcctNo.eq(contrNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_BILL_NO))) {
			String billNo = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_BILL_NO), "UTF-8");
			query.where(qClsFundCompenOrder.billNo.eq(billNo));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_COMPEN_REASON))) {
			String compenReason = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_COMPEN_REASON), "UTF-8");
			query.where(qClsFundCompenOrder.compenReason.eq(CompenReason.valueOf(compenReason)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_COMPEN_ORDER_STATUS))) {
			String compenOrderStatus = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_COMPEN_ORDER_STATUS),
					"UTF-8");
			query.where(qClsFundCompenOrder.compenOrderStatus.eq(CompenOrderStatus.valueOf(compenOrderStatus)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_CLEAR_STATUS))) {
			String clearStatus = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_CLEAR_STATUS), "UTF-8");
			query.where(qClsFundCompenOrder.clearStatus.eq(ClearStatus.valueOf(clearStatus)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_PARTNER_TYPE))) {
			String partnerType = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_PARTNER_TYPE), "UTF-8");
			query.where(qClsFundCompenOrder.partnerType.eq(PartnerType.valueOf(partnerType)));
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsFundCompenOrder.P_IS_NEED_AUDIT))) {
			String isNeedAudit = URLDecoder.decode(request.getParameter(ClsFundCompenOrder.P_IS_NEED_AUDIT), "UTF-8");
			query.where(qClsFundCompenOrder.isNeedAudit.eq(Indicator.valueOf(isNeedAudit)));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsFundCompenOrder).build();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * findAllClsFundCompenOrder()
	 */
	@Override
	public List<BClsFundCompenOrder> findAllClsFundCompenOrder() throws Exception {
		return ClsFundCompenOrder.convertToBOList(rClsFundCompenOrder.findAll());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * findClsFundCompenOrderByFundCompenId(String fundCompenId)
	 */
	@Override
	public BClsFundCompenOrder findClsFundCompenOrderByFundCompenId(String fundCompenId) throws Exception {
		QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
		ClsFundCompenOrder clsFundCompenOrder = rClsFundCompenOrder.findOne(qClsFundCompenOrder.fundCompenId.eq(fundCompenId)).orElse(null);
		return clsFundCompenOrder == null ? null : clsFundCompenOrder.toBO();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * addClsFundCompenOrder(cn.sunline.cls.base.controller.loanInq.
	 * infrastructure.model.bo.BClsFundCompenOrder)
	 */
	@Override
	public void addClsFundCompenOrder(BClsFundCompenOrder bClsFundCompenOrder) throws Exception {
		ClsFundCompenOrder clsFundCompenOrder = new ClsFundCompenOrder();
		clsFundCompenOrder.updateValueFromBO(bClsFundCompenOrder);
		rClsFundCompenOrder.save(clsFundCompenOrder);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * updClsFundCompenOrder(cn.sunline.cls.base.controller.loanInq.
	 * infrastructure.model.bo.BClsFundCompenOrder)
	 */
	@Override
	@Transactional
	public void updClsFundCompenOrder(BClsFundCompenOrder bClsFundCompenOrder) throws Exception {
		QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
		ClsFundCompenOrder clsFundCompenOrder = rClsFundCompenOrder.findOne(qClsFundCompenOrder.fundCompenId.eq(bClsFundCompenOrder.getFundCompenId())).orElse(null);
		if (clsFundCompenOrder == null) {
			throw new ProcessException("kite.web.common.notexist", "该数据不存在[{0}]");
		}
		clsFundCompenOrder.updateValueFromBO(bClsFundCompenOrder);
		rClsFundCompenOrder.save(clsFundCompenOrder);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cn.sunline.cls.base.controller.loanInq.surface.ClsFundCompenOrderSurface#
	 * delClsFundCompenOrderByFundCompenIds(List<String> fundCompenIds)
	 */
	@Override
	@Transactional
	public void delClsFundCompenOrderByFundCompenIds(List<String> fundCompenIds) throws Exception {
		QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;
		ClsFundCompenOrder clsFundCompenOrder = null;
		for (String fundCompenId : fundCompenIds) {
			clsFundCompenOrder = rClsFundCompenOrder.findOne(qClsFundCompenOrder.fundCompenId.eq(fundCompenId)).orElse(null);
			rClsFundCompenOrder.delete(clsFundCompenOrder);
		}
	}
}
