package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * 还款检查结果
 *
 * @author: wuqingwu
 * @create: 2025/02/11 19:15
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayCheckResultBO extends BaseBO {

    /**
     * 检查是否通过
     */
    private Boolean checkResult;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 未通过
     *
     * @param responseEnum 响应枚举
     * @return RepayCheckResultBO
     */
    public static RepayCheckResultBO notPass(ResponseEnum responseEnum) {
        return (RepayCheckResultBO) new RepayCheckResultBO().setCheckResult(false).setCode(responseEnum).setMsg(responseEnum.getMsg());
    }

    /**
     * 未通过
     *
     * @param responseEnum 响应枚举
     * @param message      响应信息
     * @return RepayCheckResultBO
     */
    public static RepayCheckResultBO notPass(ResponseEnum responseEnum, String message) {
        return (RepayCheckResultBO) new RepayCheckResultBO().setCheckResult(false).setCode(responseEnum).setMsg(StringUtils.defaultIfBlank(message, responseEnum.getMsg()));
    }

    /**
     * 通过
     *
     * @return RepayCheckResultBO
     */
    public static RepayCheckResultBO pass() {
        return (RepayCheckResultBO) new RepayCheckResultBO().setCheckResult(true).setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());
    }
}
