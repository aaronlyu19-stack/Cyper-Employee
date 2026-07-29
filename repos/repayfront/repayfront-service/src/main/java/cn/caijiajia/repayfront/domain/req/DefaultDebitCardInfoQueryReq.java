package cn.caijiajia.repayfront.domain.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/07.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardInfoQueryReq {

    private String uid;

    private String bank;

    private String assetId;

}
