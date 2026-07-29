package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SmsLogReq {
    /**
     * 发件人号码
     */
    private String smsPhone;
    /**
     * 发送时间
     */
    private String smsTime;
    /**
     * 发送方 接受或者发送
     */
    private String smsDirection;
    /**
     * 短信内容
     */
    private String smsContent;

}
