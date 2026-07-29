package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.ClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.QClsLedgerSeq;

/**
 * 数据迁移  ClsLedgerSeq
 * @author admin
 *
 */
public class PDtClsLedgerSeq implements ItemProcessor<LineItem<CasSGrayscaleClsLedgerSeq>, CasSGrayscaleClsLedgerSeq> { 
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsLedgerSeq process(LineItem<CasSGrayscaleClsLedgerSeq> line) throws Exception {
		CasSGrayscaleClsLedgerSeq casLedgerSeq = line.getLineObject();
		logger.debug("ClsLedgerSeq迁移，Evt_id --------------- " + casLedgerSeq.getEvt_id());
		
		QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;
		ClsLedgerSeq clsLedgerSeq = new JPAQueryFactory(clsEm).select(qClsLedgerSeq).from(qClsLedgerSeq).where(qClsLedgerSeq.eventId.eq(casLedgerSeq.getEvt_id())).fetchOne();
		ClsLedgerSeq ledgerSeq  = new ClsLedgerSeq();
		if(null != clsLedgerSeq){
			ledgerSeq = clsLedgerSeq;
		}
		ledgerSeq.setBillNo(casLedgerSeq.getBil_no());
		ledgerSeq.setEventId(casLedgerSeq.getEvt_id());
		ledgerSeq.setCreatedAt(casLedgerSeq.getCrt_at());
		ledgerSeq.setCreatedBy("MIGRATION");
		ledgerSeq.setUpdatedAt(casLedgerSeq.getUpd_at());
		ledgerSeq.setUpdatedBy("MIGRATION");
		
		clsEm.persist(ledgerSeq);

		return null;
	}
}
