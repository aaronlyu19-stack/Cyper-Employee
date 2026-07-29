package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.insure.common.Resp.InsureQueryResp;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendInsureBo {

    private String insureToken;

    private List<InsureQueryResp.InsureChannel> channelList;

    private String message;
}
