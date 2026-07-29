package cn.caijiajia.payment.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 后期需统计外部使用情况，待废弃
 *
 * @Auther: houjun
 * @Date: 2019/10/28 19:55
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@Deprecated
public class TransLogDom {

    private String uid;
    private String bizSerial;
    private Date merchDate;
    private String name;
    private String cardNo;
    private String thirdPartyChannel;
    private String thirdPartyMerchId;

}
