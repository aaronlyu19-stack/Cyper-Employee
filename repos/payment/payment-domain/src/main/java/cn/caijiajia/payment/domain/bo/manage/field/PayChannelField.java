package cn.caijiajia.payment.domain.bo.manage.field;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.IFieldModule;
import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 支付渠道属性
 *
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayChannelField<T extends IFieldModule> {

    /**
     * 属性名称
     */
    @NotBlank(message = "fieldName 不能为空")
    private String name;

    /**
     * 属性描述、提示
     */
    @NotBlank(message = "fieldHint 不能为空")
    private String hint;

    /**
     * 支付渠道属性类型
     */
    @NotNull(message = "fieldType 不能为空")
    private PayChannelFieldType type;

    /**
     * 属性值
     */
    private String value;

    /**
     * 属性模块
     */
    @Valid
    @NotNull(message = "module 不能为空")
    private T module;

    /**
     * 重度校验参数，会校验参数值的可用性以及文件的可用性，较为耗费资源
     */
    public void checkValues() {
        if (StringUtils.isBlank(value)) {
            throw new CjjServerException(ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_FIELD_PARAM_ABSENT.getCode(), ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_FIELD_PARAM_ABSENT.getMsg(), JSON.toJSONString(this));
        }
        module.check();
    }

    public void checkModuleType(PayChannelField field) {
        checkModuleType();
        module.checkType(field.type);
        field.module.checkType(type);
    }

    private void checkModuleType() {
        module.checkType(type);
    }
}
