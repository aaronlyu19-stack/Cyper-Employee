package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/12 20:45
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderInfoQueryResp {

    private List<OrderInfoResp> data = new ArrayList();

    private Long totalSize;
}
