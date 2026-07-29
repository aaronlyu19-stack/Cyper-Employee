package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * IPV6
 *
 * @author gyk
 * @date 2023/8/02 下午3:16
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IpAssetBo {

    /**
     * 资方code
     */
    private String assetBank;

    /**
     * 代理code
     */
    private String proxyCode;

}
