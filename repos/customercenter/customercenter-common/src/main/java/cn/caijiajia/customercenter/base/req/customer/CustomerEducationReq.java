package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.AcademicEnum;
import cn.caijiajia.customercenter.base.enums.DegreeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 用户学历信息补充请求
 *
 * @author 付晓飞
 * @date 2024/6/27 3:18 下午
 */
@Data
@NoArgsConstructor
@ApiModel("用户学历信息补充请求")
public class CustomerEducationReq extends BaseReq {

    @Builder
    public CustomerEducationReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                                String reason, AcademicEnum academic, DegreeEnum degree, String major, String school,
                                String schoolSystem, String educationImgId) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.academic = academic;
        this.degree = degree;
        this.major = major;
        this.school = school;
        this.schoolSystem = schoolSystem;
        this.educationImgId = educationImgId;
    }

    /**
     * 学历
     */
    @ApiModelProperty("学历")
    @NotNull(message = "学历不能为空")
    private AcademicEnum academic;

    /**
     * 学位信息:博士|硕士|学士
     */
    @ApiModelProperty("学位信息:博士|硕士|学士")
    private DegreeEnum degree;

    /**
     * 专业
     */
    @ApiModelProperty("专业")
    private String major;

    /**
     * 毕业院校
     */
    @ApiModelProperty("毕业院校")
    private String school;

    /**
     * 教育性质
     */
    @ApiModelProperty("教育性质")
    private String schoolSystem;

    /**
     * 学历证书影像件ID
     */
    @ApiModelProperty("学历证书影像件ID")
    private String educationImgId;

}