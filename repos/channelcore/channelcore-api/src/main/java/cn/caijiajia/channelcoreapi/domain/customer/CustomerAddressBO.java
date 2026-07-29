package cn.caijiajia.channelcoreapi.domain.customer;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 客户地址信息对象
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CustomerAddressBO {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址
     */
    private String addressType;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 地址所在-省
     */
    private String province;

    /**
     * 地址所在-市
     */
    private String city;

    /**
     * 地址所在-区
     */
    private String countryTown;

    /**
     * 经度
     */
    private String longitude;

    /**
     * 纬度
     */
    private String latitude;

}
