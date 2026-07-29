package cn.caijiajia.paymentengine.domain.bo.card;

import com.alibaba.fastjson.JSON;
import lombok.*;

/**
 * @description: 验证表扩展信息
 * @author: wuqingwu
 * @create: 2021/12/07 15:23
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyExtInfo {
    /**
     * 是否设为数禾默认卡
     */
    private boolean paymentDefaultCard;

    /**
     * 是否设为资方默认卡
     */
    private boolean dockingDefaultCard;

    private Boolean paymentSendVcodeForFailed;

    private String bizControlSerial;

    public static VerifyExtInfo deepClone(VerifyExtInfo extInfo) {
        if (extInfo == null) {
            return VerifyExtInfo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), VerifyExtInfo.class);
    }
}
