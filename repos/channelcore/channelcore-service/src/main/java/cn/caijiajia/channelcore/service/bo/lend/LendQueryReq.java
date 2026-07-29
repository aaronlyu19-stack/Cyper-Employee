package cn.caijiajia.channelcore.service.bo.lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendQueryReq {

    private String uid;
    private String orderNo;

}
