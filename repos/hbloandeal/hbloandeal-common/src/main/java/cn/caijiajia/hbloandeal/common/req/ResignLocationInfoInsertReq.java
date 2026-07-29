package cn.caijiajia.hbloandeal.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 存重新签约居住地信息
 *
 * @author hh～～
 * @date 2022/7/5 6:44 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignLocationInfoInsertReq {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 签约场景
     */
    private String reSignScene;
    /**
     * 资方bank
     */
    private String assetBank;
    /**
     * 资方产品id
     */
    private String assetProductId;
    /**
     * 地址信息
     */
    private String addressLable;
    /**
     * 地址信息
     */
    private String selectedContentDesc;
    /**
     * 业务类型
     */
    private String businessType;

}
