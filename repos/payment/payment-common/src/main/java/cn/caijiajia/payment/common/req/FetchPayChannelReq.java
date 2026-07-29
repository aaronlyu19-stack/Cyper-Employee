package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2019/10/23 15:47
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FetchPayChannelReq {
  private  boolean onlyFetchContractPayChannel;
  private  boolean onlyFetchEnabledChannel;
}
