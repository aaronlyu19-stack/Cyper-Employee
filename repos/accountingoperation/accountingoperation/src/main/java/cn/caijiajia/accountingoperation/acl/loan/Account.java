package cn.caijiajia.accountingoperation.acl.loan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Account {
    private String accountNo;
    private Integer availableLimit;
    private String businessType;
    private Integer limit;
    private String uid;
}
