package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 账务配置日志DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CfgLoanLogDO extends BaseDO {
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
     * 描述
     */
    private String description;
    /**
     * 状态
     */
    private String status;
    /**
     * 配置版本号
     */
    private int cfgVersion;
    /**
     * 配置变更号
     */
    private String changeNo;
    /**
     * 产品属性
     */
    private String attribute;
}
