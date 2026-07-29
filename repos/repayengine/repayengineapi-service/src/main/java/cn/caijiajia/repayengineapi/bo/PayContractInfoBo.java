package cn.caijiajia.repayengineapi.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 扣款协议信息
 *
 * @author: wuqingwu
 * @create: 2025/05/27 14:03
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayContractInfoBo {

    /**
     * 协议号
     */
    private String contractNo;
    /**
     * 渠道
     */
    private String payChannel;
}
