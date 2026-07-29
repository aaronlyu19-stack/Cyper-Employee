package cn.caijiajia.payment.mgr.util;

import cn.caijiajia.payment.common.enums.RespCodeEnum;
import cn.caijiajia.payment.common.resp.base.FailResponse;
import cn.caijiajia.payment.common.resp.base.ResponseData;
import cn.caijiajia.payment.common.resp.base.SuccessResponse;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 封装接口返回值，定义标准化返回类型并简化代码
 */
@UtilityClass
public class ResponseUtil {
    private static final ModelMapper MODEL_MAPPER = new ModelMapper();

    static {
        MODEL_MAPPER.getConfiguration()
                // 跳过空值
                .setSkipNullEnabled(Boolean.TRUE)
                // 匹配策略为严格匹配
                .setMatchingStrategy(MatchingStrategies.STRICT);
    }

    public <T> ResponseData<T> success() {
        return new SuccessResponse<>();
    }

    /**
     * 成功返回
     *
     * @param data 返回数据体
     * @param <T> 返回数据体对应类型
     *
     * @return 标注输出
     */
    public static <T> ResponseData<T> success(T data) {
        return new SuccessResponse<>(data);
    }

    /**
     * 成功返回
     *
     * @param data 源数据体
     * @param <T> 源数据体对应类型
     * @param <D> 目标类型
     *
     * @return 标注输出
     */
    public static <T, D> ResponseData<D> success(T data, Class<D> targetClass) {
        if (data == null) {
            return success();
        }
        return success(MODEL_MAPPER.map(data, targetClass));
    }

    /**
     * 集合转换
     *
     * @param dataList 源数据体集合
     * @param targetClass 目标数据类型
     * @return
     * @param <T>
     * @param <D>
     */
    public static <T, D> ResponseData<List<D>> success(Collection<T> dataList, Class<D> targetClass) {
        if (CollectionUtils.isEmpty(dataList)) {
            return success();
        }

        return new SuccessResponse<>(mapAll(dataList, targetClass));
    }

    /**
     * 失败返回
     *
     * @param respCodeEnum 错误码
     * @param <T> 返回数据体对应类型
     *
     * @return 标注输出
     */
    public <T> ResponseData<T> fail(RespCodeEnum respCodeEnum) {
        return new FailResponse<>(respCodeEnum);
    }

    /**
     * 失败返回
     *
     * @param msg 描述
     * @param <T> 返回数据体对应类型
     *
     * @return 标注输出
     */
    public <T> ResponseData<T> fail(String msg) {
        return new FailResponse<>(msg);
    }

    /**
     * 失败返回
     *
     * @param respCodeEnum 错误码
     * @param data 返回数据体
     * @param <T> 返回数据体对应类型
     *
     * @return 标注输出
     */
    public <T> ResponseData<T> fail(RespCodeEnum respCodeEnum, T data) {
        return new FailResponse<>(respCodeEnum, data);
    }

    /**
     * 失败返回
     * @param code 响应码
     * @param msg 描述
     * @param <T> 返回数据体对应类型
     * @return 标准输出
     */
    public <T> ResponseData<T> fail(Integer code,String msg) {
        return new FailResponse<>(code != null && code != 0 ? Integer.toString(code) : RespCodeEnum.ERROR.getCode(), msg);
    }

    public static <T, D> List<D> mapAll(Collection<T> dataList, Class<D> targetClass) {
        if (CollectionUtils.isEmpty(dataList)) {
            return null;
        }

        return dataList.stream()
                .map(data -> MODEL_MAPPER.map(data, targetClass))
                .collect(Collectors.toList());
    }
}
