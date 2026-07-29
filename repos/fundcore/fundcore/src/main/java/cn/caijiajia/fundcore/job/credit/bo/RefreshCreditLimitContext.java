package cn.caijiajia.fundcore.job.credit.bo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Created by huangshimin on 2024/2/2.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshCreditLimitContext {

    private String bank;

    private String assetId;

    /**
     * uid
     */
    private List<String> uidList;

    /**
     * 共享组
     */
    private String shareGroup;

    /**
     * 日期区间 yyyyMMdd-yyyyMMdd
     */
    private String dateBetween;
}
