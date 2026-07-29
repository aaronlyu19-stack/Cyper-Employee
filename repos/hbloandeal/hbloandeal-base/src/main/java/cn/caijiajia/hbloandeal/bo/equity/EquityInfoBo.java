package cn.caijiajia.hbloandeal.bo.equity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 协议信息bo
 *
 * @author: 黄昊
 * @date: 2025/6/26 4:34 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityInfoBo {

    /**
     * 权益金额 单位：元，前端展示用
     */
    private Integer equityValue;

    /**
     * 权益详情跳转链接
     */
    private String equityInfoUrl;

    /**
     * 权益面值
     */
    private Integer benefitParValue;

    /**
     * 权益供应商全称
     */
    private String benefitSupplierFullName;

    /**
     * 权益客服电话
     */
    private String benefitSupplierCustomerServiceLine;

    /**
     * 权益相关协议信息
     */
    private List<Contract> contractInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Contract {
        /**
         * 协议名称
         */
        private String contractName;
        /**
         * 协议链接
         */
        private String url;
    }
}
