package cn.caijiajia.payment.common.req;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 更新签约卡交易
 *
 * @author: wuqingwu
 * @create: 2025/04/15 10:09
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshValidationReq {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotEmpty(message = "流水号列表 不能为空")
    private List<String> orderNoList;
}
