package cn.caijiajia.repayfront.audit.dto.repay.output;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayElementPreSubmitOutput {

    @NotBlank(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;

    /**
     * AUTO_PASS("自动通过"),
     * MANUAL_AUDIT("需要进行人工审核"),
     * AUDITING("正在审核中");
     */
    @NotBlank(message = "status 不能为空")
    private PreSubmitStatus status;

    public enum PreSubmitStatus {
        /**
         * preSubmitStatus
         */
        AUTO_PASS("自动通过"),
        MANUAL_AUDIT("需要进行人工审核"),
        EXCEED_LIMIT("超出申请次数限制"),
        AUDITING("正在审核中");

        @Getter
        private String caption;

        PreSubmitStatus(String caption) {
            this.caption = caption;
        }
    }
}
