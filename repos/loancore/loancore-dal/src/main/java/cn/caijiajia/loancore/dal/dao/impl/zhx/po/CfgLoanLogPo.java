package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;

/**
 * <pre>
 * 账务配置日记表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Getter
@Setter
@ToString
@Table(name = "cfg_loan_log")
public class CfgLoanLogPo extends BasePo {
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
