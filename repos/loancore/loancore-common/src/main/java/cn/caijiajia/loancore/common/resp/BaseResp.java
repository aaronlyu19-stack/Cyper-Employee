package cn.caijiajia.loancore.common.resp;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

/**
 * <pre>
 * 接口响应基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
public class BaseResp {

    /**
     * 响应码
     */
    @ApiModelProperty("响应码")
    @JsonProperty
    private String respCode;
    /**
     * 响应描述
     */
    @ApiModelProperty("响应描述")
    @JsonProperty
    private String respDesc;

    /**
     * 创建成功响应
     *
     * @param resp 响应对象
     * @param <T> 响应对象类型
     * @return 响应对象
     */
    public static <T extends BaseResp> T newSuccessResp(T resp) {
        resp.setRespCode(String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
        resp.setRespDesc(ErrorResponseEnum.SUCCESS.getMsg());
        return resp;
    }

    /**
     * 创建成功响应
     *
     * @param resp 响应对象
     * @param <T> 响应对象类型
     * @return 响应对象
     */
    public static <T extends BaseResp> T newRepeatResp(T resp) {
        resp.setRespCode(String.valueOf(ErrorResponseEnum.SUCCESS.getCode()));
        resp.setRespDesc("重复请求，幂等返回");
        return resp;
    }

    /**
     * 创建错误响应
     *
     * @param errorResponseEnum 错误响应枚举
     * @return 错误响应对象
     */
    public static BaseResp error(ErrorResponseEnum errorResponseEnum) {
        BaseResp resp = new BaseResp();
        resp.setRespCode(String.valueOf(errorResponseEnum.getCode()));
        resp.setRespDesc(errorResponseEnum.getMsg());
        return resp;
    }

    /**
     * 创建错误响应
     *
     * @param errorResponseEnum 错误响应枚举
     * @param errorMsg 错误信息
     * @return 错误响应对象
     */
    public static BaseResp error(ErrorResponseEnum errorResponseEnum, String errorMsg) {
        BaseResp resp = new BaseResp();
        resp.setRespCode(String.valueOf(errorResponseEnum.getCode()));
        resp.setRespDesc(StringUtils.isEmpty(errorMsg) ? errorResponseEnum.getMsg() : errorMsg);
        return resp;
    }

    /**
     * 创建错误响应
     *
     * @param errorCode 错误码
     * @param errorMsg 错误信息
     * @return 错误响应对象
     */
    public static BaseResp error(String errorCode, String errorMsg) {
        BaseResp resp = new BaseResp();
        resp.setRespCode(errorCode);
        resp.setRespDesc(errorMsg);
        return resp;
    }
}
