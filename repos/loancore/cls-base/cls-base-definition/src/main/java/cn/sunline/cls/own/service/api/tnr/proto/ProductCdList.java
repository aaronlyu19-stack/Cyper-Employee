/**
 * 
 */
package cn.sunline.cls.own.service.api.tnr.proto;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author niuxiwei
 *
 */
public class ProductCdList implements Serializable {

	private static final long serialVersionUID = 5305873797095304518L;
	
	/**
	 * 产品编码
	 */
	@JsonProperty
    private String productCd;
    public void setProductCd(String productCd) {
         this.productCd = productCd;
     }
     public String getProductCd() {
         return productCd;
     }

}