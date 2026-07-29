package cn.caijiajia.lendengine.common.req;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RerouteCheckReq {
    private Integer lendAmount;
    private Integer stage;
    private String lendCardId;
    private String repayCardId;
    private String uid;
    private String businessType;
}
