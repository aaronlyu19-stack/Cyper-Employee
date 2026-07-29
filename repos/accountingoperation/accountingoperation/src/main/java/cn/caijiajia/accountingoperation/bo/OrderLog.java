package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderLog {
    private String sequence;
    private String date;
    private String action;
    private String dec;
}
