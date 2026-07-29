package cn.sunline.cls.base.facility.loan.action.term;

import java.util.Map;

import org.springframework.stereotype.Service;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.MapBuilder;
import cn.sunline.common.enums.Indicator;

@Service
public class BuildBeanNameHolder {
//	private Logger logger = LoggerFactory.getLogger(getClass());
	
	/**
	 * 按实际天数计算利息
	 * 
	 * @param method
	 * @param product
	 * @return
	 */
	public String getBeanNameByActualDaysInt(RepayMethod method, Product product) {
		String key = "";
		if(product.isActualDaysInterestMap !=null){
			Indicator isActualDaysInterest = product.isActualDaysInterestMap.get(method);
			if(isActualDaysInterest!=null && isActualDaysInterest.getBooleanValue()){
				key = method+"ActualDaysInt";
			}
		}
		return beanNameMap.get(key);
	}
	
	
	public static Map<String, String> beanNameMap;
	static {
		beanNameMap = new MapBuilder<String, String>()
				.add("APActualDaysInt", "termBuilderAPActualDaysInt")
				.add("IFActualDaysInt", "termBuilderIFActualDaysInt")
				.add("OTActualDaysInt", "termBuilderOTActualDaysInt")
				.build();
	}
}
