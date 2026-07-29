package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-11-22 下午7:48
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AppPayRefundResultReq {

    private String bizSerial;

}
