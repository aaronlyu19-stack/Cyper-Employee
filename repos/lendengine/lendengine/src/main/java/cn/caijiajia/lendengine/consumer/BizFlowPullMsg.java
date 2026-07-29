package cn.caijiajia.lendengine.consumer;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * bizflow拉起消息
 *
 * @author 付晓飞
 * @date 2025/7/18 18:30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BizFlowPullMsg {

    /**
     * 流水号
     */
    private String bizSerial;

    /**
     * bizKey
     */
    private String bizKey;

    /**
     * 创建时间
     */
    private Date createTime;

    public static BizFlowPullMsg of(String bizSerial, String bizKey) {
        return new BizFlowPullMsg(bizSerial, bizKey, new Date());
    }

}
