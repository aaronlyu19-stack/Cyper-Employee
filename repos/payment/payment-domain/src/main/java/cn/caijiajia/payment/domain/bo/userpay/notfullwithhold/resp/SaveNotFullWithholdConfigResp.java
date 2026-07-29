package cn.caijiajia.payment.domain.bo.userpay.notfullwithhold.resp;

import cn.caijiajia.payment.common.resp.paymgr.constants.HandleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/17.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveNotFullWithholdConfigResp {

    HandleStatus status;

}

