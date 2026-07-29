package cn.caijiajia.accountingoperation.bo;

import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-10-17 15:28
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountGrayConfig {

    /**
     * 灰度的用户，空表示全部灰度
     */
    private List<String> grayUid;

    /**
     * 灰度的业务类型
     */
    private List<String> grayBusinessType;


}
