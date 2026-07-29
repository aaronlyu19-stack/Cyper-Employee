package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 凭证上传请求参数
 *
 * @author weiguangshuai
 * @date 2022/8/10 17:39
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UploadLendEvidenceReq {
    /**
     * 用户uid
     */
    @NotBlank
    private String uid;
    /**
     * 订单号
     */
    @NotBlank
    private String orderNo;
    /**
     * 照片上传顺序
     */
    @NotNull
    private int order;
    /**
     * 照片
     */
    @NotBlank(message = "凭证不能为空")
    private String photo;

    /**
     * 行为id
     */
    @NotBlank
    private String behaviorId;
}
