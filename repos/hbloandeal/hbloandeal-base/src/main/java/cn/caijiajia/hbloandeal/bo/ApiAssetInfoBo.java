package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/2/22 下午6:06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiAssetInfoBo {

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 借款类型，预借款或正式借款「LOAN、PRELOAN」
     */
    private String lendType;

    /**
     * 借款发起渠道
     */
    private String lendSource;

    /**
     * 场景
     */
    private String scene;

    /**
     * 产品编号
     */
    private String productCd;

}
