package cn.caijiajia.fundcore.feign.obtiandata.req;

import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;


@Getter @Setter
public class GetAccountReq {

    private String businessTypes;
    private Integer productId;
    private Integer groupId;
    @NotEmpty
    private String uid;
    private String product;
    private Boolean addUpLimit;
}
