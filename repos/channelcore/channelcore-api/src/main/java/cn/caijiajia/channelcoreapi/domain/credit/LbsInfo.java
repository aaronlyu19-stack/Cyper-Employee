package cn.caijiajia.channelcoreapi.domain.credit;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 定位信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LbsInfo implements Serializable {

    private static final long serialVersionUID = -3803940140438698471L;
    /**
     * 经度
     */
    private String meridian;
    /**
     * 纬度
     */
    private String parallel;
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 区
     */
    private String countryTown;
    /**
     * 详细地址
     */
    private String detailAddress;
    /**
     * ip
     */
    private String ip;

}
