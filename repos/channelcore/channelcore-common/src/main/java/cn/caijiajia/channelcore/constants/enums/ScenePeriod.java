package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ScenePeriod {

    CREDIT_BANK_B("资方授信前"),
    CREDIT_BANK_AS("资方授信成功后"),
    CREDIT_BANK_AF("资方授信失败后"),
    LEND_BANK_AS("资方放款成功后"),
    LEND_BANK_AF("资方放款失败后"),
    CREDIT_PRODUCT("假小贷放款后");
    private String desc;

}
