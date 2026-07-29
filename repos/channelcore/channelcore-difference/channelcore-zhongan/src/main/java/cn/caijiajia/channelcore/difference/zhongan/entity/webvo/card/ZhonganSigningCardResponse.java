package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganSigningCardResponse {

    //外部申请号
    private String outerApplyNo;

    //结果描述
    private String resultMsg;

    //处理状态
    private String status;
}
