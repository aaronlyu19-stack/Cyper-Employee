package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @description: 人工扣款-渠道和资方下拉框
 * @author: xiajiyun
 **/

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款-渠道和资方下拉框")
public class ChannelBankOptionResp {

    @ApiModelProperty("渠道下拉框")
    private List<ChannelOption> channelOption;

    @ApiModelProperty("资方下拉框")
    private List<BankOption> bankOption;

    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @ToString
    public static class ChannelOption{

        private String name;

        private String value;

    }

    @Data
    @NoArgsConstructor
    @Builder
    @AllArgsConstructor
    @ToString
    public static class BankOption{

        private String name;

        private String value;

    }



}
