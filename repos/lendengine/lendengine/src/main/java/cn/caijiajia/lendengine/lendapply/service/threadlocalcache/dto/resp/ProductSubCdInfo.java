package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp;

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
public class ProductSubCdInfo {

    private String productGroupCd;

    private String productCd;

    private String productSubCd;

    /**
     * 还款方式
     */
    private String repayMethod;

    /**
     * 账户类型
     */
    private String accountType;

    /**
     * 单笔借款金额下限
     */
    private Integer minAmt;
}
