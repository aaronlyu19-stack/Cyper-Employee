package cn.caijiajia.hbloandeal.bo.convenient;

import cn.caijiajia.hbloandeal.bo.ConvenientLendConfig;
import cn.caijiajia.hbloandeal.common.bo.ConvenientLendSubmitButtonInfo;
import lombok.*;


/**
 * 极速借款三期展示配置
 *
 * @author gyk
 * @date 2023/11/14 15:06
 */


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvenientV4ShowConfigBo {

    //拦截弹框配置信息
    private ConvenientLendConfig.ConvenientConfirmConfig convenientConfirmConfig;

    //默认标题（支持富文本）
    private String defaultTitleRichText;

    //标题（支持富文本）
    private String titleRichText;

    //标题背景图
    private String titlePictureUrl;

    //借款金额key
    private String lendAmountKey;

    //借款金额单位
    private String lendAmountUnit;

    //借款金额单位: 客户端拿借款金额根据该字段进行换算
    private Integer minAmountUnit = 10000;

    //底部提交按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton submitButton;

    //底部取消按钮
    private ConvenientLendSubmitButtonInfo.ConvenientSubmitButton cancelButton;

}
