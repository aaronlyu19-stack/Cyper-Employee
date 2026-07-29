package cn.sunline.cls.param.sdk;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import cn.sunline.cls.param.def.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;

@Component
public class ParameterConfplusPuller implements InitializingBean {
	
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ParameterConf parameterConf;
	
	@Autowired
	private ConfClient confClient;//远程操作confplus类
	
	@Value("${spring.application.name}")
	private String application;
	
	@Value("${confplus.flag:false} ")
	private Boolean confplusEnable;
	
	
	
	@Override
	public void afterPropertiesSet() throws Exception {
		if(confplusEnable) {
			for(String key : ParameterConf.keys) {
				try {
					confClient.relateAppConfig(application, key);
				} catch (Exception e) {
					logger.error("配置关联失败",e);
				}
			}
			logger.warn("从confplus关联产品配置完成！");
		}else {
				logger.warn("没有打开confplus.flag开关，不执行confplus关联操作");
			}
		
	}
	
	@SuppressWarnings("unchecked")
	public <T extends Serializable> T queryProductParam(String key, String clazz) {
		long time1 = System.currentTimeMillis();
		T result = null;
		if(ProductGroup.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getProductGroups().get(key);
		}
		if(Product.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getProducts().get(key);
		}
		if(ProductSub.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getProductSubs().get(key);
		}
		if(BlockCode.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getBlockCodes().get(key);
		}
		if(BillingDate.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getBillingDates().get(key);
		}
		if(HierarchyTable.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getHierarchyTables().get(key);
		}
		if(OmnibusFee.class.getCanonicalName().equals(clazz)) {
			result = (T) parameterConf.getOmnibusFees().get(key);
		}
		logger.debug("查询产品工厂，key【{}】, clazz【{}】,耗时【{}】",key,clazz,System.currentTimeMillis()- time1);
		return result;
	}
	
	@SuppressWarnings("unchecked")
	public <T extends Serializable> Map<String, T> queryProductParamMap(String clazz){
		long time1 = System.currentTimeMillis();
		Map<String, T> result = null;
		if(ProductGroup.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>) parameterConf.getProductGroups();
		}
		if(Product.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getProducts();
		}
		if(ProductSub.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getProductSubs();
		}
		if(BlockCode.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getBlockCodes();
		}
		if(BillingDate.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getBillingDates();
		}
		if(HierarchyTable.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getHierarchyTables();
		}
		if(OmnibusFee.class.getCanonicalName().equals(clazz)) {
			result = (Map<String, T>)parameterConf.getOmnibusFees();
		}
		logger.debug("查询产品工厂总量, clazz【{}】,耗时【{}】",clazz,System.currentTimeMillis()- time1);
		return result;
	}
	
	@SuppressWarnings("unchecked")
	public <T extends Serializable> Map<String, T> queryProductParamMap(String key, String clazz){
		long time1 = System.currentTimeMillis();
		Map<String, T> result = null;
		if(ProductGroup.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>) parameterConf.getProductGroups();
		}
		if(Product.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getProducts();
		}
		if(ProductSub.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getProductSubs();
		}
		if(BlockCode.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getBlockCodes();
		}
		if(BillingDate.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getBillingDates();
		}
		if(HierarchyTable.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getHierarchyTables();
		}
		if(OmnibusFee.class.getCanonicalName().equals(clazz)) {
			result =  (Map<String, T>)parameterConf.getOmnibusFees();
		}
		Map<String, T> ret = new LinkedHashMap<String, T>();
		if(result != null) {
			for(String tmp : result.keySet()) {
				if(tmp.startsWith(key)) {
					ret.put(tmp,result.get(tmp));
				}
			}
		}
		logger.debug("查询产品工厂模糊匹配，key【{}】, clazz【{}】,耗时【{}】",key,clazz,System.currentTimeMillis()- time1);
		return ret;
	}

}
