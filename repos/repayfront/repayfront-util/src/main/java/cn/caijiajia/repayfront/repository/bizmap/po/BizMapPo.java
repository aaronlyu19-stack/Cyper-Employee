package cn.caijiajia.repayfront.repository.bizmap.po;

import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizMapPo {

    @NotNull(message = "keyCode 不能为空")
    private BizMapCode keyCode;

    @NotBlank(message = "value 不能为空")
    private String value;

    private String createdBy;

    private String updatedBy;

    private Date updatedAt;

    /**
     * 白名单状态
     */
    private BizMapStatus status;

    /**
     * 失效时间（NULL表示永久生效）
     */
    private Date expiredAt;

    /**
     * 失效原因
     */
    private String expiredReason;
}
