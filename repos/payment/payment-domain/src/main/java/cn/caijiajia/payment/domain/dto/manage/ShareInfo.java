package cn.caijiajia.payment.domain.dto.manage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-06-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareInfo {

    /**
     * 是否启用分账
     */
    private Boolean enabled;

    /**
     * 分账商户号
     */
    private String merchantId;
}
