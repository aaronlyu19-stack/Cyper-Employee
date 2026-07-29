package cn.caijiajia.lendengine.service.orderpayoff;

import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import lombok.Data;


/**
 * @auther: handian
 * @createTime: 2022年07月11日11:32 上午
 * @Description:
 */
@Data
public class OrderPayOff {

    private String uid;

    private String orderNo;

    private String createBy;

    private String updateBy;

    private LendApplyStatus orderStatus;
}
