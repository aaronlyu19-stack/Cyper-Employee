package cn.caijiajia.accountingoperation.common.resp.negotiateRepayment;

import lombok.*;

import java.io.Serializable;

/**
 * @Author: Xia Yu
 * @Description: 协商还款取消返回体
 * @Date:Create: in 2023/11/16 15:58
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
public class NegotiateRepayCancelResp extends NegotiateRepayBaseResp implements Serializable {
    private static final long serialVersionUID = 8564244008603379638L;
}
