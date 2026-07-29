package cn.caijiajia.channelcoreapi.domain.creditcore;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * <pre>
 * lbs资信参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
@Getter
@Setter
@ToString
public class LbsCreditBO {

    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 区县
     */
    private String countryTown;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 经度
     */
    private String meridian;
    /**
     * 纬度
     */
    private String parallel;
}
