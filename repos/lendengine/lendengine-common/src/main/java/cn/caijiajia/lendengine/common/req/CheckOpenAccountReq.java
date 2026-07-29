package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckOpenAccountReq extends LendBaseReq{

    private String token;

    private String loanLifeToken;

    private Integer stage;

    private String lendCardId;

    private String sessionId;

    private String mobile;

}
