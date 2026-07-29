package cn.caijiajia.repayfront.common.resp.repayaudit;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
public class RepayAuditSubmitResp implements ILogExtend {

    /**
     * 业务流水号，关联业务流程，且用于幂等
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @Valid
    @NotEmpty(message = "repayElementSubmitRespList 不能为空")
    private List<RepayElementSubmitResp> repayElementSubmitRespList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String,Object> extend = Maps.newHashMap();
        if(CollectionUtils.isNotEmpty(repayElementSubmitRespList)){
            Map<String, List<RepayElementSubmitResp>> statusMap = repayElementSubmitRespList.stream().filter(o -> StringUtils.isNotBlank(o.getStatus())).collect(Collectors.groupingBy(RepayElementSubmitResp::getStatus));
            statusMap.forEach((k,v) -> {
                extend.put(k,v.size());
            });
        }
        extend.put("repayElementSubmitRespListSize", (repayElementSubmitRespList == null ? 0 : repayElementSubmitRespList.size()));
        return extend;
    }

    @Data
    public static class RepayElementSubmitResp {

        @NotNull(message = "repayCategory 不能为空")
        private RepayCategory repayCategory;

        @NotBlank(message = "repayElementNo 不能为空")
        private String repayElementNo;

        /**
         * ACCEPTED("审核通过"),
         * REJECTED("审核拒绝"),
         * AUDITING("审核处理中"),
         */
        @NotBlank(message = "status 不能为空")
        private String status;
    }
}
