package cn.caijiajia.customercenter.card.bo;

import cn.caijiajia.customercenter.card.po.Card;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 绑定渠道变更发送消息参数
 *
 * @author 黄昊
 * @date 2024/5/8 4:02 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BindChannelsSendMsgParamsBo {

    /**
     * 变更的渠道
     */
    private String changeChannel;

    /**
     * 数据来源
     */
    private String dataSource;

    /**
     * 卡信息
     */
    private Card card;

    /**
     * 银行名称
     */
    private String bankName;

}
