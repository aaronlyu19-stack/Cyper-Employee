package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;

import java.util.Map;

public class WithdrawItem {
	
	
	private Product product;
	
	private Map<String, ProductSub> productSubs;

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	public Map<String, ProductSub> getProductSubs() {
		return productSubs;
	}


	public void setProductSubs(Map<String, ProductSub> productSubs) {
		this.productSubs = productSubs;
	}
	
	

}
