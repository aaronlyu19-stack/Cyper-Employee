package cn.caijiajia.repayfront.common.resp;

import cn.caijiajia.repayfront.common.vo.RefusedRepayBillVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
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
 * @description: 账期制还款检查返回对象
 * @author: wuqingwu
 * @create: 2023/09/05 10:37
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "账期制还款检查返回")
public class RepayBillCheckResp implements ILogExtend {
    @ApiModelProperty(name = "检查结果", required = true, example = "true", notes = "true:允许还款;false:存在拦截的账期")
    private boolean result;

    @ApiModelProperty(name = "异常码", required = true, notes = "默认为0")
    private int code;

    @ApiModelProperty(name = "异常信息")
    private String msg;

    @ApiModelProperty(name = "拒绝还款账期描述")
    private List<RefusedRepayBillVo> refusedRepayBillVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> extend = Maps.newHashMap();
        String logMsg = StringUtils.defaultIfBlank(getMsg(), null);
        int logCode = getCode();
        List<RefusedRepayBillVo> refusedRepayBillList = getRefusedRepayBillVoList();
        if (!CollectionUtils.isEmpty(refusedRepayBillList)) {
            logCode = refusedRepayBillList.get(0).getCode();
            logMsg = refusedRepayBillList.get(0).getMsg();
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
