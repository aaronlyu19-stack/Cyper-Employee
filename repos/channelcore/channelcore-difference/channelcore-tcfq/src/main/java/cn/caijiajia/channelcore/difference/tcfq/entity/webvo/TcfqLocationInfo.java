package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 定位信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqLocationInfo extends RestFulRequestBody {
    private static final long serialVersionUID = 3527363812546745955L;

    /**
     * 定位-经度
     */
    private String meridian;
    /**
     * 定位-纬度
     */
    private String parallel;
    /**
     * 定位-详细地址
     */
    private String detailAddress;
    /**
     * 居住地址-省
     */
    @NotBlank(message = "居住地址-省不能为空")
    private String liveAddressPro;
    /**
     * 居住地址-市
     */
    @NotBlank(message = "居住地址-市不能为空")
    private String liveAddressCity;
    /**
     * 居住地址-区
     */
    @NotBlank(message = "居住地址-区不能为空")
    private String liveAddressArea;
    /**
     * 居住-详细地址
     */
    @NotBlank(message = "居住-详细地址不能为空")
    private String liveDetailAddress;
    /**
     * IP地址
     */
    @NotBlank(message = "IP地址不能为空")
    private String ip;
}
