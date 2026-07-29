package cn.sunline.cls.base.facility.loan.xfr;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.param.enums.TermType;
import cn.sunline.common.exception.ProcessException;

/**
 * 根据期供类型选择不同的xfr对象
 * 
 * @author yuyang
 */
@Component
public class TransferFactory{
	
	@Autowired
	private TransferQ xfrQ;
	
	
	public Transfer defineXfr(TermType termType){
		switch(termType){
		case L:
			return null;
		case Q:
			return xfrQ;
		default:
			throw new ProcessException("期供类型异常: " +termType);
		}
	}
	
}

