package cn.caijiajia.repayfront.common.resp.repayaudit;

import cn.caijiajia.repayfront.common.vo.AuditRecordVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/8/31
 */
@Data
@ApiModel(description = "还款审核结果查询响应")
public class RepayAuditResultResp implements ILogExtend {

    @ApiModelProperty("查询到的还款审核结果列表")
    private PagingResult<AuditRecordVo> auditRecordVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String,Object> extend = Maps.newHashMap();
        extend.put("auditRecordVoListSize", (auditRecordVoList == null ? 0 : auditRecordVoList.getRecordCount()));
        return extend;
    }
}
