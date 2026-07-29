package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 参数片配置日志DO
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CfgParameterLogDO extends BaseDO {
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
    private Integer parameterVersion;
    /**
     * 参数变更号
     */
    private String parameterChangeNo;
    /**
     * 参数属性
     */
    private String parameterAttribute;
}
