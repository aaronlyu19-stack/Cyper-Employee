package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 代扣关单结果
 *
 * @date 2021-09-29 15:24
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPayCloseTradeResultBo {

    /**
     * 关单结果
     */
    private TransResultStatus transResultStatus;

    /**
     * code
     */
    private String code;

    /**
     * 描述
     */
    private String message;

    /**
     * 渠道方返回code
     */
    private String thirdPartyCode;

    /**
     * 渠道方返回message
     */
    private String thirdPartyMessage;

    /**
     * 构建关单失败结果
     *
     * @param code
     * @param message
     * @param thirdPartyCode
     * @param thirdPartyMessage
     * @return
     */
    public static UserPayCloseTradeResultBo buildCloseTradeFailedResult(String code, String message, String thirdPartyCode, String thirdPartyMessage) {
        return buildCloseTradeResult(TransResultStatus.FAILED, code, message, thirdPartyCode, thirdPartyMessage);
    }

    /**
     * 关单成功结果
     *
     * @param thirdPartyCode
     * @param thirdPartyMessage
     * @return
     */
    public static UserPayCloseTradeResultBo buildCloseTradeSuccessResult(String thirdPartyCode, String thirdPartyMessage) {
        return buildCloseTradeResult(TransResultStatus.SUCCESS, BizResponseCodeEnum.BIZ_SUCCESS.getCode(), BizResponseCodeEnum.BIZ_SUCCESS.getMessage(), thirdPartyCode, thirdPartyMessage);
    }

    /**
     * 构建关单交易结果
     *
     * @param transResultStatusEnum
     * @param code
     * @param message
     * @param thirdPartyCode
     * @param thirdPartyMessage
     * @return
     */
    public static UserPayCloseTradeResultBo buildCloseTradeResult(TransResultStatus transResultStatusEnum, String code, String message, String thirdPartyCode, String thirdPartyMessage) {
        UserPayCloseTradeResultBo userPayCloseTradeResultBo = UserPayCloseTradeResultBo.builder()
                .transResultStatus(transResultStatusEnum)
                .code(code)
                .message(message)
                .build();

        if (!StringUtils.isBlank(thirdPartyCode)) {
            userPayCloseTradeResultBo.setThirdPartyCode(thirdPartyCode);
        }
        if (!StringUtils.isBlank(thirdPartyMessage)) {
            userPayCloseTradeResultBo.setThirdPartyMessage(thirdPartyMessage);
        }
        return userPayCloseTradeResultBo;
    }
}
