package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 借款校验结果对象
 *
 * @author liuchenglong
 * @date 2025-02-19 15:40
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendCheckResultBO extends BaseBO {

    /**
     * 校验结果
     */
    private Boolean passCheck;

    /**
     * 管制码失效时间
     */
    private LocalDateTime blockExpireTime;

    /**
     * 可用额度
     */
    private Integer availableLimit;

    /**
     * 授信额度
     */
    private Integer creditLimit;


    /**
     * 未通过
     *
     * @param responseEnum 响应枚举
     * @return LendCheckResultBO
     */
    public static LendCheckResultBO notPass(ResponseEnum responseEnum) {
        return (LendCheckResultBO) new LendCheckResultBO().setPassCheck(false).setCode(responseEnum).setMsg(responseEnum.getMsg());
    }

    /**
     * 未通过
     *
     * @param responseEnum 响应枚举
     * @param message      响应信息
     * @return LendCheckResultBO
     */
    public static LendCheckResultBO notPass(ResponseEnum responseEnum, String message) {
        return (LendCheckResultBO) new LendCheckResultBO().setPassCheck(false).setCode(responseEnum).setMsg(message);
    }

    /**
     * 未通过
     *
     * @param code    响应code
     * @param message 响应信息
     * @return LendCheckResultBO
     */
    public static LendCheckResultBO notPass(Integer code, String message) {
        return (LendCheckResultBO) new LendCheckResultBO().setPassCheck(false).setCode(ResponseEnum.getErrorResponseEnum(code)).setMsg(message);
    }

    /**
     * 通过
     *
     * @return LendCheckResultBO
     */
    public static LendCheckResultBO pass() {
        return (LendCheckResultBO) new LendCheckResultBO().setPassCheck(true).setCode(ResponseEnum.SUCCESS).setMsg(ResponseEnum.SUCCESS.getMsg());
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
