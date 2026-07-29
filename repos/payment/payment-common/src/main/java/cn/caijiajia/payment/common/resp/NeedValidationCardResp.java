package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NeedValidationCardResp {

    private String uid;

    private String cardNo;

    /**
     * 是否需要协议验卡.
     * TRUE:该卡需要协议验卡,后续调用协议验卡发动码接口
     */
    private Boolean needValidCard;

    private String channel;


}
