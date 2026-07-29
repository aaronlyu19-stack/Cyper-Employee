package cn.caijiajia.repayfront.common.req.repayaudit;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
public class RepayAuditPreSubmitReq {

    /**
     * 业务流水号（用于全链路追踪）
     */
    private String repayFlowID;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务流水号，关联业务流程，且用于幂等
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @Valid
    @NotEmpty(message = "repayElementPreSubmitReqList 不能为空")
    private List<RepayElementPreSubmitReq> repayElementPreSubmitReqList;

    @Data
    public static class RepayElementPreSubmitReq {

        @NotNull(message = "repayCategory 不能为空")
        private RepayCategory repayCategory;

        /**
         * 还款成分编号，取：
         * stageOrderNo
         * billCycleNo
         */
        @NotBlank(message = "repayElementNo 不能为空")
        private String repayElementNo;
    }
}
