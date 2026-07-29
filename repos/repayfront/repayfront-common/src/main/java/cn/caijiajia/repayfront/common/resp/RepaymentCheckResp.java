package cn.caijiajia.repayfront.common.resp;

import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.curator.shaded.com.google.common.collect.Maps;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zengxiaojie
 * @date 2019/07/07
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款检查返回")
public class RepaymentCheckResp implements ILogExtend {

    @ApiModelProperty(name = "检查结果", required = true, example = "true", notes = "true:允许还款;false:存在置灰的分期")
    private boolean result;

    @ApiModelProperty(name = "支持展示App部分还款入口", required = true, example = "true", notes = "true:支持APP展示部分还款入口;false:不支持APP展示部分还款入口")
    private boolean showAppPartRepayTag;

    @ApiModelProperty(name = "异常码", required = true, notes = "默认为0")
    private int code;

    @ApiModelProperty(name = "异常信息")
    private String msg;

    @ApiModelProperty(name = "拒绝还款分期计划描述")
    private List<RefusedRepayPlanVo> refusedRepayPlanVos;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> extend = Maps.newHashMap();
        String logMsg = StringUtils.defaultIfBlank(getMsg(), null);
        int logCode = getCode();
        List<RefusedRepayPlanVo> refusedRepayPlanVos = getRefusedRepayPlanVos();
        if (!CollectionUtils.isEmpty(refusedRepayPlanVos)) {
            logCode = refusedRepayPlanVos.get(0).getCode();
            logMsg = refusedRepayPlanVos.get(0).getMsg();
        }
        if (BooleanUtils.isTrue(isResult())) {
            logMsg = "成功";
        }
        extend.put("code", logCode);
        extend.put("msg", logMsg);
        extend.put("date", new Date());
        return extend;
    }
}
