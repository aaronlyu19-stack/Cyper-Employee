package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

import java.util.List;

/**
 * Created by Terry on 2019/9/27.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BorrowInfo {


    private List<RepaymentMethodInfo> repaymentMethodInfoList;
}
