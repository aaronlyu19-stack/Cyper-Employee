package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.bo.PbcAgreementPopBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 借款环节协议强弹配置 增
 *
 * @author hh～～
 * @date 2022/7/19 4:13 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RebuildPbcAgreementPopConfigs {

    /**
     * 是否需要中禾信协议
     */
    private Boolean needZhx;

    /**
     * 人行协议生成距今天数
     */
    private Integer peopleCreditSignDays;

    /**
     * 中禾新协议bo
     */
    private PbcAgreementPopBo.AgreementBo zhxAgreementBo;

    /**
     * 重庆人行协议
     */
    private PbcAgreementPopBo.AgreementBo peopleCreditAgreementBo;

    /**
     * 重庆人行协议&中禾信二合一协议
     */
    private PbcAgreementPopBo.AgreementBo peopleCreditAndZhxAgreementBo;

    /**
     * 标题
     */
    private String title;

    private List<String> needQueryTemplateCodes;

    private String popButtonName;

    /**
     * 是否倒计时弹框
     */
    private Boolean needCountDown;

    /**
     * 倒计时时间，秒
     */
    private Integer countDownTimes;


    @ApiModelProperty("滑动到底部的文案")
    private String slideDownDesc;

    @ApiModelProperty("是否滑动到底部")
    private Boolean needSlideDown;

}


