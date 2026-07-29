package cn.sunline.cls.own.batch.daily.s6000patch;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.rpccall.ParamManager;

/**
 * 数据检查
 * 
 * @author yuyang
 */
@Component
public class P6005PatchCheckData implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ParamManager paramService;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		
		LoanInfo info = line.getLineObject();
		if (logger.isDebugEnabled()) {
			logger.debug("数据检查");
			logger.debug("contrNo -------------- " + info.getContr().getLoanAcctNo());
			logger.debug("billNo --------------- " + info.getLoan().getLoanAcctNo());
		}
		
		try{
			// 校验参数
			paramService.loadProdParam(info.getLoan().getProductCd(), info.getLoan().getProductSubCd() , info);
			
		}catch (Exception e) {
			logger.error("数据检查作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
		
	}
}
