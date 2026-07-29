package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 银行卡类型
 * @author: wuqingwu
 * @create: 2025/02/18 17:26
 */
@Getter
@AllArgsConstructor
public enum CardTypeEnum {

    CREDIT("信用卡"),
    DEBIT("借记卡");

    private String desc;
}
