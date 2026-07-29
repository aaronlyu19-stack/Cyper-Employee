package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Account {
    private List<FeeRate> feeRateInfoList;

    private String customerNo;

    /**
     * loan getAccount去掉后，删除该字段
     */
    @Deprecated
    private String accountNo;

    private String uid;

    private Integer limit;

    private Integer availableLimit;

    private Date createdAt;

    private String mobile;

    private String identificationNo;

    private String name;

    private String businessType;
}