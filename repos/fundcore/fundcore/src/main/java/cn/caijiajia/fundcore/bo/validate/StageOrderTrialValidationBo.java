package cn.caijiajia.fundcore.bo.validate;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;

/**
 * 验证试算参数合规性类
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 17:34
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class StageOrderTrialValidationBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 资方
     */
    @NotBlank(message = "资方信息不能为空")
    private String bank;

    /**
     * 试算金额
     */
    @NotNull(message = "试算金额不能为空")
    private Integer amount;

    /**
     * 试算期数
     */
    @NotNull(message = "试算期数不能为空")
    @DecimalMin(value = "1", message = "试算期数不能小于1")
    private Integer stage;
}
