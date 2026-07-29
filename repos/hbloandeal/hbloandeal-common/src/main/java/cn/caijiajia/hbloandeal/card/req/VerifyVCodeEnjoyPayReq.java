package cn.caijiajia.hbloandeal.card.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyVCodeEnjoyPayReq {
    /**
     * 动码 token<br/>
     * NOT NULL
     */
    @NotNull(message = "seqNo 不能为空")
    private String seqNo;
    /**
     * 动码<br/>
     * NOT NULL
     */
    @NotNull(message = "vcode 不能为空")
    private String vcode;

    private String cardNo;

    private String bankSource;
}
