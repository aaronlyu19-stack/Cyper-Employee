package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OpenAccountReq {

    private String accountType;

    private boolean needVerifyVcode;

    private String bxSeqNo;

    private String weSeqNo;

    private String mobile;

    private String vcode;

    private String cardId;

    @ApiModelProperty("开户类型")
    private String openAccountType;
}
