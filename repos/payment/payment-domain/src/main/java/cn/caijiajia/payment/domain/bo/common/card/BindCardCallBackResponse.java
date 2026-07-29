package cn.caijiajia.payment.domain.bo.common.card;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

/**
 * 绑卡交易回调响应
 *
 * @version 1.0.0
 * @date 2021/11/2
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BindCardCallBackResponse {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 回调通知结果
     */
    private BindCardSignResultBo bindCardSignResult;

    /**
     * 回调成功 code
     */
    private static final Integer REPONSE_SUCCESS_CODE = 10000;

    /**
     * 回调失败 code
     */
    private static final Integer REPONSE_FAILED_CODE = 50000;

    /**
     * 回调交易不存在
     */
    private static final Integer REPONSE_NOT_FOUND_CODE = 99999;

    /**
     * 回调成功默认描述
     */
    private static final String REPONSE_SUCCESS_DEFAULT_DESC = "成功";

    /**
     * 回调失败默认描述
     */
    private static final String REPONSE_FAILED_DEFAULT_DESC = "失败";

    /**
     * 回调交易不存在默认描述
     */
    private static final String REPONSE_NOT_FOUND_DEFAULT_DESC = "交易不存在";

    /**
     * 回调响应 code
     */
    private int reponseCode;

    /**
     * 回调响应 code 描述
     */
    private String reponseDesc;

    /**
     * 回调结果
     */
    private TransResultStatus transResultStatus;

    /**
     * 回调成功
     */
    public void initCallBackSuccess(String responseMessage) {
        setTransResultStatus(TransResultStatus.SUCCESS);
        setReponseCode(REPONSE_SUCCESS_CODE);
        setReponseDesc(responseMessage);
        if (StringUtils.isBlank(reponseDesc)) {
            setReponseDesc(REPONSE_SUCCESS_DEFAULT_DESC);
        }
    }

    /**
     * 回调失败
     */
    public void initCallBackFailed(String responseMessage) {
        setTransResultStatus(TransResultStatus.FAILED);
        setReponseCode(REPONSE_FAILED_CODE);
        setReponseDesc(responseMessage);
        if (StringUtils.isBlank(reponseDesc)) {
            setReponseDesc(REPONSE_FAILED_DEFAULT_DESC);
        }
    }

    /**
     * 回调交易不存在
     */
    public void initCallBackNotFound(String responseMessage) {
        setTransResultStatus(TransResultStatus.NOT_FOUND);
        setReponseCode(REPONSE_NOT_FOUND_CODE);
        setReponseDesc(responseMessage);
        if (StringUtils.isBlank(reponseDesc)) {
            setReponseDesc(REPONSE_NOT_FOUND_DEFAULT_DESC);
        }
    }

}
