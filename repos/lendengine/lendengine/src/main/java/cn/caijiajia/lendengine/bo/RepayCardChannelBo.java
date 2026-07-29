package cn.caijiajia.lendengine.bo;

import lombok.Data;

/**
 * @author handian
 * @Date 2022/5/10 16:54
 * @Description:
 */
@Data
public class RepayCardChannelBo {

    private String uid;

    /**
     * 卡号
     */
    private String cardNo;


    /**
     * 签约渠道
     */
    private String channel;


}
