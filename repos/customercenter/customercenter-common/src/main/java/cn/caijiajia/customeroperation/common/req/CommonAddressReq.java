package cn.caijiajia.customeroperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 省市区行政编码获取请求参数
 * @author zhangnenghua
 * @date  2025/3/5 18:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonAddressReq {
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
    private String area;
}
