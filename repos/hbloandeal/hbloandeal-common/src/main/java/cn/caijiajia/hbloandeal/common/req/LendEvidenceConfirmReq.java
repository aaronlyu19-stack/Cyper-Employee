package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author weiguangshuai
 * @date 2022/8/11 17:35
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendEvidenceConfirmReq {
    /**
     * 用户uid
     */
    @NotBlank(message = "用户uid不能为空")
    private String uid;
    /**
     * 订单号
     */
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    /**
     * 行为id
     */
    @NotBlank(message = "行为参数不能为空")
    private String behaviorId;

    /**
     * 确认提交列表
     */
    @NotEmpty(message = "照片列表不能为空")
    private List<String> imageList;
}
