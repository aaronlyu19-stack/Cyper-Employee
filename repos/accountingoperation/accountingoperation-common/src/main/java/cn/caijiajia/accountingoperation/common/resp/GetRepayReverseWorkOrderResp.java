package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Name: GetRepayReverseWorkOrderResp<br>
 * Date: 2018/5/30<br>
 * Time: 下午4:12<br>
 *
 * @author yaocheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetRepayReverseWorkOrderResp {
    List<WorkOrderRepayReverse> list;
}
