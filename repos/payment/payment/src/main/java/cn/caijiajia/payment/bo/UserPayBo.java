package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.TransLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by chencheng on 2017/8/3.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPayBo {
    private TransResult transResult;
    private TransLog transLog;
    private CardBinBo bankInfo;
    private String merchId;
    private UserPayForm form;

    /**
     * 还款请求（form）中cardNo绑定的手机号
     */
    private String mobile;
    /**
     * 专用于通联
     */
    private Boolean isShare;
    /**
     * 当前用于宝付，连连协议支付
     */
    private ShareInfo shareInfo;
    private Map<String, Object> response;
}
