package cn.caijiajia.fundcore.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author  :  MAJC
 * @create  :  2022/10/28
 * @Description: 发送代偿 上下文对账
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendCompensatoryBo {
    private String bank;
    private String assetId;
    private String execDateStr;
    private Date execDate;
    private Integer compensatoryDay;
}
