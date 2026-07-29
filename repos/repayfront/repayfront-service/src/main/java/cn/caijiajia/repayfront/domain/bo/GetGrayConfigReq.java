package cn.caijiajia.repayfront.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by zengxiaojie on 2019/07/05.
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class GetGrayConfigReq {

    private String productType;

    private String assetId;

    private String bank;
}
