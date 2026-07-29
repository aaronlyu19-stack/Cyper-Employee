package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EnjoyPayAuditLimit {
    //是否过审
    private boolean auditStatus;

    //还享花额度
    private Integer enjoyPayAmount;

}
