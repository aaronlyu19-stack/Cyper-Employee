package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/8 11:16
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateRepayBatchCancelDto {

    /**
     * 成功的流水号
     */
    private List<String> successBizSerials;

    /**
     * 失败的流水号
     */
    private List<String> failBizSerials;

}
