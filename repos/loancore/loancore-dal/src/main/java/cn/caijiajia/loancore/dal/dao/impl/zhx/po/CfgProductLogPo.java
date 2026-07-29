package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;

/**
 * <pre>
 * 产品配置日志表
 * </pre>
 * Created by wangtaotao on 2024/8/19.
 */
@Getter
@Setter
@ToString
@Table(name = "cfg_product_log")
public class CfgProductLogPo extends BasePo {
    /**
     * 产品code
     */
    private String productCode;
    /**
     * 产品名称
     */
    private String productName;
    /**
     * 产品描述
     */
    private String productDescription;
    /**
     * 产品类型
     */
    private String productType;
    /**
     * 产品状态
     */
    private String productStatus;
    /**
     * 产品版本号
     */
    private int productVersion;
    /**
     * 产品变更号
     */
    private String productChangeNo;
    /**
     * 产品属性
     */
    private String productAttribute;
}
