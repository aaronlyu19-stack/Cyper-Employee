package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganBindCardResponse {


    //外部OTP申请号
    private String outerOtpApplyNo;

    //结果描述
    private String resultMsg;

    //处理状态
    private String status;
}
