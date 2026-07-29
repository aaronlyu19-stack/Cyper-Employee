package cn.caijiajia.loancore.component.bo.common;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * 描述：担保模式映射-担保编码(清结算使用)
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/5/16
 */
@Getter
@Setter
@ToString
public class GuaranteeModelMappingBO {

    /**
     * 担保模式
     */
    private String guaranteeModel;
    /**
     * 是否再担保
     */
    private Boolean againGuarantee;
    /**
     * 是否反担保
     */
    private Boolean reverseGuarantee;
    /**
     * 担保编码
     */
    private String guaranteeCode;
    /**
     * 备注
     */
    private String remark;
}
