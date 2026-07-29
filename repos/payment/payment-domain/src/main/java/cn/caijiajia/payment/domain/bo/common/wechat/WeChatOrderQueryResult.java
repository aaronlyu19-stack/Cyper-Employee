package cn.caijiajia.payment.domain.bo.common.wechat;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by LiLinZhi on 2017/12/22.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatOrderQueryResult {
    private TransResultStatus resultStatus;
    private String code;
    private String message;
    private String outTradeNo;
    private String openId;
}
