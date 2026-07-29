package cn.caijiajia.channelcore.difference.hello.entity.webvo.credit;

import cn.caijiajia.channelcore.service.bo.credit.CreditResultNotifyBo;
import lombok.*;
import lombok.experimental.Tolerate;

import java.util.List;

/**
 * @author xun.wang
 * @description HelloCreditResultNotifyBo
 * @date 2020/9/24 1:56 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloCreditResultNotifyBo extends CreditResultNotifyBo {
    private static final long serialVersionUID = 1253948126009563615L;
    private String creditApplyId;//授信申请编号
    private int result;//授信状态0:授信通过1:授信拒绝2:授信中3:无申请记录
    private Integer intRate;//	int	C	授信年利率12.5%-->125000（成功时返）
    private Integer creditQuota;//	int	C	授信额度(成功时返回)单位:分
    private Integer availableQuota;//	int	C	剩余可用额度(成功时返回)单位:分
    private String validateTime;//	string	C	授信有效结束 2019-07-09 00:00:00
    private String inValidateTime;//	string	C	授信拒绝冷静期,被拒绝后在此时间戳之前此用户无法再申请(拒绝时返回)

    private String msg;//	string	C	拒绝时的原因
    private List<Integer> period;//	String	C	期数


    @Tolerate
    public HelloCreditResultNotifyBo(){}


}
