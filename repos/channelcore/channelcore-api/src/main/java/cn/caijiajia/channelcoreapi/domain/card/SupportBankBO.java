package cn.caijiajia.channelcoreapi.domain.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 支持的银行卡列表
 *
 * @author 黄士民
 * @date 2025/2/11 17:33
 */
@Getter
@Setter
@ToString
public class SupportBankBO {

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;
}
