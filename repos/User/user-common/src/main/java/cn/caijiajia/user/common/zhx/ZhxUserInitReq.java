package cn.caijiajia.user.common.zhx;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 中禾信用户初始化请求
 */
@Data
public class ZhxUserInitReq {
    /**
     * 手机号
     */
    @NotBlank(message = "mobile不能为空")
    private String mobile;
    /**
     * uid
     *
     */
    @NotBlank(message = "uid不能为空")
    private String uid;
}
