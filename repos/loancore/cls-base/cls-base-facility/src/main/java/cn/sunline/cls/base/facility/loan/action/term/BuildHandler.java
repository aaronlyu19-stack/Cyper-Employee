package cn.sunline.cls.base.facility.loan.action.term;

import static cn.sunline.cls.param.enums.LoanAction.*;
import static cn.sunline.cls.param.enums.RepayMethod.*;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;

import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.yer.dictionary.enums.RespCode;

@Service
public class BuildHandler {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	Map<String, ITermBuilder> builderMap;
	
	public ITermBuilder getTermBuilder(RepayMethod repayMethod, LoanAction action) {
		return this.getTermBuilder(repayMethod, action, null);
	}
	
	public ITermBuilder getTermBuilder(RepayMethod repayMethod, LoanAction action, String builderBeanName) {
		if(StringUtils.isBlank(builderBeanName)) {
			builderBeanName = getDefaultBuilderBeanName(repayMethod, action, builderBeanName);
			logger.debug("默认builderBean[{}]处理term构建", builderBeanName);
		} else {
			logger.debug("指定builderBean[{}]处理term构建", builderBeanName);
		}
		ITermBuilder builder = builderMap.get(builderBeanName);
		if(builder == null) {
			RespCode.E_010.exception();
		}
		return builder;
	}
	
	/**
	 * 指定builderBeanName获取termBuilder
	 * 
	 * @param builderBeanName
	 * @return
	 */
	public ITermBuilder getTermBuilder(String builderBeanName) {
		return this.getTermBuilder(null, null, builderBeanName);
	}
	
	private String getDefaultBuilderBeanName(RepayMethod method, LoanAction action, String builderBeanName) {
		return defaultBuilderBeanNameMap.get(method, action);
	}
	
	/**
	 * 默认提供服务的beanName
	 */
	public static final Table<RepayMethod, LoanAction, String> defaultBuilderBeanNameMap =  new ImmutableTable.Builder<RepayMethod, LoanAction, String>()
			// 等额本息
			.put(AI, A, "termBuilderAI")
			.put(AI, C, "termBuilderAI")
			.put(AI, E, "termBuilderAI")
			.put(AI, R, "termBuilderAI")
			.put(AI, S, "termBuilderW")
			.put(AI, P, "termBuilderW")
			.put(AI, K, "termBuilderAI")
			.put(AI, T, "termBuilderW")
			.put(AI, W, "termBuilderW")

			// 等额本金
			.put(AP, A, "termBuilderAP")
			.put(AP, C, "termBuilderAP")
			.put(AP, E, "termBuilderAP")
			.put(AP, R, "termBuilderAP")
			.put(AP, S, "termBuilderW")
			.put(AP, P, "termBuilderW")
			.put(AP, K, "termBuilderAP")
			.put(AP, T, "termBuilderW")
			.put(AP, W, "termBuilderW")
			
			// 一次性还本付息
			.put(OT, A, "termBuilderOT")
			.put(OT, R, "termBuilderOT")
			.put(OT, S, "termBuilderW")
			.put(OT, P, "termBuilderW")
			.put(OT, K, "termBuilderOT")
			.put(OT, T, "termBuilderW")
			.put(OT, W, "termBuilderW")
			
			// 先息后本
			.put(IF, A, "termBuilderIF")
			.put(IF, C, "termBuilderIF")
			.put(IF, E, "termBuilderIF")
			.put(IF, R, "termBuilderIF")
			.put(IF, S, "termBuilderW")
			.put(IF, P, "termBuilderW")
			.put(IF, K, "termBuilderIF")
			.put(IF, T, "termBuilderW")
			.put(IF, W, "termBuilderW")

			// 分期还本
			.put(PP, A, "termBuilderPP")
			.put(PP, R, "termBuilderPP")
			.put(PP, S, "termBuilderW")
			.put(PP, T, "termBuilderW")
			.put(PP, W, "termBuilderW")
			
			.build();
}
