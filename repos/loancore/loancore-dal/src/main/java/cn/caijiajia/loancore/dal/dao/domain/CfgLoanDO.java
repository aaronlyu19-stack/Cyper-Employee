package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 账务配置DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CfgLoanDO extends BaseDO {
    /**
     * 产品code
     */
    private String productCode;
    /**
     * 资金包ID
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 账务配置描述
     */
    private String description;
    /**
     * 账务配置状态
     */
    private String status;
    /**
     * 配置版本号
     */
    private int cfgVersion;
    /**
     * 账务配置变更号
     */
    private String changeNo;
    /**
     * 账务配置属性
     */
    private String attribute;
}
