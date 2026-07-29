package cn.sunline.cls.param.def;

import java.io.Serializable;
import java.util.Map;

import cn.sunline.cls.param.enums.ApprovalStatus;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 产品组定义
 * 
 * @author yuyang
 */
public class ProductGroup implements Serializable {
	private static final long serialVersionUID = 1L;
	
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
	
	
	
	/******************** 账单制 **********************/
	
	/**
	 * 账单日规则
	 * key: uid首位
	 * val: stmtDay|pmtDueDay
	 */
	@PropertyInfo(name="账单日规则", length=2)
	public Map<String, String> stmtRuleMap;
	
	
	
	/******************** 产品列表 ********************/
	
	/**
	 * 产品列表
	 * key - productCd
	 * val - description
	 */
	@PropertyInfo(name = "产品列表", length = 40)
	public Map<String, String> productMap;


    /******************** bpm相关 ********************/
    @PropertyInfo(name = "审批状态", length = 2)
	private ApprovalStatus approvalStatus;

	@PropertyInfo(name = "审批订单号",length = 100)
    private String orderNo ;

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(ApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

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

	public Map<String, String> getProductMap() {
		return productMap;
	}

	public void setProductMap(Map<String, String> productMap) {
		this.productMap = productMap;
	}

	public ProductGroupType getProductGroupType() {
		return productGroupType;
	}

	public void setProductGroupType(ProductGroupType productGroupType) {
		this.productGroupType = productGroupType;
	}

	public Map<String, String> getStmtRuleMap() {
		return stmtRuleMap;
	}

	public void setStmtRuleMap(Map<String, String> stmtRuleMap) {
		this.stmtRuleMap = stmtRuleMap;
	}
	
	
}
