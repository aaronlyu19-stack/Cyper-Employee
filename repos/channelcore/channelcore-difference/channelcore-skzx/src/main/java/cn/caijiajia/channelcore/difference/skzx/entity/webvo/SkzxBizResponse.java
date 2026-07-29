package cn.caijiajia.channelcore.difference.skzx.entity.webvo;

import cn.caijiajia.channelcore.difference.skzx.constants.ResCode;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;


/**
 * 360数科智公共响应参数
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxBizResponse implements Serializable {

    private static final long serialVersionUID = -3180439551697106194L;
    /**
     * 响应流水
     * 同请求流水
     */
    @NotEmpty(message = "响应流水不能为空")
    private String responseNo;
    /**
     * 响应时间
     */
    @NotEmpty(message = "响应时间不能为空")
    private String responseTime;
    /**
     * 合作方编码
     * 区分24和36
     */
    @NotEmpty(message = "合作方编码不能为空")
    private String partner;
    /**
     * 版本
     */
    @NotEmpty(message = "版本不能为空")
    private String version;
    /**
     * 响应码
     * @see ResCode
     */
    @NotEmpty(message = "响应码不能为空")
    private String code;
    /**
     * 响应描述
     */
    @NotEmpty(message = "响应描述不能为空")
    private String msg;
    /**
     * 业务输出
     */
    @NotEmpty(message = "业务输出不能为空")
    private String output;

}
