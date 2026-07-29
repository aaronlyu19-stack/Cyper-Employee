package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @Auther: houjun
 * @Date: 2019/10/28 19:53
 * @Description:
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class FetchSuccessTransLogReq {

    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;
}
