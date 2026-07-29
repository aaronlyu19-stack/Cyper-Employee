package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;

/**
 * <pre>
 * 参数片配置日志表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Getter
@Setter
@ToString
@Table(name = "cfg_parameter_log")
public class CfgParameterLogPo extends BasePo {

    /**
     * 参数编号
     */
    private String parameterNo;
    /**
     * 参数名称
     */
    private String parameterName;
    /**
     * 参数描述
     */
    private String parameterDescription;
    /**
     * 参数类型
     */
    private String parameterType;
    /**
     * 状态
     */
    private String parameterStatus;
    /**
     * 参数版本号
     */
    private int parameterVersion;
    /**
     * 参数变更号
     */
    private String parameterChangeNo;
    /**
     * 参数属性
     */
    private String parameterAttribute;
}
