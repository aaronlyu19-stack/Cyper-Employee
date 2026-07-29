package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 定位信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyLocationInfo extends RestFulRequestBody {

    private static final long serialVersionUID = -7303824664365329867L;


    /**
     * 定位坐标类型
     */
    private String locationType;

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

}
