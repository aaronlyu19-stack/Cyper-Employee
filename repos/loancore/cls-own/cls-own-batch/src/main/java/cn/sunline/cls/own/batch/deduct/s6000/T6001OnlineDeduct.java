package cn.sunline.cls.own.batch.deduct.s6000;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.base.facility.rpccall.PayManager;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;

public class T6001OnlineDeduct implements Tasklet{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Value("#{env[ppSendCnt]?:200}")
	private int ppSendCnt;
	
	@Value("#{env[ppSendInterval]?:1000}")
	private long ppSendInterval;
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private PayManager payManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsOrder q = QClsOrder.clsOrder;

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception{
		logger.debug("批量代扣开始，单次推送记录条数为[{}]", ppSendCnt);
//		try {
//			Thread.sleep(ppSendInterval);
//		} catch (InterruptedException e1) {
//			e1.printStackTrace();
//		}
		
		List<ClsOrder> orders = loadDeductOrder();
		
		if(orders.isEmpty()){
			logger.info("无需要代扣的订单");
			return RepeatStatus.FINISHED;
		}
		
		Date dateTime = batchFacility.getSystemStatus().getBizDateTime();
		for (ClsOrder order : orders) {
			order.setSendTime(dateTime);
		}
		try {
			payManager.deductOrders(orders);
		} catch (Exception e) {
			PayResp payResp = payManager.batchPayException(e);
			payManager.payRespSyn(payResp, orders);
		}
		return RepeatStatus.CONTINUABLE;
	}


	private List<ClsOrder> loadDeductOrder() {
		return new JPAQueryFactory(em).selectFrom(q).where(q.orderStatus.eq(OrderStatus.U), q.instrType.eq(InstructionType.BD)).limit(ppSendCnt).fetch();
	}

	public int getPpSendCnt() {
		return ppSendCnt;
	}

	public void setPpSendCnt(int ppSendCnt) {
		this.ppSendCnt = ppSendCnt;
	}

	public long getPpSendInterval() {
		return ppSendInterval;
	}

	public void setPpSendInterval(long ppSendInterval) {
		this.ppSendInterval = ppSendInterval;
	}

}
