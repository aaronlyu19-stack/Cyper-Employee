package cn.sunline.cls.param.sdk;

import java.util.Map;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.sunline.cls.param.def.*;

@AppConf
public class ParameterConf {
	
	public static String [] keys  = {
			"cn.sunline.cls.param.def.ProductGroup",
			"cn.sunline.cls.param.def.Product",
			"cn.sunline.cls.param.def.ProductSub",
			"cn.sunline.cls.param.def.BlockCode",
			"cn.sunline.cls.param.def.BillingDate",
			"cn.sunline.cls.param.def.HierarchyTable",
			"cn.sunline.cls.param.def.OmnibusFee"
	};
	
	/**
	 * 产品组
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.ProductGroup")
    private Map<String, ProductGroup> productGroups;
	
	/**
	 * 产品
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.Product")
    private Map<String, Product> products;
	
	/**
	 * 子产品
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.ProductSub")
    private Map<String, ProductSub> productSubs;
	
	/**
	 * 锁定码
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.BlockCode")
    private Map<String, BlockCode> blockCodes;
	
	/**
	 * 账单日
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.BillingDate")
    private Map<String, BillingDate> billingDates;
	
	/**
	 * 还款冲销
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.HierarchyTable")
    private Map<String, HierarchyTable> hierarchyTables;

	/**
	 * 息费配置
	 */
	@ConfElement(name = "cn.sunline.cls.param.def.OmnibusFee")
	private Map<String, OmnibusFee> omnibusFees;
	
	public Map<String, ProductGroup> getProductGroups() {
		return productGroups;
	}

	public Map<String, Product> getProducts() {
		return products;
	}

	public Map<String, ProductSub> getProductSubs() {
		return productSubs;
	}

	public Map<String, BlockCode> getBlockCodes() {
		return blockCodes;
	}
	
	public Map<String, BillingDate> getBillingDates() {
		return billingDates;
	}

	public Map<String, HierarchyTable> getHierarchyTables() {
		return hierarchyTables;
	}

	public Map<String, OmnibusFee> getOmnibusFees() {
		return omnibusFees;
	}

}
