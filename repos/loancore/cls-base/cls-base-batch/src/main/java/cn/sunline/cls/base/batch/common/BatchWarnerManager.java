package cn.sunline.cls.base.batch.common;

import cn.sunline.cls.infrastructure.shared.model.ClsBatchWarning;
import cn.sunline.common.enums.Indicator;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;

 /**
 * 记录批量过程中警告信息
 *
 * @author liruilin
 */
@Service
public class BatchWarnerManager {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	public void saveWarning(Date batchDate, String org, String contrNo, String billNo, String memo) {
		ClsBatchWarning warning = new ClsBatchWarning();
		warning.setOrg(org);
		warning.setBatchDate(batchDate);
		warning.setLoanAcctNo(contrNo);
		warning.setBillNo(billNo);
		warning.setMemo(memo);
		warning.setIsFix(Indicator.N);
		em.persist(warning);
	}
}
