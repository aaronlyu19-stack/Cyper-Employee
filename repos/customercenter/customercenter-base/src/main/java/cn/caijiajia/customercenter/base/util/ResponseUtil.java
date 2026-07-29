package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import lombok.experimental.UtilityClass;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 封装接口返回值，定义标准化返回类型并简化代码
 *
 * @author 林选伟
 * @date 2024/4/26 09:23
 */
@UtilityClass
public class ResponseUtil {
    private static final ModelMapper modelMapper = new ModelMapper();

    static {
        modelMapper.getConfiguration()
                .setSkipNullEnabled(true)
                .setMatchingStrategy(MatchingStrategies.STRICT);
    }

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
     * 先将T类型通过modelMapper映射成D类型，并返回D类对象
     *
     * @param data         数据
     * @param destionClass 目标类型Clazz
     * @param <T>          源类
     * @param <D>          目标类
     * @return 标准ResponseData结构
     */
    public <T, D> ResponseData<D> success(T data, Class<D> destionClass) {
        if (data == null) {
            return success();
        }
        return success(modelMapper.map(data, destionClass));
    }

    /**
     * 先将T类型的列表通过modelMapper映射成D类型，并返回D类对象列表
     *
     * @param dataList     数据list
     * @param destionClass 目标类型Clazz
     * @param <T>          源类
     * @param <D>          目标类
     * @return 标准ResponseData结构
     */
    public <T, D> ResponseData<List<D>> success(Collection<T> dataList, Class<D> destionClass) {
        if (CollectionUtils.isEmpty(dataList)) {
            return success();
        }
        return success(mapAll(dataList, destionClass));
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
        return new ResponseData<>(code, desc, CodeEnum.canRetry(code));
    }

    /**
     * 失败返回
     *
     * @param code 错误码
     * @param desc 错误描述
     * @param canRetry 是否可以重试
     * @return 标准ResponseData结构
     */
    public <T> ResponseData<T> fail(int code, String desc, boolean canRetry) {
        return new ResponseData<>(code, desc, canRetry);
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
        return new ResponseData<>(code.getCode(), code.getDesc(), code.isCanRetry(), data);
    }

    /**
     * 列表转换工具
     *
     * @param entityList   源列表
     * @param destionClass 目标类型Clazz
     * @param <T>          源类
     * @param <D>          目标类
     * @return 映射后的列表
     */
    public <D, T> List<D> mapAll(final Collection<T> entityList, Class<D> destionClass) {
        if (CollectionUtils.isEmpty(entityList)) {
            return null;
        }
        return entityList.stream()
                .map(entity -> modelMapper.map(entity, destionClass))
                .collect(Collectors.toList());
    }
}
