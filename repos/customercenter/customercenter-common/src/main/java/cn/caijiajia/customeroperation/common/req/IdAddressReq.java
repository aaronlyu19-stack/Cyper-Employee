package cn.caijiajia.customeroperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 身份证地址和身份证号获取省市区行政编码
 * @author zhangnenghua
 * @date  2025/3/5 18:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdAddressReq {
    /**
     * 身份证地址
     */
    private String idAddress;
    /**
     * 身份证号
     */
    private String idNo;
}
