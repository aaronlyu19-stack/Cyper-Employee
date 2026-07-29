package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.annotation.Nullable;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAccountGatherReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotBlank(message = "accountType 不能为空")
    private String accountType;

    @NotNull(message = "userAccType 不能为空")
    private UserAccTypeCode userAccType;

    /**
     * 轻资产为空
     */
    @Nullable
    private String productCd;

    @NotNull(message = "lendSource 不能为空")
    private String lendSource;

    private BizTypeCode bizType;

    @ApiModelProperty(value = "是否支持对客额度展示")
    private Boolean customerLimitSupport;
}
