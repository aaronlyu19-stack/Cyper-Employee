package cn.caijiajia.customercenter.base.req.address;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 客户信息查询请求类
 *
 * @author 黄士民
 * @date 2024/5/13 16:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerParseAddressInfoReq {

    /**
     * 解析类型
     *
     * @see CustomerParseAddressTypeEnum
     */
    @Min(1)
    @NotNull(message = "解析类型不能为空")
    private Integer parseType;

    /**
     * 解析值
     */
    @NotNull
    @NotBlank(message = "解析值不能为空")
    private String parseValue;
}
