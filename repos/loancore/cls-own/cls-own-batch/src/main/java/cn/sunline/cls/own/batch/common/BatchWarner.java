package cn.sunline.cls.own.batch.common;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.batch.common.BatchWarnerManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

/**
 * 记录批量过程中警告信息
 * @author liruilin
 *
 */
@Service
public class BatchWarner {
	
	@Autowired
	private BatchWarnerManager batchWarnerManager;
	
	public void saveWarning(Date batchDate, ClsLoan loan, String memo){
		batchWarnerManager.saveWarning(batchDate, loan.getOrg(), loan.getLoanAcctNo(), loan.getBillNo(), memo);
	}
	
}
