package cn.caijiajia.payment.common.req;

/**
 * @author GengZhuozhuo
 * @date 2020-02-09
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class QueryChannelContractStatusReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * /querySignContractInfo 查询用户签约信息接口推荐使用 cardId
     */
    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    /**
     * /querySignContractInfo 接口中使用
     */
    private String cardId;

}
