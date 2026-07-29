package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2018/10/30
 * @description
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitDetailReq {

    @NotNull(message = "uid不能为空")
    String uid;

    /**
     * 是否计算并显示重资产大额贷额度信息
     * 默认为 True
     */
    Boolean showHugeLoan;
}
