package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GetPayChannelAccountInfoOutput {

    private List<PayChannelMerchIdInfoCacheBo> payChannelMerchIdInfoCacheBoList;

}
