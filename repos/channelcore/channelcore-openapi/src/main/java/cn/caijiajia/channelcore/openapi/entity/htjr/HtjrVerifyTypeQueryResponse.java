package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 鉴权方式查询响应
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HtjrVerifyTypeQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 6016436888434279792L;
    /**
     * 验证状态
     * PASS：直接发起借款、还款
     * REFUSE：不允许借款、还款
     * VERIFY：鉴权后后可借款、还款
     */
    private String result;

    /**
     * 验证列表
     * FACE_CHECK	活体
     * ID_CARD_OCR	身份证OCR
     * PWD	OPPO支付密码验证
     * SMS	合作方验短
     * BASICINFO_FILL	基础信息填写
     * AGREEMENT	征信授权
     * AGREEMENT_COMMON	通用征信授权
     * SMS_BANK_CARD	二次绑卡验短
     * PASS	直接发起借款、还款
     * REFUSE	不允许借款、还款
     * VERIFY	鉴权后后可借款、还款
     */
    private List<String> verifyList;

    /**
     * 验证描述
     */
    private String resultDetail;

}
