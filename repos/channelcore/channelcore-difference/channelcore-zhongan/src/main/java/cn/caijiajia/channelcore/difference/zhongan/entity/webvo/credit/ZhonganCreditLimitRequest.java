package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganCreditLimitRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 3686440736796683338L;

    @NotBlank(message = "身份证号 不能为空")
    private String certiNo;

    @NotBlank(message = "‘授信申请号 不能为空")
    private String outerCreditApplyNo;

}
