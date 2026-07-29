package cn.caijiajia.payment.domain.bo.bpm;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@ApiModel(value = "商户号配置新增入参")
public class BpmNoticeInfoBo {
    private String orderType;
    private String startUid;
    @NotBlank(message = "orderNo不能为空")
    private String orderNo;
    private String issue;
    private String dataMap;
    private String operatorUid;
    private String operator;
    private String startName;
    private String status;

}
