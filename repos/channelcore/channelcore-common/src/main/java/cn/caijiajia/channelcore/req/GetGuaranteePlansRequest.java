package cn.caijiajia.channelcore.req;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 获取融担渠道还款计划
 *
 * @author shaowei.duan
 * @date 2025/7/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GetGuaranteePlansRequest {
    /**
     * 中禾信Uid
     */
    @NotBlank(message = "中禾信uid不能为空")
    private String uid;
    /**
     * 渠道
     */
    @NotBlank(message = "渠道不能为空")
    private String channel;
    /**
     * 内部订单号
     */
    private List<String> orderNo;
}
