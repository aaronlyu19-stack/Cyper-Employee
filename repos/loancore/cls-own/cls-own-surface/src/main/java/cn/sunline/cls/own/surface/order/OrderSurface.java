package cn.sunline.cls.own.surface.order;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.surface.api.order.IOrderSurface;
import cn.sunline.cls.own.surface.api.order.protocol.OrderReq;
import cn.sunline.common.KC;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class OrderSurface implements IOrderSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsOrder qClsOrder = QClsOrder.clsOrder;

	/**
	 * 加载数据
	 */
	@Override
	public PageInfo<ClsOrder> queryList(OrderReq queryParam, PageInfo<ClsOrder> pageInfo) {
		logger.debug("查询数据开始...");
		// 查询列表数据
		List<ClsOrder> sysLogList = this.quertClsOrderList(queryParam, pageInfo);
		logger.debug("查询列表数据结束");
		// 查询总条数
		Long iTotalRecords = this.queryClsOrderCount(queryParam);
		logger.debug("查询数据结束...");
		// 接口返回信息组装
		pageInfo.setTotolCount(iTotalRecords);
		pageInfo.setData(sysLogList);

		return pageInfo;
	}

	/**
	 * 取数据
	 *
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	private List<ClsOrder> quertClsOrderList(OrderReq queryParam, PageInfo<ClsOrder> pageInfo) {

		return new JPAQueryFactory(em).selectFrom(qClsOrder).where(getBooleanBuilder(queryParam))
				.offset(pageInfo.getStart()).limit(pageInfo.getLength()).fetch();
	}

	/**
	 * 计数
	 *
	 * @param queryParam
	 * @return
	 */
	private Long queryClsOrderCount(OrderReq queryParam) {
		logger.debug("开始计数");
		return new JPAQueryFactory(em).select(qClsOrder).from(qClsOrder).where(getBooleanBuilder(queryParam))
				.fetchCount();
	}

	private BooleanBuilder getBooleanBuilder(OrderReq queryParam) {
		BooleanBuilder bb = new BooleanBuilder();
		if (StringUtils.isNotBlank(queryParam.getOrderId())) {
			bb.and(qClsOrder.orderId.like(BaseQueryUtils.like(queryParam.getOrderId())));
		}
		if (StringUtils.isNotBlank(queryParam.getOrderType())) {
			bb.and(qClsOrder.orderType.eq(OrderType.valueOf(queryParam.getOrderType())));
		}
		if (StringUtils.isNotBlank(queryParam.getDealTime())) {
			// 设置查询开始时间、结束时间
			Date startDate = KC.date.parse(queryParam.getDealTime().trim());
			Date endDate = KC.date.addDays(startDate, 1);
			bb.and(qClsOrder.dealTime.goe(startDate).and(qClsOrder.dealTime.lt(endDate)));
		}
		if (StringUtils.isNotBlank(queryParam.getInstrType())) {
			bb.and(qClsOrder.instrType.eq(InstructionType.valueOf(queryParam.getInstrType())));
		}
		if (StringUtils.isNotBlank(queryParam.getOrderStatus())) {
			bb.and(qClsOrder.orderStatus.eq(OrderStatus.valueOf(queryParam.getOrderStatus())));
		}
		return bb;
	}

}
