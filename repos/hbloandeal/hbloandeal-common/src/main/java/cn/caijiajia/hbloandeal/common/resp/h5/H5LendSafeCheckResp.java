package cn.caijiajia.hbloandeal.common.resp.h5;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * h5借款安全校验返回数据
 *
 * @author hh～～
 * @date 2022/3/1 下午5:40
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendSafeCheckResp {

    @ApiModelProperty("借款确认下一步动作")
    private String nextStepInfo;

    private String loanLifeToken;

    @ApiModelProperty("人脸增验弹窗返回对象")
    private H5FaceOcrBaseInfo faceOcrBaseInfo;

}
