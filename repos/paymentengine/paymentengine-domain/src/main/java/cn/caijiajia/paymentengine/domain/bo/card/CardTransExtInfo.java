package cn.caijiajia.paymentengine.domain.bo.card;

import com.alibaba.fastjson.JSON;
import lombok.*;

/**
 * @description: 交易表扩展信息对象
 * @author: wuqingwu
 * @create: 2021/12/13 17:30
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardTransExtInfo {



    /**
     * bizFlow流程流水号
     */
    private String bizControlSerial;

    public static CardTransExtInfo deepClone(CardTransExtInfo extInfo) {
        if (extInfo == null) {
            return CardTransExtInfo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), CardTransExtInfo.class);
    }
}
