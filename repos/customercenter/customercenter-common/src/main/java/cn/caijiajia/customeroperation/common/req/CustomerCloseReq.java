package cn.caijiajia.customeroperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 功能描述：注销操作请求
 *
 * @author 刘豪
 * @date 2024/5/31 16:55
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCloseReq {
    /**
     * 客户UID
     */
    @NotBlank(message = "用户ID不能为空")
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 发起人
     */
    @NotBlank(message = "发起人不能为空")
    private String createdBy;
    /**
     * 注销原因
     */
    @NotBlank(message = "注销原因不能为空")
    private String closeReason;
    /**
     * 业务流水号
     */
    @NotBlank(message = "流水号不能为空")
    private String bizSerial;


}
