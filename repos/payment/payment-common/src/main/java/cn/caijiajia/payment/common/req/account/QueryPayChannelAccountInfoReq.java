package cn.caijiajia.payment.common.req.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryPayChannelAccountInfoReq {

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

}
