package cn.caijiajia.repayfront.common.req;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @description: 账期制还款检查请求对象
 * @author: wuqingwu
 * @create: 2023/09/05 10:18
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款检查请求")
public class RepayBillCheckReq implements ILogExtend {

    @NotEmpty(message = "uid 不能为空")
    @ApiModelProperty("用户标识")
    private String uid;

    @NotNull(message = "账期号列表不能为空")
    @ApiModelProperty("账期号列表")
    private List<String> billNoList;

    @NotNull(message = "还款方式不能为空")
    @ApiModelProperty("还款方式")
    private RepayWay repayWay;

    @ApiModelProperty("流水号，用于埋点日志")
    private String bizSerial;
    @ApiModelProperty("场景码，用于埋点日志")
    private String sceneCode;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> extend = Maps.newHashMap();
        extend.put("uid", uid);
        extend.put("date", new Date());
        return extend;
    }
}
