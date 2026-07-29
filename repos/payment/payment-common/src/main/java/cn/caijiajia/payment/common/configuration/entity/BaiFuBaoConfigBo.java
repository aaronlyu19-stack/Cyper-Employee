package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaiFuBaoConfigBo {

    private String baiduPayRequestIp = "54.223.72.100";

    private Integer baiduPayExpireTime = 5;

    private Integer baiduPayQueryExpireIntervalMinute = 60;

    private Integer notFundTradeTime = 30;
}
