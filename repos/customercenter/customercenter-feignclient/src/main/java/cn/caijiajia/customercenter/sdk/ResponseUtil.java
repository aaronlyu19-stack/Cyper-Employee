package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import lombok.experimental.UtilityClass;

/**
 * 封装接口返回值，定义标准化返回类型并简化代码
 *
 * @author 林选伟
 * @date 2024/4/26 09:23
 */
@UtilityClass
class ResponseUtil {

    /**
     * 成功返回
     *
     * @param <T> 返回数据体的类型
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> success() {
        return success(null);
    }

    /**
     * 成功返回
     *
     * @param data 返回数据体
     * @param <T>  返回数据体的类型
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> success(T data) {
        return new ResponseData<>(CodeEnum.SUCCESS.getCode(), CodeEnum.SUCCESS.getDesc(), data);
    }

    /**
     * 失败返回
     *
     * @param code 错误码
     * @param <T>  返回数据体的类型
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> fail(CodeEnum code) {
        return fail(code, null);
    }

    /**
     * 失败返回
     *
     * @param code 错误码
     * @param desc 错误描述
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> fail(int code, String desc) {
        return new ResponseData<>(code, desc);
    }

    /**
     * 失败返回
     *
     * @param code 错误码
     * @param data 数据体
     * @param <T>  返回数据体的类型
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> fail(CodeEnum code, T data) {
        return new ResponseData<>(code.getCode(), code.getDesc(), data);
    }

}
