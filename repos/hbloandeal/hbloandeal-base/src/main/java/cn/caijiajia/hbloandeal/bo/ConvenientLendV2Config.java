package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.bo.ConvenientLendSubmitButtonInfo;
import lombok.*;


/**
 * 极速借款二期配置内容
 * @author gyk
 */

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientLendV2Config {

    //默认标题（支持富文本）
    private String defaultTitleRichText;

    //标题（支持富文本）
    private String titleRichText;

    //底部提交按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton submitButton;

    //底部取消按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton cancelButton;

    //整体超时阈值(记录日志用,单位ms)
    private String timeOut = "4000";

    //距离上次完成借款订单的时效(单位: 分钟)借款提交时check
    private Integer completionLendOrderTime = 720;
}
