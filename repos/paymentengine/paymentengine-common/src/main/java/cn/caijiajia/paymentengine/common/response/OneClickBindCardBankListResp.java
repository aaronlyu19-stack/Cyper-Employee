package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.BankInfoVo;
import lombok.*;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/02 17:42
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OneClickBindCardBankListResp extends BaseResp {

    private List<BankInfoVo> bankInfoList;
}
