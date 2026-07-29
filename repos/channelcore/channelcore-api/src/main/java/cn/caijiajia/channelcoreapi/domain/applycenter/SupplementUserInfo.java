package cn.caijiajia.channelcoreapi.domain.applycenter;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 贷中补件个人信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/31
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SupplementUserInfo {

    /**
     * 居住地-省
     */
    private String province;
    /**
     * 居住地-市
     */
    private String city;
    /**
     * 居住地-县
     */
    private String countryTown;
    /**
     * 居住地-详细地址
     */
    private String address;
    /**
     * 居住地-经度
     */
    private String meridian;
    /**
     * 居住地-维度
     */
    private String parallel;
    /**
     * 婚姻
     */
    private String marriage;
    /**
     * 学历
     */
    private String academic;
}
