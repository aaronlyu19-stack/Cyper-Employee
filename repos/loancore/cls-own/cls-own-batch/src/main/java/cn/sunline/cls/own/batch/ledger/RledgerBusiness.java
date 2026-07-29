package cn.sunline.cls.own.batch.ledger;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanLog;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;

/**
 * 查询台账记录表
 * 
 * @author huyc
 */
public class RledgerBusiness extends DBLargeReader<String, LedgerRecItem> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsLoanLog clsLoanLog = QClsLoanLog.clsLoanLog;


	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		logger.debug("batchDate ------------" + KC.date.format(batchFacility.getSystemStatus().getBizDate(), KC.datetimePattern.DATE));
//		return new JPAQueryFactory(em).select(clsLoanLog.billNo).from(clsLoanLog).where(clsLoanLog.adjustStatus.isNull().or(clsLoanLog.adjustStatus.ne("S"))).groupBy(clsLoanLog.billNo);
		return new JPAQueryFactory(em).select(clsLoanLog.billNo).from(clsLoanLog).where(clsLoanLog.adjustStatus.eq("F")).groupBy(clsLoanLog.billNo); //20201109,修改读取loanLog的adjustStatus为F的数据

	}

	@Override
	protected LedgerRecItem loadItemByKey(String key) {
		LedgerRecItem item = new LedgerRecItem();
		List<ClsLoanLog> unLedgerList=new JPAQueryFactory(em).select(clsLoanLog).from(clsLoanLog).where(clsLoanLog.billNo.eq(key).and(clsLoanLog.adjustStatus.eq("F"))).orderBy(clsLoanLog.eventId.asc()).fetch();
//		List<ClsLoanLog> failLedgerList=new JPAQueryFactory(em).select(clsLoanLog).from(clsLoanLog).where(clsLoanLog.billNo.eq(key).and(clsLoanLog.adjustStatus.eq("F"))).orderBy(clsLoanLog.eventId.asc()).fetch();
		
		item.setBillNo(key);

		// 过滤数据修复事件
		if (CollectionUtils.isNotEmpty(unLedgerList)) {
			List<ClsLoanLog> repairLedgerList = unLedgerList.stream().filter(l -> l.getAdjustType().isDataRepair()).collect(Collectors.toList());
			item.setRepairLedgerList(repairLedgerList);
			unLedgerList = unLedgerList.stream().filter(l -> !l.getAdjustType().isDataRepair()).collect(Collectors.toList());
		}

		Date failTime = DateUtils.addHours(new Date(), -1);
		boolean match = unLedgerList.stream().anyMatch(it -> it.getCreatedAt().compareTo(failTime) < 0);
		if(match){
		  item.setFailLedgerList(unLedgerList);
		}else{
		  item.setUnLedgerList(unLedgerList);
		}
//		item.setUnLedgerList(unLedgerList);
//		item.setFailLedgerList(failLedgerList);
		return item;
	}
}
