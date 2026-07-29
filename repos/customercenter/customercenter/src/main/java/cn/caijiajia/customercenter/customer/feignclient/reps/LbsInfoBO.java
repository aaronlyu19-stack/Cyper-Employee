package cn.caijiajia.customercenter.customer.feignclient.reps;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <pre>
 * </pre>
 *
 * @author wuhaihao
 * @date 2019-08-27 11:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LbsInfoBO {

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区域
     */
    private String district;

    private String address;

    /**
     * 城市类型
     */
    private String cityType;
    /**
     * 城市分类值
     */
    private int val;

    private String lbsCode;

    private String meridian;

    private String parallel;
}
