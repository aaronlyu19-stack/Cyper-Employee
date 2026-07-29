package cn.caijiajia.repayengine.service.test.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2020/7/10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestUserInfo {

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 用户姓名
     */
    private String name;
    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 银行卡号
     */
    private String cardId;

    /**
     * 银行卡ID
     */
    private String cardNo;

    /**
     * 银行卡发卡行
     */
    private String bankName;
}
