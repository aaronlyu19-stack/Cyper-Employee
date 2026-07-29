package cn.sunline.cls.own.surface.clear;

import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.surface.api.clear.ClearQueryReq;
import cn.sunline.cls.own.surface.api.clear.IClearSurface;
import cn.sunline.dbs.BaseQueryUtils;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.core.BooleanBuilder;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 对账服务实现
 *
 * @author chenpengyu 13526652680
 * 2017年3月3日 下午4:06:17
 */
@Service
@Transactional
public class ClearSurface implements IClearSurface {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	EntityManager em;

	@Autowired
	private RClsOrder rClsOrder;

	private QClsOrder qClsOrder = QClsOrder.clsOrder;

	@Override
	public PageInfo<ClsOrder> qryClearPaging(ClearQueryReq queryParamReq, PageInfo<ClsOrder> pageInfo) {

		BooleanBuilder builder = new BooleanBuilder();
		builder.and(qClsOrder.isNotNull());

		if (StringUtils.isNotBlank(queryParamReq.getOrderId())) {
			if (queryParamReq.getOrderId().contains(",") || queryParamReq.getOrderId().contains("，")) { //订单编号支持按 , ， 分隔查询
				List<String> res = new ArrayList<>();
				String ids = queryParamReq.getOrderId().replaceAll("，", ",");
				String[] sIds = ids.split(",");
				for (String orderId : sIds) {
					boolean result = orderId.matches("[0-9]+");
					if (!result) {
						RespCode.E_001.exception("非法的订单编号：" + orderId);
					}
					res.add(orderId);
				}
				builder.and(qClsOrder.orderId.in(res));
			} else {
				boolean result = queryParamReq.getOrderId().matches("[0-9]+");
				if (!result) {
					RespCode.E_001.exception("非法的订单编号：" + queryParamReq.getOrderId());
				}
				builder.and(qClsOrder.orderId.eq(queryParamReq.getOrderId()));
			}
		}
		if (StringUtils.isNotEmpty(queryParamReq.getContrNo())) {
			builder.and(qClsOrder.loanAcctNo.like(BaseQueryUtils.like(queryParamReq.getContrNo())));
		}

		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder).where(builder).order(qClsOrder.dealTime.desc()).fetchPage(pageInfo);
	}

	@Override
	public void save(ClsOrder order) {
		logger.debug("更新Order对账状态,订单号:[{}],状态修改为:[{}]", order.getOrderId(), order.getClearStatus());
		ClsOrder preOrder = rClsOrder.findOne(qClsOrder.orderId.eq(order.getOrderId())).orElse(null);
		preOrder.setClearStatus(order.getClearStatus());
		preOrder.setClearMemo(order.getClearMemo());
		preOrder.setClearDate(new Date());
		rClsOrder.save(preOrder);
	}

}

