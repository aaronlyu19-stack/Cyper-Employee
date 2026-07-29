package cn.caijiajia.payment.bo.channelcommon;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ThirdPartyChannelBo {

    private ThirdPartyChannel thirdPartyChannel;

    private String creditCardKey;

    private String extraKey;
}
