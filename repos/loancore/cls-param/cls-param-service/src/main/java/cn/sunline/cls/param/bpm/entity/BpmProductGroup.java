package cn.sunline.cls.param.bpm.entity;

import java.io.Serializable;

import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 产品组定义
 * 
 * @author yuyang
 */
public class BpmProductGroup implements Serializable {

	/******************** 基础信息 ********************/
	
	/**
	 * 产品组代码
	 */
	@PropertyInfo(name = "产品组代码", length = 12)
	public String productGroupCd;
	
	/**
	 * 产品组名称
	 */
	@PropertyInfo(name = "产品组名称", length = 40)
	public String productGroupName;
	
	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 40)
	public String description;
	
	/**
	 * 产品组类型
	 */
	@PropertyInfo(name = "产品组类型", length = 1)
	public ProductGroupType	 productGroupType;


    public String getProductGroupCd() {
        return productGroupCd;
    }

    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
    }

    public String getProductGroupName() {
        return productGroupName;
    }

    public void setProductGroupName(String productGroupName) {
        this.productGroupName = productGroupName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProductGroupType getProductGroupType() {
        return productGroupType;
    }

    public void setProductGroupType(ProductGroupType productGroupType) {
        this.productGroupType = productGroupType;
    }

    @Override
    public String toString() {
        return "BpmProductGroup{" +
                "productGroupCd='" + productGroupCd + '\'' +
                ", productGroupName='" + productGroupName + '\'' +
                ", description='" + description + '\'' +
                ", productGroupType=" + productGroupType +
                '}';
    }
}
