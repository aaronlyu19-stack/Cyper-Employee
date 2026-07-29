package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import io.swagger.annotations.ApiModel;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR;


/**
 * 按模式还款置灰请求
 *
 * @author baizhaojun
 */
@Getter
@Setter
@ApiModel(description = "按模式还款置灰请求")
public class RepayOrderModeGrayReq extends RepayOrderGrayReq {

    /**
     * 基础参数校验
     */
    public void paramCheck() {
        // 订单校验
        final List<RepayOrderVo> repayOrderVoList = this.getRepayOrderVoList();
        if (CollectionUtils.isEmpty(repayOrderVoList)) {
            throw new CjjClientException(GRAY_CHECK_MODE_PARAM_ERROR.getCode(), "订单信息不能为空");
        }
        repayOrderVoList.forEach(repayOrderVo -> {
            // 分期校验
            if (CollectionUtils.isEmpty(repayOrderVo.getStagePlanVos())) {
                throw new CjjClientException(GRAY_CHECK_MODE_PARAM_ERROR.getCode(), "分期数据不能为空");
            }
            // 还款置灰模式校验
            if (StringUtils.isEmpty(repayOrderVo.getGrayCheckMode())) {
                throw new CjjClientException(GRAY_CHECK_MODE_PARAM_ERROR.getCode(), "还款置灰模式不能为空");
            }
        });
    }
}
