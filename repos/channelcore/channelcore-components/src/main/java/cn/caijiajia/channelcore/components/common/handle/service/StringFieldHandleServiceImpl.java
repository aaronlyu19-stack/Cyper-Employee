package cn.caijiajia.channelcore.components.common.handle.service;


import cn.caijiajia.channelcore.components.common.UuidUtil;
import cn.caijiajia.channelcore.components.common.handle.item.StringFieldHandleVo;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;


/**
 * 集合相关字段映射
 *
 * @author wangtaotao
 */
@Service
public class StringFieldHandleServiceImpl implements IFieldHandleService {

    @Override
    public String getHandleType() {
        return FiledHandleTypeEnum.STRING.name();
    }

    /**
     * 日期转毫秒
     *
     * @param handleVo handleVo
     * @return String
     */
    public String uuid(StringFieldHandleVo handleVo) {
        return UuidUtil.uuid();
    }

    /**
     * 根据默认值和实际值处理字符串，返回特定的值。
     * 当默认值或实际值为空字符串时，返回实际值；当默认值与实际值相同时，返回null；其他情况下返回实际值。
     * 这个方法主要用于处理字符串字段的默认值与实际值的关系，以决定最终应使用的值。
     *
     * @param handleVo 包含默认值和实际值的字段处理对象
     * @return 根据条件处理后的值，可能是实际值、null，或者与输入相同
     */
    public String defaultValue2Null(StringFieldHandleVo handleVo) {
        // 检查默认值和实际值是否都为空，如果是，则返回实际值
        if (StringUtils.isBlank(handleVo.getDefaultValue()) || StringUtils.isBlank(handleVo.getValue())) {
            return handleVo.getValue();
        }

        // 检查默认值和实际值是否相同，如果相同，则返回null
        if (handleVo.getDefaultValue().equals(handleVo.getValue())) {
            return null;
        }

        // 在默认值和实际值不为空且不相同的情况下，返回实际值
        return handleVo.getValue();
    }

    /**
     * 将默认值处理为空字符串的逻辑封装成一个方法。
     * 当默认值或当前值为空字符串时，返回当前值；当默认值与当前值相同时，返回空字符串；其他情况下返回当前值。
     * 这个方法主要用于处理字符串字段的默认值和实际值之间的逻辑关系。
     *
     * @param handleVo 字段处理句柄，包含默认值和当前值。
     * @return 根据条件处理后的值，可能是空字符串或当前值。
     */
    public String defaultValue2Empty(StringFieldHandleVo handleVo) {
        // 检查默认值和当前值是否都为空，如果是，则返回当前值
        if (StringUtils.isBlank(handleVo.getDefaultValue()) || StringUtils.isBlank(handleVo.getValue())) {
            return handleVo.getValue();
        }

        // 检查默认值和当前值是否相同，如果相同，则返回空字符串
        if (handleVo.getDefaultValue().equals(handleVo.getValue())) {
            return StringUtils.EMPTY;
        }

        // 在默认值和当前值不为空且不相同的情况下，返回当前值
        return handleVo.getValue();
    }

}
