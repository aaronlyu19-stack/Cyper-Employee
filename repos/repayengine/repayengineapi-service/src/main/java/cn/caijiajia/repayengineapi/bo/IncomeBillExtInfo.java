package cn.caijiajia.repayengineapi.bo;

import com.alibaba.fastjson.JSON;
import lombok.*;

/**
 * 入账单扩展信息
 * @description: 入账单扩展信息
 * @author: wuqingwu
 * @create: 2024/04/09 20:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncomeBillExtInfo {


    private String deductBillNo;


    /**
     * 获取扩展对象
     * @param extInfo 扩展信息
     * @return 扩展对象
     */
    public static IncomeBillExtInfo deepClone(IncomeBillExtInfo extInfo) {
        if (extInfo == null) {
            return IncomeBillExtInfo.builder().build();
        }
        return JSON.parseObject(JSON.toJSONString(extInfo), IncomeBillExtInfo.class);
    }
}