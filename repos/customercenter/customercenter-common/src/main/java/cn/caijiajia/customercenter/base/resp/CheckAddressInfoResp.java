package cn.caijiajia.customercenter.base.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 校验地址乡镇村庄接口返回实体类
 *
 * @author 陈敬轩
 * @date 2024/9/24 下午7:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("验证身份有效期接口返回实体")
public class CheckAddressInfoResp {


    /**
     * 用户身份证地址中，同时包含"镇"，"乡"，"村"，“庄”中两个字及以上返回true，否则返回false
     */
    @ApiModelProperty("失效原因")
    private boolean idCardIsVillage = false;

    /**
     * 用户LBS地址中，同时包含"镇"，"乡"，"村"，“庄”中两个字及以上返回true，否则返回false
     */
    @ApiModelProperty("原因代码")
    private boolean lbsIsVillage = false;

}
