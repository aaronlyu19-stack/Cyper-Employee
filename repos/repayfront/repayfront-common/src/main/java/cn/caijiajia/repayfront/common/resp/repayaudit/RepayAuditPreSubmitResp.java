package cn.caijiajia.repayfront.common.resp.repayaudit;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
public class RepayAuditPreSubmitResp {

    @Valid
    @NotEmpty(message = "repayElementPreSubmitRespList 不能为空")
    private List<RepayElementPreSubmitResp> repayElementPreSubmitRespList;

    @Data
    public static class RepayElementPreSubmitResp {

        @NotBlank(message = "repayCategory 不能为空")
        private RepayCategory repayCategory;

        @NotBlank(message = "repayElementNo 不能为空")
        private String repayElementNo;

        /**
         * AUTO_PASS("自动通过"),
         * MANUAL_AUDIT("需要进行人工审核"),
         * EXCEED_LIMIT("超出申请次数限制"),
         * AUDITING("正在审核中");
         */
        @NotBlank(message = "status 不能为空")
        private String status;
    }
}
