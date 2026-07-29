package cn.sunline.cls.own.batch.penAcru;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.OrderStatus;

/**
 * 数禾还款撤销罚息补记
 * 
 * @author mast
 */
public class R5000PenAcru<INFO> extends DBLargeReader<String, List<LoanInfo>> {

	@Autowired
	private PenAcruService penAcruService;

	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	private QClsOrder qClsOrder = QClsOrder.clsOrder;



	//根据撤销订单处理，每一笔撤销操作提交一次，一个借据可能撤销多次，避免乐观锁。
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		Date bizDate = batchFacility.getSystemStatus().getBizDate();
		JPAQuery<String> orderIdList = new JPAQueryFactory(em).select(qClsOrder.orderId)
				.from(qClsOrder)
				.where(qClsOrder.updatedAt.gt(bizDate)
						, qClsOrder.orderStatus.eq(OrderStatus.C)
						, qClsOrder.org.eq(KC.threadLocal.getCurrentOrg())
						, qClsOrder.setupDate.eq(batchFacility.getSystemStatus().getBizDate())
						);
		return orderIdList;
	}


	@Override
	protected List<LoanInfo> loadItemByKey(String key) {
		return penAcruService.loadItemByKey(key);
	}




}
