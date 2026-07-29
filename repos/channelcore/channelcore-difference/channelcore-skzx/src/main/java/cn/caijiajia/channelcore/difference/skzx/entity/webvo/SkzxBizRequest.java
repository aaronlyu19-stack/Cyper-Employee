package cn.caijiajia.channelcore.difference.skzx.entity.webvo;

import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智信业务请求参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxBizRequest implements Serializable {

    private static final long serialVersionUID = 606966395232535449L;
    /**
     * 请求流水
     */
    @NotEmpty(message = "请求流水不能为空")
    private String requestNo;
    /**
     * 请求时间
     */
    @NotEmpty(message = "请求时间不能为空")
    private String requestTime;
    /**
     * 合作方编码
     */
    @NotEmpty(message = "合作方编码不能为空")
    private String partner;
    /**
     * 版本
     */
    @NotEmpty(message = "版本不能为空")
    private String version;
    /**
     * 业务输入
     */
    @NotEmpty(message = "业务输入不能为空")
    private String input;

}
