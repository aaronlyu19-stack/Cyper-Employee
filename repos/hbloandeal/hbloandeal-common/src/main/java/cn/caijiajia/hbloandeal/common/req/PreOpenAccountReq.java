package cn.caijiajia.hbloandeal.common.req;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreOpenAccountReq {

    private String accountType;

    private String mobile;

}
