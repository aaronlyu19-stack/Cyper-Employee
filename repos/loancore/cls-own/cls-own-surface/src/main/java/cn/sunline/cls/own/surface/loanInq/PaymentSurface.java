package cn.sunline.cls.own.surface.loanInq;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.core.BooleanBuilder;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.own.surface.api.loanInq.IPaymentSurface;
import cn.sunline.cls.own.surface.api.loanInq.protocol.QryPaymentOrderReq;
import cn.sunline.common.KC;
import cn.sunline.dbs.PageInfo;
import cn.sunline.dbs.querydsl.QueryDslJpaBuilder;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 订单付款管理服务实现
 * 
 * @author chenshaop
 *
 */
@Service
@Transactional
public class PaymentSurface implements IPaymentSurface {

	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	EntityManager em;

	QClsOrder qClsOrder = QClsOrder.clsOrder;

	/**
	 * 分页查询付款订单信息
	 */
	@Override
	public PageInfo<ClsOrder> qryPaymentOrderPaging(QryPaymentOrderReq queryParamReq, PageInfo<ClsOrder> pageInfo) {

		logger.debug("开始查询订单付款记录信息");

		BooleanBuilder boolBuild = new BooleanBuilder();
		boolBuild.and(qClsOrder.isNotNull());
		boolBuild.and(qClsOrder.instrType.in(InstructionType.CP, InstructionType.BP));

		if(StringUtils.isNotBlank(queryParamReq.getOrderId())){
			if(queryParamReq.getOrderId().contains(",") || queryParamReq.getOrderId().contains("，")) { //订单编号支持按 , ， 分隔查询
				List<String> res = new ArrayList<>();
				String ids =queryParamReq.getOrderId().replaceAll("，", ",");
				String[] sIds = ids.split(",");
				for (String orderId : sIds) {
					boolean result=orderId.matches("[0-9]+");
					if(!result){
						RespCode.E_001.exception("非法的订单编号："+orderId);
					}
					res.add(orderId);
				}
				boolBuild.and(qClsOrder.orderId.in(res));
			} else {
				boolean result=queryParamReq.getOrderId().matches("[0-9]+");
				if(!result){
					RespCode.E_001.exception("非法的订单编号："+queryParamReq.getOrderId());
				}
				boolBuild.and(qClsOrder.orderId.eq(queryParamReq.getOrderId()));
			}
		}
		
		if (queryParamReq.getOrderType() != null) {
			boolBuild.and(qClsOrder.orderType.eq(queryParamReq.getOrderType()));
		}
		
		if (StringUtils.isNotEmpty(queryParamReq.getSendTime())) {
			String[] dates = queryParamReq.getSendTime().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			boolBuild.and(qClsOrder.sendTime.between(startDate, endDate));
		}
		if (StringUtils.isNotEmpty(queryParamReq.getRespTime())) {
			String[] dates = queryParamReq.getRespTime().split("~");
			String startStr = dates[0].trim();
			String endStr = dates[1].trim();
			Date startDate = KC.date.parse(startStr, "yyyy-MM-dd");
			Date endDate = KC.date.parse(endStr, "yyyy-MM-dd");
			boolBuild.and(qClsOrder.respTime.between(startDate, endDate));
		}
		
		if (queryParamReq.getInstructionType() != null) {
			boolBuild.and(qClsOrder.instrType.eq(queryParamReq.getInstructionType()));
		}

		if (queryParamReq.getOrderStatus() != null) {
			boolBuild.and(qClsOrder.orderStatus.eq(queryParamReq.getOrderStatus()));
		}

		if (StringUtils.isNotEmpty(queryParamReq.getContrNo())) {
			boolBuild.and(qClsOrder.loanAcctNo.eq(queryParamReq.getContrNo()));
		}

		if (StringUtils.isNotEmpty(queryParamReq.getRespCode())) {
			boolBuild.and(qClsOrder.respCode.eq(queryParamReq.getRespCode()));
		}

		return QueryDslJpaBuilder.getBuilder(em).selectFrom(qClsOrder)
								.where(boolBuild).order(qClsOrder.setupDate.desc())
								.fetchPage(pageInfo);
	}
}
