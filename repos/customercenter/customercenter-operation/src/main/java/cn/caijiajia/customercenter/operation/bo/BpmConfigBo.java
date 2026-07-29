package cn.caijiajia.customercenter.operation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：bpm 审批参数配置
 *
 * @author 刘豪
 * @date 2024/6/3 17:08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BpmConfigBo {

    /**
     * 审批processKey
     * 客户信息模板： CUSTOMERCENTER_OPERATION_TEMPLATE
     */
    private String processKey ;
    /**
     * 产品目录Code
     */
    private String productCode;

}
