package cn.caijiajia.hbloandeal.bo.imprest;

import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.bo.imprest
 * @date:2020/6/23
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpRestConfig {

    /** 备用金资格 */
    private String impRestQualifyTag;

    /** 备用金offer输入项key */
    private String toActiveImpRestMagicKey;

    /** 备用金已借款金额输入项key */
    private String costImpRestLimitMagicKey;

    /** 备用金有效期输入项key */
    private String impRestEffectiveMagicKey;

    /** 备用金总额度 */
    private Integer impRestLimit;

    /** 备用金支持的分期列表 */
    private List<Integer> impRestSupportStageList;

    /** 备用金额度已用完提示 */
    private AlertInfo costAlertInfo;

}
