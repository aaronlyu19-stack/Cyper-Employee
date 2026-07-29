package cn.caijiajia.customercenter.operation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述：系统交互配置BO
 *
 * @author 刘豪
 * @date 2024/5/8 14:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SysConfBo {
    /**
     * host
     */
    private String host;
    /**
     * bpm链接配置
     */
    private String bpmUrl;

    /**
     * 是否同一VPC,还呗使用，不用再绕公网处理
     */
    private Boolean localVpc = true;

}
