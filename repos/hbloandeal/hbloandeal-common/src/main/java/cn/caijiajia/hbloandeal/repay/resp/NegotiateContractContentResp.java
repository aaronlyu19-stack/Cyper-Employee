package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 协商还款协议富文本
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateContractContentResp {
    @ApiModelProperty("协商还款协议富文本")
    private String contractContent;
}
