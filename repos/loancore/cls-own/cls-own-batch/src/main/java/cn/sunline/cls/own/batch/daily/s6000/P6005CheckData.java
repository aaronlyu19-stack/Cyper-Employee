package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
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
public class P6005CheckData implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ParamManager paramService;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;
	
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if (logger.isDebugEnabled()) {
				logger.debug("数据检查");
				logger.debug("contrNo -------------- " + info.getContr().getLoanAcctNo());
				logger.debug("billNo --------------- " + info.getLoan().getLoanAcctNo());
			}
			
			try{
				// 校验参数
				paramService.loadProdParam(info.getLoan().getProductCd(), info.getLoan().getProductSubCd() , info);
				
				// 校验关键数据不能为空
				
				
				// 借据余额校对
				
				
				// 期供余额校对
				
				
				// 本金校对
				
			}catch (Exception e) {
				logger.error("数据检查作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		p6000EntityUtil.flushEntity();
		return line;
		
	}
}
