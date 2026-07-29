package cn.sunline.cls.own.batch.daily.s8000;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsAcct;

/**
 * 溢缴款账户日终处理
 * 
 * @author gaomeiling
 */
@Component
public class P8000Deposit implements ItemProcessor<LineItem<ClsAcct>, ClsAcct> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	QClsAcct qClsAcct = QClsAcct.clsAcct;

	@Override
	public ClsAcct process(LineItem<ClsAcct> item) throws Exception {
		ClsAcct clsAcct = item.getLineObject();
		logger.info("**********溢缴款账户日终批量Process**********id{}",clsAcct.getId());
		clsAcct.setLastEndBal(clsAcct.getCurrBal());
		em.merge(clsAcct);
		return clsAcct;
	}

}
