package cn.caijiajia.hbloandeal.borrow.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementInLoaningConfig {

    // 贷中补件-补件项开关
    private Integer supplementSwitch = 0;

    /**
     * 贷中补件-是否上传补件数目开关（目前只针对通讯录）
     */
    private Integer supplementUploadNumSwitch = 0;

    /**
     * 贷中补件-是否上传补件具体信息开关（目前只针对通讯录）
     */
    private Integer supplementUploadDetailSwitch = 0;

    // 贷中补件-补件项可选补件次数上限
    private Integer supplementUpperLimit = 0;

    private Integer supplementTimeOut = 1;

    private String supplementTypeKey;
}
