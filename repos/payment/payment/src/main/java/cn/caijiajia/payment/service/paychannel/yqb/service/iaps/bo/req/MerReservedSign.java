package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerReservedSign {
    /**
     * 签约方式
     */
    String signType;
    /**
     * 是否为平安付会员
     */
    String PAFMember;
    /**
     * 平安付会员号
     */
    String customerPAFId;
}
