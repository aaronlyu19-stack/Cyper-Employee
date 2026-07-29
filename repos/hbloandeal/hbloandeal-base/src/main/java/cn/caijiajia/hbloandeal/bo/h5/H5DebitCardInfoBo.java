package cn.caijiajia.hbloandeal.bo.h5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款银行卡列表 卡特色信息
 *
 * @author hh～～
 * @date 2022/2/25 下午2:22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5DebitCardInfoBo {

    /**
     * 卡logo
     */
    private String logo;

    /**
     * 银行个性化描述
     */
    private String bankSpecificDesc;

}
