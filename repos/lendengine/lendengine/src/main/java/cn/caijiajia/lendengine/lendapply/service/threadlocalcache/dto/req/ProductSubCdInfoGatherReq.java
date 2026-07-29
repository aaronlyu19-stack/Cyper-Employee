package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSubCdInfoGatherReq {

    private String productCd;

    private int stage;

    /**
     * 周期间隔数
     */
    private Integer cycleInterval;

    /**
     * 周期间隔类型，Y: '年', M: '月', D: '日'，cycleInterval 传值时生效，不传默认是:D
     */
    private String cycleType;
}
