package cn.caijiajia.repayengine.domain.bill.repayment;

import com.alibaba.fastjson.JSON;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/11 18:27
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeBillExtInfo {


    private String deductBillNo;


    public static IncomeBillExtInfo deepClone(IncomeBillExtInfo extInfo) {
        if (extInfo == null) {
            return IncomeBillExtInfo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), IncomeBillExtInfo.class);
    }
}
