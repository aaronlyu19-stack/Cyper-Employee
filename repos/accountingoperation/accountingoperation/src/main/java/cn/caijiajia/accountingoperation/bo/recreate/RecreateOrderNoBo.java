package cn.caijiajia.accountingoperation.bo.recreate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2020-05-14 09:58
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecreateOrderNoBo {
    private String orderNo;
    private String cusOrderNo;
}
