package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 产品配置日志DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CfgProductLogDO extends BaseDO {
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
