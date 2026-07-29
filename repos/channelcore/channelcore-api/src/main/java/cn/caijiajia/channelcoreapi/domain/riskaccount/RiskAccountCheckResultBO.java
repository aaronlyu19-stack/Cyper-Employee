package cn.caijiajia.channelcoreapi.domain.riskaccount;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 账户校验结果
 *
 * @author liuchenglong
 * @date 2025-02-25 14:08
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RiskAccountCheckResultBO extends BaseBO {


    /**
     * 校验结果
     */
    private Boolean passCheck;

    /**
     * 管制码失效时间
     */
    private LocalDateTime blockExpireTime;

    /**
     * 不通过
     *
     * @param responseEnum 响应枚举
     * @return RiskAccountCheckResultBO
     */
    public static RiskAccountCheckResultBO notPass(ResponseEnum responseEnum) {
        return (RiskAccountCheckResultBO) new RiskAccountCheckResultBO().setPassCheck(false).setCode(responseEnum).setMsg(responseEnum.getMsg());
    }

    /**
     * 不通过
     *
     * @param responseEnum 响应枚举
     * @param message      响应信息
     * @return RiskAccountCheckResultBO
     */
    public static RiskAccountCheckResultBO notPass(ResponseEnum responseEnum, String message) {
        return (RiskAccountCheckResultBO) new RiskAccountCheckResultBO().setPassCheck(false).setCode(responseEnum).setMsg(message);
    }

    /**
     * 不通过
     *
     * @param code    响应吗
     * @param message 响应信息
     * @return RiskAccountCheckResultBO
     */
    public static RiskAccountCheckResultBO notPass(Integer code, String message) {
        return (RiskAccountCheckResultBO) new RiskAccountCheckResultBO().setPassCheck(false).setCode(ResponseEnum.getErrorResponseEnum(code)).setMsg(message);
    }

    /**
     * 通过
     *
     * @return RiskAccountCheckResultBO
     */
    public static RiskAccountCheckResultBO pass() {
        return (RiskAccountCheckResultBO) new RiskAccountCheckResultBO().setPassCheck(true).setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());
    }

    /**
     * 是否通过
     *
     * @return boolean
     */
    public boolean isPass() {
        return Objects.equals(Boolean.TRUE, this.passCheck);
    }

    /**
     * 是否不通过
     *
     * @return boolean
     */
    public boolean isNotPass() {
        return !isPass();
    }
}
