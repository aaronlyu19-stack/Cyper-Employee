package cn.caijiajia.customercenter.base.msg;

import cn.caijiajia.customercenter.base.enums.CardTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 移除卡绑定渠道消息
 *
 * @author 黄昊
 * @date 2024/5/2 3:28 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoveCardBindChannelMsg {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 卡绑定渠道
     */
    private String cardBindChannel;

    /**
     * 数据来源
     */
    private String dataSource;
    /**
     * 移除时间
     */
    private Date removeAt;

}
