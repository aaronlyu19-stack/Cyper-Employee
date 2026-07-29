package cn.caijiajia.payment.domain.bo.common.channel;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetMerchSerialInput {

    private ThirdPartyChannel thirdPartyChannel;

    private ThirdPartyChannel realChannel;

    private String merchId;

}
