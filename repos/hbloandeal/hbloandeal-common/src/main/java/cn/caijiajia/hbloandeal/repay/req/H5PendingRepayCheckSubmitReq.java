package cn.caijiajia.hbloandeal.repay.req;

import cn.caijiajia.hbloandeal.common.bo.repay.RepayInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * h5我的待还页-还款校验请求
 *
 * @author hh～～
 * @date 2022/3/4 下午5:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5PendingRepayCheckSubmitReq {

    private String uid;

    @ApiModelProperty("账单制信息，总待还无分期号，其他场景需要传入分期号")
    private List<RepayInfoBo> repaymentList;

}
