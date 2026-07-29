package cn.sunline.cls.base.surface.impl.five;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.surface.five.ClearSurface;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import cn.sunline.web.core.query.JPAQueryFetchResponseBuilder;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * <p>
 * CLS_ORDER Surface 实现类
 * </p>
 * @version 1.0 2019-07-09 修改内容:初版
 */
@Service
public class ClearSurfaceImpl implements ClearSurface {

	Logger logger = LoggerFactory.getLogger(this.getClass());

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private RClsOrder rClsOrder;
	
	/*
	 * (non-Javadoc)
	 * @see cn.sunline.cls.own.surface.ClearSurface#queryClearList(cn.sunline.common.shared.query.FetchRequest)
	 */
	@Override
	public FetchResponse<?> queryClearList(FetchRequest request) throws Exception {
		QClsOrder qClsOrder = QClsOrder.clsOrder;
		BooleanBuilder builder = new BooleanBuilder();
		builder.and(qClsOrder.isNotNull());
		JPAQuery<ClsOrder> query = new JPAQueryFactory(em).select(qClsOrder)
				.from(qClsOrder).where(builder)
				.orderBy(qClsOrder.dealTime.desc());
		if(StringUtils.isNotBlank(request.getParameter(ClsOrder.P_ORDER_ID))){
			if(request.getParameter(ClsOrder.P_ORDER_ID).contains(",") || request.getParameter(ClsOrder.P_ORDER_ID).contains("，")) { //订单编号支持按 , ， 分隔查询
				List<String> res = new ArrayList<String>();
				String ids =request.getParameter(ClsOrder.P_ORDER_ID).replaceAll("，", ",");
				String[] sIds = ids.split(",");
				for (String orderId : sIds) {
					boolean result=orderId.matches("[0-9]+");
					if(!result){
						RespCode.E_001.exception("非法的订单编号："+orderId);
					}
					res.add(orderId);
				}
				builder.and(qClsOrder.orderId.in(res));
			} else {
				boolean result=request.getParameter(ClsOrder.P_ORDER_ID).matches("[0-9]+");
				if(!result){
					RespCode.E_001.exception("非法的订单编号："+request.getParameter(ClsOrder.P_ORDER_ID));
				}
				builder.and(qClsOrder.orderId.eq((request.getParameter(ClsOrder.P_ORDER_ID)).toString()));
			}
		}
		if (KC.string.isNotEmpty(request.getParameter(ClsOrder.P_LOAN_ACCT_NO))) {
			String contrNo = URLDecoder.decode(request.getParameter(ClsOrder.P_LOAN_ACCT_NO),"UTF-8");
			query.where(qClsOrder.loanAcctNo.like("%" + contrNo + "%"));
		}
		return new JPAQueryFetchResponseBuilder(request, query).addFieldMapping(qClsOrder).build();
	}
	

	@Override
	public void save(ClsOrder order) {
		logger.debug("更新Order对账状态,订单号:[{}],状态修改为:[{}]", order.getOrderId(), order.getClearStatus());
		ClsOrder preOrder = rClsOrder.findByOrderId(order.getOrderId());
		preOrder.setClearStatus(order.getClearStatus());
		preOrder.setClearMemo(order.getClearMemo());
		preOrder.setClearDate(new Date());
		rClsOrder.save(preOrder);
	}
}
