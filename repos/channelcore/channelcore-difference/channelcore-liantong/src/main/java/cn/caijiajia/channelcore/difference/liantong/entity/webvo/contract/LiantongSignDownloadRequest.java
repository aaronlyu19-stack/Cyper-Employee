package cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LiantongSignDownloadRequest {

    @NotBlank(message = "协议号不能为空")
    private String contractNo;

    private String creditNo;

    private String loanNo;
}
